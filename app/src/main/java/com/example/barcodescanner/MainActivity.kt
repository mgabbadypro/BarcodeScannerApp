package com.example.barcodescanner

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Point
import android.hardware.camera2.CameraCharacteristics
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.util.Size
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.barcodescanner.model.BarcodeResult
import com.google.common.util.concurrent.ListenableFuture
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var scannerOverlay: ScannerOverlayView
    private lateinit var topInfoCard: View
    private lateinit var tvScanStatus: View
    private lateinit var btnFlash: View
    private lateinit var btnSwitchCamera: View
    private lateinit var permissionContainer: View
    private lateinit var btnPermissionGrant: View
    private lateinit var btnPermissionDeny: View

    private var cameraProviderFuture: ListenableFuture<ProcessCameraProvider>? = null
    private var cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private var barcodeScanner: BarcodeScanner? = null
    private var imageAnalysis: ImageAnalysis? = null
    private var currentCameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
    private var isFlashOn = false
    private var isProcessing = false
    private var hasScanned = false

    // Permission request launcher
    private val requestCameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            hidePermissionDialog()
            startCamera()
        } else {
            showPermissionDialog()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
        initBarcodeScanner()
        checkCameraPermission()
    }

    private fun initViews() {
        previewView = findViewById(R.id.previewView)
        scannerOverlay = findViewById(R.id.scannerOverlay)
        topInfoCard = findViewById(R.id.topInfoCard)
        tvScanStatus = findViewById(R.id.tvScanStatus)
        btnFlash = findViewById(R.id.btnFlash)
        btnSwitchCamera = findViewById(R.id.btnSwitchCamera)
        permissionContainer = findViewById(R.id.permissionContainer)
        btnPermissionGrant = findViewById(R.id.btnPermissionGrant)
        btnPermissionDeny = findViewById(R.id.btnPermissionDeny)
    }

    private fun setupClickListeners() {
        btnFlash.setOnClickListener { toggleFlash() }
        btnSwitchCamera.setOnClickListener { switchCamera() }
        btnPermissionGrant.setOnClickListener { openAppSettings() }
        btnPermissionDeny.setOnClickListener { finish() }
    }

    private fun initBarcodeScanner() {
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_QR_CODE,
                Barcode.FORMAT_DATA_MATRIX,
                Barcode.FORMAT_PDF417,
                Barcode.FORMAT_AZTEC,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
                Barcode.FORMAT_CODABAR,
                Barcode.FORMAT_CODE_39,
                Barcode.FORMAT_CODE_93,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_ITF,
            )
            .enableAllPotentialBarcodes()
            .build()

        barcodeScanner = BarcodeScanning.getClient(options)
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            startCamera()
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
            showPermissionDialog()
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun showPermissionDialog() {
        permissionContainer.visibility = View.VISIBLE
        scannerOverlay.stopAnimation()
    }

    private fun hidePermissionDialog() {
        permissionContainer.visibility = View.GONE
        scannerOverlay.resumeAnimation()
    }

    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }

    private fun startCamera() {
        cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture?.addListener({
            val cameraProvider = cameraProviderFuture?.get()
            bindCameraUseCases(cameraProvider!!)
        }, ContextCompat.getMainExecutor(this))
    }

    private fun bindCameraUseCases(cameraProvider: ProcessCameraProvider) {
        // Preview
        val preview = Preview.Builder()
            .setTargetRotation(previewView.display.rotation)
            .build()
            .also { it.setSurfaceProvider(previewView.surfaceProvider) }

        // Image Analysis for barcode scanning
        imageAnalysis = ImageAnalysis.Builder()
            .setTargetRotation(previewView.display.rotation)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .setTargetResolution(Size(1280, 720))
            .build()
            .also {
                it.setAnalyzer(cameraExecutor, BarcodeAnalyzer())
            }

        // Camera Selector
        val cameraSelector = currentCameraSelector

        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                this as LifecycleOwner,
                cameraSelector,
                preview,
                imageAnalysis
            )
        } catch (e: Exception) {
            Log.e("BarcodeScanner", "Camera binding failed", e)
            runOnUiThread {
                Toast.makeText(this, getString(R.string.error_camera_unavailable), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private inner class BarcodeAnalyzer : ImageAnalysis.Analyzer {
        override fun analyze(imageProxy: ImageProxy) {
            if (isProcessing || hasScanned) {
                imageProxy.close()
                return
            }

            val mediaImage = imageProxy.image
            if (mediaImage != null) {
                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                isProcessing = true

                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val barcodes = barcodeScanner?.process(image)?.await()
                        if (barcodes != null && barcodes.isNotEmpty()) {
                            val barcode = barcodes[0]
                            hasScanned = true
                            runOnUiThread {
                                onBarcodeDetected(barcode)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("BarcodeScanner", "Barcode processing error", e)
                    } finally {
                        isProcessing = false
                        imageProxy.close()
                    }
                }
            } else {
                imageProxy.close()
            }
        }
    }

    private fun onBarcodeDetected(barcode: Barcode) {
        scannerOverlay.stopAnimation()
        vibrate()
        updateScanStatus(getString(R.string.scan_success))

        val result = BarcodeResult.fromBarcode(barcode)

        val intent = Intent(this, ResultActivity::class.java).apply {
            putExtra("barcode_result", result)
        }
        startActivity(intent)
        overridePendingTransition(R.anim.slide_in_up, R.anim.slide_out_up)
    }

    private fun updateScanStatus(message: String) {
        val tvStatus = findViewById<android.widget.TextView>(R.id.tvScanStatus)
        tvStatus.text = message
        tvStatus.visibility = View.VISIBLE
    }

    private fun toggleFlash() {
        // Flash control would require Camera2 interop
        // For simplicity, we'll show a toast
        isFlashOn = !isFlashOn
        val iconRes = if (isFlashOn) R.drawable.ic_flash_on else R.drawable.ic_flash_off
        (btnFlash as com.google.android.material.button.MaterialButton).setIconResource(iconRes)
        Toast.makeText(this, if (isFlashOn) getString(R.string.flash_on) else getString(R.string.flash_off), Toast.LENGTH_SHORT).show()
    }

    private fun switchCamera() {
        currentCameraSelector = if (currentCameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }
        cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture?.addListener({
            val cameraProvider = cameraProviderFuture?.get()
            bindCameraUseCases(cameraProvider!!)
        }, ContextCompat.getMainExecutor(this))
    }

    private fun vibrate() {
        val vibrator = getSystemService(VIBRATOR_SERVICE) as android.os.Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(android.os.VibrationEffect.createOneShot(50, android.os.VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }

    override fun onResume() {
        super.onResume()
        if (hasScanned) {
            hasScanned = false
            isProcessing = false
            scannerOverlay.resumeAnimation()
            updateScanStatus("")
        }
    }

    override fun onPause() {
        super.onPause()
        scannerOverlay.stopAnimation()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
        barcodeScanner?.close()
    }
}
