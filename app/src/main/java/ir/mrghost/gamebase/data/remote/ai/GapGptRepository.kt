package ir.mrghost.gamebase.data.remote.ai

class GapGptRepository(
    private val api: GapGptApiService
) {
    suspend fun createChatCompletion(
        authorization: String,
        messages: List<GapGptMessage>
    ): GapGptChatResponse = api.createChatCompletion(
        authorization = authorization,
        request = GapGptChatRequest(messages = messages)
    )
}
