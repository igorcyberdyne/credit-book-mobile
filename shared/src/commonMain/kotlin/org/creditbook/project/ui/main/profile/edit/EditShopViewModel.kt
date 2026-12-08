package org.creditbook.project.ui.main.profile.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.creditbook.project.data.remote.dto.ApiException
import org.creditbook.project.data.remote.dto.UpdateShopCommand
import org.creditbook.project.data.repository.AuthRepository
import org.creditbook.project.ui.common.error.ErrorDialogState

data class EditShopUiState(
    val name: String = "",
    val address: String = "",
    val postalCode: String = "",
    val city: String = "",
    val phone: String = "",
    val isSubmitting: Boolean = false,
    val fieldErrors: List<String> = emptyList(),
    val isSubmitted: Boolean = false
) {
    val isValid: Boolean
        get() = name.isNotBlank() && address.isNotBlank() && postalCode.isNotBlank() &&
                city.isNotBlank() && phone.isNotBlank()
}

class EditShopViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(
        authRepository.getCachedSession().shop.let {
            EditShopUiState(
                it.name,
                it.address ?: "",
                it.postalCode ?: "",
                it.city ?: "",
                it.phone ?: ""
            )
        }
    )
    val state: StateFlow<EditShopUiState> = _state

    fun onNameChange(v: String) = _state.update { it.copy(name = v) }
    fun onAddressChange(v: String) = _state.update { it.copy(address = v) }
    fun onPostalCodeChange(v: String) = _state.update { it.copy(postalCode = v) }
    fun onCityChange(v: String) = _state.update { it.copy(city = v) }
    fun onPhoneChange(v: String) = _state.update { it.copy(phone = v) }

    fun submit() {
        val c = _state.value
        if (!c.isValid) return

        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true, fieldErrors = emptyList()) }
            try {
                authRepository.updateShop(
                    UpdateShopCommand(
                        c.name.trim(),
                        c.address.trim(),
                        c.postalCode.trim(),
                        c.city.trim(),
                        c.phone.trim()
                    )
                )
                _state.update { it.copy(isSubmitting = false, isSubmitted = true) }
            } catch (e: ApiException) {
                _state.update { it.copy(isSubmitting = false, fieldErrors = e.details) }
                if (e.details.isEmpty()) ErrorDialogState.show(e.message)
            } catch (e: Exception) {
                _state.update { it.copy(isSubmitting = false) }
                ErrorDialogState.show("Impossible de modifier le commerce, vérifiez votre connexion internet")
            }
        }
    }
}