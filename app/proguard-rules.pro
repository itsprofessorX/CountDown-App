# Aggressive R8 optimization rules for ultra-small APK
-optimizationpasses 5
-allowaccessmodification
-repackageclasses 'a'
-dontusemixedcaseclassnames
-keepattributes *Annotation*

# Keep our launcher activity (also kept by AndroidManifest rules, explicit for safety)
-keep public class com.itsprofessorx.countdown2027.MainActivity {
    public <init>();
}

# Strip verbose debug logging in release builds
-assumenosideeffects class android.util.Log {
    public static int v(...);
    public static int d(...);
    public static int i(...);
}
