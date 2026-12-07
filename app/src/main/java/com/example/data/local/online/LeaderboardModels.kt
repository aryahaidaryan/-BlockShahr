package com.example.data.online

data class OnlinePlayerProfile(
    val uid: String = "",
    val displayName: String = "",
    val avatarIndex: Int = 0,
    val classicBestScore: Int = 0,
    val adventureStars: Int = 0,
    val stagesCompleted: Int = 0,
    val updatedAt: Long = 0L,
)

data class LeaderboardEntry(
    val rank: Int,
    val uid: String,
    val displayName: String,
    val score: Int,
    val avatarIndex: Int = 0,
    val isCurrentUser: Boolean = false,
)

enum class LeaderboardBoard {
    CLASSIC_BEST,
    ADVENTURE_STARS,
}
