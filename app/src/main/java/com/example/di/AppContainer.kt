package com.example.di

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.local.DatabaseSeeder
import com.example.data.repository.LocalAuthRepository
import com.example.data.repository.LocalCardsRepository
import com.example.data.repository.LocalChatRepository
import com.example.data.repository.LocalConversationsRepository
import com.example.data.repository.LocalPairsRepository
import com.example.data.repository.LocalProfileRepository
import com.example.data.repository.LocalSettingsRepository
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.CardsRepository
import com.example.domain.repository.ChatRepository
import com.example.domain.repository.ConversationsRepository
import com.example.domain.repository.PairsRepository
import com.example.domain.repository.ProfileRepository
import com.example.domain.repository.SettingsRepository

/**
 * Manual dependency container keeping all repository bindings in one clean place
 * so swapping Room implementations for remote cloud providers requires minimal changes.
 */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: AppDatabase = AppDatabase.getInstance(appContext)

    val authRepository: AuthRepository = LocalAuthRepository(database)
    val cardsRepository: CardsRepository = LocalCardsRepository(database)
    val pairsRepository: PairsRepository = LocalPairsRepository(database)
    val conversationsRepository: ConversationsRepository = LocalConversationsRepository(database)
    val chatRepository: ChatRepository = LocalChatRepository(database)
    val profileRepository: ProfileRepository = LocalProfileRepository(database)
    val settingsRepository: SettingsRepository = LocalSettingsRepository(appContext, database)

    suspend fun ensureSeeded() {
        DatabaseSeeder.seedIfNeeded(database)
    }
}
