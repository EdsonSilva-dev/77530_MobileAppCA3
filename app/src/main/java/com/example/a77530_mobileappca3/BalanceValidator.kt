package com.example.a77530_mobileappca3

private val decimal = Regex("""[0-9]+(?:\.[0-9]+)?|\.[0-9]+""")

fun isValidBalance(input: String): Boolean {
    val text = input.trim()
    val value = text.toDoubleOrNull() ?: return false
    return value.isFinite() && value > 0 && decimal.matches(text)
}
