package ir.mrghost.gamebase.data.remote.rawg

import ir.mrghost.gamebase.data.local.Game
import ir.mrghost.gamebase.data.local.GameRepository
import ir.mrghost.gamebase.data.local.cache.CachedGameDao
import ir.mrghost.gamebase.data.local.cache.CachedGameEntity
import ir.mrghost.gamebase.utils.GameGenre
import java.util.concurrent.ConcurrentHashMap

class RawgGameRepository(
    private val rawgApi: RawgApi,
    private val cachedGameDao: CachedGameDao,
    private val apiKey: String = RawgApi.RAWG_API_KEY
) : GameRepository {

    private val memoryCache = ConcurrentHashMap<Long, Game>()

    override suspend fun getAllGames(): List<Game> {
        return try {
            val response = rawgApi.getGames(apiKey = apiKey, pageSize = 40)
            val games = response.results?.map { it.toGame() } ?: emptyList()
            games.forEach { memoryCache[it.id] = it }
            if (games.isNotEmpty()) {
                cachedGameDao.insertGames(games.map { CachedGameEntity.fromGame(it, "all") })
                games
            } else {
                cachedGameDao.getGamesByCategory("all").map { it.toGame() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            cachedGameDao.getGamesByCategory("all").map { it.toGame() }
        }
    }

    override suspend fun searchGames(query: String): List<Game> {
        if (query.isBlank()) return emptyList()
        return try {
            val response = rawgApi.getGames(
                apiKey = apiKey,
                search = query,
                pageSize = 20
            )
            val games = response.results?.map { it.toGame() } ?: emptyList()
            games.forEach { memoryCache[it.id] = it }
            if (games.isNotEmpty()) {
                cachedGameDao.insertGames(games.map { CachedGameEntity.fromGame(it, "search") })
                games
            } else {
                cachedGameDao.searchGames(query).map { it.toGame() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            cachedGameDao.searchGames(query).map { it.toGame() }
        }
    }

    override suspend fun getGameAwards(): List<Game> {
        val category = "game_awards"
        return try {
            val response = rawgApi.getGames(
                apiKey = apiKey,
                ordering = "-metacritic",
                pageSize = 10
            )
            val games = response.results?.map { it.toGame() } ?: emptyList()
            games.forEach { memoryCache[it.id] = it }
            if (games.isNotEmpty()) {
                cachedGameDao.insertGames(games.map { CachedGameEntity.fromGame(it, category) })
                games
            } else {
                cachedGameDao.getGamesByCategory(category).map { it.toGame() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            cachedGameDao.getGamesByCategory(category).map { it.toGame() }
        }
    }

    override suspend fun getTopPagerGames(): List<Game> {
        val category = "top_pager"
        return try {
            val response = rawgApi.getGames(
                apiKey = apiKey,
                ordering = "-rating",
                pageSize = 5
            )
            val games = response.results?.map { it.toGame() } ?: emptyList()
            games.forEach { memoryCache[it.id] = it }
            if (games.isNotEmpty()) {
                cachedGameDao.insertGames(games.map { CachedGameEntity.fromGame(it, category) })
                games
            } else {
                cachedGameDao.getGamesByCategory(category).map { it.toGame() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            cachedGameDao.getGamesByCategory(category).map { it.toGame() }
        }
    }

    override suspend fun getGamesByGenre(genre: GameGenre): List<Game> {
        val rawgGenreSlug = when (genre) {
            GameGenre.Action -> "action"
            GameGenre.Adventure -> "adventure"
            GameGenre.Casual -> "casual"
            GameGenre.Horror -> "action"
            GameGenre.Platformer -> "platformer"
            GameGenre.RPG -> "role-playing-games-rpg"
            GameGenre.Simulation -> "simulation"
            GameGenre.Strategy -> "strategy"
        }
        val category = "genre_${genre.name.lowercase()}"

        return try {
            val response = rawgApi.getGames(
                apiKey = apiKey,
                genres = rawgGenreSlug,
                ordering = "-rating",
                pageSize = 10
            )
            val games = response.results?.map { it.toGame() } ?: emptyList()
            games.forEach { memoryCache[it.id] = it }
            if (games.isNotEmpty()) {
                cachedGameDao.insertGames(games.map { CachedGameEntity.fromGame(it, category) })
                games
            } else {
                cachedGameDao.getGamesByCategory(category).map { it.toGame() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            cachedGameDao.getGamesByCategory(category).map { it.toGame() }
        }
    }

    override suspend fun getGameById(id: Long): Game? {
        val cachedInMemory = memoryCache[id]
        if (cachedInMemory != null && cachedInMemory.description.isNotBlank() && cachedInMemory.description != "No description available.") {
            return cachedInMemory
        }

        return try {
            val dto = rawgApi.getGameDetails(id = id, apiKey = apiKey)
            val game = dto.toGame()
            memoryCache[game.id] = game
            cachedGameDao.insertGame(CachedGameEntity.fromGame(game, "detail"))
            game
        } catch (e: Exception) {
            e.printStackTrace()
            cachedInMemory ?: cachedGameDao.getGameById(id)?.toGame()
        }
    }

    override suspend fun getGameScreenshots(id: Long): List<String> {
        return try {
            val response = rawgApi.getGameScreenshots(id = id, apiKey = apiKey)
            response.results?.mapNotNull { it.image } ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override suspend fun getSimilarGames(id: Long): List<Game> {
        val category = "similar_$id"
        return try {
            val response = rawgApi.getSimilarGames(id = id, apiKey = apiKey)
            val games = response.results?.map { it.toGame() } ?: emptyList()
            games.forEach { memoryCache[it.id] = it }
            if (games.isNotEmpty()) {
                cachedGameDao.insertGames(games.map { CachedGameEntity.fromGame(it, category) })
                games
            } else {
                cachedGameDao.getGamesByCategory(category).map { it.toGame() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
            cachedGameDao.getGamesByCategory(category).map { it.toGame() }
        }
    }
}
