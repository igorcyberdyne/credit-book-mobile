package org.creditbook.project.ui.common.internet

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue


object NoInternetDialogState {
    var message by mutableStateOf<String?>(null)
        private set

    fun show(message: String? = null) {
        this.message = message ?: "Pas de connexion internet. Vérifiez votre réseau et réessayez."
    }

    fun dismiss() {
        message = null
    }
}