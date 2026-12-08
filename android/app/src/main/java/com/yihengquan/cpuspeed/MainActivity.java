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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

public class MainActivity extends Activity {

    private static final String APP_ORIGIN = "https://appassets.androidplatform.net";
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

    public class CPUBridge {

        private List<File> getCpuFreqDirs() {
            List<File> dirs = new ArrayList<>();

            File policyRoot = new File("/sys/devices/system/cpu/cpufreq");
            File[] policyFiles = policyRoot.listFiles();
            if (policyFiles != null) {
                for (File f : policyFiles) {
                    if (f.isDirectory() && f.getName().startsWith("policy")) {
                        dirs.add(f);
                    }
                }
            }

            if (dirs.isEmpty()) {
                int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
                for (int i = 0; i < cores; i++) {
                    File f = new File("/sys/devices/system/cpu/cpu" + i + "/cpufreq");
                    if (f.exists() && f.isDirectory()) {
                        dirs.add(f);
                    }
                }
            }

            if (dirs.isEmpty()) {
                dirs.add(new File("/sys/devices/system/cpu/cpu0/cpufreq"));
            }
            return dirs;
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

                for (File dir : dirs) {
                    String path = dir.getAbsolutePath() + "/";
                    Integer minFreq = readFreqDirect(path + "cpuinfo_min_freq");
                    Integer maxFreq = readFreqDirect(path + "cpuinfo_max_freq");
                    Integer currMin = readFreqDirect(path + "scaling_min_freq");
                    Integer currMax = readFreqDirect(path + "scaling_max_freq");

                    TreeSet<Integer> clusterAvail = new TreeSet<>();
                    readAvailableFreqsDirect(path + "scaling_available_frequencies", clusterAvail);
                    availableFreqs.addAll(clusterAvail);

                    if (minFreq == null || maxFreq == null || currMin == null || currMax == null || clusterAvail.isEmpty()) {
                        needsRootRead = true;
                    }

                    if (minFreq != null) {
                        globalMin = (globalMin == null) ? minFreq : Math.min(globalMin, minFreq);
                        availableFreqs.add(minFreq);
                    }
                    if (maxFreq != null) {
                        globalMax = (globalMax == null) ? maxFreq : Math.max(globalMax, maxFreq);
                        availableFreqs.add(maxFreq);
                    }
                    if (currMin != null) {
                        globalCurrMin = (globalCurrMin == null) ? currMin : Math.max(globalCurrMin, currMin);
                    }
                    if (currMax != null) {
                        globalCurrMax = (globalCurrMax == null) ? currMax : Math.max(globalCurrMax, currMax);
                    }
                }

                LinkedHashMap<Integer, Integer> coreMaxMap = new LinkedHashMap<>();

                if (needsRootRead) {
                    String suDump = runSuAndRead(
                            "for d in /sys/devices/system/cpu/cpufreq/policy* /sys/devices/system/cpu/cpu*/cpufreq; do " +
                            "[ -d \"$d\" ] || continue; " +
                            "echo \"MIN:$(cat \"$d/cpuinfo_min_freq\" 2>/dev/null)\"; " +
                            "echo \"MAX:$(cat \"$d/cpuinfo_max_freq\" 2>/dev/null)\"; " +
                            "echo \"CMIN:$(cat \"$d/scaling_min_freq\" 2>/dev/null)\"; " +
                            "echo \"CMAX:$(cat \"$d/scaling_max_freq\" 2>/dev/null)\"; " +
                            "echo \"AVAIL:$(cat \"$d/scaling_available_frequencies\" 2>/dev/null)\"; " +
                            "done; " +
                            "for i in 0 1 2 3 4 5 6 7 8 9 10 11; do " +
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
                        for (String rawLine : suDump.split("\n")) {
                            String line = rawLine.trim();
                            if (line.startsWith("MIN:")) {
                                Integer v = parseIntSafe(line.substring(4));
                                if (v != null) {
                                    globalMin = (globalMin == null) ? v : Math.min(globalMin, v);
                                    availableFreqs.add(v);
                                }
                            } else if (line.startsWith("MAX:")) {
                                Integer v = parseIntSafe(line.substring(4));
                                if (v != null) {
                                    globalMax = (globalMax == null) ? v : Math.max(globalMax, v);
                                    availableFreqs.add(v);
                                }
                            } else if (line.startsWith("CMIN:")) {
                                Integer v = parseIntSafe(line.substring(5));
                                if (v != null) {
                                    rootCurrMin = (rootCurrMin == null) ? v : Math.max(rootCurrMin, v);
                                }
                            } else if (line.startsWith("CMAX:")) {
                                Integer v = parseIntSafe(line.substring(5));
                                if (v != null) {
                                    rootCurrMax = (rootCurrMax == null) ? v : Math.max(rootCurrMax, v);
                                }
                            } else if (line.startsWith("AVAIL:")) {
                                for (String tok : line.substring(6).trim().split("\\s+")) {
                                    Integer v = parseIntSafe(tok);
                                    if (v != null) availableFreqs.add(v);
                                }
                            } else if (line.startsWith("CORE:")) {
                                Integer v = parseIntSafe(line.substring(5));
                                if (v != null) {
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
        public String setSpeed(int minFreq, int maxFreq) {
            JSONObject result = new JSONObject();
            Process process = null;
            DataOutputStream os = null;
            try {
                // Do all per-cluster bounds reading, clamping, snapping, and msm_performance unlocking directly as root
                String script =
                        "REQ_MIN=" + minFreq + "\n" +
                        "REQ_MAX=" + maxFreq + "\n" +
                        "snap_freq() {\n" +
                        "  t=$1; cmin=$2; cmax=$3; av=\"$4\"\n" +
                        "  [ -n \"$cmin\" ] && [ \"$t\" -lt \"$cmin\" ] && t=$cmin\n" +
                        "  [ -n \"$cmax\" ] && [ \"$t\" -gt \"$cmax\" ] && t=$cmax\n" +
                        "  if [ -n \"$av\" ]; then\n" +
                        "    best=\"\"; bestd=999999999\n" +
                        "    for f in $av; do\n" +
                        "      d=$((t - f))\n" +
                        "      [ \"$d\" -lt 0 ] && d=$((-d))\n" +
                        "      if [ \"$d\" -lt \"$bestd\" ]; then bestd=$d; best=$f; fi\n" +
                        "    done\n" +
                        "    [ -n \"$best\" ] && t=$best\n" +
                        "  fi\n" +
                        "  echo \"$t\"\n" +
                        "}\n" +
                        "apply_all() {\n" +
                        "  if [ -e /sys/module/msm_performance/parameters/cpu_max_freq ]; then\n" +
                        "    max_s=\"\"; min_s=\"\"\n" +
                        "    for i in 0 1 2 3 4 5 6 7 8 9 10 11; do\n" +
                        "      cd=\"/sys/devices/system/cpu/cpu$i/cpufreq\"\n" +
                        "      [ -d \"$cd\" ] || continue\n" +
                        "      cmin=$(cat \"$cd/cpuinfo_min_freq\" 2>/dev/null)\n" +
                        "      cmax=$(cat \"$cd/cpuinfo_max_freq\" 2>/dev/null)\n" +
                        "      cav=$(cat \"$cd/scaling_available_frequencies\" 2>/dev/null)\n" +
                        "      tmax=$(snap_freq \"$REQ_MAX\" \"$cmin\" \"$cmax\" \"$cav\")\n" +
                        "      tmin=$(snap_freq \"$REQ_MIN\" \"$cmin\" \"$tmax\" \"$cav\")\n" +
                        "      max_s=\"$max_s $i:$tmax\"; min_s=\"$min_s $i:$tmin\"\n" +
                        "    done\n" +
                        "    chmod 644 /sys/module/msm_performance/parameters/cpu_max_freq /sys/module/msm_performance/parameters/cpu_min_freq 2>/dev/null\n" +
                        "    echo \"${max_s# }\" > /sys/module/msm_performance/parameters/cpu_max_freq 2>/dev/null\n" +
                        "    echo \"${min_s# }\" > /sys/module/msm_performance/parameters/cpu_min_freq 2>/dev/null\n" +
                        "  fi\n" +
                        "  for d in /sys/devices/system/cpu/cpufreq/policy* /sys/devices/system/cpu/cpu*/cpufreq; do\n" +
                        "    [ -d \"$d\" ] || continue\n" +
                        "    cmin=$(cat \"$d/cpuinfo_min_freq\" 2>/dev/null)\n" +
                        "    cmax=$(cat \"$d/cpuinfo_max_freq\" 2>/dev/null)\n" +
                        "    cav=$(cat \"$d/scaling_available_frequencies\" 2>/dev/null)\n" +
                        "    tmax=$(snap_freq \"$REQ_MAX\" \"$cmin\" \"$cmax\" \"$cav\")\n" +
                        "    tmin=$(snap_freq \"$REQ_MIN\" \"$cmin\" \"$tmax\" \"$cav\")\n" +
                        "    chmod 644 \"$d/scaling_max_freq\" \"$d/scaling_min_freq\" 2>/dev/null\n" +
                        "    echo \"$tmax\" > \"$d/scaling_max_freq\" 2>/dev/null\n" +
                        "    echo \"$tmin\" > \"$d/scaling_min_freq\" 2>/dev/null\n" +
                        "    echo \"$tmax\" > \"$d/scaling_max_freq\" 2>/dev/null\n" +
                        "  done\n" +
                        "}\n" +
                        "apply_all\n" +
                        "sleep 0.05\n" +
                        "apply_all\n" +
                        "echo __CPUSPEED_OK__\n" +
                        "exit 0\n";

                process = Runtime.getRuntime().exec("su");
                os = new DataOutputStream(process.getOutputStream());
                os.writeBytes(script);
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
