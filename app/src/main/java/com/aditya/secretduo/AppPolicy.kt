package com.aditya.secretduo

/**
 * Product constraints shared by the app and the trusted backend.
 * The backend must enforce membership; these constants are not a security boundary.
 */
object AppPolicy {
    const val MIN_SUPPORTED_API = 29
    const val MAX_ALLOWED_MEMBERS = 2
    const val CHAT_ID = "duo"

    enum class MessageRetention {
        FOREVER
    }
}
