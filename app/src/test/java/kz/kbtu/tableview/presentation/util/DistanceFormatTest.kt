package kz.kbtu.tableview.presentation.util

import org.junit.Assert.assertEquals
import org.junit.Test

class DistanceFormatTest {

    @Test
    fun `under one kilometre is shown in metres`() {
        assertEquals("850 m", formatDistance(0.85))
        assertEquals("0 m", formatDistance(0.0))
    }

    @Test
    fun `up to 100 km has one decimal`() {
        assertEquals("3.4 km", formatDistance(3.42))
        assertEquals("1.0 km", formatDistance(1.0))
    }

    @Test
    fun `far away is rounded to whole kilometres`() {
        assertEquals("250 km", formatDistance(250.4))
    }
}
