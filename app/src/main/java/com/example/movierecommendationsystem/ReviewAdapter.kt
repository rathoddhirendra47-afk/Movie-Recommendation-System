package com.example.movierecommendationsystem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReviewAdapter(
    private val reviews: List<Review>
) : RecyclerView.Adapter<ReviewAdapter.ReviewViewHolder>() {

    class ReviewViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        val txtReviewerName: TextView =
            itemView.findViewById(R.id.txtReviewerName)

        val txtReviewRating: TextView =
            itemView.findViewById(R.id.txtReviewRating)

        val txtReviewDate: TextView =
            itemView.findViewById(R.id.txtReviewDate)

        val txtReviewText: TextView =
            itemView.findViewById(R.id.txtReviewText)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ReviewViewHolder {

        val view =
            LayoutInflater.from(parent.context)
                .inflate(
                    R.layout.item_review,
                    parent,
                    false
                )

        return ReviewViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ReviewViewHolder,
        position: Int
    ) {

        val review = reviews[position]

        holder.txtReviewerName.text =
            review.reviewerName

        holder.txtReviewRating.text =
            "★ %.1f".format(review.rating)

        holder.txtReviewText.text =
            review.reviewText

        val dateFormat =
            SimpleDateFormat(
                "dd MMM yyyy",
                Locale.getDefault()
            )

        holder.txtReviewDate.text =
            dateFormat.format(
                Date(review.reviewDate)
            )
    }

    override fun getItemCount(): Int {
        return reviews.size
    }
}