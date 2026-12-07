package com.example.data.online

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.tasks.await

/**
 * لایه آنلاین: ثبت‌نام ناشناس + لیدربورد زنده با Firebase.
 * اگر google-services.json نباشد یا Firebase در دسترس نباشد،
 * به صورت graceful آفلاین کار می‌کند و خطا پرتاب نمی‌کند.
 */
class OnlineRepository {

    companion object {
        private const val TAG = "OnlineRepository"
        private const val COL_USERS = "players"
        private const val COL_CLASSIC = "leaderboard_classic"
        private const val COL_ADVENTURE = "leaderboard_adventure"
    }

    private val auth: FirebaseAuth? = try {
        FirebaseAuth.getInstance()
    } catch (t: Throwable) {
        Log.w(TAG, "FirebaseAuth unavailable: ${t.message}")
        null
    }

    private val db: FirebaseFirestore? = try {
        FirebaseFirestore.getInstance()
    } catch (t: Throwable) {
        Log.w(TAG, "Firestore unavailable: ${t.message}")
        null
    }

    val isOnlineAvailable: Boolean get() = auth != null && db != null

    val currentUid: String?
        get() = auth?.currentUser?.uid

    suspend fun ensureSignedIn(): String? {
        val a = auth ?: return null
        a.currentUser?.uid?.let { return it }
        return try {
            val result = a.signInAnonymously().await()
            result.user?.uid
        } catch (t: Throwable) {
            Log.e(TAG, "Anonymous sign-in failed", t)
            null
        }
    }

    suspend fun upsertPlayerProfile(
        displayName: String,
        avatarIndex: Int,
        classicBestScore: Int,
        adventureStars: Int,
        stagesCompleted: Int,
    ): Boolean {
        val uid = ensureSignedIn() ?: return false
        val firestore = db ?: return false
        val payload = hashMapOf(
            "uid" to uid,
            "displayName" to displayName.take(24).ifBlank { "کاشف" },
            "avatarIndex" to avatarIndex,
            "classicBestScore" to classicBestScore,
            "adventureStars" to adventureStars,
            "stagesCompleted" to stagesCompleted,
            "updatedAt" to System.currentTimeMillis(),
        )
        return try {
            firestore.collection(COL_USERS).document(uid)
                .set(payload, SetOptions.merge())
                .await()
            // به‌روزرسانی جداول لیدربورد برای کوئری سریع
            if (classicBestScore > 0) {
                firestore.collection(COL_CLASSIC).document(uid)
                    .set(
                        mapOf(
                            "uid" to uid,
                            "displayName" to payload["displayName"],
                            "avatarIndex" to avatarIndex,
                            "score" to classicBestScore,
                            "updatedAt" to System.currentTimeMillis(),
                        ),
                        SetOptions.merge(),
                    ).await()
            }
            if (adventureStars > 0) {
                firestore.collection(COL_ADVENTURE).document(uid)
                    .set(
                        mapOf(
                            "uid" to uid,
                            "displayName" to payload["displayName"],
                            "avatarIndex" to avatarIndex,
                            "score" to adventureStars,
                            "updatedAt" to System.currentTimeMillis(),
                        ),
                        SetOptions.merge(),
                    ).await()
            }
            true
        } catch (t: Throwable) {
            Log.e(TAG, "upsertPlayerProfile failed", t)
            false
        }
    }

    suspend fun submitClassicScore(displayName: String, avatarIndex: Int, score: Int): Boolean {
        if (score <= 0) return false
        val uid = ensureSignedIn() ?: return false
        val firestore = db ?: return false
        return try {
            val ref = firestore.collection(COL_CLASSIC).document(uid)
            val existing = ref.get().await()
            val prev = existing.getLong("score")?.toInt() ?: 0
            if (score > prev) {
                ref.set(
                    mapOf(
                        "uid" to uid,
                        "displayName" to displayName.take(24).ifBlank { "کاشف" },
                        "avatarIndex" to avatarIndex,
                        "score" to score,
                        "updatedAt" to System.currentTimeMillis(),
                    ),
                    SetOptions.merge(),
                ).await()
            }
            true
        } catch (t: Throwable) {
            Log.e(TAG, "submitClassicScore failed", t)
            false
        }
    }

    fun observeLeaderboard(
        board: LeaderboardBoard,
        limit: Long = 30,
    ): Flow<List<LeaderboardEntry>> {
        val firestore = db
        if (firestore == null) return flowOf(emptyList())
        val collection = when (board) {
            LeaderboardBoard.CLASSIC_BEST -> COL_CLASSIC
            LeaderboardBoard.ADVENTURE_STARS -> COL_ADVENTURE
        }
        return callbackFlow {
            val reg = firestore.collection(collection)
                .orderBy("score", Query.Direction.DESCENDING)
                .limit(limit)
                .addSnapshotListener { snap, err ->
                    if (err != null) {
                        Log.e(TAG, "leaderboard listen error", err)
                        trySend(emptyList())
                        return@addSnapshotListener
                    }
                    val myUid = currentUid
                    val list: List<LeaderboardEntry> = snap?.documents?.mapIndexed { index, doc ->
                        LeaderboardEntry(
                            rank = index + 1,
                            uid = doc.getString("uid") ?: doc.id,
                            displayName = doc.getString("displayName") ?: "بازیکن",
                            score = doc.getLong("score")?.toInt() ?: 0,
                            avatarIndex = doc.getLong("avatarIndex")?.toInt() ?: 0,
                            isCurrentUser = (doc.getString("uid") ?: doc.id) == myUid,
                        )
                    } ?: emptyList<LeaderboardEntry>()
                    trySend(list)
                }
            awaitClose { reg.remove() }
        }
    }
}
