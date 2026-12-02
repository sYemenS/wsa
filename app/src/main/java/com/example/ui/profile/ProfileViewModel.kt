package com.example.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.ReportReason
import com.example.domain.model.UserProfile
import com.example.domain.repository.PairsRepository
import com.example.domain.repository.ProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: UserProfile? = null,
    val isMatched: Boolean = false,
    val showReportDialog: Boolean = false,
    val showUnmatchDialog: Boolean = false,
    val reportSubmitted: Boolean = false,
    val unmatchedDone: Boolean = false,
    val isLoading: Boolean = true
)

class ProfileViewModel(
    private val userId: String,
    private val profileRepository: ProfileRepository,
    private val pairsRepository: PairsRepository
) : ViewModel() {

    private val _isMatched = MutableStateFlow(false)
    private val _showReport = MutableStateFlow(false)
    private val _showUnmatch = MutableStateFlow(false)
    private val _reportSubmitted = MutableStateFlow(false)
    private val _unmatchedDone = MutableStateFlow(false)

    val uiState: StateFlow<ProfileUiState> = combine(
        profileRepository.observeUser(userId),
        _isMatched,
        _showReport,
        _showUnmatch,
        combine(_reportSubmitted, _unmatchedDone) { a, b -> a to b }
    ) { user, matched, showReport, showUnmatch, flags ->
        ProfileUiState(
            user = user,
            isMatched = matched,
            showReportDialog = showReport,
            showUnmatchDialog = showUnmatch,
            reportSubmitted = flags.first,
            unmatchedDone = flags.second,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfileUiState()
    )

    init {
        viewModelScope.launch {
            _isMatched.value = profileRepository.isMatchedWith(userId)
        }
    }

    fun setReportDialogVisible(visible: Boolean) {
        _showReport.value = visible
    }

    fun setUnmatchDialogVisible(visible: Boolean) {
        _showUnmatch.value = visible
    }

    fun submitReport(reason: ReportReason) {
        _showReport.value = false
        viewModelScope.launch {
            profileRepository.reportUser(userId, reason)
            _reportSubmitted.value = true
        }
    }

    fun clearReportNotice() {
        _reportSubmitted.value = false
    }

    fun confirmUnmatch() {
        _showUnmatch.value = false
        viewModelScope.launch {
            pairsRepository.unmatchUser(userId)
            _isMatched.value = false
            _unmatchedDone.value = true
        }
    }

    fun startChat(onOpenChat: (String) -> Unit) {
        viewModelScope.launch {
            val conversationId = pairsRepository.startConversationWithPair(userId)
            onOpenChat(conversationId)
        }
    }

    class Factory(
        private val userId: String,
        private val profileRepository: ProfileRepository,
        private val pairsRepository: PairsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProfileViewModel(userId, profileRepository, pairsRepository) as T
        }
    }
}
