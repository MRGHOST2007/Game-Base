package ir.mrghost.gamebase.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import ir.mrghost.gamebase.data.local.Game
import ir.mrghost.gamebase.data.local.GameRepository
import ir.mrghost.gamebase.utils.GameGenre
import ir.mrghost.gamebase.utils.NetworkObserver
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val topPagerGames: List<Game> = emptyList(),
    val gameAwards: List<Game> = emptyList(),
    val actionGames: List<Game> = emptyList(),
    val rpgGames: List<Game> = emptyList(),
    val adventureGames: List<Game> = emptyList(),
    val strategyGames: List<Game> = emptyList(),
    val platformerGames: List<Game> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: GameRepository,
    private val networkObserver: NetworkObserver
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    val isConnected: StateFlow<Boolean> = networkObserver.isConnected

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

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

    init {
        viewModelScope.launch {
            loadHomeScreenData()
        }
    }

    private suspend fun loadHomeScreenData() = coroutineScope {
        _isLoading.value = true
        _uiState.update { it.copy(isLoading = true) }
        _error.value = null
        _uiState.update { it.copy(error = null) }
        try {
            val topDeferred = async { repository.getTopPagerGames() }
            val awardsDeferred = async { repository.getGameAwards() }
            val actionDeferred = async { repository.getGamesByGenre(GameGenre.Action) }
            val rpgDeferred = async { repository.getGamesByGenre(GameGenre.RPG) }
            val adventureDeferred = async { repository.getGamesByGenre(GameGenre.Adventure) }
            val strategyDeferred = async { repository.getGamesByGenre(GameGenre.Strategy) }
            val platformerDeferred = async { repository.getGamesByGenre(GameGenre.Platformer) }

            _topPagerGames.value = topDeferred.await()
            _uiState.update { it.copy(topPagerGames = _topPagerGames.value) }
            _gameAwards.value = awardsDeferred.await()
            _uiState.update { it.copy(gameAwards = _gameAwards.value) }
            _actionGames.value = actionDeferred.await()
            _uiState.update { it.copy(actionGames = _actionGames.value) }
            _rpgGames.value = rpgDeferred.await()
            _uiState.update { it.copy(rpgGames = _rpgGames.value) }
            _adventureGames.value = adventureDeferred.await()
            _uiState.update { it.copy(adventureGames = _adventureGames.value) }
            _strategyGames.value = strategyDeferred.await()
            _uiState.update { it.copy(strategyGames = _strategyGames.value) }
            _platformerGames.value = platformerDeferred.await()
            _uiState.update { it.copy(platformerGames = _platformerGames.value) }
        } catch (e: Exception) {
            _error.value = e.message ?: "Unable to load games"
            _uiState.update { it.copy(error = _error.value) }
        } finally {
            _isLoading.value = false
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun refreshHomeScreenData() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _uiState.update { it.copy(isRefreshing = true) }
            try {
                loadHomeScreenData()
            } finally {
                _isRefreshing.value = false
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

}
