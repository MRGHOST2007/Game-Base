package ir.mrghost.gamebase.data.local

import ir.mrghost.gamebase.utils.GameGenre

interface GameRepository {
    suspend fun getAllGames(): List<Game>
    suspend fun getGameAwards(): List<Game>
    suspend fun getTopPagerGames(): List<Game>
    suspend fun getGamesByGenre(genre: GameGenre): List<Game>
    suspend fun getGameById(id: Long): Game?
    suspend fun getGameScreenshots(id: Long): List<String>
    suspend fun getSimilarGames(id: Long): List<Game>
    suspend fun searchGames(query: String): List<Game>
}
