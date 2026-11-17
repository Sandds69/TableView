package kz.kbtu.tableview.di

import kz.kbtu.tableview.BuildConfig
import kz.kbtu.tableview.data.remote.VenueApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Everything about talking to the server. Each object is a `single`: it is built once and
 * the same instance is handed to everyone who asks (a second OkHttp client would be wasteful).
 */
val networkModule = module {

    single {
        OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    // Full request/response bodies only in debug builds
                    level = if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BODY
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                },
            )
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL) // from gradle.properties, must end with "/"
            .client(get()) // Koin finds the OkHttpClient declared above
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    single { get<Retrofit>().create(VenueApi::class.java) }
}
