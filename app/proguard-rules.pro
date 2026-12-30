# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Preserve stack trace metadata (with obfuscated filenames)
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# ------------------------------------------------------------------
# Google AdMob / Google Mobile Ads SDK
# ------------------------------------------------------------------
-keep public class com.google.android.gms.ads.** {
    public *;
}
-keep public class com.google.ads.** {
    public *;
}
-keep class com.google.android.gms.ads.identifier.** { *; }
-keep class com.google.android.gms.common.annotation.KeepName
-keep @com.google.android.gms.common.annotation.KeepName class *
-keepclassmembers class * {
    @com.google.android.gms.common.annotation.KeepName *;
}

# Preserve WebView JavaScript bridges used by AdMob creatives
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}

# Suppress benign warnings from optional mediation / platform references in Ads SDK
-dontwarn com.google.android.gms.ads.**
-dontwarn com.google.ads.**
-dontwarn org.checkerframework.**

# ------------------------------------------------------------------
# DataStore Preferences / Protobuf lite (active persistence layer)
# ------------------------------------------------------------------
-keepclassmembers class * extends androidx.datastore.preferences.protobuf.GeneratedMessageLite {
    <fields>;
}

# Keep our AdMob manager & RewardAdProvider intact
-keep class com.example.happywool.ads.AdMobManager { *; }
-keep class com.example.happywool.data.RewardAdProvider { *; }

# Keep Parcelable creators if referenced by Android components
-keepclassmembers class * implements android.os.Parcelable {
    public static final ** CREATOR;
}

# Note: Room, In-App Billing, and Kotlinx Serialization are NOT currently active
# in this project. Uncomment the relevant rules below if you enable them later.
#
# # Room Database
# -keep class * extends androidx.room.RoomDatabase
# -keep @androidx.room.Entity class *
# -dontwarn androidx.room.paging.**
#
# # Google Play Billing (In-App Purchase)
# -keep class com.android.billingclient.api.** { *; }
#
# # Kotlinx Serialization
# -keepattributes *Annotation*, InnerClasses
# -dontnote kotlinx.serialization.AnnotationsKt
# -keepclassmembers class kotlinx.serialization.json.** { *** Companion; }
# -keepclasseswithmembers class kotlinx.serialization.json.** { kotlinx.serialization.KSerializer serializer(...); }
