# Keep kotlinx.serialization DTOs and Retrofit interfaces
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.dailycheckin.android.data.remote.dto.**$$serializer { *; }
-keepclassmembers class com.dailycheckin.android.data.remote.dto.** {
    *** Companion;
}
-keepclasseswithmembers class com.dailycheckin.android.data.remote.dto.** {
    kotlinx.serialization.KSerializer serializer(...);
}
