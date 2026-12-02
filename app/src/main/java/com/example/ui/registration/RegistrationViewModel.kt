package com.example.ui.registration

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.DatabaseSeeder
import com.example.domain.model.Gender
import com.example.domain.model.PreferredGender
import com.example.domain.model.SearchPreferences
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistrationUiState(
    val step: Int = 0,
    val totalSteps: Int = 6,
    val email: String = "",
    val password: String = "",
    val gender: Gender = Gender.MALE,
    val preferredGender: PreferredGender = PreferredGender.ALL,
    val age: Int = 25,
    val prefMinAge: Int = 18,
    val prefMaxAge: Int = 40,
    val maxDistanceKm: Int = 100,
    val name: String = "",
    val city: String = "الرياض",
    val bio: String = "",
    val photos: List<String> = emptyList(),
    val nameError: Boolean = false,
    val isSubmitting: Boolean = false,
    val registrationComplete: Boolean = false
)

class RegistrationViewModel(
    private val initialEmail: String,
    private val initialPassword: String,
    private val authRepository: AuthRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        RegistrationUiState(
            email = initialEmail,
            password = initialPassword
        )
    )
    val uiState: StateFlow<RegistrationUiState> = _uiState.asStateFlow()

    fun selectGender(gender: Gender) {
        _uiState.update { it.copy(gender = gender) }
    }

    fun selectPreferredGender(preferredGender: PreferredGender) {
        _uiState.update { it.copy(preferredGender = preferredGender) }
    }

    fun updateAge(age: Int) {
        _uiState.update { it.copy(age = age.coerceIn(18, 75)) }
    }

    fun updatePreferredAgeRange(minAge: Int, maxAge: Int) {
        val safeMin = minAge.coerceIn(18, 78)
        val safeMax = maxAge.coerceIn(safeMin, 80)
        _uiState.update { it.copy(prefMinAge = safeMin, prefMaxAge = safeMax) }
    }

    fun updateMaxDistance(distanceKm: Int) {
        _uiState.update { it.copy(maxDistanceKm = distanceKm.coerceIn(5, 100)) }
    }

    fun updateName(name: String) {
        val clipped = name.take(30)
        _uiState.update { it.copy(name = clipped, nameError = false) }
    }

    fun updateCity(city: String) {
        _uiState.update { it.copy(city = city.take(30)) }
    }

    fun updateBio(bio: String) {
        _uiState.update { it.copy(bio = bio.take(240)) }
    }

    fun addPickedPhoto(uri: Uri) {
        if (_uiState.value.photos.size >= 6) return
        viewModelScope.launch {
            val savedPath = settingsRepository.importPickedPhoto(uri) ?: return@launch
            _uiState.update { state ->
                if (state.photos.size >= 6) state
                else state.copy(photos = state.photos + savedPath)
            }
        }
    }

    fun addPresetPhoto(photoRef: String) {
        _uiState.update { state ->
            if (state.photos.size >= 6 || photoRef in state.photos) state
            else state.copy(photos = state.photos + photoRef)
        }
    }

    fun removePhoto(photoRef: String) {
        _uiState.update { state ->
            state.copy(photos = state.photos.filterNot { it == photoRef })
        }
    }

    fun nextStep() {
        val current = _uiState.value
        if (current.step == 3 && current.name.trim().length < 2) {
            _uiState.update { it.copy(nameError = true) }
            return
        }
        if (current.step == 4 && current.photos.isEmpty()) {
            // Auto-attach a tasteful default portrait matching selected gender if none chosen
            val defaultPhoto = if (current.gender == Gender.FEMALE) {
                DatabaseSeeder.DRAWABLE_LAYLA
            } else {
                DatabaseSeeder.DRAWABLE_OMAR
            }
            _uiState.update { it.copy(photos = listOf(defaultPhoto), step = current.step + 1) }
            return
        }
        if (current.step < current.totalSteps - 1) {
            _uiState.update { it.copy(step = current.step + 1) }
        }
    }

    fun previousStep(): Boolean {
        val current = _uiState.value
        return if (current.step > 0) {
            _uiState.update { it.copy(step = current.step - 1) }
            true
        } else {
            false
        }
    }

    fun completeRegistration() {
        val state = _uiState.value
        if (state.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            val result = authRepository.registerUser(
                email = state.email,
                password = state.password,
                name = state.name.trim().ifEmpty { "مستخدم وصل" },
                age = state.age,
                gender = state.gender,
                bio = state.bio.trim().ifEmpty { "مرحباً! سعيد بالتواجد هنا والتعرف على أصدقاء جدد." },
                city = state.city.trim().ifEmpty { "الرياض" },
                photos = state.photos,
                preferences = SearchPreferences(
                    minAge = state.prefMinAge,
                    maxAge = state.prefMaxAge,
                    preferredGender = state.preferredGender,
                    maxDistanceKm = state.maxDistanceKm
                )
            )
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    registrationComplete = result.isSuccess
                )
            }
        }
    }

    class Factory(
        private val initialEmail: String,
        private val initialPassword: String,
        private val authRepository: AuthRepository,
        private val settingsRepository: SettingsRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return RegistrationViewModel(
                initialEmail = initialEmail,
                initialPassword = initialPassword,
                authRepository = authRepository,
                settingsRepository = settingsRepository
            ) as T
        }
    }
}
