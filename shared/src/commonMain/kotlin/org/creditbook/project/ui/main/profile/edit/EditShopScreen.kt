package org.creditbook.project.ui.main.profile.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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

object EditShopScreen : Screen {
    private val screenKey = uuid4().toString()

    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = koinViewModel<EditShopViewModel>(key = screenKey)
        val state by viewModel.state.collectAsState()

        LaunchedEffect(state.isSubmitted) { if (state.isSubmitted) navigator.pop() }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Mon commerce") },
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
                    state.name,
                    viewModel::onNameChange,
                    "Nom du commerce",
                    100,
                    Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                LimitedTextField(
                    state.address,
                    viewModel::onAddressChange,
                    "Adresse",
                    150,
                    Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LimitedTextField(
                        state.postalCode,
                        viewModel::onPostalCodeChange,
                        "Code postal",
                        10,
                        Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    LimitedTextField(
                        state.city,
                        viewModel::onCityChange,
                        "Ville",
                        80,
                        Modifier.weight(2f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                LimitedTextField(
                    state.phone,
                    viewModel::onPhoneChange,
                    "Téléphone du commerce",
                    20,
                    Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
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

    fun navigationBarsPadding(): Modifier {
        return TODO("Provide the return value")
    }
}