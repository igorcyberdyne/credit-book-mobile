package org.creditbook.project.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import org.creditbook.project.ui.common.LimitedTextField
import org.creditbook.project.ui.common.dismissKeyboardOnTap

@Composable
fun OnboardingShopStepContent(
    state: OnboardingUiState,
    modifier: Modifier = Modifier,
    onShopNameChange: (String) -> Unit,
    onAddressChange: (String) -> Unit,
    onPostalCodeChange: (String) -> Unit,
    onCityChange: (String) -> Unit,
    onCountryChange: (String) -> Unit,
    onShopPhoneChange: (String) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .dismissKeyboardOnTap()
            .padding(16.dp)
    ) {
        LinearProgressIndicator(progress = { 0.5f }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(16.dp))

        Text("Parlez-nous de votre commerce", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(12.dp))

        LimitedTextField(
            value = state.shopName, onValueChange = onShopNameChange,
            label = "Nom du commerce", singleLine = true,
            maxLength = 50,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        CountryDropdown(
            selectedCountry = state.country,
            onCountryChange = onCountryChange
        )
        Spacer(modifier = Modifier.height(12.dp))

        LimitedTextField(
            value = state.shopPhone, onValueChange = onShopPhoneChange,
            label = "Téléphone du commerce",
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            maxLength = 20,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        LimitedTextField(
            value = state.address, onValueChange = onAddressChange,
            label = "Adresse", singleLine = true,
            maxLength = 100,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LimitedTextField(
                value = state.postalCode,
                onValueChange = onPostalCodeChange,
                label = "Code postal",
                maxLength = 10,
                modifier = Modifier.weight(1f),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            )
            LimitedTextField(
                value = state.city,
                onValueChange = onCityChange,
                label = "Ville",
                maxLength = 80,
                modifier = Modifier.weight(2f),
                singleLine = true,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        state.error?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onNext,
            enabled = state.isShopStepValid,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Continuer")
        }
    }
}