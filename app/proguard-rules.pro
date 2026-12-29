# ServiceDesk ProGuard rules for release builds

# Add project specific ProGuard rules here.

# Hilt
-keep class com.raye.servicedesk.ServiceDeskApp { *; }
-keep @interface dagger.hilt.android.qualifiers.ApplicationContext
-keep @interface javax.inject.Inject
-keep @interface javax.inject.Singleton

# Room
-keep class androidx.room.** { *; }
-keep class com.raye.servicedesk.data.local.entity.** { *; }
-keep class com.raye.servicedesk.data.local.dao.** { *; }

# Kotlin standard library - must be kept to avoid R8 obfuscation breaking internal access
-keep class kotlin.** { *; }
-keepnames class kotlin.** { *; }
-keepclassmembernames class kotlin.** { *; }

# Kotlin metadata
-keep class kotlin.Metadata { *; }

# Jetpack Compose - keep composable function annotations
-keep class androidx.compose.runtime.* { *; }
-keep @interface androidx.compose.runtime.Composable

# Keep kotlinx coroutines (used extensively)
-keep class kotlinx.coroutines.** { *; }

# Keep Hilt generated classes
-keep class com.raye.servicedesk.di.** { *; }
-keep @dagger.hilt.android.AndroidEntryPoint class * { *; }

# Jetpack Compose
-keep class androidx.compose.** { *; }
-keep class androidx.compose.material3.** { *; }

# DataStore
-keep class androidx.datastore.** { *; }

# Keep enums and model classes
-keep class com.raye.servicedesk.domain.model.** { *; }

# Keep ViewModels
-keep class androidx.lifecycle.ViewModel { *; }

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Preserve entry points
-keepclasseswithmembers class * {
    @androidx.lifecycle.AndroidLifecycleObserver <methods>;
}

# Keep R class
-keep class com.raye.servicedesk.R { *; }
-keep class com.raye.servicedesk.R$* { *; }

# Keep names for reflection used by KSP/Hilt
-keepnames class * implements javax.inject.Provider
-keepnames class * implements javax.inject.Factory

# Don't shrink across these packages
-keep class androidx.** { *; }
