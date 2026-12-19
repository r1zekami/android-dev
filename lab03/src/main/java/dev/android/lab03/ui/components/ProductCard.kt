package dev.android.lab03.ui.components
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.android.lab03.model.Product
import java.text.NumberFormat
import java.util.Locale

fun rub(value: Long): String = NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")).format(value) + " ₽"
@Composable fun ProductCard(product: Product, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(product.name, style = MaterialTheme.typography.titleLarge)
            Text(product.description)
            Text(rub(product.price), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
        }
    }
}
