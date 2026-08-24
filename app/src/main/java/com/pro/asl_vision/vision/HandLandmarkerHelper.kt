package com.pro.asl_vision.vision

import android.R
import com.pro.asl_vision.ml.ASLClassifier
import android.content.Context
import android.gesture.Prediction
import android.graphics.Bitmap
import android.graphics.BitmapFactory.decodeByteArray
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.graphics.Rect
import android.graphics.YuvImage
import android.util.Log
import android.util.Log.d
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import java.io.ByteArrayOutputStream

class HandLandmarkerHelper(
    private val context: Context,
    private val onPrediction: (String) -> Unit
) {

    private var handLandmarker: HandLandmarker? = null

    private val aslClassifier: ASLClassifier
    private val predictionStabilizer= PredictionStabilizer()

    // implementacion de TextBuilder
    private val textBuilder = TextBuilder()

    init {
        aslClassifier = ASLClassifier(context)
        setup()
    }

    private fun setup() {

        val baseOptions = BaseOptions.builder()
            .setModelAssetPath("hand_landmarker.task")
            .build()

        val options =
            HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setNumHands(2)
                .setMinHandDetectionConfidence(0.5f)
                .setMinHandPresenceConfidence(0.5f)
                .setMinTrackingConfidence(0.5f)
                .setResultListener { result, image ->
                    onResults(result)
                }
                .setErrorListener { error ->
                    Log.e(
                        "HandLandmarker",
                        "Error: ${error.message}"
                    )
                }
                .build()


        handLandmarker =
            HandLandmarker.createFromOptions(
                context,
                options
            )
    }

    fun detectLiveStream(
        imageProxy: ImageProxy
    ) {

        d(
            "HandLandmarker",
            "Recibí frame: ${imageProxy.width}x${imageProxy.height}"
        )

        try {

            val bitmap =
                imageProxyToBitmap(imageProxy)

            d(
                "HandLandmarker",
                "Bitmap: ${bitmap?.width}x${bitmap?.height}"
            )

            if (bitmap != null) {

                val matrix = Matrix()

                matrix.postRotate(
                    imageProxy.imageInfo.rotationDegrees.toFloat()
                )

                val rotatedBitmap =
                    Bitmap.createBitmap(
                        bitmap,
                        0,
                        0,
                        bitmap.width,
                        bitmap.height,
                        matrix,
                        true
                    )

                d(
                    "HandLandmarker",
                    "Bitmap rotado correctamente"
                )

                val mpImage =
                    BitmapImageBuilder(rotatedBitmap)
                        .build()

                d(
                    "HandLandmarker",
                    "MPImage creado correctamente"
                )

                val timestamp =
                    System.currentTimeMillis()

                handLandmarker?.detectAsync(
                    mpImage,
                    timestamp
                )

                d(
                    "HandLandmarker",
                    "Frame enviado a MediaPipe"
                )
            }

        } catch (e: Exception) {

            Log.e(
                "HandLandmarker",
                "ERROR procesando frame",
                e
            )

        } finally {

            imageProxy.close()
        }
    }

    @OptIn(ExperimentalGetImage::class)
    private fun imageProxyToBitmap(
        imageProxy: ImageProxy
    ): Bitmap? {

        val image = imageProxy.image ?: return null

        return try {

            val yBuffer = image.planes[0].buffer
            val uBuffer = image.planes[1].buffer
            val vBuffer = image.planes[2].buffer

            val ySize = yBuffer.remaining()
            val uSize = uBuffer.remaining()
            val vSize = vBuffer.remaining()

            val nv21 = ByteArray(
                ySize + uSize + vSize
            )

            yBuffer.get(
                nv21,
                0,
                ySize
            )

            vBuffer.get(
                nv21,
                ySize,
                vSize
            )

            uBuffer.get(
                nv21,
                ySize + vSize,
                uSize
            )

            val yuvImage = YuvImage(
                nv21,
                ImageFormat.NV21,
                image.width,
                image.height,
                null
            )

            val out = ByteArrayOutputStream()

            yuvImage.compressToJpeg(
                Rect(
                    0,
                    0,
                    image.width,
                    image.height
                ),
                100,
                out
            )

            val imageBytes = out.toByteArray()

            decodeByteArray(
                imageBytes,
                0,
                imageBytes.size
            )

        } catch (e: Exception) {

            Log.e(
                "HandLandmarker",
                "Error convirtiendo YUV a Bitmap",
                e
            )

            null
        }
    }
    private fun onResults(
        result: HandLandmarkerResult
    ) {

        if (result.landmarks().isEmpty()) {

            d(
                "ASL",
                "No se detectó ninguna mano"
            )

            return
        }

        val hand =
            result.landmarks()[0]

        d(
            "ASL",
            "MANO DETECTADA - landmarks: ${hand.size}"
        )


        val features =
            LandmarkProcessor.process(hand)

        d(
            "ASL",
            "Features generadas: ${features.size}"
        )

        //42 features modelo ONNX

        try {

            val prediction =
                aslClassifier.predict(features)

            d(
                "ASL",
                "PREDICCION: $prediction"
            )
            val stablePrediction = predictionStabilizer.process(prediction)
            onPrediction(prediction)

            if (stablePrediction != null){
                d(
                    "ASL","________Prediccion Estabilizada ___________ $stablePrediction"
                )
                val currentText = textBuilder.processPrediction(stablePrediction)

                Log.d("ASL", "TEXTO: $currentText")

                onPrediction(currentText)
            }

        } catch (e: Exception) {

            Log.e(
                "ASL",
                "Error realizando predicción",
                e
            )
        }
    }
    fun clearText(){
        textBuilder.clear()

        onPrediction("")
    }

    fun close() {

        handLandmarker?.close()

        handLandmarker = null
    }


}