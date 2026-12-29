package vn.edu.vlsc.kiemtra_dinhky

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import vn.edu.vlsc.kiemtra_dinhky.databinding.ActivityMainBinding
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var textAnalyzer: TextAnalyzer
    private val adapter = TextLineAdapter()

    private var cameraProvider: ProcessCameraProvider? = null
    private var imageAnalysis: ImageAnalysis? = null

    @Volatile
    private var isPaused: Boolean = false
    private var currentLines: List<String> = emptyList()

    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startCamera()
        } else {
            binding.tvStatus.setText(R.string.status_permission_denied)
            Toast.makeText(this, R.string.status_permission_denied, Toast.LENGTH_LONG).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        cameraExecutor = Executors.newSingleThreadExecutor()
        textAnalyzer = TextAnalyzer(
            isPaused = { isPaused },
            onLinesDetected = { lines -> updateDetectedLines(lines) },
            onError = {
                binding.tvStatus.setText(R.string.status_ocr_error)
            }
        )

        binding.rvTextLines.layoutManager = LinearLayoutManager(this)
        binding.rvTextLines.adapter = adapter

        binding.btnPause.setOnClickListener { togglePause() }
        binding.btnCopy.setOnClickListener { copyAllLines() }
        binding.btnClear.setOnClickListener { clearLines() }

        val granted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            startCamera()
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider

                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = binding.previewView.surfaceProvider
                }

                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { it.setAnalyzer(cameraExecutor, textAnalyzer) }
                imageAnalysis = analysis

                provider.unbindAll()
                provider.bindToLifecycle(
                    this,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    analysis
                )
            } catch (e: Exception) {
                Log.e(TAG, "Camera initialization failed", e)
                binding.tvStatus.setText(R.string.status_camera_error)
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun updateDetectedLines(lines: List<String>) {
        if (isPaused) return
        if (lines.isNotEmpty() && lines != currentLines) {
            currentLines = lines
            adapter.submitList(lines)
        }
        binding.tvStatus.text = if (currentLines.isEmpty()) {
            getString(R.string.status_empty)
        } else {
            getString(R.string.status_scanning, currentLines.size)
        }
    }

    private fun togglePause() {
        isPaused = !isPaused
        binding.btnPause.setText(if (isPaused) R.string.btn_resume else R.string.btn_pause)
        binding.tvStatus.text = if (isPaused) {
            getString(R.string.status_paused, currentLines.size)
        } else if (currentLines.isEmpty()) {
            getString(R.string.status_empty)
        } else {
            getString(R.string.status_scanning, currentLines.size)
        }
    }

    private fun copyAllLines() {
        if (currentLines.isEmpty()) {
            Toast.makeText(this, R.string.msg_nothing_to_copy, Toast.LENGTH_SHORT).show()
            return
        }
        val combinedText = currentLines.joinToString(separator = "\n")
        val clipboard = getSystemService(ClipboardManager::class.java)
        clipboard.setPrimaryClip(ClipData.newPlainText(getString(R.string.app_name), combinedText))
        Toast.makeText(this, getString(R.string.msg_copied, currentLines.size), Toast.LENGTH_SHORT).show()
    }

    private fun clearLines() {
        currentLines = emptyList()
        adapter.submitList(emptyList())
        binding.tvStatus.setText(R.string.status_empty)
        Toast.makeText(this, R.string.msg_cleared, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        imageAnalysis?.clearAnalyzer()
        cameraProvider?.unbindAll()
        imageAnalysis = null
        if (this::textAnalyzer.isInitialized) {
            textAnalyzer.close()
        }
        if (this::cameraExecutor.isInitialized) {
            cameraExecutor.shutdown()
        }
        super.onDestroy()
    }

    companion object {
        private const val TAG = "MainActivity"
    }
}
