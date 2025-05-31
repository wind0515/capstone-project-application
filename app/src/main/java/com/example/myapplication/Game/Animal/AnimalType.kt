package com.example.myapplication.Game.Animal

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Rect
import com.example.myapplication.R
import kotlin.math.*

// 动物类型枚举
enum class AnimalType(
    val displayName: String,
    val idleSpriteResId: Int,
    val idleFrameCount: Int,
    val walkSpriteResId: Int,
    val walkFrameCount: Int,
    val backgroundResId: Int
) {
    DOBERMAN("杜賓犬", R.drawable.dog1_idle, 4, R.drawable.dog1_walk, 6, R.drawable.game_background),
    SHIBA("柴犬", R.drawable.dog2_idle, 4, R.drawable.dog2_walk, 6, R.drawable.game_background),
    ORANGE_CAT("橘貓", R.drawable.cat1_idle, 4, R.drawable.cat1_walk, 6, R.drawable.game_background),
    BLACK_WHITE_CAT("黑白貓", R.drawable.cat2_idle, 4, R.drawable.cat2_walk, 6, R.drawable.game_background);

    // 从sprite sheet中提取帧
    fun extractFrames(context: Context, isIdle: Boolean = false, scale: Float = 1.0f): Array<Bitmap> {
        val resId = if (isIdle) idleSpriteResId else walkSpriteResId
        val frameCount = if (isIdle) idleFrameCount else walkFrameCount

        val spriteSheet = BitmapFactory.decodeResource(context.resources, resId)
        val frameWidth = spriteSheet.width / frameCount
        val frameHeight = spriteSheet.height

        // 自動判斷縮放比例，確保單張圖不會太大
        val maxPixelCount = 2048 * 2048  // Android 安全範圍（大概 16MB 以下）
        val targetPixelCount = frameWidth * frameHeight
        val autoScale = if (targetPixelCount > maxPixelCount) {
            val factor = sqrt(maxPixelCount.toDouble() / targetPixelCount).toFloat()
            factor
        } else {
            1.0f
        }

        val safeScale = kotlin.math.min(scale, autoScale)

        return Array(frameCount) { frameIndex ->
            val srcRect = Rect(
                frameIndex * frameWidth,
                0,
                (frameIndex + 1) * frameWidth,
                frameHeight
            )

            val originalBitmap = Bitmap.createBitmap(spriteSheet, srcRect.left, srcRect.top, srcRect.width(), srcRect.height())

            if (safeScale != 1.0f) {
                val scaledWidth = (originalBitmap.width * safeScale).toInt()
                val scaledHeight = (originalBitmap.height * safeScale).toInt()
                val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, scaledWidth, scaledHeight, true)
                originalBitmap.recycle()
                scaledBitmap
            } else {
                originalBitmap
            }
        }
    }

    // 获取跳跃图片（使用第一帧）
    fun getJumpFrame(context: Context): Bitmap {
        // 使用待機的第一帧作为跳跃图
        val frames = extractFrames(context, true)
        return frames[0]
    }
}