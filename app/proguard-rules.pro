# Keep useful stack trace info for CrashHandler diagnostics
-keepattributes SourceFile,LineNumberTable

# Optional OkHttp / TLS / Guava compile-only annotations & platform adapters
-dontwarn org.bouncycastle.**
-dontwarn org.conscrypt.**
-dontwarn org.openjsse.**
-dontwarn javax.annotation.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn com.google.j2objc.annotations.**
-dontwarn org.codehaus.mojo.animal_sniffer.**

# Keep Room databases & generated _Impl classes (e.g. WorkManager's WorkDatabase_Impl) under R8 full mode
-keep class * extends androidx.room.RoomDatabase
-keep class * extends androidx.room.RoomDatabase$*
-keep class androidx.work.impl.WorkDatabase_Impl { *; }
-keep class * extends androidx.work.impl.WorkDatabase { *; }

# Keep WorkManager Workers & App Startup Initializers instantiated via reflection
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class * implements androidx.startup.Initializer {
    public <init>();
}

# Keep ViewModels instantiated via reflection by ViewModelProvider
-keep class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keep class * extends androidx.lifecycle.AndroidViewModel {
    <init>(...);
}
