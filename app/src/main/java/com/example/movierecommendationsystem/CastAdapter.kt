package com.example.movierecommendationsystem

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop

class CastAdapter(
    private val castList: List<TmdbCast>
) : RecyclerView.Adapter<CastAdapter.CastViewHolder>() {

    class CastViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgCastPhoto: ImageView = itemView.findViewById(R.id.imgCastPhoto)
        val txtCastName: TextView = itemView.findViewById(R.id.txtCastName)
        val txtCastCharacter: TextView = itemView.findViewById(R.id.txtCastCharacter)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CastViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cast, parent, false)
        return CastViewHolder(view)
    }

    override fun onBindViewHolder(holder: CastViewHolder, position: Int) {
        val cast = castList[position]

        holder.txtCastName.text = cast.name
        holder.txtCastCharacter.text = cast.character ?: ""

        Glide.with(holder.itemView.context)
            .load(cast.profileUrl)
            .placeholder(R.drawable.profile_avatar_bg)
            .error(R.drawable.profile_avatar_bg)
            .transform(CircleCrop())
            .into(holder.imgCastPhoto)
    }

    override fun getItemCount(): Int = castList.size
}
