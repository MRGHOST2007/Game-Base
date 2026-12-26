package ir.mrghost.gamebase.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.mrghost.gamebase.data.remote.reviews.GameBladeRepository
import ir.mrghost.gamebase.data.remote.reviews.ReviewResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReviewsViewModel @Inject constructor(
    private val repository: GameBladeRepository
) : ViewModel() {

    private val _reviews = MutableStateFlow<List<ReviewResponse>>(emptyList())
    val reviews: StateFlow<List<ReviewResponse>> = _reviews.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadReviews()
    }

    fun loadReviews() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = repository.getReviews(page = 1, perPage = 20)
                for (review in result) {
                    review.featuredMedia?.let { mediaId ->
                        val media = repository.getMedia(mediaId)
                        review.imageUrl = media?.sourceUrl
                    }
                    if (review.link.isEmpty()) {
                        review.link = "https://gameblade.ir/review-${review.slug}/"
                    }
                }
                _reviews.value = result
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun refreshReviews() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val result = repository.getReviews(page = 1, perPage = 20)
                for (review in result) {
                    review.featuredMedia?.let { mediaId ->
                        val media = repository.getMedia(mediaId)
                        review.imageUrl = media?.sourceUrl
                    }
                    if (review.link.isEmpty()) {
                        review.link = "https://gameblade.ir/review-${review.slug}/"
                    }
                }
                _reviews.value = result
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}
