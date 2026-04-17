package com.facerigmobile

import android.graphics.Bitmap
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.util.concurrent.Executors

@androidx.compose.runtime.Composable
fun TrackingScreen() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var avatarPose by remember { mutableStateOf<AvatarPose?>(null) }
    var screenW by remember { mutableStateOf(1f) }
    var screenH by remember { mutableStateOf(1f) }

    val tracker = remember {
        BodyTracker(context).also { it.setup() }
    }

    DisposableEffect(Unit) {
        onDispose { tracker.close() }
    }

    tracker.onResult = { result ->
        avatarPose = LandmarkMapper.map(result, screenW, screenH)
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        // Camera preview (hidden behind avatar)
        AndroidView(
            factory = { ctx ->
                PreviewView(ctx).also { previewView ->
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build()
                            .also { it.setSurfaceProvider(previewView.surfaceProvider) }

                        val executor = Executors.newSingleThreadExecutor()
                        val analysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()

                        analysis.setAnalyzer(executor) { imageProxy ->
                            val bitmap = imageProxy.toBitmap()
                            tracker.processFrame(bitmap, imageProxy.imageInfo.timestamp)
                            imageProxy.close()
                        }

                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            CameraSelector.DEFAULT_FRONT_CAMERA,
                            preview,
                            analysis
                        )
                    }, ContextCompat.getMainExecutor(ctx))
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Avatar canvas on top
        Canvas(modifier = Modifier.fillMaxSize()) {
            screenW = size.width
            screenH = size.height
            avatarPose?.let { drawAvatar(it) }
        }
    }
}
