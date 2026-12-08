# Keep MainActivity and WebView JavascriptInterface bridge under R8
-keep public class com.yihengquan.cpuspeed.MainActivity
-keepclassmembers class com.yihengquan.cpuspeed.MainActivity$CPUBridge {
    @android.webkit.JavascriptInterface <methods>;
}
-keepattributes JavascriptInterface
-keepattributes *Annotation*
-dontwarn android.webkit.**
