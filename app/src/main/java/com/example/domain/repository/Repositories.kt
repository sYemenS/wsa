package com.example.domain.repository

import android.net.Uri
import com.example.domain.model.AuthSessionState
import com.example.domain.model.ChatMessage
import com.example.domain.model.Conversation
import com.example.domain.model.Gender
import com.example.domain.model.MatchedUser
import com.example.domain.model.ReportReason
import com.example.domain.model.SearchPreferences
import com.example.domain.model.SwipeResult
import com.example.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

/**
 * Clean repository abstractions decouple the UI and ViewModels from local Room storage,
 * enabling seamless future migration to remote backends without touching presentation layers.
 */
interface AuthRepository {
    fun observeSession(): Flow<AuthSessionState>
    suspend fun getCurrentUser(): UserProfile?
    suspend fun signInWithEmail(email: String, password: String): Result<UserProfile>
    suspend fun quickDemoSignIn(): Result<UserProfile>
    suspend fun registerUser(
        email: String,
        password: String,
        name: String,
        age: Int,
        gender: Gender,
        bio: String,
        city: String,
        photos: List<String>,
        preferences: SearchPreferences
    ): Result<UserProfile>
    suspend fun signOut()
    suspend fun deleteAccount()
}

interface CardsRepository {
    fun observeDiscoveryDeck(): Flow<List<UserProfile>>
    suspend fun swipeUser(targetUserId: String, liked: Boolean): SwipeResult
    suspend fun resetDiscoveryDeck()
}

interface PairsRepository {
    fun observePairs(): Flow<List<MatchedUser>>
    suspend fun startConversationWithPair(partnerId: String): String
    suspend fun unmatchUser(partnerId: String)
}

interface ConversationsRepository {
    fun observeConversations(): Flow<List<Conversation>>
    fun observeTotalUnreadCount(): Flow<Int>
    suspend fun deleteConversation(conversationId: String)
}

interface ChatRepository {
    fun observeConversation(conversationId: String): Flow<Conversation?>
    fun observeMessages(conversationId: String): Flow<List<ChatMessage>>
    suspend fun sendTextMessage(conversationId: String, text: String)
    suspend fun sendImageMessage(conversationId: String, imageUri: String)
    suspend fun markConversationAsRead(conversationId: String)
}

interface ProfileRepository {
    fun observeUser(userId: String): Flow<UserProfile?>
    suspend fun getUser(userId: String): UserProfile?
    suspend fun isMatchedWith(userId: String): Boolean
    suspend fun reportUser(targetUserId: String, reason: ReportReason)
}

interface SettingsRepository {
    fun observeCurrentUser(): Flow<UserProfile?>
    suspend fun updateProfile(
        name: String,
        age: Int,
        gender: Gender,
        bio: String,
        city: String,
        photos: List<String>
    )
    suspend fun addPhoto(photoUri: String): Boolean
    suspend fun removePhoto(photoUri: String): Boolean
    suspend fun updatePreferences(preferences: SearchPreferences)
    suspend fun importPickedPhoto(sourceUri: Uri): String?
}
