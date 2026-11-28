package tools.apachi.starlinknav.core.nav

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DishReachTrackerTest {
    @Test
    fun reachedOrNoStatusIsNull() {
        val t = DishReachTracker()
        assertNull(t.unreachableS(10.0))
        t.onStatus(1.0, true)
        assertNull(t.unreachableS(10.0))
        assertFalse(t.isLong(1000.0))
    }

    @Test
    fun longAfterTwoMinutes() {
        val t = DishReachTracker()
        t.onStatus(0.0, true)
        t.onStatus(1.0, false)
        t.onStatus(60.0, false)
        assertEquals(118.0, t.unreachableS(119.0))
        assertFalse(t.isLong(120.0))
        assertTrue(t.isLong(122.0))
    }

    @Test
    fun successResets() {
        val t = DishReachTracker()
        t.onStatus(0.0, false)
        assertTrue(t.isLong(200.0))
        t.onStatus(201.0, true)
        assertNull(t.unreachableS(202.0))
        t.onStatus(210.0, false)
        assertEquals(5.0, t.unreachableS(215.0))
    }

    @Test
    fun floorShortensTheCount() {
        val t = DishReachTracker()
        t.onStatus(0.0, false)
        assertEquals(40.0, t.unreachableS(100.0, sinceFloorS = 60.0))
        assertFalse(t.isLong(130.0, 60.0))
        assertTrue(t.isLong(130.0, 0.0))
    }
}
