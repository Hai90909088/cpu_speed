package cpu.cua.anhba

import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.util.Collections
import java.util.Locale
import java.util.TreeSet
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class CpuController(private val rootShell: RootShell) {

    companion object {
        private const val CPUFREQ_POLICY_ROOT = "/sys/devices/system/cpu/cpufreq"
    }

    private val cachedPolicies = Collections.synchronizedMap(LinkedHashMap<String, PolicyInfo>())
    @Volatile
    private var cachedGpu: GpuInfo? = null

    private fun extractTrailingInt(name: String): Int {
        val end = name.length
        var start = end
        while (start > 0 && Character.isDigit(name[start - 1])) {
            start--
        }
        if (start == end) return Int.MAX_VALUE
        return name.substring(start, end).toIntOrNull() ?: Int.MAX_VALUE
    }

    private fun getCpuFreqDirs(): List<File> {
        val dirs = ArrayList<File>()
        val policyFiles = File(CPUFREQ_POLICY_ROOT).listFiles()
        if (policyFiles != null) {
            for (f in policyFiles) {
                if (f.isDirectory && f.name.startsWith("policy")) {
                    dirs.add(f)
                }
            }
        }

        if (dirs.isEmpty()) {
            val cpuEntries = File("/sys/devices/system/cpu").listFiles()
            if (cpuEntries != null) {
                for (entry in cpuEntries) {
                    val n = entry.name
                    if (entry.isDirectory && n.startsWith("cpu") && n.length > 3 && Character.isDigit(n[3])) {
                        val freqDir = File(entry, "cpufreq")
                        if (freqDir.exists() && freqDir.isDirectory) {
                            dirs.add(freqDir)
                        }
                    }
                }
            }
        }

        if (dirs.isEmpty()) {
            dirs.add(File("/sys/devices/system/cpu/cpu0/cpufreq"))
        }

        dirs.sortWith { a, b ->
            val nameA = if (a.name == "cpufreq" && a.parentFile != null) a.parentFile!!.name else a.name
            val nameB = if (b.name == "cpufreq" && b.parentFile != null) b.parentFile!!.name else b.name
            val idxA = extractTrailingInt(nameA)
            val idxB = extractTrailingInt(nameB)
            if (idxA != idxB) idxA.compareTo(idxB) else a.absolutePath.compareTo(b.absolutePath)
        }
        return dirs
    }

    private fun readFreqDirect(path: String): Int? {
        return try {
            BufferedReader(FileReader(path)).use { br ->
                br.readLine()?.trim()?.toIntOrNull()
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun readAvailableFreqsDirect(path: String, out: TreeSet<Int>) {
        try {
            BufferedReader(FileReader(path)).use { br ->
                val line = br.readLine() ?: return
                for (tok in line.trim().split(Regex("\\s+"))) {
                    val v = tok.toIntOrNull()
                    if (v != null && v > 0) out.add(v)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun readTimeInStateFreqsDirect(path: String, out: TreeSet<Int>) {
        try {
            BufferedReader(FileReader(path)).use { br ->
                while (true) {
                    val line = br.readLine() ?: break
                    val trimmed = line.trim()
                    if (trimmed.isEmpty()) continue
                    val parts = trimmed.split(Regex("\\s+"))
                    if (parts.isNotEmpty()) {
                        val v = parts[0].toIntOrNull()
                        if (v != null && v > 0) out.add(v)
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun normalizeToKHz(raw: Long): Int? {
        if (raw <= 0L) return null
        if (raw >= 10_000_000L) return (raw / 1000L).toInt()
        if (raw >= 10_000L) return raw.toInt()
        return (raw * 1000L).toInt()
    }

    private fun readNormalizedFreqDirect(path: String): Int? {
        return try {
            BufferedReader(FileReader(path)).use { br ->
                val raw = br.readLine()?.trim()?.toLongOrNull() ?: return null
                normalizeToKHz(raw)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun readNormalizedFreqListDirect(path: String, out: TreeSet<Int>) {
        try {
            BufferedReader(FileReader(path)).use { br ->
                while (true) {
                    val line = br.readLine() ?: break
                    for (tok in line.trim().split(Regex("\\s+"))) {
                        val raw = tok.toLongOrNull() ?: continue
                        val khz = normalizeToKHz(raw)
                        if (khz != null && khz > 0) out.add(khz)
                    }
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun isGpuDevfreqName(name: String): Boolean {
        val lower = name.lowercase(Locale.US)
        return lower.contains("gpu") ||
            lower.contains("kgsl") ||
            lower.contains("mali") ||
            lower.contains("adreno") ||
            lower.contains("xclipse") ||
            lower.contains("immortalis") ||
            lower.contains("pvr") ||
            lower.contains("sgx") ||
            lower.contains("rgx")
    }

    private fun parseMtkOppLines(text: String, gpu: GpuInfo) {
        if (text.isEmpty()) return
        for (rawLine in text.split("\n")) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue
            var oppIdx = -1
            val lb = line.indexOf('[')
            val rb = line.indexOf(']')
            if (lb >= 0 && rb > lb) {
                oppIdx = line.substring(lb + 1, rb).trim().toIntOrNull() ?: -1
            }
            val freqPos = line.indexOf("freq")
            if (freqPos >= 0) {
                val rest = line.substring(freqPos + 4)
                val digits = StringBuilder()
                var started = false
                for (c in rest) {
                    if (c.isDigit()) {
                        digits.append(c)
                        started = true
                    } else if (started) {
                        break
                    }
                }
                if (digits.isNotEmpty()) {
                    val raw = digits.toString().toLongOrNull()
                    val khz = if (raw != null) normalizeToKHz(raw) else null
                    if (khz != null && khz > 0) {
                        gpu.addAvailableFreqKHz(khz)
                        if (oppIdx >= 0 && !gpu.oppIndexByFreqKHz.containsKey(khz)) {
                            gpu.oppIndexByFreqKHz[khz] = oppIdx
                        }
                    }
                }
            }
        }
    }

    private fun detectGpuInfo(): GpuInfo? {
        // 1. Direct check: Qualcomm Adreno (/sys/class/kgsl/kgsl-3d0)
        val kgslDir = File("/sys/class/kgsl/kgsl-3d0")
        if (kgslDir.exists() && kgslDir.isDirectory) {
            val gpu = GpuInfo()
            gpu.type = "kgsl"
            gpu.name = "Adreno (kgsl-3d0)"
            gpu.path = "/sys/class/kgsl/kgsl-3d0/"
            val dfDir = File(kgslDir, "devfreq")
            if (dfDir.exists() && dfDir.isDirectory) {
                gpu.devfreqPath = dfDir.absolutePath + "/"
            }
            val kgslAvail = TreeSet<Int>()
            readNormalizedFreqListDirect(gpu.path + "gpu_available_frequencies", kgslAvail)
            for (f in kgslAvail) {
                gpu.addPwrlevelFreqKHz(f)
                gpu.addAvailableFreqKHz(f)
            }
            val dfPath = gpu.devfreqPath
            if (dfPath != null) {
                val dfAvail = TreeSet<Int>()
                readNormalizedFreqListDirect(dfPath + "available_frequencies", dfAvail)
                for (f in dfAvail) gpu.addAvailableFreqKHz(f)
            }

            val maxF = if (dfPath != null) readNormalizedFreqDirect(dfPath + "max_freq") else null
            var hwMax = readNormalizedFreqDirect(gpu.path + "max_gpuclk")
            if (hwMax == null) hwMax = readNormalizedFreqDirect(gpu.path + "max_clock_mhz")
            var minF = if (dfPath != null) readNormalizedFreqDirect(dfPath + "min_freq") else null
            if (minF == null) minF = readNormalizedFreqDirect(gpu.path + "min_clock_mhz")

            if (gpu.availableFreqsKHz.isNotEmpty()) {
                val first = gpu.availableFreqsKHz.first()
                val last = gpu.availableFreqsKHz.last()
                gpu.minFreqKHz = if (minF != null) min(minF, first) else first
                gpu.maxFreqKHz = if (hwMax != null) max(hwMax, last) else last
                gpu.currFreqKHz = maxF ?: gpu.maxFreqKHz
                return gpu
            }
        }

        // 2. Direct check: Devfreq GPU nodes (Mali / Immortalis / Xclipse / PowerVR)
        val dfList = File("/sys/class/devfreq").listFiles()
        if (dfList != null) {
            for (df in dfList) {
                if (!df.isDirectory || !isGpuDevfreqName(df.name)) continue
                val p = df.absolutePath + "/"
                val avail = TreeSet<Int>()
                readNormalizedFreqListDirect(p + "available_frequencies", avail)
                if (avail.isNotEmpty()) {
                    val gpu = GpuInfo()
                    gpu.type = "devfreq"
                    gpu.name = df.name
                    gpu.path = p
                    for (f in avail) gpu.addAvailableFreqKHz(f)
                    gpu.minFreqKHz = gpu.availableFreqsKHz.first()
                    gpu.maxFreqKHz = gpu.availableFreqsKHz.last()
                    val curMax = readNormalizedFreqDirect(p + "max_freq")
                    gpu.currFreqKHz = if (curMax != null) {
                        curMax.coerceIn(gpu.minFreqKHz!!, gpu.maxFreqKHz!!)
                    } else {
                        gpu.maxFreqKHz
                    }
                    return gpu
                }
            }
        }

        // 3. Direct check: Samsung Exynos (/sys/kernel/gpu)
        val exynosGpu = File("/sys/kernel/gpu")
        if (exynosGpu.exists() && exynosGpu.isDirectory) {
            val avail = TreeSet<Int>()
            readNormalizedFreqListDirect("/sys/kernel/gpu/gpu_available_frequencies", avail)
            if (avail.isNotEmpty()) {
                val gpu = GpuInfo()
                gpu.type = "exynos_gpu"
                gpu.name = "Exynos GPU"
                gpu.path = "/sys/kernel/gpu/"
                for (f in avail) gpu.addAvailableFreqKHz(f)
                gpu.minFreqKHz = gpu.availableFreqsKHz.first()
                gpu.maxFreqKHz = gpu.availableFreqsKHz.last()
                try {
                    BufferedReader(FileReader("/sys/kernel/gpu/gpu_max_clock")).use { br ->
                        val raw = br.readLine()?.trim()?.toLongOrNull()
                        if (raw != null) {
                            gpu.rawUnitIsMHz = raw < 10_000L
                            gpu.currFreqKHz = normalizeToKHz(raw)
                        }
                    }
                } catch (_: Exception) {
                }
                if (gpu.currFreqKHz == null) gpu.currFreqKHz = gpu.maxFreqKHz
                return gpu
            }
        }

        // 4. Root fallback probe across kgsl, MediaTek gpufreq/gpufreqv2, Exynos, and devfreq
        val dump = rootShell.runSuAndRead(
            "if [ -d /sys/class/kgsl/kgsl-3d0 ]; then " +
                "  echo \"TYPE:kgsl\"; echo \"PATH:/sys/class/kgsl/kgsl-3d0/\"; " +
                "  [ -d /sys/class/kgsl/kgsl-3d0/devfreq ] && echo \"DF:/sys/class/kgsl/kgsl-3d0/devfreq/\"; " +
                "  echo \"KGSL_AVAIL:\$(cat /sys/class/kgsl/kgsl-3d0/gpu_available_frequencies 2>/dev/null)\"; " +
                "  echo \"AVAIL:\$(cat /sys/class/kgsl/kgsl-3d0/devfreq/available_frequencies 2>/dev/null)\"; " +
                "  echo \"MAX:\$(cat /sys/class/kgsl/kgsl-3d0/max_gpuclk 2>/dev/null)\"; " +
                "  echo \"CUR:\$(cat /sys/class/kgsl/kgsl-3d0/devfreq/max_freq 2>/dev/null)\"; " +
                "elif [ -e /proc/gpufreqv2/gpu_working_opp_table ]; then " +
                "  echo \"TYPE:mtk_gpufreqv2\"; echo \"PATH:/proc/gpufreqv2/\"; " +
                "  echo \"OPP_START\"; cat /proc/gpufreqv2/gpu_working_opp_table 2>/dev/null; echo \"OPP_END\"; " +
                "  echo \"CUR:\$(cat /sys/kernel/ged/hal/custom_upbound_gpu_freq 2>/dev/null)\"; " +
                "elif [ -e /proc/gpufreq/gpufreq_opp_dump ]; then " +
                "  echo \"TYPE:mtk_gpufreq\"; echo \"PATH:/proc/gpufreq/\"; " +
                "  echo \"OPP_START\"; cat /proc/gpufreq/gpufreq_opp_dump 2>/dev/null; echo \"OPP_END\"; " +
                "  echo \"CUR:\$(cat /proc/gpufreq/gpufreq_opp_freq 2>/dev/null)\"; " +
                "elif [ -d /sys/kernel/gpu ]; then " +
                "  echo \"TYPE:exynos_gpu\"; echo \"PATH:/sys/kernel/gpu/\"; " +
                "  echo \"AVAIL:\$(cat /sys/kernel/gpu/gpu_available_frequencies 2>/dev/null)\"; " +
                "  echo \"CUR:\$(cat /sys/kernel/gpu/gpu_max_clock 2>/dev/null)\"; " +
                "else " +
                "  for d in /sys/class/devfreq/*; do " +
                "    [ -d \"\$d\" ] || continue; " +
                "    n=\$(basename \"\$d\" | tr 'A-Z' 'a-z'); " +
                "    case \"\$n\" in *gpu*|*kgsl*|*mali*|*adreno*|*xclipse*|*immortalis*|*pvr*|*sgx*) " +
                "      av=\$(cat \"\$d/available_frequencies\" 2>/dev/null); " +
                "      [ -n \"\$av\" ] && { echo \"TYPE:devfreq\"; echo \"NAME:\$(basename \"\$d\")\"; echo \"PATH:\$d/\"; echo \"AVAIL:\$av\"; echo \"CUR:\$(cat \"\$d/max_freq\" 2>/dev/null)\"; break; } ;; " +
                "    esac; " +
                "  done; " +
                "fi"
        ) ?: return null

        if (dump.trim().isEmpty()) return null

        val gpu = GpuInfo()
        val oppBuf = StringBuilder()
        var inOpp = false
        var rawCur: Long? = null

        for (rawLine in dump.split("\n")) {
            val line = rawLine.trim()
            when {
                line == "OPP_START" -> inOpp = true
                line == "OPP_END" -> inOpp = false
                inOpp -> oppBuf.append(line).append('\n')
                line.startsWith("TYPE:") -> gpu.type = line.substring(5).trim()
                line.startsWith("NAME:") -> gpu.name = line.substring(5).trim()
                line.startsWith("PATH:") -> gpu.path = line.substring(5).trim()
                line.startsWith("DF:") -> gpu.devfreqPath = line.substring(3).trim()
                line.startsWith("KGSL_AVAIL:") -> {
                    for (tok in line.substring(11).trim().split(Regex("\\s+"))) {
                        val raw = tok.toLongOrNull() ?: continue
                        val khz = normalizeToKHz(raw)
                        if (khz != null && khz > 0) {
                            gpu.addPwrlevelFreqKHz(khz)
                            gpu.addAvailableFreqKHz(khz)
                        }
                    }
                }
                line.startsWith("AVAIL:") -> {
                    for (tok in line.substring(6).trim().split(Regex("\\s+"))) {
                        val raw = tok.toLongOrNull() ?: continue
                        val khz = normalizeToKHz(raw)
                        if (khz != null && khz > 0) gpu.addAvailableFreqKHz(khz)
                    }
                }
                line.startsWith("MAX:") -> {
                    val raw = line.substring(4).trim().toLongOrNull()
                    val khz = if (raw != null) normalizeToKHz(raw) else null
                    if (khz != null && khz > 0) gpu.addAvailableFreqKHz(khz)
                }
                line.startsWith("CUR:") -> rawCur = line.substring(4).trim().toLongOrNull()
            }
        }

        val type = gpu.type ?: return null
        when {
            type.startsWith("mtk_") -> {
                parseMtkOppLines(oppBuf.toString(), gpu)
                gpu.name = "MediaTek GPU"
            }
            type == "kgsl" -> gpu.name = "Adreno (kgsl-3d0)"
            type == "exynos_gpu" -> {
                gpu.name = "Exynos GPU"
                if (rawCur != null && rawCur > 0 && rawCur < 10_000L) gpu.rawUnitIsMHz = true
            }
        }

        if (gpu.availableFreqsKHz.isEmpty()) return null
        gpu.minFreqKHz = gpu.availableFreqsKHz.first()
        gpu.maxFreqKHz = gpu.availableFreqsKHz.last()
        if (rawCur != null && rawCur > 0L) {
            val curKhz = normalizeToKHz(rawCur)
            gpu.currFreqKHz = if (curKhz != null) {
                curKhz.coerceIn(gpu.minFreqKHz!!, gpu.maxFreqKHz!!)
            } else {
                gpu.maxFreqKHz
            }
        } else {
            gpu.currFreqKHz = gpu.maxFreqKHz
        }
        return gpu
    }

    private fun buildGpuState(gpu: GpuInfo?): GpuState {
        if (gpu == null || gpu.minFreqKHz == null || gpu.maxFreqKHz == null) {
            return GpuState(
                supported = false,
                name = "",
                minFrequency = null,
                maxFrequency = null,
                currFrequency = null,
                availableFrequencies = emptyList()
            )
        }
        return GpuState(
            supported = true,
            name = gpu.name,
            minFrequency = gpu.minFreqKHz,
            maxFrequency = gpu.maxFreqKHz,
            currFrequency = gpu.currFreqKHz ?: gpu.maxFreqKHz,
            availableFrequencies = ArrayList(gpu.availableFreqsKHz)
        )
    }

    fun getCpuInfo(includePolicies: Boolean = false): CpuInfoState {
        val cores = max(1, Runtime.getRuntime().availableProcessors())
        return try {
            val dirs = getCpuFreqDirs()
            var globalMin: Int? = null
            var globalMax: Int? = null
            var globalCurrMin: Int? = null
            var globalCurrMax: Int? = null
            val availableFreqs = TreeSet<Int>()
            var needsRootRead = false

            cachedPolicies.clear()

            for (dir in dirs) {
                val path = dir.absolutePath + "/"
                val policy = PolicyInfo(path)

                var minFreq = readFreqDirect(path + "cpuinfo_min_freq")
                var maxFreq = readFreqDirect(path + "cpuinfo_max_freq")
                policy.hwMinFreq = minFreq
                policy.hwMaxFreq = maxFreq
                val currMin = readFreqDirect(path + "scaling_min_freq")
                val currMax = readFreqDirect(path + "scaling_max_freq")

                val clusterAvail = TreeSet<Int>()
                readAvailableFreqsDirect(path + "scaling_available_frequencies", clusterAvail)
                readAvailableFreqsDirect(path + "scaling_boost_frequencies", clusterAvail)
                readTimeInStateFreqsDirect(path + "stats/time_in_state", clusterAvail)
                for (f in clusterAvail) policy.addAvailableFreq(f)
                availableFreqs.addAll(clusterAvail)

                if (clusterAvail.isNotEmpty()) {
                    val lowest = clusterAvail.first()
                    val highest = clusterAvail.last()
                    minFreq = if (minFreq == null) lowest else min(minFreq, lowest)
                    maxFreq = if (maxFreq == null) highest else max(maxFreq, highest)
                }

                policy.minFreq = minFreq
                policy.maxFreq = maxFreq

                if (minFreq == null || maxFreq == null || currMin == null || currMax == null || clusterAvail.isEmpty()) {
                    needsRootRead = true
                }

                if (minFreq != null) {
                    policy.addAvailableFreq(minFreq)
                    globalMin = if (globalMin == null) minFreq else min(globalMin, minFreq)
                    availableFreqs.add(minFreq)
                }
                if (maxFreq != null) {
                    policy.addAvailableFreq(maxFreq)
                    globalMax = if (globalMax == null) maxFreq else max(globalMax, maxFreq)
                    availableFreqs.add(maxFreq)
                }
                if (currMin != null) {
                    globalCurrMin = if (globalCurrMin == null) currMin else max(globalCurrMin, currMin)
                }
                if (currMax != null) {
                    globalCurrMax = if (globalCurrMax == null) currMax else max(globalCurrMax, currMax)
                }

                cachedPolicies[path] = policy
            }

            val coreMaxMap = LinkedHashMap<Int, Int>()

            if (needsRootRead) {
                val suDump = rootShell.runSuAndRead(
                    "DIRS=\"/sys/devices/system/cpu/cpufreq/policy*\"; " +
                        "set -- \$DIRS; [ -d \"\$1\" ] || DIRS=\"/sys/devices/system/cpu/cpu[0-9]*/cpufreq\"; " +
                        "for d in \$DIRS; do " +
                        "[ -d \"\$d\" ] || continue; " +
                        "echo \"DIR:\$d\"; " +
                        "echo \"MIN:\$(cat \"\$d/cpuinfo_min_freq\" 2>/dev/null)\"; " +
                        "echo \"MAX:\$(cat \"\$d/cpuinfo_max_freq\" 2>/dev/null)\"; " +
                        "echo \"CMIN:\$(cat \"\$d/scaling_min_freq\" 2>/dev/null)\"; " +
                        "echo \"CMAX:\$(cat \"\$d/scaling_max_freq\" 2>/dev/null)\"; " +
                        "tis=\"\"; if [ -r \"\$d/stats/time_in_state\" ]; then tis=\$(awk '{printf \"%s \", \$1}' \"\$d/stats/time_in_state\" 2>/dev/null); fi; " +
                        "echo \"AVAIL:\$(cat \"\$d/scaling_available_frequencies\" 2>/dev/null) \$(cat \"\$d/scaling_boost_frequencies\" 2>/dev/null) \$tis\"; " +
                        "done; " +
                        "i=0; while [ \$i -lt 64 ]; do " +
                        "cd=\"/sys/devices/system/cpu/cpu\$i/cpufreq\"; " +
                        "if [ -d \"\$cd\" ]; then " +
                        "f=\$(cat \"\$cd/scaling_max_freq\" 2>/dev/null); " +
                        "[ -z \"\$f\" ] && f=\$(cat \"\$cd/cpuinfo_max_freq\" 2>/dev/null); " +
                        "[ -n \"\$f\" ] && echo \"CORE:\$f\"; " +
                        "elif [ \$i -ge 8 ] && [ ! -d \"/sys/devices/system/cpu/cpu\$i\" ]; then break; fi; " +
                        "i=\$((i + 1)); " +
                        "done"
                )
                if (suDump != null) {
                    var rootCurrMin: Int? = null
                    var rootCurrMax: Int? = null
                    var current: PolicyInfo? = null
                    for (rawLine in suDump.split("\n")) {
                        val line = rawLine.trim()
                        when {
                            line.startsWith("DIR:") -> {
                                val p = line.substring(4).trim() + "/"
                                current = cachedPolicies[p] ?: PolicyInfo(p).also { cachedPolicies[p] = it }
                            }
                            line.startsWith("MIN:") -> {
                                val v = line.substring(4).trim().toIntOrNull()
                                if (v != null && v > 0) {
                                    current?.let {
                                        it.hwMinFreq = if (it.hwMinFreq == null) v else min(it.hwMinFreq!!, v)
                                        it.minFreq = if (it.minFreq == null) v else min(it.minFreq!!, v)
                                        it.addAvailableFreq(v)
                                    }
                                    globalMin = if (globalMin == null) v else min(globalMin!!, v)
                                    availableFreqs.add(v)
                                }
                            }
                            line.startsWith("MAX:") -> {
                                val v = line.substring(4).trim().toIntOrNull()
                                if (v != null && v > 0) {
                                    current?.let {
                                        it.hwMaxFreq = if (it.hwMaxFreq == null) v else max(it.hwMaxFreq!!, v)
                                        it.maxFreq = if (it.maxFreq == null) v else max(it.maxFreq!!, v)
                                        it.addAvailableFreq(v)
                                    }
                                    globalMax = if (globalMax == null) v else max(globalMax!!, v)
                                    availableFreqs.add(v)
                                }
                            }
                            line.startsWith("CMIN:") -> {
                                val v = line.substring(5).trim().toIntOrNull()
                                if (v != null && v > 0) {
                                    rootCurrMin = if (rootCurrMin == null) v else max(rootCurrMin!!, v)
                                }
                            }
                            line.startsWith("CMAX:") -> {
                                val v = line.substring(5).trim().toIntOrNull()
                                if (v != null && v > 0) {
                                    rootCurrMax = if (rootCurrMax == null) v else max(rootCurrMax!!, v)
                                }
                            }
                            line.startsWith("AVAIL:") -> {
                                for (tok in line.substring(6).trim().split(Regex("\\s+"))) {
                                    val v = tok.toIntOrNull()
                                    if (v != null && v > 0) {
                                        current?.let {
                                            it.addAvailableFreq(v)
                                            it.minFreq = if (it.minFreq == null) v else min(it.minFreq!!, v)
                                            it.maxFreq = if (it.maxFreq == null) v else max(it.maxFreq!!, v)
                                        }
                                        globalMin = if (globalMin == null) v else min(globalMin!!, v)
                                        globalMax = if (globalMax == null) v else max(globalMax!!, v)
                                        availableFreqs.add(v)
                                    }
                                }
                            }
                            line.startsWith("CORE:") -> {
                                val v = line.substring(5).trim().toIntOrNull()
                                if (v != null && v > 0) {
                                    coreMaxMap[v] = (coreMaxMap[v] ?: 0) + 1
                                }
                            }
                        }
                    }
                    if (rootCurrMin != null) globalCurrMin = rootCurrMin
                    if (rootCurrMax != null) globalCurrMax = rootCurrMax
                    if (globalCurrMin == null) globalCurrMin = globalMin
                    if (globalCurrMax == null) globalCurrMax = globalMax
                }
            }

            if (coreMaxMap.isEmpty()) {
                for (i in 0 until cores) {
                    val coreDir = "/sys/devices/system/cpu/cpu$i/cpufreq/"
                    val freq = readFreqDirect(coreDir + "scaling_max_freq")
                        ?: readFreqDirect(coreDir + "cpuinfo_max_freq")
                    if (freq != null) {
                        coreMaxMap[freq] = (coreMaxMap[freq] ?: 0) + 1
                    }
                }
            }

            val clusterLines = coreMaxMap.entries.map { (freq, count) ->
                "$count x ${FreqMath.formatGHz(freq)} GHz"
            }

            val gpu = detectGpuInfo()
            cachedGpu = gpu

            val policies = if (includePolicies) scanPoliciesInternal() else emptyList()

            CpuInfoState(
                minFrequency = globalMin,
                maxFrequency = globalMax,
                currMinFrequency = globalCurrMin,
                currMaxFrequency = globalCurrMax,
                logicalCores = cores,
                availableFrequencies = availableFreqs.toList(),
                clusterLines = clusterLines,
                policies = policies,
                gpu = buildGpuState(gpu)
            )
        } catch (_: Exception) {
            CpuInfoState(
                minFrequency = null,
                maxFrequency = null,
                currMinFrequency = null,
                currMaxFrequency = null,
                logicalCores = cores,
                availableFrequencies = emptyList(),
                clusterLines = emptyList(),
                policies = emptyList(),
                gpu = buildGpuState(null)
            )
        }
    }

    fun scanCpuCores(): CpuInfoState {
        val base = getCpuInfo(includePolicies = false)
        val policies = scanPoliciesInternal()
        var scannedMax = base.maxFrequency
        for (p in policies) {
            if (p.maxFreq != null && (scannedMax == null || p.maxFreq > scannedMax)) {
                scannedMax = p.maxFreq
            }
        }
        return base.copy(
            maxFrequency = scannedMax,
            policies = policies
        )
    }

    private fun scanPoliciesInternal(): List<PolicyDetail> {
        val dump = rootShell.runSuAndRead(
            "for d in /sys/devices/system/cpu/cpufreq/policy*; do " +
                "[ -d \"\$d\" ] || continue; " +
                "echo \"POLICY:\$(basename \"\$d\")|\$d\"; " +
                "echo \"CPUS:\$(cat \"\$d/related_cpus\" 2>/dev/null || cat \"\$d/affected_cpus\" 2>/dev/null)\"; " +
                "echo \"MIN:\$(cat \"\$d/cpuinfo_min_freq\" 2>/dev/null)\"; " +
                "echo \"MAX:\$(cat \"\$d/cpuinfo_max_freq\" 2>/dev/null)\"; " +
                "echo \"CMIN:\$(cat \"\$d/scaling_min_freq\" 2>/dev/null)\"; " +
                "echo \"CMAX:\$(cat \"\$d/scaling_max_freq\" 2>/dev/null)\"; " +
                "tis=\"\"; if [ -r \"\$d/stats/time_in_state\" ]; then tis=\$(awk '{printf \"%s \", \$1}' \"\$d/stats/time_in_state\" 2>/dev/null); fi; " +
                "echo \"AVAIL:\$(cat \"\$d/scaling_available_frequencies\" 2>/dev/null) \$(cat \"\$d/scaling_boost_frequencies\" 2>/dev/null) \$tis\"; " +
                "done"
        ) ?: return emptyList()

        val result = ArrayList<PolicyDetail>()
        var name = ""
        var path = ""
        var cpus = ""
        var curMin: Int? = null
        var curMax: Int? = null
        var currMin: Int? = null
        var currMax: Int? = null
        var hasOpen = false

        for (rawLine in dump.split("\n")) {
            val line = rawLine.trim()
            when {
                line.startsWith("POLICY:") -> {
                    if (hasOpen) {
                        result.add(PolicyDetail(name, path, cpus, curMin, curMax, currMin, currMax))
                    }
                    val parts = line.substring(7).split("|", limit = 2)
                    name = parts[0]
                    path = if (parts.size > 1) parts[1] else ""
                    cpus = ""
                    curMin = null
                    curMax = null
                    currMin = null
                    currMax = null
                    hasOpen = true
                }
                hasOpen && line.startsWith("CPUS:") -> cpus = line.substring(5).trim()
                hasOpen && line.startsWith("MIN:") -> {
                    val v = line.substring(4).trim().toIntOrNull()
                    if (v != null && v > 0) curMin = if (curMin == null) v else min(curMin, v)
                }
                hasOpen && line.startsWith("MAX:") -> {
                    val v = line.substring(4).trim().toIntOrNull()
                    if (v != null && v > 0) curMax = if (curMax == null) v else max(curMax, v)
                }
                hasOpen && line.startsWith("CMIN:") -> currMin = line.substring(5).trim().toIntOrNull()
                hasOpen && line.startsWith("CMAX:") -> currMax = line.substring(5).trim().toIntOrNull()
                hasOpen && line.startsWith("AVAIL:") -> {
                    for (tok in line.substring(6).trim().split(Regex("\\s+"))) {
                        val v = tok.toIntOrNull()
                        if (v != null && v > 0) {
                            curMin = if (curMin == null) v else min(curMin, v)
                            curMax = if (curMax == null) v else max(curMax, v)
                        }
                    }
                }
            }
        }
        if (hasOpen) {
            result.add(PolicyDetail(name, path, cpus, curMin, curMax, currMin, currMax))
        }
        return result
    }

    fun setSpeedWithGpu(minFreq: Int, maxFreq: Int, gpuFreq: Int?): ApplyResult {
        return try {
            if (cachedPolicies.isEmpty() || (gpuFreq != null && gpuFreq > 0 && cachedGpu == null)) {
                getCpuInfo()
            }

            val orderedPolicies: List<PolicyInfo> = synchronized(cachedPolicies) {
                ArrayList(cachedPolicies.values)
            }.sortedWith { a, b ->
                val fA = File(a.path)
                val fB = File(b.path)
                val nameA = if (fA.name == "cpufreq" && fA.parentFile != null) fA.parentFile!!.name else fA.name
                val nameB = if (fB.name == "cpufreq" && fB.parentFile != null) fB.parentFile!!.name else fB.name
                val idxA = extractTrailingInt(nameA)
                val idxB = extractTrailingInt(nameB)
                if (idxA != idxB) idxA.compareTo(idxB) else a.path.compareTo(b.path)
            }

            val script = StringBuilder()

            if (orderedPolicies.isNotEmpty()) {
                script.append("apply_all() {\n")
                for (policy in orderedPolicies) {
                    val targetMax = policy.clampAndSnapMax(maxFreq)
                    val targetMin = policy.clampAndSnapMin(minFreq, targetMax)
                    val base = policy.path
                    script.append("  echo ").append(targetMax).append(" > ").append(base).append("scaling_max_freq 2>/dev/null\n")
                    script.append("  echo ").append(targetMin).append(" > ").append(base).append("scaling_min_freq 2>/dev/null\n")
                    script.append("  echo ").append(targetMax).append(" > ").append(base).append("scaling_max_freq 2>/dev/null\n")
                    script.append("  echo ").append(targetMin).append(" > ").append(base).append("scaling_min_freq 2>/dev/null\n")
                }
                script.append("}\n")

                script.append("if [ -e /proc/ppm/policy/hard_userlimit_max_cpu_freq ]; then\n")
                orderedPolicies.forEachIndexed { clusterIdx, policy ->
                    var targetMax = policy.clampAndSnapMax(maxFreq)
                    var targetMin = policy.clampAndSnapMin(minFreq, targetMax)
                    policy.hwMaxFreq?.let { if (targetMax > it) targetMax = it }
                    policy.hwMinFreq?.let { if (targetMin < it) targetMin = it }
                    if (targetMin > targetMax) targetMin = targetMax
                    script.append("  echo \"").append(clusterIdx).append(" ").append(targetMax).append("\" > /proc/ppm/policy/hard_userlimit_max_cpu_freq 2>/dev/null\n")
                    script.append("  echo \"").append(clusterIdx).append(" ").append(targetMin).append("\" > /proc/ppm/policy/hard_userlimit_min_cpu_freq 2>/dev/null\n")
                }
                script.append("fi\n")
            } else {
                script.append("REQ_MIN=").append(minFreq).append("\n")
                script.append("REQ_MAX=").append(maxFreq).append("\n")
                script.append("snap_freq() {\n")
                script.append("  t=\$1; cmin=\$2; cmax=\$3; av=\"\$4\"\n")
                script.append("  if [ -n \"\$cmax\" ] && [ \"\$t\" -ge \"\$cmax\" ]; then echo \"\$cmax\"; return; fi\n")
                script.append("  if [ -n \"\$cmin\" ] && [ \"\$t\" -le \"\$cmin\" ]; then echo \"\$cmin\"; return; fi\n")
                script.append("  if [ -n \"\$av\" ]; then\n")
                script.append("    best=\"\"; bestd=999999999\n")
                script.append("    for f in \$av; do\n")
                script.append("      d=\$((t - f)); [ \"\$d\" -lt 0 ] && d=\$((-d))\n")
                script.append("      if [ \"\$d\" -lt \"\$bestd\" ]; then bestd=\$d; best=\$f; fi\n")
                script.append("    done\n")
                script.append("    [ -n \"\$best\" ] && t=\$best\n")
                script.append("  fi\n")
                script.append("  echo \"\$t\"\n")
                script.append("}\n")
                script.append("apply_all() {\n")
                script.append("  DIRS=\"/sys/devices/system/cpu/cpufreq/policy*\"\n")
                script.append("  set -- \$DIRS; [ -d \"\$1\" ] || DIRS=\"/sys/devices/system/cpu/cpu[0-9]*/cpufreq\"\n")
                script.append("  for d in \$DIRS; do\n")
                script.append("    [ -d \"\$d\" ] || continue\n")
                script.append("    cmin=\$(cat \"\$d/cpuinfo_min_freq\" 2>/dev/null)\n")
                script.append("    cmax=\$(cat \"\$d/cpuinfo_max_freq\" 2>/dev/null)\n")
                script.append("    cav=\"\$(cat \"\$d/scaling_available_frequencies\" 2>/dev/null) \$(cat \"\$d/scaling_boost_frequencies\" 2>/dev/null)\"\n")
                script.append("    tmax=\$(snap_freq \"\$REQ_MAX\" \"\$cmin\" \"\$cmax\" \"\$cav\")\n")
                script.append("    tmin=\$(snap_freq \"\$REQ_MIN\" \"\$cmin\" \"\$tmax\" \"\$cav\")\n")
                script.append("    [ \"\$tmin\" -gt \"\$tmax\" ] && tmin=\$tmax\n")
                script.append("    echo \"\$tmax\" > \"\$d/scaling_max_freq\" 2>/dev/null\n")
                script.append("    echo \"\$tmin\" > \"\$d/scaling_min_freq\" 2>/dev/null\n")
                script.append("    echo \"\$tmax\" > \"\$d/scaling_max_freq\" 2>/dev/null\n")
                script.append("    echo \"\$tmin\" > \"\$d/scaling_min_freq\" 2>/dev/null\n")
                script.append("  done\n")
                script.append("}\n")
            }

            script.append("if [ -e /sys/power/cpufreq_max_limit ]; then\n")
            script.append("  echo ").append(maxFreq).append(" > /sys/power/cpufreq_max_limit 2>/dev/null\n")
            script.append("fi\n")
            script.append("if [ -e /sys/power/cpufreq_min_limit ]; then\n")
            script.append("  echo ").append(minFreq).append(" > /sys/power/cpufreq_min_limit 2>/dev/null\n")
            script.append("fi\n")
            script.append("apply_all\n")

            var appliedTargetGpuKHz: Int? = null
            val gpu = cachedGpu
            if (gpuFreq != null && gpuFreq > 0 && gpu != null && gpu.minFreqKHz != null && gpu.maxFreqKHz != null) {
                val targetGpuKHz = gpu.clampAndSnap(gpuFreq)
                appliedTargetGpuKHz = targetGpuKHz
                val targetGpuHz = targetGpuKHz.toLong() * 1000L
                val targetGpuMHz = (targetGpuKHz / 1000.0).roundToInt()

                when (gpu.type) {
                    "kgsl" -> {
                        val df = gpu.devfreqPath
                        if (df != null) {
                            script.append("echo ").append(targetGpuHz).append(" > ").append(df).append("max_freq 2>/dev/null\n")
                            script.append("echo ").append(targetGpuHz).append(" > ").append(df).append("min_freq 2>/dev/null\n")
                            script.append("echo ").append(targetGpuHz).append(" > ").append(df).append("max_freq 2>/dev/null\n")
                            script.append("echo ").append(targetGpuHz).append(" > ").append(df).append("min_freq 2>/dev/null\n")
                        }
                        script.append("if [ -e ").append(gpu.path).append("max_clock_mhz ]; then\n")
                        script.append("  echo ").append(targetGpuMHz).append(" > ").append(gpu.path).append("max_clock_mhz 2>/dev/null\n")
                        script.append("  echo ").append(targetGpuMHz).append(" > ").append(gpu.path).append("min_clock_mhz 2>/dev/null\n")
                        script.append("  echo ").append(targetGpuMHz).append(" > ").append(gpu.path).append("max_clock_mhz 2>/dev/null\n")
                        script.append("  echo ").append(targetGpuMHz).append(" > ").append(gpu.path).append("min_clock_mhz 2>/dev/null\n")
                        script.append("fi\n")
                        val pwrLevel = gpu.findKgslPwrLevel(targetGpuKHz)
                        if (pwrLevel >= 0) {
                            script.append("if [ -e ").append(gpu.path).append("min_pwrlevel ]; then\n")
                            script.append("  npl=\$(cat ").append(gpu.path).append("num_pwrlevels 2>/dev/null)\n")
                            script.append("  if [ -z \"\$npl\" ] || [ ").append(pwrLevel).append(" -lt \"\$npl\" ] 2>/dev/null; then\n")
                            script.append("    echo ").append(pwrLevel).append(" > ").append(gpu.path).append("max_pwrlevel 2>/dev/null\n")
                            script.append("    echo ").append(pwrLevel).append(" > ").append(gpu.path).append("min_pwrlevel 2>/dev/null\n")
                            script.append("    echo ").append(pwrLevel).append(" > ").append(gpu.path).append("max_pwrlevel 2>/dev/null\n")
                            script.append("    echo ").append(pwrLevel).append(" > ").append(gpu.path).append("min_pwrlevel 2>/dev/null\n")
                            script.append("  fi\n")
                            script.append("fi\n")
                        }
                    }
                    "devfreq" -> {
                        script.append("echo ").append(targetGpuHz).append(" > ").append(gpu.path).append("max_freq 2>/dev/null\n")
                        script.append("echo ").append(targetGpuHz).append(" > ").append(gpu.path).append("min_freq 2>/dev/null\n")
                        script.append("echo ").append(targetGpuHz).append(" > ").append(gpu.path).append("max_freq 2>/dev/null\n")
                        script.append("echo ").append(targetGpuHz).append(" > ").append(gpu.path).append("min_freq 2>/dev/null\n")
                    }
                    "exynos_gpu" -> {
                        val valUnit = if (gpu.rawUnitIsMHz) targetGpuMHz else targetGpuKHz
                        script.append("echo ").append(valUnit).append(" > ").append(gpu.path).append("gpu_max_clock 2>/dev/null\n")
                        script.append("echo ").append(valUnit).append(" > ").append(gpu.path).append("gpu_min_clock 2>/dev/null\n")
                        script.append("echo ").append(valUnit).append(" > ").append(gpu.path).append("gpu_max_clock 2>/dev/null\n")
                        script.append("echo ").append(valUnit).append(" > ").append(gpu.path).append("gpu_min_clock 2>/dev/null\n")
                    }
                    "mtk_gpufreqv2" -> {
                        val oppIdx = gpu.oppIndexByFreqKHz[targetGpuKHz]
                        if (oppIdx != null && oppIdx >= 0) {
                            script.append("if [ -e /proc/gpufreqv2/fix_target_opp_index ]; then echo ").append(oppIdx).append(" > /proc/gpufreqv2/fix_target_opp_index 2>/dev/null; fi\n")
                        }
                        script.append("if [ -e /sys/kernel/ged/hal/custom_upbound_gpu_freq ]; then\n")
                        script.append("  cur_ged=\$(cat /sys/kernel/ged/hal/custom_upbound_gpu_freq 2>/dev/null)\n")
                        script.append("  if [ -n \"\$cur_ged\" ] && [ \"\$cur_ged\" -ge 10000 ] 2>/dev/null; then\n")
                        script.append("    echo ").append(targetGpuKHz).append(" > /sys/kernel/ged/hal/custom_upbound_gpu_freq 2>/dev/null\n")
                        script.append("    echo ").append(targetGpuKHz).append(" > /sys/kernel/ged/hal/custom_boost_gpu_freq 2>/dev/null\n")
                        if (oppIdx != null && oppIdx >= 0) {
                            script.append("  else\n")
                            script.append("    echo ").append(oppIdx).append(" > /sys/kernel/ged/hal/custom_upbound_gpu_freq 2>/dev/null\n")
                            script.append("    echo ").append(oppIdx).append(" > /sys/kernel/ged/hal/custom_boost_gpu_freq 2>/dev/null\n")
                        }
                        script.append("  fi\n")
                        script.append("fi\n")
                    }
                    "mtk_gpufreq" -> {
                        script.append("if [ -e /proc/gpufreq/gpufreq_opp_freq ]; then echo ").append(targetGpuKHz).append(" > /proc/gpufreq/gpufreq_opp_freq 2>/dev/null; fi\n")
                    }
                }
            }

            script.append("i=0; while [ \$i -lt 64 ]; do\n")
            script.append("  cd=\"/sys/devices/system/cpu/cpu\$i/cpufreq\"\n")
            script.append("  if [ -d \"\$cd\" ]; then\n")
            script.append("    f=\$(cat \"\$cd/scaling_max_freq\" 2>/dev/null)\n")
            script.append("    [ -n \"\$f\" ] && echo \"CORE:\$f\"\n")
            script.append("  elif [ \$i -ge 8 ] && [ ! -d \"/sys/devices/system/cpu/cpu\$i\" ]; then\n")
            script.append("    break\n")
            script.append("  fi\n")
            script.append("  i=\$((i + 1))\n")
            script.append("done\n")
            script.append("echo __CPUSPEED_OK__\n")

            val out = rootShell.execPersistentSu(script.toString())
            var markerSeen = false
            val coreMaxMap = LinkedHashMap<Int, Int>()
            for (rawLine in out.split("\n")) {
                val line = rawLine.trim()
                if (line.contains("__CPUSPEED_OK__")) {
                    markerSeen = true
                } else if (line.startsWith("CORE:")) {
                    val v = line.substring(5).trim().toIntOrNull()
                    if (v != null && v > 0) {
                        coreMaxMap[v] = (coreMaxMap[v] ?: 0) + 1
                    }
                }
            }

            if (markerSeen && appliedTargetGpuKHz != null && gpu != null) {
                gpu.currFreqKHz = appliedTargetGpuKHz
            }

            val clusterLines = coreMaxMap.entries.map { (freq, count) ->
                "$count x ${FreqMath.formatGHz(freq)} GHz"
            }

            ApplyResult(
                success = markerSeen,
                clusterLines = clusterLines,
                appliedGpuFreq = appliedTargetGpuKHz,
                message = if (markerSeen) "Đã lưu" else "Chưa có quyền Root"
            )
        } catch (e: Exception) {
            ApplyResult(
                success = false,
                clusterLines = emptyList(),
                appliedGpuFreq = null,
                message = "Chưa có quyền Root"
            )
        }
    }
}
