# Keep Zephium data models & JS bridge interfaces
-keepattributes *Annotation*
-keepclassmembers class app.zephium.browser.ui.components.ZephiumJsBridge {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
