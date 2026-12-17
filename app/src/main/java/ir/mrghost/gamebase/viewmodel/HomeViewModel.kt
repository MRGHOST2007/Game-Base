package ir.mrghost.gamebase.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.mrghost.gamebase.AppModule
import ir.mrghost.gamebase.data.local.Game
import ir.mrghost.gamebase.data.local.GameRepository
import ir.mrghost.gamebase.data.local.search.RecentSearchEntity
import ir.mrghost.gamebase.data.local.search.SearchHistoryRepository
import ir.mrghost.gamebase.utils.GameGenre
import ir.mrghost.gamebase.utils.NetworkObserver
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val repository: GameRepository = AppModule.provideGameRepository(),
    private val searchHistoryRepository: SearchHistoryRepository = AppModule.provideSearchHistoryRepository(),
    private val networkObserver: NetworkObserver = AppModule.provideNetworkObserver()
) : ViewModel() {

    val isConnected: StateFlow<Boolean> = networkObserver.isConnected

    val recentSearches: StateFlow<List<RecentSearchEntity>> = searchHistoryRepository.getRecentSearches()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _searchResults = MutableStateFlow<List<Game>>(emptyList())
    val searchResults: StateFlow<List<Game>> = _searchResults.asStateFlow()

    // Sort Option: "-rating", "-metacritic", "-released"
    private val _selectedSortOption = MutableStateFlow("-rating")
    val selectedSortOption: StateFlow<String> = _selectedSortOption.asStateFlow()

    private val _topPagerGames = MutableStateFlow<List<Game>>(emptyList())
    val topPagerGames: StateFlow<List<Game>> = _topPagerGames.asStateFlow()

    private val _gameAwards = MutableStateFlow<List<Game>>(emptyList())
    val gameAwards: StateFlow<List<Game>> = _gameAwards.asStateFlow()

    private val _actionGames = MutableStateFlow<List<Game>>(emptyList())
    val actionGames: StateFlow<List<Game>> = _actionGames.asStateFlow()

    private val _rpgGames = MutableStateFlow<List<Game>>(emptyList())
    val rpgGames: StateFlow<List<Game>> = _rpgGames.asStateFlow()

    private val _adventureGames = MutableStateFlow<List<Game>>(emptyList())
    val adventureGames: StateFlow<List<Game>> = _adventureGames.asStateFlow()

    private val _strategyGames = MutableStateFlow<List<Game>>(emptyList())
    val strategyGames: StateFlow<List<Game>> = _strategyGames.asStateFlow()

    private val _platformerGames = MutableStateFlow<List<Game>>(emptyList())
    val platformerGames: StateFlow<List<Game>> = _platformerGames.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadHomeScreenData()
    }

    fun loadHomeScreenData() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val topDeferred = async { repository.getTopPagerGames() }
                val awardsDeferred = async { repository.getGameAwards() }
                val actionDeferred = async { repository.getGamesByGenre(GameGenre.Action) }
                val rpgDeferred = async { repository.getGamesByGenre(GameGenre.RPG) }
                val adventureDeferred = async { repository.getGamesByGenre(GameGenre.Adventure) }
                val strategyDeferred = async { repository.getGamesByGenre(GameGenre.Strategy) }
                val platformerDeferred = async { repository.getGamesByGenre(GameGenre.Platformer) }

                _topPagerGames.value = topDeferred.await()
                _gameAwards.value = awardsDeferred.await()
                _actionGames.value = actionDeferred.await()
                _rpgGames.value = rpgDeferred.await()
                _adventureGames.value = adventureDeferred.await()
                _strategyGames.value = strategyDeferred.await()
                _platformerGames.value = platformerDeferred.await()
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshHomeScreenData() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                loadHomeScreenData()
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun updateQuery(newQuery: String) {
        _query.value = newQuery
        searchJob?.cancel()

        if (newQuery.isBlank()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }

        searchJob = viewModelScope.launch {
            _isSearching.value = true
            delay(400) // Debounce typing
            try {
                val results = repository.searchGames(newQuery)
                _searchResults.value = applySorting(results, _selectedSortOption.value)
                searchHistoryRepository.saveSearch(newQuery)
            } catch (e: Exception) {
                e.printStackTrace()
                _searchResults.value = emptyList()
            } finally {
                _isSearching.value = false
            }
        }
    }

    fun updateSortOption(sortOption: String) {
        _selectedSortOption.value = sortOption
        if (_searchResults.value.isNotEmpty()) {
            _searchResults.value = applySorting(_searchResults.value, sortOption)
        }
    }

    private fun applySorting(games: List<Game>, sortOption: String): List<Game> {
        return when (sortOption) {
            "-metacritic" -> games.sortedByDescending { it.metacritic ?: 0 }
            "-released" -> games.sortedByDescending { it.releaseYear }
            else -> games.sortedByDescending { it.rating }
        }
    }

    fun removeSearchHistory(queryStr: String) {
        viewModelScope.launch {
            searchHistoryRepository.removeSearch(queryStr)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            searchHistoryRepository.clearHistory()
        }
    }
}
