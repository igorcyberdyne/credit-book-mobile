package org.creditbook.project.ui.main.profile.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.creditbook.project.data.remote.dto.ApiException
import org.creditbook.project.data.repository.AuthRepository
import org.creditbook.project.ui.common.error.ErrorDialogState

data class EditProfileUiState(
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val isSubmitting: Boolean = false,
    val fieldErrors: List<String> = emptyList(),
    val isSubmitted: Boolean = false
) {
    val isValid: Boolean get() = firstName.isNotBlank() && lastName.isNotBlank()
}

class EditProfileViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(
        authRepository.getCachedSession().user.let {
            EditProfileUiState(
                it.firstName,
                it.lastName ?: "",
                it.phone ?: ""
            )
        }
    )
    val state: StateFlow<EditProfileUiState> = _state

    fun onFirstNameChange(v: String) = _state.update { it.copy(firstName = v) }
    fun onLastNameChange(v: String) = _state.update { it.copy(lastName = v) }
    fun onPhoneChange(v: String) = _state.update { it.copy(phone = v) }

    fun submit() {
        val c = _state.value
        if (!c.isValid) return

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, fieldErrors = emptyList()) }

            try {
                authRepository.updateProfile(c.firstName.trim(), c.lastName.trim(), c.phone.trim())
                _state.update { it.copy(isSubmitting = false, isSubmitted = true) }
            } catch (e: ApiException) {
                _state.update { it.copy(isSubmitting = false) }
                ErrorDialogState.show(e.details.joinToString("\n").ifBlank { e.message })
            } catch (e: Exception) {
                _state.update { it.copy(isSubmitting = false) }
                ErrorDialogState.show("Impossible de modifier le profil, vérifiez votre connexion internet")
            }
        }
    }
}