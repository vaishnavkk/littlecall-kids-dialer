# Keep LittleCall @Serializable models for DataStore JSON persistence
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.littlecall.dialer.data.**$$serializer { *; }
-keepclassmembers class com.littlecall.dialer.data.** {
    *** Companion;
}

# DataStore Preferences
-keep class androidx.datastore.preferences.** { *; }

# Room (if added)
-keep class * extends androidx.room.RoomDatabase { *; }
-dontwarn androidx.room.**

# Compose
-dontwarn androidx.compose.**

# ML Kit / Play Services (if used)
-keep class com.google.mlkit.** { *; }
-dontwarn com.google.mlkit.**
-dontwarn com.google.android.gms.**

# Lottie Compose
-keep class com.airbnb.lottie.** { *; }
-dontwarn com.airbnb.lottie.**
