package dev.android.lab03.data
import dev.android.lab03.model.Product

object ProductCatalog {
    val products = listOf(
        Product(1, "Ноутбук", 50000, "14-дюймовый экран, 16 ГБ памяти и лёгкий корпус для учёбы и работы."),
        Product(2, "Смартфон", 30000, "Яркий OLED-экран, отличная камера и аккумулятор на целый день."),
        Product(3, "Наушники", 5000, "Беспроводные наушники с шумоподавлением и удобным зарядным футляром.")
    )
    fun findById(id: Int): Product? = products.find { it.id == id }
}
