package com.pro.asl_vision

import androidx.compose.ui.viewinterop.AndroidView
import com.pro.asl_vision.vision.CameraManager
import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pro.asl_vision.vision.HandLandmarkerHelper

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CameraScreen()
        }
    }
}

@Composable
fun CameraScreen() {

    val context = LocalContext.current

    var translatedText by remember {
        mutableStateOf("...")
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->

            hasCameraPermission = granted
        }

    LaunchedEffect(Unit) {

        if (!hasCameraPermission) {

            permissionLauncher.launch(
                Manifest.permission.CAMERA
            )
        }
    }

    if (hasCameraPermission) {

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            AndroidView(
                factory = { ctx ->

                    val previewView =
                        PreviewView(ctx)

                    val handLandmarkerHelper =
                        HandLandmarkerHelper(
                            ctx
                        ) { result ->

                            translatedText = result
                        }

                    val cameraManager =
                        CameraManager(
                            ctx,
                            handLandmarkerHelper
                        )

                    cameraManager.startCamera(
                        previewView
                    )

                    previewView
                },

                modifier = Modifier.fillMaxSize()
            )

            Text(
                text = translatedText,

                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(48.dp),


                fontSize = 48.sp


            )
        }

    } else {

        Text(
            text = "Se necesita permiso para utilizar la cámara"
        )
    }
}