package com.example.movierecommendationsystem

import java.io.Serializable

data class NotificationItem(
    val id: Int,
    val typeName: String,         // e.g. "New Recommendation", "New Movie Release", "Trending Now", "Special Offer", "Watchlist Update", "App Update"
    val category: String,         // "All", "Recommendations", "Updates", "Offers"
    val badgeSymbol: String,
    val description: String,
    val fullDetails: String,
    val timestamp: String,        // "1h ago", "3h ago", "5h ago", "1d ago", "2d ago"
    val posterUrl: String = "",
    val posterDrawableRes: Int = 0,
    var isRead: Boolean = false,
    val movieId: Int = 286217,    // Default sample TMDB movie ID
    val movieTitle: String = "The Martian",
    val movieRating: Double = 8.0,
    val movieYear: String = "2015",
    val movieDuration: String = "2h 24m",
    val movieGenre: String = "Sci-Fi",
    val backdropUrl: String = "https://image.tmdb.org/t/p/w780/5aG1rmP34S28MAnP3R42vfL3A8K.jpg"
) : Serializable
