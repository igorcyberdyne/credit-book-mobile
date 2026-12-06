package org.creditbook.project.ui.customers.list

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import org.creditbook.project.di.RefreshEvents
import org.creditbook.project.ui.customers.NewCustomerScreen
import org.creditbook.project.ui.customers.detail.CustomerDetailScreen
import org.koin.compose.viewmodel.koinViewModel

object CustomerListScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val viewModel = koinViewModel<CustomerListViewModel>()
        val state by viewModel.state.collectAsState()


        val isCurrentScreen = navigator.lastItem == this

        LaunchedEffect(Unit) {
            RefreshEvents.connectivityRestored.collect {
                viewModel.refresh()
            }
        }

        DisposableEffect(isCurrentScreen) {
            if (isCurrentScreen) {
                viewModel.refresh()
            }
            onDispose { }
        }

        Scaffold(
            topBar = {
                TopAppBar(title = { Text(state.session?.shop?.displayName ?: "Clients") })
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { navigator.push(NewCustomerScreen()) },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Nouvelle ardoise") }
                )
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                CustomerListContent(
                    state = state,
                    onCustomerClick = { customer -> navigator.push(CustomerDetailScreen(customer.uuid)) },
                    onSearchQueryChange = viewModel::onSearchQueryChange,
                    onLoadMore = { viewModel.loadNextPage() }
                )
            }
        }
    }
}


