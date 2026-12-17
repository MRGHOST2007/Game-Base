package ir.mrghost.gamebase.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ir.mrghost.gamebase.AppModule
import ir.mrghost.gamebase.data.local.Game
import ir.mrghost.gamebase.data.local.GameRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameDetailViewModel(
    private val repository: GameRepository = AppModule.provideGameRepository()
) : ViewModel() {
    private val favoritesRepository = AppModule.provideFavoritesRepository()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    private val _game = MutableStateFlow<Game?>(null)
    val game: StateFlow<Game?> = _game.asStateFlow()

    private val _screenshots = MutableStateFlow<List<String>>(emptyList())
    val screenshots: StateFlow<List<String>> = _screenshots.asStateFlow()

    private val _similarGames = MutableStateFlow<List<Game>>(emptyList())
    val similarGames: StateFlow<List<Game>> = _similarGames.asStateFlow()

    fun loadGame(gameId: Long) {
        viewModelScope.launch {
            _game.value = null
            _screenshots.value = emptyList()
            _similarGames.value = emptyList()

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
