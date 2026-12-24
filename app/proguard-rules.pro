# Preserve line numbers for stack traces
-keepattributes SourceFile,LineNumberTable

# Gson & Retrofit DTOs
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.example.sweatzone.data.dto.** { *; }
-keepclassmembers class com.example.sweatzone.data.dto.** { *; }
-keep class com.example.sweatzone.data.api.** { *; }

# Retrofit & OkHttp
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }
-dontwarn okhttp3.**
-dontwarn okio.**
