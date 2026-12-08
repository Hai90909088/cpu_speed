package com.yihengquan.cpuspeed;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;

public class MainActivity extends Activity {

    private static final String APP_ORIGIN = "https://appassets.androidplatform.net";
    private static final String CPUFREQ_POLICY_ROOT = "/sys/devices/system/cpu/cpufreq";
    private WebView webView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);

        webView.addJavascriptInterface(new CPUBridge(), "AndroidCPU");
        webView.setWebViewClient(new LocalAssetWebViewClient());
        webView.loadUrl(APP_ORIGIN + "/index.html");
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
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
                    return null;
                }
            }
            return super.shouldInterceptRequest(view, request);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri url = request.getUrl();
            if (url != null && !"appassets.androidplatform.net".equals(url.getHost())) {
                Intent intent = new Intent(Intent.ACTION_VIEW, url);
                startActivity(intent);
                return true;
            }
            return false;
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

    public class CPUBridge {

        private final Map<String, PolicyInfo> cachedPolicies = new ConcurrentHashMap<>();
        private volatile Integer cachedGlobalMax = null;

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

                cachedGlobalMax = globalMax;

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
            } catch (Exception e) {
                try {
                    obj.put("minFrequency", JSONObject.NULL);
                    obj.put("maxFrequency", JSONObject.NULL);
                    obj.put("currMinFrequency", JSONObject.NULL);
                    obj.put("currMaxFrequency", JSONObject.NULL);
                    obj.put("cores", cores);
                    obj.put("availableFrequencies", new JSONArray());
                    obj.put("clusterLines", new JSONArray());
                } catch (Exception ignored) {
                }
            }
            return obj.toString();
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
                        cachedGlobalMax = scannedMax;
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
            JSONObject result = new JSONObject();
            Process process = null;
            DataOutputStream os = null;
            try {
                if (cachedPolicies.isEmpty()) {
                    getCPUInfo();
                }

                StringBuilder script = new StringBuilder();

                // Enable cpufreq boost if requesting top chip frequency so boost bins on any SoC are unlocked
                if (cachedGlobalMax == null || maxFreq >= cachedGlobalMax) {
                    script.append("if [ -e /sys/devices/system/cpu/cpufreq/boost ]; then\n");
                    script.append("  chmod 644 /sys/devices/system/cpu/cpufreq/boost 2>/dev/null\n");
                    script.append("  echo 1 > /sys/devices/system/cpu/cpufreq/boost 2>/dev/null\n");
                    script.append("fi\n");
                }

                if (!cachedPolicies.isEmpty()) {
                    script.append("apply_all() {\n");
                    for (PolicyInfo policy : cachedPolicies.values()) {
                        int targetMax = policy.clampAndSnapMax(maxFreq);
                        int targetMin = policy.clampAndSnapMin(minFreq, targetMax);
                        String base = policy.path;
                        script.append("  (\n");
                        script.append("    chmod 644 ").append(base).append("scaling_max_freq ").append(base).append("scaling_min_freq 2>/dev/null\n");
                        script.append("    echo ").append(targetMax).append(" > ").append(base).append("scaling_max_freq 2>/dev/null\n");
                        script.append("    echo ").append(targetMin).append(" > ").append(base).append("scaling_min_freq 2>/dev/null\n");
                        script.append("    echo ").append(targetMax).append(" > ").append(base).append("scaling_max_freq 2>/dev/null\n");
                        script.append("  ) &\n");
                    }
                    script.append("  wait\n");
                    script.append("}\n");

                    // Clear/apply MediaTek PPM hard userlimit if present on Dimensity / Helio SoCs
                    script.append("if [ -e /proc/ppm/policy/hard_userlimit_max_cpu_freq ]; then\n");
                    int clusterIdx = 0;
                    for (PolicyInfo policy : cachedPolicies.values()) {
                        int targetMax = policy.clampAndSnapMax(maxFreq);
                        int targetMin = policy.clampAndSnapMin(minFreq, targetMax);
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
                    script.append("    (\n");
                    script.append("      cmin=$(cat \"$d/cpuinfo_min_freq\" 2>/dev/null)\n");
                    script.append("      cmax=$(cat \"$d/cpuinfo_max_freq\" 2>/dev/null)\n");
                    script.append("      cav=\"$(cat \"$d/scaling_available_frequencies\" 2>/dev/null) $(cat \"$d/scaling_boost_frequencies\" 2>/dev/null)\"\n");
                    script.append("      tmax=$(snap_freq \"$REQ_MAX\" \"$cmin\" \"$cmax\" \"$cav\")\n");
                    script.append("      tmin=$(snap_freq \"$REQ_MIN\" \"$cmin\" \"$tmax\" \"$cav\")\n");
                    script.append("      [ \"$tmin\" -gt \"$tmax\" ] && tmin=$tmax\n");
                    script.append("      chmod 644 \"$d/scaling_max_freq\" \"$d/scaling_min_freq\" 2>/dev/null\n");
                    script.append("      echo \"$tmax\" > \"$d/scaling_max_freq\" 2>/dev/null\n");
                    script.append("      echo \"$tmin\" > \"$d/scaling_min_freq\" 2>/dev/null\n");
                    script.append("      echo \"$tmax\" > \"$d/scaling_max_freq\" 2>/dev/null\n");
                    script.append("    ) &\n");
                    script.append("  done\n");
                    script.append("  wait\n");
                    script.append("}\n");
                }

                // Dynamic core scan (supports 4, 8, 10, 12, 16+ core SoCs) for Qualcomm msm_performance
                script.append("if [ -e /sys/module/msm_performance/parameters/cpu_max_freq ]; then\n");
                script.append("  max_s=\"\"; min_s=\"\"\n");
                script.append("  for i in $(seq 0 63); do\n");
                script.append("    cd=\"/sys/devices/system/cpu/cpu$i/cpufreq\"\n");
                script.append("    [ -d \"$cd\" ] || continue\n");
                script.append("    cmax=$(cat \"$cd/cpuinfo_max_freq\" 2>/dev/null)\n");
                script.append("    cmin=$(cat \"$cd/cpuinfo_min_freq\" 2>/dev/null)\n");
                script.append("    tmax=").append(maxFreq).append("; tmin=").append(minFreq).append("\n");
                script.append("    [ -n \"$cmax\" ] && [ \"$tmax\" -gt \"$cmax\" ] && tmax=$cmax\n");
                script.append("    [ -n \"$cmin\" ] && [ \"$tmax\" -lt \"$cmin\" ] && tmax=$cmin\n");
                script.append("    [ -n \"$cmin\" ] && [ \"$tmin\" -lt \"$cmin\" ] && tmin=$cmin\n");
                script.append("    [ \"$tmin\" -gt \"$tmax\" ] && tmin=$tmax\n");
                script.append("    max_s=\"$max_s $i:$tmax\"; min_s=\"$min_s $i:$tmin\"\n");
                script.append("  done\n");
                script.append("  chmod 644 /sys/module/msm_performance/parameters/cpu_max_freq /sys/module/msm_performance/parameters/cpu_min_freq 2>/dev/null\n");
                script.append("  echo \"${max_s# }\" > /sys/module/msm_performance/parameters/cpu_max_freq 2>/dev/null\n");
                script.append("  echo \"${min_s# }\" > /sys/module/msm_performance/parameters/cpu_min_freq 2>/dev/null\n");
                script.append("fi\n");

                // Exynos / global cpufreq ceiling interface if present
                script.append("if [ -e /sys/power/cpufreq_max_limit ]; then\n");
                script.append("  echo ").append(maxFreq).append(" > /sys/power/cpufreq_max_limit 2>/dev/null\n");
                script.append("fi\n");
                script.append("if [ -e /sys/power/cpufreq_min_limit ]; then\n");
                script.append("  echo ").append(minFreq).append(" > /sys/power/cpufreq_min_limit 2>/dev/null\n");
                script.append("fi\n");

                script.append("apply_all\n");
                script.append("sleep 0.05\n");
                script.append("apply_all\n");
                script.append("echo __CPUSPEED_OK__\n");
                script.append("exit 0\n");

                process = Runtime.getRuntime().exec("su");
                os = new DataOutputStream(process.getOutputStream());
                os.writeBytes(script.toString());
                os.flush();

                BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream()));
                boolean markerSeen = false;
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.contains("__CPUSPEED_OK__")) {
                        markerSeen = true;
                    }
                }
                br.close();

                int exitCode = process.waitFor();
                boolean ok = markerSeen || exitCode == 0;
                result.put("success", ok);
                result.put("message", ok
                        ? "Applied CPU speed via root"
                        : "Root command failed (exit code " + exitCode + ")");
            } catch (Exception e) {
                try {
                    result.put("success", false);
                    result.put("message", "Root access unavailable: " + e.getMessage());
                } catch (Exception ignored) {
                }
            } finally {
                try {
                    if (os != null) os.close();
                } catch (IOException ignored) {
                }
                if (process != null) process.destroy();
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
            Process p = null;
            try {
                p = Runtime.getRuntime().exec(new String[]{"su", "-c", cmd});
                BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append('\n');
                }
                br.close();
                p.waitFor();
                return sb.toString();
            } catch (Exception e) {
                return null;
            } finally {
                if (p != null) p.destroy();
            }
        }
    }
}
