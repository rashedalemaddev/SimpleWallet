package com.uaeaa.rashedalemadsimplewallet.feature.auth.domain

import org.junit.Assert.assertFalse
import org.junit.Test

class CredentialsTest {

    @Test
    fun `toString does not reveal the password`() {
        val text = Credentials(email = "user@example.com", password = "hunter2").toString()

        assertFalse(text.contains("hunter2"))
    }
}
