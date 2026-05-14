package com.mindmatrix.nammapustaka.data

import android.content.Context
import com.mindmatrix.nammapustaka.model.Book
import com.mindmatrix.nammapustaka.model.LeaderboardEntry
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class LibraryRepository(context: Context) {
    private val preferences = context.getSharedPreferences("namma_pustaka_library", Context.MODE_PRIVATE)

    private val baseBooks = listOf(
        Book("b1", "Karnataka Folk Tales", "A. K. Ramanujan", "Stories", 6, 2, "Short folk stories that are easy for younger readers to discuss aloud.", 4.6f, 18, "ಕರ್ನಾಟಕದ ಜನಪದ ಕಥೆಗಳು ಮಕ್ಕಳಿಗೆ ಸರಳವಾಗಿ ಓದಲು ಮತ್ತು ತರಗತಿಯಲ್ಲಿ ಚರ್ಚಿಸಲು ಸಹಾಯಕವಾಗಿವೆ."),
        Book("b2", "Wings of Fire", "A. P. J. Abdul Kalam", "Biography", 4, 1, "An inspiring life story for students who enjoy science and public service.", 4.8f, 25, "ವಿಜ್ಞಾನ, ಪರಿಶ್ರಮ ಮತ್ತು ದೇಶಸೇವೆಯ ಬಗ್ಗೆ ವಿದ್ಯಾರ್ಥಿಗಳಿಗೆ ಪ್ರೇರಣೆ ನೀಡುವ ಜೀವನ ಕಥೆ."),
        Book("b3", "Mathematics Made Simple", "R. S. Aggarwal", "Textbook", 8, 3, "Practice-friendly arithmetic and problem solving for classroom revision.", 4.2f, 11, "ಗಣಿತ ಅಭ್ಯಾಸ, ಲೆಕ್ಕಾಚಾರ ಮತ್ತು ಸಮಸ್ಯೆ ಪರಿಹಾರವನ್ನು ಸುಲಭವಾಗಿ ಕಲಿಯಲು ಸಹಾಯ ಮಾಡುವ ಪುಸ್ತಕ."),
        Book("b4", "Kuvempu Stories", "Kuvempu", "Kannada", 5, 2, "A Kannada literature starter with stories suited for shared reading periods.", 4.7f, 20, "ಕುವೆಂಪು ಅವರ ಕಥೆಗಳು ವಿದ್ಯಾರ್ಥಿಗಳಲ್ಲಿ ಕನ್ನಡ ಓದುವ ಅಭ್ಯಾಸ, ಕಲ್ಪನೆ ಮತ್ತು ಭಾಷಾ ಪ್ರೀತಿ ಬೆಳೆಸಲು ಸಹಾಯ ಮಾಡುತ್ತವೆ."),
        Book("b5", "Everyday Science", "Dr. Pushpa M. Bhargava", "Science", 7, 2, "Simple science concepts connected to daily life and local examples.", 4.3f, 13, "ದೈನಂದಿನ ಜೀವನದಲ್ಲಿ ಕಾಣುವ ವಿಜ್ಞಾನ ವಿಚಾರಗಳನ್ನು ಸರಳ ಉದಾಹರಣೆಗಳೊಂದಿಗೆ ವಿವರಿಸುವ ಪುಸ್ತಕ."),
        Book("b6", "India: A History", "Romila Thapar", "History", 3, 1, "A compact introduction to Indian history for curious senior students.", 4.1f, 9, "ಭಾರತದ ಇತಿಹಾಸವನ್ನು ಆಸಕ್ತಿಯಿಂದ ತಿಳಿಯಲು ಬಯಸುವ ಹಿರಿಯ ವಿದ್ಯಾರ್ಥಿಗಳಿಗೆ ಸರಳ ಪರಿಚಯ."),
        Book("b7", "English Grammar Garden", "Meera Nair", "Language", 9, 4, "Grammar lessons and small exercises for confident classroom writing.", 4.0f, 15, "ಇಂಗ್ಲಿಷ್ ವ್ಯಾಕರಣ ಮತ್ತು ಬರವಣಿಗೆ ಕೌಶಲ್ಯವನ್ನು ಅಭ್ಯಾಸ ಮಾಡಲು ಸಹಾಯ ಮಾಡುವ ಚಿಕ್ಕ ಪಾಠಗಳು."),
        Book("b8", "The Blue Umbrella", "Ruskin Bond", "Stories", 5, 3, "A gentle story that works well for reading clubs and book reviews.", 4.5f, 17, "ಓದುಗರ ಕ್ಲಬ್ ಮತ್ತು ಪುಸ್ತಕ ವಿಮರ್ಶೆಗೆ ಸೂಕ್ತವಾದ ಮನಸ್ಸಿಗೆ ಹತ್ತಿರವಾದ ಮೃದು ಕಥೆ.")
    )

    init {
        if (!preferences.getBoolean(KEY_SEEDED, false)) {
            preferences.edit()
                .putBoolean(KEY_SEEDED, true)
                .putStringSet(KEY_BORROWED, setOf("b4"))
                .putStringSet(KEY_RESERVED, setOf("b6"))
                .putString(KEY_DUE_DATES, JSONObject().put("b4", todayDay() - 3).toString())
                .putString(KEY_REVIEWS, JSONObject().toString())
                .apply()
        }
    }

    fun books(): List<Book> = (baseBooks + customBooks()).map { book ->
        val studentReview = reviewFor(book.id)
        if (studentReview == null) {
            book
        } else {
            val newCount = book.reviewCount + 1
            val newRating = ((book.averageRating * book.reviewCount) + studentReview.rating) / newCount
            book.copy(averageRating = newRating, reviewCount = newCount)
        }
    }

    fun categories(): List<String> = listOf("All") + books().map { it.category }.distinct().sorted()

    fun borrowedIds(): Set<String> = preferences.getStringSet(KEY_BORROWED, emptySet()).orEmpty()

    fun reservedIds(): Set<String> = preferences.getStringSet(KEY_RESERVED, emptySet()).orEmpty()

    fun borrow(bookId: String): Boolean {
        val book = books().firstOrNull { it.id == bookId } ?: return false
        if (book.availableCopies == 0 || borrowedIds().contains(bookId)) return false

        val borrowed = borrowedIds().toMutableSet().also { it.add(bookId) }
        val dueDates = dueDates().apply { put(bookId, todayDay() + 14) }
        preferences.edit()
            .putStringSet(KEY_BORROWED, borrowed)
            .putString(KEY_DUE_DATES, dueDates.toString())
            .apply()
        return true
    }

    fun returnBook(bookId: String): Boolean {
        if (!borrowedIds().contains(bookId)) return false

        val borrowed = borrowedIds().toMutableSet().also { it.remove(bookId) }
        val dueDates = dueDates().apply { remove(bookId) }
        preferences.edit()
            .putStringSet(KEY_BORROWED, borrowed)
            .putString(KEY_DUE_DATES, dueDates.toString())
            .apply()
        return true
    }

    fun reserve(bookId: String): Boolean {
        if (borrowedIds().contains(bookId)) return false
        val reserved = reservedIds().toMutableSet()
        val changed = reserved.add(bookId)
        preferences.edit().putStringSet(KEY_RESERVED, reserved).apply()
        return changed
    }

    fun submitReview(bookId: String, rating: Float, note: String) {
        val reviews = reviews()
        reviews.put(bookId, JSONObject().put("rating", rating).put("note", note.trim()))
        preferences.edit().putString(KEY_REVIEWS, reviews.toString()).apply()
    }

    fun addBook(
        title: String,
        author: String,
        category: String,
        englishSummary: String,
        kannadaSummary: String,
        coverUri: String?
    ): Book {
        val newBook = Book(
            id = nextBookId(),
            title = title.trim(),
            author = author.trim(),
            category = category.trim().ifBlank { "New" },
            totalCopies = 1,
            borrowedCopies = 0,
            summary = englishSummary.trim(),
            averageRating = 0f,
            reviewCount = 0,
            kannadaSummary = kannadaSummary.trim(),
            coverUri = coverUri
        )
        val array = customBooksJson()
        array.put(newBook.toJson())
        preferences.edit().putString(KEY_CUSTOM_BOOKS, array.toString()).apply()
        return newBook
    }

    fun borrowByQrValue(value: String): Book? {
        val cleanValue = value.trim()
        val possibleIds = qrCandidates(cleanValue)
        val book = books().firstOrNull {
            possibleIds.any { candidate -> it.id.equals(candidate, ignoreCase = true) } ||
                it.title.equals(cleanValue, ignoreCase = true)
        } ?: return null
        return book.takeIf { borrow(it.id) }
    }

    fun findBookByQrValue(value: String): Book? {
        val cleanValue = value.trim()
        val possibleIds = qrCandidates(cleanValue)
        return books().firstOrNull {
            possibleIds.any { candidate -> it.id.equals(candidate, ignoreCase = true) } ||
                it.title.equals(cleanValue, ignoreCase = true)
        }
    }

    fun reviewFor(bookId: String): StudentReview? {
        val item = reviews().optJSONObject(bookId) ?: return null
        return StudentReview(
            rating = item.optDouble("rating", 0.0).toFloat(),
            note = item.optString("note")
        )
    }

    fun overdueAlerts(): List<String> {
        return overdueBookIds().mapNotNull { id ->
            val dueDay = dueDates().optLong(id, Long.MAX_VALUE)
            val book = books().firstOrNull { it.id == id }
            val days = todayDay() - dueDay
            book?.let { "${it.title} is overdue by $days day(s). Please return it to the library shelf." }
        }
    }

    fun overdueBookIds(): Set<String> {
        val today = todayDay()
        return borrowedIds().mapNotNull { id ->
            val dueDay = dueDates().optLong(id, Long.MAX_VALUE)
            val book = books().firstOrNull { it.id == id }
            if (book != null && dueDay < today) {
                id
            } else {
                null
            }
        }.toSet()
    }

    fun leaderboard(): List<LeaderboardEntry> {
        val myScore = 9 + borrowedIds().size + reviews().length()
        return listOf(
            LeaderboardEntry("Asha R", 18),
            LeaderboardEntry("Rahul K", 15),
            LeaderboardEntry("You", myScore),
            LeaderboardEntry("Meena S", 10),
            LeaderboardEntry("Shivaraj P", 8)
        ).sortedByDescending { it.booksRead }
    }

    fun simulateQrBorrow(): Book? {
        val borrowed = borrowedIds()
        val nextBook = books().firstOrNull { it.availableCopies > 0 && !borrowed.contains(it.id) }
        return nextBook?.takeIf { borrow(it.id) }
    }

    private fun customBooks(): List<Book> {
        val array = customBooksJson()
        return (0 until array.length()).mapNotNull { index ->
            array.optJSONObject(index)?.toBook()
        }
    }

    private fun customBooksJson(): JSONArray = JSONArray(preferences.getString(KEY_CUSTOM_BOOKS, "[]") ?: "[]")

    private fun nextBookId(): String {
        val highestNumber = books()
            .mapNotNull { book -> book.id.removePrefix("b").toIntOrNull() }
            .maxOrNull() ?: 0
        return "b${highestNumber + 1}"
    }

    private fun qrCandidates(value: String): Set<String> {
        val withoutPrefix = if (value.startsWith("NammaPustaka:", ignoreCase = true)) {
            value.substringAfter(":").trim()
        } else {
            value.trim()
        }
        val numericOnly = withoutPrefix.toIntOrNull()?.let { "b$it" }
        return setOfNotNull(
            value,
            withoutPrefix,
            withoutPrefix.lowercase(),
            numericOnly
        )
    }

    private fun Book.toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("author", author)
        .put("category", category)
        .put("totalCopies", totalCopies)
        .put("borrowedCopies", borrowedCopies)
        .put("summary", summary)
        .put("averageRating", averageRating.toDouble())
        .put("reviewCount", reviewCount)
        .put("kannadaSummary", kannadaSummary)
        .put("coverUri", coverUri)

    private fun JSONObject.toBook(): Book = Book(
        id = optString("id"),
        title = optString("title"),
        author = optString("author"),
        category = optString("category", "New"),
        totalCopies = optInt("totalCopies", 1),
        borrowedCopies = optInt("borrowedCopies", 0),
        summary = optString("summary"),
        averageRating = optDouble("averageRating", 0.0).toFloat(),
        reviewCount = optInt("reviewCount", 0),
        kannadaSummary = optString("kannadaSummary"),
        coverUri = optString("coverUri").takeIf { it.isNotBlank() && it != "null" }
    )

    private fun dueDates(): JSONObject = JSONObject(preferences.getString(KEY_DUE_DATES, "{}") ?: "{}")

    private fun reviews(): JSONObject = JSONObject(preferences.getString(KEY_REVIEWS, "{}") ?: "{}")

    private fun todayDay(): Long = TimeUnit.MILLISECONDS.toDays(System.currentTimeMillis())

    data class StudentReview(val rating: Float, val note: String)

    companion object {
        private const val KEY_SEEDED = "seeded"
        private const val KEY_BORROWED = "borrowed"
        private const val KEY_RESERVED = "reserved"
        private const val KEY_DUE_DATES = "due_dates"
        private const val KEY_REVIEWS = "reviews"
        private const val KEY_CUSTOM_BOOKS = "custom_books"
    }
}
