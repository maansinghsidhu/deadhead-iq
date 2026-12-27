# DeadheadIQ ProGuard / R8 Full-Mode Rules

# Keep Kotlinx Serialization models & serializers
-keepattributes *Annotation*,InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.deadheadiq.**$$serializer { *; }
-keepclassmembers class com.northfield.deadheadiq.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.deadheadiq.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Keep Room entities & DAOs
-keep class com.northfield.deadheadiq.data.local.** { *; }
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**

# Keep Google Play Billing v8
-keep class com.android.billingclient.api.** { *; }

# Keep Glance AppWidget & Receiver
-keep class com.northfield.deadheadiq.widget.** { *; }
-keep class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver

# Keep Firebase AI, Auth & Firestore models
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
