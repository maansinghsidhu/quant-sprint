package com.northfield.quantsprint.data.remote

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.quantsprint.BuildConfig
import com.northfield.quantsprint.data.local.FermiTreeDao
import com.northfield.quantsprint.data.local.FermiTreeEntity
import com.northfield.quantsprint.data.local.SprintSessionDao
import com.northfield.quantsprint.data.local.SprintSessionEntity
import com.northfield.quantsprint.data.local.UserPreferencesDataStore
import com.northfield.quantsprint.domain.engine.FermiTree
import com.northfield.quantsprint.domain.model.SprintSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val statusMessage: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
    private val sprintSessionDao: SprintSessionDao,
    private val fermiTreeDao: FermiTreeDao,
    private val preferencesDataStore: UserPreferencesDataStore,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    fun refreshAuthState() {
        val app = FirebaseApp.getApps(context).firstOrNull()
        if (app == null) {
            _state.update {
                it.copy(
                    isFirebaseConfigured = false,
                    signedInEmail = null,
                    signedInUid = null,
                )
            }
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        _state.update {
            it.copy(
                isFirebaseConfigured = true,
                signedInEmail = user?.email ?: user?.displayName,
                signedInUid = user?.uid,
            )
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<Unit> = withContext(Dispatchers.Main) {
        val auth = getTenantAuth()
        if (auth == null) {
            val msg = "Firebase config not bundled in this build; local offline mode active."
            _state.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        val webClientIdRes = activityContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            activityContext.packageName,
        )
        if (webClientIdRes == 0) {
            val msg = "Google OAuth web client ID not provisioned yet; offline workspace active."
            _state.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        return@withContext runCatching {
            val serverClientId = activityContext.getString(webClientIdRes)
            val credentialManager = CredentialManager.create(activityContext)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val result = credentialManager.getCredential(activityContext, request)
            val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val user = authResult.user
            _state.update {
                it.copy(
                    isFirebaseConfigured = true,
                    signedInEmail = user?.email ?: user?.displayName,
                    signedInUid = user?.uid,
                    statusMessage = "Signed in to tenant ${BuildConfig.FIREBASE_TENANT_ID}.",
                )
            }
        }.onFailure { err ->
            _state.update { it.copy(statusMessage = err.localizedMessage ?: "Google sign-in canceled.") }
        }.map { }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
        _state.update {
            it.copy(
                signedInEmail = null,
                signedInUid = null,
                statusMessage = "Signed out of cloud sync.",
            )
        }
    }

    suspend fun syncNow(isPro: Boolean): Result<Int> = withContext(Dispatchers.IO) {
        if (!isPro) {
            val msg = "Multi-device cloud sync requires QuantSprint Pro."
            _state.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        val db = getNamedFirestore()
        if (auth == null || user == null || db == null) {
            val msg = "Sign in with Google first to sync across devices."
            _state.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        _state.update { it.copy(isSyncing = true, statusMessage = "Syncing to ${BuildConfig.FIRESTORE_DATABASE_ID}…") }
        return@withContext runCatching {
            val uid = user.uid
            val now = System.currentTimeMillis()
            val localSessions = sprintSessionDao.getAll()
            val localTrees = fermiTreeDao.getAll()

            val sessionsCol = db.collection("users").document(uid)
                .collection("records").document("drill_sessions").collection("items")
            localSessions.take(50).forEach { entity ->
                val domain = entity.toDomain()
                sessionsCol.document(domain.sessionId)
                    .set(mapOf("payload" to json.encodeToString(domain), "updatedAt" to domain.timestampEpochMs))
                    .await()
            }

            val treesCol = db.collection("users").document(uid)
                .collection("records").document("fermi_trees").collection("items")
            localTrees.take(50).forEach { entity ->
                val domain = entity.toDomain()
                treesCol.document(domain.id)
                    .set(mapOf("payload" to json.encodeToString(domain), "updatedAt" to domain.updatedAtEpochMs))
                    .await()
            }

            val remoteSessionDocs = sessionsCol.get().await()
            val mergedSessions = remoteSessionDocs.documents.mapNotNull { doc ->
                doc.getString("payload")?.let { raw ->
                    runCatching { json.decodeFromString<SprintSummary>(raw) }.getOrNull()
                }
            }.map { SprintSessionEntity.fromDomain(it, syncedAtEpochMs = now) }
            if (mergedSessions.isNotEmpty()) {
                sprintSessionDao.upsertAll(mergedSessions)
            }

            val remoteTreeDocs = treesCol.get().await()
            val mergedTrees = remoteTreeDocs.documents.mapNotNull { doc ->
                doc.getString("payload")?.let { raw ->
                    runCatching { json.decodeFromString<FermiTree>(raw) }.getOrNull()
                }
            }.map { FermiTreeEntity.fromDomain(it, syncedAtEpochMs = now) }
            if (mergedTrees.isNotEmpty()) {
                fermiTreeDao.upsertAll(mergedTrees)
            }

            preferencesDataStore.setLastSyncedEpochMs(now)
            val totalSynced = localSessions.size + localTrees.size
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = "Synced $totalSynced items to ${BuildConfig.FIRESTORE_DATABASE_ID}.",
                )
            }
            totalSynced
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isSyncing = false,
                    statusMessage = "Sync deferred: ${err.localizedMessage ?: "network unavailable"}",
                )
            }
        }
    }

    private fun getTenantAuth(): FirebaseAuth? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun getNamedFirestore(): FirebaseFirestore? {
        val app = FirebaseApp.getApps(context).firstOrNull() ?: return null
        return runCatching {
            FirebaseFirestore.getInstance(app, BuildConfig.FIRESTORE_DATABASE_ID)
        }.getOrNull()
    }
}
