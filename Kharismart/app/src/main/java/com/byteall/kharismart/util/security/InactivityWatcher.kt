package com.byteall.kharismart.util.security

import android.os.SystemClock

object InactivityWatcher {
    @Volatile
    var lastInteractionElapsedMs: Long = SystemClock.elapsedRealtime()
        private set

    fun recordInteraction() {
        lastInteractionElapsedMs = SystemClock.elapsedRealtime()
    }
}
