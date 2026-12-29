package com.example.movierecommendationsystem

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.app.NotificationManagerCompat

class PermissionManagerActivity : AppCompatActivity() {

    private lateinit var btnBack: ImageView
    private lateinit var rowCamera: LinearLayout
    private lateinit var rowNotifications: LinearLayout
    private lateinit var rowPhotos: LinearLayout
    private lateinit var rowMicrophone: LinearLayout
    private lateinit var rowLocation: LinearLayout
    private lateinit var rowNetwork: LinearLayout

    private lateinit var txtStatusCamera: TextView
    private lateinit var txtStatusNotifications: TextView
    private lateinit var txtStatusPhotos: TextView
    private lateinit var txtStatusMicrophone: TextView
    private lateinit var txtStatusLocation: TextView
    private lateinit var txtStatusNetwork: TextView

    private lateinit var btnManageSystemSettings: Button

    // Permission Launchers
    private val requestCameraLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        updatePermissionsUI()
        if (granted) {
            Toast.makeText(this, "Camera permission granted", Toast.LENGTH_SHORT).show()
        } else {
            showPermissionDeniedDialog("Camera", "Camera permission is required to take profile photos. You can enable it in app settings.")
        }
    }

    private val requestNotificationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        updatePermissionsUI()
        if (granted) {
            Toast.makeText(this, "Notifications enabled", Toast.LENGTH_SHORT).show()
        } else {
            showPermissionDeniedDialog("Notifications", "Notifications are needed for movie and recommendation alerts.")
        }
    }

    private val requestPhotosLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        updatePermissionsUI()
        if (granted) {
            Toast.makeText(this, "Photos & Videos permission granted", Toast.LENGTH_SHORT).show()
        } else {
            showPermissionDeniedDialog("Photos & Videos", "Storage permission is needed to select profile and movie images.")
        }
    }

    private val requestMicrophoneLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        updatePermissionsUI()
        if (granted) {
            Toast.makeText(this, "Microphone permission granted", Toast.LENGTH_SHORT).show()
        } else {
            showPermissionDeniedDialog("Microphone", "Microphone permission is needed for voice search features.")
        }
    }

    private val requestLocationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        updatePermissionsUI()
        if (granted) {
            Toast.makeText(this, "Location permission granted", Toast.LENGTH_SHORT).show()
        } else {
            showPermissionDeniedDialog("Location", "Location permission is optional and used for location-based recommendations.")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_permission_manager)

        initViews()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        updatePermissionsUI()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        rowCamera = findViewById(R.id.rowCamera)
        rowNotifications = findViewById(R.id.rowNotifications)
        rowPhotos = findViewById(R.id.rowPhotos)
        rowMicrophone = findViewById(R.id.rowMicrophone)
        rowLocation = findViewById(R.id.rowLocation)
        rowNetwork = findViewById(R.id.rowNetwork)

        txtStatusCamera = findViewById(R.id.txtStatusCamera)
        txtStatusNotifications = findViewById(R.id.txtStatusNotifications)
        txtStatusPhotos = findViewById(R.id.txtStatusPhotos)
        txtStatusMicrophone = findViewById(R.id.txtStatusMicrophone)
        txtStatusLocation = findViewById(R.id.txtStatusLocation)
        txtStatusNetwork = findViewById(R.id.txtStatusNetwork)

        btnManageSystemSettings = findViewById(R.id.btnManageSystemSettings)
    }

    private fun setupListeners() {
        btnBack.setOnClickListener { finish() }

        rowCamera.setOnClickListener {
            if (isPermissionGranted(Manifest.permission.CAMERA)) {
                Toast.makeText(this, "Camera permission is already granted", Toast.LENGTH_SHORT).show()
            } else {
                requestCameraLauncher.launch(Manifest.permission.CAMERA)
            }
        }

        rowNotifications.setOnClickListener {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                if (isPermissionGranted(Manifest.permission.POST_NOTIFICATIONS)) {
                    Toast.makeText(this, "Notifications permission is already granted", Toast.LENGTH_SHORT).show()
                } else {
                    requestNotificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                if (NotificationManagerCompat.from(this).areNotificationsEnabled()) {
                    Toast.makeText(this, "Notifications are enabled", Toast.LENGTH_SHORT).show()
                } else {
                    openAppSettings()
                }
            }
        }

        rowPhotos.setOnClickListener {
            val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Manifest.permission.READ_MEDIA_IMAGES
            } else {
                Manifest.permission.READ_EXTERNAL_STORAGE
            }
            if (isPermissionGranted(permission)) {
                Toast.makeText(this, "Photos permission is already granted", Toast.LENGTH_SHORT).show()
            } else {
                requestPhotosLauncher.launch(permission)
            }
        }

        rowMicrophone.setOnClickListener {
            if (isPermissionGranted(Manifest.permission.RECORD_AUDIO)) {
                Toast.makeText(this, "Microphone permission is already granted", Toast.LENGTH_SHORT).show()
            } else {
                requestMicrophoneLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }

        rowLocation.setOnClickListener {
            if (isPermissionGranted(Manifest.permission.ACCESS_FINE_LOCATION)) {
                Toast.makeText(this, "Location permission is already granted", Toast.LENGTH_SHORT).show()
            } else {
                requestLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

        rowNetwork.setOnClickListener {
            val connected = isNetworkConnected()
            val status = if (connected) "Connected (Active)" else "Offline / No connection"
            Toast.makeText(this, "Network Status: $status", Toast.LENGTH_SHORT).show()
        }

        btnManageSystemSettings.setOnClickListener {
            openAppSettings()
        }
    }

    private fun isPermissionGranted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED
    }

    private fun isNotificationsEnabled(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return isPermissionGranted(Manifest.permission.POST_NOTIFICATIONS)
        }
        return NotificationManagerCompat.from(this).areNotificationsEnabled()
    }

    private fun isPhotosGranted(): Boolean {
        val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_IMAGES
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return isPermissionGranted(permission)
    }

    private fun isNetworkConnected(): Boolean {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun updatePermissionsUI() {
        // Camera
        val cameraGranted = isPermissionGranted(Manifest.permission.CAMERA)
        updateStatusBadge(txtStatusCamera, cameraGranted)

        // Notifications
        val notifGranted = isNotificationsEnabled()
        updateStatusBadge(txtStatusNotifications, notifGranted)

        // Photos & Videos
        val photosGranted = isPhotosGranted()
        updateStatusBadge(txtStatusPhotos, photosGranted)

        // Microphone
        val micGranted = isPermissionGranted(Manifest.permission.RECORD_AUDIO)
        updateStatusBadge(txtStatusMicrophone, micGranted)

        // Location
        val locGranted = isPermissionGranted(Manifest.permission.ACCESS_FINE_LOCATION)
        updateStatusBadge(txtStatusLocation, locGranted)

        // Network
        val netConnected = isNetworkConnected()
        updateStatusBadge(txtStatusNetwork, netConnected)
    }

    private fun updateStatusBadge(textView: TextView, isGranted: Boolean) {
        if (isGranted) {
            textView.text = "ON"
            textView.setTextColor(ContextCompat.getColor(this, R.color.stream_green))
            textView.setBackgroundResource(R.drawable.profile_stat_bg)
        } else {
            textView.text = "OFF"
            textView.setTextColor(ContextCompat.getColor(this, R.color.cinema_crimson))
            textView.setBackgroundResource(R.drawable.live_badge_bg)
        }
    }

    private fun showPermissionDeniedDialog(permissionName: String, message: String) {
        AlertDialog.Builder(this)
            .setTitle("$permissionName Permission Required")
            .setMessage("$message\n\nWould you like to open App Settings to enable it?")
            .setPositiveButton("Open Settings") { _, _ ->
                openAppSettings()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
        }
        startActivity(intent)
    }
}
