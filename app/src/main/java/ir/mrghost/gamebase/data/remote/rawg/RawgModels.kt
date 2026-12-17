package ir.mrghost.gamebase.data.remote.rawg

import com.google.gson.annotations.SerializedName
import ir.mrghost.gamebase.data.local.Game
import ir.mrghost.gamebase.utils.GameGenre

data class RawgResponse(
    @SerializedName("count") val count: Int? = null,
    @SerializedName("next") val next: String? = null,
    @SerializedName("previous") val previous: String? = null,
    @SerializedName("results") val results: List<RawgGameDto>? = null
)

data class RawgScreenshotsResponse(
    @SerializedName("count") val count: Int? = null,
    @SerializedName("results") val results: List<RawgScreenshotDto>? = null
)

data class RawgScreenshotDto(
    @SerializedName("id") val id: Int,
    @SerializedName("image") val image: String? = null
)

data class RawgGameDto(
    @SerializedName("id") val id: Long,
    @SerializedName("name") val name: String? = null,
    @SerializedName("released") val released: String? = null,
    @SerializedName("background_image") val backgroundImage: String? = null,
    @SerializedName("rating") val rating: Float? = null,
    @SerializedName("ratings_count") val ratingsCount: Int? = null,
    @SerializedName("metacritic") val metacritic: Int? = null,
    @SerializedName("playtime") val playtime: Int? = null,
    @SerializedName("website") val website: String? = null,
    @SerializedName("description_raw") val descriptionRaw: String? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("genres") val genres: List<RawgGenreDto>? = null,
    @SerializedName("developers") val developers: List<RawgDeveloperDto>? = null,
    @SerializedName("publishers") val publishers: List<RawgPublisherDto>? = null,
    @SerializedName("platforms") val platforms: List<RawgPlatformWrapperDto>? = null,
    @SerializedName("tags") val tags: List<RawgTagDto>? = null
) {
    fun toGame(): Game {
        val year = released?.take(4)?.toIntOrNull() ?: 2024
        val dev = developers?.firstOrNull()?.name ?: "RAWG Studios"
        val parsedGenre = mapToGameGenre(genres)
        val gameRating = rating ?: 4.0f
        val desc = descriptionRaw?.takeIf { it.isNotBlank() }
            ?: description?.replace(Regex("<[^>]*>"), "")?.trim()?.takeIf { it.isNotBlank() }
            ?: "No description available."

        val platformList = platforms?.mapNotNull { it.platform?.name } ?: emptyList()
        val publisherList = publishers?.mapNotNull { it.name } ?: emptyList()
        val tagList = tags?.take(6)?.mapNotNull { it.name } ?: emptyList()

        return Game(
            id = id,
            title = name ?: "Unknown Game",
            releaseYear = year,
            developer = dev,
            genre = parsedGenre,
            description = desc,
            rating = gameRating,
            price = 29.99f,
            image = 0,
            imageUrl = backgroundImage,
            metacritic = metacritic,
            playtime = playtime,
            website = website,
            platforms = platformList,
            publishers = publisherList,
            tags = tagList
        )
    }

    private fun mapToGameGenre(genres: List<RawgGenreDto>?): GameGenre {
        if (genres.isNullOrEmpty()) return GameGenre.Action
        for (g in genres) {
            val slug = g.slug?.lowercase() ?: ""
            val name = g.name?.lowercase() ?: ""
            when {
                slug.contains("action") || name.contains("action") -> return GameGenre.Action
                slug.contains("adventure") || name.contains("adventure") -> return GameGenre.Adventure
                slug.contains("platform") || name.contains("platform") -> return GameGenre.Platformer
                slug.contains("role-playing") || slug.contains("rpg") || name.contains("rpg") -> return GameGenre.RPG
                slug.contains("strategy") || name.contains("strategy") -> return GameGenre.Strategy
                slug.contains("simulation") || name.contains("simulation") -> return GameGenre.Simulation
                slug.contains("casual") || name.contains("casual") || slug.contains("puzzle") -> return GameGenre.Casual
                slug.contains("horror") || name.contains("horror") -> return GameGenre.Horror
            }
        }
        return GameGenre.Action
    }
}

data class RawgGenreDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("slug") val slug: String? = null
)

data class RawgDeveloperDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("slug") val slug: String? = null
)

data class RawgPublisherDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("name") val name: String? = null
)

data class RawgPlatformWrapperDto(
    @SerializedName("platform") val platform: RawgPlatformDto? = null
)

data class RawgPlatformDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("slug") val slug: String? = null
)

data class RawgTagDto(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("name") val name: String? = null,
    @SerializedName("slug") val slug: String? = null
)
