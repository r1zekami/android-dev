package dev.android.lab03.ui.screens.product
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.android.lab03.model.Product
import dev.android.lab03.ui.components.rub

@Composable fun ProductScreen(product: Product?, quantity: Int, total: Long, favorite: Boolean,
    onIncrease: () -> Unit, onDecrease: () -> Unit, onFavorite: () -> Unit, onBack: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)) {
            TextButton(onClick = onBack) { Text("Назад") }
            if (product == null) { Text("Товар не найден", style = MaterialTheme.typography.headlineMedium) }
            else {
                Text(product.name, style = MaterialTheme.typography.headlineLarge)
                Text("${rub(product.price)} / шт.", style = MaterialTheme.typography.titleLarge)
                Text(product.description)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    OutlinedButton(onClick = onDecrease, enabled = quantity > 1) { Text("−") }
                    Text("$quantity", style = MaterialTheme.typography.headlineMedium)
                    OutlinedButton(onClick = onIncrease, enabled = quantity < Int.MAX_VALUE) { Text("+") }
                }
                Text("Итого: ${rub(total)}", style = MaterialTheme.typography.headlineSmall)
                Button(onClick = onFavorite, modifier = Modifier.fillMaxWidth()) { Text(if (favorite) "В избранном" else "В избранное") }
            }
        }
    }
}
