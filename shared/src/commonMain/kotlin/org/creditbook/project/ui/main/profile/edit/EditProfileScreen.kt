package org.creditbook.project.ui.main.profile.edit

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.benasher44.uuid.uuid4
import org.creditbook.project.ui.common.LimitedTextField
import org.creditbook.project.ui.common.dismissKeyboardOnTap
import org.koin.compose.viewmodel.koinViewModel

object EditProfileScreen : Screen {
    private val screenKey = uuid4().toString()

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = koinViewModel<EditProfileViewModel>(key = screenKey)
        val state by viewModel.state.collectAsState()

        LaunchedEffect(state.isSubmitted) { if (state.isSubmitted) navigator.pop() }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Mon compte") },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .dismissKeyboardOnTap()
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                LimitedTextField(
                    state.firstName,
                    viewModel::onFirstNameChange,
                    "Prénom",
                    50,
                    Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LimitedTextField(
                    state.lastName,
                    viewModel::onLastNameChange,
                    "Nom",
                    50,
                    Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LimitedTextField(
                    value = state.phone,
                    onValueChange = viewModel::onPhoneChange,
                    label = "Téléphone",
                    maxLength = 20,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                state.fieldErrors.forEach {
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = viewModel::submit,
                    enabled = state.isValid && !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(
                            Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}