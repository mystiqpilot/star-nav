package tools.apachi.starlinknav.core.nav

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GpsEmulatorDetectorTest {
    private fun GpsEmulatorDetector.run(from: Int, to: Int, valid: Boolean = false, inhibit: Boolean = false, sats: (Int) -> Int = { 10 }): Boolean {
        var r = present
        for (t in from..to) r = onStatus(t.toDouble(), valid, inhibit, sats(t))
        return r
    }

    @Test
    fun constantCountForTwoMinutes() {
        val d = GpsEmulatorDetector()
        assertFalse(d.run(0, 119))
        assertNull(d.sats)
        assertTrue(d.run(120, 121))
        assertEquals(10, d.sats)
    }

    @Test
    fun changingCountNeverCounts() {
        val d = GpsEmulatorDetector()
        assertFalse(d.run(0, 600) { if (it % 2 == 0) 10 else 11 })
        assertFalse(d.run(601, 1200) { listOf(10, 11, 10)[it % 3] })
    }

    @Test
    fun jammedReceiverIsNotAnEmulator() {
        val d = GpsEmulatorDetector()
        assertFalse(d.run(0, 600) { 0 })
        assertFalse(d.run(601, 1200) { 3 })
    }

    @Test
    fun validFixClears() {
        val d = GpsEmulatorDetector()
        assertTrue(d.run(0, 130))
        assertFalse(d.onStatus(131.0, true, false, 10))
        assertNull(d.sats)
        assertFalse(d.run(132, 240))
        assertTrue(d.run(241, 252))
    }

    @Test
    fun inhibitedNeverCounts() {
        assertFalse(GpsEmulatorDetector().run(0, 600, inhibit = true))
    }

    @Test
    fun aFailedCallSaysNothing() {
        val d = GpsEmulatorDetector()
        d.run(0, 100)
        assertFalse(d.onStatus(101.0, null, null, null))
        assertTrue(d.run(102, 121), "the count went on through the failed call")
        assertTrue(d.onStatus(122.0, null, null, null), "and a failed call does not take the label away")
        assertEquals(10, d.sats)
    }

    @Test
    fun aGapRestartsTheCountOnlyBeforeItIsEstablished() {
        val d = GpsEmulatorDetector()
        d.run(0, 100)
        // 60 s without a status before the two minutes are full: not uninterrupted, the count starts again
        assertFalse(d.onStatus(160.0, false, false, 10))
        assertFalse(d.run(161, 279))
        assertTrue(d.run(280, 281))
        // established: the phone was off the dish's Wi-Fi for five minutes, the same dish is back with the same count
        assertTrue(d.onStatus(600.0, false, false, 10))
        assertEquals(10, d.sats)
        // ... while another count after the gap starts afresh
        assertFalse(d.onStatus(900.0, false, false, 12))
        assertNull(d.sats)
    }
}
