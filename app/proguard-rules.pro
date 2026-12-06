-keepattributes *Annotation*
-keepclassmembers class com.morphic.studio.ui.mockup.MorphicWebBridge {
    @android.webkit.JavascriptInterface <methods>;
}
-keepclassmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
