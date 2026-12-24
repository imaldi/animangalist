# Keep domain models and retrofit DTOs
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.imaldi.animangalist.core.data.source.remote.network.GraphQLRequest { *; }
-keep class com.imaldi.animangalist.core.data.source.remote.response.** { *; }
-keep class com.imaldi.animangalist.core.domain.model.** { *; }

# Keep SQLCipher classes
-keep class net.zetetic.** { *; }
-keep class net.sqlcipher.** { *; }
