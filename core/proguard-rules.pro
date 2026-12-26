# Keep public API and DI/Data classes of :core used by :app and :favorite
-keep class com.imaldi.animangalist.core.domain.** { *; }
-keep class com.imaldi.animangalist.core.data.** { *; }
-keep class com.imaldi.animangalist.core.ui.** { *; }
-keep class com.imaldi.animangalist.core.utils.** { *; }
-keep class com.imaldi.animangalist.core.di.** { *; }
-keep class com.imaldi.animangalist.core.databinding.** { *; }

# Keep Retrofit / Gson DTOs
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.imaldi.animangalist.core.data.source.remote.network.GraphQLRequest { *; }
-keep class com.imaldi.animangalist.core.data.source.remote.response.** { *; }

# Keep SQLCipher classes
-keep class net.zetetic.** { *; }
-keep class net.sqlcipher.** { *; }
