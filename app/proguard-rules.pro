# Domain models
-keep class com.empresa.androiddev.domain.** { *; }

# DTOs and database entities / DAO
-keep class com.empresa.androiddev.data.remote.ReminderDto { *; }
-keep class com.empresa.androiddev.data.ReminderEntity { *; }
-keep class com.empresa.androiddev.data.AppDatabase { *; }
-keep class com.empresa.androiddev.data.ReminderDao { *; }

# Keep annotations, signatures and inner classes for Gson, Room, Firebase
-keepattributes *Annotation*,Signature,EnclosingMethod,InnerClasses

# Firebase and Google Play Services warnings suppression
-dontwarn com.google.firebase.**
-dontwarn com.google.android.gms.**
