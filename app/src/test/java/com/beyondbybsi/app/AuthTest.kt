package com.beyondbybsi.app

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthTest {
    @Test
    fun acceptsHardcodedTestingAccount() {
        assertTrue(isValidCredentials("CarlitaAman01", "4manBgt!"))
    }

    @Test
    fun rejectsInvalidCredentials() {
        assertFalse(isValidCredentials("CarlitaAman01", "wrong"))
        assertFalse(isValidCredentials("other", "4manBgt!"))
    }
}
