# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# Kotlin Serialization
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

# Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}

# Markwon
-keep class io.noties.** { *; }

# PhotoView
-keep class com.github.chrisbanes.photoview.** { *; }

# Data classes used in serialization
-keep class com.beautifulmemo.app.data.local.entity.** { *; }
