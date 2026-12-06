package korzeniowski.mateusz.dev.mobile.network

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import korzeniowski.mateusz.dev.mobile.BuildConfig
import korzeniowski.mateusz.dev.mobile.core.api.GtfsApi
import korzeniowski.mateusz.dev.mobile.core.api.client.DepartureControllerApi
import korzeniowski.mateusz.dev.mobile.core.api.client.RouteControllerApi
import korzeniowski.mateusz.dev.mobile.core.api.client.StopControllerApi
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import retrofit2.Retrofit

/** The address of the backend API; ends with `/`, so the generated relative paths resolve under it. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class BackendUrl

/** The backend's address, from the build (`gtfsApiBaseUrl`). Its own module, so a test can replace just the address. */
@Module
@InstallIn(SingletonComponent::class)
object BackendUrlModule {
    @Provides
    @BackendUrl
    fun backendUrl(): HttpUrl = BuildConfig.API_BASE_URL.toHttpUrl()
}

/**
 * The generated API interfaces of `core/api`, ready to inject: a repository asks for `StopControllerApi` in its
 * constructor. One HTTP client and one Retrofit for the whole app, so connections are pooled and reused.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun okHttpClient(): OkHttpClient = OkHttpClient()

    @Provides
    @Singleton
    fun retrofit(@BackendUrl backendUrl: HttpUrl, client: OkHttpClient): Retrofit = GtfsApi.retrofit(backendUrl, client)

    @Provides
    @Singleton
    fun stopControllerApi(retrofit: Retrofit): StopControllerApi = retrofit.create(StopControllerApi::class.java)

    @Provides
    @Singleton
    fun departureControllerApi(retrofit: Retrofit): DepartureControllerApi =
        retrofit.create(DepartureControllerApi::class.java)

    @Provides
    @Singleton
    fun routeControllerApi(retrofit: Retrofit): RouteControllerApi = retrofit.create(RouteControllerApi::class.java)
}
