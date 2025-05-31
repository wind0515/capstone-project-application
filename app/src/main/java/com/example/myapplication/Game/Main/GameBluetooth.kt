package com.example.myapplication.Game

import android.bluetooth.BluetoothSocket
import android.util.Log
import java.io.InputStream
import java.util.concurrent.atomic.AtomicBoolean

class GameBluetooth(
    private val socket: BluetoothSocket,
    private val onPressureUpdate: (Int) -> Unit
) {
    private val isRunning = AtomicBoolean(true)
    private lateinit var inputStream: InputStream

    private var maxPressure = 0
    private var totalPressure = 0L
    private var count = 0

    fun start() {
        try {
            inputStream = socket.inputStream
        } catch (e: Exception) {
            Log.e("GameBluetooth", "取得 inputStream 失敗：${e.message}")
            return
        }

        Thread {
            val buffer = ByteArray(1024)
            var partialData = ""

            while (isRunning.get()) {
                try {
                    val bytesRead = inputStream.read(buffer)
                    if (bytesRead == -1) break

                    if (bytesRead > 0) {
                        val chunk = String(buffer, 0, bytesRead)
                        partialData += chunk

                        val lines = partialData.split("\n")
                        for (i in 0 until lines.size - 1) {
                            val pressure = lines[i].trim().toIntOrNull()
                            if (pressure != null) {
                                val clamped = pressure.coerceIn(0, 4095)

                                // 更新統計值
                                maxPressure = maxOf(maxPressure, clamped)
                                totalPressure += clamped
                                count++

                                onPressureUpdate(clamped)
                            }
                        }
                        partialData = lines.last()
                    }

                    Thread.sleep(10)
                } catch (e: Exception) {
                    Log.e("GameBluetooth", "讀取資料失敗或連線中斷：${e.message}")
                    break
                }
            }

            stop()
        }.start()
    }

    fun stop() {
        isRunning.set(false)
        try {
            inputStream.close()
        } catch (_: Exception) {}
        try {
            socket.close()
        } catch (_: Exception) {}
    }

    fun getStats(): Map<String, Int> {
        val average = if (count > 0) (totalPressure / count).toInt() else 0
        val durationMs = count * 10
        return mapOf(
            "max" to maxPressure,
            "durationMs" to durationMs,
            "average" to average
        )
    }
}