# OkHttp optional dependencies
-dontwarn org.bouncycastle.jsse.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**

# HttpLoggingInterceptor.Level.BODY; drop its logcat output from release builds
-assumenosideeffects interface okhttp3.logging.HttpLoggingInterceptor$Logger {
    void log(java.lang.String);
}

