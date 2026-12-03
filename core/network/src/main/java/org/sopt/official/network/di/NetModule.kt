/*
 * MIT License
 * Copyright 2022-2026 SOPT - Shout Our Passion Together
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */
package org.sopt.official.network.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.sopt.official.common.BuildConfig
import org.sopt.official.common.di.AppRetrofit
import org.sopt.official.common.di.Auth
import org.sopt.official.common.di.AuthRetrofit
import org.sopt.official.common.di.Logging
import org.sopt.official.common.di.OperationRetrofit
import org.sopt.official.network.authenticator.CentralizeAuthenticator
import org.sopt.official.network.converter.BaseResponseConverterFactory
import org.sopt.official.network.interceptor.IntegratedServerInterceptor
import retrofit2.Converter.Factory
import retrofit2.Retrofit
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
object NetModule {
    // TODO: Remote Config 값으로 교체
    private const val USE_INTEGRATED_SERVER = false

    @Provides
    @Singleton
    fun provideIntegratedServerInterceptor(): IntegratedServerInterceptor = IntegratedServerInterceptor(
        legacyServerUrls = if (BuildConfig.DEBUG) {
            listOf(BuildConfig.SOPT_DEV_BASE_URL, BuildConfig.SOPT_DEV_OPERATION_BASE_URL, BuildConfig.DEV_AUTH_API)
        } else {
            listOf(BuildConfig.SOPT_BASE_URL, BuildConfig.SOPT_OPERATION_BASE_URL, BuildConfig.PROD_AUTH_API)
        },
        integratedServerUrl = if (BuildConfig.DEBUG) BuildConfig.DEV_BASE_URL else BuildConfig.PROD_BASE_URL,
        isIntegratedServerEnabled = { USE_INTEGRATED_SERVER },
    )

    @Logging
    @Provides
    @Singleton
    fun providerLoggingInterceptor(): Interceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    @Provides
    @Singleton
    @Auth
    fun provideOkHttpClient(
        integratedServerInterceptor: IntegratedServerInterceptor,
        @Logging loggingInterceptor: Interceptor,
        @Auth authInterceptor: Interceptor,
        authenticator: CentralizeAuthenticator,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(integratedServerInterceptor)
        .addInterceptor(loggingInterceptor)
        .addInterceptor(authInterceptor)
        .authenticator(authenticator)
        .build()

    @Provides
    @Singleton
    fun provideNonAuthOkHttpClient(
        integratedServerInterceptor: IntegratedServerInterceptor,
        @Logging loggingInterceptor: Interceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(integratedServerInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    @Provides
    @Singleton
    fun provideKotlinSerializationConverter(json: Json): Factory = BaseResponseConverterFactory(json)

    @AppRetrofit
    @Provides
    @Singleton
    fun provideAppRetrofit(@Auth client: OkHttpClient, converter: Factory): Retrofit = Retrofit.Builder()
        .client(client)
        .addConverterFactory(converter)
        .baseUrl(if (BuildConfig.DEBUG) BuildConfig.SOPT_DEV_BASE_URL else BuildConfig.SOPT_BASE_URL)
        .build()

    @AppRetrofit(false)
    @Provides
    @Singleton
    fun provideNoneAuthAppRetrofit(client: OkHttpClient, converter: Factory): Retrofit = Retrofit.Builder()
        .client(client)
        .addConverterFactory(converter)
        .baseUrl(if (BuildConfig.DEBUG) BuildConfig.SOPT_DEV_BASE_URL else BuildConfig.SOPT_BASE_URL)
        .build()

    @OperationRetrofit
    @Provides
    @Singleton
    fun provideOperationRetrofit(@Auth client: OkHttpClient, converter: Factory): Retrofit = Retrofit.Builder()
        .client(client)
        .addConverterFactory(converter)
        .baseUrl(if (BuildConfig.DEBUG) BuildConfig.SOPT_DEV_OPERATION_BASE_URL else BuildConfig.SOPT_OPERATION_BASE_URL)
        .build()

    @AuthRetrofit
    @Provides
    @Singleton
    fun provideAuthRetrofit(client: OkHttpClient, converter: Factory): Retrofit = Retrofit.Builder()
        .client(client)
        .addConverterFactory(converter)
        .baseUrl(if (BuildConfig.DEBUG) BuildConfig.DEV_AUTH_API else BuildConfig.PROD_AUTH_API)
        .build()
}
