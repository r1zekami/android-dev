package dev.android.lab05
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.android.lab05.ui.LabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LabTheme {
                UsersScreen()
            }
        }
    }
}

@Composable
fun UsersScreen(model: UserViewModel = viewModel()) {
    val state by model.state.collectAsStateWithLifecycle()

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            modifier = Modifier.safeDrawingPadding(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Text("КОНТАКТЫ", color = MaterialTheme.colorScheme.primary) }
            item { Text("Пользователи", style = MaterialTheme.typography.headlineLarge) }
            item { Text("Контакты из JSONPlaceholder") }

            when (val current = state) {
                UserState.Loading -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator()
                        Text("Загрузка...")
                    }
                }

                is UserState.Error -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(current.message, color = MaterialTheme.colorScheme.error)
                        Button(onClick = model::load) {
                            Text("Повторить")
                        }
                    }
                }

                is UserState.Content -> {
                    item {
                        OutlinedButton(onClick = model::load) {
                            Text("Обновить")
                        }
                    }
                    if (current.users.isEmpty()) {
                        item { Text("Пользователей пока нет") }
                    }
                    items(current.users, key = { it.id }) { user ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(user.name, style = MaterialTheme.typography.titleLarge)
                                Text(user.email, color = MaterialTheme.colorScheme.primary)
                                Text(user.phone)
                            }
                        }
                    }
                }
            }
        }
    }
}
