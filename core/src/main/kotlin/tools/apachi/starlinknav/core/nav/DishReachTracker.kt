package tools.apachi.starlinknav.core.nav

/**
 * How long the dish has not answered: the time since the first failed status after the last answered one. The app
 * warns when the mock GPS is on and this reaches [afterS], because apps then get no position from it.
 */
class DishReachTracker(val afterS: Double = 120.0) {
    private var firstFailureS: Double? = null

    /** One status call at [tS] seconds (any monotonic clock): [reached] = the device answered. */
    fun onStatus(tS: Double, reached: Boolean) {
        if (reached) firstFailureS = null else if (firstFailureS == null) firstFailureS = tS
    }

    /** Seconds without an answer, counted from the later of the first failure and [sinceFloorS]; null while reached or before any status. */
    fun unreachableS(nowS: Double, sinceFloorS: Double = Double.NEGATIVE_INFINITY): Double? {
        val first = firstFailureS ?: return null
        return nowS - maxOf(first, sinceFloorS)
    }

    /** [unreachableS] has reached [afterS]. */
    fun isLong(nowS: Double, sinceFloorS: Double = Double.NEGATIVE_INFINITY): Boolean =
        (unreachableS(nowS, sinceFloorS) ?: return false) >= afterS

    fun reset() {
        firstFailureS = null
    }
}
