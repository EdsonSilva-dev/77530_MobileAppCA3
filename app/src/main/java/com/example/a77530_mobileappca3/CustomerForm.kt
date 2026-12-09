package com.example.a77530_mobileappca3

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun CustomerForm(add: Boolean) {
    val context = LocalContext.current
    var id by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var balance by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    fun clear() {
        id = ""
        name = ""
        location = ""
        balance = ""
        status = ""
    }
    @Composable
    fun field(label: String, value: String, type: KeyboardType = KeyboardType.Text,
              change: (String) -> Unit) {
        OutlinedTextField(value, { status = ""; change(it) }, enabled = !saving,
            label = { Text(label) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = type))
    }
    if (add) {
        field("Customer ID", id, KeyboardType.Number) { id = it }
        field("Name", name) { name = it }
        field("Location", location) { location = it }
    }
    field("Balance (e.g. 50.50)", balance, KeyboardType.Decimal) { balance = it }
    Action(if (add) "Save Customer" else "Validate Balance", !saving) {
        val number = id.trim().toIntOrNull()
        when {
            add && (number == null || number <= 0) -> status = "Enter a positive integer ID."
            add && (name.isBlank() || location.isBlank()) -> status = "Enter name and location."
            !isValidBalance(balance) -> status = "Balance must be a positive numeric value."
            !add -> status = "Valid customer balance."
            else -> {
                saving = true
                status = "Saving…"
                val row = Customer(requireNotNull(number), name.trim(), location.trim(), balance.trim().toDouble())
                CustomerRepository.request(context, row) { result, message ->
                    saving = false
                    if (result != null) clear()
                    status = message
                }
            }
        }
    }
    if (add) Action("Clear Form", !saving) { clear() }
    Text(status)
}
