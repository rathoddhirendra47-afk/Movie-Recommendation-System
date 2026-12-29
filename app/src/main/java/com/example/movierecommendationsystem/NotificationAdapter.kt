package com.example.movierecommendationsystem

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupWindow
import android.widget.TextView
import android.widget.Toast
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.MultiTransformation
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners

class NotificationAdapter(
    private var notifications: MutableList<NotificationItem>,
    private val onItemClick: (NotificationItem) -> Unit,
    private val onDeleteItem: (NotificationItem) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    class NotificationViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: CardView = view.findViewById(R.id.cardNotification)
        val poster: ImageView = view.findViewById(R.id.imgNotificationPoster)
        val graphicIcon: TextView = view.findViewById(R.id.txtGraphicIcon)
        val badgeSymbol: TextView = view.findViewById(R.id.txtBadgeSymbol)
        val typeName: TextView = view.findViewById(R.id.txtTypeName)
        val timestamp: TextView = view.findViewById(R.id.txtTimestamp)
        val description: TextView = view.findViewById(R.id.txtDescription)
        val btnMoreMenu: ImageView = view.findViewById(R.id.btnMoreMenu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_notification_card, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val item = notifications[position]

        holder.typeName.text = item.typeName
        holder.badgeSymbol.text = item.badgeSymbol
        holder.timestamp.text = item.timestamp
        holder.description.text = item.description

        // Read/Unread card background
        if (item.isRead) {
            holder.card.setBackgroundResource(R.drawable.bg_notification_card_read)
        } else {
            holder.card.setBackgroundResource(R.drawable.bg_notification_card)
        }

        // Image / Graphic Icon
        if (item.posterUrl.isNotEmpty()) {
            holder.poster.visibility = View.VISIBLE
            holder.graphicIcon.visibility = View.GONE
            val radiusPx = (10 * holder.itemView.resources.displayMetrics.density).toInt()
            Glide.with(holder.itemView.context)
                .load(item.posterUrl)
                .placeholder(R.drawable.ic_poster_placeholder)
                .error(R.drawable.ic_poster_placeholder)
                .transform(MultiTransformation(CenterCrop(), RoundedCorners(radiusPx)))
                .into(holder.poster)
        } else {
            holder.poster.visibility = View.GONE
            holder.graphicIcon.visibility = View.VISIBLE
            holder.graphicIcon.text = item.badgeSymbol
        }

        // Click on item -> Open detail
        holder.itemView.setOnClickListener {
            item.isRead = true
            holder.card.setBackgroundResource(R.drawable.bg_notification_card_read)
            val ctx = holder.itemView.context
            DatabaseHelper(ctx).markNotificationRead(item.id.toLong(), true)
            onItemClick(item)
        }

        // 3-dots Menu Popup Modal (Anchored directly to btnMoreMenu)
        holder.btnMoreMenu.setOnClickListener {
            showContextMenu(holder.btnMoreMenu, item, holder.adapterPosition)
        }
    }

    override fun getItemCount(): Int = notifications.size

    fun updateData(newList: List<NotificationItem>) {
        notifications = newList.toMutableList()
        notifyDataSetChanged()
    }

    private fun showContextMenu(anchorView: View, item: NotificationItem, position: Int) {
        val context = anchorView.context
        val inflater = LayoutInflater.from(context)
        val popupView = inflater.inflate(R.layout.dialog_notification_context_menu, null)

        val popupWindow = PopupWindow(
            popupView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        )

        popupWindow.elevation = 16f
        popupWindow.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val txtMarkReadText = popupView.findViewById<TextView>(R.id.txtMarkReadText)
        if (txtMarkReadText != null) {
            txtMarkReadText.text = if (item.isRead) "Mark as Unread" else "Mark as Read"
        }

        // 1. Mark as Read / Unread
        popupView.findViewById<View>(R.id.menuMarkRead)?.setOnClickListener {
            popupWindow.dismiss()
            item.isRead = !item.isRead
            DatabaseHelper(context).markNotificationRead(item.id.toLong(), item.isRead)
            if (position in 0 until notifications.size) {
                notifyItemChanged(position)
            } else {
                notifyDataSetChanged()
            }
            val msg = if (item.isRead) "Marked as read" else "Marked as unread"
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }

        // 2. Delete Notification
        popupView.findViewById<View>(R.id.menuDeleteNotification)?.setOnClickListener {
            popupWindow.dismiss()
            if (position in 0 until notifications.size) {
                DatabaseHelper(context).deleteNotification(item.id.toLong())
                notifications.removeAt(position)
                notifyItemRemoved(position)
                notifyItemRangeChanged(position, notifications.size)
                onDeleteItem(item)
                Toast.makeText(context, "Notification deleted", Toast.LENGTH_SHORT).show()
            }
        }

        // 3. Turn Off This Type
        popupView.findViewById<View>(R.id.menuTurnOffType)?.setOnClickListener {
            popupWindow.dismiss()
            Toast.makeText(context, "Notifications for '${item.typeName}' turned off", Toast.LENGTH_SHORT).show()
        }

        // 4. View Details
        popupView.findViewById<View>(R.id.menuViewDetails)?.setOnClickListener {
            popupWindow.dismiss()
            item.isRead = true
            DatabaseHelper(context).markNotificationRead(item.id.toLong(), true)
            if (position in 0 until notifications.size) {
                notifyItemChanged(position)
            }
            onItemClick(item)
        }

        // Show popup window anchored to 3-dots icon
        try {
            val xOffset = (-150 * context.resources.displayMetrics.density).toInt()
            popupWindow.showAsDropDown(anchorView, xOffset, 0)
        } catch (_: Exception) {
            popupWindow.showAsDropDown(anchorView)
        }
    }
}
