package com.example.movierecommendationsystem

import android.content.Intent

import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.movierecommendationsystem.BuildConfig
import com.example.movierecommendationsystem.R
import kotlinx.coroutines.launch

class WhereToWatchActivity : AppCompatActivity() {

    private lateinit var txtMovieTitle: TextView
    private lateinit var txtStatus: TextView
    private lateinit var providersContainer: LinearLayout

    private lateinit var tmdbApi: TmdbApi

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_where_to_watch)

        txtMovieTitle = findViewById(R.id.txtMovieTitle)
        txtStatus = findViewById(R.id.txtStatus)
        providersContainer = findViewById(R.id.providersContainer)

        tmdbApi = TmdbApi.create()

        // Get movie information
        val movieId = intent.getIntExtra("movie_id", 0)

        val movieTitle = intent.getStringExtra("movie_title") ?: "Unknown Movie"

        txtMovieTitle.text = movieTitle

        if (movieId <= 0) {

            txtStatus.text = "Movie information not available"
            return
        }

        loadWatchProviders(movieId)
    }

    private fun loadWatchProviders(movieId: Int) {

        txtStatus.text = "Checking available platforms..."

        providersContainer.removeAllViews()

        lifecycleScope.launch {

            try {

                val response = tmdbApi.getWatchProviders(
                    movieId = movieId,
                    apiKey = BuildConfig.TMDB_API_KEY
                )

                // India region
                val indiaRegion = response.results["IN"]

                if (indiaRegion == null) {

                    txtStatus.text = "No streaming information available in India"

                    return@launch
                }

                /*
                 * Collect ALL available platforms.
                 *
                 * flatrate = Streaming
                 * rent     = Rent
                 * buy      = Buy
                 * free     = Free
                 * ads      = Free with Ads
                 */

                val allProviders = mutableListOf<Pair<WatchProvider, String>>()

                indiaRegion.flatrate?.forEach {
                    allProviders.add(Pair(it, "STREAM"))
                }

                indiaRegion.free?.forEach {
                    allProviders.add(Pair(it, "FREE"))
                }

                indiaRegion.ads?.forEach {
                    allProviders.add(Pair(it, "FREE WITH ADS"))
                }

                indiaRegion.rent?.forEach {
                    allProviders.add(Pair(it, "RENT"))
                }

                indiaRegion.buy?.forEach {
                    allProviders.add(Pair(it, "BUY"))
                }

                /*
                 * Remove duplicate platforms.
                 */
                val uniqueProviders = allProviders
                    .distinctBy {
                        it.first.providerId
                    }
                    .sortedBy {
                        it.first.displayPriority
                    }

                if (uniqueProviders.isEmpty()) {

                    txtStatus.text =
                        "This movie is currently not available on streaming platforms in India"

                    return@launch
                }

                txtStatus.text =
                    "${uniqueProviders.size} platform(s) available"

                uniqueProviders.forEach { providerData ->

                    val provider = providerData.first
                    val type = providerData.second

                    addProviderView(
                        provider = provider,
                        type = type,
                        link = indiaRegion.link
                    )
                }

            } catch (e: Exception) {

                txtStatus.text =
                    "Unable to load streaming platforms"

                Toast.makeText(
                    this@WhereToWatchActivity,
                    "Could not load watch providers",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun addProviderView(
        provider: WatchProvider,
        type: String,
        link: String?
    ) {
        val itemView = layoutInflater.inflate(
            R.layout.item_watch_provider,
            providersContainer,
            false
        )

        val imgProvider = itemView.findViewById<ImageView>(R.id.imgProvider)
        val txtProvider = itemView.findViewById<TextView>(R.id.txtProvider)
        val txtProviderType = itemView.findViewById<TextView>(R.id.txtProviderType)
        val btnWatch = itemView.findViewById<TextView>(R.id.btnWatchProvider)

        txtProvider.text = provider.providerName
        txtProviderType.text = type

        if (!provider.logoPath.isNullOrEmpty()) {
            val logoUrl = "https://image.tmdb.org/t/p/w92${provider.logoPath}"
            Glide.with(this)
                .load(logoUrl)
                .placeholder(R.drawable.ic_poster_placeholder)
                .error(R.drawable.ic_poster_placeholder)
                .into(imgProvider)
        } else {
            imgProvider.setImageResource(R.drawable.ic_poster_placeholder)
        }

        btnWatch.setOnClickListener {
            if (!link.isNullOrEmpty()) {
                try {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(link))
                    startActivity(browserIntent)
                } catch (_: Exception) {
                    Toast.makeText(this, "Unable to open platform", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Watch link not available", Toast.LENGTH_SHORT).show()
            }
        }

        providersContainer.addView(itemView)
    }


}