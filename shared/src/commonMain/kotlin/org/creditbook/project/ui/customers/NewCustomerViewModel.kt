package org.creditbook.project.ui.customers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.creditbook.project.data.remote.dto.ApiException
import org.creditbook.project.data.remote.dto.CreateCustomerCommand
import org.creditbook.project.data.repository.CustomerRepository
import org.creditbook.project.model.Customer
import org.creditbook.project.sync.ConnectivityObserver
import org.creditbook.project.ui.common.error.ErrorDialogState
import org.creditbook.project.ui.common.internet.NoInternetDialogState

data class NewCustomerUiState(
    val firstname: String = "",
    val lastname: String = "",
    val phone: String = "",
    val note: String = "",
    val isSubmitting: Boolean = false,
    val firstnameError: String? = null,
    val fieldErrors: List<String> = emptyList(),
    val customer: Customer? = null
) {
    val isValid: Boolean get() = firstname.isNotBlank()
}

class NewCustomerViewModel(
    private val customerRepository: CustomerRepository,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private val _state = MutableStateFlow(NewCustomerUiState())
    val state: StateFlow<NewCustomerUiState> = _state

    fun onFirstnameChange(value: String) {
        _state.update { it.copy(firstname = value, firstnameError = null) }
    }

    fun onLastnameChange(value: String) {
        _state.update { it.copy(lastname = value) }
    }

    fun onPhoneChange(value: String) {
        _state.update { it.copy(phone = value) }
    }

    fun onNoteChange(value: String) {
        _state.update { it.copy(note = value) }
    }

    fun submit() {
        val current = _state.value
        if (!current.isValid) {
            _state.update {
                it.copy(
                    firstnameError = when {
                        current.firstname.isBlank() -> "Le prénom est obligatoire"
                        else -> null
                    }
                )
            }
            return
        }

        if (!connectivityObserver.isOnline()) {
            NoInternetDialogState.show()
            return
        }

        viewModelScope.launch {
            _state.update {
                it.copy(
                    isSubmitting = true,
                    firstnameError = null,
                    fieldErrors = emptyList()
                )
            }
            try {
                val customer = customerRepository.createCustomer(
                    CreateCustomerCommand(
                        firstname = current.firstname.trim(),
                        lastname = current.lastname.trim().ifBlank { null },
                        phone = current.phone.trim().ifBlank { null },
                        note = current.note.trim().ifBlank { null }
                    )
                )
                _state.update { it.copy(isSubmitting = false, customer = customer) }
            } catch (e: ApiException) {
                _state.update {
                    it.copy(
                        isSubmitting = false,
                        fieldErrors = e.details
                    )
                }
                ErrorDialogState.show(e.message.ifEmpty { "Impossible de créer le client" })
            } catch (_: Exception) {
                _state.update { it.copy(isSubmitting = false) }
                ErrorDialogState.show("Impossible de créer le client")
            }
        }
    }
}