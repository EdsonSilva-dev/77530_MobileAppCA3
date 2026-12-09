package com.example.a77530_mobileappca3

import org.junit.Assert.*
import org.junit.Test

class BalanceValidatorTest {
    @Test fun integer() = assertTrue(isValidBalance("100"))
    @Test fun decimal() = assertTrue(isValidBalance("50.50"))
    @Test fun smallDecimal() = assertTrue(isValidBalance("0.01"))
    @Test fun negative() = assertFalse(isValidBalance("-100"))
    @Test fun zero() = assertFalse(isValidBalance("0"))
    @Test fun text() = assertFalse(isValidBalance("abc"))
    @Test fun empty() = assertFalse(isValidBalance(""))
    @Test fun spaces() = assertFalse(isValidBalance("   "))
    @Test fun nan() = assertFalse(isValidBalance("NaN"))
    @Test fun infinity() = assertFalse(isValidBalance("Infinity"))
    @Test fun decimalZero() = assertFalse(isValidBalance("0.00"))
    @Test fun overflow() = assertFalse(isValidBalance("1e999"))
}
