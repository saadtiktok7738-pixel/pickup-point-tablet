package com.example.school.kiosk

import com.facesdk.facerecognitionsdk.kit.FaceLimits

/**
 * School pickup: the numbers that decide what counts as a pass.
 * These are starting points. Tune them on photos from the devices you will really use.
 */
object Policy {
    const val MATCH = 0.85f
    const val LIVENESS = 0.60f
    const val COOLDOWN_SEC = 12
    const val MAX_FAILS = 2
    const val FRAME_GAP_MS = 600L
    const val NOUN = "guardian"
    const val ID_LABEL = "child's class"

    val limits = FaceLimits(match = MATCH, liveness = LIVENESS)
}
