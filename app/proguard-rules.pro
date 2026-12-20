# Keep rules for Gson, Retrofit, and Room DTOs/Entities when R8 minification is enabled
-keep class com.example.marketplaceapp.data.model.** { *; }
-keep class com.example.marketplaceapp.data.local.** { *; }

# Retrofit
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes RuntimeVisibleAnnotations, RuntimeVisibleParameterAnnotations
-keepclassmembers,allowshrinking,allowobfuscation interface * {
    @retrofit2.http.* <methods>;
}
-dontwarn org.codehaus.mojo.animal_sniffer.IgnoreJRERequirement
