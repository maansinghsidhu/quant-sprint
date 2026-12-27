# QuantSprint R8 Full Mode ProGuard Rules

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.quantsprint.**$$serializer { *; }
-keepclassmembers class com.northfield.quantsprint.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.quantsprint.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room Database Entities & DAOs
-keep class * extends androidx.room.RoomDatabase {
    <init>();
    *;
}
-keep @androidx.room.Entity class com.northfield.quantsprint.** { *; }
-keep @androidx.room.Dao interface com.northfield.quantsprint.** { *; }

# Google Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Firebase AI Logic, Auth & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.auth.** { *; }
-keep class com.google.firebase.firestore.** { *; }
-keepclassmembers class com.northfield.quantsprint.data.remote.** { *; }
-keepclassmembers class com.northfield.quantsprint.data.ai.** { *; }

# Jetpack Glance Widgets
-keep class com.northfield.quantsprint.widget.** { *; }
