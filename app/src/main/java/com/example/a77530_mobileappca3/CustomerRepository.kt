package com.example.a77530_mobileappca3

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source

data class Customer(val id: Int, val name: String, val location: String, val balance: Double)

object CustomerRepository {
    private val initial = listOf(
        Customer(1, "ABC", "Dublin", 100.0),
        Customer(2, "XYZ", "Dublin", 200.0),
        Customer(3, "DEF", "Cork", 50.0),
        Customer(4, "HIJ", "Limerick", 500.0)
    )

    // A null customer requests a fresh list. A save returns only its status.
    fun request(context: Context, customer: Customer?, done: (List<Customer>?, String) -> Unit) {
        if (FirebaseApp.initializeApp(context.applicationContext) == null) {
            done(null, "Firebase is not configured. Add app/google-services.json and rebuild.")
            return
        }
        fun runTransaction() {
            val db = FirebaseFirestore.getInstance()
            val records = db.collection("customers")
            db.runTransaction { transaction ->
                // Firestore requires all reads to come before any writes.
                val missing = initial.filter {
                    !transaction.get(records.document(it.id.toString())).exists()
                }
                val duplicate = customer != null && (initial.any { it.id == customer.id } ||
                    transaction.get(records.document(customer.id.toString())).exists())
                for (row in missing) transaction.set(records.document(row.id.toString()), row)
                if (customer != null && !duplicate) {
                    transaction.set(records.document(customer.id.toString()), customer)
                }
                duplicate
            }.addOnFailureListener {
                done(null, "Database operation failed. Check your connection and Firestore rules.")
            }.addOnSuccessListener { duplicate ->
                if (customer != null) {
                    if (duplicate) done(null, "Customer ID already exists.")
                    else done(emptyList(), "Customer saved.")
                } else {
                    records.get(Source.SERVER).addOnFailureListener {
                        done(null, "Could not load customers from Firestore.")
                    }.addOnSuccessListener { snapshot ->
                        val rows = runCatching {
                            snapshot.documents.map {
                                Customer(requireNotNull(it.getLong("id")).toInt(),
                                    requireNotNull(it.getString("name")),
                                    requireNotNull(it.getString("location")),
                                    requireNotNull(it.getDouble("balance")))
                            }.sortedBy { it.id }
                        }.getOrNull()
                        done(rows, if (rows == null) "Invalid customer data." else "")
                    }
                }
            }
        }
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) runTransaction()
        else auth.signInAnonymously().addOnSuccessListener { runTransaction() }
            .addOnFailureListener { done(null, "Sign-in failed. Check your connection and Anonymous Authentication.") }
    }
}
