package de.robertglas.appfactory.foundation.model

import org.junit.Assert.assertEquals
import org.junit.Test

class IdsTest {
    @Test
    fun wrapsAppIdValue() {
        assertEquals("app-1", AppId("app-1").value)
    }

    @Test
    fun wrapsUserIdValue() {
        assertEquals("user-1", UserId("user-1").value)
    }
}
