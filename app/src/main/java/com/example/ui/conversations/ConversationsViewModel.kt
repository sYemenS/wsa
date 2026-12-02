package com.example.ui.conversations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Conversation
import com.example.domain.repository.ConversationsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ConversationsUiState(
    val conversations: List<Conversation> = emptyList(),
    val pendingDeleteConversation: Conversation? = null,
    val isLoading: Boolean = true
)

class ConversationsViewModel(
    private val conversationsRepository: ConversationsRepository
) : ViewModel() {

    private val _pendingDelete = MutableStateFlow<Conversation?>(null)

    val uiState: StateFlow<ConversationsUiState> = combine(
        conversationsRepository.observeConversations(),
        _pendingDelete
    ) { conversations, pendingDelete ->
        ConversationsUiState(
            conversations = conversations,
            pendingDeleteConversation = pendingDelete,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ConversationsUiState()
    )

    fun requestDelete(conversation: Conversation) {
        _pendingDelete.value = conversation
    }

    fun cancelDelete() {
        _pendingDelete.value = null
    }

    fun confirmDelete() {
        val target = _pendingDelete.value ?: return
        _pendingDelete.value = null
        viewModelScope.launch {
            conversationsRepository.deleteConversation(target.id)
        }
    }

    class Factory(
        private val conversationsRepository: ConversationsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ConversationsViewModel(conversationsRepository) as T
        }
    }
}
