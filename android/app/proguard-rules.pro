# Keep MainActivity and WebView JavascriptInterface bridge under R8
-keep public class cpu.cua.anhba.MainActivity
-keepclassmembers class cpu.cua.anhba.MainActivity$CPUBridge {
    @android.webkit.JavascriptInterface <methods>;
}
-keepattributes JavascriptInterface
-keepattributes *Annotation*
-dontwarn android.webkit.**
