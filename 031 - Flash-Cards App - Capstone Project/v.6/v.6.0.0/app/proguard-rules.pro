# Standard Android optimization
-keepattributes *Annotation*
-keepattributes SourceFile,LineNumberTable

# Preserve Flashcard Data Classes (Prevent obfuscation of fields)
-keepclassmembers class com.flashcards.mobile.data.model.** { *; }

# OkHttp rules for Cloud Drip-Feed logic
-keepattributes Signature
-keepattributes InnerClasses
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**

# Jetpack Compose specific rules
-keep class androidx.compose.material3.** { *; }