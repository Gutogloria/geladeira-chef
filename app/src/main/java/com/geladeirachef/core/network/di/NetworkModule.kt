package com.geladeirachef.core.network.di

import com.geladeirachef.BuildConfig
import com.geladeirachef.core.network.gemini.ApiKeyInterceptor
import com.geladeirachef.core.network.gemini.GeminiApi
import com.geladeirachef.core.network.gemini.GeminiConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
    }

    @Provides
    @Singleton
    fun provideGeminiConfig(): GeminiConfig = GeminiConfig(apiKey = BuildConfig.GEMINI_API_KEY)

    @Provides
    @Singleton
    fun provideOkHttpClient(config: GeminiConfig): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(ApiKeyInterceptor { config.apiKey })
        // Analisar uma foto pode levar alguns segundos; sem log de corpo para não vazar chave nem foto.
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(config: GeminiConfig, client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(config.baseUrl)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun provideGeminiApi(retrofit: Retrofit): GeminiApi = retrofit.create(GeminiApi::class.java)
}
