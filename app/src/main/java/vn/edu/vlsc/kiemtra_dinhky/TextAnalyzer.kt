package vn.edu.vlsc.kiemtra_dinhky

import android.util.Log
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions

class TextAnalyzer(
    private val isPaused: () -> Boolean,
    private val onLinesDetected: (List<String>) -> Unit,
    private val onError: () -> Unit
) : ImageAnalysis.Analyzer {

    private val recognizer: TextRecognizer =
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (isPaused()) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                val cleanedLines = visionText.textBlocks
                    .flatMap { block -> block.lines }
                    .map { line -> line.text.trim().replace(WHITESPACE_REGEX, " ") }
                    .filter { it.length >= 2 }
                    .distinct()
                onLinesDetected(cleanedLines)
            }
            .addOnFailureListener { error ->
                Log.e(TAG, "OCR failed", error)
                onError()
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    fun close() {
        recognizer.close()
    }

    companion object {
        private const val TAG = "TextAnalyzer"
        private val WHITESPACE_REGEX = Regex("\\s+")
    }
}
