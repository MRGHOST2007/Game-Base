package ir.mrghost.gamebase.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import ir.mrghost.gamebase.data.local.Game
import ir.mrghost.gamebase.data.local.GameRepository
import ir.mrghost.gamebase.data.local.search.RecentSearchEntity
import ir.mrghost.gamebase.data.local.search.SearchHistoryRepository
import ir.mrghost.gamebase.utils.GameGenre
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val displayedGames: List<Game> = emptyList(),
    val recentSearches: List<RecentSearchEntity> = emptyList(),
    val selectedGenre: String? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: GameRepository,
    private val searchHistoryRepository: SearchHistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    val recentSearches: StateFlow<List<RecentSearchEntity>> = searchHistoryRepository.getRecentSearches()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _selectedGenre = MutableStateFlow<String?>(null)
    val selectedGenre: StateFlow<String?> = _selectedGenre.asStateFlow()

    private val _selectedSortOption = MutableStateFlow("-rating")
    val selectedSortOption: StateFlow<String> = _selectedSortOption.asStateFlow()

    private val _allGames = MutableStateFlow<List<Game>>(emptyList())

    private val _displayedGames = MutableStateFlow<List<Game>>(emptyList())
    val displayedGames: StateFlow<List<Game>> = _displayedGames.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var searchJob: Job? = null
    private var isInitialized = false

    init {
        viewModelScope.launch {
            recentSearches.collect { searches ->
                _uiState.update { it.copy(recentSearches = searches) }
            }
        }
    }

    fun init(initialGenre: String?) {
        if (isInitialized) {
            if (_selectedGenre.value != initialGenre) {
                updateGenre(initialGenre)
            }
            return
        }
        isInitialized = true
        _selectedGenre.value = initialGenre
        _uiState.update { it.copy(selectedGenre = initialGenre) }
        loadGames()
    }

    fun loadGames() {
        viewModelScope.launch {
            _isLoading.value = true
            _uiState.update { it.copy(isLoading = true, error = null) }
            _error.value = null
            try {
                val genreEnum = _selectedGenre.value?.let { parseGenre(it) }
                val fetched = if (genreEnum != null) {
                    repository.getGamesByGenre(genreEnum)
                } else {
                    repository.getAllGames()
                }
                _allGames.value = fetched
                applyFilterAndSort()
            } catch (e: Exception) {
                _error.value = e.message ?: "Unable to load games"
                _uiState.update { it.copy(error = _error.value) }
            } finally {
                _isLoading.value = false
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }

    fun updateQuery(newQuery: String) {
        _query.value = newQuery
        _uiState.update { it.copy(query = newQuery) }
        searchJob?.cancel()

        searchJob = viewModelScope.launch {
            delay(300) // Debounce typing
            if (newQuery.isNotBlank()) {
                _isLoading.value = true
                _uiState.update { it.copy(isLoading = true, error = null) }
                _error.value = null
                try {
                    val searchResults = repository.searchGames(newQuery)
                    searchHistoryRepository.saveSearch(newQuery)
                    _allGames.value = searchResults
                    applyFilterAndSort()
                } catch (e: Exception) {
                    _error.value = e.message ?: "Search failed"
                    _uiState.update { it.copy(error = _error.value) }
                } finally {
                    _isLoading.value = false
                    _uiState.update { it.copy(isLoading = false) }
                }
            } else {
                loadGames()
            }
        }
    }

    fun updateGenre(genre: String?) {
        _selectedGenre.value = genre
        _uiState.update { it.copy(selectedGenre = genre) }
        loadGames()
    }

    fun updateSort(sortOption: String) {
        _selectedSortOption.value = sortOption
        applyFilterAndSort()
    }

    private fun applyFilterAndSort() {
        var list = _allGames.value

        // Filter by genre if set
        val genre = _selectedGenre.value
        if (!genre.isNullOrBlank()) {
            list = list.filter { game ->
                game.genre.name.equals(genre, ignoreCase = true) ||
                game.tags.any { it.equals(genre, ignoreCase = true) }
            }
        }

        // Apply sorting
        list = when (_selectedSortOption.value) {
            "-metacritic" -> list.sortedByDescending { it.metacritic ?: 0 }
            "-released" -> list.sortedByDescending { it.releaseYear }
            else -> list.sortedByDescending { it.rating }
        }

        _displayedGames.value = list
        _uiState.update { it.copy(displayedGames = list) }
    }

    private fun parseGenre(name: String): GameGenre? {
        return GameGenre.values().find { it.name.equals(name, ignoreCase = true) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            searchHistoryRepository.clearHistory()
        }
    }
}
