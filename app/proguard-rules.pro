# LightCode release rules
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class kotlinx.serialization.json.** { *; }
-keepclassmembers class com.foxxy.lightcode.** {
    *** Companion;
}
-keepclasseswithmembers class com.foxxy.lightcode.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep class com.foxxy.lightcode.data.local.** { *; }
-keep class com.foxxy.lightcode.domain.model.** { *; }
