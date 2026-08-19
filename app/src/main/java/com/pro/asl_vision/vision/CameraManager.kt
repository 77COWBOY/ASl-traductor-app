package com.pro.asl_vision.vision

import android.content.Context
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat

class CameraManager(
    private val context: Context,
    private val handLandmarkerHelper: HandLandmarkerHelper
) {

    fun startCamera(
        previewView: PreviewView
    ) {

        val cameraProviderFuture =
            ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({

            val cameraProvider =
                cameraProviderFuture.get()

            // -----------------------------
            // PREVIEW
            // -----------------------------

            val preview = Preview.Builder()
                .build()

            preview.surfaceProvider =
                previewView.surfaceProvider


            // -----------------------------
            // IMAGE ANALYSIS
            // -----------------------------

            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(
                    ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST
                )
                .build()

            imageAnalysis.setAnalyzer(
                ContextCompat.getMainExecutor(context)
            ) { imageProxy ->

                handLandmarkerHelper.detectLiveStream(imageProxy)
            }


            // -----------------------------
            // CÁMARA
            // -----------------------------

            val cameraSelector =
                CameraSelector.DEFAULT_FRONT_CAMERA

            cameraProvider.unbindAll()

            cameraProvider.bindToLifecycle(
                context as androidx.lifecycle.LifecycleOwner,
                cameraSelector,
                preview,
                imageAnalysis
            )

        }, ContextCompat.getMainExecutor(context))
    }
}
