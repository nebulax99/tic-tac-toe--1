# Keep data models, enums, ViewModels, and org.json
-keep class com.rahat.clovergrid.data.** { *; }
-keep enum com.rahat.clovergrid.** { *; }
-keep class * extends androidx.lifecycle.AndroidViewModel { *; }
-keep class * extends androidx.lifecycle.ViewModel { *; }
-keep class org.json.** { *; }

# Keep Compose runtime internals
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod
-dontwarn androidx.compose.**
-dontwarn kotlinx.coroutines.**
