package com.facerigmobile

import androidx.compose.ui.geometry.Offset

data class AvatarPose(
    val joints: Map<String, Offset>,
    val facePoints: List<Offset>,
    val leftHandPoints: List<Offset>,
    val rightHandPoints: List<Offset>
)

object LandmarkMapper {

    fun map(result: TrackingResult, screenW: Float, screenH: Float): AvatarPose {
        val joints = mutableMapOf<String, Offset>()
        val facePoints = mutableListOf<Offset>()
        val leftHand = mutableListOf<Offset>()
        val rightHand = mutableListOf<Offset>()

        result.pose?.landmarks()?.firstOrNull()?.let { landmarks ->
            val names = listOf(
                "nose","left_eye","right_eye","left_ear","right_ear",
                "left_shoulder","right_shoulder","left_elbow","right_elbow",
                "left_wrist","right_wrist","left_hip","right_hip",
                "left_knee","right_knee","left_ankle","right_ankle"
            )
            landmarks.forEachIndexed { i, lm ->
                if (i < names.size) {
                    joints[names[i]] = Offset(lm.x() * screenW, lm.y() * screenH)
                }
            }
        }

        result.face?.faceLandmarks()?.firstOrNull()?.let { landmarks ->
            landmarks.forEach { lm ->
                facePoints.add(Offset(lm.x() * screenW, lm.y() * screenH))
            }
        }

        result.hands?.landmarks()?.forEachIndexed { i, landmarks ->
            val handedness = result.hands.handedness().getOrNull(i)
                ?.firstOrNull()?.categoryName() ?: "Right"
            val points = landmarks.map { lm ->
                Offset(lm.x() * screenW, lm.y() * screenH)
            }
            if (handedness == "Left") leftHand.addAll(points)
            else rightHand.addAll(points)
        }

        return AvatarPose(joints, facePoints, leftHand, rightHand)
    }
}
