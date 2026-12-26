package com.example.data

import androidx.annotation.Keep
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.model.AppLanguage
import com.example.model.BrandPresetConfig
import com.example.model.DraftEntry
import com.example.model.MediaKind
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.DocumentSnapshot.ServerTimestampBehavior
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class FirestoreUserProfile(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String? = null,
    val email: String? = null,
    val language: String = "ar",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreBrandPreset(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val userId: String = "",
    val labelAr: String = "",
    val labelEn: String = "",
    val handle: String = "",
    val whatsappNumber: String = "",
    val defaultHashtags: String = "",
    val toneHintAr: String = "",
    val toneHintEn: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestorePublishDraft(
    @com.google.firebase.firestore.DocumentId val id: String = "",
    val userId: String = "",
    val presetId: String = "",
    val masterCaption: String = "",
    val selectedPlatformIds: List<String> = emptyList(),
    val donePlatformIds: List<String> = emptyList(),
    val tailoredCaptions: Map<String, String> = emptyMap(),
    val publishedLog: Boolean = false,
    val mediaFileName: String? = null,
    val mediaKind: String? = null,
    val mediaSizeBytes: Long? = null,
    val mediaDurationMs: Long? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

class FirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeUserLanguage(userId: String): Flow<AppLanguage?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) return@map null
                    val profile = snapshot.toObject(
                        FirestoreUserProfile::class.java,
                        ServerTimestampBehavior.ESTIMATE,
                    )
                    profile?.language?.let(AppLanguage::fromCode)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    fun observePresets(userId: String): Flow<List<BrandPresetConfig>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/presets"
        emitAll(
            db.collection("users").document(uid).collection("presets")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreBrandPreset::class.java,
                        ServerTimestampBehavior.ESTIMATE,
                    ).map { doc ->
                        BrandPresetConfig(
                            id = doc.id,
                            labelAr = doc.labelAr,
                            labelEn = doc.labelEn,
                            handle = doc.handle,
                            whatsappNumber = doc.whatsappNumber,
                            defaultHashtags = doc.defaultHashtags,
                            toneHintAr = doc.toneHintAr,
                            toneHintEn = doc.toneHintEn,
                        )
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    fun observeDrafts(userId: String): Flow<List<DraftEntry>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "users/$uid/drafts"
        emitAll(
            db.collection("users").document(uid).collection("drafts")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull(::documentToDraftEntry)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    private fun documentToDraftEntry(doc: DocumentSnapshot): DraftEntry? {
        val data = doc.data ?: return null
        val updatedTs = doc.getTimestamp("updatedAt", ServerTimestampBehavior.ESTIMATE)
            ?: doc.getTimestamp("createdAt", ServerTimestampBehavior.ESTIMATE)
        val kindStr = data["mediaKind"] as? String
        val mediaKind = kindStr?.let { raw ->
            MediaKind.entries.firstOrNull { it.name == raw }
        }
        val selectedList = (data["selectedPlatformIds"] as? List<*>)
            ?.mapNotNull { it as? String }
            ?.toSet()
            ?: emptySet()
        val doneList = (data["donePlatformIds"] as? List<*>)
            ?.mapNotNull { it as? String }
            ?.toSet()
            ?: emptySet()
        val tailored = (data["tailoredCaptions"] as? Map<*, *>)
            ?.entries
            ?.mapNotNull { (k, v) ->
                val key = k as? String
                val value = v as? String
                if (key != null && value != null) key to value else null
            }
            ?.toMap()
            ?: emptyMap()

        return DraftEntry(
            id = doc.id,
            timestampMs = updatedTs?.toDate()?.time ?: System.currentTimeMillis(),
            presetId = (data["presetId"] as? String).orEmpty(),
            masterCaption = (data["masterCaption"] as? String).orEmpty(),
            selectedPlatformIds = selectedList,
            tailoredCaptions = tailored,
            donePlatformIds = doneList,
            mediaFileName = data["mediaFileName"] as? String,
            mediaKind = mediaKind,
            mediaSizeBytes = (data["mediaSizeBytes"] as? Number)?.toLong(),
            mediaDurationMs = (data["mediaDurationMs"] as? Number)?.toLong(),
            cachedMediaPath = null,
            mediaMimeType = null,
            isPublishedLog = data["publishedLog"] as? Boolean ?: false,
        )
    }

    suspend fun ensureUserProfile(
        userId: String,
        displayName: String?,
        email: String?,
        defaultLanguage: AppLanguage,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("language", defaultLanguage.code)
                    displayName?.take(100)?.takeIf { it.isNotBlank() }?.let { put("displayName", it) }
                    email?.take(200)?.takeIf { it.isNotBlank() }?.let { put("email", it) }
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            } else {
                val updatePayload = buildMap<String, Any> {
                    displayName?.take(100)?.takeIf { it.isNotBlank() }?.let { put("displayName", it) }
                    email?.take(200)?.takeIf { it.isNotBlank() }?.let { put("email", it) }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveUserLanguage(userId: String, language: AppLanguage): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "language" to language.code,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "language" to language.code,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun savePresets(userId: String, presets: List<BrandPresetConfig>): Result<Unit> {
        var currentPath = "users/$userId/presets"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            presets.forEach { preset ->
                require(preset.id.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) {
                    "Invalid preset ID: ${preset.id}"
                }
                val docRef = db.collection("users").document(uid)
                    .collection("presets").document(preset.id)
                currentPath = docRef.path
                val existing = docRef.get().await()
                if (!existing.exists()) {
                    docRef.set(
                        mapOf(
                            "userId" to uid,
                            "labelAr" to preset.labelAr.take(60).ifBlank { preset.id },
                            "labelEn" to preset.labelEn.take(60).ifBlank { preset.id },
                            "handle" to preset.handle.take(60),
                            "whatsappNumber" to preset.whatsappNumber.take(40),
                            "defaultHashtags" to preset.defaultHashtags.take(400),
                            "toneHintAr" to preset.toneHintAr.take(300),
                            "toneHintEn" to preset.toneHintEn.take(300),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    ).await()
                } else {
                    docRef.update(
                        mapOf(
                            "labelAr" to preset.labelAr.take(60).ifBlank { preset.id },
                            "labelEn" to preset.labelEn.take(60).ifBlank { preset.id },
                            "handle" to preset.handle.take(60),
                            "whatsappNumber" to preset.whatsappNumber.take(40),
                            "defaultHashtags" to preset.defaultHashtags.take(400),
                            "toneHintAr" to preset.toneHintAr.take(300),
                            "toneHintEn" to preset.toneHintEn.take(300),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        ),
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun saveDraft(userId: String, entry: DraftEntry): Result<Unit> {
        val safeDocId = entry.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            .ifBlank { "draft_${System.currentTimeMillis()}" }
        val path = "users/$userId/drafts/$safeDocId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val docRef = db.collection("users").document(uid)
                .collection("drafts").document(safeDocId)

            val boundedTailored = entry.tailoredCaptions.entries
                .take(10)
                .associate { (k, v) -> k.take(40) to v.take(5000) }

            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "presetId" to entry.presetId.take(64).ifBlank { "city_go_hurghada" },
                    "masterCaption" to entry.masterCaption.take(5000),
                    "selectedPlatformIds" to entry.selectedPlatformIds.take(10),
                    "donePlatformIds" to entry.donePlatformIds.take(10),
                    "tailoredCaptions" to boundedTailored,
                    "publishedLog" to entry.isPublishedLog,
                    "mediaFileName" to entry.mediaFileName?.take(255),
                    "mediaKind" to entry.mediaKind?.name,
                    "mediaSizeBytes" to entry.mediaSizeBytes?.coerceAtLeast(0L),
                    "mediaDurationMs" to entry.mediaDurationMs?.coerceAtLeast(0L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val updatePayload = mapOf(
                    "presetId" to entry.presetId.take(64).ifBlank { "city_go_hurghada" },
                    "masterCaption" to entry.masterCaption.take(5000),
                    "selectedPlatformIds" to entry.selectedPlatformIds.take(10),
                    "donePlatformIds" to entry.donePlatformIds.take(10),
                    "tailoredCaptions" to boundedTailored,
                    "publishedLog" to entry.isPublishedLog,
                    "mediaFileName" to entry.mediaFileName?.take(255),
                    "mediaKind" to entry.mediaKind?.name,
                    "mediaSizeBytes" to entry.mediaSizeBytes?.coerceAtLeast(0L),
                    "mediaDurationMs" to entry.mediaDurationMs?.coerceAtLeast(0L),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ).filterValues { it != null }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDraft(userId: String, draftId: String): Result<Unit> {
        val safeDocId = draftId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val path = "users/$userId/drafts/$safeDocId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            db.collection("users").document(uid)
                .collection("drafts").document(safeDocId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
