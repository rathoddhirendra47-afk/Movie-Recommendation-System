package com.example.movierecommendationsystem

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast

import android.widget.ImageView

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

import com.bumptech.glide.Glide

import kotlinx.coroutines.launch

class MovieDetailsActivity : AppCompatActivity() {

    private lateinit var imgMovie: ImageView
    private lateinit var imgMoviePosterCard: ImageView

    private lateinit var txtMovieTitle: TextView
    private lateinit var txtMovieRating: TextView
    private lateinit var txtMovieGenre: TextView
    private lateinit var txtMovieDescription: TextView

    private lateinit var recyclerRecommendedMovies: RecyclerView
    private lateinit var recyclerCast: RecyclerView

    private lateinit var txtCastTitle: TextView

    // Reviews
    private lateinit var recyclerReviews: RecyclerView
    private lateinit var txtReviewAverage: TextView
    private lateinit var txtReviewCount: TextView
    private lateinit var btnWriteReview: Button

    private lateinit var btnWatchlist: Button
    private lateinit var btnWatchNow: Button
    private lateinit var btnBack: ImageView
    private lateinit var btnWatchTrailer: Button

    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var tmdbApi: TmdbApi

    private var currentMovieId: Int = 0
    private var currentMovieTitle: String = ""

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {
        super.onCreate(savedInstanceState)

        setContentView(
            R.layout.activity_movie_details
        )

        // Database
        databaseHelper =
            DatabaseHelper(this)

        // TMDB
        tmdbApi =
            TmdbApi.create()

        // Views
        imgMovie =
            findViewById(
                R.id.imgMovieDetails
            )

        imgMoviePosterCard =
            findViewById(
                R.id.imgMoviePosterCard
            )

        txtMovieTitle =
            findViewById(
                R.id.txtMovieDetailsTitle
            )

        txtMovieRating =
            findViewById(
                R.id.txtMovieDetailsRating
            )

        txtMovieGenre =
            findViewById(
                R.id.txtMovieDetailsGenre
            )

        txtMovieDescription =
            findViewById(
                R.id.txtMovieDetailsDescription
            )

        recyclerRecommendedMovies =
            findViewById(
                R.id.recyclerRecommendedMovies
            )

        recyclerCast =
            findViewById(
                R.id.recyclerCast
            )

        txtCastTitle =
            findViewById(
                R.id.txtCastTitle
            )

        // Reviews
        recyclerReviews =
            findViewById(
                R.id.recyclerReviews
            )

        txtReviewAverage =
            findViewById(
                R.id.txtReviewAverage
            )

        txtReviewCount =
            findViewById(
                R.id.txtReviewCount
            )

        btnWriteReview =
            findViewById(
                R.id.btnWriteReview
            )

        // Buttons
        btnWatchlist =
            findViewById(
                R.id.btnAddWatchlist
            )

        btnBack =
            findViewById(
                R.id.btnBack
            )

        btnWatchTrailer =
            findViewById(
                R.id.btnWatchTrailer
            )

        btnWatchNow =
            findViewById(
                R.id.btnWatchNow
            )

        btnWatchNow.setOnClickListener {
            if (currentMovieId <= 0) {
                Toast.makeText(
                    this,
                    "Movie information not available",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }
            val intent = Intent(this, WhereToWatchActivity::class.java).apply {
                putExtra("movie_id", currentMovieId)
                putExtra("movie_title", currentMovieTitle)
            }
            startActivity(intent)
        }


        // -----------------------------------------------------
        // RecyclerView setup
        // -----------------------------------------------------

        recyclerRecommendedMovies.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )


        recyclerCast.layoutManager =
            LinearLayoutManager(
                this,
                LinearLayoutManager.HORIZONTAL,
                false
            )


        recyclerReviews.layoutManager =
            LinearLayoutManager(
                this
            )


        // -----------------------------------------------------
        // Get movie information
        // -----------------------------------------------------

        currentMovieId =
            intent.getIntExtra(
                "movie_id",
                0
            )

        currentMovieTitle =
            intent.getStringExtra(
                "movie_title"
            ) ?: ""


        val movieGenre =
            intent.getStringExtra(
                "movie_genre"
            ) ?: "Movie"


        val movieDescription =
            intent.getStringExtra(
                "movie_description"
            ) ?: ""


        val movieRating =
            intent.getDoubleExtra(
                "movie_rating",
                0.0
            )


        val movieImageUrl =
            intent.getStringExtra(
                "movie_image_url"
            ) ?: ""


        // -----------------------------------------------------
        // Movie object
        // -----------------------------------------------------

        val viewedMovie =
            Movie(
                currentMovieId,
                currentMovieTitle,
                movieGenre,
                movieRating,
                movieDescription,
                movieImageUrl
            )


        // -----------------------------------------------------
        // Add to History
        // -----------------------------------------------------

        databaseHelper.addToHistory(
            viewedMovie
        )


        // -----------------------------------------------------
        // Display Movie
        // -----------------------------------------------------

        txtMovieTitle.text =
            currentMovieTitle

        txtMovieGenre.text =
            movieGenre

        txtMovieDescription.text =
            movieDescription

        txtMovieRating.text =
            "★ %.1f".format(
                movieRating
            )


        val movieBackdropUrl =
            intent.getStringExtra(
                "movie_backdrop_url"
            ) ?: movieImageUrl


        Glide.with(this)
            .load(if (movieBackdropUrl.isNotEmpty()) movieBackdropUrl else "https://image.tmdb.org/t/p/w780/5aG1rmP34S28MAnP3R42vfL3A8K.jpg")
            .placeholder(
                R.drawable.ic_poster_placeholder
            )
            .error(
                R.drawable.ic_poster_placeholder
            )
            .centerCrop()
            .into(imgMovie)

        val radiusPx = (12 * resources.displayMetrics.density).toInt()
        Glide.with(this)
            .load(if (movieImageUrl.isNotEmpty()) movieImageUrl else "https://image.tmdb.org/t/p/w500/5aG1rmP34S28MAnP3R42vfL3A8K.jpg")
            .placeholder(
                R.drawable.ic_poster_placeholder
            )
            .error(
                R.drawable.ic_poster_placeholder
            )
            .transform(
                com.bumptech.glide.load.MultiTransformation(
                    com.bumptech.glide.load.resource.bitmap.CenterCrop(),
                    com.bumptech.glide.load.resource.bitmap.RoundedCorners(radiusPx)
                )
            )
            .into(imgMoviePosterCard)

        if (currentMovieId > 0) {
            lifecycleScope.launch {
                try {
                    val detailMovie = tmdbApi.getMovieDetails(currentMovieId, BuildConfig.TMDB_API_KEY)
                    val officialBackdrop = detailMovie.backdropUrl ?: detailMovie.posterUrl ?: ""
                    val officialPoster = detailMovie.posterUrl ?: detailMovie.backdropUrl ?: ""

                    if (officialBackdrop.isNotEmpty()) {
                        Glide.with(this@MovieDetailsActivity)
                            .load(officialBackdrop)
                            .centerCrop()
                            .into(imgMovie)
                    }

                    if (officialPoster.isNotEmpty()) {
                        val radiusPx = (12 * resources.displayMetrics.density).toInt()
                        Glide.with(this@MovieDetailsActivity)
                            .load(officialPoster)
                            .transform(
                                com.bumptech.glide.load.MultiTransformation(
                                    com.bumptech.glide.load.resource.bitmap.CenterCrop(),
                                    com.bumptech.glide.load.resource.bitmap.RoundedCorners(radiusPx)
                                )
                            )
                            .into(imgMoviePosterCard)
                    }
                } catch (_: Exception) {}
            }
        }


        // -----------------------------------------------------
        // Back, Favorite & Share
        // -----------------------------------------------------

        btnBack.setOnClickListener {

            finish()
        }

        findViewById<View>(R.id.btnFavorite)?.setOnClickListener {
            val added = databaseHelper.addToWatchlist(viewedMovie)
            Toast.makeText(this, if (added) "Saved to favorites!" else "Already in favorites", Toast.LENGTH_SHORT).show()
        }

        findViewById<View>(R.id.btnShare)?.setOnClickListener {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Check out $currentMovieTitle on CineMatch!")
                putExtra(Intent.EXTRA_TEXT, "Hey! Check out this awesome movie: $currentMovieTitle ($movieGenre) - Rating: ★ $movieRating on CineMatch! Download CineMatch to get personalized movie recommendations.")
            }
            startActivity(Intent.createChooser(shareIntent, "Share Movie via"))
        }


        // -----------------------------------------------------
        // Trailer
        // -----------------------------------------------------

        btnWatchTrailer.setOnClickListener {
            if (currentMovieId > 0) {
                val intent = Intent(this, TrailerPlayerActivity::class.java).apply {
                    putExtra("movie_id", currentMovieId)
                    putExtra("movie_title", currentMovieTitle)
                }
                startActivity(intent)
            } else {
                Toast.makeText(this, "Trailer not available", Toast.LENGTH_SHORT).show()
            }
        }


        // -----------------------------------------------------
        // Watchlist
        // -----------------------------------------------------

        btnWatchlist.setOnClickListener {
            val added = databaseHelper.addToWatchlist(viewedMovie)
            val prefs = getSharedPreferences("auth_session", MODE_PRIVATE)
            val userId = prefs.getLong("user_id", -1L)
            if (added && userId != -1L) {
                databaseHelper.insertNotification(
                    userId = userId,
                    title = "Watchlist Update",
                    message = "$currentMovieTitle has been added to your watchlist.",
                    type = "watchlist",
                    movieId = viewedMovie.id.toLong(),
                    createdAt = "Just now"
                )
            }

            val message = if (added) {
                "$currentMovieTitle added to Watchlist"
            } else {
                "$currentMovieTitle is already in Watchlist"
            }

            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        }


        // Write Review
        // -----------------------------------------------------

        btnWriteReview.setOnClickListener {

            showReviewDialog()
        }


        // -----------------------------------------------------
        // Load Reviews
        // -----------------------------------------------------

        loadReviews()


        // -----------------------------------------------------
        // Cast + Similar Movies
        // -----------------------------------------------------

        if (
            currentMovieId > 0
        ) {

            loadMovieCast(
                currentMovieId
            )

            loadSimilarMovies(
                currentMovieId
            )
        }
    }


    // =========================================================
    // REVIEW DIALOG
    // =========================================================

    private fun showReviewDialog() {

        val dialogView =
            LayoutInflater.from(this)
                .inflate(
                    R.layout.dialog_write_review,
                    null
                )


        val ratingBar =
            dialogView.findViewById<RatingBar>(
                R.id.ratingMovie
            )


        val editReview =
            dialogView.findViewById<EditText>(
                R.id.editReview
            )


        // Check existing review
        val oldReview =
            databaseHelper.getMyReview(
                currentMovieId
            )


        if (
            oldReview != null
        ) {

            ratingBar.rating =
                oldReview.rating

            editReview.setText(
                oldReview.reviewText
            )
        }


        val title =
            if (oldReview == null) {

                "Write Your Review"

            } else {

                "Edit Your Review"
            }


        val dialog =
            AlertDialog.Builder(this)
                .setTitle(title)
                .setView(dialogView)
                .setNegativeButton(
                    "Cancel",
                    null
                )
                .setPositiveButton(
                    "Submit",
                    null
                )
                .create()


        dialog.setOnShowListener {

            val submitButton =
                dialog.getButton(
                    AlertDialog.BUTTON_POSITIVE
                )


            submitButton.setOnClickListener {

                val rating =
                    ratingBar.rating

                val reviewText =
                    editReview.text
                        .toString()
                        .trim()


                if (
                    rating <= 0
                ) {

                    Toast.makeText(
                        this,
                        "Please select a rating",
                        Toast.LENGTH_SHORT
                    ).show()

                    return@setOnClickListener
                }


                if (
                    reviewText.isEmpty()
                ) {

                    editReview.error =
                        "Please write your review"

                    return@setOnClickListener
                }


                if (
                    reviewText.length < 3
                ) {

                    editReview.error =
                        "Review is too short"

                    return@setOnClickListener
                }


                val saved =
                    databaseHelper.addReview(
                        currentMovieId,
                        currentMovieTitle,
                        rating,
                        reviewText
                    )


                if (saved) {

                    Toast.makeText(
                        this,
                        "Review saved successfully",
                        Toast.LENGTH_SHORT
                    ).show()


                    loadReviews()

                    dialog.dismiss()

                } else {

                    Toast.makeText(
                        this,
                        "Review save nahi hui",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }


        dialog.show()
    }


    // =========================================================
    // LOAD REVIEWS
    // =========================================================

    private fun loadReviews() {

        if (
            currentMovieId <= 0
        ) {
            return
        }


        val reviews =
            databaseHelper.getMovieReviews(
                currentMovieId
            )


        val count =
            databaseHelper.getReviewCount(
                currentMovieId
            )


        val average =
            databaseHelper.getAverageReviewRating(
                currentMovieId
            )


        if (
            count > 0
        ) {

            txtReviewAverage.text =
                "★ %.1f".format(
                    average
                )


            txtReviewCount.text =
                if (count == 1) {

                    "1 review"

                } else {

                    "$count reviews"
                }

        } else {

            txtReviewAverage.text =
                "★ 0.0"

            txtReviewCount.text =
                "No reviews yet"
        }


        recyclerReviews.adapter =
            ReviewAdapter(
                reviews
            )
    }


    // =========================================================
    // CAST
    // =========================================================

    private fun loadMovieCast(
        movieId: Int
    ) {

        lifecycleScope.launch {

            try {

                val credits =
                    tmdbApi.getMovieCredits(
                        movieId = movieId,
                        apiKey =
                            BuildConfig.TMDB_API_KEY
                    )


                val topCast =
                    credits.cast.take(15)


                if (
                    topCast.isNotEmpty()
                ) {

                    txtCastTitle.visibility =
                        View.VISIBLE

                    recyclerCast.visibility =
                        View.VISIBLE

                    recyclerCast.adapter =
                        CastAdapter(
                            topCast
                        )

                } else {

                    txtCastTitle.visibility =
                        View.GONE

                    recyclerCast.visibility =
                        View.GONE
                }

            } catch (
                _: Exception
            ) {

                txtCastTitle.visibility =
                    View.GONE

                recyclerCast.visibility =
                    View.GONE
            }
        }
    }


    // =========================================================
    // SIMILAR MOVIES
    // =========================================================

    private fun loadSimilarMovies(
        movieId: Int
    ) {

        lifecycleScope.launch {

            try {

                val response =
                    tmdbApi.getSimilarMovies(
                        movieId = movieId,
                        apiKey =
                            BuildConfig.TMDB_API_KEY
                    )


                recyclerRecommendedMovies.adapter =
                    TmdbMovieAdapter(
                        response.results
                    ) { movie ->


                        val intent =
                            Intent(
                                this@MovieDetailsActivity,
                                MovieDetailsActivity::class.java
                            )


                        intent.putExtra(
                            "movie_id",
                            movie.id
                        )


                        intent.putExtra(
                            "movie_title",
                            movie.title
                        )


                        intent.putExtra(
                            "movie_genre",
                            "Movie"
                        )


                        intent.putExtra(
                            "movie_rating",
                            movie.voteAverage
                        )


                        intent.putExtra(
                            "movie_description",
                            movie.overview
                        )


                        intent.putExtra(
                            "movie_image_url",
                            movie.posterUrl
                                ?: movie.backdropUrl
                                ?: ""
                        )


                        startActivity(
                            intent
                        )
                    }

            } catch (
                _: Exception
            ) {

                Toast.makeText(
                    this@MovieDetailsActivity,
                    "Recommendations load nahi hui.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }


    // =========================================================
    // REFRESH REVIEWS
    // =========================================================

    override fun onResume() {

        super.onResume()

        if (
            ::databaseHelper.isInitialized &&
            currentMovieId > 0
        ) {

            loadReviews()
        }
    }


    // =========================================================
    // CLOSE DATABASE
    // =========================================================

    override fun onDestroy() {

        super.onDestroy()

        if (
            ::databaseHelper.isInitialized
        ) {

            databaseHelper.close()
        }
    }
}