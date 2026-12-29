package com.example.movierecommendationsystem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class SearchChipItem(
    val name: String,
    val genreId: Int, // 0 for "All" or "Filter"
    val isFilterButton: Boolean = false
)

class SearchGenreChipAdapter(
    private val chips: List<SearchChipItem>,
    private val onChipSelected: (SearchChipItem) -> Unit
) : RecyclerView.Adapter<SearchGenreChipAdapter.ChipViewHolder>() {

    private var selectedPosition = 0

    class ChipViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtChip: TextView = view.findViewById(R.id.txtGenreChip)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChipViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_search_genre_chip, parent, false)
        return ChipViewHolder(view)
    }

    override fun onBindViewHolder(holder: ChipViewHolder, position: Int) {
        val item = chips[position]

        if (item.isFilterButton) {
            holder.txtChip.text = "${item.name}"
            holder.txtChip.setBackgroundResource(R.drawable.search_chip_unselected_bg)
        } else if (position == selectedPosition) {
            holder.txtChip.text = item.name
            holder.txtChip.setBackgroundResource(R.drawable.search_chip_selected_bg)
        } else {
            holder.txtChip.text = item.name
            holder.txtChip.setBackgroundResource(R.drawable.search_chip_unselected_bg)
        }

        holder.itemView.setOnClickListener {
            if (!item.isFilterButton) {
                val previous = selectedPosition
                selectedPosition = holder.adapterPosition
                notifyItemChanged(previous)
                notifyItemChanged(selectedPosition)
            }
            onChipSelected(item)
        }
    }

    override fun getItemCount(): Int = chips.size

    fun selectGenreId(genreId: Int) {
        val index = chips.indexOfFirst { it.genreId == genreId && !it.isFilterButton }
        if (index != -1 && index != selectedPosition) {
            val prev = selectedPosition
            selectedPosition = index
            notifyItemChanged(prev)
            notifyItemChanged(selectedPosition)
        }
    }
}
