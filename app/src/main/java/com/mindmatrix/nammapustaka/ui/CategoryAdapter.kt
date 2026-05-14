package com.mindmatrix.nammapustaka.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.mindmatrix.nammapustaka.R

class CategoryAdapter(
    private var categories: List<String>,
    private var selectedCategory: String,
    private val onCategorySelected: (String) -> Unit
) : RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category, parent, false) as TextView
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        holder.textView.text = category
        holder.textView.isSelected = category == selectedCategory
        holder.textView.setTextColor(holder.textView.context.getColor(if (category == selectedCategory) android.R.color.white else R.color.ink))
        holder.textView.setOnClickListener {
            selectedCategory = category
            notifyDataSetChanged()
            onCategorySelected(category)
        }
    }

    override fun getItemCount(): Int = categories.size

    class CategoryViewHolder(val textView: TextView) : RecyclerView.ViewHolder(textView)
}
