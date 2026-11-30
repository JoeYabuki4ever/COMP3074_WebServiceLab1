package com.example.webservicecontacts.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.webservicecontacts.network.RetrofitInstance
import kotlinx.coroutines.CancellationException

@Composable
fun ContactApp() {
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = "contacts") {
        composable("contacts") {
            Screen(title = "Contacts") {
                RemoteContent("contacts", { RetrofitInstance.api.getUsers() }) { users ->
                    if (users.isEmpty()) {
                        Text("No contacts available.", Modifier.padding(20.dp))
                    } else {
                        LazyColumn {
                            items(users, key = { it.id }) { user ->
                                ListItem(
                                    headlineContent = { Text(user.name) },
                                    supportingContent = { Text(user.email) },
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        nav.navigate("details/${user.id}") { launchSingleTop = true }
                                    }
                                )
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }
        composable(
            "details/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt("userId") ?: 0
            Screen("Contact Details", onBack = { nav.popBackStack() }) {
                if (id <= 0) {
                    Text("Invalid contact ID.", Modifier.padding(20.dp))
                } else {
                    RemoteContent(id, { RetrofitInstance.api.getUser(id) }) { ContactDetails(it) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Screen(title: String, onBack: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(title) },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            }
        )
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) { content() }
    }
}

private sealed interface RequestState<out T> {
    data object Loading : RequestState<Nothing>
    data class Loaded<T>(val result: T) : RequestState<T>
    data object Failed : RequestState<Nothing>
}

@Composable
private fun <T> RemoteContent(
    requestKey: Any,
    fetch: suspend () -> T,
    content: @Composable (T) -> Unit
) {
    var attempt by remember(requestKey) { mutableIntStateOf(0) }
    var state by remember(requestKey, attempt) { mutableStateOf<RequestState<T>>(RequestState.Loading) }
    LaunchedEffect(requestKey, attempt) {
        state = try {
            RequestState.Loaded(fetch())
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (failure: Exception) {
            RequestState.Failed
        }
    }
    when (val current = state) {
        RequestState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        RequestState.Failed -> Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Couldn’t load contact data. Check your connection and try again.")
            Spacer(Modifier.height(12.dp))
            Button(onClick = { attempt++ }) { Text("Retry") }
        }
        is RequestState.Loaded -> content(current.result)
    }
}
