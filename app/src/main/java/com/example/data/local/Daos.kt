package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE isCurrentUser = 1 LIMIT 1")
    fun observeCurrentUser(): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE isCurrentUser = 1 LIMIT 1")
    suspend fun getCurrentUser(): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) AND isCurrentUser = 1 LIMIT 1")
    suspend fun getAccountByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE isCurrentUser = 0")
    fun observeOtherUsers(): Flow<List<UserEntity>>

    @Query("SELECT COUNT(*) FROM users WHERE isCurrentUser = 0")
    suspend fun countOtherUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Query("UPDATE users SET isLoggedIn = :loggedIn WHERE isCurrentUser = 1")
    suspend fun setCurrentUserLoggedIn(loggedIn: Boolean)

    @Query("DELETE FROM users WHERE isCurrentUser = 1")
    suspend fun deleteCurrentUser()
}

@Dao
interface SwipeDao {
    @Query("SELECT * FROM swipes")
    fun observeAllSwipes(): Flow<List<SwipeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwipe(swipe: SwipeEntity)

    @Query("DELETE FROM swipes WHERE targetUserId NOT IN (SELECT partnerId FROM matches)")
    suspend fun clearNonMatchedSwipes()

    @Query("DELETE FROM swipes WHERE targetUserId = :targetUserId")
    suspend fun deleteSwipeForUser(targetUserId: String)

    @Query("DELETE FROM swipes")
    suspend fun deleteAllSwipes()
}

@Dao
interface MatchDao {
    @Query("SELECT * FROM matches ORDER BY matchedAt DESC")
    fun observeAllMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE hasStartedChat = 0 ORDER BY matchedAt DESC")
    fun observeUnstartedMatches(): Flow<List<MatchEntity>>

    @Query("SELECT * FROM matches WHERE partnerId = :partnerId LIMIT 1")
    suspend fun getMatchByPartnerId(partnerId: String): MatchEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: MatchEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatches(matches: List<MatchEntity>)

    @Query("UPDATE matches SET hasStartedChat = :started WHERE partnerId = :partnerId")
    suspend fun setMatchChatStarted(partnerId: String, started: Boolean)

    @Query("DELETE FROM matches WHERE partnerId = :partnerId")
    suspend fun deleteMatchByPartnerId(partnerId: String)

    @Query("DELETE FROM matches")
    suspend fun deleteAllMatches()
}

@Dao
interface ConversationDao {
    @Query("SELECT * FROM conversations ORDER BY lastMessageTimestamp DESC")
    fun observeAllConversations(): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM conversations WHERE id = :conversationId LIMIT 1")
    fun observeConversationById(conversationId: String): Flow<ConversationEntity?>

    @Query("SELECT * FROM conversations WHERE id = :conversationId LIMIT 1")
    suspend fun getConversationById(conversationId: String): ConversationEntity?

    @Query("SELECT * FROM conversations WHERE partnerId = :partnerId LIMIT 1")
    suspend fun getConversationByPartnerId(partnerId: String): ConversationEntity?

    @Query("SELECT COALESCE(SUM(unreadCount), 0) FROM conversations")
    fun observeTotalUnreadCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversation(conversation: ConversationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversations(conversations: List<ConversationEntity>)

    @Query(
        "UPDATE conversations SET lastMessageText = :text, lastMessageIsImage = :isImage, " +
            "lastMessageTimestamp = :timestamp WHERE id = :conversationId"
    )
    suspend fun updateLastMessage(
        conversationId: String,
        text: String,
        isImage: Boolean,
        timestamp: Long
    )

    @Query("UPDATE conversations SET unreadCount = 0 WHERE id = :conversationId")
    suspend fun clearUnreadCount(conversationId: String)

    @Query("DELETE FROM conversations WHERE id = :conversationId")
    suspend fun deleteConversationById(conversationId: String)

    @Query("DELETE FROM conversations WHERE partnerId = :partnerId")
    suspend fun deleteConversationByPartnerId(partnerId: String)

    @Query("DELETE FROM conversations")
    suspend fun deleteAllConversations()
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE conversationId = :conversationId ORDER BY timestamp ASC")
    fun observeMessages(conversationId: String): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Query("DELETE FROM messages WHERE conversationId = :conversationId")
    suspend fun deleteMessagesForConversation(conversationId: String)

    @Query("DELETE FROM messages")
    suspend fun deleteAllMessages()
}

@Dao
interface ReportDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportEntity)
}
