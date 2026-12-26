package ir.mrghost.gamebase.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import ir.mrghost.gamebase.data.local.Game
import ir.mrghost.gamebase.data.local.GameRepository
import ir.mrghost.gamebase.data.local.favorites.FavoritesRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

data class GameDetailUiState(
    val game: Game? = null,
    val screenshots: List<String> = emptyList(),
    val similarGames: List<Game> = emptyList(),
    val isFavorite: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class GameDetailViewModel @Inject constructor(
    private val repository: GameRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private val _game = MutableStateFlow<Game?>(null)
    val game: StateFlow<Game?> = _game.asStateFlow()

    private val _screenshots = MutableStateFlow<List<String>>(emptyList())
    val screenshots: StateFlow<List<String>> = _screenshots.asStateFlow()

    private val _similarGames = MutableStateFlow<List<Game>>(emptyList())
    val similarGames: StateFlow<List<Game>> = _similarGames.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val uiState: StateFlow<GameDetailUiState> = combine(
        game, screenshots, similarGames, isFavorite, error
    ) { loadedGame, images, similar, favorite, message ->
        GameDetailUiState(loadedGame, images, similar, favorite, message)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GameDetailUiState())

    fun loadGame(gameId: Long) {
        viewModelScope.launch {
            _game.value = null
            _screenshots.value = emptyList()
            _similarGames.value = emptyList()
            _error.value = null

            try {
                val gameDeferred = async { repository.getGameById(gameId) }
                val screenshotsDeferred = async { repository.getGameScreenshots(gameId) }
                val similarDeferred = async { repository.getSimilarGames(gameId) }

                val loadedGame = gameDeferred.await()
                _game.value = loadedGame
                _screenshots.value = screenshotsDeferred.await()
                _similarGames.value = similarDeferred.await()

                loadedGame?.let {
                    _isFavorite.value = favoritesRepository.isFavorite(it.id)
                }
            } catch (e: Exception) {
                _error.value = e.message ?: "Unable to load game"
            }
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            _game.value?.let { game ->
                val newState = favoritesRepository.toggleFavorite(game)
                _isFavorite.value = newState
            }
        }
    }
}
