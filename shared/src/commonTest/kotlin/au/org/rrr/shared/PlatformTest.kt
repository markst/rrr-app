package au.org.rrr.shared

import kotlin.test.Test
import kotlin.test.assertTrue

class PlatformTest {

    @Test
    fun platformNameIsNotBlank() {
        val platform = Platform()
        assertTrue(platform.name.isNotBlank(), "Platform name should not be blank")
    }

    @Test
    fun greetingContainsPlatformName() {
        val platform = Platform()
        val message = greeting()
        assertTrue(message.contains(platform.name), "Greeting should contain the platform name")
    }

    @Test
    fun greetingIsNotEmpty() {
        assertTrue(greeting().isNotEmpty(), "Greeting should not be empty")
    }
}
