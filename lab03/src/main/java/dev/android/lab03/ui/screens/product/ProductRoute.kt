package dev.android.lab03.ui.screens.product
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable fun ProductRoute(onBack: () -> Unit, model: ProductViewModel = viewModel()) {
    ProductScreen(model.product, model.quantity, model.totalPrice, model.isFavorite,
        model::increase, model::decrease, model::toggleFavorite, onBack)
}
