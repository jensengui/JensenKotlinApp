# R8 / ProGuard rules for JensenKotlinApp
#
# This project uses R8 (full mode) via proguard-android-optimize.txt.
# Rules are kept minimal — consumer rules from Hilt, Room, and Compose
# are included automatically via META-INF/proguard/ in their AARs.

# === General ===
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# === Retrofit ===
-keepattributes Signature
-keepattributes RuntimeVisibleAnnotations,RuntimeVisibleParameterAnnotations
-keepattributes *Annotation*

-keepclasseswithmembers interface * {
    @retrofit2.http.* <methods>;
}

-dontwarn javax.annotation.**
-dontwarn kotlin.Unit
-dontwarn retrofit2.KotlinExtensions
-dontwarn retrofit2.KotlinExtensions$*

# === kotlinx.serialization ===
# If assembleRelease fails because R8 strips @Serializable DTO serializers,
# add per-package rules:
#
# -keepclassmembers class <dto.package.name>.** {
#     *** Companion;
# }
# -keepclasseswithmembers class <dto.package.name>.** {
#     kotlinx.serialization.KSerializer serializer(...);
# }
