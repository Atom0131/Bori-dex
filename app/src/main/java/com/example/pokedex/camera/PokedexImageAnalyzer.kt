package com.example.pokedex.camera

import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy

/**
 * Captures a single, upright frame once the camera has had ~1 s to settle focus/exposure, then
 * hands it to [onFrame]. Inference happens in the ViewModel so the "Who's That Pokémon?"
 * animation can run while the model thinks.
 */
class PokedexImageAnalyzer(
    private val onFrame: (Bitmap) -> Unit
) : ImageAnalysis.Analyzer {

    companion object {
        const val WIDE_CROP_FRACTION = 0.85f
        const val TIGHT_CROP_FRACTION = 0.50f

        @Volatile
        var cropFraction: Float = WIDE_CROP_FRACTION

        fun toggleZoomCrop(): Float {
            cropFraction = if (cropFraction < 0.65f) WIDE_CROP_FRACTION else TIGHT_CROP_FRACTION
            return cropFraction
        }
    }

    private var frameCount = 0

    override fun analyze(image: ImageProxy) {
        // use{} closes the frame immediately so CameraX is never stalled waiting on inference.
        image.use {
            frameCount++
            // Wait ~4 frames for auto-focus/exposure to settle initially
            if (frameCount < 4) return
            
            // Emit every 2nd frame (15 FPS) for responsive multi-frame fusion
            if (frameCount % 2 != 0) return

            val raw = it.toBitmap()
            val rotation = it.imageInfo.rotationDegrees
            val upright = if (rotation != 0) {
                val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
                Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
            } else raw
            
            // Center-crop to 1:1 square matching the camera targeting reticle (1x wide 85% or 2x close 50% for small followers)
            val minDim = minOf(upright.width, upright.height)
            val cropDim = (minDim * cropFraction.coerceIn(0.35f, 0.95f)).toInt().coerceAtLeast(32)
            val cropX = ((upright.width - cropDim) / 2).coerceIn(0, (upright.width - cropDim).coerceAtLeast(0))
            val centerOpticalY = (upright.height * 0.441f).toInt()
            val cropY = (centerOpticalY - cropDim / 2).coerceIn(0, (upright.height - cropDim).coerceAtLeast(0))
            val centeredSquare = Bitmap.createBitmap(upright, cropX, cropY, cropDim, cropDim)
            onFrame(centeredSquare)
        }
    }
}
