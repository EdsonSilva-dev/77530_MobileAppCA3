package com.example.a77530_mobileappca3

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable
fun Customers(total: Boolean) {
    val context = LocalContext.current
    var rows by remember { mutableStateOf<List<Customer>?>(null) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    fun refresh() {
        busy = true
        rows = null
        message = "Loading customers…"
        CustomerRepository.request(context, null) { result, status ->
            rows = result
            message = status
            busy = false
        }
    }
    LaunchedEffect(Unit) { if (!total) refresh() }
    Action(if (total) "Calculate Total Balance" else "Refresh Customers", !busy) { refresh() }
    if (message.isNotEmpty()) Text(message)
    rows?.let { customers ->
        Text("Total customers: ${customers.size}")
        if (total) {
            Text("Total customer balance: ${customers.sumOf { it.balance }.formatted()}")
        } else LazyColumn {
            items(customers) {
                Text("ID: ${it.id}   Name: ${it.name}\nLocation: ${it.location}   Balance: ${it.balance.formatted()}\n")
            }
        }
    }
}
