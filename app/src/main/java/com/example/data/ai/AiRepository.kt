package com.example.data.ai

import android.util.Log
import com.example.model.LiveQuote
import com.example.model.MarketAsset
import com.example.model.formatAssetPrice
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout

private const val TAG = "CitrineAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isError: Boolean = false
)

interface AiRepository {
    fun askCitrineStream(
        prompt: String,
        history: List<AiChatMessage>,
        asset: MarketAsset,
        quote: LiveQuote?,
        pageLabel: String
    ): Flow<String>
}

class FirebaseAiRepository : AiRepository {

    private val citrineInstruction: Content = content {
        text(
            """
            Você é a Citrine, assistente institucional de análise técnica, estrutura de mercado (SMC/liquidez), gestão de risco e contexto macroeconômico do aplicativo HELL TRADE.
            Responda sempre em português claro, objetivo e profissional.
            Regras obrigatórias:
            1. Diferencie sempre o contexto Macro (D1/H4) do refinamento Micro (M15/M5).
            2. Nunca dê recomendações de compra ou venda nem garanta lucros; deixe claro que são cenários de estudo e conferência.
            3. Reforce disciplina e gestão de risco quando pertinente.
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = citrineInstruction
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (MINIMAL throws HTTP 400)
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    override fun askCitrineStream(
        prompt: String,
        history: List<AiChatMessage>,
        asset: MarketAsset,
        quote: LiveQuote?,
        pageLabel: String
    ): Flow<String> = flow {
        val quoteLabel = formatAssetPrice(asset, quote)
        val changeLabel = quote?.changePct?.let { String.format("%+.2f%% (24h)", it) } ?: (quote?.status ?: "Referência")
        val enrichedPrompt = """
            [Contexto do Terminal]
            Página: $pageLabel
            Ativo selecionado: ${asset.symbol} (${asset.name} | ${asset.category.label})
            Regime observado: ${asset.regime}
            Cotação atual: $quoteLabel ($changeLabel)

            Pergunta do trader:
            $prompt
        """.trimIndent()

        val chatHistory = history
            .filter { !it.isError && it.id != "welcome" }
            .takeLast(8)
            .map { msg ->
                content(role = if (msg.isUser) "user" else "model") {
                    text(msg.text)
                }
            }

        suspend fun streamWithModel(model: GenerativeModel): String {
            val chat = model.startChat(history = chatHistory)
            val accumulated = StringBuilder()
            chat.sendMessageStream(enrichedPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
            return accumulated.toString()
        }

        val finalReply = try {
            withTimeout(PRIMARY_TIMEOUT_MS) { streamWithModel(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { streamWithModel(fallbackModel) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
            withTimeout(FALLBACK_TIMEOUT_MS) { streamWithModel(fallbackModel) }
        }

        if (finalReply.isBlank()) {
            throw IllegalStateException("O modelo retornou uma resposta vazia.")
        }
    }
}
