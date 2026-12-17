package ir.mrghost.gamebase.data.local.cache

import androidx.room.Entity
import androidx.room.PrimaryKey
import ir.mrghost.gamebase.data.local.Game
import ir.mrghost.gamebase.utils.GameGenre

@Entity(tableName = "cached_games")
data class CachedGameEntity(
    @PrimaryKey
    val id: Long,
    val title: String,
    val releaseYear: Int,
    val developer: String,
    val genreName: String,
    val description: String,
    val rating: Float,
    val imageUrl: String?,
    val metacritic: Int?,
    val playtime: Int?,
    val website: String?,
    val category: String = "general",
    val timestamp: Long = System.currentTimeMillis()
) {
    fun toGame(): Game {
        val parsedGenre = try {
            GameGenre.valueOf(genreName)
        } catch (e: Exception) {
            GameGenre.Action
        }
        return Game(
            id = id,
            title = title,
            releaseYear = releaseYear,
            developer = developer,
            genre = parsedGenre,
            description = description,
            rating = rating,
            price = 29.99f,
            image = 0,
            imageUrl = imageUrl,
            metacritic = metacritic,
            playtime = playtime,
            website = website
        )
    }

    companion object {
        fun fromGame(game: Game, category: String = "general"): CachedGameEntity {
            return CachedGameEntity(
                id = game.id,
                title = game.title,
                releaseYear = game.releaseYear,
                developer = game.developer,
                genreName = game.genre.name,
                description = game.description,
                rating = game.rating,
                imageUrl = game.imageUrl,
                metacritic = game.metacritic,
                playtime = game.playtime,
                website = game.website,
                category = category
            )
        }
    }
}
