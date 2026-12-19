package dev.android.lab03.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.android.lab03.data.ProductCatalog
import dev.android.lab03.ui.components.ProductCard

@Composable fun HomeScreen(onProduct: (Int) -> Unit, onFavorites: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).safeDrawingPadding(),
        contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text("TECH / STORE", color = MaterialTheme.colorScheme.primary) }
        item { Text("Каталог товаров", style = MaterialTheme.typography.headlineLarge) }
        item { OutlinedButton(onClick = onFavorites) { Text("Избранное") } }
        items(ProductCatalog.products, key = { it.id }) { p -> ProductCard(p) { onProduct(p.id) } }
    }
}
