package com.example.a77530_mobileappca3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(lightColorScheme(
                primary = Color(0xFF2E7048), onPrimary = Color.White,
                surface = Color.White, onSurface = Color.DarkGray
            )) { TrainingApp() }
        }
    }
}

fun Double.formatted() = String.format(Locale.US, "%.2f", this)

@Composable
fun Action(label: String, enabled: Boolean = true, click: () -> Unit) {
    Button(onClick = click, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
        Text(label)
    }
}

private enum class Page(val title: String, val parent: Page? = null) {
    HOME("Mobile Apps II"),
    ONE("Section 1 – Database & JUnit", HOME),
    TWO("Section 2 – APIs & Sensors", HOME),
    DATABASE("Customer Database", ONE),
    ADD("Add Customer", ONE),
    CHECK("Balance Validation", ONE),
    TOTAL("Total Balance", ONE),

    LIVE("Real-Time Sensor", TWO),
    CAPTURE("Capture & Average", TWO)
}

@Composable
private fun TrainingApp() {
    var page by rememberSaveable { mutableStateOf(Page.HOME) }
    val values = remember { mutableStateListOf<Double>() }
    val parent = page.parent
    BackHandler(parent != null) { page = parent ?: Page.HOME }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding().imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(page.title, style = MaterialTheme.typography.headlineSmall)
            key(page) {
                val listPage = page == Page.DATABASE || page == Page.CAPTURE
                val body = Modifier.weight(1f).fillMaxWidth()
                Column(if (listPage) body else body.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (page) {
                        Page.HOME, Page.ONE, Page.TWO -> {
                            if (page == Page.HOME) {
                                Text("AI Use Training", style = MaterialTheme.typography.titleLarge)
                                Text("Student ID: 77530")
                            }
                            Page.entries.filter { it.parent == page }.forEach { child ->
                                Action(child.title) { page = child }
                            }
                        }
                        Page.DATABASE, Page.TOTAL -> Customers(page == Page.TOTAL)
                        Page.ADD, Page.CHECK -> CustomerForm(page == Page.ADD)

                        Page.LIVE -> SensorScreen()
                        Page.CAPTURE -> SensorScreen(values)
                    }
                }
            }
            if (parent != null) {
                Action(if (parent == Page.HOME) "Back to Main Menu" else "Back") { page = parent }
            }
        }
    }
}
