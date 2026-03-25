package au.org.rrr.shared

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class StationTest {

    private val testStation = Station(
        id = "3RRR",
        name = "Triple R",
        streamUrl = "https://stream.rrr.org.au/rrr"
    )

    @Test
    fun stationTitleFormatIsCorrect() {
        val title = formatStationTitle(testStation)
        assertEquals("Triple R (3RRR)", title)
    }

    @Test
    fun stationEquality() {
        val duplicate = testStation.copy()
        assertEquals(testStation, duplicate)
    }

    @Test
    fun stationInequalityOnDifferentId() {
        val other = testStation.copy(id = "PBS")
        assertNotEquals(testStation, other)
    }

    @Test
    fun stationStreamUrlIsNotBlank() {
        assertTrue(testStation.streamUrl.isNotBlank())
    }
}
