package ir.mrghost.gamebase.data.local.cache

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CachedGameDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGames(games: List<CachedGameEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGame(game: CachedGameEntity)

    @Query("SELECT * FROM cached_games WHERE category = :category ORDER BY timestamp DESC")
    suspend fun getGamesByCategory(category: String): List<CachedGameEntity>

    @Query("SELECT * FROM cached_games WHERE id = :id LIMIT 1")
    suspend fun getGameById(id: Long): CachedGameEntity?

    @Query("SELECT * FROM cached_games WHERE title LIKE '%' || :query || '%'")
    suspend fun searchGames(query: String): List<CachedGameEntity>

    @Query("SELECT * FROM cached_games")
    suspend fun getAllGames(): List<CachedGameEntity>
}
