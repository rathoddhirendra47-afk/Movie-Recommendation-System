package com.example.movierecommendationsystem

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface TmdbApi {

    // =========================================================
    // GENERAL DISCOVER (PARAMETERIZED SEARCH / FILTER)
    // =========================================================

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("api_key") apiKey: String,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("with_genres") withGenres: String? = null,
        @Query("vote_average.gte") voteAverageGte: Float? = null,
        @Query("primary_release_year") releaseYear: Int? = null,
        @Query("with_original_language") language: String? = null,
        @Query("region") region: String = "IN",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // INDIAN MOVIES (ALL INDIAN LANGUAGES)
    // =========================================================

    @GET("discover/movie")
    suspend fun getIndianMovies(
        @Query("api_key") apiKey: String,
        @Query("with_original_language") language: String = "hi|ta|te|ml|kn",
        @Query("region") region: String = "IN",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // SOUTH INDIAN MOVIES (TAMIL, TELUGU, MALAYALAM, KANNADA)
    // =========================================================

    @GET("discover/movie")
    suspend fun getSouthIndianMovies(
        @Query("api_key") apiKey: String,
        @Query("with_original_language") language: String = "ta|te|ml|kn",
        @Query("region") region: String = "IN",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // HOLLYWOOD MOVIES (ENGLISH)
    // =========================================================

    @GET("discover/movie")
    suspend fun getHollywoodMovies(
        @Query("api_key") apiKey: String,
        @Query("with_original_language") language: String = "en",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // HINDI MOVIES
    // =========================================================

    @GET("discover/movie")
    suspend fun getHindiMovies(
        @Query("api_key") apiKey: String,
        @Query("with_original_language") languageCode: String = "hi",
        @Query("with_origin_country") country: String = "IN",
        @Query("region") region: String = "IN",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // TAMIL MOVIES
    // =========================================================

    @GET("discover/movie")
    suspend fun getTamilMovies(
        @Query("api_key") apiKey: String,
        @Query("with_original_language") languageCode: String = "ta",
        @Query("with_origin_country") country: String = "IN",
        @Query("region") region: String = "IN",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // TELUGU MOVIES
    // =========================================================

    @GET("discover/movie")
    suspend fun getTeluguMovies(
        @Query("api_key") apiKey: String,
        @Query("with_original_language") languageCode: String = "te",
        @Query("with_origin_country") country: String = "IN",
        @Query("region") region: String = "IN",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // MALAYALAM MOVIES
    // =========================================================

    @GET("discover/movie")
    suspend fun getMalayalamMovies(
        @Query("api_key") apiKey: String,
        @Query("with_original_language") languageCode: String = "ml",
        @Query("with_origin_country") country: String = "IN",
        @Query("region") region: String = "IN",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // KANNADA MOVIES
    // =========================================================

    @GET("discover/movie")
    suspend fun getKannadaMovies(
        @Query("api_key") apiKey: String,
        @Query("with_original_language") languageCode: String = "kn",
        @Query("with_origin_country") country: String = "IN",
        @Query("region") region: String = "IN",
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // ⭐ UPCOMING MOVIES
    // =========================================================

    @GET("movie/upcoming")
    suspend fun getUpcomingMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "en-US",
        @Query("region") region: String = "IN",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // WATCH PROVIDERS
    // =========================================================

    @GET("movie/{movie_id}/watch/providers")
    suspend fun getWatchProviders(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String
    ): WatchProviderResponse


    // =========================================================
    // MOVIES BY GENRE
    // =========================================================

    @GET("discover/movie")
    suspend fun getMoviesByGenre(
        @Query("api_key") apiKey: String,
        @Query("with_genres") genreId: Int,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("language") language: String = "en-US",
        @Query("region") region: String = "IN",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // SIMILAR MOVIES
    // =========================================================

    @GET("movie/{movie_id}/similar")
    suspend fun getSimilarMovies(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // MOVIE RECOMMENDATIONS
    // =========================================================

    @GET("movie/{movie_id}/recommendations")
    suspend fun getMovieRecommendations(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "en-US",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // MOVIE CREDITS
    // =========================================================

    @GET("movie/{movie_id}/credits")
    suspend fun getMovieCredits(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "en-US"
    ): TmdbCreditsResponse


    // =========================================================
    // TRENDING
    // =========================================================

    @GET("trending/movie/week")
    suspend fun getTrendingMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "en-US"
    ): TmdbMovieResponse


    // =========================================================
    // POPULAR
    // =========================================================

    @GET("movie/popular")
    suspend fun getPopularMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "en-US",
        @Query("region") region: String = "IN",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // TOP RATED
    // =========================================================

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "en-US",
        @Query("region") region: String = "IN",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // SEARCH
    // =========================================================

    @GET("search/movie")
    suspend fun searchMovies(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("language") language: String = "en-US",
        @Query("region") region: String = "IN",
        @Query("page") page: Int = 1
    ): TmdbMovieResponse


    // =========================================================
    // MOVIE DETAILS
    // =========================================================

    @GET("movie/{movie_id}")
    suspend fun getMovieDetails(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "en-US"
    ): TmdbMovie


    // =========================================================
    // MOVIE VIDEOS (TRAILERS)
    // =========================================================

    @GET("movie/{movie_id}/videos")
    suspend fun getMovieVideos(
        @Path("movie_id") movieId: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String = "en-US"
    ): TmdbVideoResponse


    // =========================================================
    // RETROFIT
    // =========================================================

    companion object {

        fun create(): TmdbApi {
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl("https://api.themoviedb.org/3/")
                .client(okHttpClient)
                .addConverterFactory(
                    GsonConverterFactory.create()
                )
                .build()

            return retrofit.create(TmdbApi::class.java)
        }
    }
}