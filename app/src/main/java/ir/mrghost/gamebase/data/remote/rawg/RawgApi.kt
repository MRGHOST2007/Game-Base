package ir.mrghost.gamebase.data.remote.rawg

import ir.mrghost.gamebase.BuildConfig
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface RawgApi {

    @GET("api/games")
    suspend fun getGames(
        @Query("key") apiKey: String = RAWG_API_KEY,
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("ordering") ordering: String? = null,
        @Query("genres") genres: String? = null,
        @Query("dates") dates: String? = null,
        @Query("search") search: String? = null
    ): RawgResponse

    @GET("api/games/{id}")
    suspend fun getGameDetails(
        @Path("id") id: Long,
        @Query("key") apiKey: String = RAWG_API_KEY
    ): RawgGameDto

    @GET("api/games/{id}/screenshots")
    suspend fun getGameScreenshots(
        @Path("id") id: Long,
        @Query("key") apiKey: String = RAWG_API_KEY
    ): RawgScreenshotsResponse

    @GET("api/games/{id}/game-series")
    suspend fun getSimilarGames(
        @Path("id") id: Long,
        @Query("key") apiKey: String = RAWG_API_KEY
    ): RawgResponse

    companion object {
        val RAWG_API_KEY: String get() = BuildConfig.RAWG_API_KEY
        const val BASE_URL = "https://api.kdisland.ir/"
    }
}
