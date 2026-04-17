package com.facerigmobile

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarker
import com.google.mediapipe.tasks.vision.facelandmarker.FaceLandmarkerResult
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult
import com.google.mediapipe.framework.image.BitmapImageBuilder

data class TrackingResult(
    val pose: PoseLandmarkerResult? = null,
    val face: FaceLandmarkerResult? = null,
    val hands: HandLandmarkerResult? = null
)

class BodyTracker(private val context: Context) {

    private var poseLandmarker: PoseLandmarker? = null
    private var faceLandmarker: FaceLandmarker? = null
    private var handLandmarker: HandLandmarker? = null

    var onResult: ((TrackingResult) -> Unit)? = null

    private var latestPose: PoseLandmarkerResult? = null
    private var latestFace: FaceLandmarkerResult? = null
    private var latestHands: HandLandmarkerResult? = null

    fun setup() {
        setupPose()
        setupFace()
        setupHands()
    }

    private fun setupPose() {
        val options = PoseLandmarker.PoseLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath("pose_landmarker_lite.task")
                    .build()
            )
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setResultListener { result, _ ->
                latestPose = result
                emitResult()
            }
            .setNumPoses(1)
            .build()
        poseLandmarker = PoseLandmarker.createFromOptions(context, options)
    }

    private fun setupFace() {
        val options = FaceLandmarker.FaceLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath("face_landmarker.task")
                    .build()
            )
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setResultListener { result, _ ->
                latestFace = result
                emitResult()
            }
            .setNumFaces(1)
            .build()
        faceLandmarker = FaceLandmarker.createFromOptions(context, options)
    }

    private fun setupHands() {
        val options = HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath("hand_landmarker.task")
                    .build()
            )
            .setRunningMode(RunningMode.LIVE_STREAM)
            .setResultListener { result, _ ->
                latestHands = result
                emitResult()
            }
            .setNumHands(2)
            .build()
        handLandmarker = HandLandmarker.createFromOptions(context, options)
    }

    private fun emitResult() {
        onResult?.invoke(
            TrackingResult(
                pose = latestPose,
                face = latestFace,
                hands = latestHands
            )
        )
    }

    fun processFrame(bitmap: Bitmap, timestamp: Long) {
        val mpImage = BitmapImageBuilder(bitmap).build()
        poseLandmarker?.detectAsync(mpImage, timestamp)
        faceLandmarker?.detectAsync(mpImage, timestamp)
        handLandmarker?.detectAsync(mpImage, timestamp)
    }

    fun close() {
        poseLandmarker?.close()
        faceLandmarker?.close()
        handLandmarker?.close()
    }
}
