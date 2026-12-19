package dev.android.lab03.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable fun FavoritesScreen(onBack: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.safeDrawingPadding().padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("Избранное", style = MaterialTheme.typography.headlineLarge)
            Text("Список избранных товаров пока недоступен. Вы можете отметить понравившийся товар на его странице.")
            Button(onClick = onBack) { Text("Назад") }
        }
    }
}
