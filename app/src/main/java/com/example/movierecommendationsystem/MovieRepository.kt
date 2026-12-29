package com.example.movierecommendationsystem

import android.util.Log

class MovieRepository(private val tmdbApi: TmdbApi = TmdbApi.create()) {
    private val apiKey = BuildConfig.TMDB_API_KEY

    companion object {
        val FALLBACK_MOVIES = listOf(
            TmdbMovie(
                id = 27205,
                title = "Inception",
                posterPath = "/8IB2e4r4oVhHnANbnm7O3Tj6tF8.jpg",
                backdropPath = "/s3TBrRGB13WWgFOCPO8D0u9CUX2.jpg",
                voteAverage = 8.3,
                voteCount = 33000,
                releaseDate = "2010-07-15",
                overview = "A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.",
                genreIds = listOf(28, 12, 878)
            ),
            TmdbMovie(
                id = 157336,
                title = "Interstellar",
                posterPath = "/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg",
                backdropPath = "/rAiYTfKGqDCRIIqo664sY9XZIvQ.jpg",
                voteAverage = 8.4,
                voteCount = 31000,
                releaseDate = "2014-11-05",
                overview = "The adventures of a group of explorers who make use of a newly discovered wormhole to surpass the limitations on human space travel and conquer the vast distances involved in an interstellar voyage.",
                genreIds = listOf(12, 18, 878)
            ),
            TmdbMovie(
                id = 155,
                title = "The Dark Knight",
                posterPath = "/qJ2tW6WMUDux911r6m7haRef0WH.jpg",
                backdropPath = "/nMKdUUepR0i5zn0y1T4CsSB5chy.jpg",
                voteAverage = 8.5,
                voteCount = 31000,
                releaseDate = "2008-07-16",
                overview = "Batman raises the stakes in his war on terror. With the help of Lt. Jim Gordon and District Attorney Harvey Dent, Batman sets out to dismantle the remaining criminal organizations that plague the streets.",
                genreIds = listOf(18, 28, 80, 53)
            ),
            TmdbMovie(
                id = 872585,
                title = "Oppenheimer",
                posterPath = "/8Gxv8gSFCU0XGDykEGv7zR1n2ua.jpg",
                backdropPath = "/fm6KqXpk3M2HVveHwCrBSSBaO0V.jpg",
                voteAverage = 8.1,
                voteCount = 7000,
                releaseDate = "2023-07-19",
                overview = "The story of American scientist J. Robert Oppenheimer and his role in the development of the atomic bomb during World War II.",
                genreIds = listOf(18, 36)
            ),
            TmdbMovie(
                id = 68718,
                title = "Django Unchained",
                posterPath = "/7oWYwYv1WWRi0njoeIAZR9X5D69.jpg",
                backdropPath = "/2TeJfUZMGvesDwnH9nJq86uM2Xj.jpg",
                voteAverage = 8.2,
                voteCount = 25000,
                releaseDate = "2012-12-25",
                overview = "With the assistance of a German bounty hunter, a freed slave sets out to rescue his wife from a brutal plantation owner in Mississippi.",
                genreIds = listOf(18, 37)
            ),
            TmdbMovie(
                id = 634649,
                title = "Spider-Man: No Way Home",
                posterPath = "/1g0dhYtq4irTY1GPXvft6k4YLjm.jpg",
                backdropPath = "/iQFcwSGbZXMkeyKrxbPnwnRo5fl.jpg",
                voteAverage = 8.0,
                voteCount = 19000,
                releaseDate = "2021-12-15",
                overview = "Peter Parker is unmasked and no longer able to separate his normal life from the high-states of being a Super Hero.",
                genreIds = listOf(28, 12, 878)
            ),
            TmdbMovie(
                id = 299534,
                title = "Avengers: Endgame",
                posterPath = "/or06FN3Dka5tukK1e9sl16pB3iy.jpg",
                backdropPath = "/7RyHsO4yDXtBv1zUU3mTpHeQ0dJ.jpg",
                voteAverage = 8.3,
                voteCount = 24000,
                releaseDate = "2019-04-24",
                overview = "After the devastating events of Avengers: Infinity War, the universe is in ruins. With the help of remaining allies, the Avengers assemble once more in order to reverse Thanos' actions and restore balance to the universe.",
                genreIds = listOf(12, 28, 878)
            )
        )
    }

    private val fallbackMovies = FALLBACK_MOVIES

    // Memory caches to optimize performance and prevent redundant API requests
    private val trendingCache = mutableListOf<TmdbMovie>()
    private val popularCache = mutableListOf<TmdbMovie>()
    private val topRatedCache = mutableListOf<TmdbMovie>()
    private val upcomingCache = mutableListOf<TmdbMovie>()
    private val indianCache = mutableListOf<TmdbMovie>()
    private val hollywoodCache = mutableListOf<TmdbMovie>()
    private val southIndianCache = mutableListOf<TmdbMovie>()

    private val similarCache = mutableMapOf<Int, List<TmdbMovie>>()
    private val recommendationsCache = mutableMapOf<Int, List<TmdbMovie>>()

    suspend fun getTrendingMovies(forceRefresh: Boolean = false): List<TmdbMovie> {
        if (!forceRefresh && trendingCache.isNotEmpty()) return trendingCache
        return try {
            val response = tmdbApi.getTrendingMovies(apiKey)
            if (response.results.isNotEmpty()) {
                trendingCache.clear()
                trendingCache.addAll(response.results)
            }
            if (trendingCache.isEmpty()) fallbackMovies else trendingCache
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error fetching trending movies", e)
            if (trendingCache.isNotEmpty()) trendingCache else fallbackMovies
        }
    }

    suspend fun getPopularMovies(forceRefresh: Boolean = false): List<TmdbMovie> {
        if (!forceRefresh && popularCache.isNotEmpty()) return popularCache
        return try {
            val response = tmdbApi.getPopularMovies(apiKey)
            if (response.results.isNotEmpty()) {
                popularCache.clear()
                popularCache.addAll(response.results)
            }
            if (popularCache.isEmpty()) fallbackMovies else popularCache
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error fetching popular movies", e)
            if (popularCache.isNotEmpty()) popularCache else fallbackMovies
        }
    }

    suspend fun getTopRatedMovies(forceRefresh: Boolean = false): List<TmdbMovie> {
        if (!forceRefresh && topRatedCache.isNotEmpty()) return topRatedCache
        return try {
            val response = tmdbApi.getTopRatedMovies(apiKey)
            if (response.results.isNotEmpty()) {
                topRatedCache.clear()
                topRatedCache.addAll(response.results)
            }
            if (topRatedCache.isEmpty()) fallbackMovies else topRatedCache
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error fetching top rated movies", e)
            if (topRatedCache.isNotEmpty()) topRatedCache else fallbackMovies
        }
    }

    suspend fun getUpcomingMovies(forceRefresh: Boolean = false): List<TmdbMovie> {
        if (!forceRefresh && upcomingCache.isNotEmpty()) return upcomingCache
        return try {
            val response = tmdbApi.getUpcomingMovies(apiKey)
            if (response.results.isNotEmpty()) {
                upcomingCache.clear()
                upcomingCache.addAll(response.results)
            }
            if (upcomingCache.isEmpty()) fallbackMovies else upcomingCache
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error fetching upcoming movies", e)
            if (upcomingCache.isNotEmpty()) upcomingCache else fallbackMovies
        }
    }

    suspend fun getIndianMovies(forceRefresh: Boolean = false): List<TmdbMovie> {
        if (!forceRefresh && indianCache.isNotEmpty()) return indianCache
        return try {
            val response = tmdbApi.getIndianMovies(apiKey)
            if (response.results.isNotEmpty()) {
                indianCache.clear()
                indianCache.addAll(response.results)
            }
            if (indianCache.isEmpty()) fallbackMovies else indianCache
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error fetching Indian movies", e)
            if (indianCache.isNotEmpty()) indianCache else fallbackMovies
        }
    }

    suspend fun getHollywoodMovies(forceRefresh: Boolean = false): List<TmdbMovie> {
        if (!forceRefresh && hollywoodCache.isNotEmpty()) return hollywoodCache
        return try {
            val response = tmdbApi.getHollywoodMovies(apiKey)
            if (response.results.isNotEmpty()) {
                hollywoodCache.clear()
                hollywoodCache.addAll(response.results)
            }
            if (hollywoodCache.isEmpty()) fallbackMovies else hollywoodCache
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error fetching Hollywood movies", e)
            if (hollywoodCache.isNotEmpty()) hollywoodCache else fallbackMovies
        }
    }

    suspend fun getSouthIndianMovies(forceRefresh: Boolean = false): List<TmdbMovie> {
        if (!forceRefresh && southIndianCache.isNotEmpty()) return southIndianCache
        return try {
            val response = tmdbApi.getSouthIndianMovies(apiKey)
            if (response.results.isNotEmpty()) {
                southIndianCache.clear()
                southIndianCache.addAll(response.results)
            }
            if (southIndianCache.isEmpty()) fallbackMovies else southIndianCache
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error fetching South Indian movies", e)
            if (southIndianCache.isNotEmpty()) southIndianCache else fallbackMovies
        }
    }

    suspend fun discoverMovies(
        sortBy: String = "popularity.desc",
        withGenres: String? = null,
        voteAverageGte: Float? = null,
        releaseYear: Int? = null,
        language: String? = null
    ): List<TmdbMovie> {
        return try {
            val response = tmdbApi.discoverMovies(
                apiKey = apiKey,
                sortBy = sortBy,
                withGenres = withGenres,
                voteAverageGte = voteAverageGte,
                releaseYear = releaseYear,
                language = language
            )
            val list = response.results
            if (list.isEmpty()) fallbackMovies else list
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error discovering movies", e)
            fallbackMovies
        }
    }

    suspend fun getSimilarMovies(movieId: Int): List<TmdbMovie> {
        similarCache[movieId]?.let { return it }
        return try {
            val response = tmdbApi.getSimilarMovies(movieId, apiKey)
            val list = response.results
            if (list.isNotEmpty()) {
                similarCache[movieId] = list
                list
            } else {
                fallbackMovies
            }
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error fetching similar movies for $movieId", e)
            fallbackMovies
        }
    }

    suspend fun getMovieRecommendations(movieId: Int): List<TmdbMovie> {
        recommendationsCache[movieId]?.let { return it }
        return try {
            val response = tmdbApi.getMovieRecommendations(movieId, apiKey)
            val list = response.results
            if (list.isNotEmpty()) {
                recommendationsCache[movieId] = list
                list
            } else {
                fallbackMovies
            }
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error fetching movie recommendations for $movieId", e)
            fallbackMovies
        }
    }

    suspend fun searchMovies(query: String): List<TmdbMovie> {
        if (query.isBlank()) return emptyList()
        return try {
            val response = tmdbApi.searchMovies(apiKey = apiKey, query = query)
            response.results
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error searching movies for '$query'", e)
            emptyList()
        }
    }

    suspend fun getMovieDetails(movieId: Int): TmdbMovie? {
        return try {
            tmdbApi.getMovieDetails(movieId, apiKey)
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error fetching details for movie $movieId", e)
            null
        }
    }

    suspend fun getMovieCredits(movieId: Int): TmdbCreditsResponse {
        return try {
            tmdbApi.getMovieCredits(movieId, apiKey)
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error fetching credits for movie $movieId", e)
            TmdbCreditsResponse()
        }
    }

    suspend fun getMovieVideos(movieId: Int): TmdbVideoResponse {
        return try {
            tmdbApi.getMovieVideos(movieId, apiKey)
        } catch (e: Exception) {
            Log.e("MovieRepository", "Error files/videos for movie $movieId", e)
            TmdbVideoResponse()
        }
    }
}
