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

            // Prefer policy* directories on multi-cluster Android SoCs
            File policyRoot = new File("/sys/devices/system/cpu/cpufreq");
            File[] policyFiles = policyRoot.listFiles();
            if (policyFiles != null) {
                for (File f : policyFiles) {
                    if (f.isDirectory() && f.getName().startsWith("policy")) {
                        dirs.add(f);
                    }
                }
            }

            // Fallback to cpu0..cpuN/cpufreq if policy* is absent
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

                for (File dir : dirs) {
                    String path = dir.getAbsolutePath() + "/";
                    Integer minFreq = readFreq(path + "cpuinfo_min_freq");
                    Integer maxFreq = readFreq(path + "cpuinfo_max_freq");
                    Integer currMin = readFreq(path + "scaling_min_freq");
                    Integer currMax = readFreq(path + "scaling_max_freq");

                    if (minFreq != null) {
                        globalMin = (globalMin == null) ? minFreq : Math.min(globalMin, minFreq);
                        availableFreqs.add(minFreq);
                    }
                    if (maxFreq != null) {
                        globalMax = (globalMax == null) ? maxFreq : Math.max(globalMax, maxFreq);
                        availableFreqs.add(maxFreq);
                    }
                    if (currMin != null) {
                        // Use Math.max across clusters so a capped LITTLE cluster never pulls Min back down
                        globalCurrMin = (globalCurrMin == null) ? currMin : Math.max(globalCurrMin, currMin);
                    }
                    if (currMax != null) {
                        globalCurrMax = (globalCurrMax == null) ? currMax : Math.max(globalCurrMax, currMax);
                    }

                    readAvailableFreqs(path + "scaling_available_frequencies", availableFreqs);
                }

                // Fallback via root if sysfs was completely unreadable without su
                if (globalMax == null) {
                    String suDump = runSuAndRead(
                            "for d in /sys/devices/system/cpu/cpufreq/policy* /sys/devices/system/cpu/cpu*/cpufreq; do " +
                            "[ -d \"$d\" ] && echo \"DIR:$d\" && " +
                            "cat \"$d/cpuinfo_min_freq\" 2>/dev/null && " +
                            "cat \"$d/cpuinfo_max_freq\" 2>/dev/null && " +
                            "cat \"$d/scaling_min_freq\" 2>/dev/null && " +
                            "cat \"$d/scaling_max_freq\" 2>/dev/null; " +
                            "done"
                    );
                    if (suDump != null) {
                        for (String line : suDump.split("\n")) {
                            line = line.trim();
                            if (line.isEmpty() || line.startsWith("DIR:")) continue;
                            try {
                                int val = Integer.parseInt(line);
                                globalMin = (globalMin == null) ? val : Math.min(globalMin, val);
                                globalMax = (globalMax == null) ? val : Math.max(globalMax, val);
                            } catch (NumberFormatException ignored) {
                            }
                        }
                        if (globalCurrMin == null) globalCurrMin = globalMin;
                        if (globalCurrMax == null) globalCurrMax = globalMax;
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
                LinkedHashMap<Integer, Integer> counts = new LinkedHashMap<>();
                for (int i = 0; i < cores; i++) {
                    String coreDir = "/sys/devices/system/cpu/cpu" + i + "/cpufreq/";
                    Integer freq = readFreq(coreDir + "cpuinfo_max_freq");
                    if (freq == null) {
                        freq = readFreq(coreDir + "scaling_cur_freq");
                    }
                    if (freq != null) {
                        Integer c = counts.get(freq);
                        counts.put(freq, c == null ? 1 : c + 1);
                    }
                }
                for (Map.Entry<Integer, Integer> entry : counts.entrySet()) {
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
                process = Runtime.getRuntime().exec("su");
                os = new DataOutputStream(process.getOutputStream());

                List<File> dirs = getCpuFreqDirs();
                for (File dir : dirs) {
                    String base = dir.getAbsolutePath() + "/";
                    Integer clusterMin = readFreq(base + "cpuinfo_min_freq");
                    Integer clusterMax = readFreq(base + "cpuinfo_max_freq");

                    int targetMin = minFreq;
                    int targetMax = maxFreq;
                    if (clusterMin != null && clusterMax != null) {
                        targetMax = Math.max(clusterMin, Math.min(clusterMax, maxFreq));
                        targetMin = Math.max(clusterMin, Math.min(targetMax, minFreq));
                    }

                    // Write max -> min -> max so kernel accepts both raising and lowering limits
                    os.writeBytes("chmod 644 " + base + "scaling_max_freq 2>/dev/null\n");
                    os.writeBytes("echo " + targetMax + " > " + base + "scaling_max_freq 2>/dev/null\n");
                    os.writeBytes("chmod 644 " + base + "scaling_min_freq 2>/dev/null\n");
                    os.writeBytes("echo " + targetMin + " > " + base + "scaling_min_freq 2>/dev/null\n");
                    os.writeBytes("echo " + targetMax + " > " + base + "scaling_max_freq 2>/dev/null\n");
                }
                os.writeBytes("exit\n");
                os.flush();

                int exitCode = process.waitFor();
                boolean ok = exitCode == 0;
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

        @JavascriptInterface
        public void shareApp(String text) {
            Intent sendIntent = new Intent(Intent.ACTION_SEND);
            sendIntent.putExtra(Intent.EXTRA_TEXT, text);
            sendIntent.setType("text/plain");
            Intent shareIntent = Intent.createChooser(sendIntent, "Share CPUSpeed");
            runOnUiThread(() -> startActivity(shareIntent));
        }

        private void readAvailableFreqs(String path, TreeSet<Integer> out) {
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                String line = br.readLine();
                if (line != null) {
                    for (String token : line.trim().split("\\s+")) {
                        if (!token.isEmpty()) {
                            out.add(Integer.parseInt(token));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        }

        private Integer readFreq(String path) {
            try (BufferedReader br = new BufferedReader(new FileReader(path))) {
                String line = br.readLine();
                if (line != null && !line.trim().isEmpty()) {
                    return Integer.parseInt(line.trim());
                }
            } catch (Exception ignored) {
            }

            Process p = null;
            try {
                p = Runtime.getRuntime().exec(new String[]{"su", "-c", "cat " + path});
                BufferedReader br = new BufferedReader(new InputStreamReader(p.getInputStream()));
                String line = br.readLine();
                br.close();
                p.waitFor();
                if (line != null && !line.trim().isEmpty()) {
                    return Integer.parseInt(line.trim());
                }
            } catch (Exception ignored) {
            } finally {
                if (p != null) p.destroy();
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
