package org.creditbook.project.ui.common.internet

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun NoInternetDialog() {
    val message = NoInternetDialogState.message ?: return

    AlertDialog(
        icon = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Réseaux",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        },
        onDismissRequest = { NoInternetDialogState.dismiss() },
        text = {
            Text(message)
        },
        confirmButton = {
            TextButton(onClick = { NoInternetDialogState.dismiss() }) {
                Text("OK")
            }
        }
    )
}
