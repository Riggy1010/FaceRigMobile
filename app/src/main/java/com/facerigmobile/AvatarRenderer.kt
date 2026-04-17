package com.facerigmobile

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

val BONE_COLOR = Color(0xFF00FFFF)
val FACE_COLOR = Color(0xFFFF00FF)
val HAND_COLOR = Color(0xFFFFFF00)
val JOINT_COLOR = Color.White

val BODY_BONES = listOf(
    "left_shoulder" to "right_shoulder",
    "left_shoulder" to "left_elbow",
    "left_elbow" to "left_wrist",
    "right_shoulder" to "right_elbow",
    "right_elbow" to "right_wrist",
    "left_shoulder" to "left_hip",
    "right_shoulder" to "right_hip",
    "left_hip" to "right_hip",
    "left_hip" to "left_knee",
    "left_knee" to "left_ankle",
    "right_hip" to "right_knee",
    "right_knee" to "right_ankle"
)

val HAND_BONES = listOf(
    0 to 1, 1 to 2, 2 to 3, 3 to 4,
    0 to 5, 5 to 6, 6 to 7, 7 to 8,
    0 to 9, 9 to 10, 10 to 11, 11 to 12,
    0 to 13, 13 to 14, 14 to 15, 15 to 16,
    0 to 17, 17 to 18, 18 to 19, 19 to 20
)

fun DrawScope.drawAvatar(pose: AvatarPose) {
    // Body bones
    BODY_BONES.forEach { (a, b) ->
        val start = pose.joints[a] ?: return@forEach
        val end = pose.joints[b] ?: return@forEach
        drawLine(BONE_COLOR, start, end, strokeWidth = 4f)
    }

    // Body joints
    pose.joints.values.forEach { joint ->
        drawCircle(JOINT_COLOR, radius = 8f, center = joint)
        drawCircle(BONE_COLOR, radius = 8f, center = joint, style = Stroke(2f))
    }

    // Face outline (every 10th point for performance)
    if (pose.facePoints.isNotEmpty()) {
        pose.facePoints.filterIndexed { i, _ -> i % 10 == 0 }.forEach { pt ->
            drawCircle(FACE_COLOR, radius = 2f, center = pt)
        }
    }

    // Hands
    listOf(pose.leftHandPoints, pose.rightHandPoints).forEach { hand ->
        if (hand.size < 21) return@forEach
        HAND_BONES.forEach { (a, b) ->
            drawLine(HAND_COLOR, hand[a], hand[b], strokeWidth = 3f)
        }
        hand.forEach { pt ->
            drawCircle(JOINT_COLOR, radius = 5f, center = pt)
        }
    }
}
