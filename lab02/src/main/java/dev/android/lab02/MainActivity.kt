package dev.android.lab02

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.android.lab02.ui.LabTheme
import java.text.NumberFormat
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LabTheme {
                ProductCardScreen()
            }
        }
    }
}

fun totalPrice(quantity: Int): Long = quantity.coerceAtLeast(1).toLong() * 2500L

private fun rub(value: Long): String =
    NumberFormat.getIntegerInstance(Locale.forLanguageTag("ru-RU")).format(value) + " ₽"

@Composable
fun ProductCardScreen() {
    var quantity by rememberSaveable { mutableIntStateOf(1) }
    var purchase by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "02 / МАГАЗИН",
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Вещи для каждого дня",
            style = MaterialTheme.typography.headlineMedium
        )
        Card(shape = RoundedCornerShape(24.dp)) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "РЮКЗАК\nCITY / 24 L",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "Городской рюкзак",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text("Лёгкий, вместительный и удобный. Отделение для ноутбука и всё необходимое для города.")
                Text("2 500 ₽ / шт.", fontSize = 20.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = {
                            if (quantity > 1) {
                                quantity--
                                purchase = null
                            }
                        },
                        enabled = quantity > 1
                    ) {
                        Text("−")
                    }
                    Text("$quantity", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    OutlinedButton(
                        onClick = {
                            if (quantity < Int.MAX_VALUE) {
                                quantity++
                                purchase = null
                            }
                        },
                        enabled = quantity < Int.MAX_VALUE
                    ) {
                        Text("+")
                    }
                }
                Text(
                    text = "Итого: ${rub(totalPrice(quantity))}",
                    style = MaterialTheme.typography.titleLarge
                )
                Button(
                    onClick = {
                        purchase = "Товар добавлен! $quantity шт. на сумму ${rub(totalPrice(quantity))}"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Купить")
                }
                purchase?.let {
                    Text(it, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
