# Proguard rules for FearLess
-keepattributes *Annotation*
-keepclassmembers class * {
    @androidx.room.* *;
}
