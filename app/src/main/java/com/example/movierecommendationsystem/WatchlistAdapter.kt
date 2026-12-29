package com.example.movierecommendationsystem

import android.content.Intent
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

class WatchlistAdapter(
    private var movies: MutableList<Movie>,
    private val onMovieClick: (Movie) -> Unit,
    private val onRemoveClick: (Movie) -> Unit,
    private val onSelectionChanged: (Int) -> Unit
) : RecyclerView.Adapter<WatchlistAdapter.WatchlistViewHolder>() {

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

    class WatchlistViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: CardView = view.findViewById(R.id.cardWatchlistMovie)
        val chkSelect: CheckBox = view.findViewById(R.id.chkSelectMovie)
        val poster: ImageView = view.findViewById(R.id.imgWatchlistPoster)
        val title: TextView = view.findViewById(R.id.txtWatchlistTitle)
        val meta: TextView = view.findViewById(R.id.txtWatchlistMeta)
        val rating: TextView = view.findViewById(R.id.txtWatchlistRating)
        val btnMoreMenu: ImageView = view.findViewById(R.id.btnMoreMenu)
        val tagGenre1: TextView = view.findViewById(R.id.tagGenre1)
        val tagGenre2: TextView = view.findViewById(R.id.tagGenre2)
        val btnWatchNowCard: View = view.findViewById(R.id.btnWatchNowCard)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WatchlistViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_watchlist_movie_card, parent, false)
        return WatchlistViewHolder(view)
    }

    override fun onBindViewHolder(holder: WatchlistViewHolder, position: Int) {
        val movie = movies[position]

        holder.title.text = movie.title
        holder.meta.text = "2024  •  2h 46m"
        holder.rating.text = "%.1f".format(java.util.Locale.US, movie.rating)

        // Genres
        val genres = movie.genre.split(",", "/").map { it.trim() }
        if (genres.isNotEmpty()) {
            holder.tagGenre1.visibility = View.VISIBLE
            holder.tagGenre1.text = genres[0]
        } else {
            holder.tagGenre1.visibility = View.GONE
        }

        if (genres.size > 1) {
            holder.tagGenre2.visibility = View.VISIBLE
            holder.tagGenre2.text = genres[1]
        } else {
            holder.tagGenre2.visibility = View.GONE
        }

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
            }
            true
        }

        holder.btnWatchNowCard.setOnClickListener {
            val intent = Intent(holder.itemView.context, WhereToWatchActivity::class.java).apply {
                putExtra("movie_id", movie.id)
                putExtra("movie_title", movie.title)
            }
            holder.itemView.context.startActivity(intent)
        }

        // 3-Dots Context Menu
        holder.btnMoreMenu.setOnClickListener {
            showContextMenu(holder.btnMoreMenu, movie, holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = movies.size

    fun updateData(newList: List<Movie>) {
        movies = newList.toMutableList()
        notifyDataSetChanged()
    }

    fun removeSelectedItems() {
        val toRemove = movies.filter { selectedMovieIds.contains(it.id) }
        for (movie in toRemove) {
            onRemoveClick(movie)
            movies.remove(movie)
        }
        selectedMovieIds.clear()
        isSelectionMode = false
        notifyDataSetChanged()
    }

    private fun showContextMenu(anchorView: View, movie: Movie, position: Int) {
        val context = anchorView.context
        val inflater = LayoutInflater.from(context)
        val popupView = inflater.inflate(R.layout.dialog_watchlist_context_menu, null)

        val popupWindow = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )

        popupWindow.elevation = 16f
        popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        popupView.findViewById<View>(R.id.menuWatchNow)?.setOnClickListener {
            popupWindow.dismiss()
            val intent = Intent(context, WhereToWatchActivity::class.java).apply {
                putExtra("movie_id", movie.id)
                putExtra("movie_title", movie.title)
            }
            context.startActivity(intent)
        }

        popupView.findViewById<View>(R.id.menuViewDetails)?.setOnClickListener {
            popupWindow.dismiss()
            onMovieClick(movie)
        }

        popupView.findViewById<View>(R.id.menuRemoveWatchlist)?.setOnClickListener {
            popupWindow.dismiss()
            if (position in 0 until movies.size) {
                onRemoveClick(movie)
                movies.removeAt(position)
                notifyItemRemoved(position)
                notifyItemRangeChanged(position, movies.size)
            }
        }

        popupView.findViewById<View>(R.id.menuSelectMultiple)?.setOnClickListener {
            popupWindow.dismiss()
            isSelectionMode = true
            selectedMovieIds.add(movie.id)
            onSelectionChanged(selectedMovieIds.size)
        }

        try {
            val xOffset = (-150 * context.resources.displayMetrics.density).toInt()
            popupWindow.showAsDropDown(anchorView, xOffset, 0)
        } catch (_: Exception) {
            popupWindow.showAsDropDown(anchorView)
        }
    }
}
