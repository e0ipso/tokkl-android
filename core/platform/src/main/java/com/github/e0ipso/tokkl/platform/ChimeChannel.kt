package com.github.e0ipso.tokkl.platform

/**
 * The running timer chime's notification channel. The notification feature creates it, and
 * Settings reads its importance to tell the user when the chime cannot sound.
 */
object ChimeChannel {
    const val ID = "running_timer_chime"
}
