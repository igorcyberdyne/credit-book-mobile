package org.creditbook.project.ui.main.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import kotlinx.coroutines.launch
import org.creditbook.project.data.repository.AuthRepository
import org.creditbook.project.data.repository.TransactionRepository
import org.creditbook.project.di.AuthEvents
import org.creditbook.project.model.Currency
import org.creditbook.project.model.Session
import org.creditbook.project.ui.main.profile.edit.EditProfileScreen
import org.creditbook.project.ui.main.profile.edit.EditShopScreen
import org.koin.compose.koinInject

private val BANNER_OVERLAP = 44.dp

object ProfileScreen : Screen {

    @Composable
    override fun Content() {
        val authRepository = koinInject<AuthRepository>()
        val scope = rememberCoroutineScope()
        //val session = remember { authRepository.getCachedSession() }
        var session by remember { mutableStateOf(authRepository.getCachedSession()) }

        val navigator = LocalNavigator.currentOrThrow
        val transactionRepository = koinInject<TransactionRepository>()
        var showLogoutConfirm by remember { mutableStateOf(false) }

        // Relit la session au retour d'un écran d'édition
        val isCurrentScreen = navigator.lastItem == this
        DisposableEffect(isCurrentScreen) {
            if (isCurrentScreen) session = authRepository.getCachedSession()
            onDispose { }
        }

        ProfileContent(
            session = session,
            onEditShop = { navigator.push(EditShopScreen) },
            onEditProfile = { navigator.push(EditProfileScreen) },
            onLogoutClick = { showLogoutConfirm = true }
        )

        if (showLogoutConfirm) {
            val pending = remember { transactionRepository.pendingCount() }
            AlertDialog(
                onDismissRequest = { showLogoutConfirm = false },
                title = { Text("Se déconnecter ?") },
                text = {
                    Text(
                        if (pending > 0) {
                            "$pending opération(s) ne sont pas encore synchronisées. " +
                                    "Connectez-vous à internet et attendez la synchronisation avant de vous déconnecter."
                        } else {
                            "Vous devrez vous reconnecter pour accéder à vos ardoises."
                        }
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showLogoutConfirm = false
                        scope.launch {
                            authRepository.logout()
                            AuthEvents.emitUnauthorized()
                        }
                    }) { Text("Se déconnecter", color = MaterialTheme.colorScheme.error) }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutConfirm = false }) { Text("Annuler") }
                }
            )
        }
    }
}

@Composable
private fun ProfileContent(
    session: Session?,
    onEditShop: () -> Unit,
    onEditProfile: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        ProfileHeaderContent(session, onClick = onEditProfile)

        Spacer(modifier = Modifier.height(BANNER_OVERLAP + 20.dp))

        session?.let { s ->
            SettingsGroupContent(title = "COMMERCE", {
                SettingsRowContent(
                    Icons.Default.Store,
                    "Nom",
                    s.shop.name,
                    onClick = onEditShop
                )
                RowDivider()

                SettingsRowContent(
                    Icons.Default.LocationOn,
                    "Adresse",
                    "${s.shop.postalCode} ${s.shop.city}",
                    onClick = onEditShop
                )
                RowDivider()

                SettingsRowContent(
                    Icons.Default.Phone,
                    "Téléphone",
                    s.shop.phone,
                    onClick = onEditShop
                )
                RowDivider()

                SettingsRowContent(
                    Icons.Default.Payments,
                    "Devise",
                    Currency.fromCode(s.shop.currency).let { "${it.code} (${it.symbol})" }
                )
            })
            Spacer(modifier = Modifier.height(20.dp))

            SettingsGroupContent(title = "COMPTE", {
                SettingsRowContent(
                    Icons.Default.Person,
                    "Prénom",
                    s.user.firstName,
                    onClick = onEditProfile
                )
                RowDivider()
                SettingsRowContent(
                    Icons.Default.Person,
                    "Nom",
                    s.user.lastName,
                    onClick = onEditProfile
                )
                RowDivider()
                SettingsRowContent(
                    Icons.Default.Phone,
                    "Téléphone",
                    s.user.phone ?: "Non renseigné",
                    onClick = onEditProfile
                )
                RowDivider()
                SettingsRowContent(Icons.Default.Email, "Email", s.user.email)
                RowDivider()
                SettingsRowContent(Icons.Default.Shield, "Rôle", roleLabel(s.user.roles))
            })
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = onLogoutClick,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).height(48.dp)
        ) {
            Text("Se déconnecter", fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
