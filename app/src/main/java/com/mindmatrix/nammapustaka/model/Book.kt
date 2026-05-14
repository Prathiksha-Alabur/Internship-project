package com.mindmatrix.nammapustaka.model

data class Book(
    val id: String,
    val title: String,
    val author: String,
    val category: String,
    val totalCopies: Int,
    val borrowedCopies: Int,
    val summary: String,
    val averageRating: Float,
    val reviewCount: Int,
    val kannadaSummary: String,
    val coverUri: String? = null
) {
    val availableCopies: Int
        get() = (totalCopies - borrowedCopies).coerceAtLeast(0)
}
