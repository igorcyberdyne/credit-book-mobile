package org.creditbook.project.ui.customers.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.creditbook.project.model.TransactionEntry
import org.creditbook.project.ui.common.internet.NoInternetContent
import org.creditbook.project.ui.customers.CustomerHeaderContent


@Composable
fun CustomerDetailContent(
    state: CustomerDetailUiState,
    onAddDebtClick: () -> Unit,
    onAddPaymentClick: () -> Unit,
    onCorrectEntry: (TransactionEntry) -> Unit,
    onCancelEntry: (String) -> Unit,
    onReminderClick: () -> Unit,
) {
    when {
        state.isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        state.isOffline -> {
            NoInternetContent()
        }

        state.customer != null && !state.isOffline -> {
            val customer = state.customer
            val canRemind = !customer.phone.isNullOrBlank() && customer.balance.hasDebt

            Column(modifier = Modifier.fillMaxSize()) {
                // En-tête customer
                CustomerHeaderContent(customer)

                // Actions rapides
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = onAddDebtClick, modifier = Modifier.weight(1f)) {
                        Text("Ajouter")
                    }
                    OutlinedButton(
                        onClick = onAddPaymentClick,
                        modifier = Modifier.weight(1f),
                        enabled = customer.balance.balance.isPositive()
                    ) {
                        Text("Encaisser")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onReminderClick,
                    enabled = canRemind,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                ) { Text("Envoyer un rappel SMS") }
                if (customer.phone.isNullOrBlank()) {
                    Text(
                        "Ajoutez un numéro de téléphone pour envoyer un rappel",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(22.dp))


                Text(
                    text = "Historique des opérations",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )

                LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 8.dp)) {
                    items(state.transactions) { entry ->
                        TransactionRowContent(
                            entry = entry,
                            onCorrect = { onCorrectEntry(entry) },
                            onCancel = { onCancelEntry(entry.uuid) }
                        )
                    }
                }
            }
        }
    }
}