package dev.android.lab03.ui.screens.product

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import dev.android.lab03.data.ProductCatalog
import dev.android.lab03.navigation.ProductDetails

class ProductViewModel(handle: SavedStateHandle) : ViewModel() {
    val product = ProductCatalog.findById(handle.toRoute<ProductDetails>().productId)
    var quantity by mutableIntStateOf((handle["quantity"] ?: 1).coerceAtLeast(1))
        private set
    var isFavorite by mutableStateOf(handle["favorite"] ?: false)
        private set

    private val savedState = handle

    val totalPrice: Long
        get() = (product?.price ?: 0L) * quantity

    fun increase() {
        if (quantity == Int.MAX_VALUE) return
        quantity++
        savedState["quantity"] = quantity
    }

    fun decrease() {
        if (quantity > 1) {
            quantity--
            savedState["quantity"] = quantity
        }
    }

    fun toggleFavorite() {
        isFavorite = !isFavorite
        savedState["favorite"] = isFavorite
    }
}
