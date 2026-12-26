package ir.mrghost.gamebase

import android.content.Context
import androidx.room.Room
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dagger.Module
import dagger.Provides
import ir.mrghost.gamebase.data.local.GameBaseDatabase
import ir.mrghost.gamebase.data.local.GameRepository
import ir.mrghost.gamebase.data.local.favorites.FavoritesRepository
import ir.mrghost.gamebase.data.local.search.SearchHistoryRepository
import ir.mrghost.gamebase.data.local.chat.ChatMessageDao
import ir.mrghost.gamebase.data.remote.rawg.RawgApi
import ir.mrghost.gamebase.data.remote.rawg.RawgGameRepository
import ir.mrghost.gamebase.data.remote.ai.GapGptApiService
import ir.mrghost.gamebase.data.remote.ai.GapGptRepository
import ir.mrghost.gamebase.data.remote.news.GameFaNewsRepository
import ir.mrghost.gamebase.data.remote.reviews.GameBladeApi
import ir.mrghost.gamebase.data.remote.reviews.GameBladeRepository
import ir.mrghost.gamebase.utils.NetworkObserver
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GameBaseDatabase =
        Room.databaseBuilder(context, GameBaseDatabase::class.java, "gamebase_database")
            .addMigrations(GameBaseDatabase.MIGRATION_5_6)
            .fallbackToDestructiveMigration(true)
            .build()

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(90, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(90, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(90, java.util.concurrent.TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    @Provides
    @Singleton
    fun provideRawgApi(client: OkHttpClient): RawgApi = Retrofit.Builder()
        .baseUrl(RawgApi.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(client)
        .build()
        .create(RawgApi::class.java)

    @Provides
    @Singleton
    fun provideGameBladeApi(client: OkHttpClient): GameBladeApi = Retrofit.Builder()
        .baseUrl("https://gameblade.ir/")
        .addConverterFactory(GsonConverterFactory.create())
        .client(client)
        .build()
        .create(GameBladeApi::class.java)

    @Provides
    @Singleton
    fun provideGapGptApi(client: OkHttpClient): GapGptApiService = Retrofit.Builder()
        .baseUrl(GapGptApiService.BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .client(client)
        .build()
        .create(GapGptApiService::class.java)

    @Provides
    @Singleton
    fun provideGameRepository(rawgApi: RawgApi, database: GameBaseDatabase): GameRepository =
        RawgGameRepository(rawgApi, database.cachedGameDao())

    @Provides
    @Singleton
    fun provideFavoritesRepository(database: GameBaseDatabase): FavoritesRepository =
        FavoritesRepository(database.favoriteDao())

    @Provides
    @Singleton
    fun provideSearchHistoryRepository(database: GameBaseDatabase): SearchHistoryRepository =
        SearchHistoryRepository(database.recentSearchDao())

    @Provides
    fun provideChatMessageDao(database: GameBaseDatabase): ChatMessageDao =
        database.chatMessageDao()

    @Provides
    @Singleton
    fun provideGameBladeRepository(api: GameBladeApi): GameBladeRepository =
        GameBladeRepository(api)

    @Provides
    @Singleton
    fun provideGapGptRepository(api: GapGptApiService): GapGptRepository =
        GapGptRepository(api)

    @Provides
    @Singleton
    fun provideGameFaNewsRepository(): GameFaNewsRepository =
        GameFaNewsRepository()

    @Provides
    @Singleton
    fun provideNetworkObserver(@ApplicationContext context: Context): NetworkObserver =
        NetworkObserver(context)
}
