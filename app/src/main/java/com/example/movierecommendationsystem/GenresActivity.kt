package com.example.movierecommendationsystem

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class GenresActivity : AppCompatActivity() {

    private lateinit var recyclerPopular: RecyclerView
    private lateinit var recyclerAll: RecyclerView
    private lateinit var edtSearch: EditText
    private lateinit var btnBack: Button
    private lateinit var nestedScrollGenres: NestedScrollView

    private lateinit var btnNavHome: View
    private lateinit var btnNavSearch: View
    private lateinit var btnNavGenres: View
    private lateinit var btnNavWatchlist: View
    private lateinit var btnNavProfile: View

    private val allGenres = listOf(
        GenreItem("Action", 28),
        GenreItem("Comedy", 35),
        GenreItem("Romance", 10749),
        GenreItem("Horror", 27),
        GenreItem("Thriller", 53),
        GenreItem("Sci-Fi", 878),
        GenreItem("Drama", 18),
        GenreItem("Fantasy", 14),
        GenreItem("Mystery", 9648),
        GenreItem("Animation", 16),
        GenreItem("Family", 10751),
        GenreItem("Crime", 80),
        GenreItem("Adventure", 12),
        GenreItem("Historical", 36),
        GenreItem("Musical", 10402),
        GenreItem("Western", 37),
        GenreItem("Documentary", 99),
        GenreItem("War", 10752),
        GenreItem("Biography", 36),
        GenreItem("Bollywood", 0, true, "BOLLYWOOD"),
        GenreItem("Hollywood", 0, true, "HOLLYWOOD")
    )

    private val popularGenres = allGenres.take(8)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_genres)

        recyclerPopular = findViewById(R.id.recyclerPopularGenres)
        recyclerAll = findViewById(R.id.recyclerAllGenres)
        edtSearch = findViewById(R.id.edtGenreSearch)
        btnBack = findViewById(R.id.btnGenresBack)
        nestedScrollGenres = findViewById(R.id.nestedScrollGenres)

        btnNavHome = findViewById(R.id.btnNavHome)
        btnNavSearch = findViewById(R.id.btnNavSearch)
        btnNavGenres = findViewById(R.id.btnNavGenres)
        btnNavWatchlist = findViewById(R.id.btnNavWatchlist)
        btnNavProfile = findViewById(R.id.btnNavProfile)

        btnBack.setOnClickListener { finish() }

        recyclerPopular.layoutManager = GridLayoutManager(this, 2)
        recyclerPopular.adapter = PopularGenreAdapter(popularGenres) { genre ->
            openGenreMovies(genre)
        }

        recyclerAll.layoutManager = LinearLayoutManager(this)
        recyclerAll.adapter = AllGenreAdapter(allGenres) { genre ->
            openGenreMovies(genre)
        }

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString()?.trim() ?: ""
                val filtered = if (query.isEmpty()) allGenres else allGenres.filter { it.name.contains(query, true) }
                recyclerAll.adapter = AllGenreAdapter(filtered) { genre ->
                    openGenreMovies(genre)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        btnNavHome.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }

        btnNavSearch.setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }

        btnNavGenres.setOnClickListener {
            nestedScrollGenres.scrollTo(0, 0)
        }

        btnNavWatchlist.setOnClickListener {
            startActivity(Intent(this, WatchlistActivity::class.java))
        }

        btnNavProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun openGenreMovies(genre: GenreItem) {
        val intent = Intent(this, GenreMoviesActivity::class.java).apply {
            putExtra("GENRE_NAME", genre.name)
            putExtra("GENRE_ID", genre.genreId)
            putExtra("IS_SPECIAL", genre.isSpecial)
            putExtra("SPECIAL_TYPE", genre.specialType)
        }
        startActivity(intent)
    }
}

class PopularGenreAdapter(
    private val genres: List<GenreItem>,
    private val onClick: (GenreItem) -> Unit
) : RecyclerView.Adapter<PopularGenreAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtPopularName)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_popular_genre, parent, false)
        return ViewHolder(view)
    }
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val g = genres[position]
        holder.txtName.text = g.name
        holder.itemView.setOnClickListener { onClick(g) }
    }
    override fun getItemCount() = genres.size
}

class AllGenreAdapter(
    private val genres: List<GenreItem>,
    private val onClick: (GenreItem) -> Unit
) : RecyclerView.Adapter<AllGenreAdapter.ViewHolder>() {
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtName: TextView = view.findViewById(R.id.txtRowName)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_all_genre_row, parent, false)
        return ViewHolder(view)
    }
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val g = genres[position]
        holder.txtName.text = g.name
        holder.itemView.setOnClickListener { onClick(g) }
    }
    override fun getItemCount() = genres.size
}
