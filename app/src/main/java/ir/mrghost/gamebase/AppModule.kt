package ir.mrghost.gamebase

import android.content.Context
import ir.mrghost.gamebase.data.local.GameBaseDatabase
import ir.mrghost.gamebase.data.local.GameRepository
import ir.mrghost.gamebase.data.local.favorites.FavoritesRepository
import ir.mrghost.gamebase.data.local.search.SearchHistoryRepository
import ir.mrghost.gamebase.data.remote.GameBladeApi
import ir.mrghost.gamebase.data.remote.GameBladeRepository
import ir.mrghost.gamebase.data.remote.rawg.RawgApi
import ir.mrghost.gamebase.data.remote.rawg.RawgGameRepository
import ir.mrghost.gamebase.utils.NetworkObserver
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AppModule {
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    private val database by lazy {
        GameBaseDatabase.getInstance(appContext)
    }

    private val rawgGameRepository: RawgGameRepository by lazy {
        RawgGameRepository(
            rawgApi = provideRawgApi(),
            cachedGameDao = database.cachedGameDao()
        )
    }

    private val favoritesRepository: FavoritesRepository by lazy {
        FavoritesRepository(database.favoriteDao())
    }

    private val searchHistoryRepository by lazy {
        SearchHistoryRepository(database.recentSearchDao())
    }

    private val networkObserver by lazy {
        NetworkObserver(appContext)
    }

    fun provideGameRepository(): GameRepository = rawgGameRepository
    fun provideFavoritesRepository(): FavoritesRepository = favoritesRepository
    fun provideSearchHistoryRepository(): SearchHistoryRepository = searchHistoryRepository
    fun provideNetworkObserver(): NetworkObserver = networkObserver

    private fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    private fun provideRawgRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(RawgApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(provideOkHttpClient())
            .build()
    }

    fun provideRawgApi(): RawgApi =
        provideRawgRetrofit().create(RawgApi::class.java)

    private fun provideGameBladeRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://gameblade.ir/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(provideOkHttpClient())
            .build()
    }

    fun provideGameBladeApi(): GameBladeApi =
        provideGameBladeRetrofit().create(GameBladeApi::class.java)

    fun provideGameBladeRepository(): GameBladeRepository =
        GameBladeRepository(provideGameBladeApi())
}
