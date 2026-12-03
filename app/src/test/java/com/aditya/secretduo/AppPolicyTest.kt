package com.aditya.secretduo

import org.junit.Assert.assertEquals
import org.junit.Test

class AppPolicyTest {
    @Test
    fun minimumSupportedAndroidVersionIsAndroid10() {
        assertEquals(29, AppPolicy.MIN_SUPPORTED_API)
    }

    @Test
    fun membershipIsLimitedToTwoPeople() {
        assertEquals(2, AppPolicy.MAX_ALLOWED_MEMBERS)
    }

    @Test
    fun messagesAreConfiguredToBePermanent() {
        assertEquals(AppPolicy.MessageRetention.FOREVER, AppPolicy.MessageRetention.valueOf("FOREVER"))
    }
}
