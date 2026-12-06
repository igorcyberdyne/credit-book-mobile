package org.creditbook.project.ui.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier


@Composable
fun AlertContentDialog() {
    val content = AlertContentDialogState.content ?: return

    AlertDialog(
        icon = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Information",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

        },
        onDismissRequest = { AlertContentDialogState.dismiss() },
        text = content,
        confirmButton = {
            TextButton(onClick = { AlertContentDialogState.dismiss() }) {
                Text("OK")
            }
        }
    )
}