# Clover Grid v2.0.0 - AGP 9.5.0 R8 rules (isMinifyEnabled = true, isShrinkResources = true)

# Keep core app packages
-keep class com.rahat.clovergrid.data.** { *; }
-keep class com.rahat.clovergrid.engine.** { *; }
-keep class com.rahat.clovergrid.viewmodel.** { *; }
-keep class com.rahat.clovergrid.audio.** { *; }

# Keep all enums and their reflection methods (values / valueOf)
-keep enum com.rahat.clovergrid.** { *; }
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Keep ViewModels and explicit AndroidViewModel(Application) constructors
-keep class * extends androidx.lifecycle.AndroidViewModel { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application);
}

# Keep org.json and kotlinx.coroutines
-keep class org.json.** { *; }
-keep class kotlinx.coroutines.** { *; }
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}

# Keep annotations, generics, and Compose runtime internals
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod,Exceptions,SourceFile,LineNumberTable
-dontwarn androidx.compose.**
-dontwarn kotlinx.coroutines.**
-dontwarn org.json.**
