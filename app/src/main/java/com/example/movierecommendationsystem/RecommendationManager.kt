package com.example.movierecommendationsystem

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Calendar

class RecommendationManager(
    private val context: Context,
    private val repository: MovieRepository = MovieRepository()
) {
    private val dbHelper = DatabaseHelper(context)
    private var cachedRecommendations: List<TmdbMovie>? = null

    suspend fun getPersonalizedRecommendations(
        userId: Long = 1L,
        forceRefresh: Boolean = false
    ): List<TmdbMovie> = withContext(Dispatchers.IO) {
        if (!forceRefresh && !cachedRecommendations.isNullOrEmpty()) {
            return@withContext cachedRecommendations!!
        }

        val watchlist = try { dbHelper.getWatchlist() } catch (_: Exception) { emptyList() }
        val history = try { dbHelper.getHistory() } catch (_: Exception) { emptyList() }
        val watchedIds = history.map { it.id }.toSet()
        val watchlistIds = watchlist.map { it.id }.toSet()

        val (prefGenresStr, prefActorsStr, _) = try { dbHelper.getUserPreferences(userId) } catch (_: Exception) { Triple("", "", 0f) }
        val userPrefGenres = prefGenresStr.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        val userPrefActors = prefActorsStr.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }

        val watchedGenres = mutableMapOf<String, Int>()
        history.forEach { movie ->
            movie.genre.split(",").forEach { g ->
                val clean = g.trim().lowercase()
                if (clean.isNotEmpty()) {
                    watchedGenres[clean] = (watchedGenres[clean] ?: 0) + 1
                }
            }
        }
        watchlist.forEach { movie ->
            movie.genre.split(",").forEach { g ->
                val clean = g.trim().lowercase()
                if (clean.isNotEmpty()) {
                    watchedGenres[clean] = (watchedGenres[clean] ?: 0) + 1
                }
            }
        }

        val candidates = mutableMapOf<Int, TmdbMovie>()

        val trending = repository.getTrendingMovies(forceRefresh)
        val popular = repository.getPopularMovies(forceRefresh)
        val topRated = repository.getTopRatedMovies(forceRefresh)
        val upcoming = repository.getUpcomingMovies(forceRefresh)
        val indian = repository.getIndianMovies(forceRefresh)

        (trending + popular + topRated + upcoming + indian).forEach { movie ->
            if (!watchedIds.contains(movie.id)) {
                candidates[movie.id] = movie
            }
        }

        val seedItems = (watchlist + history).take(5)
        for (seed in seedItems) {
            val similar = repository.getSimilarMovies(seed.id)
            similar.forEach { movie ->
                if (!watchedIds.contains(movie.id)) {
                    movie.recommendationReason = "Because you loved ${seed.title}"
                    candidates[movie.id] = movie
                }
            }
        }

        val candidateList = candidates.values.toList()

        // Cold-Start handling if user has no watch history or watchlist
        if (candidateList.isEmpty() || (watchlist.isEmpty() && history.isEmpty() && userPrefGenres.isEmpty())) {
            val fallback = (trending + topRated + indian).distinctBy { it.id }.filter { !watchedIds.contains(it.id) }
            fallback.forEach { it.recommendationReason = "Popular Choice for You" }
            cachedRecommendations = fallback
            return@withContext fallback
        }

        val scoredList = candidateList.map { movie ->
            val (score, reason) = calculateScoreAndReason(
                movie = movie,
                watchlistIds = watchlistIds,
                userPrefGenres = userPrefGenres,
                userPrefActors = userPrefActors,
                watchedGenres = watchedGenres,
                seedItems = seedItems
            )
            movie.recommendationReason = reason
            Pair(movie, score)
        }.sortedByDescending { it.second }

        val result = scoredList.map { it.first }.distinctBy { it.id }
        cachedRecommendations = result
        result
    }

    suspend fun getBecauseYouWatched(seedMovieId: Int): List<TmdbMovie> = withContext(Dispatchers.IO) {
        val similar = repository.getSimilarMovies(seedMovieId)
        if (similar.isNotEmpty()) return@withContext similar
        return@withContext repository.getMovieRecommendations(seedMovieId)
    }

    suspend fun getMoodRecommendations(mood: String): List<TmdbMovie> = withContext(Dispatchers.IO) {
        val genreId = when (mood.lowercase()) {
            "happy", "comedy" -> 35
            "romantic" -> 10749
            "thriller" -> 53
            "action" -> 28
            "sad", "drama" -> 18
            "scary", "horror" -> 27
            else -> 28
        }
        val movies = repository.discoverMovies(withGenres = genreId.toString(), sortBy = "popularity.desc")
        movies.forEach { it.recommendationReason = "Matches your '$mood' mood" }
        movies
    }

    suspend fun getRandomMovie(genreId: Int? = null, excludeMovieId: Int? = null): TmdbMovie? = withContext(Dispatchers.IO) {
        val list = if (genreId != null) {
            repository.discoverMovies(withGenres = genreId.toString(), sortBy = "popularity.desc")
        } else {
            repository.getTrendingMovies() + repository.getPopularMovies() + repository.getTopRatedMovies()
        }
        val distinctList = list.distinctBy { it.id }
        val pool = if (excludeMovieId != null) distinctList.filter { it.id != excludeMovieId } else distinctList
        if (pool.isNotEmpty()) pool.random() else if (distinctList.isNotEmpty()) distinctList.random() else null
    }

    private fun calculateScoreAndReason(
        movie: TmdbMovie,
        watchlistIds: Set<Int>,
        userPrefGenres: List<String>,
        userPrefActors: List<String>,
        watchedGenres: Map<String, Int>,
        seedItems: List<Movie>
    ): Pair<Double, String> {
        var score = 0.0
        var mainReason = "Top Pick for You"

        val movieGenres = movie.genreNames.lowercase()

        // 1. User Preferred Genres Match (+35)
        for (prefGenre in userPrefGenres) {
            if (prefGenre.isNotEmpty() && movieGenres.contains(prefGenre)) {
                score += 35.0
                mainReason = "Matches your favorite genre: ${prefGenre.capitalize()}"
                break
            }
        }

        // 2. Watched & Watchlist Genres Match (+25)
        val topGenre = watchedGenres.maxByOrNull { it.value }?.key
        if (topGenre != null && movieGenres.contains(topGenre)) {
            score += 25.0
            if (mainReason == "Top Pick for You") {
                mainReason = "Based on your watch history in ${topGenre.capitalize()}"
            }
        }

        // 3. Watchlist Boost (+20)
        if (watchlistIds.contains(movie.id)) {
            score += 20.0
            mainReason = "In your Watchlist"
        }

        // 4. TMDB Rating & Popularity (+30)
        score += (movie.voteAverage / 10.0) * 20.0

        // 5. Recency Bonus (+10)
        val releaseYear = movie.releaseDate?.take(4)?.toIntOrNull() ?: 2000
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        if (releaseYear >= currentYear - 2) {
            score += 10.0
        }

        if (movie.recommendationReason != null && movie.recommendationReason!!.startsWith("Because you loved")) {
            mainReason = movie.recommendationReason!!
        }

        return Pair(score, mainReason)
    }

    private fun String.capitalize(): String {
        return this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
}
