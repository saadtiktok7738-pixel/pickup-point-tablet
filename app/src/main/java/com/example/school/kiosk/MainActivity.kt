package com.example.school.kiosk

import android.Manifest
import android.app.AlertDialog
import android.graphics.Bitmap
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.facesdk.facerecognitionsdk.kit.CameraFrameUtils
import com.facesdk.facerecognitionsdk.kit.FaceEngine
import com.facesdk.facerecognitionsdk.kit.FaceGallery
import com.facesdk.facerecognitionsdk.kit.IdentifyOutcome

class MainActivity : AppCompatActivity() {
    private lateinit var preview: PreviewView
    private lateinit var banner: TextView
    private val capture = ImageCapture.Builder().build()
    private val controller = KioskController { _, text -> banner.text = text }

    private val askCamera = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) bindCamera() else banner.text = "Camera permission is needed"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        preview = PreviewView(this)
        banner = TextView(this).apply { textSize = 34f; setPadding(40, 60, 40, 40); text = "School pickup" }
        setContentView(FrameLayout(this).apply {
            addView(preview, FrameLayout.LayoutParams(-1, -1))
            addView(banner, FrameLayout.LayoutParams(-1, -2))
            setOnClickListener { if (controller.state == KioskController.State.ATTRACT) takeStill() }
            setOnLongClickListener { askOperator(); true }
        })
        controller.start()
        askCamera.launch(Manifest.permission.CAMERA)
    }

    private fun bindCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val provider = future.get()
            val use = Preview.Builder().build().also { it.setSurfaceProvider(preview.surfaceProvider) }
            provider.unbindAll()
            provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, use, capture)
        }, ContextCompat.getMainExecutor(this))
    }

    private fun takeStill() {
        controller.capturing()
        capture.takePicture(ContextCompat.getMainExecutor(this), object : ImageCapture.OnImageCapturedCallback() {
            override fun onCaptureSuccess(image: ImageProxy) {
                val bitmap = try { CameraFrameUtils.fromImageProxy(image, backCamera = false) } finally { image.close() }
                identify(bitmap)
            }
            override fun onError(exception: ImageCaptureException) = controller.show("Camera error, try again", false)
        })
    }

    private fun identify(bitmap: Bitmap) {
        FaceEngine.worker.execute {
            val gallery = FaceGallery.get(applicationContext)
            val (text, ok) = when (val o = gallery.identify(bitmap, Policy.limits, livenessOn = true)) {
                is IdentifyOutcome.Rejected -> "Could not read a live face" to false
                is IdentifyOutcome.Done -> {
                    val best = o.result.primary?.best
                    if (best != null && Policy.limits.matches(best.similarity)) "Thanks, ${best.name}" to true
                    else "No match" to false
                }
            }
            runOnUiThread { controller.show(text, ok) }
        }
    }

    private fun askOperator() {
        val pin = EditText(this).apply { inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD }
        AlertDialog.Builder(this)
            .setTitle("Operator PIN")
            .setView(pin)
            .setPositiveButton("OK") { _, _ ->
                if (pin.text.toString() == BuildConfig.KIOSK_PIN) { controller.clearFails(); controller.start() }
            }
            .show()
    }
}
