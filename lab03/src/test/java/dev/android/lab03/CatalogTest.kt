package dev.android.lab03
import org.junit.Assert.*
import org.junit.Test
import dev.android.lab03.data.ProductCatalog
class CatalogTest {
    @Test fun missingProductAndUniqueIds() {
        assertNull(ProductCatalog.findById(Int.MAX_VALUE))
        assertTrue(ProductCatalog.products.size >= 3)
        assertEquals(ProductCatalog.products.size, ProductCatalog.products.map { it.id }.distinct().size)
        assertTrue(ProductCatalog.products.all { it.price > 0 && it.description.isNotBlank() })
    }
}
