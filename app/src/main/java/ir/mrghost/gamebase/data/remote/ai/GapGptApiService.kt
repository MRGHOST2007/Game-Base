package ir.mrghost.gamebase.data.remote.ai

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

@Keep
data class GapGptMessage(
    @SerializedName("role") val role: String,
    @SerializedName("content") val content: String
)

@Keep
data class GapGptChatRequest(
    @SerializedName("model") val model: String = "gapgpt/deepseek-v4.1-flash",
    @SerializedName("messages") val messages: List<GapGptMessage>
)

@Keep
data class GapGptChoice(
    @SerializedName("message") val message: GapGptMessage?
)

@Keep
data class GapGptChatResponse(
    @SerializedName("id") val id: String?,
    @SerializedName("choices") val choices: List<GapGptChoice>?
)

interface GapGptApiService {
    @POST("chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: GapGptChatRequest
    ): GapGptChatResponse

    companion object {
        const val BASE_URL = "https://api.gapgpt.ir/v1/"
    }
}
