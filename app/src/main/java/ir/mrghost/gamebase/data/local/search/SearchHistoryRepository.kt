package ir.mrghost.gamebase.data.local.search

import kotlinx.coroutines.flow.Flow

class SearchHistoryRepository(
    private val recentSearchDao: RecentSearchDao
) {
    fun getRecentSearches(): Flow<List<RecentSearchEntity>> {
        return recentSearchDao.getRecentSearches()
    }

    suspend fun saveSearch(query: String) {
        if (query.isNotBlank()) {
            recentSearchDao.insertSearch(RecentSearchEntity(query.trim()))
        }
    }

    suspend fun removeSearch(query: String) {
        recentSearchDao.deleteSearch(query)
    }

    suspend fun clearHistory() {
        recentSearchDao.clearAll()
    }
}
