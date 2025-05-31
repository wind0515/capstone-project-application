package com.example.myapplication.Game.Model

import android.content.Context
import org.json.JSONObject
import java.io.File
import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object AnalyzeRecordManager {

    fun saveRecord(context: Context, fileName: String, record: JSONObject): Boolean {
        return try {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val safeName = fileName.replace(Regex("[\\\\/:*?\"<>|]"), "_")
            val file = File(context.filesDir, "auto_training_${today}_${safeName}.json")

            Log.d("AnalyzeSave", "準備儲存檔案：${file.name}")
            file.writeText(record.toString(2))
            true
        } catch (e: Exception) {
            Log.e("AnalyzeSave", "儲存失敗：${e.message}")
            false
        }
    }

    fun loadRecord(context: Context, fileName: String): JSONObject? {
        val file = File(context.filesDir, "$fileName.json")
        return if (file.exists()) {
            try {
                JSONObject(file.readText())
            } catch (e: Exception) {
                null
            }
        } else null
    }

    fun listRecordFiles(context: Context): List<String> {
        return context.filesDir.listFiles()
            ?.filter { it.name.endsWith(".json") }
            ?.map { it.nameWithoutExtension }
            ?: emptyList()
    }
}