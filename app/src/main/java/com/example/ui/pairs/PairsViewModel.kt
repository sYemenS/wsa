package com.example.ui.pairs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.MatchedUser
import com.example.domain.repository.PairsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PairsUiState(
    val pairs: List<MatchedUser> = emptyList(),
    val isLoading: Boolean = true
)

class PairsViewModel(
    private val pairsRepository: PairsRepository
) : ViewModel() {

    val uiState: StateFlow<PairsUiState> = pairsRepository.observePairs()
        .map { PairsUiState(pairs = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = PairsUiState()
        )

    fun startChatWith(partnerId: String, onOpenChat: (String) -> Unit) {
        viewModelScope.launch {
            val convId = pairsRepository.startConversationWithPair(partnerId)
            onOpenChat(convId)
        }
    }

    class Factory(private val pairsRepository: PairsRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PairsViewModel(pairsRepository) as T
        }
    }
}
