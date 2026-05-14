package com.mindmatrix.nammapustaka

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.mindmatrix.nammapustaka.data.LibraryRepository
import com.mindmatrix.nammapustaka.model.Book
import com.mindmatrix.nammapustaka.ui.BookAdapter
import com.mindmatrix.nammapustaka.ui.CategoryAdapter
import com.mindmatrix.nammapustaka.ui.LeaderboardAdapter
import com.mindmatrix.nammapustaka.util.QrCodeGenerator

class MainActivity : AppCompatActivity() {
    private lateinit var repository: LibraryRepository
    private lateinit var bookAdapter: BookAdapter
    private lateinit var leaderboardAdapter: LeaderboardAdapter
    private lateinit var searchEditText: EditText
    private var selectedCategory = "All"
    private var query = ""
    private var listMode = ListMode.ALL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repository = LibraryRepository(this)
        setupCategories()
        setupBooks()
        setupLeaderboard()
        setupSearch()
        setupStats()
        setupCameraActions()
        render()
    }

    private fun setupCategories() {
        val categoryRecyclerView = findViewById<RecyclerView>(R.id.categoryRecyclerView)
        categoryRecyclerView.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        categoryRecyclerView.adapter = CategoryAdapter(repository.categories(), selectedCategory) { category ->
            selectedCategory = category
            render()
        }
    }

    private fun setupBooks() {
        val booksRecyclerView = findViewById<RecyclerView>(R.id.booksRecyclerView)
        bookAdapter = BookAdapter(
            onBorrow = { book -> borrow(book) },
            onShowQr = { book -> showQrCode(book) },
            onReturn = { book -> returnBook(book) },
            onReview = { book, rating, note -> review(book, rating, note) }
        )
        booksRecyclerView.layoutManager = LinearLayoutManager(this)
        booksRecyclerView.adapter = bookAdapter
    }

    private fun setupLeaderboard() {
        val leaderboardRecyclerView = findViewById<RecyclerView>(R.id.leaderboardRecyclerView)
        leaderboardAdapter = LeaderboardAdapter()
        leaderboardRecyclerView.layoutManager = LinearLayoutManager(this)
        leaderboardRecyclerView.adapter = leaderboardAdapter
    }

    private fun setupSearch() {
        searchEditText = findViewById(R.id.searchEditText)
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString().orEmpty()
                render()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
    }

    private fun setupStats() {
        findViewById<TextView>(R.id.totalBooksText).setOnClickListener {
            showListMode(ListMode.ALL)
        }
        findViewById<TextView>(R.id.borrowedText).setOnClickListener {
            showListMode(ListMode.BORROWED)
        }
        findViewById<TextView>(R.id.overdueText).setOnClickListener {
            showListMode(ListMode.OVERDUE)
        }
        findViewById<TextView>(R.id.alertsText).setOnClickListener {
            showListMode(ListMode.OVERDUE)
        }
    }

    private fun setupCameraActions() {
        findViewById<Button>(R.id.addBookButton).setOnClickListener {
            try {
                startActivity(Intent(this, AddBookActivity::class.java))
            } catch (error: Exception) {
                Toast.makeText(this, "Add Book screen could not open. Please reinstall the latest APK.", Toast.LENGTH_LONG).show()
            }
        }
        findViewById<Button>(R.id.liveQrButton).setOnClickListener {
            startActivity(Intent(this, QrScannerActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (::bookAdapter.isInitialized) {
            setupCategories()
            render()
        }
    }

    private fun showListMode(mode: ListMode) {
        listMode = mode
        selectedCategory = "All"
        if (query.isNotBlank()) {
            searchEditText.setText("")
        } else {
            render()
        }
    }

    private fun borrow(book: Book) {
        val message = if (repository.borrow(book.id)) {
            "Borrowed ${book.title}. Return within 14 days."
        } else {
            "This book cannot be borrowed right now."
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        render()
    }

    private fun showQrCode(book: Book) {
        val qrText = "NammaPustaka:${book.id}"
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 24, 36, 12)
        }
        val imageView = ImageView(this).apply {
            setImageBitmap(QrCodeGenerator.create(qrText))
            adjustViewBounds = true
            contentDescription = "QR code for ${book.title}"
        }
        val textView = TextView(this).apply {
            text = "$qrText\nAlso scans as: ${book.id} or ${book.id.removePrefix("b")}"
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
            setPadding(0, 18, 0, 0)
        }
        container.addView(imageView)
        container.addView(textView)

        AlertDialog.Builder(this)
            .setTitle(book.title)
            .setView(container)
            .setPositiveButton("Close", null)
            .show()
    }

    private fun returnBook(book: Book) {
        val message = if (repository.returnBook(book.id)) {
            "Returned ${book.title}. Thank you."
        } else {
            "This book is not in your borrowed list."
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        render()
    }

    private fun review(book: Book, rating: Float, note: String) {
        if (rating <= 0f) {
            Toast.makeText(this, "Please choose a star rating.", Toast.LENGTH_SHORT).show()
            return
        }
        repository.submitReview(book.id, rating, note)
        Toast.makeText(this, "Review saved for ${book.title}.", Toast.LENGTH_SHORT).show()
        render()
    }

    private fun render() {
        val books = filteredBooks()
        val borrowedIds = repository.borrowedIds()
        val reservedIds = repository.reservedIds()
        val overdueIds = repository.overdueBookIds()
        val reviews = repository.books().mapNotNull { book ->
            repository.reviewFor(book.id)?.let { review -> book.id to review }
        }.toMap()

        findViewById<TextView>(R.id.totalBooksText).text = "${repository.books().sumOf { it.totalCopies }}\nAll Books\nOpen"
        findViewById<TextView>(R.id.borrowedText).text = "${borrowedIds.size}\nBorrowed\nOpen"
        findViewById<TextView>(R.id.overdueText).text = "${overdueIds.size}\nOverdue\nOpen"
        findViewById<TextView>(R.id.alertsText).text = repository.overdueAlerts().takeIf { it.isNotEmpty() }
            ?.joinToString(separator = "\n")
            ?: "No overdue books today. Tap Borrowed to see books you can return."

        bookAdapter.submitList(books, borrowedIds, reservedIds, reviews)
        leaderboardAdapter.submitList(repository.leaderboard())
    }

    private fun filteredBooks(): List<Book> {
        val cleanQuery = query.trim().lowercase()
        val modeFilteredBooks = when (listMode) {
            ListMode.ALL -> repository.books()
            ListMode.BORROWED -> repository.books().filter { repository.borrowedIds().contains(it.id) }
            ListMode.OVERDUE -> repository.books().filter { repository.overdueBookIds().contains(it.id) }
        }
        return modeFilteredBooks.filter { book ->
            val categoryMatches = selectedCategory == "All" || book.category == selectedCategory
            val queryMatches = cleanQuery.isBlank() ||
                book.title.lowercase().contains(cleanQuery) ||
                book.author.lowercase().contains(cleanQuery)
            categoryMatches && queryMatches
        }
    }

    private enum class ListMode {
        ALL,
        BORROWED,
        OVERDUE
    }
}
