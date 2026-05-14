package com.mindmatrix.nammapustaka.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RatingBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mindmatrix.nammapustaka.R
import com.mindmatrix.nammapustaka.data.LibraryRepository
import com.mindmatrix.nammapustaka.model.Book
import java.util.Locale

class BookAdapter(
    private val onBorrow: (Book) -> Unit,
    private val onShowQr: (Book) -> Unit,
    private val onReturn: (Book) -> Unit,
    private val onReview: (Book, Float, String) -> Unit
) : RecyclerView.Adapter<BookAdapter.BookViewHolder>() {

    private var books: List<Book> = emptyList()
    private var borrowedIds: Set<String> = emptySet()
    private var reservedIds: Set<String> = emptySet()
    private var reviews: Map<String, LibraryRepository.StudentReview> = emptyMap()

    fun submitList(
        newBooks: List<Book>,
        newBorrowedIds: Set<String>,
        newReservedIds: Set<String>,
        newReviews: Map<String, LibraryRepository.StudentReview>
    ) {
        books = newBooks
        borrowedIds = newBorrowedIds
        reservedIds = newReservedIds
        reviews = newReviews
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_book, parent, false)
        return BookViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        val book = books[position]
        val borrowed = borrowedIds.contains(book.id)
        val reserved = reservedIds.contains(book.id)
        val review = reviews[book.id]

        holder.coverImage.visibility = if (book.coverUri.isNullOrBlank()) View.GONE else View.VISIBLE
        if (!book.coverUri.isNullOrBlank()) {
            holder.coverImage.setImageURI(android.net.Uri.parse(book.coverUri))
        }
        holder.titleText.text = book.title
        holder.metaText.text = "${book.author} - ${book.category} - ${book.availableCopies}/${book.totalCopies} available"
        holder.summaryText.text = "ಕನ್ನಡ ಸಾರಾಂಶ: ${book.kannadaSummary}\n\nEnglish: ${book.summary}"
        holder.statusText.text = statusText(book, borrowed, reserved)
        holder.ratingBar.rating = review?.rating ?: book.averageRating
        holder.reviewEditText.setText(review?.note.orEmpty())
        holder.borrowButton.isEnabled = !borrowed && book.availableCopies > 0
        holder.borrowButton.text = if (borrowed) "Borrowed" else "Borrow"
        holder.borrowButton.alpha = if (holder.borrowButton.isEnabled) 1f else 0.45f
        holder.returnButton.isEnabled = borrowed
        holder.returnButton.alpha = if (borrowed) 1f else 0.45f
        holder.reviewButton.text = if (review == null) "Submit Review" else "Update Review"

        holder.borrowButton.setOnClickListener { onBorrow(book) }
        holder.showQrButton.setOnClickListener { onShowQr(book) }
        holder.returnButton.setOnClickListener { onReturn(book) }
        holder.reviewButton.setOnClickListener {
            onReview(book, holder.ratingBar.rating, holder.reviewEditText.text.toString())
        }
    }

    override fun getItemCount(): Int = books.size

    private fun statusText(book: Book, borrowed: Boolean, reserved: Boolean): String {
        val rating = String.format(Locale.US, "%.1f", book.averageRating)
        val prefix = when {
            borrowed -> "Borrowed by you - return button enabled"
            book.availableCopies == 0 -> "No copy available"
            else -> "Ready to borrow"
        }
        return "$prefix - Rating $rating (${book.reviewCount} reviews)\nQR ID: ${book.id} | QR text: NammaPustaka:${book.id}"
    }

    class BookViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val coverImage: ImageView = itemView.findViewById(R.id.coverImage)
        val titleText: TextView = itemView.findViewById(R.id.titleText)
        val metaText: TextView = itemView.findViewById(R.id.metaText)
        val summaryText: TextView = itemView.findViewById(R.id.summaryText)
        val statusText: TextView = itemView.findViewById(R.id.statusText)
        val borrowButton: Button = itemView.findViewById(R.id.borrowButton)
        val showQrButton: Button = itemView.findViewById(R.id.showQrButton)
        val returnButton: Button = itemView.findViewById(R.id.returnButton)
        val ratingBar: RatingBar = itemView.findViewById(R.id.ratingBar)
        val reviewEditText: EditText = itemView.findViewById(R.id.reviewEditText)
        val reviewButton: Button = itemView.findViewById(R.id.reviewButton)
    }
}
