# ProGuard and R8 Optimization & Obfuscation Rules for Coupoop

# ------------------------------------------------------------------------------
# Deobfuscation & Stack Trace Preservation
# ------------------------------------------------------------------------------
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# ------------------------------------------------------------------------------
# Application Domain & Data Models (Firebase Serialization / Deserialization)
# ------------------------------------------------------------------------------
-keep class com.mmushtaq04.coupoop.data.** { *; }
-keep class com.mmushtaq04.coupoop.domain.model.** { *; }
-keepclassmembers class com.mmushtaq04.coupoop.data.** {
    public <init>();
    public <fields>;
    public <methods>;
}

# ------------------------------------------------------------------------------
# Jetpack Glance Widgets & WorkManager
# ------------------------------------------------------------------------------
-keep class com.mmushtaq04.coupoop.widget.** { *; }
-keep class androidx.glance.** { *; }
-keep class * extends androidx.work.ListenableWorker {
    public <init>(android.content.Context, androidx.work.WorkerParameters);
}
-keep class com.mmushtaq04.coupoop.data.notification.InactivityNotificationWorker { *; }

# ------------------------------------------------------------------------------
# Firebase Services (Auth, Firestore, Messaging, Storage, Functions)
# ------------------------------------------------------------------------------
-keep class com.google.firebase.** { *; }
-dontwarn com.google.firebase.**
-keepclassmembers class * implements java.io.Serializable {
    static final long serialVersionUID;
    private static final java.io.ObjectStreamField[] serialPersistentFields;
    private void writeObject(java.io.ObjectOutputStream);
    private void readObject(java.io.ObjectInputStream);
    java.lang.Object writeReplace();
    java.lang.Object readResolve();
}

# ------------------------------------------------------------------------------
# Google Mobile Ads (AdMob) & UMP SDK
# ------------------------------------------------------------------------------
-keep class com.google.android.gms.ads.** { *; }
-dontwarn com.google.android.gms.ads.**
-keep class com.google.android.ump.** { *; }
-dontwarn com.google.android.ump.**

# ------------------------------------------------------------------------------
# Google Play Billing & In-App Review
# ------------------------------------------------------------------------------
-keep class com.android.vending.billing.** { *; }
-keep class com.android.billingclient.api.** { *; }
-dontwarn com.android.billingclient.api.**
-keep class com.google.android.play.core.review.** { *; }
-dontwarn com.google.android.play.core.review.**

# ------------------------------------------------------------------------------
# Jetpack Compose & Kotlin Coroutines
# ------------------------------------------------------------------------------
-dontwarn kotlinx.coroutines.**
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
