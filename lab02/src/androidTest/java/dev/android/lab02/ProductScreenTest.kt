package dev.android.lab02

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class ProductScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()
    @Test fun quantityPurchaseAndRecreation() {
        compose.onNodeWithText("−").assertIsNotEnabled()
        compose.onNodeWithText("+").performClick()
        compose.onNodeWithText("2", substring = false).assertExists()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("2", substring = false).assertExists()
        compose.onNodeWithText("Купить").performScrollTo().performClick()
        compose.onNodeWithText("Товар добавлен!", substring = true).assertExists()
        compose.onNodeWithText("−").performClick()
        compose.onNodeWithText("−").assertIsNotEnabled()
        compose.onNodeWithText("Товар добавлен!", substring = true).assertDoesNotExist()
        repeat(999) { compose.onNodeWithText("+").performClick() }
        compose.onNodeWithText("1000", substring = false).assertExists()
        compose.onNodeWithText("Итого: 2\u00a0500\u00a0000 ₽").assertExists()
        compose.onNodeWithText("Купить").performClick()
        compose.onNodeWithText("1000 шт.", substring = true).assertExists()
    }
}
