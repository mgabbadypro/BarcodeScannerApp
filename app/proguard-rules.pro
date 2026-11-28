# ProGuard rules for BarcodeScannerApp

# Keep ML Kit classes
-keep class com.google.mlkit.** { *; }
-keep interface com.google.mlkit.** { *; }

# Keep CameraX classes
-keep class androidx.camera.** { *; }
-keep interface androidx.camera.** { *; }

# Keep Kotlin coroutines
-keep class kotlinx.coroutines.** { *; }

# Keep Parcelize generated classes
-keep class com.example.barcodescanner.model.** { *; }

# Keep our custom views
-keep class com.example.barcodescanner.ScannerOverlayView { *; }

# Keep annotations
-keepattributes *Annotation*
-keepattributes InnerClasses
-keepattributes EnclosingMethod
-keepattributes Signature
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations

# Don't warn about ML Kit internal classes
-dontwarn com.google.mlkit.**
-dontwarn androidx.camera.**

# Keep native libraries
-keep class com.google.android.gms.** { *; }