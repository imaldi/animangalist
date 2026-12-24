# Keep Dynamic Feature entry activity & Dagger component (accessed via Class.forName)
-keep class com.imaldi.animangalist.favorite.FavoriteActivity { *; }
-keep class com.imaldi.animangalist.favorite.di.** { *; }
-keep class com.imaldi.animangalist.di.FavoriteModuleDependencies { *; }

# Keep Retrofit / Gson request & response models
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.imaldi.animangalist.core.data.source.remote.network.GraphQLRequest { *; }
-keep class com.imaldi.animangalist.core.data.source.remote.response.** { *; }
-keep class com.imaldi.animangalist.core.domain.model.** { *; }

# SQLCipher
-keep class net.zetetic.** { *; }
-keep class net.sqlcipher.** { *; }
