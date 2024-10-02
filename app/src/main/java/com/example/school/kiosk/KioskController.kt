package com.example.school.kiosk

import android.os.Handler
import android.os.Looper

/** attract -> capturing -> result -> attract, driven by timers so the next guardian never sees the last result. */
class KioskController(private val onChange: (State, String) -> Unit) {
    enum class State { ATTRACT, CAPTURING, RESULT }

    private val handler = Handler(Looper.getMainLooper())
    private var fails = 0
    var state = State.ATTRACT
        private set

    private val resetToAttract = Runnable { move(State.ATTRACT, "Tap to start") }

    fun start() = move(State.ATTRACT, "Tap to start")

    fun capturing() = move(State.CAPTURING, "Look at the camera")

    fun show(text: String, matched: Boolean) {
        fails = if (matched) 0 else fails + 1
        val message = if (!matched && fails >= Policy.MAX_FAILS) "Please see the operator" else text
        move(State.RESULT, message)
        handler.removeCallbacks(resetToAttract)
        handler.postDelayed(resetToAttract, RESULT_MS)
    }

    val needsOperator: Boolean get() = fails >= Policy.MAX_FAILS

    fun clearFails() { fails = 0 }

    private fun move(next: State, text: String) {
        state = next
        onChange(next, text)
    }

    companion object {
        private const val RESULT_MS = 4_000L
    }
}
