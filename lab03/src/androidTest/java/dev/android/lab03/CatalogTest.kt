package dev.android.lab03

import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import dev.android.lab03.ui.LabTheme
import dev.android.lab03.ui.screens.product.ProductRoute
import dev.android.lab03.ui.screens.product.ProductViewModel

class CatalogTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @Test fun quantityContinuesPast999WithoutOverflow() {
        val model = ProductViewModel(SavedStateHandle(mapOf("productId" to 1, "quantity" to 999)))
        compose.runOnUiThread {
            compose.activity.setContent { LabTheme { ProductRoute(onBack = {}, model = model) } }
        }
        compose.onNodeWithText("999").assertExists()
        compose.onNodeWithText("+").performClick()
        compose.onNodeWithText("1000").assertExists()
        compose.runOnIdle {
            assertEquals(50_000_000L, model.totalPrice)
            val maximum = ProductViewModel(SavedStateHandle(mapOf("productId" to 1, "quantity" to Int.MAX_VALUE)))
            maximum.increase()
            assertEquals(Int.MAX_VALUE, maximum.quantity)
            assertEquals(50_000L * Int.MAX_VALUE, maximum.totalPrice)
        }
    }
    @Test fun selectedProductAndSavedState() {
        compose.onNodeWithText("Смартфон").performScrollTo().performClick()
        compose.onNodeWithText("Смартфон").assertExists()
        compose.onNodeWithText("Ноутбук").assertDoesNotExist()
        compose.onNodeWithText("−").assertIsNotEnabled()
        compose.onNodeWithText("+").performClick()
        compose.onNodeWithText("В избранное").performClick()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("2").assertExists()
        compose.onNodeWithText("В избранном").assertExists()
        compose.onNodeWithText("Назад").performClick()
        compose.onNodeWithText("Избранное").performClick()
        compose.waitUntil(5_000) {
            compose.onAllNodesWithText("Список избранных товаров пока недоступен", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithText("Список избранных товаров пока недоступен", substring = true).assertExists()
    }
}
