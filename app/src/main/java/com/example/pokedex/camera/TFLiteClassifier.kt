package com.example.pokedex.camera

import android.content.Context
import android.graphics.Bitmap
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.channels.FileChannel

class TFLiteClassifier(context: Context) {
    private val interpreter: Interpreter
    private val labels: List<String>
    private val inputBuffer: ByteBuffer
    private val intValues = IntArray(224 * 224)
    
    init {
        val modelBuffer = loadMappedModel(context, "model.tflite")
        val options = Interpreter.Options().setNumThreads(4)
        interpreter = Interpreter(modelBuffer, options)
        labels = context.assets.open("labels.txt").bufferedReader().use { it.readLines() }
            .map { it.trim().removePrefix("\uFEFF") }
            .filter { it.isNotEmpty() }
            
        // Allocate direct native buffers matching the model's exact tensor shapes:
        // Input: [1, 224, 224, 3] FLOAT32 (602,112 bytes)
        inputBuffer = ByteBuffer.allocateDirect(1 * 224 * 224 * 3 * 4).apply {
            order(ByteOrder.nativeOrder())
        }
        
        val inTensor = interpreter.getInputTensor(0)
        val outTensor = interpreter.getOutputTensor(0)
        android.util.Log.d("TFLiteClassifier", "Model init -> In: shape=${inTensor.shape().contentToString()}, type=${inTensor.dataType()} | Out: shape=${outTensor.shape().contentToString()}, type=${outTensor.dataType()} | labels=${labels.size}")
    }

    private val outputArray = Array(1) { FloatArray(labels.size) }

    fun getLabels(): List<String> = labels

    private fun loadMappedModel(context: Context, assetName: String): ByteBuffer {
        context.assets.openFd(assetName).use { fd ->
            java.io.FileInputStream(fd.fileDescriptor).use { stream ->
                return stream.channel.map(FileChannel.MapMode.READ_ONLY, fd.startOffset, fd.declaredLength)
            }
        }
    }

    companion object {
        const val NEGATIVE_LABEL = "no_pokemon"

        data class DetectionGateResult(
            val isPokemon: Boolean,
            val bestPokemonIndex: Int,
            val bestPokemonProb: Float,
            val secondPokemonProb: Float,
            val noPokemonProb: Float,
            val rejectionReason: String?
        )

        fun isNegativeLabel(label: String?): Boolean {
            if (label.isNullOrBlank()) return false
            val norm = label.trim().lowercase()
            return norm == NEGATIVE_LABEL || norm == "zzz_no_pokemon" || norm == "unknown"
        }

        fun findNegativeIndex(labels: List<String>): Int =
            labels.indexOfFirst { isNegativeLabel(it) }

        fun evaluateDetectionGate(
            probs: FloatArray,
            labels: List<String>,
            minConfidence: Float = 0.16f,
            strongConfidenceBypass: Float = 0.40f,
            minMargin: Float = 0.03f,
            minRatio: Float = 1.25f,
            maxNoPokemonProb: Float = 0.30f,
            maxNoPokemonRatio: Float = 0.85f
        ): DetectionGateResult {
            val negIdx = findNegativeIndex(labels)
            val noPokemonProb = if (negIdx in probs.indices) probs[negIdx] else 0f

            var bestIdx = -1
            var bestVal = -1f
            var secondVal = 0f
            for (i in probs.indices) {
                if (i == negIdx || isNegativeLabel(labels.getOrNull(i))) continue
                val p = probs[i]
                if (p > bestVal) {
                    secondVal = bestVal.coerceAtLeast(0f)
                    bestVal = p
                    bestIdx = i
                } else if (p > secondVal) {
                    secondVal = p
                }
            }

            if (bestIdx < 0 || bestVal < minConfidence) {
                return DetectionGateResult(false, bestIdx, bestVal.coerceAtLeast(0f), secondVal, noPokemonProb, "LOW_CONFIDENCE")
            }
            if (negIdx >= 0 && ((noPokemonProb >= maxNoPokemonProb && bestVal < 0.55f) || noPokemonProb >= bestVal * maxNoPokemonRatio)) {
                return DetectionGateResult(false, bestIdx, bestVal, secondVal, noPokemonProb, "NEGATIVE_CLASS")
            }
            val leadMargin = bestVal - secondVal
            val leadRatio = if (secondVal > 0.0001f) bestVal / secondVal else 10f
            if (bestVal < strongConfidenceBypass && leadMargin < minMargin && leadRatio < minRatio) {
                return DetectionGateResult(false, bestIdx, bestVal, secondVal, noPokemonProb, "AMBIGUOUS_CLUTTER")
            }
            return DetectionGateResult(true, bestIdx, bestVal, secondVal, noPokemonProb, null)
        }
    }

    @Synchronized
    fun getProbabilities(bitmap: Bitmap): FloatArray {
        val scaledBitmap = if (bitmap.width == 224 && bitmap.height == 224) {
            bitmap
        } else {
            Bitmap.createScaledBitmap(bitmap, 224, 224, true)
        }
        
        scaledBitmap.getPixels(intValues, 0, 224, 0, 0, 224, 224)
        
        inputBuffer.rewind()
        var pixel = 0
        for (i in 0 until 224) {
            for (j in 0 until 224) {
                val v = intValues[pixel++]
                val a = (v ushr 24) and 0xFF
                val rawR = (v shr 16) and 0xFF
                val rawG = (v shr 8) and 0xFF
                val rawB = v and 0xFF
                // Composite transparent/semi-transparent PNG pixels over a neutral light backdrop (245)
                val r = if (a < 255) (rawR * a + 245 * (255 - a)) / 255 else rawR
                val g = if (a < 255) (rawG * a + 245 * (255 - a)) / 255 else rawG
                val b = if (a < 255) (rawB * a + 245 * (255 - a)) / 255 else rawB
                inputBuffer.putFloat(r.toFloat())
                inputBuffer.putFloat(g.toFloat())
                inputBuffer.putFloat(b.toFloat())
            }
        }
        
        inputBuffer.rewind()
        outputArray[0].fill(0f)
        interpreter.run(inputBuffer, outputArray)
        val probabilities = outputArray[0].copyOf()

        val pMax = probabilities.maxOrNull() ?: 0f
        if (pMax > 0.05f) {
            val top3 = probabilities.withIndex().sortedByDescending { it.value }.take(3)
            android.util.Log.d(
                "TFLiteClassifier",
                "Frame Top 3 -> ${labels.getOrNull(top3[0].index)} (${"%.4f".format(top3[0].value)}), ${labels.getOrNull(top3.getOrNull(1)?.index ?: 0)} (${"%.4f".format(top3.getOrNull(1)?.value ?: 0f)})"
            )
        }

        return probabilities
    }

    fun classify(bitmap: Bitmap): String {
        val probabilities = getProbabilities(bitmap)

        val sumVal = probabilities.sum()
        val pMax = probabilities.maxOrNull() ?: 0f
        val sampleR = (intValues[0] shr 16) and 0xFF
        val sampleG = (intValues[0] shr 8) and 0xFF
        val sampleB = intValues[0] and 0xFF
        android.util.Log.d("TFLiteClassifier", "Input: rgb=($sampleR,$sampleG,$sampleB) | Output: sum=$sumVal, max=$pMax")

        var maxIdx = 0
        var maxVal = -1f
        for (i in probabilities.indices) {
            if (probabilities[i] > maxVal) {
                maxVal = probabilities[i]
                maxIdx = i
            }
        }
        
        // Log top 3 predictions
        val top3 = probabilities.withIndex().sortedByDescending { it.value }.take(3)
        var logStr = "Predictions: "
        for (p in top3) {
            logStr += "${labels[p.index]} (${"%.4f".format(p.value)}), "
        }
        android.util.Log.d("TFLiteClassifier", logStr)
        
        // With 1025 classes, random chance = 1/1025 = 0.00098 (0.098%).
        // A threshold of 0.15 (15%) is >150x above random baseline, easily
        // catching genuine 80%+ detections while rejecting room background clutter.
        if (maxVal < 0.16f || isNegativeLabel(labels.getOrNull(maxIdx))) {
            return "UNKNOWN"
        }

        return labels[maxIdx]
    }
    
    fun release() {
        interpreter.close()
    }
}
