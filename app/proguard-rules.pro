# Add project specific ProGuard rules here.
-keepattributes Signature
-keepattributes *Annotation*

# Retrofit
-keep class com.toki.weather.data.remote.** { *; }
-dontwarn retrofit2.**
-keep class retrofit2.** { *; }

# Gson
-keep class com.google.gson.** { *; }

# DataStore JSON models
-keep class com.toki.weather.data.model.** { *; }
-keep class com.toki.weather.util.AddressDiagnostics { *; }
-keep class com.toki.weather.util.AddressSelection { *; }
-keep class com.toki.weather.util.AddressCandidateDiagnostic { *; }
-keep class com.toki.weather.util.AddressReason { *; }
