# Project-specific rules. Keep JavaScript bridge methods callable from WebView.
-keepattributes RuntimeVisibleAnnotations
-keepclassmembers class com.app.skytack.UtilsAwv$JavaScriptInterface {
    @android.webkit.JavascriptInterface <methods>;
}

-keep class com.huawei.openalliance.ad.** { *; }
-keep class com.huawei.hms.ads.** { *; }
-keepnames class com.google.android.play.core.review.ReviewInfo