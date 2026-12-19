package dev.android.lab04
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.android.lab04.ui.LabTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LabTheme {
                TaskScreen()
            }
        }
    }
}

@Composable
fun TaskScreen(model: TaskViewModel = viewModel()) {
    val tasks by model.tasks.collectAsStateWithLifecycle()
    val error by model.error.collectAsStateWithLifecycle()
    var title by rememberSaveable { mutableStateOf("") }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("ПЛАН НА ДЕНЬ", color = MaterialTheme.colorScheme.primary)
            Text("Мои задачи", style = MaterialTheme.typography.headlineLarge)
            Text("Выполнено ${tasks.count { it.isDone }} из ${tasks.size}")
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Новая задача") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Button(
                onClick = {
                    model.add(title)
                    title = ""
                },
                enabled = title.isNotBlank(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Добавить")
            }
            error?.let { message ->
                Text(message, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = model::clearError) {
                    Text("Закрыть сообщение")
                }
            }
            if (tasks.isEmpty()) {
                Text("Пока задач нет. Добавьте первую, она сохранится после перезапуска.")
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(tasks, key = { it.id }) { task ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.isDone,
                                onCheckedChange = { model.toggle(task) }
                            )
                            Text(
                                text = task.title,
                                modifier = Modifier.weight(1f),
                                textDecoration = if (task.isDone) TextDecoration.LineThrough else null
                            )
                            TextButton(onClick = { model.delete(task) }) {
                                Text("Удалить")
                            }
                        }
                    }
                }
            }
        }
    }
}
