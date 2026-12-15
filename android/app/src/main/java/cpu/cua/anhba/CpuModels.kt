package cpu.cua.anhba

import java.util.Locale
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class PolicyInfo(val path: String) {
    var hwMinFreq: Int? = null
    var hwMaxFreq: Int? = null
    var minFreq: Int? = null
    var maxFreq: Int? = null
    val availableFreqs = ArrayList<Int>()

    fun addAvailableFreq(freq: Int) {
        if (freq > 0 && !availableFreqs.contains(freq)) {
            availableFreqs.add(freq)
            availableFreqs.sort()
        }
    }

    fun clampAndSnapMax(targetMax: Int): Int {
        val mx = maxFreq
        val mn = minFreq
        if (mx != null && targetMax >= mx) return mx
        if (mn != null && targetMax <= mn) return mn
        return snapToAvailable(targetMax)
    }

    fun clampAndSnapMin(targetMin: Int, targetMax: Int): Int {
        val mn = minFreq
        val mx = maxFreq
        if (mn != null && targetMin <= mn) return min(mn, targetMax)
        if (mx != null && targetMin >= mx) return min(mx, targetMax)
        if (targetMin >= targetMax) return targetMax
        return snapToAvailable(targetMin)
    }

    private fun snapToAvailable(target: Int): Int {
        if (availableFreqs.isEmpty()) return target
        var best = availableFreqs[0]
        var bestDist = abs(target - best)
        for (i in 1 until availableFreqs.size) {
            val f = availableFreqs[i]
            val d = abs(target - f)
            if (d < bestDist) {
                bestDist = d
                best = f
            }
        }
        return best
    }
}

class GpuInfo {
    var type: String? = null
    var name: String = "GPU"
    var path: String = ""
    var devfreqPath: String? = null
    var rawUnitIsMHz: Boolean = false
    var minFreqKHz: Int? = null
    var maxFreqKHz: Int? = null
    var currFreqKHz: Int? = null
    val availableFreqsKHz = ArrayList<Int>()
    val pwrlevelFreqsKHz = ArrayList<Int>()
    val oppIndexByFreqKHz = LinkedHashMap<Int, Int>()

    fun addAvailableFreqKHz(freq: Int) {
        if (freq > 0 && !availableFreqsKHz.contains(freq)) {
            availableFreqsKHz.add(freq)
            availableFreqsKHz.sort()
        }
    }

    fun addPwrlevelFreqKHz(freq: Int) {
        if (freq > 0 && !pwrlevelFreqsKHz.contains(freq)) {
            pwrlevelFreqsKHz.add(freq)
            pwrlevelFreqsKHz.sort()
        }
    }

    fun findKgslPwrLevel(targetKHz: Int): Int {
        val list = if (pwrlevelFreqsKHz.isNotEmpty()) pwrlevelFreqsKHz else availableFreqsKHz
        if (list.isEmpty()) return -1
        var bestIdx = 0
        var bestDist = abs(targetKHz - list[0])
        for (i in 1 until list.size) {
            val d = abs(targetKHz - list[i])
            if (d < bestDist) {
                bestDist = d
                bestIdx = i
            }
        }
        return (list.size - 1) - bestIdx
    }

    fun clampAndSnap(targetKHz: Int): Int {
        val mx = maxFreqKHz
        val mn = minFreqKHz
        if (mx != null && targetKHz >= mx) return mx
        if (mn != null && targetKHz <= mn) return mn
        if (availableFreqsKHz.isEmpty()) return targetKHz
        var best = availableFreqsKHz[0]
        var bestDist = abs(targetKHz - best)
        for (i in 1 until availableFreqsKHz.size) {
            val f = availableFreqsKHz[i]
            val d = abs(targetKHz - f)
            if (d < bestDist) {
                bestDist = d
                best = f
            }
        }
        return best
    }
}

data class PolicyDetail(
    val name: String,
    val path: String,
    val cpus: String,
    val minFreq: Int?,
    val maxFreq: Int?,
    val currMin: Int?,
    val currMax: Int?
)

data class GpuState(
    val supported: Boolean,
    val name: String,
    val minFrequency: Int?,
    val maxFrequency: Int?,
    val currFrequency: Int?,
    val availableFrequencies: List<Int>
)

data class CpuInfoState(
    val minFrequency: Int?,
    val maxFrequency: Int?,
    val currMinFrequency: Int?,
    val currMaxFrequency: Int?,
    val logicalCores: Int,
    val availableFrequencies: List<Int>,
    val clusterLines: List<String>,
    val policies: List<PolicyDetail>,
    val gpu: GpuState
)

data class ApplyResult(
    val success: Boolean,
    val clusterLines: List<String>,
    val appliedGpuFreq: Int?,
    val message: String
)

object FreqMath {
    fun calcFrequency(
        minFreq: Int?,
        maxFreq: Int?,
        available: List<Int>?,
        percentage: Float,
        stepKHz: Int = 50000
    ): Int? {
        if (minFreq == null || maxFreq == null) return null
        val clamped = percentage.coerceIn(0f, 1f)
        if (clamped <= 0.001f) return minFreq
        if (clamped >= 0.999f) return maxFreq

        val target = (minFreq + (maxFreq - minFreq).toDouble() * clamped).roundToInt()

        if (available != null && available.size >= 2) {
            var closest = available[0]
            var bestDist = abs(target - closest)
            for (i in 1 until available.size) {
                val f = available[i]
                val d = abs(target - f)
                if (d < bestDist) {
                    bestDist = d
                    closest = f
                }
            }
            return closest.coerceIn(minFreq, maxFreq)
        }

        val snapped = ((target.toDouble() / stepKHz).roundToInt() * stepKHz)
        return snapped.coerceIn(minFreq, maxFreq)
    }

    fun calcCurrentPercent(minFreq: Int?, maxFreq: Int?, currentFreq: Int?): Float {
        if (minFreq == null || maxFreq == null || currentFreq == null) return 0f
        val diff = maxFreq - minFreq
        if (diff <= 0) return 0f
        return ((currentFreq - minFreq).toFloat() / diff.toFloat()).coerceIn(0f, 1f)
    }

    fun formatKHz(freq: Int?): String {
        return if (freq == null) "Unknown" else "$freq KHz"
    }

    fun formatGpuMHz(freqKHz: Int?): String {
        return if (freqKHz == null) "Unknown" else "${(freqKHz / 1000.0).roundToInt()} MHz"
    }

    fun formatGHz(freqKHz: Int): String {
        return String.format(Locale.GERMAN, "%.2f", freqKHz / 1_000_000.0)
    }
}
