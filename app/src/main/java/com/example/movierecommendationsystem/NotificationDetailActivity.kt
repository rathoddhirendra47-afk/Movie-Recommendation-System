package com.example.movierecommendationsystem

import android.os.Build
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class NotificationDetailActivity : AppCompatActivity() {

    private lateinit var btnDetailBack: ImageView
    private lateinit var txtDetailBadge: TextView
    private lateinit var txtDetailTypeName: TextView
    private lateinit var txtDetailTimestamp: TextView
    private lateinit var txtDetailDescription: TextView

    private var notificationItem: NotificationItem? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notification_detail)

        try {
            @Suppress("DEPRECATION")
            notificationItem = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getSerializableExtra("notification_item", NotificationItem::class.java)
            } else {
                intent.getSerializableExtra("notification_item") as? NotificationItem
            }
        } catch (_: Exception) {
            notificationItem = null
        }

        initViews()

        if (notificationItem == null) {
            Toast.makeText(this, "Notification details not available", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        bindNotificationDetails()
    }

    private fun initViews() {
        btnDetailBack = findViewById(R.id.btnDetailBack)
        txtDetailBadge = findViewById(R.id.txtDetailBadge)
        txtDetailTypeName = findViewById(R.id.txtDetailTypeName)
        txtDetailTimestamp = findViewById(R.id.txtDetailTimestamp)
        txtDetailDescription = findViewById(R.id.txtDetailDescription)

        btnDetailBack.setOnClickListener { finish() }
    }

    private fun bindNotificationDetails() {
        val item = notificationItem ?: return

        txtDetailBadge.text = item.badgeSymbol.ifEmpty { "" }
        txtDetailTypeName.text = item.typeName.ifEmpty { "Notification" }
        txtDetailTimestamp.text = item.timestamp.ifEmpty { "Just now" }
        txtDetailDescription.text = item.description
    }
}
