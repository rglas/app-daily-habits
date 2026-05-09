package de.robertglas.appfactory.foundation.result

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AppResultTest {
    @Test
    fun successMapsValue() {
        val result = AppResult.Success(21).map { value -> value * 2 }

        assertEquals(AppResult.Success(42), result)
    }

    @Test
    fun failureDoesNotMapValue() {
        val error = AppError("network", "Request failed")
        val result = AppResult.Failure(error).map { value: Int -> value * 2 }

        assertEquals(AppResult.Failure(error), result)
    }

    @Test
    fun getOrNullReturnsValueOnlyForSuccess() {
        assertEquals("ok", AppResult.Success("ok").getOrNull())
        assertNull(AppResult.Failure(AppError("unknown", "Unknown")).getOrNull())
    }
}

