package com.example.myapplication.poselandmarker

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.myapplication.R
import com.example.myapplication.poselandmarker.utils.AngleCalculator
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import kotlin.math.max
import kotlin.math.min
import android.util.Log
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper

class OverlayView(context: Context?, attrs: AttributeSet?) : View(context, attrs) {

    private var results: PoseLandmarkerResult? = null
    private var pointPaint = Paint()
    private var linePaint = Paint()
    private var textPaint = Paint()

    private var scaleFactor: Float = 1f
    private var imageWidth: Int = 1
    private var imageHeight: Int = 1

    private var tooHighCount = 0
    private var tooLowCount = 0
    private val countThreshold = 3

    private var mediaPlayer: MediaPlayer? = null
    private var lastPlayTime = 0L

    init {
        initPaints()
    }

    fun clear() {
        results = null
        pointPaint.reset()
        linePaint.reset()
        invalidate()
        initPaints()
    }

    private fun initPaints() {
        linePaint.color = Color.GREEN
        linePaint.strokeWidth = 10f
        linePaint.style = Paint.Style.STROKE

        pointPaint.color = Color.YELLOW
        pointPaint.strokeWidth = 15f
        pointPaint.style = Paint.Style.FILL

        textPaint.color = Color.WHITE
        textPaint.textSize = 36f
        textPaint.style = Paint.Style.FILL
    }

    private fun playSoundDelayed(context: Context, resId: Int, delayMillis: Long = 2000) {
        val now = System.currentTimeMillis()
        if (now - lastPlayTime < 4000) return  // 避免短時間重複播放

        lastPlayTime = now
        Handler(Looper.getMainLooper()).postDelayed({
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer.create(context, resId)
            mediaPlayer?.start()
        }, delayMillis)
    }

    override fun draw(canvas: Canvas) {
                super.draw(canvas)

        results?.let { poseResult ->
            for (landmarks in poseResult.landmarks()) {

                val imageLandmark = { index: Int ->
                    Triple(
                        landmarks[index].x() * imageWidth,
                        landmarks[index].y() * imageHeight,
                        landmarks[index].z() * imageWidth
                    )
                }

                // 畫點 + 序號
                for ((index, lm) in landmarks.withIndex()) {
                    val x = lm.x() * imageWidth * scaleFactor
                    val y = lm.y() * imageHeight * scaleFactor
                    canvas.drawPoint(x, y, pointPaint)
                    canvas.drawText("$index", x + 10f, y + 10f, textPaint)
                }

                // 畫線
                PoseLandmarker.POSE_LANDMARKS.forEach {
                    val start = landmarks[it!!.start()]
                    val end = landmarks[it.end()]
                    canvas.drawLine(
                        start.x() * imageWidth * scaleFactor,
                        start.y() * imageHeight * scaleFactor,
                        end.x() * imageWidth * scaleFactor,
                        end.y() * imageHeight * scaleFactor,
                        linePaint
                    )
                }

                // --------- 判斷膝蓋角度 ----------
                val leftHip = imageLandmark(23)
                val leftKnee = imageLandmark(25)
                val leftAnkle = imageLandmark(27)

                val rightHip = imageLandmark(24)
                val rightKnee = imageLandmark(26)
                val rightAnkle = imageLandmark(28)

                if (leftKnee.second > leftHip.second && rightKnee.second > rightHip.second) {
                    val leftAngle = AngleCalculator.calculateAngle(leftHip, leftKnee, leftAnkle)
                    val rightAngle = AngleCalculator.calculateAngle(rightHip, rightKnee, rightAnkle)

                    canvas.drawText("左膝角度: %.1f°".format(leftAngle), 20f, 100f, textPaint)
                    canvas.drawText("右膝角度: %.1f°".format(rightAngle), 20f, 160f, textPaint)
                }

                // --------- 判斷核心（屁股過高） ----------
                val leftShoulder = imageLandmark(11)
                val rightShoulder = imageLandmark(12)

                val leftCoreAngle = AngleCalculator.calculateAngle(leftShoulder, leftHip, leftKnee)
                val rightCoreAngle = AngleCalculator.calculateAngle(rightShoulder, rightHip, rightKnee)

                // 判斷哪一側靠近鏡頭（Z 值較小）
                val useLeft = leftHip.third < rightHip.third

                // 根據靠近鏡頭那一側選角度
                val coreAngle = if (useLeft)
                    AngleCalculator.calculateAngle(leftShoulder, leftHip, leftKnee)
                else
                    AngleCalculator.calculateAngle(rightShoulder, rightHip, rightKnee)


                val warningPaint = Paint().apply {
                    color = Color.RED
                    textSize = 60f
                    textAlign = Paint.Align.CENTER
                    isFakeBoldText = true
                }

                val shoulderX = (if (useLeft) leftShoulder.first else rightShoulder.first) * scaleFactor
                val kneeX = (if (useLeft) leftKnee.first else rightKnee.first) * scaleFactor
                val hipX = (if (useLeft) leftHip.first else rightHip.first) * scaleFactor

                val shoulderY = (if (useLeft) leftShoulder.second else rightShoulder.second) * scaleFactor
                val kneeY = (if (useLeft) leftKnee.second else rightKnee.second) * scaleFactor
                val hipY = (if (useLeft) leftHip.second else rightHip.second) * scaleFactor

                val t = if (kneeX != shoulderX) (hipX - shoulderX) / (kneeX - shoulderX) else 0.5f
                val clampedT = t.coerceIn(0f, 1f)
                val expectedHipY = shoulderY + clampedT * (kneeY - shoulderY)

                val noseY = imageLandmark(0).second * imageHeight * scaleFactor
                val ankleY = ((imageLandmark(27).second + imageLandmark(28).second) / 2f) * imageHeight * scaleFactor
                val isUpsideDown = noseY > ankleY

                val hipAboveLine = hipY < expectedHipY
                val isHipTooHigh = if (isUpsideDown) !hipAboveLine else hipAboveLine

                canvas.drawText("hipY: %.1f".format(hipY), 20f, 420f, textPaint)
                canvas.drawText("expectedHipY: %.1f".format(expectedHipY), 20f, 460f, textPaint)
                canvas.drawText("isUpsideDown: $isUpsideDown", 20f, 500f, textPaint)

                if (isHipTooHigh) {
                    tooHighCount++
                    tooLowCount = 0
                } else if (coreAngle < 150) {
                    tooLowCount++
                    tooHighCount = 0
                } else {
                    tooHighCount = 0
                    tooLowCount = 0
                }

                if (tooLowCount >= countThreshold) {
                    canvas.drawText("請再抬高臀部，收緊核心", (width / 2).toFloat(), 240f, warningPaint)
                    playSoundDelayed(context, R.raw.mediapipedown)  // ⬅ 播放下音檔
                } else if (tooHighCount >= countThreshold) {
                    canvas.drawText("臀部過高，請放低一些並收緊核心", (width / 2).toFloat(), 240f, warningPaint)
                    playSoundDelayed(context, R.raw.mediapipehigh)  // ⬅ 播放高音檔
                }

                canvas.drawText("使用側: ${if (useLeft) "左側" else "右側"}", 20f, 260f, textPaint)
                canvas.drawText("核心角度: %.1f°".format(coreAngle), 20f, 300f, textPaint)

                canvas.drawText("左核心角度: %.1f°".format(leftCoreAngle), 20f, 340f, textPaint)
                canvas.drawText("右核心角度: %.1f°".format(rightCoreAngle), 20f, 380f, textPaint)
            }
        }
        Log.d("OverlayDebug", "Landmark count: ${results?.landmarks()?.firstOrNull()?.size ?: 0}")
    }

    fun setResults(
        poseLandmarkerResults: PoseLandmarkerResult,
        imageHeight: Int,
        imageWidth: Int,
        runningMode: RunningMode = RunningMode.IMAGE
    ) {
        results = poseLandmarkerResults
        this.imageHeight = imageHeight
        this.imageWidth = imageWidth

        scaleFactor = when (runningMode) {
            RunningMode.IMAGE, RunningMode.VIDEO -> {
                min(width * 1f / imageWidth, height * 1f / imageHeight)
            }
            RunningMode.LIVE_STREAM -> {
                max(width * 1f / imageWidth, height * 1f / imageHeight)
            }
        }
        invalidate()
        Log.d("OverlayDebug", ">> setResults called")
    }

    companion object {
        private const val LANDMARK_STROKE_WIDTH = 12f
    }
}