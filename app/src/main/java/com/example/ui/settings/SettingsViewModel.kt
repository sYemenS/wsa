package com.example.ui.settings

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Gender
import com.example.domain.model.SearchPreferences
import com.example.domain.model.UserProfile
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val user: UserProfile? = null,
    val showPreferencesSheet: Boolean = false,
    val showLogoutDialog: Boolean = false,
    val showDeleteAccountDialog: Boolean = false,
    val feedbackMessage: String? = null,
    val signedOut: Boolean = false,
    val isLoading: Boolean = true
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _showPreferences = MutableStateFlow(false)
    private val _showLogout = MutableStateFlow(false)
    private val _showDelete = MutableStateFlow(false)
    private val _feedback = MutableStateFlow<String?>(null)
    private val _signedOut = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.observeCurrentUser(),
        _showPreferences,
        _showLogout,
        _showDelete,
        combine(_feedback, _signedOut) { a, b -> a to b }
    ) { user, showPrefs, showLogout, showDelete, flags ->
        SettingsUiState(
            user = user,
            showPreferencesSheet = showPrefs,
            showLogoutDialog = showLogout,
            showDeleteAccountDialog = showDelete,
            feedbackMessage = flags.first,
            signedOut = flags.second,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    fun setPreferencesSheetVisible(visible: Boolean) {
        _showPreferences.value = visible
    }

    fun setLogoutDialogVisible(visible: Boolean) {
        _showLogout.value = visible
    }

    fun setDeleteAccountDialogVisible(visible: Boolean) {
        _showDelete.value = visible
    }

    fun clearFeedback() {
        _feedback.value = null
    }

    fun addPickedPhoto(uri: Uri) {
        viewModelScope.launch {
            val currentPhotos = uiState.value.user?.photos.orEmpty()
            if (currentPhotos.size >= 6) {
                _feedback.value = "الحد الأقصى هو 6 صور"
                return@launch
            }
            val savedPath = settingsRepository.importPickedPhoto(uri) ?: return@launch
            val added = settingsRepository.addPhoto(savedPath)
            if (added) {
                _feedback.value = "تمت إضافة الصورة بنجاح"
            }
        }
    }

    fun removePhoto(photoRef: String) {
        viewModelScope.launch {
            val removed = settingsRepository.removePhoto(photoRef)
            if (!removed) {
                _feedback.value = "يجب الاحتفاظ بصورة واحدة على الأقل"
            }
        }
    }

    fun savePreferences(preferences: SearchPreferences) {
        _showPreferences.value = false
        viewModelScope.launch {
            settingsRepository.updatePreferences(preferences)
            _feedback.value = "تم حفظ تفضيلات البحث"
        }
    }

    fun saveProfileEdits(
        name: String,
        age: Int,
        gender: Gender,
        bio: String,
        city: String,
        photos: List<String>,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            settingsRepository.updateProfile(
                name = name,
                age = age,
                gender = gender,
                bio = bio,
                city = city,
                photos = photos
            )
            _feedback.value = "تم حفظ تغييرات ملفك الشخصي"
            onSaved()
        }
    }

    fun confirmLogout() {
        _showLogout.value = false
        viewModelScope.launch {
            authRepository.signOut()
            _signedOut.value = true
        }
    }

    fun confirmDeleteAccount() {
        _showDelete.value = false
        viewModelScope.launch {
            authRepository.deleteAccount()
            _signedOut.value = true
        }
    }

    fun consumeSignedOut() {
        _signedOut.value = false
    }

    class Factory(
        private val settingsRepository: SettingsRepository,
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SettingsViewModel(settingsRepository, authRepository) as T
        }
    }
}
