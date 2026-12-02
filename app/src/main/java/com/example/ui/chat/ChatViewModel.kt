package com.example.ui.chat

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.ChatMessage
import com.example.domain.model.Conversation
import com.example.domain.model.ReportReason
import com.example.domain.repository.ChatRepository
import com.example.domain.repository.ProfileRepository
import com.example.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatUiState(
    val conversation: Conversation? = null,
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val fullScreenImageRef: String? = null,
    val showReportDialog: Boolean = false,
    val reportSubmitted: Boolean = false,
    val isLoading: Boolean = true
)

class ChatViewModel(
    private val conversationId: String,
    private val chatRepository: ChatRepository,
    private val profileRepository: ProfileRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _inputText = MutableStateFlow("")
    private val _fullScreenImage = MutableStateFlow<String?>(null)
    private val _showReportDialog = MutableStateFlow(false)
    private val _reportSubmitted = MutableStateFlow(false)

    val uiState: StateFlow<ChatUiState> = combine(
        chatRepository.observeConversation(conversationId),
        chatRepository.observeMessages(conversationId),
        _inputText,
        _fullScreenImage,
        combine(_showReportDialog, _reportSubmitted) { a, b -> a to b }
    ) { conversation, messages, input, fullImage, reportFlags ->
        ChatUiState(
            conversation = conversation,
            messages = messages,
            inputText = input,
            fullScreenImageRef = fullImage,
            showReportDialog = reportFlags.first,
            reportSubmitted = reportFlags.second,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChatUiState()
    )

    init {
        viewModelScope.launch {
            chatRepository.markConversationAsRead(conversationId)
        }
    }

    fun onInputChange(value: String) {
        _inputText.value = value
    }

    fun sendTextMessage() {
        val text = _inputText.value.trim()
        if (text.isEmpty()) return
        _inputText.value = ""
        viewModelScope.launch {
            chatRepository.sendTextMessage(conversationId, text)
        }
    }

    fun sendPickedImage(sourceUri: Uri) {
        viewModelScope.launch {
            val savedPath = settingsRepository.importPickedPhoto(sourceUri) ?: return@launch
            chatRepository.sendImageMessage(conversationId, savedPath)
        }
    }

    fun openFullScreenImage(imageRef: String) {
        _fullScreenImage.value = imageRef
    }

    fun closeFullScreenImage() {
        _fullScreenImage.value = null
    }

    fun setReportDialogVisible(visible: Boolean) {
        _showReportDialog.value = visible
    }

    fun submitReport(reason: ReportReason) {
        val partnerId = uiState.value.conversation?.partner?.id ?: return
        _showReportDialog.value = false
        viewModelScope.launch {
            profileRepository.reportUser(partnerId, reason)
            _reportSubmitted.value = true
        }
    }

    fun clearReportNotice() {
        _reportSubmitted.value = false
    }

    class Factory(
        private val conversationId: String,
        private val chatRepository: ChatRepository,
        private val profileRepository: ProfileRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ChatViewModel(
                conversationId = conversationId,
                chatRepository = chatRepository,
                profileRepository = profileRepository,
                settingsRepository = settingsRepository
            ) as T
        }
    }
}
