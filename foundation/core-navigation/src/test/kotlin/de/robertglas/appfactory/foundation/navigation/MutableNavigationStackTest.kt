package de.robertglas.appfactory.foundation.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MutableNavigationStackTest {
    @Test
    fun pushAndPopMaintainExpectedCurrentEntry() {
        val start = NavigationEntry("home")
        val stack = MutableNavigationStack(start)

        stack.push(NavigationEntry("settings"))
        assertEquals("settings", stack.current?.route)
        assertTrue(stack.pop())
        assertEquals("home", stack.current?.route)
    }

    @Test
    fun popReturnsFalseAtRoot() {
        val stack = MutableNavigationStack(NavigationEntry("home"))

        assertFalse(stack.pop())
        assertEquals("home", stack.current?.route)
    }

    @Test
    fun replaceRootResetsBackstack() {
        val stack = MutableNavigationStack(NavigationEntry("home"))
        stack.push(NavigationEntry("details"))

        stack.replaceRoot(NavigationEntry("onboarding"))

        assertEquals(listOf("onboarding"), stack.backstack.value.map { it.route })
    }
}
