package com.example.movierecommendationsystem

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners

class HistoryAdapter(
    private var movies: MutableList<Movie>,
    private val onMovieClick: (Movie) -> Unit,
    private val onRemoveClick: (Movie) -> Unit,
    private val onAddWatchlistClick: (Movie) -> Unit,
    private val onSelectionChanged: (Int) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    var isSelectionMode = false
        set(value) {
            field = value
            if (!value) {
                selectedMovieIds.clear()
                onSelectionChanged(0)
            }
            notifyDataSetChanged()
        }

    val selectedMovieIds = HashSet<Int>()

    class HistoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: CardView = view.findViewById(R.id.cardHistoryMovie)
        val chkSelect: CheckBox = view.findViewById(R.id.chkSelectHistory)
        val poster: ImageView = view.findViewById(R.id.imgHistoryPoster)
        val title: TextView = view.findViewById(R.id.txtHistoryTitle)
        val meta: TextView = view.findViewById(R.id.txtHistoryMeta)
        val rating: TextView = view.findViewById(R.id.txtHistoryRating)
        val btnMoreMenu: ImageView = view.findViewById(R.id.btnMoreMenu)
        val btnViewDetailsCard: TextView = view.findViewById(R.id.btnViewDetailsCard)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history_movie_card, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val movie = movies[position]

        holder.title.text = movie.title
        val genreText = if (movie.genre.isNotEmpty()) movie.genre.split(",")[0].trim() else "Movie"
        holder.meta.text = "$genreText  •  Watched recently"
        holder.rating.text = "%.1f".format(java.util.Locale.US, movie.rating)

        // Selection Mode Checkbox
        if (isSelectionMode) {
            holder.chkSelect.visibility = View.VISIBLE
            holder.chkSelect.isChecked = selectedMovieIds.contains(movie.id)
        } else {
            holder.chkSelect.visibility = View.GONE
        }

        holder.chkSelect.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                selectedMovieIds.add(movie.id)
            } else {
                selectedMovieIds.remove(movie.id)
            }
            onSelectionChanged(selectedMovieIds.size)
        }

        // Load Poster Image
        val radiusPx = (12 * holder.itemView.resources.displayMetrics.density).toInt()
        Glide.with(holder.itemView.context)
            .load(movie.imageUrl)
            .placeholder(R.drawable.ic_poster_placeholder)
            .error(R.drawable.ic_poster_placeholder)
            .transform(MultiTransformation(CenterCrop(), RoundedCorners(radiusPx)))
            .into(holder.poster)

        // Card Clicks
        holder.itemView.setOnClickListener {
            if (isSelectionMode) {
                holder.chkSelect.isChecked = !holder.chkSelect.isChecked
            } else {
                onMovieClick(movie)
            }
        }

        holder.itemView.setOnLongClickListener {
            if (!isSelectionMode) {
                isSelectionMode = true
                selectedMovieIds.add(movie.id)
                onSelectionChanged(selectedMovieIds.size)
                true
            } else {
                false
            }
        }

        holder.btnViewDetailsCard.setOnClickListener {
            onMovieClick(movie)
        }

        // 3-dots Menu Popup Modal
        holder.btnMoreMenu.setOnClickListener {
            showContextMenu(holder.btnMoreMenu, movie, holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = movies.size

    private fun showContextMenu(anchorView: View, movie: Movie, position: Int) {
        val context = anchorView.context
        val inflater = LayoutInflater.from(context)
        val popupView = inflater.inflate(R.layout.dialog_history_item_menu, null)

        val popupWindow = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )

        popupWindow.elevation = 16f
        popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // 1. View Details
        popupView.findViewById<View>(R.id.menuViewDetails)?.setOnClickListener {
            popupWindow.dismiss()
            onMovieClick(movie)
        }

        // 2. Remove from History
        popupView.findViewById<View>(R.id.menuRemoveHistory)?.setOnClickListener {
            popupWindow.dismiss()
            if (position in 0 until movies.size) {
                movies.removeAt(position)
                notifyItemRemoved(position)
                notifyItemRangeChanged(position, movies.size)
                onRemoveClick(movie)
                Toast.makeText(context, "${movie.title} removed from history", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. Add to Watchlist
        popupView.findViewById<View>(R.id.menuAddToWatchlist)?.setOnClickListener {
            popupWindow.dismiss()
            onAddWatchlistClick(movie)
            Toast.makeText(context, "${movie.title} added to your watchlist", Toast.LENGTH_SHORT).show()
        }

        try {
            val xOffset = (-150 * context.resources.displayMetrics.density).toInt()
            popupWindow.showAsDropDown(anchorView, xOffset, 0)
        } catch (_: Exception) {
            popupWindow.showAsDropDown(anchorView)
        }
    }
}
