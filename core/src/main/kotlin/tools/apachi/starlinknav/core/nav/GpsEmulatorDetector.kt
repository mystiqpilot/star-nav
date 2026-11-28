package tools.apachi.starlinknav.core.nav

/**
 * Finds a dish whose GPS receiver is fed by a GPS emulator (a module that gives it an emulated signal): `gps_valid`
 * stays false, `inhibit_gps` false and `gps_sats` is the same count for good (10 in the recordings), while a jammed
 * receiver shows 0-3 and a real one changes its count. [present] turns on once the statuses have shown exactly that,
 * without interruption, for [afterS] seconds; any other status starts the count again, and so does a gap of more than
 * [gapS] between statuses while it is not yet established. A failed call says nothing, and once established a gap
 * (the phone off the dish's Wi-Fi for a while) does not end it: the emulator is part of the dish, so the label stays
 * as long as the next status shows the same count. An outside signal the dish rejects (a spoofer with a fixed
 * constellation) looks the same from here; the app's words say so. The dish's position then comes from the Starlink
 * link alone (about ±85 m).
 */
class GpsEmulatorDetector(
    private val afterS: Double = 120.0,
    private val minSats: Int = 4,
    private val gapS: Double = 30.0,
) {
    /** Start of the current uninterrupted stretch (s), null when the last status did not fit the rule. */
    private var sinceS: Double? = null
    private var lastS = 0.0
    private var stretchSats: Int? = null

    /** An emulator is present: the rule has held for [afterS] seconds. */
    var present = false
        private set

    /** The constant satellite count while [present], else null. */
    val sats: Int? get() = if (present) stretchSats else null

    /** One dish status at [tS] seconds (any monotonic clock); all fields null = the call failed (it says nothing). Returns [present]. */
    fun onStatus(tS: Double, gpsValid: Boolean?, inhibitGps: Boolean?, sats: Int?): Boolean {
        if (gpsValid == null && inhibitGps == null && sats == null) return present
        val fits = gpsValid == false && inhibitGps == false && sats != null && sats >= minSats
        if (!fits) {
            restart()
        } else if (sinceS == null || sats != stretchSats) {
            restart()
            sinceS = tS
            stretchSats = sats
        } else if (!present && tS - lastS > gapS) {
            sinceS = tS
        }
        lastS = tS
        present = present || (sinceS?.let { tS - it >= afterS } ?: false)
        return present
    }

    private fun restart() {
        sinceS = null
        stretchSats = null
        present = false
    }

    fun reset() {
        restart()
        lastS = 0.0
    }
}
