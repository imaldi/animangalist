package com.imaldi.animangalist.core.di

import com.imaldi.animangalist.core.BuildConfig
import com.imaldi.animangalist.core.data.source.remote.network.AniListApiService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.Inet4Address
import java.net.InetAddress
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://graphql.anilist.co/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        // Prioritize IPv4 addresses to avoid slow or broken IPv6 routes on mobile/emulators
        val ipv4FirstDns = object : Dns {
            override fun lookup(hostname: String): List<InetAddress> =
                Dns.SYSTEM.lookup(hostname).sortedBy { it !is Inet4Address }
        }
        val loggingLevel = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
        return OkHttpClient.Builder()
            .dns(ipv4FirstDns)
            .addInterceptor(HttpLoggingInterceptor().setLevel(loggingLevel))
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideAniListApiService(client: OkHttpClient): AniListApiService =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
            .create(AniListApiService::class.java)
}
