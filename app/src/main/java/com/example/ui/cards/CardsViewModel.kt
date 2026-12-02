package com.example.ui.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.AuthSessionState
import com.example.domain.model.UserProfile
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.CardsRepository
import com.example.domain.repository.PairsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CardsUiState(
    val deck: List<UserProfile> = emptyList(),
    val currentUserPhoto: String = "",
    val matchedUser: UserProfile? = null,
    val isLoading: Boolean = true
)

class CardsViewModel(
    private val cardsRepository: CardsRepository,
    private val pairsRepository: PairsRepository,
    authRepository: AuthRepository
) : ViewModel() {

    private val _matchedUser = MutableStateFlow<UserProfile?>(null)

    val uiState: StateFlow<CardsUiState> = combine(
        cardsRepository.observeDiscoveryDeck(),
        authRepository.observeSession(),
        _matchedUser
    ) { deck, session, matched ->
        val myPhoto = (session as? AuthSessionState.Authenticated)?.user?.primaryPhoto.orEmpty()
        CardsUiState(
            deck = deck,
            currentUserPhoto = myPhoto,
            matchedUser = matched,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CardsUiState()
    )

    fun swipeCard(user: UserProfile, liked: Boolean) {
        viewModelScope.launch {
            val result = cardsRepository.swipeUser(user.id, liked)
            if (result.isMatch && result.matchedUser != null) {
                _matchedUser.value = result.matchedUser
            }
        }
    }

    fun dismissMatch() {
        _matchedUser.value = null
    }

    fun startChatWithMatchedUser(partner: UserProfile, onConversationCreated: (String) -> Unit) {
        viewModelScope.launch {
            val conversationId = pairsRepository.startConversationWithPair(partner.id)
            _matchedUser.value = null
            onConversationCreated(conversationId)
        }
    }

    fun resetDeck() {
        viewModelScope.launch {
            cardsRepository.resetDiscoveryDeck()
        }
    }

    class Factory(
        private val cardsRepository: CardsRepository,
        private val pairsRepository: PairsRepository,
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CardsViewModel(cardsRepository, pairsRepository, authRepository) as T
        }
    }
}
