package com.example.movierecommendationsystem

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.ProgressBar
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class TrailerPlayerActivity : AppCompatActivity() {

    private lateinit var webViewTrailer: WebView
    private lateinit var progressTrailer: ProgressBar
    private lateinit var btnTrailerBack: ImageButton

    private lateinit var tmdbApi: TmdbApi
    private var movieId: Int = 0
    private var movieTitle: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_trailer_player)

        tmdbApi = TmdbApi.create()
        movieId = intent.getIntExtra("movie_id", 0)
        movieTitle = intent.getStringExtra("movie_title") ?: "Movie"

        webViewTrailer = findViewById(R.id.webViewTrailer)
        progressTrailer = findViewById(R.id.progressTrailer)
        btnTrailerBack = findViewById(R.id.btnTrailerBack)

        btnTrailerBack.setOnClickListener { finish() }

        setupWebView()
        loadTrailer()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webViewTrailer.canGoBack()) {
                    webViewTrailer.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val settings = webViewTrailer.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.loadWithOverviewMode = true
        settings.useWideViewPort = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webViewTrailer, true)

        webViewTrailer.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                progressTrailer.visibility = View.GONE
            }
        }
        webViewTrailer.webChromeClient = WebChromeClient()
    }

    private fun loadTrailer() {
        if (movieId <= 0) {
            loadFallbackTrailer(movieTitle)
            return
        }

        lifecycleScope.launch {
            try {
                val response = tmdbApi.getMovieVideos(movieId, BuildConfig.TMDB_API_KEY)
                val trailer = response.results.firstOrNull { it.site.equals("YouTube", true) && (it.type.equals("Trailer", true) || it.type.equals("Teaser", true)) }
                    ?: response.results.firstOrNull { it.site.equals("YouTube", true) }

                if (trailer != null && !trailer.key.isNullOrEmpty()) {
                    val embedUrl = "https://www.youtube.com/embed/${trailer.key}?autoplay=1&controls=1&rel=0&playsinline=1"
                    webViewTrailer.loadUrl(embedUrl)
                } else {
                    loadFallbackTrailer(movieTitle)
                }
            } catch (_: Exception) {
                loadFallbackTrailer(movieTitle)
            }
        }
    }

    private fun loadFallbackTrailer(title: String) {
        val query = android.net.Uri.encode("$title official trailer")
        val searchUrl = "https://www.youtube.com/results?search_query=$query"
        webViewTrailer.loadUrl(searchUrl)
    }
}
