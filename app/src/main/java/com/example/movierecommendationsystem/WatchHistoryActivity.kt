package com.example.movierecommendationsystem

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class WatchHistoryActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var recyclerHistory: RecyclerView
    private lateinit var emptyHistoryLayout: View
    private lateinit var txtHistoryCount: TextView
    private lateinit var btnBack: View
    private lateinit var btnClearHistory: View
    private lateinit var btnMoreMenuHeader: ImageView

    private lateinit var layoutSelectionBar: View
    private lateinit var txtSelectedCount: TextView
    private lateinit var btnBatchRemove: Button
    private lateinit var btnCancelSelection: Button

    private lateinit var historyAdapter: HistoryAdapter
    private val masterHistory = ArrayList<Movie>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_watch_history)

        databaseHelper = DatabaseHelper(this)

        initViews()
        setupListeners()
        loadHistory()
    }

    private fun initViews() {
        recyclerHistory = findViewById(R.id.recyclerHistory)
        emptyHistoryLayout = findViewById(R.id.emptyHistoryLayout)
        txtHistoryCount = findViewById(R.id.txtHistoryCount)
        btnBack = findViewById(R.id.btnBack)
        btnClearHistory = findViewById(R.id.btnClearHistory)
        btnMoreMenuHeader = findViewById(R.id.btnMoreMenuHeader)

        layoutSelectionBar = findViewById(R.id.layoutSelectionBar)
        txtSelectedCount = findViewById(R.id.txtSelectedCount)
        btnBatchRemove = findViewById(R.id.btnBatchRemove)
        btnCancelSelection = findViewById(R.id.btnCancelSelection)

        recyclerHistory.layoutManager = LinearLayoutManager(this)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener {
            if (::historyAdapter.isInitialized && historyAdapter.isSelectionMode) {
                historyAdapter.isSelectionMode = false
                layoutSelectionBar.visibility = View.GONE
            } else {
                finish()
            }
        }

        // Dustbin Icon -> Confirm Clear All History
        btnClearHistory.setOnClickListener {
            confirmClearHistory()
        }

        // Header 3-Dots Menu
        btnMoreMenuHeader.setOnClickListener {
            showTopHeaderMenu(btnMoreMenuHeader)
        }

        btnCancelSelection.setOnClickListener {
            if (::historyAdapter.isInitialized) {
                historyAdapter.isSelectionMode = false
                layoutSelectionBar.visibility = View.GONE
            }
        }

        btnBatchRemove.setOnClickListener {
            if (::historyAdapter.isInitialized) {
                val selectedIds = historyAdapter.selectedMovieIds.toSet()
                if (selectedIds.isNotEmpty()) {
                    AlertDialog.Builder(this)
                        .setTitle("Delete Selected")
                        .setMessage("Are you sure you want to remove ${selectedIds.size} selected movie(s) from your watch history?")
                        .setPositiveButton("Delete") { _, _ ->
                            for (id in selectedIds) {
                                databaseHelper.removeFromHistory(id.toLong())
                            }
                            historyAdapter.isSelectionMode = false
                            layoutSelectionBar.visibility = View.GONE
                            loadHistory()
                            Toast.makeText(this, "Removed ${selectedIds.size} movie(s) from history", Toast.LENGTH_SHORT).show()
                        }
                        .setNegativeButton("Cancel", null)
                        .show()
                }
            }
        }
    }

    private fun loadHistory() {
        val history = databaseHelper.getHistory()
        masterHistory.clear()
        masterHistory.addAll(history)

        if (masterHistory.isEmpty()) {
            emptyHistoryLayout.visibility = View.VISIBLE
            recyclerHistory.visibility = View.GONE
            txtHistoryCount.visibility = View.GONE
            btnClearHistory.visibility = View.GONE
            btnMoreMenuHeader.visibility = View.GONE
            return
        }

        emptyHistoryLayout.visibility = View.GONE
        recyclerHistory.visibility = View.VISIBLE
        txtHistoryCount.visibility = View.VISIBLE
        btnClearHistory.visibility = View.VISIBLE
        btnMoreMenuHeader.visibility = View.VISIBLE

        txtHistoryCount.text = "Recently Watched (${masterHistory.size})"

        historyAdapter = HistoryAdapter(
            movies = masterHistory,
            onMovieClick = { movie ->
                val intent = Intent(this, MovieDetailsActivity::class.java).apply {
                    putExtra("movie_id", movie.id)
                    putExtra("movie_title", movie.title)
                    putExtra("movie_genre", movie.genre)
                    putExtra("movie_rating", movie.rating)
                    putExtra("movie_description", movie.description)
                    putExtra("movie_image_url", movie.imageUrl)
                }
                startActivity(intent)
            },
            onRemoveClick = { movie ->
                databaseHelper.removeFromHistory(movie.id.toLong())
                loadHistory()
            },
            onAddWatchlistClick = { movie ->
                databaseHelper.addToWatchlist(movie)
            },
            onSelectionChanged = { count ->
                if (count > 0) {
                    layoutSelectionBar.visibility = View.VISIBLE
                    txtSelectedCount.text = "$count Selected"
                } else {
                    layoutSelectionBar.visibility = View.GONE
                }
            }
        )
        recyclerHistory.adapter = historyAdapter
    }

    private fun showTopHeaderMenu(anchorView: View) {
        val context = anchorView.context
        val inflater = LayoutInflater.from(context)
        val popupView = inflater.inflate(R.layout.dialog_history_header_menu, null)

        val popupWindow = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )

        popupWindow.elevation = 16f
        popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        // 1. Select Multiple
        popupView.findViewById<View>(R.id.menuSelectMultiple)?.setOnClickListener {
            popupWindow.dismiss()
            if (::historyAdapter.isInitialized) {
                historyAdapter.isSelectionMode = true
            }
        }

        // 2. Clear All History
        popupView.findViewById<View>(R.id.menuClearAllHistory)?.setOnClickListener {
            popupWindow.dismiss()
            confirmClearHistory()
        }

        try {
            val xOffset = (-150 * context.resources.displayMetrics.density).toInt()
            popupWindow.showAsDropDown(anchorView, xOffset, 0)
        } catch (_: Exception) {
            popupWindow.showAsDropDown(anchorView)
        }
    }

    private fun confirmClearHistory() {
        AlertDialog.Builder(this)
            .setTitle("Clear Watch History?")
            .setMessage("This will permanently remove all movies from your watch history.")
            .setPositiveButton("CLEAR HISTORY") { _, _ ->
                databaseHelper.clearHistory()
                loadHistory()
                Toast.makeText(this, "Watch history cleared", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        if (::databaseHelper.isInitialized && ::recyclerHistory.isInitialized) {
            loadHistory()
        }
    }
}
