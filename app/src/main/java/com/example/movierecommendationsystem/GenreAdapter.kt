package com.example.movierecommendationsystem

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class GenreItem(
    val name: String,
    val genreId: Int,
    val isSpecial: Boolean = false,
    val specialType: String = ""
)

class GenreAdapter(
    private val genres: List<GenreItem>,
    private val onGenreClick: (GenreItem) -> Unit
) : RecyclerView.Adapter<GenreAdapter.GenreViewHolder>() {

    private var selectedPosition = 0

    class GenreViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val txtChip: TextView = itemView.findViewById(R.id.txtGenreChip)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenreViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_genre_chip, parent, false)
        return GenreViewHolder(view)
    }

    override fun onBindViewHolder(holder: GenreViewHolder, position: Int) {
        val genre = genres[position]
        holder.txtChip.text = genre.name

        if (position == selectedPosition) {
            holder.txtChip.setBackgroundResource(R.drawable.filter_selected_bg)
            holder.txtChip.setTextColor(Color.parseColor("#0E0F12"))
        } else {
            holder.txtChip.setBackgroundResource(R.drawable.filter_bg)
            holder.txtChip.setTextColor(Color.parseColor("#F4F5F7"))
        }

        holder.itemView.setOnClickListener {
            val previous = selectedPosition
            selectedPosition = holder.adapterPosition
            notifyItemChanged(previous)
            notifyItemChanged(selectedPosition)
            onGenreClick(genre)
        }
    }

    override fun getItemCount(): Int = genres.size
}
