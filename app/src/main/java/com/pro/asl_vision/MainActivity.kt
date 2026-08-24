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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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

    var handLandmarkerHelper by remember {
        mutableStateOf<HandLandmarkerHelper?>(null)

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
            modifier = Modifier
                .fillMaxSize()
        ) {
            //----Camara----

            AndroidView(
                factory = { ctx ->

                    val previewView =
                        PreviewView(ctx)

                    val helper =
                        HandLandmarkerHelper(
                            ctx
                        ) { result ->

                            translatedText = result
                        }

                    handLandmarkerHelper = helper

                    val cameraManager =
                        CameraManager(
                            ctx,
                            helper
                        )

                    cameraManager.startCamera(
                        previewView
                    )

                    previewView
                },

                modifier = Modifier.fillMaxSize()
            )
            // Nombre de la ventana
            Text(
                text = "ASL Traductor",

                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 40.dp),

                fontSize = 28.sp
            )

            // Texto luego de ser traducido
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        bottom = 100.dp
                    )
            ) {

                Text(
                    text = if (translatedText.isEmpty()) {
                        "Haz una seña..."
                    } else {
                        translatedText
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),

                    fontSize = 32.sp
                )
            }

            //Boton para limpiar
            Button(
                onClick = {

                    handLandmarkerHelper?.clearText()

                },

                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 25.dp)
            ) {

                Text(
                    text = "🗑 Limpiar"
                )
            }
        }
    }
}