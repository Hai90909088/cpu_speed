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

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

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

        private static final String CPU_DIR = "/sys/devices/system/cpu/cpu0/cpufreq/";

        @JavascriptInterface
        public String getCPUInfo() {
            JSONObject obj = new JSONObject();
            try {
                Integer minFreq = readFreq(CPU_DIR + "cpuinfo_min_freq");
                Integer maxFreq = readFreq(CPU_DIR + "cpuinfo_max_freq");
                Integer currMin = readFreq(CPU_DIR + "scaling_min_freq");
                Integer currMax = readFreq(CPU_DIR + "scaling_max_freq");

                obj.put("minFrequency", minFreq != null ? minFreq : JSONObject.NULL);
                obj.put("maxFrequency", maxFreq != null ? maxFreq : JSONObject.NULL);
                obj.put("currMinFrequency", currMin != null ? currMin : JSONObject.NULL);
                obj.put("currMaxFrequency", currMax != null ? currMax : JSONObject.NULL);
                int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
                obj.put("cores", cores);

                org.json.JSONArray clusterArray = new org.json.JSONArray();
                java.util.LinkedHashMap<Integer, Integer> counts = new java.util.LinkedHashMap<>();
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
                for (java.util.Map.Entry<Integer, Integer> entry : counts.entrySet()) {
                    String ghz = String.format(java.util.Locale.GERMAN, "%.2f", entry.getKey() / 1_000_000.0);
                    clusterArray.put(entry.getValue() + " x " + ghz + " GHz");
                }
                obj.put("clusterLines", clusterArray);
            } catch (Exception e) {
                try {
                    obj.put("minFrequency", JSONObject.NULL);
                    obj.put("maxFrequency", JSONObject.NULL);
                    obj.put("currMinFrequency", JSONObject.NULL);
                    obj.put("currMaxFrequency", JSONObject.NULL);
                    obj.put("cores", Runtime.getRuntime().availableProcessors());
                    obj.put("clusterLines", new org.json.JSONArray());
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

                int cores = Math.max(1, Runtime.getRuntime().availableProcessors());
                for (int i = 0; i < cores; i++) {
                    String base = "/sys/devices/system/cpu/cpu" + i + "/cpufreq/";
                    if (new File(base).exists()) {
                        os.writeBytes("chmod 644 " + base + "scaling_min_freq\n");
                        os.writeBytes("echo " + minFreq + " > " + base + "scaling_min_freq\n");
                        os.writeBytes("chmod 644 " + base + "scaling_max_freq\n");
                        os.writeBytes("echo " + maxFreq + " > " + base + "scaling_max_freq\n");
                    }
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

        private Integer readFreq(String path) {
            try {
                BufferedReader br = new BufferedReader(new FileReader(path));
                String line = br.readLine();
                br.close();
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
    }
}
