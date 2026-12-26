# ProGuard / R8 Rules for Game Base

# Keep All Remote DTO Data Models & API Services
-keep class ir.mrghost.gamebase.data.remote.** { *; }
-keepclassmembers class ir.mrghost.gamebase.data.remote.** { *; }

# Keep Annotations & Signatures for Gson & Retrofit
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes *Annotation*
-dontwarn sun.misc.Unsafe

# Gson Rules
-keep class com.google.gson.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}

# Retrofit Rules
-keep class retrofit2.** { *; }
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# OkHttp Rules
-keep class okhttp3.** { *; }
-dontwarn okhttp3.**
