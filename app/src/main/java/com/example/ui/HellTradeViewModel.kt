package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiChatMessage
import com.example.data.ai.AiRepository
import com.example.data.firebase.FirestoreWorkspaceRepository
import com.example.data.firebase.TradeRecordDoc
import com.example.data.firebase.UserProfileDoc
import com.example.data.remote.MarketRepository
import com.example.model.AcademyCourse
import com.example.model.AnalysisPost
import com.example.model.CitrineScenario
import com.example.model.EconomicEvent
import com.example.model.EditorialCatalog
import com.example.model.LiveQuote
import com.example.model.MarketAsset
import com.example.model.MarketCatalog
import com.example.model.MarketNewsItem
import com.example.model.buildCitrineAssetScenario
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private const val TAG = "HellTradeVM"

data class WorkspacePreferences(
    val favoriteAssetIds: Set<String> = MarketCatalog.defaultFavoriteIds,
    val bookmarkedPostIds: Set<String> = emptySet(),
    val completedLessonIds: Set<String> = emptySet(),
    val heroTitle: String = "Entenda o mercado. Execute com disciplina.",
    val heroSubtitle: String = "Mercados, ativos favoritos, prévia da Citrine IA, análises e diário numa única plataforma.",
    val darkMode: Boolean = true,
    val localTraderName: String = "Trader",
    val localWorkspaceRole: String = "Focado em estrutura de mercado, liquidez e execução disciplinada."
)

data class JournalStats(
    val totalTrades: Int = 0,
    val netPnl: Double = 0.0,
    val winRatePct: Double = 0.0,
    val profitFactorText: String = "0.00",
    val equityPoints: List<Double> = emptyList()
)

data class FavoriteComparison(
    val favorites: List<MarketAsset> = emptyList(),
    val mostMoved: Pair<MarketAsset, LiveQuote?>? = null,
    val mostSideways: MarketAsset? = null
)

data class CalculatorState(
    val balance: String = "1000",
    val riskPct: String = "1.0",
    val stopPips: String = "20",
    val pipValuePerLot: String = "10"
) {
    val riskAmount: Double
        get() {
            val b = balance.toDoubleOrNull() ?: 0.0
            val r = riskPct.toDoubleOrNull() ?: 0.0
            return b * (r / 100.0)
        }

    val lotSize: Double
        get() {
            val s = stopPips.toDoubleOrNull() ?: 0.0
            val p = pipValuePerLot.toDoubleOrNull() ?: 0.0
            if (s <= 0.0 || p <= 0.0) return 0.0
            return riskAmount / (s * p)
        }
}

data class HellTradeUiState(
    val currentUserEmail: String? = null,
    val selectedAsset: MarketAsset = MarketCatalog.assets.first(),
    val chartInterval: String = "60",
    val liveQuotes: Map<String, LiveQuote> = emptyMap(),
    val isRefreshingQuotes: Boolean = true,
    val lastUpdatedText: String = "Sincronizando...",
    val preferences: WorkspacePreferences = WorkspacePreferences(),
    val trades: List<TradeRecordDoc> = emptyList(),
    val journalStats: JournalStats = JournalStats(),
    val favoriteComparison: FavoriteComparison = FavoriteComparison(),
    val activeScenario: CitrineScenario = buildCitrineAssetScenario(MarketCatalog.assets.first(), null),
    val analysisPosts: List<AnalysisPost> = EditorialCatalog.initialPosts,
    val userPostIds: Set<String> = emptySet(),
    val courses: List<AcademyCourse> = EditorialCatalog.courses,
    val economicEvents: List<EconomicEvent> = EditorialCatalog.economicEvents,
    val marketNews: List<MarketNewsItem> = EditorialCatalog.marketNews,
    val citrineMessages: List<AiChatMessage> = listOf(
        AiChatMessage(
            id = "welcome",
            isUser = false,
            text = "Olá, sou a Citrine, como posso ajudar hoje?"
        )
    ),
    val isCitrineResponding: Boolean = false,
    val calculator: CalculatorState = CalculatorState(),
    val cloudErrorMessage: String? = null,
    val snackbarMessage: String? = null
)

private data class MarketRuntimeState(
    val selectedAsset: MarketAsset = MarketCatalog.assets.first(),
    val chartInterval: String = "60",
    val liveQuotes: Map<String, LiveQuote> = emptyMap(),
    val isRefreshingQuotes: Boolean = true,
    val lastUpdatedText: String = "Sincronizando..."
)

private data class InteractionState(
    val citrineMessages: List<AiChatMessage> = listOf(
        AiChatMessage(
            id = "welcome",
            isUser = false,
            text = "Olá, sou a Citrine, como posso ajudar hoje?"
        )
    ),
    val isCitrineResponding: Boolean = false,
    val calculator: CalculatorState = CalculatorState(),
    val snackbarMessage: String? = null
)

class HellTradeViewModel(
    private val currentUserId: String,
    private val currentUserEmail: String?,
    private val initialDisplayName: String,
    private val firestoreRepo: FirestoreWorkspaceRepository,
    private val marketRepository: MarketRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val marketRuntime = MutableStateFlow(MarketRuntimeState())
    private val interactionState = MutableStateFlow(InteractionState())

    private fun <T> Flow<T>.asSafeResultFlow(label: String): Flow<Result<T>> =
        map<T, Result<T>> { Result.success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing $label", rootError)
                emit(Result.failure(rootError))
            }

    private val profileFlow: Flow<Result<UserProfileDoc?>> =
        firestoreRepo.observeProfile(currentUserId).asSafeResultFlow("profile")

    private val tradesFlow: Flow<Result<List<TradeRecordDoc>>> =
        firestoreRepo.observeTrades(currentUserId).asSafeResultFlow("trades")

    private val postsFlow: Flow<Result<List<AnalysisPost>>> =
        firestoreRepo.observeUserPosts(currentUserId).asSafeResultFlow("analysis_posts")

    val uiState: StateFlow<HellTradeUiState> = combine(
        marketRuntime,
        profileFlow,
        tradesFlow,
        postsFlow,
        interactionState
    ) { market, profileRes, tradesRes, postsRes, interaction ->
        val profileDoc = profileRes.getOrNull()
        val prefs = if (profileDoc != null) {
            WorkspacePreferences(
                favoriteAssetIds = profileDoc.favoriteAssetIds.toSet(),
                bookmarkedPostIds = profileDoc.bookmarkedPostIds.toSet(),
                completedLessonIds = profileDoc.completedLessonIds.toSet(),
                heroTitle = profileDoc.heroTitle,
                heroSubtitle = profileDoc.heroSubtitle,
                darkMode = profileDoc.darkMode,
                localTraderName = profileDoc.displayName.ifBlank { initialDisplayName },
                localWorkspaceRole = profileDoc.bio
            )
        } else {
            WorkspacePreferences(localTraderName = initialDisplayName.ifBlank { "Trader" })
        }

        val trades = tradesRes.getOrElse { emptyList() }
        val userPosts = postsRes.getOrElse { emptyList() }
        val combinedPosts = userPosts + EditorialCatalog.initialPosts

        val streamError = profileRes.exceptionOrNull()?.localizedMessage
            ?: tradesRes.exceptionOrNull()?.localizedMessage
            ?: postsRes.exceptionOrNull()?.localizedMessage

        val stats = computeJournalStats(trades)
        val comparison = computeFavoriteComparison(prefs.favoriteAssetIds, market.liveQuotes)
        val scenario = buildCitrineAssetScenario(
            market.selectedAsset,
            market.liveQuotes[market.selectedAsset.id]
        )

        HellTradeUiState(
            currentUserEmail = currentUserEmail,
            selectedAsset = market.selectedAsset,
            chartInterval = market.chartInterval,
            liveQuotes = market.liveQuotes,
            isRefreshingQuotes = market.isRefreshingQuotes,
            lastUpdatedText = market.lastUpdatedText,
            preferences = prefs,
            trades = trades,
            journalStats = stats,
            favoriteComparison = comparison,
            activeScenario = scenario,
            analysisPosts = combinedPosts,
            userPostIds = userPosts.map { it.id }.toSet(),
            citrineMessages = interaction.citrineMessages,
            isCitrineResponding = interaction.isCitrineResponding,
            calculator = interaction.calculator,
            cloudErrorMessage = streamError,
            snackbarMessage = interaction.snackbarMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HellTradeUiState(
            currentUserEmail = currentUserEmail,
            preferences = WorkspacePreferences(localTraderName = initialDisplayName.ifBlank { "Trader" })
        )
    )

    init {
        viewModelScope.launch {
            val initResult = firestoreRepo.ensureProfileInitialized(initialDisplayName)
            if (initResult.isFailure) {
                showMessage("Aviso: não foi possível sincronizar o perfil inicial no Firestore.")
            }
        }
        viewModelScope.launch {
            while (true) {
                refreshQuotesInternal()
                delay(60_000L)
            }
        }
    }

    fun refreshQuotes() {
        viewModelScope.launch {
            refreshQuotesInternal()
            showMessage("Cotações atualizadas")
        }
    }

    private suspend fun refreshQuotesInternal() {
        marketRuntime.value = marketRuntime.value.copy(isRefreshingQuotes = true)
        val quotes = marketRepository.fetchLiveQuotes()
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val updatedQuotes = quotes.ifEmpty { marketRuntime.value.liveQuotes }
        marketRuntime.value = marketRuntime.value.copy(
            liveQuotes = updatedQuotes,
            isRefreshingQuotes = false,
            lastUpdatedText = if (quotes.isNotEmpty()) timeFormat.format(Date()) else "Sem conexão"
        )
    }

    fun selectAsset(asset: MarketAsset) {
        marketRuntime.value = marketRuntime.value.copy(selectedAsset = asset)
    }

    fun selectChartInterval(interval: String) {
        marketRuntime.value = marketRuntime.value.copy(chartInterval = interval)
    }

    fun toggleFavorite(assetId: String) {
        viewModelScope.launch {
            val current = uiState.value.preferences.favoriteAssetIds
            val isCurrentlyFav = assetId in current
            val updated = if (isCurrentlyFav) current - assetId else current + assetId
            if (updated.size > 30) {
                showMessage("Limite máximo de 30 ativos favoritos atingido.")
                return@launch
            }
            val result = firestoreRepo.updateProfileFields(
                mapOf("favoriteAssetIds" to updated.toList())
            )
            if (result.isSuccess) {
                showMessage(
                    if (isCurrentlyFav) "Removido dos ativos favoritos" else "Adicionado aos ativos favoritos"
                )
            } else {
                showMessage("Falha ao atualizar favoritos na nuvem.")
            }
        }
    }

    fun toggleBookmark(postId: String) {
        viewModelScope.launch {
            val current = uiState.value.preferences.bookmarkedPostIds
            val updated = if (postId in current) current - postId else current + postId
            if (updated.size > 100) {
                showMessage("Limite máximo de 100 análises salvas atingido.")
                return@launch
            }
            val result = firestoreRepo.updateProfileFields(
                mapOf("bookmarkedPostIds" to updated.toList())
            )
            if (result.isSuccess) {
                showMessage("Análise salva atualizada")
            } else {
                showMessage("Falha ao salvar análise no Firestore.")
            }
        }
    }

    fun toggleLessonComplete(lessonId: String) {
        viewModelScope.launch {
            val current = uiState.value.preferences.completedLessonIds
            val updated = if (lessonId in current) current - lessonId else current + lessonId
            val result = firestoreRepo.updateProfileFields(
                mapOf("completedLessonIds" to updated.toList())
            )
            if (result.isSuccess) {
                showMessage("Progresso da aula sincronizado")
            } else {
                showMessage("Falha ao atualizar progresso na nuvem.")
            }
        }
    }

    fun addTrade(
        date: String,
        entryTime: String,
        asset: String,
        direction: String,
        riskReward: String,
        pnlText: String,
        notes: String
    ): Boolean {
        val pnl = pnlText.replace(",", ".").toDoubleOrNull()
        if (pnl == null) {
            showMessage("Informe um valor numérico válido para o PnL.")
            return false
        }
        viewModelScope.launch {
            val result = firestoreRepo.addTrade(
                date = date,
                entryTime = entryTime,
                asset = asset,
                direction = direction,
                riskReward = riskReward,
                pnl = pnl,
                notes = notes
            )
            if (result.isSuccess) {
                showMessage("Operação salva na nuvem.")
            } else {
                showMessage("Erro ao salvar operação: ${result.exceptionOrNull()?.localizedMessage ?: "tente novamente"}")
            }
        }
        return true
    }

    fun deleteTrade(id: String) {
        viewModelScope.launch {
            val result = firestoreRepo.deleteTrade(id)
            if (result.isSuccess) {
                showMessage("Operação removida do diário.")
            } else {
                showMessage("Falha ao remover operação.")
            }
        }
    }

    fun updateCalculator(
        balance: String = uiState.value.calculator.balance,
        riskPct: String = uiState.value.calculator.riskPct,
        stopPips: String = uiState.value.calculator.stopPips,
        pipValuePerLot: String = uiState.value.calculator.pipValuePerLot
    ) {
        interactionState.value = interactionState.value.copy(
            calculator = CalculatorState(
                balance = balance,
                riskPct = riskPct,
                stopPips = stopPips,
                pipValuePerLot = pipValuePerLot
            )
        )
    }

    fun sendCitrineMessage(prompt: String, pageLabel: String) {
        val clean = prompt.trim()
        if (clean.isEmpty() || interactionState.value.isCitrineResponding) return

        val now = System.currentTimeMillis()
        val userMsg = AiChatMessage(
            id = "u-$now",
            isUser = true,
            text = clean
        )
        val assistantId = "a-$now"
        val streamingMsg = AiChatMessage(
            id = assistantId,
            isUser = false,
            text = "Consultando Citrine IA..."
        )
        val historySnapshot = interactionState.value.citrineMessages

        interactionState.value = interactionState.value.copy(
            citrineMessages = historySnapshot + userMsg + streamingMsg,
            isCitrineResponding = true
        )

        viewModelScope.launch {
            val asset = marketRuntime.value.selectedAsset
            val quote = marketRuntime.value.liveQuotes[asset.id]
            try {
                aiRepository.askCitrineStream(
                    prompt = clean,
                    history = historySnapshot,
                    asset = asset,
                    quote = quote,
                    pageLabel = pageLabel
                ).collect { accumulatedReply ->
                    replaceMessage(assistantId, accumulatedReply, isError = false)
                }
                interactionState.value = interactionState.value.copy(isCitrineResponding = false)
            } catch (e: TimeoutCancellationException) {
                Log.w(TAG, "Citrine AI timed out", e)
                val msg = "A Citrine IA demorou mais do que o esperado. Tente novamente em instantes."
                replaceMessage(assistantId, msg, isError = true)
                interactionState.value = interactionState.value.copy(
                    isCitrineResponding = false,
                    snackbarMessage = msg
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Citrine AI request failed", e)
                val raw = e.localizedMessage.orEmpty()
                val friendly = when {
                    "app check" in raw.lowercase() ->
                        "Falha de verificação App Check. Verifique a conexão e tente novamente."
                    "quota" in raw.lowercase() || "429" in raw ->
                        "Limite temporário de requisições da Citrine IA atingido. Aguarde alguns instantes."
                    else ->
                        "Não foi possível consultar a Citrine IA: ${raw.ifBlank { "erro de conexão" }}"
                }
                replaceMessage(assistantId, friendly, isError = true)
                interactionState.value = interactionState.value.copy(
                    isCitrineResponding = false,
                    snackbarMessage = friendly
                )
            }
        }
    }

    private fun replaceMessage(messageId: String, newText: String, isError: Boolean) {
        val updated = interactionState.value.citrineMessages.map { msg ->
            if (msg.id == messageId) msg.copy(text = newText, isError = isError) else msg
        }
        interactionState.value = interactionState.value.copy(citrineMessages = updated)
    }

    fun updateHeroCopy(title: String, subtitle: String) {
        val safeTitle = title.trim().take(140)
        val safeSubtitle = subtitle.trim().take(300)
        if (safeTitle.isBlank() || safeSubtitle.isBlank()) {
            showMessage("Preencha título e subtítulo.")
            return
        }
        viewModelScope.launch {
            val result = firestoreRepo.updateProfileFields(
                mapOf(
                    "heroTitle" to safeTitle,
                    "heroSubtitle" to safeSubtitle
                )
            )
            if (result.isSuccess) {
                showMessage("Textos principais sincronizados.")
            } else {
                showMessage("Falha ao atualizar textos na nuvem.")
            }
        }
    }

    fun publishAnalysisPost(title: String, asset: String, timeframe: String, content: String): Boolean {
        if (title.isBlank() || content.isBlank()) {
            showMessage("Preencha título e conteúdo da análise.")
            return false
        }
        viewModelScope.launch {
            val result = firestoreRepo.publishPost(
                title = title,
                asset = asset,
                timeframe = timeframe,
                author = uiState.value.preferences.localTraderName,
                content = content
            )
            if (result.isSuccess) {
                showMessage("Nova análise publicada no Firestore.")
            } else {
                showMessage("Erro ao publicar análise na nuvem.")
            }
        }
        return true
    }

    fun deleteAnalysisPost(id: String) {
        viewModelScope.launch {
            val result = firestoreRepo.deletePost(id)
            if (result.isSuccess) {
                showMessage("Análise removida.")
            } else {
                showMessage("Falha ao remover análise.")
            }
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            val result = firestoreRepo.updateProfileFields(mapOf("darkMode" to enabled))
            if (result.isFailure) {
                showMessage("Falha ao salvar preferência de tema.")
            }
        }
    }

    fun updateLocalProfile(name: String, role: String) {
        val safeName = name.trim().take(60)
        val safeBio = role.trim().take(240)
        if (safeName.isBlank()) {
            showMessage("Informe um nome válido para o perfil.")
            return
        }
        viewModelScope.launch {
            val result = firestoreRepo.updateProfileFields(
                mapOf(
                    "displayName" to safeName,
                    "bio" to safeBio
                )
            )
            if (result.isSuccess) {
                showMessage("Perfil sincronizado no Firestore.")
            } else {
                showMessage("Falha ao salvar perfil na nuvem.")
            }
        }
    }

    fun consumeSnackbar() {
        interactionState.value = interactionState.value.copy(snackbarMessage = null)
    }

    private fun showMessage(msg: String) {
        interactionState.value = interactionState.value.copy(snackbarMessage = msg)
    }

    private fun computeJournalStats(trades: List<TradeRecordDoc>): JournalStats {
        val total = trades.size
        if (total == 0) return JournalStats()

        val wins = trades.filter { it.pnl > 0.0 }
        val losses = trades.filter { it.pnl < 0.0 }
        val grossProfit = wins.sumOf { it.pnl }
        val grossLoss = abs(losses.sumOf { it.pnl })
        val net = trades.sumOf { it.pnl }
        val winRate = (wins.size.toDouble() / total.toDouble()) * 100.0
        val pfText = when {
            grossLoss > 0.0 -> String.format(Locale.US, "%.2f", grossProfit / grossLoss)
            grossProfit > 0.0 -> "∞"
            else -> "0.00"
        }

        var running = 0.0
        val equity = trades
            .sortedWith(compareBy<TradeRecordDoc> { it.date }.thenBy { it.entryTime }.thenBy { it.id })
            .map { trade ->
                running += trade.pnl
                running
            }

        return JournalStats(
            totalTrades = total,
            netPnl = net,
            winRatePct = winRate,
            profitFactorText = pfText,
            equityPoints = equity
        )
    }

    private fun computeFavoriteComparison(
        favoriteIds: Set<String>,
        quotes: Map<String, LiveQuote>
    ): FavoriteComparison {
        val favorites = MarketCatalog.assets.filter { it.id in favoriteIds }
        val mostMovedAsset = favorites.maxByOrNull { asset ->
            abs(quotes[asset.id]?.changePct ?: 0.0)
        }
        val mostMoved = mostMovedAsset?.let { it to quotes[it.id] }

        val mostSideways = favorites.firstOrNull { asset ->
            val r = asset.regime.lowercase()
            "lateral" in r || "consolida" in r || "faixa" in r
        } ?: favorites.lastOrNull()

        return FavoriteComparison(
            favorites = favorites,
            mostMoved = mostMoved,
            mostSideways = mostSideways
        )
    }
}
