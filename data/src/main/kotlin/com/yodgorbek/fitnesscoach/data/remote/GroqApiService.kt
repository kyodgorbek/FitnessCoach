package com.yodgorbek.fitnesscoach.data.remote

import com.yodgorbek.fitnesscoach.data.remote.dto.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.utils.io.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

private const val GROQ_BASE_URL = "https://api.groq.com/openai/v1"
private const val MODEL          = "llama-3.1-8b-instant"

class GroqApiService(private val apiKey: String) {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    
    val client = HttpClient(OkHttp) {
        install(ContentNegotiation) { json(json) }
        install(Logging) { level = LogLevel.HEADERS }
        install(HttpTimeout) {
            requestTimeoutMillis = 60_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis  = 60_000
        }
        defaultRequest {
            header(HttpHeaders.Authorization, "Bearer $apiKey")
        }
    }

    /**
     * Streaming chat — yields partial content strings as SSE arrives.
     */
    fun streamChat(
        messages: List<ChatMessageDto>,
        systemPrompt: String
    ): Flow<String> = flow {
        val requestBody = ChatRequestDto(
            model       = MODEL,
            messages    = listOf(ChatMessageDto("system", systemPrompt)) + messages,
            stream      = true,
            maxTokens   = 1024,
            temperature = 0.7
        )
        
        client.preparePost("$GROQ_BASE_URL/chat/completions") {
            contentType(ContentType.Application.Json)
            setBody(requestBody)
        }.execute { response ->
            if (response.status.value !in 200..299) {
                val errorBody = response.bodyAsText()
                throw Exception("API Error ${response.status.value}: $errorBody")
            }
            val channel: ByteReadChannel = response.bodyAsChannel()
            while (!channel.isClosedForRead) {
                val line = channel.readUTF8Line() ?: break
                if (line.startsWith("data: ") && !line.contains("[DONE]")) {
                    runCatching {
                        val chunk = json.decodeFromString<StreamChunkDto>(line.removePrefix("data: "))
                        chunk.choices.firstOrNull()?.delta?.content?.let { emit(it) }
                    }
                }
            }
        }
    }

    /**
     * Non-streaming completion — for structured JSON responses (workout plans).
     */
    suspend fun chatCompletion(
        messages: List<ChatMessageDto>,
        systemPrompt: String,
        maxTokens: Int = 2048
    ): String {
        val requestBody = ChatRequestDto(
            model       = MODEL,
            messages    = listOf(ChatMessageDto("system", systemPrompt)) + messages,
            stream      = false,
            maxTokens   = maxTokens,
            temperature = 0.4
        )
        val response: ChatResponseDto = client.post("$GROQ_BASE_URL/chat/completions") {
            contentType(ContentType.Application.Json)
            setBody(requestBody)
        }.body()
        return response.choices.first().message.content
    }

    /**
     * Whisper transcription — for audio to text conversion.
     */
    suspend fun transcribeAudio(audioBytes: ByteArray, filename: String = "audio.m4a"): String {
        val response: TranscriptionResponseDto = client.post("$GROQ_BASE_URL/audio/transcriptions") {
            setBody(MultiPartFormDataContent(
                formData {
                    append("file", audioBytes, Headers.build {
                        append(HttpHeaders.ContentType, "audio/m4a")
                        append(HttpHeaders.ContentDisposition, "filename=\"$filename\"")
                    })
                    append("model", "whisper-large-v3")
                    append("response_format", "json")
                }
            ))
        }.body()
        return response.text
    }
}
