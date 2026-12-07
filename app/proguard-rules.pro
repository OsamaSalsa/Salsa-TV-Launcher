# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Preserve annotations needed by libraries (Room, AndroidX)
-keepattributes *Annotation*

# Strip verbose/debug/info/warn log calls and Kotlin parameter null-check strings in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
    public static int w(...);
}
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    public static void checkNotNullParameter(java.lang.Object, java.lang.String);
    public static void checkExpressionValueIsNotNull(java.lang.Object, java.lang.String);
    public static void checkNotNullExpressionValue(java.lang.Object, java.lang.String);
}

# Preserve source file and line numbers for readable release crash stack traces
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve Media3 adaptive source factories discovered reflectively by DefaultMediaSourceFactory
-keepclassmembers class androidx.media3.exoplayer.dash.DashMediaSource$Factory { public <init>(...); }
-keepclassmembers class androidx.media3.exoplayer.hls.HlsMediaSource$Factory { public <init>(...); }

