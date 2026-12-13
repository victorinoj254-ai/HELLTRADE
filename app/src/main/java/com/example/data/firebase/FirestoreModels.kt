package com.example.data.firebase

import androidx.annotation.Keep
import com.example.model.AnalysisPost
import com.example.model.MarketCatalog
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Trader",
    val bio: String = "Focado em estrutura de mercado, liquidez e execução disciplinada.",
    val darkMode: Boolean = true,
    val heroTitle: String = "Entenda o mercado. Execute com disciplina.",
    val heroSubtitle: String = "Mercados, ativos favoritos, prévia da Citrine IA, análises e diário numa única plataforma.",
    val favoriteAssetIds: List<String> = MarketCatalog.defaultFavoriteIds.toList(),
    val bookmarkedPostIds: List<String> = emptyList(),
    val completedLessonIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TradeRecordDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val date: String = "",
    val entryTime: String = "",
    val asset: String = "",
    val direction: String = "Buy",
    val riskReward: String = "1:2",
    val pnl: Double = 0.0,
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserAnalysisPostDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subtitle: String = "",
    val category: String = "SMC",
    val asset: String = "EUR/USD",
    val timeframe: String = "H4 / M15",
    val author: String = "HELL TRADE",
    val date: String = "",
    val tags: List<String> = emptyList(),
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toDomain(): AnalysisPost = AnalysisPost(
        id = id,
        title = title,
        subtitle = subtitle,
        category = category,
        asset = asset,
        timeframe = timeframe,
        author = author,
        date = date,
        tags = tags,
        content = content
    )
}
