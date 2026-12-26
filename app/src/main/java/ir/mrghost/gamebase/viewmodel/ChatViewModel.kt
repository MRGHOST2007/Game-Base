package ir.mrghost.gamebase.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ir.mrghost.gamebase.BuildConfig
import ir.mrghost.gamebase.data.local.chat.ChatMessageDao
import ir.mrghost.gamebase.data.local.chat.ChatMessageEntity
import ir.mrghost.gamebase.data.remote.ai.GapGptMessage
import ir.mrghost.gamebase.data.remote.ai.GapGptRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.net.SocketTimeoutException
import javax.inject.Inject

data class ChatMessage(
    val text: String,
    val isUser: Boolean
)

data class ChatUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage("Hello! I'm GameBot, your AI gaming assistant powered by GapGPT. Ask me anything about games, recommendations, or reviews!", false)
    ),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatMessageDao: ChatMessageDao,
    private val gapGptRepository: GapGptRepository
) : ViewModel() {
    private val gapGptApiKey = BuildConfig.GAPGPT_API_KEY
    private val isApiKeyValid = gapGptApiKey.isNotBlank() && gapGptApiKey != "AIzaSyDummyKeyForBuild"

    private val systemMessage = GapGptMessage(
        role = "system",
        content = "You are GameBot, an expert, friendly gaming assistant for the Game Base app. Provide helpful game recommendations, lore details, and tips in a concise and engaging manner."
    )

    private val _state = MutableStateFlow(ChatUiState())
    val state: StateFlow<ChatUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = chatMessageDao.getAll()
            if (saved.isNotEmpty()) {
                _state.update { current ->
                    current.copy(messages = saved.map { ChatMessage(it.text, it.isUser) })
                }
            }
        }
    }

    fun sendMessage(prompt: String) {
        if (prompt.isBlank() || _state.value.isLoading) return

        if (!isApiKeyValid) {
            _state.update {
                it.copy(
                    messages = it.messages + ChatMessage(prompt, true) + ChatMessage("⚠️ GapGPT API key is missing. Please add GAPGPT_API_KEY=your_key in local.properties.", false)
                )
            }
            viewModelScope.launch {
                val latest = _state.value.messages
                chatMessageDao.insert(ChatMessageEntity(text = prompt, isUser = true))
                latest.lastOrNull()?.let { message ->
                    chatMessageDao.insert(ChatMessageEntity(text = message.text, isUser = message.isUser))
                }
            }
            return
        }

        val userMessage = ChatMessage(prompt, true)
        val currentList = _state.value.messages
        _state.update {
            it.copy(
                messages = currentList + userMessage,
                isLoading = true,
                error = null
            )
        }

        viewModelScope.launch {
            try {
                chatMessageDao.insert(ChatMessageEntity(text = prompt, isUser = true))
                val gapGptMessages = mutableListOf<GapGptMessage>()
                gapGptMessages.add(systemMessage)

                for (msg in currentList) {
                    val role = if (msg.isUser) "user" else "assistant"
                    gapGptMessages.add(GapGptMessage(role = role, content = msg.text))
                }
                gapGptMessages.add(GapGptMessage(role = "user", content = prompt))

                _state.update { currentState ->
                    currentState.copy(messages = currentState.messages + ChatMessage("", false))
                }
                val assistantIndex = _state.value.messages.size - 1

                val authHeader = if (gapGptApiKey.startsWith("Bearer ")) gapGptApiKey else "Bearer $gapGptApiKey"
                val response = gapGptRepository.createChatCompletion(authHeader, gapGptMessages)

                val replyText = response.choices?.firstOrNull()?.message?.content ?: "No response received."

                _state.update { currentState ->
                    val mutableList = currentState.messages.toMutableList()
                    if (mutableList.indices.contains(assistantIndex)) {
                        mutableList[assistantIndex] = ChatMessage(replyText, false)
                    }
                    currentState.copy(messages = mutableList, isLoading = false)
                }
                chatMessageDao.insert(ChatMessageEntity(text = replyText, isUser = false))
            } catch (e: SocketTimeoutException) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = "⚠️ Request timed out. The AI model took too long to reply. Please try again."
                    )
                }
            } catch (e: HttpException) {
                val rawBody = e.response()?.errorBody()?.string() ?: e.message()
                val errorMsg = when (e.code()) {
                    401 -> "⚠️ GapGPT API Error 401: Invalid or Unauthorized API key. Check GAPGPT_API_KEY in local.properties."
                    404 -> "⚠️ GapGPTAPI Error 404: $rawBody"
                    429 -> "⚠️ GapGPT API Error 429: Rate limit exceeded. Please wait a moment."
                    else -> "⚠️ GapGPT API HTTP Error ${e.code()}: $rawBody"
                }
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = errorMsg
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "Failed to get response from GapGPT"
                    )
                }
            }
        }
    }
}
