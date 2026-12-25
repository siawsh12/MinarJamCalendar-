# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

# StartApp / Start.io SDK ProGuard Rules
-keep class com.startapp.** { *; }
-dontwarn com.startapp.**
-keepattributes JavascriptInterface
-keepattributes *Annotation*

# Google Mobile Ads (AdMob) safe keep rules
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**

# Keep Room database and AppWidget classes intact in Release R8 builds
-keep class com.example.data.db.** { *; }
-keep class com.example.widget.** { *; }

# Keep AndroidX / Compose / Coroutines clean
-dontwarn java.lang.invoke.StringConcatFactory
-dontwarn javax.annotation.**
