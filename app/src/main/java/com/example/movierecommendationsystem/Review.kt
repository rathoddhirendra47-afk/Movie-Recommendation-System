package com.example.movierecommendationsystem

data class Review(

    val id: Long,

    val userId: Long,

    val movieId: Int,

    val movieTitle: String,

    val rating: Float,

    val reviewText: String,

    val reviewDate: Long,

    val reviewerName: String = "Movie User"
)