package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.Gender
import com.example.domain.model.PreferredGender
import com.example.domain.model.SearchPreferences
import com.example.domain.model.UserProfile

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String = "",
    val passwordHash: String = "",
    val name: String,
    val age: Int,
    val gender: String,
    val bio: String,
    val city: String,
    val distanceKm: Int = 5,
    val photosSerialized: String,
    val prefMinAge: Int = 18,
    val prefMaxAge: Int = 45,
    val prefGender: String = PreferredGender.ALL.code,
    val prefMaxDistanceKm: Int = 100,
    val isCurrentUser: Boolean = false,
    val isLoggedIn: Boolean = false,
    val isOnline: Boolean = false,
    val hasLikedCurrentUser: Boolean = false
) {
    fun toDomain(): UserProfile {
        val photos = photosSerialized
            .split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return UserProfile(
            id = id,
            email = email,
            name = name,
            age = age,
            gender = Gender.fromCode(gender),
            bio = bio,
            city = city,
            distanceKm = distanceKm,
            photos = photos,
            preferences = SearchPreferences(
                minAge = prefMinAge,
                maxAge = prefMaxAge,
                preferredGender = PreferredGender.fromCode(prefGender),
                maxDistanceKm = prefMaxDistanceKm
            ),
            isCurrentUser = isCurrentUser,
            isOnline = isOnline,
            hasLikedCurrentUser = hasLikedCurrentUser
        )
    }

    companion object {
        fun serializePhotos(photos: List<String>): String =
            photos.map { it.trim() }.filter { it.isNotEmpty() }.joinToString("|")
    }
}

@Entity(tableName = "swipes")
data class SwipeEntity(
    @PrimaryKey val targetUserId: String,
    val liked: Boolean,
    val swipedAt: Long
)

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey val id: String,
    val partnerId: String,
    val matchedAt: Long,
    val hasStartedChat: Boolean
)

@Entity(tableName = "conversations")
data class ConversationEntity(
    @PrimaryKey val id: String,
    val partnerId: String,
    val lastMessageText: String,
    val lastMessageIsImage: Boolean,
    val lastMessageTimestamp: Long,
    val unreadCount: Int
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val senderId: String,
    val text: String,
    val imageUri: String? = null,
    val timestamp: Long
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey val id: String,
    val targetUserId: String,
    val reason: String,
    val createdAt: Long
)
