package cpu.cua.anhba;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends Activity {

    private static final String APP_ORIGIN = "https://appassets.androidplatform.net";
    private static final String CPUFREQ_POLICY_ROOT = "/sys/devices/system/cpu/cpufreq";
    private WebView webView;
    private CPUBridge cpuBridge;
    private Handler mainHandler;
    private ExecutorService bridgeExecutor;
    private ScheduledExecutorService watchdogExecutor;
    private volatile boolean destroyed = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);

        mainHandler = new Handler(Looper.getMainLooper());
        bridgeExecutor = Executors.newSingleThreadExecutor();
        watchdogExecutor = Executors.newSingleThreadScheduledExecutor();
        destroyed = false;

        cpuBridge = new CPUBridge();
        new Thread(() -> cpuBridge.preloadAndWarmup(), "cpuspeed-preload").start();

        webView = new WebView(this);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);
        webView.setVerticalScrollBarEnabled(false);
        webView.setHorizontalScrollBarEnabled(false);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(false);
        settings.setDatabaseEnabled(false);
        settings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);

        webView.addJavascriptInterface(cpuBridge, "AndroidCPU");
        webView.setWebViewClient(new LocalAssetWebViewClient());
        webView.loadUrl(APP_ORIGIN + "/index.html");
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }

    @Override
    protected void onDestroy() {
        destroyed = true;
        if (cpuBridge != null) {
            cpuBridge.shutdownSuAsync();
        }
        if (bridgeExecutor != null) {
            bridgeExecutor.shutdownNow();
        }
        if (watchdogExecutor != null) {
            watchdogExecutor.shutdownNow();
        }
        if (webView != null) {
            webView.stopLoading();
            webView.removeJavascriptInterface("AndroidCPU");
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }

    private class LocalAssetWebViewClient extends WebViewClient {
        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri url = request.getUrl();
            if (url != null && "appassets.androidplatform.net".equals(url.getHost())) {
                String path = url.getPath();
                if (path == null || path.equals("/")) {
                    path = "/index.html";
                }
                String assetPath = "www" + path;
                try {
                    InputStream is = getAssets().open(assetPath);
                    return new WebResourceResponse(getMimeType(path), "UTF-8", is);
                } catch (IOException e) {
                    return new WebResourceResponse("text/plain", "UTF-8", new ByteArrayInputStream(new byte[0]));
                }
            }
            return new WebResourceResponse("text/plain", "UTF-8", new ByteArrayInputStream(new byte[0]));
        }

        private String getMimeType(String path) {
            if (path.endsWith(".html")) return "text/html";
            if (path.endsWith(".js") || path.endsWith(".mjs")) return "application/javascript";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".json")) return "application/json";
            if (path.endsWith(".png")) return "image/png";
            if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
            if (path.endsWith(".svg")) return "image/svg+xml";
            if (path.endsWith(".woff2")) return "font/woff2";
            return "application/octet-stream";
        }
    }

    private static class PolicyInfo {
        final String path;
        Integer hwMinFreq;
        Integer hwMaxFreq;
        Integer minFreq;
        Integer maxFreq;
        final List<Integer> availableFreqs = new ArrayList<>();

        PolicyInfo(String path) {
            this.path = path;
        }

        void addAvailableFreq(int f) {
            if (!availableFreqs.contains(f)) {
                availableFreqs.add(f);
                Collections.sort(availableFreqs);
            }
        }

        int clampAndSnapMax(int targetMax) {
            if (maxFreq != null && targetMax >= maxFreq) {
                return maxFreq;
            }
            if (minFreq != null && targetMax <= minFreq) {
                return minFreq;
            }
            return snapToAvailable(targetMax);
        }

        int clampAndSnapMin(int targetMin, int targetMax) {
            int clamped = targetMin;
            if (minFreq != null && clamped <= minFreq) {
                return Math.min(minFreq, targetMax);
            }
            if (maxFreq != null && clamped >= maxFreq) {
                return Math.min(maxFreq, targetMax);
            }
            if (clamped >= targetMax) {
                return targetMax;
            }
            return snapToAvailable(clamped);
        }

        private int snapToAvailable(int target) {
            if (availableFreqs.isEmpty()) return target;
            int best = availableFreqs.get(0);
            int bestDist = Math.abs(target - best);
            for (int i = 1; i < availableFreqs.size(); i++) {
                int f = availableFreqs.get(i);
                int d = Math.abs(target - f);
                if (d < bestDist) {
                    bestDist = d;
                    best = f;
                }
            }
            return best;
        }
    }

    private static class GpuInfo {
        String type;
        String name;
        String path;
        String devfreqPath;
        boolean rawUnitIsMHz = false;
        Integer minFreqKHz;
        Integer maxFreqKHz;
        Integer currFreqKHz;
        final List<Integer> availableFreqsKHz = new ArrayList<>();
        final List<Integer> pwrlevelFreqsKHz = new ArrayList<>();
        final Map<Integer, Integer> oppIndexByFreqKHz = new LinkedHashMap<>();

        void addAvailableFreqKHz(int f) {
            if (f > 0 && !availableFreqsKHz.contains(f)) {
                availableFreqsKHz.add(f);
                Collections.sort(availableFreqsKHz);
            }
        }

        void addPwrlevelFreqKHz(int f) {
            if (f > 0 && !pwrlevelFreqsKHz.contains(f)) {
                pwrlevelFreqsKHz.add(f);
                Collections.sort(pwrlevelFreqsKHz);
            }
        }

        int findKgslPwrLevel(int targetKHz) {
            List<Integer> list = !pwrlevelFreqsKHz.isEmpty() ? pwrlevelFreqsKHz : availableFreqsKHz;
            if (list.isEmpty()) return -1;
            int bestIdx = 0;
            int bestDist = Math.abs(targetKHz - list.get(0));
            for (int i = 1; i < list.size(); i++) {
                int d = Math.abs(targetKHz - list.get(i));
                if (d < bestDist) {
                    bestDist = d;
                    bestIdx = i;
                }
            }
            return (list.size() - 1) - bestIdx;
        }

        int clampAndSnap(int targetKHz) {
            if (maxFreqKHz != null && targetKHz >= maxFreqKHz) {
                return maxFreqKHz;
            }
            if (minFreqKHz != null && targetKHz <= minFreqKHz) {
                return minFreqKHz;
            }
            if (availableFreqsKHz.isEmpty()) {
                return targetKHz;
            }
            int best = availableFreqsKHz.get(0);
            int bestDist = Math.abs(targetKHz - best);
            for (int i = 1; i < availableFreqsKHz.size(); i++) {
                int f = availableFreqsKHz.get(i);
                int d = Math.abs(targetKHz - f);
                if (d < bestDist) {
                    bestDist = d;
                    best = f;
                }
            }
            return best;
        }
    }

    public class CPUBridge {

        private final Map<String, PolicyInfo> cachedPolicies = Collections.synchronizedMap(new LinkedHashMap<>());
        private volatile GpuInfo cachedGpu = null;
        private volatile String preloadedCpuInfoJson = null;
        private final Object suLock = new Object();
        private volatile Process suProcess;
        private BufferedWriter suWriter;
        private BufferedReader suReader;
        private int suCommandSeq = 0;

        void preloadAndWarmup() {
            try {
                preloadedCpuInfoJson = getCPUInfo();
            } catch (Exception ignored) {
            }
            warmupSu();
        }

        @JavascriptInterface
        public String getPreloadedCPUInfo() {
            return preloadedCpuInfoJson != null ? preloadedCpuInfoJson : "";
        }

        @JavascriptInterface
        public void callAsync(final String requestId, final String action, final String payloadJson) {
            if (destroyed || bridgeExecutor == null || bridgeExecutor.isShutdown()) {
                return;
            }
            try {
                bridgeExecutor.execute(() -> {
                    String responseJson = "{}";
                    try {
                        if ("getCPUInfo".equals(action)) {
                            responseJson = getCPUInfo();
                        } else if ("scanCPUCores".equals(action)) {
                            responseJson = scanCPUCores();
                        } else if ("setSpeedWithGpu".equals(action)) {
                            JSONObject p = new JSONObject(payloadJson != null && !payloadJson.isEmpty() ? payloadJson : "{}");
                            int minFreq = p.optInt("minFreq", 0);
                            int maxFreq = p.optInt("maxFreq", 0);
                            int gpuFreq = p.optInt("gpuFreq", -1);
                            responseJson = setSpeedWithGpu(minFreq, maxFreq, gpuFreq);
                        }
                    } catch (Throwable t) {
                        try {
                            JSONObject err = new JSONObject();
                            err.put("success", false);
                            err.put("message", t.getMessage() != null ? t.getMessage() : "Bridge error");
                            responseJson = err.toString();
                        } catch (Exception ignored) {
                        }
                    }
                    final String finalResponse = responseJson;
                    if (!destroyed && mainHandler != null) {
                        mainHandler.post(() -> {
                            if (!destroyed && webView != null) {
                                String js = "window.__onAndroidCpuResult && window.__onAndroidCpuResult("
                                        + JSONObject.quote(requestId) + "," + JSONObject.quote(finalResponse) + ");";
                                webView.evaluateJavascript(js, null);
                            }
                        });
                    }
                });
            } catch (Throwable ignored) {
            }
        }

        void warmupSu() {
            synchronized (suLock) {
                try {
                    ensureSuLocked();
                } catch (Exception ignored) {
                }
            }
        }

        void shutdownSuAsync() {
            final Process active = suProcess;
            new Thread(() -> {
                if (active != null) {
                    try {
                        active.destroy();
                    } catch (Exception ignored) {
                    }
                }
                synchronized (suLock) {
                    if (suWriter != null) {
                        try {
                            suWriter.write("exit\n");
                            suWriter.flush();
                        } catch (Exception ignored) {
                        }
                    }
                    closeSuLocked();
                }
            }, "cpuspeed-su-shutdown").start();
        }

        private ScheduledFuture<?> scheduleWatchdog(final Process proc, long timeoutMs, final AtomicBoolean timedOut) {
            if (watchdogExecutor == null || watchdogExecutor.isShutdown() || proc == null) {
                return null;
            }
            try {
                return watchdogExecutor.schedule(() -> {
                    timedOut.set(true);
                    try {
                        proc.destroy();
                    } catch (Exception ignored) {
                    }
                }, timeoutMs, TimeUnit.MILLISECONDS);
            } catch (Exception ignored) {
                return null;
            }
        }

        private void closeSuLocked() {
            if (suWriter != null) {
                try {
                    suWriter.close();
                } catch (IOException ignored) {
                }
                suWriter = null;
            }
            if (suReader != null) {
                try {
                    suReader.close();
                } catch (IOException ignored) {
                }
                suReader = null;
            }
            if (suProcess != null) {
                try {
                    suProcess.destroy();
                } catch (Exception ignored) {
                }
                suProcess = null;
            }
        }

        private void ensureSuLocked() throws IOException {
            if (suProcess != null) {
                try {
                    suProcess.exitValue();
                    closeSuLocked();
                } catch (IllegalThreadStateException stillRunning) {
                    if (suWriter != null && suReader != null) {
                        return;
                    }
                    closeSuLocked();
                }
            }

            ProcessBuilder pb = new ProcessBuilder("su");
            pb.redirectErrorStream(true);
            suProcess = pb.start();
            suWriter = new BufferedWriter(new OutputStreamWriter(suProcess.getOutputStream(), "UTF-8"));
            suReader = new BufferedReader(new InputStreamReader(suProcess.getInputStream(), "UTF-8"));

            AtomicBoolean timedOut = new AtomicBoolean(false);
            ScheduledFuture<?> watchdog = scheduleWatchdog(suProcess, 2500L, timedOut);
            try {
                suWriter.write("echo __CPUSPEED_SU_READY__\n");
                suWriter.flush();

                String line;
                boolean ready = false;
                while ((line = suReader.readLine()) != null) {
                    if (line.contains("__CPUSPEED_SU_READY__")) {
                        ready = true;
                        break;
                    }
                }
                if (!ready) {
                    closeSuLocked();
                    throw new IOException(timedOut.get() ? "Root shell timed out" : "Root shell failed to initialize");
                }
            } finally {
                if (watchdog != null) {
                    watchdog.cancel(false);
                }
            }
        }

        private String execPersistentSu(String script) throws IOException {
            synchronized (suLock) {
                IOException lastError = null;
                for (int attempt = 0; attempt < 2; attempt++) {
                    ScheduledFuture<?> watchdog = null;
                    try {
                        ensureSuLocked();
                        int seq = ++suCommandSeq;
                        String marker = "__CPUSPEED_DONE_" + seq + "__:";

                        AtomicBoolean timedOut = new AtomicBoolean(false);
                        watchdog = scheduleWatchdog(suProcess, 3500L, timedOut);

                        suWriter.write(script);
                        if (!script.endsWith("\n")) {
                            suWriter.write('\n');
                        }
                        suWriter.write("echo \"" + marker + "$?\"\n");
                        suWriter.flush();

                        StringBuilder out = new StringBuilder();
                        String line;
                        boolean done = false;
                        while ((line = suReader.readLine()) != null) {
                            int idx = line.indexOf(marker);
                            if (idx >= 0) {
                                done = true;
                                break;
                            }
                            out.append(line).append('\n');
                        }
                        if (!done) {
                            throw new IOException(timedOut.get() ? "Root command timed out" : "Persistent su shell terminated unexpectedly");
                        }
                        return out.toString();
                    } catch (IOException e) {
                        lastError = e;
                        closeSuLocked();
                    } finally {
                        if (watchdog != null) {
                            watchdog.cancel(false);
                        }
                    }
                }
                throw lastError != null ? lastError : new IOException("Root shell unavailable");
            }
        }

        private int extractTrailingInt(String name) {
            int end = name.length();
            int start = end;
            while (start > 0 && Character.isDigit(name.charAt(start - 1))) {
                start--;
            }
            if (start == end) return Integer.MAX_VALUE;
            try {
                return Integer.parseInt(name.substring(start, end));
            } catch (NumberFormatException e) {
                return Integer.MAX_VALUE;
            }
        }

        private List<File> getCpuFreqDirs() {
            List<File> dirs = new ArrayList<>();

            File policyRoot = new File(CPUFREQ_POLICY_ROOT);
            File[] policyFiles = policyRoot.listFiles();
            if (policyFiles != null) {
                for (File f : policyFiles) {
                    if (f.isDirectory() && f.getName().startsWith("policy")) {
                        dirs.add(f);
                    }
                }
            }

            if (dirs.isEmpty()) {
                File cpuRoot = new File("/sys/devices/system/cpu");
                File[] cpuEntries = cpuRoot.listFiles();
                if (cpuEntries != null) {
                    for (File entry : cpuEntries) {
                        String n = entry.getName();
                        if (entry.isDirectory() && n.startsWith("cpu") && n.length() > 3 && Character.isDigit(n.charAt(3))) {
                            File freqDir = new File(entry, "cpufreq");
                            if (freqDir.exists() && freqDir.isDirectory()) {
                                dirs.add(freqDir);
                            }
                        }
                    }
                }
            }

            if (dirs.isEmpty()) {
                dirs.add(new File("/sys/devices/system/cpu/cpu0/cpufreq"));
            }

            Collections.sort(dirs, (a, b) -> {
                String pathA = a.getAbsolutePath();
                String pathB = b.getAbsolutePath();
                int idxA = extractTrailingInt(a.getName().equals("cpufreq") && a.getParentFile() != null ? a.getParentFile().getName() : a.getName());
                int idxB = extractTrailingInt(b.getName().equals("cpufreq") && b.getParentFile() != null ? b.getParentFile().getName() : b.getName());
                if (idxA != idxB) return Integer.compare(idxA, idxB);
                return pathA.compareTo(pathB);
            });
            return dirs;
        }

        private void readTimeInStateFreqsDirect(String path, TreeSet<Integer> out) {
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String trimmed = line.trim();
                    if (trimmed.isEmpty()) continue;
                    String[] parts = trimmed.split("\\s+");
                    if (parts.length >= 1) {
                        Integer v = parseIntSafe(parts[0]);
                        if (v != null && v > 0) out.add(v);
                    }
                }
            } catch (Exception ignored) {
            }
        }

        @JavascriptInterface
        public String getCPUInfo() {
            JSONObject obj = new JSONObject();
            int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
            try {
                List<File> dirs = getCpuFreqDirs();
                Integer globalMin = null;
                Integer globalMax = null;
                Integer globalCurrMin = null;
                Integer globalCurrMax = null;
                TreeSet<Integer> availableFreqs = new TreeSet<>();
                boolean needsRootRead = false;

                cachedPolicies.clear();

                for (File dir : dirs) {
                    String path = dir.getAbsolutePath() + "/";
                    PolicyInfo policy = new PolicyInfo(path);

                    Integer minFreq = readFreqDirect(path + "cpuinfo_min_freq");
                    Integer maxFreq = readFreqDirect(path + "cpuinfo_max_freq");
                    policy.hwMinFreq = minFreq;
                    policy.hwMaxFreq = maxFreq;
                    Integer currMin = readFreqDirect(path + "scaling_min_freq");
                    Integer currMax = readFreqDirect(path + "scaling_max_freq");

                    TreeSet<Integer> clusterAvail = new TreeSet<>();
                    readAvailableFreqsDirect(path + "scaling_available_frequencies", clusterAvail);
                    readAvailableFreqsDirect(path + "scaling_boost_frequencies", clusterAvail);
                    readTimeInStateFreqsDirect(path + "stats/time_in_state", clusterAvail);
                    for (Integer f : clusterAvail) {
                        policy.addAvailableFreq(f);
                    }
                    availableFreqs.addAll(clusterAvail);

                    if (!clusterAvail.isEmpty()) {
                        int lowestAvail = clusterAvail.first();
                        int highestAvail = clusterAvail.last();
                        minFreq = (minFreq == null) ? lowestAvail : Math.min(minFreq, lowestAvail);
                        maxFreq = (maxFreq == null) ? highestAvail : Math.max(maxFreq, highestAvail);
                    }

                    policy.minFreq = minFreq;
                    policy.maxFreq = maxFreq;

                    if (minFreq == null || maxFreq == null || currMin == null || currMax == null || clusterAvail.isEmpty()) {
                        needsRootRead = true;
                    }

                    if (minFreq != null) {
                        policy.addAvailableFreq(minFreq);
                        globalMin = (globalMin == null) ? minFreq : Math.min(globalMin, minFreq);
                        availableFreqs.add(minFreq);
                    }
                    if (maxFreq != null) {
                        policy.addAvailableFreq(maxFreq);
                        globalMax = (globalMax == null) ? maxFreq : Math.max(globalMax, maxFreq);
                        availableFreqs.add(maxFreq);
                    }
                    if (currMin != null) {
                        globalCurrMin = (globalCurrMin == null) ? currMin : Math.max(globalCurrMin, currMin);
                    }
                    if (currMax != null) {
                        globalCurrMax = (globalCurrMax == null) ? currMax : Math.max(globalCurrMax, currMax);
                    }

                    cachedPolicies.put(path, policy);
                }

                LinkedHashMap<Integer, Integer> coreMaxMap = new LinkedHashMap<>();

                if (needsRootRead) {
                    String suDump = runSuAndRead(
                            "DIRS=\"/sys/devices/system/cpu/cpufreq/policy*\"; " +
                            "set -- $DIRS; [ -d \"$1\" ] || DIRS=\"/sys/devices/system/cpu/cpu[0-9]*/cpufreq\"; " +
                            "for d in $DIRS; do " +
                            "[ -d \"$d\" ] || continue; " +
                            "echo \"DIR:$d\"; " +
                            "echo \"MIN:$(cat \"$d/cpuinfo_min_freq\" 2>/dev/null)\"; " +
                            "echo \"MAX:$(cat \"$d/cpuinfo_max_freq\" 2>/dev/null)\"; " +
                            "echo \"CMIN:$(cat \"$d/scaling_min_freq\" 2>/dev/null)\"; " +
                            "echo \"CMAX:$(cat \"$d/scaling_max_freq\" 2>/dev/null)\"; " +
                            "tis=\"\"; if [ -r \"$d/stats/time_in_state\" ]; then tis=$(awk '{printf \"%s \", $1}' \"$d/stats/time_in_state\" 2>/dev/null); fi; " +
                            "echo \"AVAIL:$(cat \"$d/scaling_available_frequencies\" 2>/dev/null) $(cat \"$d/scaling_boost_frequencies\" 2>/dev/null) $tis\"; " +
                            "done; " +
                            "for i in $(seq 0 63); do " +
                            "cd=\"/sys/devices/system/cpu/cpu$i/cpufreq\"; " +
                            "[ -d \"$cd\" ] || continue; " +
                            "f=$(cat \"$cd/scaling_max_freq\" 2>/dev/null); " +
                            "[ -z \"$f\" ] && f=$(cat \"$cd/cpuinfo_max_freq\" 2>/dev/null); " +
                            "[ -n \"$f\" ] && echo \"CORE:$f\"; " +
                            "done"
                    );
                    if (suDump != null) {
                        Integer rootCurrMin = null;
                        Integer rootCurrMax = null;
                        PolicyInfo current = null;
                        for (String rawLine : suDump.split("\n")) {
                            String line = rawLine.trim();
                            if (line.startsWith("DIR:")) {
                                String p = line.substring(4).trim() + "/";
                                current = cachedPolicies.get(p);
                                if (current == null) {
                                    current = new PolicyInfo(p);
                                    cachedPolicies.put(p, current);
                                }
                            } else if (line.startsWith("MIN:")) {
                                Integer v = parseIntSafe(line.substring(4));
                                if (v != null && v > 0) {
                                    if (current != null) {
                                        current.hwMinFreq = (current.hwMinFreq == null) ? v : Math.min(current.hwMinFreq, v);
                                        current.minFreq = (current.minFreq == null) ? v : Math.min(current.minFreq, v);
                                        current.addAvailableFreq(v);
                                    }
                                    globalMin = (globalMin == null) ? v : Math.min(globalMin, v);
                                    availableFreqs.add(v);
                                }
                            } else if (line.startsWith("MAX:")) {
                                Integer v = parseIntSafe(line.substring(4));
                                if (v != null && v > 0) {
                                    if (current != null) {
                                        current.hwMaxFreq = (current.hwMaxFreq == null) ? v : Math.max(current.hwMaxFreq, v);
                                        current.maxFreq = (current.maxFreq == null) ? v : Math.max(current.maxFreq, v);
                                        current.addAvailableFreq(v);
                                    }
                                    globalMax = (globalMax == null) ? v : Math.max(globalMax, v);
                                    availableFreqs.add(v);
                                }
                            } else if (line.startsWith("CMIN:")) {
                                Integer v = parseIntSafe(line.substring(5));
                                if (v != null && v > 0) {
                                    rootCurrMin = (rootCurrMin == null) ? v : Math.max(rootCurrMin, v);
                                }
                            } else if (line.startsWith("CMAX:")) {
                                Integer v = parseIntSafe(line.substring(5));
                                if (v != null && v > 0) {
                                    rootCurrMax = (rootCurrMax == null) ? v : Math.max(rootCurrMax, v);
                                }
                            } else if (line.startsWith("AVAIL:")) {
                                for (String tok : line.substring(6).trim().split("\\s+")) {
                                    Integer v = parseIntSafe(tok);
                                    if (v != null && v > 0) {
                                        if (current != null) {
                                            current.addAvailableFreq(v);
                                            current.minFreq = (current.minFreq == null) ? v : Math.min(current.minFreq, v);
                                            current.maxFreq = (current.maxFreq == null) ? v : Math.max(current.maxFreq, v);
                                        }
                                        globalMin = (globalMin == null) ? v : Math.min(globalMin, v);
                                        globalMax = (globalMax == null) ? v : Math.max(globalMax, v);
                                        availableFreqs.add(v);
                                    }
                                }
                            } else if (line.startsWith("CORE:")) {
                                Integer v = parseIntSafe(line.substring(5));
                                if (v != null && v > 0) {
                                    Integer c = coreMaxMap.get(v);
                                    coreMaxMap.put(v, c == null ? 1 : c + 1);
                                }
                            }
                        }
                        if (rootCurrMin != null) globalCurrMin = rootCurrMin;
                        if (rootCurrMax != null) globalCurrMax = rootCurrMax;
                        if (globalCurrMin == null) globalCurrMin = globalMin;
                        if (globalCurrMax == null) globalCurrMax = globalMax;
                    }
                }

                if (coreMaxMap.isEmpty()) {
                    for (int i = 0; i < cores; i++) {
                        String coreDir = "/sys/devices/system/cpu/cpu" + i + "/cpufreq/";
                        Integer freq = readFreqDirect(coreDir + "scaling_max_freq");
                        if (freq == null) {
                            freq = readFreqDirect(coreDir + "cpuinfo_max_freq");
                        }
                        if (freq != null) {
                            Integer c = coreMaxMap.get(freq);
                            coreMaxMap.put(freq, c == null ? 1 : c + 1);
                        }
                    }
                }

                obj.put("minFrequency", globalMin != null ? globalMin : JSONObject.NULL);
                obj.put("maxFrequency", globalMax != null ? globalMax : JSONObject.NULL);
                obj.put("currMinFrequency", globalCurrMin != null ? globalCurrMin : JSONObject.NULL);
                obj.put("currMaxFrequency", globalCurrMax != null ? globalCurrMax : JSONObject.NULL);
                obj.put("cores", cores);

                JSONArray availArr = new JSONArray();
                for (Integer f : availableFreqs) {
                    availArr.put(f);
                }
                obj.put("availableFrequencies", availArr);

                JSONArray clusterArray = new JSONArray();
                for (Map.Entry<Integer, Integer> entry : coreMaxMap.entrySet()) {
                    String ghz = String.format(Locale.GERMAN, "%.2f", entry.getKey() / 1_000_000.0);
                    clusterArray.put(entry.getValue() + " x " + ghz + " GHz");
                }
                obj.put("clusterLines", clusterArray);

                GpuInfo gpu = detectGpuInfo();
                cachedGpu = gpu;
                obj.put("gpu", buildGpuJson(gpu));
            } catch (Exception e) {
                try {
                    obj.put("minFrequency", JSONObject.NULL);
                    obj.put("maxFrequency", JSONObject.NULL);
                    obj.put("currMinFrequency", JSONObject.NULL);
                    obj.put("currMaxFrequency", JSONObject.NULL);
                    obj.put("cores", cores);
                    obj.put("availableFrequencies", new JSONArray());
                    obj.put("clusterLines", new JSONArray());
                    obj.put("gpu", buildGpuJson(null));
                } catch (Exception ignored) {
                }
            }
            return obj.toString();
        }

        private Integer normalizeToKHz(long raw) {
            if (raw <= 0) return null;
            if (raw >= 10_000_000L) {
                return (int) (raw / 1000L);
            }
            if (raw >= 10_000L) {
                return (int) raw;
            }
            return (int) (raw * 1000L);
        }

        private Long parseLongSafe(String s) {
            try {
                String trimmed = s.trim();
                if (trimmed.isEmpty()) return null;
                return Long.parseLong(trimmed);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        private Integer readNormalizedFreqDirect(String path) {
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                String line = br.readLine();
                if (line != null) {
                    Long raw = parseLongSafe(line);
                    if (raw != null) return normalizeToKHz(raw);
                }
            } catch (Exception ignored) {
            }
            return null;
        }

        private void readNormalizedFreqListDirect(String path, TreeSet<Integer> out) {
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                String line;
                while ((line = br.readLine()) != null) {
                    for (String tok : line.trim().split("\\s+")) {
                        Long raw = parseLongSafe(tok);
                        if (raw != null) {
                            Integer khz = normalizeToKHz(raw);
                            if (khz != null && khz > 0) out.add(khz);
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        private boolean isGpuDevfreqName(String name) {
            String lower = name.toLowerCase(Locale.US);
            return lower.contains("gpu")
                    || lower.contains("kgsl")
                    || lower.contains("mali")
                    || lower.contains("adreno")
                    || lower.contains("xclipse")
                    || lower.contains("immortalis")
                    || lower.contains("pvr")
                    || lower.contains("sgx")
                    || lower.contains("rgx");
        }

        private void parseMtkOppLines(String text, GpuInfo gpu) {
            if (text == null || text.isEmpty()) return;
            for (String rawLine : text.split("\n")) {
                String line = rawLine.trim();
                if (line.isEmpty()) continue;
                int oppIdx = -1;
                int lb = line.indexOf('[');
                int rb = line.indexOf(']');
                if (lb >= 0 && rb > lb) {
                    Integer parsedIdx = parseIntSafe(line.substring(lb + 1, rb));
                    if (parsedIdx != null) oppIdx = parsedIdx;
                }
                int freqPos = line.indexOf("freq");
                if (freqPos >= 0) {
                    String rest = line.substring(freqPos + 4);
                    StringBuilder digits = new StringBuilder();
                    boolean started = false;
                    for (int i = 0; i < rest.length(); i++) {
                        char c = rest.charAt(i);
                        if (Character.isDigit(c)) {
                            digits.append(c);
                            started = true;
                        } else if (started) {
                            break;
                        }
                    }
                    if (digits.length() > 0) {
                        Long raw = parseLongSafe(digits.toString());
                        Integer khz = raw != null ? normalizeToKHz(raw) : null;
                        if (khz != null && khz > 0) {
                            gpu.addAvailableFreqKHz(khz);
                            if (oppIdx >= 0 && !gpu.oppIndexByFreqKHz.containsKey(khz)) {
                                gpu.oppIndexByFreqKHz.put(khz, oppIdx);
                            }
                        }
                    }
                }
            }
        }

        private GpuInfo detectGpuInfo() {
            // 1. Direct check: Qualcomm Adreno (/sys/class/kgsl/kgsl-3d0)
            File kgslDir = new File("/sys/class/kgsl/kgsl-3d0");
            if (kgslDir.exists() && kgslDir.isDirectory()) {
                GpuInfo gpu = new GpuInfo();
                gpu.type = "kgsl";
                gpu.name = "Adreno (kgsl-3d0)";
                gpu.path = "/sys/class/kgsl/kgsl-3d0/";
                File dfDir = new File(kgslDir, "devfreq");
                if (dfDir.exists() && dfDir.isDirectory()) {
                    gpu.devfreqPath = dfDir.getAbsolutePath() + "/";
                }
                TreeSet<Integer> kgslAvail = new TreeSet<>();
                readNormalizedFreqListDirect(gpu.path + "gpu_available_frequencies", kgslAvail);
                for (Integer f : kgslAvail) {
                    gpu.addPwrlevelFreqKHz(f);
                    gpu.addAvailableFreqKHz(f);
                }
                if (gpu.devfreqPath != null) {
                    TreeSet<Integer> dfAvail = new TreeSet<>();
                    readNormalizedFreqListDirect(gpu.devfreqPath + "available_frequencies", dfAvail);
                    for (Integer f : dfAvail) gpu.addAvailableFreqKHz(f);
                }

                Integer maxF = gpu.devfreqPath != null ? readNormalizedFreqDirect(gpu.devfreqPath + "max_freq") : null;
                Integer hwMax = readNormalizedFreqDirect(gpu.path + "max_gpuclk");
                if (hwMax == null) hwMax = readNormalizedFreqDirect(gpu.path + "max_clock_mhz");
                Integer minF = gpu.devfreqPath != null ? readNormalizedFreqDirect(gpu.devfreqPath + "min_freq") : null;
                if (minF == null) minF = readNormalizedFreqDirect(gpu.path + "min_clock_mhz");

                if (!gpu.availableFreqsKHz.isEmpty()) {
                    int first = gpu.availableFreqsKHz.get(0);
                    int last = gpu.availableFreqsKHz.get(gpu.availableFreqsKHz.size() - 1);
                    gpu.minFreqKHz = (minF != null) ? Math.min(minF, first) : first;
                    gpu.maxFreqKHz = (hwMax != null) ? Math.max(hwMax, last) : last;
                    gpu.currFreqKHz = (maxF != null) ? maxF : gpu.maxFreqKHz;
                    return gpu;
                }
            }

            // 2. Direct check: Devfreq GPU nodes (Mali / Immortalis / Xclipse / PowerVR / Adreno devfreq)
            File devfreqRoot = new File("/sys/class/devfreq");
            File[] dfList = devfreqRoot.listFiles();
            if (dfList != null) {
                for (File df : dfList) {
                    if (!df.isDirectory() || !isGpuDevfreqName(df.getName())) continue;
                    String p = df.getAbsolutePath() + "/";
                    TreeSet<Integer> avail = new TreeSet<>();
                    readNormalizedFreqListDirect(p + "available_frequencies", avail);
                    if (!avail.isEmpty()) {
                        GpuInfo gpu = new GpuInfo();
                        gpu.type = "devfreq";
                        gpu.name = df.getName();
                        gpu.path = p;
                        for (Integer f : avail) gpu.addAvailableFreqKHz(f);
                        gpu.minFreqKHz = gpu.availableFreqsKHz.get(0);
                        gpu.maxFreqKHz = gpu.availableFreqsKHz.get(gpu.availableFreqsKHz.size() - 1);
                        Integer curMax = readNormalizedFreqDirect(p + "max_freq");
                        gpu.currFreqKHz = curMax != null ? Math.min(gpu.maxFreqKHz, Math.max(gpu.minFreqKHz, curMax)) : gpu.maxFreqKHz;
                        return gpu;
                    }
                }
            }

            // 3. Direct check: Samsung Exynos (/sys/kernel/gpu)
            File exynosGpu = new File("/sys/kernel/gpu");
            if (exynosGpu.exists() && exynosGpu.isDirectory()) {
                TreeSet<Integer> avail = new TreeSet<>();
                readNormalizedFreqListDirect("/sys/kernel/gpu/gpu_available_frequencies", avail);
                if (!avail.isEmpty()) {
                    GpuInfo gpu = new GpuInfo();
                    gpu.type = "exynos_gpu";
                    gpu.name = "Exynos GPU";
                    gpu.path = "/sys/kernel/gpu/";
                    for (Integer f : avail) gpu.addAvailableFreqKHz(f);
                    gpu.minFreqKHz = gpu.availableFreqsKHz.get(0);
                    gpu.maxFreqKHz = gpu.availableFreqsKHz.get(gpu.availableFreqsKHz.size() - 1);
                    try (BufferedReader br = new BufferedReader(new FileReader("/sys/kernel/gpu/gpu_max_clock"))) {
                        String line = br.readLine();
                        if (line != null) {
                            Long raw = parseLongSafe(line);
                            if (raw != null) {
                                gpu.rawUnitIsMHz = raw < 10_000L;
                                Integer khz = normalizeToKHz(raw);
                                if (khz != null) gpu.currFreqKHz = khz;
                            }
                        }
                    } catch (Exception ignored) {
                    }
                    if (gpu.currFreqKHz == null) gpu.currFreqKHz = gpu.maxFreqKHz;
                    return gpu;
                }
            }

            // 4. Root fallback probe across kgsl, devfreq, Exynos, and MediaTek gpufreq/gpufreqv2
            String dump = runSuAndRead(
                    "if [ -d /sys/class/kgsl/kgsl-3d0 ]; then " +
                    "  echo \"TYPE:kgsl\"; echo \"PATH:/sys/class/kgsl/kgsl-3d0/\"; " +
                    "  [ -d /sys/class/kgsl/kgsl-3d0/devfreq ] && echo \"DF:/sys/class/kgsl/kgsl-3d0/devfreq/\"; " +
                    "  echo \"KGSL_AVAIL:$(cat /sys/class/kgsl/kgsl-3d0/gpu_available_frequencies 2>/dev/null)\"; " +
                    "  echo \"AVAIL:$(cat /sys/class/kgsl/kgsl-3d0/devfreq/available_frequencies 2>/dev/null)\"; " +
                    "  echo \"MAX:$(cat /sys/class/kgsl/kgsl-3d0/max_gpuclk 2>/dev/null)\"; " +
                    "  echo \"CUR:$(cat /sys/class/kgsl/kgsl-3d0/devfreq/max_freq 2>/dev/null)\"; " +
                    "elif [ -e /proc/gpufreqv2/gpu_working_opp_table ]; then " +
                    "  echo \"TYPE:mtk_gpufreqv2\"; echo \"PATH:/proc/gpufreqv2/\"; " +
                    "  echo \"OPP_START\"; cat /proc/gpufreqv2/gpu_working_opp_table 2>/dev/null; echo \"OPP_END\"; " +
                    "  echo \"CUR:$(cat /sys/kernel/ged/hal/custom_upbound_gpu_freq 2>/dev/null)\"; " +
                    "elif [ -e /proc/gpufreq/gpufreq_opp_dump ]; then " +
                    "  echo \"TYPE:mtk_gpufreq\"; echo \"PATH:/proc/gpufreq/\"; " +
                    "  echo \"OPP_START\"; cat /proc/gpufreq/gpufreq_opp_dump 2>/dev/null; echo \"OPP_END\"; " +
                    "  echo \"CUR:$(cat /proc/gpufreq/gpufreq_opp_freq 2>/dev/null)\"; " +
                    "elif [ -d /sys/kernel/gpu ]; then " +
                    "  echo \"TYPE:exynos_gpu\"; echo \"PATH:/sys/kernel/gpu/\"; " +
                    "  echo \"AVAIL:$(cat /sys/kernel/gpu/gpu_available_frequencies 2>/dev/null)\"; " +
                    "  echo \"CUR:$(cat /sys/kernel/gpu/gpu_max_clock 2>/dev/null)\"; " +
                    "else " +
                    "  for d in /sys/class/devfreq/*; do " +
                    "    [ -d \"$d\" ] || continue; " +
                    "    n=$(basename \"$d\" | tr 'A-Z' 'a-z'); " +
                    "    case \"$n\" in *gpu*|*kgsl*|*mali*|*adreno*|*xclipse*|*immortalis*|*pvr*|*sgx*) " +
                    "      av=$(cat \"$d/available_frequencies\" 2>/dev/null); " +
                    "      [ -n \"$av\" ] && { echo \"TYPE:devfreq\"; echo \"NAME:$(basename \"$d\")\"; echo \"PATH:$d/\"; echo \"AVAIL:$av\"; echo \"CUR:$(cat \"$d/max_freq\" 2>/dev/null)\"; break; } ;; " +
                    "    esac; " +
                    "  done; " +
                    "fi"
            );

            if (dump == null || dump.trim().isEmpty()) {
                return null;
            }

            GpuInfo gpu = new GpuInfo();
            StringBuilder oppBuf = new StringBuilder();
            boolean inOpp = false;
            Long rawCur = null;

            for (String rawLine : dump.split("\n")) {
                String line = rawLine.trim();
                if (line.equals("OPP_START")) {
                    inOpp = true;
                } else if (line.equals("OPP_END")) {
                    inOpp = false;
                } else if (inOpp) {
                    oppBuf.append(line).append('\n');
                } else if (line.startsWith("TYPE:")) {
                    gpu.type = line.substring(5).trim();
                } else if (line.startsWith("NAME:")) {
                    gpu.name = line.substring(5).trim();
                } else if (line.startsWith("PATH:")) {
                    gpu.path = line.substring(5).trim();
                } else if (line.startsWith("DF:")) {
                    gpu.devfreqPath = line.substring(3).trim();
                } else if (line.startsWith("KGSL_AVAIL:")) {
                    for (String tok : line.substring(11).trim().split("\\s+")) {
                        Long raw = parseLongSafe(tok);
                        Integer khz = raw != null ? normalizeToKHz(raw) : null;
                        if (khz != null && khz > 0) {
                            gpu.addPwrlevelFreqKHz(khz);
                            gpu.addAvailableFreqKHz(khz);
                        }
                    }
                } else if (line.startsWith("AVAIL:")) {
                    for (String tok : line.substring(6).trim().split("\\s+")) {
                        Long raw = parseLongSafe(tok);
                        Integer khz = raw != null ? normalizeToKHz(raw) : null;
                        if (khz != null && khz > 0) gpu.addAvailableFreqKHz(khz);
                    }
                } else if (line.startsWith("MAX:")) {
                    Long raw = parseLongSafe(line.substring(4));
                    Integer khz = raw != null ? normalizeToKHz(raw) : null;
                    if (khz != null && khz > 0) gpu.addAvailableFreqKHz(khz);
                } else if (line.startsWith("CUR:")) {
                    rawCur = parseLongSafe(line.substring(4));
                }
            }

            if (gpu.type == null) return null;
            if (gpu.type.startsWith("mtk_")) {
                parseMtkOppLines(oppBuf.toString(), gpu);
                gpu.name = "MediaTek GPU";
            } else if ("kgsl".equals(gpu.type)) {
                gpu.name = "Adreno (kgsl-3d0)";
            } else if ("exynos_gpu".equals(gpu.type)) {
                gpu.name = "Exynos GPU";
                if (rawCur != null && rawCur > 0 && rawCur < 10_000L) gpu.rawUnitIsMHz = true;
            } else if (gpu.name == null) {
                gpu.name = "GPU";
            }

            if (gpu.availableFreqsKHz.isEmpty()) return null;
            gpu.minFreqKHz = gpu.availableFreqsKHz.get(0);
            gpu.maxFreqKHz = gpu.availableFreqsKHz.get(gpu.availableFreqsKHz.size() - 1);
            if (rawCur != null && rawCur > 0) {
                Integer curKhz = normalizeToKHz(rawCur);
                gpu.currFreqKHz = curKhz != null
                        ? Math.min(gpu.maxFreqKHz, Math.max(gpu.minFreqKHz, curKhz))
                        : gpu.maxFreqKHz;
            } else {
                gpu.currFreqKHz = gpu.maxFreqKHz;
            }
            return gpu;
        }

        private JSONObject buildGpuJson(GpuInfo gpu) {
            JSONObject gpuObj = new JSONObject();
            try {
                if (gpu == null || gpu.minFreqKHz == null || gpu.maxFreqKHz == null) {
                    gpuObj.put("supported", false);
                    gpuObj.put("name", "");
                    gpuObj.put("minFrequency", JSONObject.NULL);
                    gpuObj.put("maxFrequency", JSONObject.NULL);
                    gpuObj.put("currFrequency", JSONObject.NULL);
                    gpuObj.put("availableFrequencies", new JSONArray());
                    return gpuObj;
                }
                gpuObj.put("supported", true);
                gpuObj.put("name", gpu.name != null ? gpu.name : "GPU");
                gpuObj.put("minFrequency", gpu.minFreqKHz);
                gpuObj.put("maxFrequency", gpu.maxFreqKHz);
                gpuObj.put("currFrequency", gpu.currFreqKHz != null ? gpu.currFreqKHz : gpu.maxFreqKHz);
                JSONArray arr = new JSONArray();
                for (Integer f : gpu.availableFreqsKHz) {
                    arr.put(f);
                }
                gpuObj.put("availableFrequencies", arr);
            } catch (Exception ignored) {
            }
            return gpuObj;
        }

        @JavascriptInterface
        public String scanCPUCores() {
            JSONObject result = new JSONObject();
            try {
                String dump = runSuAndRead(
                        "for d in /sys/devices/system/cpu/cpufreq/policy*; do " +
                        "[ -d \"$d\" ] || continue; " +
                        "echo \"POLICY:$(basename \"$d\")|$d\"; " +
                        "echo \"CPUS:$(cat \"$d/related_cpus\" 2>/dev/null || cat \"$d/affected_cpus\" 2>/dev/null)\"; " +
                        "echo \"MIN:$(cat \"$d/cpuinfo_min_freq\" 2>/dev/null)\"; " +
                        "echo \"MAX:$(cat \"$d/cpuinfo_max_freq\" 2>/dev/null)\"; " +
                        "echo \"CMIN:$(cat \"$d/scaling_min_freq\" 2>/dev/null)\"; " +
                        "echo \"CMAX:$(cat \"$d/scaling_max_freq\" 2>/dev/null)\"; " +
                        "tis=\"\"; if [ -r \"$d/stats/time_in_state\" ]; then tis=$(awk '{printf \"%s \", $1}' \"$d/stats/time_in_state\" 2>/dev/null); fi; " +
                        "echo \"AVAIL:$(cat \"$d/scaling_available_frequencies\" 2>/dev/null) $(cat \"$d/scaling_boost_frequencies\" 2>/dev/null) $tis\"; " +
                        "done"
                );
                JSONArray policiesArr = new JSONArray();
                Integer scannedMax = null;
                if (dump != null) {
                    JSONObject currentObj = null;
                    Integer curMin = null;
                    Integer curMax = null;
                    for (String rawLine : dump.split("\n")) {
                        String line = rawLine.trim();
                        if (line.startsWith("POLICY:")) {
                            if (currentObj != null) {
                                currentObj.put("minFreq", curMin != null ? curMin : JSONObject.NULL);
                                currentObj.put("maxFreq", curMax != null ? curMax : JSONObject.NULL);
                                policiesArr.put(currentObj);
                            }
                            String[] parts = line.substring(7).split("\\|", 2);
                            currentObj = new JSONObject();
                            currentObj.put("name", parts[0]);
                            currentObj.put("path", parts.length > 1 ? parts[1] : "");
                            curMin = null;
                            curMax = null;
                        } else if (currentObj != null && line.startsWith("CPUS:")) {
                            currentObj.put("cpus", line.substring(5).trim());
                        } else if (currentObj != null && line.startsWith("MIN:")) {
                            Integer v = parseIntSafe(line.substring(4));
                            if (v != null && v > 0) curMin = (curMin == null) ? v : Math.min(curMin, v);
                        } else if (currentObj != null && line.startsWith("MAX:")) {
                            Integer v = parseIntSafe(line.substring(4));
                            if (v != null && v > 0) {
                                curMax = (curMax == null) ? v : Math.max(curMax, v);
                                scannedMax = (scannedMax == null) ? curMax : Math.max(scannedMax, curMax);
                            }
                        } else if (currentObj != null && line.startsWith("CMIN:")) {
                            Integer v = parseIntSafe(line.substring(5));
                            currentObj.put("currMin", v != null ? v : JSONObject.NULL);
                        } else if (currentObj != null && line.startsWith("CMAX:")) {
                            Integer v = parseIntSafe(line.substring(5));
                            currentObj.put("currMax", v != null ? v : JSONObject.NULL);
                        } else if (currentObj != null && line.startsWith("AVAIL:")) {
                            for (String tok : line.substring(6).trim().split("\\s+")) {
                                Integer v = parseIntSafe(tok);
                                if (v != null && v > 0) {
                                    curMin = (curMin == null) ? v : Math.min(curMin, v);
                                    curMax = (curMax == null) ? v : Math.max(curMax, v);
                                    scannedMax = (scannedMax == null) ? curMax : Math.max(scannedMax, curMax);
                                }
                            }
                        }
                    }
                    if (currentObj != null) {
                        currentObj.put("minFreq", curMin != null ? curMin : JSONObject.NULL);
                        currentObj.put("maxFreq", curMax != null ? curMax : JSONObject.NULL);
                        policiesArr.put(currentObj);
                    }
                }

                JSONObject info = new JSONObject(getCPUInfo());
                if (scannedMax != null) {
                    int existingMax = info.optInt("maxFrequency", 0);
                    if (scannedMax > existingMax) {
                        info.put("maxFrequency", scannedMax);
                    }
                }
                info.put("policies", policiesArr);
                return info.toString();
            } catch (Exception e) {
                try {
                    result = new JSONObject(getCPUInfo());
                    result.put("policies", new JSONArray());
                } catch (Exception ignored) {
                }
                return result.toString();
            }
        }

        @JavascriptInterface
        public String setSpeed(int minFreq, int maxFreq) {
            return setSpeedWithGpu(minFreq, maxFreq, -1);
        }

        @JavascriptInterface
        public String setSpeedWithGpu(int minFreq, int maxFreq, int gpuFreq) {
            JSONObject result = new JSONObject();
            try {
                if (cachedPolicies.isEmpty() || (gpuFreq > 0 && cachedGpu == null)) {
                    getCPUInfo();
                }

                List<PolicyInfo> orderedPolicies;
                synchronized (cachedPolicies) {
                    orderedPolicies = new ArrayList<>(cachedPolicies.values());
                }
                Collections.sort(orderedPolicies, (a, b) -> {
                    String nameA = new File(a.path).getName();
                    String nameB = new File(b.path).getName();
                    if (nameA.equals("cpufreq")) nameA = new File(a.path).getParentFile().getName();
                    if (nameB.equals("cpufreq")) nameB = new File(b.path).getParentFile().getName();
                    int idxA = extractTrailingInt(nameA);
                    int idxB = extractTrailingInt(nameB);
                    if (idxA != idxB) return Integer.compare(idxA, idxB);
                    return a.path.compareTo(b.path);
                });

                StringBuilder script = new StringBuilder();

                if (!orderedPolicies.isEmpty()) {
                    script.append("apply_all() {\n");
                    for (PolicyInfo policy : orderedPolicies) {
                        int targetMax = policy.clampAndSnapMax(maxFreq);
                        int targetMin = policy.clampAndSnapMin(minFreq, targetMax);
                        String base = policy.path;
                        script.append("  echo ").append(targetMax).append(" > ").append(base).append("scaling_max_freq 2>/dev/null\n");
                        script.append("  echo ").append(targetMin).append(" > ").append(base).append("scaling_min_freq 2>/dev/null\n");
                        script.append("  echo ").append(targetMax).append(" > ").append(base).append("scaling_max_freq 2>/dev/null\n");
                        script.append("  echo ").append(targetMin).append(" > ").append(base).append("scaling_min_freq 2>/dev/null\n");
                    }
                    script.append("}\n");

                    // Apply MediaTek PPM hard userlimit using strictly sorted cluster indices & hardware bounds
                    script.append("if [ -e /proc/ppm/policy/hard_userlimit_max_cpu_freq ]; then\n");
                    int clusterIdx = 0;
                    for (PolicyInfo policy : orderedPolicies) {
                        int targetMax = policy.clampAndSnapMax(maxFreq);
                        int targetMin = policy.clampAndSnapMin(minFreq, targetMax);
                        if (policy.hwMaxFreq != null && targetMax > policy.hwMaxFreq) targetMax = policy.hwMaxFreq;
                        if (policy.hwMinFreq != null && targetMin < policy.hwMinFreq) targetMin = policy.hwMinFreq;
                        if (targetMin > targetMax) targetMin = targetMax;
                        script.append("  echo \"").append(clusterIdx).append(" ").append(targetMax).append("\" > /proc/ppm/policy/hard_userlimit_max_cpu_freq 2>/dev/null\n");
                        script.append("  echo \"").append(clusterIdx).append(" ").append(targetMin).append("\" > /proc/ppm/policy/hard_userlimit_min_cpu_freq 2>/dev/null\n");
                        clusterIdx++;
                    }
                    script.append("fi\n");
                } else {
                    script.append("REQ_MIN=").append(minFreq).append("\n");
                    script.append("REQ_MAX=").append(maxFreq).append("\n");
                    script.append("snap_freq() {\n");
                    script.append("  t=$1; cmin=$2; cmax=$3; av=\"$4\"\n");
                    script.append("  if [ -n \"$cmax\" ] && [ \"$t\" -ge \"$cmax\" ]; then echo \"$cmax\"; return; fi\n");
                    script.append("  if [ -n \"$cmin\" ] && [ \"$t\" -le \"$cmin\" ]; then echo \"$cmin\"; return; fi\n");
                    script.append("  if [ -n \"$av\" ]; then\n");
                    script.append("    best=\"\"; bestd=999999999\n");
                    script.append("    for f in $av; do\n");
                    script.append("      d=$((t - f)); [ \"$d\" -lt 0 ] && d=$((-d))\n");
                    script.append("      if [ \"$d\" -lt \"$bestd\" ]; then bestd=$d; best=$f; fi\n");
                    script.append("    done\n");
                    script.append("    [ -n \"$best\" ] && t=$best\n");
                    script.append("  fi\n");
                    script.append("  echo \"$t\"\n");
                    script.append("}\n");
                    script.append("apply_all() {\n");
                    script.append("  DIRS=\"/sys/devices/system/cpu/cpufreq/policy*\"\n");
                    script.append("  set -- $DIRS; [ -d \"$1\" ] || DIRS=\"/sys/devices/system/cpu/cpu[0-9]*/cpufreq\"\n");
                    script.append("  for d in $DIRS; do\n");
                    script.append("    [ -d \"$d\" ] || continue\n");
                    script.append("    cmin=$(cat \"$d/cpuinfo_min_freq\" 2>/dev/null)\n");
                    script.append("    cmax=$(cat \"$d/cpuinfo_max_freq\" 2>/dev/null)\n");
                    script.append("    cav=\"$(cat \"$d/scaling_available_frequencies\" 2>/dev/null) $(cat \"$d/scaling_boost_frequencies\" 2>/dev/null)\"\n");
                    script.append("    tmax=$(snap_freq \"$REQ_MAX\" \"$cmin\" \"$cmax\" \"$cav\")\n");
                    script.append("    tmin=$(snap_freq \"$REQ_MIN\" \"$cmin\" \"$tmax\" \"$cav\")\n");
                    script.append("    [ \"$tmin\" -gt \"$tmax\" ] && tmin=$tmax\n");
                    script.append("    echo \"$tmax\" > \"$d/scaling_max_freq\" 2>/dev/null\n");
                    script.append("    echo \"$tmin\" > \"$d/scaling_min_freq\" 2>/dev/null\n");
                    script.append("    echo \"$tmax\" > \"$d/scaling_max_freq\" 2>/dev/null\n");
                    script.append("    echo \"$tmin\" > \"$d/scaling_min_freq\" 2>/dev/null\n");
                    script.append("  done\n");
                    script.append("}\n");
                }

                // Exynos / global cpufreq ceiling interface if present
                script.append("if [ -e /sys/power/cpufreq_max_limit ]; then\n");
                script.append("  echo ").append(maxFreq).append(" > /sys/power/cpufreq_max_limit 2>/dev/null\n");
                script.append("fi\n");
                script.append("if [ -e /sys/power/cpufreq_min_limit ]; then\n");
                script.append("  echo ").append(minFreq).append(" > /sys/power/cpufreq_min_limit 2>/dev/null\n");
                script.append("fi\n");

                script.append("apply_all\n");

                // Lock both GPU min and max to the selected frequency via thermal-safe interfaces
                Integer appliedTargetGpuKHz = null;
                GpuInfo gpu = cachedGpu;
                if (gpuFreq > 0 && gpu != null && gpu.minFreqKHz != null && gpu.maxFreqKHz != null) {
                    int targetGpuKHz = gpu.clampAndSnap(gpuFreq);
                    appliedTargetGpuKHz = targetGpuKHz;
                    long targetGpuHz = targetGpuKHz * 1000L;
                    int targetGpuMHz = Math.round(targetGpuKHz / 1000.0f);

                    if ("kgsl".equals(gpu.type)) {
                        String df = gpu.devfreqPath;
                        if (df != null) {
                            script.append("echo ").append(targetGpuHz).append(" > ").append(df).append("max_freq 2>/dev/null\n");
                            script.append("echo ").append(targetGpuHz).append(" > ").append(df).append("min_freq 2>/dev/null\n");
                            script.append("echo ").append(targetGpuHz).append(" > ").append(df).append("max_freq 2>/dev/null\n");
                            script.append("echo ").append(targetGpuHz).append(" > ").append(df).append("min_freq 2>/dev/null\n");
                        }
                        script.append("if [ -e ").append(gpu.path).append("max_clock_mhz ]; then\n");
                        script.append("  echo ").append(targetGpuMHz).append(" > ").append(gpu.path).append("max_clock_mhz 2>/dev/null\n");
                        script.append("  echo ").append(targetGpuMHz).append(" > ").append(gpu.path).append("min_clock_mhz 2>/dev/null\n");
                        script.append("  echo ").append(targetGpuMHz).append(" > ").append(gpu.path).append("max_clock_mhz 2>/dev/null\n");
                        script.append("  echo ").append(targetGpuMHz).append(" > ").append(gpu.path).append("min_clock_mhz 2>/dev/null\n");
                        script.append("fi\n");
                        int pwrLevel = gpu.findKgslPwrLevel(targetGpuKHz);
                        if (pwrLevel >= 0) {
                            script.append("if [ -e ").append(gpu.path).append("min_pwrlevel ]; then\n");
                            script.append("  npl=$(cat ").append(gpu.path).append("num_pwrlevels 2>/dev/null)\n");
                            script.append("  if [ -z \"$npl\" ] || [ ").append(pwrLevel).append(" -lt \"$npl\" ] 2>/dev/null; then\n");
                            script.append("    echo ").append(pwrLevel).append(" > ").append(gpu.path).append("max_pwrlevel 2>/dev/null\n");
                            script.append("    echo ").append(pwrLevel).append(" > ").append(gpu.path).append("min_pwrlevel 2>/dev/null\n");
                            script.append("    echo ").append(pwrLevel).append(" > ").append(gpu.path).append("max_pwrlevel 2>/dev/null\n");
                            script.append("    echo ").append(pwrLevel).append(" > ").append(gpu.path).append("min_pwrlevel 2>/dev/null\n");
                            script.append("  fi\n");
                            script.append("fi\n");
                        }
                    } else if ("devfreq".equals(gpu.type)) {
                        script.append("echo ").append(targetGpuHz).append(" > ").append(gpu.path).append("max_freq 2>/dev/null\n");
                        script.append("echo ").append(targetGpuHz).append(" > ").append(gpu.path).append("min_freq 2>/dev/null\n");
                        script.append("echo ").append(targetGpuHz).append(" > ").append(gpu.path).append("max_freq 2>/dev/null\n");
                        script.append("echo ").append(targetGpuHz).append(" > ").append(gpu.path).append("min_freq 2>/dev/null\n");
                    } else if ("exynos_gpu".equals(gpu.type)) {
                        int val = gpu.rawUnitIsMHz ? targetGpuMHz : targetGpuKHz;
                        script.append("echo ").append(val).append(" > ").append(gpu.path).append("gpu_max_clock 2>/dev/null\n");
                        script.append("echo ").append(val).append(" > ").append(gpu.path).append("gpu_min_clock 2>/dev/null\n");
                        script.append("echo ").append(val).append(" > ").append(gpu.path).append("gpu_max_clock 2>/dev/null\n");
                        script.append("echo ").append(val).append(" > ").append(gpu.path).append("gpu_min_clock 2>/dev/null\n");
                    } else if ("mtk_gpufreqv2".equals(gpu.type)) {
                        Integer oppIdx = gpu.oppIndexByFreqKHz.get(targetGpuKHz);
                        if (oppIdx != null && oppIdx >= 0) {
                            script.append("if [ -e /proc/gpufreqv2/fix_target_opp_index ]; then echo ").append(oppIdx).append(" > /proc/gpufreqv2/fix_target_opp_index 2>/dev/null; fi\n");
                        }
                        script.append("if [ -e /sys/kernel/ged/hal/custom_upbound_gpu_freq ]; then\n");
                        script.append("  cur_ged=$(cat /sys/kernel/ged/hal/custom_upbound_gpu_freq 2>/dev/null)\n");
                        script.append("  if [ -n \"$cur_ged\" ] && [ \"$cur_ged\" -ge 10000 ] 2>/dev/null; then\n");
                        script.append("    echo ").append(targetGpuKHz).append(" > /sys/kernel/ged/hal/custom_upbound_gpu_freq 2>/dev/null\n");
                        script.append("    echo ").append(targetGpuKHz).append(" > /sys/kernel/ged/hal/custom_boost_gpu_freq 2>/dev/null\n");
                        if (oppIdx != null && oppIdx >= 0) {
                            script.append("  else\n");
                            script.append("    echo ").append(oppIdx).append(" > /sys/kernel/ged/hal/custom_upbound_gpu_freq 2>/dev/null\n");
                            script.append("    echo ").append(oppIdx).append(" > /sys/kernel/ged/hal/custom_boost_gpu_freq 2>/dev/null\n");
                        }
                        script.append("  fi\n");
                        script.append("fi\n");
                    } else if ("mtk_gpufreq".equals(gpu.type)) {
                        script.append("if [ -e /proc/gpufreq/gpufreq_opp_freq ]; then echo ").append(targetGpuKHz).append(" > /proc/gpufreq/gpufreq_opp_freq 2>/dev/null; fi\n");
                    }
                }

                script.append("i=0; while [ $i -lt 64 ]; do\n");
                script.append("  cd=\"/sys/devices/system/cpu/cpu$i/cpufreq\"\n");
                script.append("  if [ -d \"$cd\" ]; then\n");
                script.append("    f=$(cat \"$cd/scaling_max_freq\" 2>/dev/null)\n");
                script.append("    [ -n \"$f\" ] && echo \"CORE:$f\"\n");
                script.append("  elif [ $i -ge 8 ] && [ ! -d \"/sys/devices/system/cpu/cpu$i\" ]; then\n");
                script.append("    break\n");
                script.append("  fi\n");
                script.append("  i=$((i + 1))\n");
                script.append("done\n");
                script.append("echo __CPUSPEED_OK__\n");

                String out = execPersistentSu(script.toString());
                boolean markerSeen = false;
                LinkedHashMap<Integer, Integer> coreMaxMap = new LinkedHashMap<>();
                for (String rawLine : out.split("\n")) {
                    String line = rawLine.trim();
                    if (line.contains("__CPUSPEED_OK__")) {
                        markerSeen = true;
                    } else if (line.startsWith("CORE:")) {
                        Integer v = parseIntSafe(line.substring(5));
                        if (v != null && v > 0) {
                            Integer c = coreMaxMap.get(v);
                            coreMaxMap.put(v, c == null ? 1 : c + 1);
                        }
                    }
                }

                if (markerSeen && appliedTargetGpuKHz != null && gpu != null) {
                    gpu.currFreqKHz = appliedTargetGpuKHz;
                }

                JSONArray clusterArray = new JSONArray();
                for (Map.Entry<Integer, Integer> entry : coreMaxMap.entrySet()) {
                    String ghz = String.format(Locale.GERMAN, "%.2f", entry.getKey() / 1_000_000.0);
                    clusterArray.put(entry.getValue() + " x " + ghz + " GHz");
                }

                result.put("success", markerSeen);
                result.put("clusterLines", clusterArray);
                if (appliedTargetGpuKHz != null) {
                    result.put("gpuFreq", appliedTargetGpuKHz);
                }
                result.put("message", markerSeen
                        ? "Applied CPU & GPU speed via persistent root shell"
                        : "Root command failed");
            } catch (Exception e) {
                try {
                    result.put("success", false);
                    result.put("message", "Root access unavailable: " + e.getMessage());
                } catch (Exception ignored) {
                }
            }
            return result.toString();
        }

        private Integer parseIntSafe(String s) {
            try {
                String trimmed = s.trim();
                if (trimmed.isEmpty()) return null;
                return Integer.parseInt(trimmed);
            } catch (NumberFormatException e) {
                return null;
            }
        }

        private void readAvailableFreqsDirect(String path, TreeSet<Integer> out) {
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                String line = br.readLine();
                if (line != null) {
                    for (String token : line.trim().split("\\s+")) {
                        Integer v = parseIntSafe(token);
                        if (v != null) out.add(v);
                    }
                }
            } catch (Exception ignored) {
            }
        }

        private Integer readFreqDirect(String path) {
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                String line = br.readLine();
                if (line != null) {
                    return parseIntSafe(line);
                }
            } catch (Exception ignored) {
            }
            return null;
        }

        private String runSuAndRead(String cmd) {
            try {
                return execPersistentSu(cmd);
            } catch (Exception e) {
                return null;
            }
        }
    }
}
