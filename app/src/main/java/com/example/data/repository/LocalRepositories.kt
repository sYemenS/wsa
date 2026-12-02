package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.data.local.AppDatabase
import com.example.data.local.ConversationEntity
import com.example.data.local.DatabaseSeeder
import com.example.data.local.MatchEntity
import com.example.data.local.MessageEntity
import com.example.data.local.ReportEntity
import com.example.data.local.SwipeEntity
import com.example.data.local.UserEntity
import com.example.domain.model.AuthSessionState
import com.example.domain.model.ChatMessage
import com.example.domain.model.Conversation
import com.example.domain.model.Gender
import com.example.domain.model.MatchedUser
import com.example.domain.model.PreferredGender
import com.example.domain.model.ReportReason
import com.example.domain.model.SearchPreferences
import com.example.domain.model.SwipeResult
import com.example.domain.model.UserProfile
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.CardsRepository
import com.example.domain.repository.ChatRepository
import com.example.domain.repository.ConversationsRepository
import com.example.domain.repository.PairsRepository
import com.example.domain.repository.ProfileRepository
import com.example.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class LocalAuthRepository(
    private val db: AppDatabase
) : AuthRepository {

    override fun observeSession(): Flow<AuthSessionState> =
        db.userDao().observeCurrentUser().map { entity ->
            if (entity != null && entity.isLoggedIn) {
                AuthSessionState.Authenticated(entity.toDomain())
            } else {
                AuthSessionState.Unauthenticated
            }
        }

    override suspend fun getCurrentUser(): UserProfile? =
        db.userDao().getCurrentUser()?.takeIf { it.isLoggedIn }?.toDomain()

    override suspend fun signInWithEmail(email: String, password: String): Result<UserProfile> {
        val trimmedEmail = email.trim()
        val existing = db.userDao().getAccountByEmail(trimmedEmail)
        val hashed = DatabaseSeeder.hashPassword(password)
        return if (existing != null && existing.passwordHash == hashed) {
            db.userDao().setCurrentUserLoggedIn(true)
            Result.success(existing.copy(isLoggedIn = true).toDomain())
        } else {
            Result.failure(IllegalArgumentException("INVALID_CREDENTIALS"))
        }
    }

    override suspend fun quickDemoSignIn(): Result<UserProfile> {
        DatabaseSeeder.seedIfNeeded(db)
        var current = db.userDao().getCurrentUser()
        if (current == null) {
            current = DatabaseSeeder.createDemoCurrentUser(loggedIn = true)
            db.userDao().insertUser(current)
            DatabaseSeeder.seedDefaultMatchesAndChats(db)
        } else {
            db.userDao().setCurrentUserLoggedIn(true)
            current = current.copy(isLoggedIn = true)
        }
        return Result.success(current.toDomain())
    }

    override suspend fun registerUser(
        email: String,
        password: String,
        name: String,
        age: Int,
        gender: Gender,
        bio: String,
        city: String,
        photos: List<String>,
        preferences: SearchPreferences
    ): Result<UserProfile> {
        DatabaseSeeder.seedIfNeeded(db)
        val safePhotos = photos.ifEmpty {
            listOf(
                if (gender == Gender.FEMALE) DatabaseSeeder.DRAWABLE_LAYLA
                else DatabaseSeeder.DRAWABLE_OMAR
            )
        }
        val entity = UserEntity(
            id = DatabaseSeeder.CURRENT_USER_ID,
            email = email.trim().ifEmpty { "user_${System.currentTimeMillis()}@wasl.app" },
            passwordHash = DatabaseSeeder.hashPassword(password.ifEmpty { "1234" }),
            name = name.trim(),
            age = age,
            gender = gender.code,
            bio = bio.trim(),
            city = city.trim().ifEmpty { "الرياض" },
            distanceKm = 0,
            photosSerialized = UserEntity.serializePhotos(safePhotos),
            prefMinAge = preferences.minAge,
            prefMaxAge = preferences.maxAge,
            prefGender = preferences.preferredGender.code,
            prefMaxDistanceKm = preferences.maxDistanceKm,
            isCurrentUser = true,
            isLoggedIn = true,
            isOnline = true,
            hasLikedCurrentUser = false
        )
        db.userDao().insertUser(entity)
        return Result.success(entity.toDomain())
    }

    override suspend fun signOut() {
        db.userDao().setCurrentUserLoggedIn(false)
    }

    override suspend fun deleteAccount() {
        db.messageDao().deleteAllMessages()
        db.conversationDao().deleteAllConversations()
        db.matchDao().deleteAllMatches()
        db.swipeDao().deleteAllSwipes()
        db.userDao().deleteCurrentUser()
    }
}

class LocalCardsRepository(
    private val db: AppDatabase
) : CardsRepository {

    override fun observeDiscoveryDeck(): Flow<List<UserProfile>> {
        return combine(
            db.userDao().observeCurrentUser(),
            db.userDao().observeOtherUsers(),
            db.swipeDao().observeAllSwipes(),
            db.matchDao().observeAllMatches()
        ) { currentUser, others, swipes, matches ->
            val swipedIds = swipes.map { it.targetUserId }.toSet()
            val matchedIds = matches.map { it.partnerId }.toSet()
            val prefs = currentUser?.toDomain()?.preferences ?: SearchPreferences()

            others.asSequence()
                .filter { it.id !in swipedIds && it.id !in matchedIds }
                .map { it.toDomain() }
                .filter { candidate ->
                    val genderMatches = when (prefs.preferredGender) {
                        PreferredGender.ALL -> true
                        PreferredGender.MALE -> candidate.gender == Gender.MALE
                        PreferredGender.FEMALE -> candidate.gender == Gender.FEMALE
                    }
                    val ageMatches = candidate.age in prefs.minAge..prefs.maxAge
                    val distanceMatches = candidate.distanceKm <= prefs.maxDistanceKm
                    genderMatches && ageMatches && distanceMatches
                }
                .toList()
        }
    }

    override suspend fun swipeUser(targetUserId: String, liked: Boolean): SwipeResult {
        val now = System.currentTimeMillis()
        db.swipeDao().insertSwipe(
            SwipeEntity(targetUserId = targetUserId, liked = liked, swipedAt = now)
        )
        if (!liked) return SwipeResult(isMatch = false)

        val target = db.userDao().getUserById(targetUserId) ?: return SwipeResult(isMatch = false)
        if (!target.hasLikedCurrentUser) {
            return SwipeResult(isMatch = false)
        }

        val existingMatch = db.matchDao().getMatchByPartnerId(targetUserId)
        if (existingMatch == null) {
            db.matchDao().insertMatch(
                MatchEntity(
                    id = "match_${UUID.randomUUID()}",
                    partnerId = targetUserId,
                    matchedAt = now,
                    hasStartedChat = false
                )
            )
        }
        val existingConv = db.conversationDao().getConversationByPartnerId(targetUserId)
        return SwipeResult(
            isMatch = true,
            matchedUser = target.toDomain(),
            conversationId = existingConv?.id
        )
    }

    override suspend fun resetDiscoveryDeck() {
        db.swipeDao().clearNonMatchedSwipes()
    }
}

class LocalPairsRepository(
    private val db: AppDatabase
) : PairsRepository {

    override fun observePairs(): Flow<List<MatchedUser>> {
        return combine(
            db.matchDao().observeUnstartedMatches(),
            db.userDao().observeOtherUsers()
        ) { matches, users ->
            val usersById = users.associateBy { it.id }
            matches.mapNotNull { match ->
                val user = usersById[match.partnerId]?.toDomain() ?: return@mapNotNull null
                MatchedUser(
                    matchId = match.id,
                    user = user,
                    matchedAt = match.matchedAt,
                    hasStartedChat = match.hasStartedChat
                )
            }
        }
    }

    override suspend fun startConversationWithPair(partnerId: String): String {
        val existing = db.conversationDao().getConversationByPartnerId(partnerId)
        if (existing != null) {
            db.matchDao().setMatchChatStarted(partnerId, true)
            return existing.id
        }
        val newConvId = "conv_${UUID.randomUUID()}"
        val now = System.currentTimeMillis()
        db.conversationDao().insertConversation(
            ConversationEntity(
                id = newConvId,
                partnerId = partnerId,
                lastMessageText = "",
                lastMessageIsImage = false,
                lastMessageTimestamp = now,
                unreadCount = 0
            )
        )
        db.matchDao().setMatchChatStarted(partnerId, true)
        return newConvId
    }

    override suspend fun unmatchUser(partnerId: String) {
        val conv = db.conversationDao().getConversationByPartnerId(partnerId)
        if (conv != null) {
            db.messageDao().deleteMessagesForConversation(conv.id)
            db.conversationDao().deleteConversationById(conv.id)
        }
        db.matchDao().deleteMatchByPartnerId(partnerId)
    }
}

class LocalConversationsRepository(
    private val db: AppDatabase
) : ConversationsRepository {

    override fun observeConversations(): Flow<List<Conversation>> {
        return combine(
            db.conversationDao().observeAllConversations(),
            db.userDao().observeOtherUsers()
        ) { conversations, users ->
            val usersById = users.associateBy { it.id }
            conversations.mapNotNull { conv ->
                val partner = usersById[conv.partnerId]?.toDomain() ?: return@mapNotNull null
                Conversation(
                    id = conv.id,
                    partner = partner,
                    lastMessageText = conv.lastMessageText,
                    lastMessageIsImage = conv.lastMessageIsImage,
                    lastMessageTimestamp = conv.lastMessageTimestamp,
                    unreadCount = conv.unreadCount
                )
            }
        }
    }

    override fun observeTotalUnreadCount(): Flow<Int> =
        db.conversationDao().observeTotalUnreadCount()

    override suspend fun deleteConversation(conversationId: String) {
        val conv = db.conversationDao().getConversationById(conversationId)
        db.messageDao().deleteMessagesForConversation(conversationId)
        db.conversationDao().deleteConversationById(conversationId)
        if (conv != null) {
            db.matchDao().deleteMatchByPartnerId(conv.partnerId)
        }
    }
}

class LocalChatRepository(
    private val db: AppDatabase
) : ChatRepository {

    override fun observeConversation(conversationId: String): Flow<Conversation?> {
        return combine(
            db.conversationDao().observeConversationById(conversationId),
            db.userDao().observeOtherUsers()
        ) { conv, users ->
            if (conv == null) return@combine null
            val partner = users.firstOrNull { it.id == conv.partnerId }?.toDomain()
                ?: return@combine null
            Conversation(
                id = conv.id,
                partner = partner,
                lastMessageText = conv.lastMessageText,
                lastMessageIsImage = conv.lastMessageIsImage,
                lastMessageTimestamp = conv.lastMessageTimestamp,
                unreadCount = conv.unreadCount
            )
        }
    }

    override fun observeMessages(conversationId: String): Flow<List<ChatMessage>> {
        return db.messageDao().observeMessages(conversationId).map { list ->
            list.map { entity ->
                ChatMessage(
                    id = entity.id,
                    conversationId = entity.conversationId,
                    senderId = entity.senderId,
                    text = entity.text,
                    imageUri = entity.imageUri,
                    timestamp = entity.timestamp,
                    isFromCurrentUser = entity.senderId == DatabaseSeeder.CURRENT_USER_ID
                )
            }
        }
    }

    override suspend fun sendTextMessage(conversationId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return
        val now = System.currentTimeMillis()
        db.messageDao().insertMessage(
            MessageEntity(
                id = "msg_${UUID.randomUUID()}",
                conversationId = conversationId,
                senderId = DatabaseSeeder.CURRENT_USER_ID,
                text = trimmed,
                imageUri = null,
                timestamp = now
            )
        )
        db.conversationDao().updateLastMessage(
            conversationId = conversationId,
            text = trimmed,
            isImage = false,
            timestamp = now
        )
    }

    override suspend fun sendImageMessage(conversationId: String, imageUri: String) {
        val now = System.currentTimeMillis()
        db.messageDao().insertMessage(
            MessageEntity(
                id = "msg_${UUID.randomUUID()}",
                conversationId = conversationId,
                senderId = DatabaseSeeder.CURRENT_USER_ID,
                text = "",
                imageUri = imageUri,
                timestamp = now
            )
        )
        db.conversationDao().updateLastMessage(
            conversationId = conversationId,
            text = "",
            isImage = true,
            timestamp = now
        )
    }

    override suspend fun markConversationAsRead(conversationId: String) {
        db.conversationDao().clearUnreadCount(conversationId)
    }
}

class LocalProfileRepository(
    private val db: AppDatabase
) : ProfileRepository {

    override fun observeUser(userId: String): Flow<UserProfile?> =
        db.userDao().observeUserById(userId).map { it?.toDomain() }

    override suspend fun getUser(userId: String): UserProfile? =
        db.userDao().getUserById(userId)?.toDomain()

    override suspend fun isMatchedWith(userId: String): Boolean =
        db.matchDao().getMatchByPartnerId(userId) != null

    override suspend fun reportUser(targetUserId: String, reason: ReportReason) {
        db.reportDao().insertReport(
            ReportEntity(
                id = "rep_${UUID.randomUUID()}",
                targetUserId = targetUserId,
                reason = reason.code,
                createdAt = System.currentTimeMillis()
            )
        )
    }
}

class LocalSettingsRepository(
    private val context: Context,
    private val db: AppDatabase
) : SettingsRepository {

    override fun observeCurrentUser(): Flow<UserProfile?> =
        db.userDao().observeCurrentUser().map { it?.toDomain() }

    override suspend fun updateProfile(
        name: String,
        age: Int,
        gender: Gender,
        bio: String,
        city: String,
        photos: List<String>
    ) {
        val current = db.userDao().getCurrentUser() ?: return
        val safePhotos = photos.ifEmpty { current.toDomain().photos }.take(6)
        db.userDao().updateUser(
            current.copy(
                name = name.trim().ifEmpty { current.name },
                age = age.coerceIn(18, 80),
                gender = gender.code,
                bio = bio.trim(),
                city = city.trim().ifEmpty { current.city },
                photosSerialized = UserEntity.serializePhotos(safePhotos)
            )
        )
    }

    override suspend fun addPhoto(photoUri: String): Boolean {
        val current = db.userDao().getCurrentUser() ?: return false
        val existing = current.toDomain().photos
        if (existing.size >= 6) return false
        val updated = existing + photoUri
        db.userDao().updateUser(
            current.copy(photosSerialized = UserEntity.serializePhotos(updated))
        )
        return true
    }

    override suspend fun removePhoto(photoUri: String): Boolean {
        val current = db.userDao().getCurrentUser() ?: return false
        val existing = current.toDomain().photos
        if (existing.size <= 1) return false
        val updated = existing.filterNot { it == photoUri }
        if (updated.isEmpty()) return false
        db.userDao().updateUser(
            current.copy(photosSerialized = UserEntity.serializePhotos(updated))
        )
        return true
    }

    override suspend fun updatePreferences(preferences: SearchPreferences) {
        val current = db.userDao().getCurrentUser() ?: return
        db.userDao().updateUser(
            current.copy(
                prefMinAge = preferences.minAge.coerceIn(18, 80),
                prefMaxAge = preferences.maxAge.coerceIn(preferences.minAge, 80),
                prefGender = preferences.preferredGender.code,
                prefMaxDistanceKm = preferences.maxDistanceKm.coerceIn(5, 100)
            )
        )
    }

    override suspend fun importPickedPhoto(sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val photosDir = File(context.filesDir, "user_photos").apply { mkdirs() }
            val destFile = File(photosDir, "photo_${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return@withContext null
            Uri.fromFile(destFile).toString()
        } catch (_: Exception) {
            sourceUri.toString()
        }
    }
}
