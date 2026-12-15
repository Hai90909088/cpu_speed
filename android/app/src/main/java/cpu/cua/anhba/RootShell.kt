package cpu.cua.anhba

import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.IOException
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.util.concurrent.Executors
import java.util.concurrent.ScheduledExecutorService
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

class RootShell {
    private val suLock = Any()
    @Volatile
    private var suProcess: Process? = null
    private var suWriter: BufferedWriter? = null
    private var suReader: BufferedReader? = null
    private var suCommandSeq = 0
    private val watchdogExecutor: ScheduledExecutorService = Executors.newSingleThreadScheduledExecutor()

    fun warmupSu() {
        synchronized(suLock) {
            try {
                ensureSuLocked()
            } catch (_: Exception) {
            }
        }
    }

    fun runSuAndRead(cmd: String): String? {
        return try {
            execPersistentSu(cmd)
        } catch (_: Exception) {
            null
        }
    }

    @Throws(IOException::class)
    fun execPersistentSu(script: String): String {
        synchronized(suLock) {
            var lastError: IOException? = null
            for (attempt in 0 until 2) {
                var watchdog: ScheduledFuture<*>? = null
                try {
                    ensureSuLocked()
                    val seq = ++suCommandSeq
                    val marker = "__CPUSPEED_DONE_${seq}__:"

                    val timedOut = AtomicBoolean(false)
                    watchdog = scheduleWatchdog(suProcess, 3500L, timedOut)

                    val writer = suWriter ?: throw IOException("su writer null")
                    val reader = suReader ?: throw IOException("su reader null")

                    writer.write(script)
                    if (!script.endsWith("\n")) {
                        writer.write("\n")
                    }
                    writer.write("echo \"$marker\$?\"\n")
                    writer.flush()

                    val out = StringBuilder()
                    var done = false
                    while (true) {
                        val line = reader.readLine() ?: break
                        if (line.contains(marker)) {
                            done = true
                            break
                        }
                        out.append(line).append('\n')
                    }
                    if (!done) {
                        throw IOException(
                            if (timedOut.get()) "Root command timed out" else "Persistent su shell terminated"
                        )
                    }
                    return out.toString()
                } catch (e: IOException) {
                    lastError = e
                    closeSuLocked()
                } finally {
                    watchdog?.cancel(false)
                }
            }
            throw lastError ?: IOException("Root shell unavailable")
        }
    }

    fun shutdownAsync() {
        val active = suProcess
        Thread({
            try {
                active?.destroy()
            } catch (_: Exception) {
            }
            synchronized(suLock) {
                try {
                    suWriter?.write("exit\n")
                    suWriter?.flush()
                } catch (_: Exception) {
                }
                closeSuLocked()
            }
            try {
                watchdogExecutor.shutdownNow()
            } catch (_: Exception) {
            }
        }, "cpuspeed-su-shutdown").start()
    }

    private fun scheduleWatchdog(
        proc: Process?,
        timeoutMs: Long,
        timedOut: AtomicBoolean
    ): ScheduledFuture<*>? {
        if (proc == null || watchdogExecutor.isShutdown) return null
        return try {
            watchdogExecutor.schedule({
                timedOut.set(true)
                try {
                    proc.destroy()
                } catch (_: Exception) {
                }
            }, timeoutMs, TimeUnit.MILLISECONDS)
        } catch (_: Exception) {
            null
        }
    }

    @Throws(IOException::class)
    private fun ensureSuLocked() {
        val existing = suProcess
        if (existing != null) {
            try {
                existing.exitValue()
                closeSuLocked()
            } catch (_: IllegalThreadStateException) {
                if (suWriter != null && suReader != null) {
                    return
                }
                closeSuLocked()
            }
        }

        val pb = ProcessBuilder("su")
        pb.redirectErrorStream(true)
        val proc = pb.start()
        suProcess = proc
        val writer = BufferedWriter(OutputStreamWriter(proc.outputStream, "UTF-8"))
        val reader = BufferedReader(InputStreamReader(proc.inputStream, "UTF-8"))
        suWriter = writer
        suReader = reader

        val timedOut = AtomicBoolean(false)
        val watchdog = scheduleWatchdog(proc, 2500L, timedOut)
        try {
            writer.write("echo __CPUSPEED_SU_READY__\n")
            writer.flush()

            var ready = false
            while (true) {
                val line = reader.readLine() ?: break
                if (line.contains("__CPUSPEED_SU_READY__")) {
                    ready = true
                    break
                }
            }
            if (!ready) {
                closeSuLocked()
                throw IOException(
                    if (timedOut.get()) "Root shell timed out" else "Root shell failed to initialize"
                )
            }
        } finally {
            watchdog?.cancel(false)
        }
    }

    private fun closeSuLocked() {
        try {
            suWriter?.close()
        } catch (_: IOException) {
        }
        suWriter = null
        try {
            suReader?.close()
        } catch (_: IOException) {
        }
        suReader = null
        try {
            suProcess?.destroy()
        } catch (_: Exception) {
        }
        suProcess = null
    }
}
