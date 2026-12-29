package uk.org.ndovu.valuedash.ui.util

import java.util.Locale

/** Basket item names compared the way a shopper would: "milk", "Milk " and "MILK" are the same item. */
object Basket {
    fun key(name: String): String = name.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)
    fun contains(items: List<String>, name: String): Boolean = items.any { key(it) == key(name) }
    fun dedupe(items: List<String>): List<String> = items.filter { it.isNotBlank() }.distinctBy { key(it) }
}
