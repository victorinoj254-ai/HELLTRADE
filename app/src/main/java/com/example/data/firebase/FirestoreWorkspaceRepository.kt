package com.example.data.firebase

import com.example.model.AnalysisPost
import com.example.model.MarketCatalog
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FirestoreWorkspaceRepository(
    private val db: FirebaseFirestore
) {
    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Usuário deve estar autenticado com Google antes de acessar o Firestore.")
    }

    private fun profileDocRef(uid: String) =
        db.collection("users").document(uid).collection("profile").document("main")

    private fun tradesColRef(uid: String) =
        db.collection("users").document(uid).collection("trades")

    private fun postsColRef(uid: String) =
        db.collection("users").document(uid).collection("analysis_posts")

    suspend fun ensureProfileInitialized(defaultDisplayName: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Não autenticado"))
        val docRef = profileDocRef(uid)
        return try {
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = defaultDisplayName.trim().ifBlank { "Trader" }.take(60)
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "bio" to "Focado em estrutura de mercado, liquidez e execução disciplinada.",
                    "darkMode" to true,
                    "heroTitle" to "Entenda o mercado. Execute com disciplina.",
                    "heroSubtitle" to "Mercados, ativos favoritos, prévia da Citrine IA, análises e diário numa única plataforma.",
                    "favoriteAssetIds" to MarketCatalog.defaultFavoriteIds.toList(),
                    "bookmarkedPostIds" to emptyList<String>(),
                    "completedLessonIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeProfile(uid: String): Flow<UserProfileDoc?> = flow {
        val docRef = profileDocRef(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeTrades(uid: String): Flow<List<TradeRecordDoc>> = flow {
        val colRef = tradesColRef(uid)
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TradeRecordDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareByDescending<TradeRecordDoc> { it.date }.thenByDescending { it.entryTime })
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeUserPosts(uid: String): Flow<List<AnalysisPost>> = flow {
        val colRef = postsColRef(uid)
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserAnalysisPostDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .sortedByDescending { it.date }
                        .map { it.toDomain() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/profile/main"
        return try {
            val uid = requireUserId()
            ensureProfileInitialized(auth.currentUser?.displayName ?: "Trader")
            val docRef = profileDocRef(uid)
            docPath = docRef.path
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addTrade(
        date: String,
        entryTime: String,
        asset: String,
        direction: String,
        riskReward: String,
        pnl: Double,
        notes: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trades"
        return try {
            val uid = requireUserId()
            val safeDate = date.trim().take(20)
            val safeTime = entryTime.trim().take(12)
            val safeAsset = asset.trim().take(20)
            val safeDirection = if (direction == "Sell") "Sell" else "Buy"
            val safeRr = riskReward.trim().ifBlank { "1:2" }.take(20)
            val safeNotes = notes.trim().take(1000)

            require(safeDate.length >= 4) { "Data inválida" }
            require(safeTime.length >= 2) { "Horário inválido" }
            require(safeAsset.length >= 2) { "Ativo inválido" }

            val docRef = tradesColRef(uid).document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "date" to safeDate,
                "entryTime" to safeTime,
                "asset" to safeAsset,
                "direction" to safeDirection,
                "riskReward" to safeRr,
                "pnl" to pnl,
                "notes" to safeNotes,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTrade(tradeId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trades/$tradeId"
        return try {
            val uid = requireUserId()
            require(tradeId.isNotBlank()) { "ID da operação inválido" }
            val docRef = tradesColRef(uid).document(tradeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun publishPost(
        title: String,
        asset: String,
        timeframe: String,
        author: String,
        content: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/analysis_posts"
        return try {
            val uid = requireUserId()
            val safeTitle = title.trim().take(160)
            val safeAsset = asset.trim().ifBlank { "EUR/USD" }.take(30)
            val safeTimeframe = timeframe.trim().ifBlank { "H4 / M15" }.take(30)
            val safeAuthor = author.trim().ifBlank { "HELL TRADE" }.take(60)
            val safeContent = content.trim().take(8000)

            require(safeTitle.isNotEmpty() && safeContent.isNotEmpty()) {
                "Título e conteúdo são obrigatórios."
            }

            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val docRef = postsColRef(uid).document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "subtitle" to "Cenário estrutural de estudo para $safeAsset".take(240),
                "category" to "SMC",
                "asset" to safeAsset,
                "timeframe" to safeTimeframe,
                "author" to safeAuthor,
                "date" to today,
                "tags" to listOf(safeAsset, "Estrutura", "Análise"),
                "content" to safeContent,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/analysis_posts/$postId"
        return try {
            val uid = requireUserId()
            require(postId.isNotBlank()) { "ID da análise inválido" }
            val docRef = postsColRef(uid).document(postId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
