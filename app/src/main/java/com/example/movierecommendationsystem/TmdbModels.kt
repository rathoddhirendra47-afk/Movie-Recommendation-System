package com.example.movierecommendationsystem

import com.google.gson.annotations.SerializedName

data class TmdbMovieResponse(
    val page: Int = 1,
    val results: List<TmdbMovie> = emptyList(),
    @SerializedName("total_pages")
    val totalPages: Int = 0
)

data class TmdbGenre(
    val id: Int = 0,
    val name: String = ""
)

data class TmdbMovie(
    val id: Int,
    val title: String = "",
    @SerializedName("poster_path")
    val posterPath: String? = null,
    @SerializedName("backdrop_path")
    val backdropPath: String? = null,
    @SerializedName("vote_average")
    val voteAverage: Double = 0.0,
    @SerializedName("vote_count")
    val voteCount: Int = 0,
    @SerializedName("release_date")
    val releaseDate: String? = null,
    val overview: String = "",
    val tagline: String? = null,
    val runtime: Int? = null,
    @SerializedName("original_language")
    val originalLanguage: String? = null,
    @SerializedName("genre_ids")
    val genreIds: List<Int> = emptyList(),
    val genres: List<TmdbGenre> = emptyList(),
    var recommendationReason: String? = null
) {
    val posterUrl: String?
        get() = posterPath?.let {
            "https://image.tmdb.org/t/p/w500$it"
        }

    val backdropUrl: String?
        get() = backdropPath?.let {
            "https://image.tmdb.org/t/p/w780$it"
        }

    val formattedRuntime: String
        get() = runtime?.let { "${it / 60}h ${it % 60}m" } ?: "N/A"

    val genreNames: String
        get() = if (genres.isNotEmpty()) {
            genres.joinToString(", ") { it.name }
        } else {
            genreIds.mapNotNull { TMDB_GENRE_MAP[it] }.joinToString(", ")
        }

    companion object {
        val TMDB_GENRE_MAP = mapOf(
            28 to "Action",
            12 to "Adventure",
            16 to "Animation",
            35 to "Comedy",
            80 to "Crime",
            99 to "Documentary",
            18 to "Drama",
            10751 to "Family",
            14 to "Fantasy",
            36 to "History",
            27 to "Horror",
            10402 to "Music",
            9648 to "Mystery",
            10749 to "Romance",
            878 to "Sci-Fi",
            10770 to "TV Movie",
            53 to "Thriller",
            10752 to "War",
            37 to "Western"
        )
    }
}

data class TmdbCreditsResponse(
    val id: Int = 0,
    val cast: List<TmdbCast> = emptyList(),
    val crew: List<TmdbCrew> = emptyList()
)

data class TmdbCrew(
    val id: Int = 0,
    val name: String = "",
    val job: String = "",
    val department: String = ""
)

data class TmdbCast(
    val id: Int = 0,
    val name: String = "",
    val character: String? = null,
    @SerializedName("profile_path")
    val profilePath: String? = null
) {
    val profileUrl: String?
        get() = profilePath?.let {
            "https://image.tmdb.org/t/p/w185$it"
        }
}

data class TmdbVideoResponse(
    val id: Int = 0,
    val results: List<TmdbVideo> = emptyList()
)

data class TmdbVideo(
    val id: String = "",
    val key: String = "",
    val name: String = "",
    val site: String = "",
    val type: String = ""
)
