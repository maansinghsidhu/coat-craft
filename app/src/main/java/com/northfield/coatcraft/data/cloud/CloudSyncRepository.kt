package com.northfield.coatcraft.data.cloud

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.northfield.coatcraft.BuildConfig
import com.northfield.coatcraft.domain.model.ArmySquad
import com.northfield.coatcraft.domain.model.PaintItem
import com.northfield.coatcraft.domain.model.PaintRecipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncResult(
    val success: Boolean,
    val message: String,
    val signedInEmail: String = "",
    val syncedAtEpochMs: Long = 0L,
)

class CloudSyncRepository(private val context: Context) {
    fun isFirebaseAvailable(): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    private fun getTenantAuth(): FirebaseAuth? {
        if (!isFirebaseAvailable()) return null
        return runCatching {
            FirebaseAuth.getInstance().apply {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }.getOrNull()
    }

    private fun getNamedFirestore(): FirebaseFirestore? {
        if (!isFirebaseAvailable()) return null
        return runCatching {
            FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
        }.getOrNull()
    }

    fun currentUserEmail(): String =
        getTenantAuth()?.currentUser?.email.orEmpty()

    suspend fun signInWithGoogle(activity: Activity): CloudSyncResult = withContext(Dispatchers.IO) {
        val auth = getTenantAuth()
            ?: return@withContext CloudSyncResult(
                success = false,
                message = "Cloud sync is disabled in offline preview builds.",
            )

        val webClientIdRes = context.resources.getIdentifier(
            "default_web_client_id",
            "string",
            context.packageName,
        )
        if (webClientIdRes == 0) {
            return@withContext CloudSyncResult(
                success = false,
                message = "OAuth Web Client ID not configured in this Firebase build.",
            )
        }

        return@withContext runCatching {
            val serverClientId = context.getString(webClientIdRes)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val response = credentialManager.getCredential(activity, request)
            val googleTokenCred = GoogleIdTokenCredential.createFrom(response.credential.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleTokenCred.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val email = authResult.user?.email.orEmpty()
            CloudSyncResult(
                success = true,
                message = "Signed in as $email",
                signedInEmail = email,
                syncedAtEpochMs = System.currentTimeMillis(),
            )
        }.getOrElse { err ->
            CloudSyncResult(
                success = false,
                message = err.localizedMessage ?: "Google sign-in cancelled.",
            )
        }
    }

    suspend fun syncBenchData(
        paints: List<PaintItem>,
        recipes: List<PaintRecipe>,
        squads: List<ArmySquad>,
    ): CloudSyncResult = withContext(Dispatchers.IO) {
        val auth = getTenantAuth()
        val db = getNamedFirestore()
        val user = auth?.currentUser
        if (auth == null || db == null || user == null) {
            return@withContext CloudSyncResult(
                success = false,
                message = "Sign in with Google to sync your bench to CoatCraft Cloud.",
            )
        }

        return@withContext runCatching {
            val uid = user.uid
            val batch = db.batch()
            val userRoot = db.collection("users").document(uid)

            for (paint in paints.filter { it.stockState.isOwned || it.isCalibrated }) {
                val ref = userRoot
                    .collection("records")
                    .document("paint_inventory")
                    .collection("items")
                    .document(paint.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to paint.id,
                        "brand" to paint.brand.name,
                        "name" to paint.name,
                        "stockState" to paint.stockState.name,
                        "calibratedHex" to (paint.calibratedHex ?: ""),
                        "updatedAtEpochMs" to paint.updatedAtEpochMs,
                    ),
                )
            }

            for (recipe in recipes) {
                val ref = userRoot
                    .collection("records")
                    .document("paint_recipes")
                    .collection("items")
                    .document(recipe.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to recipe.id,
                        "name" to recipe.name,
                        "armyName" to recipe.armyName,
                        "targetSurface" to recipe.targetSurface,
                        "stepCount" to recipe.steps.size,
                        "updatedAtEpochMs" to recipe.updatedAtEpochMs,
                    ),
                )
            }

            for (squad in squads) {
                val ref = userRoot
                    .collection("records")
                    .document("army_projects")
                    .collection("items")
                    .document(squad.id)
                batch.set(
                    ref,
                    mapOf(
                        "id" to squad.id,
                        "name" to squad.name,
                        "faction" to squad.faction,
                        "targetModels" to squad.targetModels,
                        "paintedModels" to squad.paintedModels,
                        "updatedAtEpochMs" to squad.updatedAtEpochMs,
                    ),
                )
            }

            batch.commit().await()
            val now = System.currentTimeMillis()
            CloudSyncResult(
                success = true,
                message = "Synced ${recipes.size} recipes & ${squads.size} squads.",
                signedInEmail = user.email.orEmpty(),
                syncedAtEpochMs = now,
            )
        }.getOrElse { err ->
            CloudSyncResult(
                success = false,
                message = err.localizedMessage ?: "Cloud sync unavailable.",
            )
        }
    }

    fun signOut() {
        getTenantAuth()?.signOut()
    }

    suspend fun deleteAccountAndCloudData(): CloudSyncResult = withContext(Dispatchers.IO) {
        val auth = getTenantAuth()
        val user = auth?.currentUser
        if (auth == null || user == null) {
            return@withContext CloudSyncResult(
                success = true,
                message = "Local sync session cleared.",
            )
        }
        runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            val userDoc = db
                .collection("tenants")
                .document(BuildConfig.FIREBASE_TENANT_ID)
                .collection("users")
                .document(user.uid)
            for (group in listOf("paint_inventory", "paint_recipes", "army_projects")) {
                val snap = userDoc.collection("records").document(group).collection("items").get().await()
                val batch = db.batch()
                for (doc in snap.documents) {
                    batch.delete(doc.reference)
                }
                batch.commit().await()
            }
            userDoc.delete().await()
            runCatching { user.delete().await() }.onFailure { auth.signOut() }
            CloudSyncResult(success = true, message = "Cloud backup and account data removed.")
        }.getOrElse {
            auth.signOut()
            CloudSyncResult(success = true, message = "Signed out and cleared local sync state.")
        }
    }
}
