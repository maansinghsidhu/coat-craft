# CoatCraft R8 / ProGuard Rules

# Kotlinx Serialization (R8 Full Mode)
-keepattributes *Annotation*,InnerClasses,Signature,EnclosingMethod
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep @kotlinx.serialization.Serializable class com.northfield.coatcraft.** { *; }
-keep,includedescriptorclasses class com.northfield.coatcraft.**$$serializer { *; }
-keep class com.northfield.coatcraft.**$Companion {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers class com.northfield.coatcraft.** {
    *** Companion;
}

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic & Auth / Firestore
-keepattributes Signature
-keepattributes EnclosingMethod
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }

# AndroidX Credentials & Google ID
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Glance AppWidget
-keep class com.northfield.coatcraft.widget.** { *; }
