package dev.android.lab03.navigation
import kotlinx.serialization.Serializable
@Serializable data object Home
@Serializable data object Favorites
@Serializable data class ProductDetails(val productId: Int)
