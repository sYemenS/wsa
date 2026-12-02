package com.example.domain.model

enum class Gender(val code: String) {
    MALE("MALE"),
    FEMALE("FEMALE");

    companion object {
        fun fromCode(code: String): Gender =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: MALE
    }
}

enum class PreferredGender(val code: String) {
    MALE("MALE"),
    FEMALE("FEMALE"),
    ALL("ALL");

    companion object {
        fun fromCode(code: String): PreferredGender =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ALL
    }
}

enum class ReportReason(val code: String) {
    INAPPROPRIATE_PHOTOS("INAPPROPRIATE_PHOTOS"),
    INAPPROPRIATE_BEHAVIOR("INAPPROPRIATE_BEHAVIOR"),
    FAKE_PROFILE("FAKE_PROFILE")
}

data class SearchPreferences(
    val minAge: Int = 18,
    val maxAge: Int = 45,
    val preferredGender: PreferredGender = PreferredGender.ALL,
    val maxDistanceKm: Int = 100
)

data class UserProfile(
    val id: String,
    val email: String = "",
    val name: String,
    val age: Int,
    val gender: Gender,
    val bio: String,
    val city: String,
    val distanceKm: Int = 5,
    val photos: List<String>,
    val preferences: SearchPreferences = SearchPreferences(),
    val isCurrentUser: Boolean = false,
    val isOnline: Boolean = false,
    val hasLikedCurrentUser: Boolean = false
) {
    val primaryPhoto: String
        get() = photos.firstOrNull().orEmpty()
}

data class MatchedUser(
    val matchId: String,
    val user: UserProfile,
    val matchedAt: Long,
    val hasStartedChat: Boolean
)

data class Conversation(
    val id: String,
    val partner: UserProfile,
    val lastMessageText: String,
    val lastMessageIsImage: Boolean,
    val lastMessageTimestamp: Long,
    val unreadCount: Int
)

data class ChatMessage(
    val id: String,
    val conversationId: String,
    val senderId: String,
    val text: String,
    val imageUri: String? = null,
    val timestamp: Long,
    val isFromCurrentUser: Boolean
)

data class SwipeResult(
    val isMatch: Boolean,
    val matchedUser: UserProfile? = null,
    val conversationId: String? = null
)

sealed interface AuthSessionState {
    data object Loading : AuthSessionState
    data object Unauthenticated : AuthSessionState
    data class Authenticated(val user: UserProfile) : AuthSessionState
}
