package com.example.movierecommendationsystem

import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.imageview.ShapeableImageView
import java.io.ByteArrayOutputStream
import java.util.Calendar

class EditProfileActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var imgEditPhoto: ShapeableImageView
    private lateinit var btnChangePhoto: ImageView
    private lateinit var btnChangePhotoRow: View

    private lateinit var edtEditName: EditText
    private lateinit var edtEditEmail: EditText
    private lateinit var edtEditMobile: EditText
    private lateinit var edtEditBio: EditText

    private lateinit var btnEditDob: View
    private lateinit var txtEditDob: TextView

    private lateinit var btnEditGender: View
    private lateinit var txtEditGender: TextView

    private lateinit var btnSaveProfile: Button
    private lateinit var btnEditProfileBack: ImageView

    private var selectedPhotoUri: Uri? = null

    private val prefs by lazy {
        getSharedPreferences("auth_session", MODE_PRIVATE)
    }

    private val photoPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                selectedPhotoUri = uri
                try {
                    val bitmap = contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it)
                    }
                    if (bitmap != null) {
                        val circularBmp = getCircularBitmap(bitmap)
                        imgEditPhoto.scaleType = ImageView.ScaleType.CENTER_CROP
                        imgEditPhoto.setPadding(0, 0, 0, 0)
                        imgEditPhoto.setImageBitmap(circularBmp)
                        if (circularBmp !== bitmap) {
                            bitmap.recycle()
                        }
                        Toast.makeText(this, "Profile photo updated. Click Save Changes to apply.", Toast.LENGTH_SHORT).show()
                    }
                } catch (_: Exception) {
                    imgEditPhoto.setImageURI(uri)
                }
            }
        }

    private fun showPhotoSourceDialog() {
        val options = arrayOf("Take Photo (Camera)", "Choose from Files / Gallery")
        AlertDialog.Builder(this)
            .setTitle("Change Profile Photo")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                            launchCamera()
                        } else {
                            requestCameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                    1 -> {
                        photoPicker.launch(arrayOf("image/*"))
                    }
                }
            }
            .show()
    }

    private val requestCameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(this, "Camera permission is required to take photos", Toast.LENGTH_SHORT).show()
        }
    }

    private fun launchCamera() {
        val intent = android.content.Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
        cameraThumbnailLauncher.launch(intent)
    }

    private val cameraThumbnailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            @Suppress("DEPRECATION")
            val bitmap = result.data?.extras?.get("data") as? Bitmap
            if (bitmap != null) {
                val circularBmp = getCircularBitmap(bitmap)
                imgEditPhoto.scaleType = ImageView.ScaleType.CENTER_CROP
                imgEditPhoto.setPadding(0, 0, 0, 0)
                imgEditPhoto.setImageBitmap(circularBmp)

                val uri = saveBitmapToUri(bitmap)
                if (uri != null) {
                    selectedPhotoUri = uri
                }
                Toast.makeText(this, "Profile photo updated. Click Save Changes to apply.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveBitmapToUri(bitmap: Bitmap): Uri? {
        return try {
            val file = java.io.File(cacheDir, "profile_camera_${System.currentTimeMillis()}.png")
            val stream = java.io.FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.flush()
            stream.close()
            Uri.fromFile(file)
        } catch (_: Exception) {
            null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        dbHelper = DatabaseHelper(this)

        initViews()

        val userId = prefs.getLong("user_id", -1L)
        if (!prefs.getBoolean("logged_in", false) || userId == -1L) {
            showMessage("Please log in again")
            finish()
            return
        }

        populateExistingData(userId)
        setupClickListeners(userId)
    }

    private fun initViews() {
        btnEditProfileBack = findViewById(R.id.btnEditProfileBack)
        imgEditPhoto = findViewById(R.id.imgEditPhoto)
        btnChangePhoto = findViewById(R.id.btnChangePhoto)
        btnChangePhotoRow = findViewById(R.id.btnChangePhotoRow)

        edtEditName = findViewById(R.id.edtEditName)
        edtEditEmail = findViewById(R.id.edtEditEmail)
        edtEditMobile = findViewById(R.id.edtEditMobile)
        edtEditBio = findViewById(R.id.edtEditBio)

        btnEditDob = findViewById(R.id.btnEditDob)
        txtEditDob = findViewById(R.id.txtEditDob)

        btnEditGender = findViewById(R.id.btnEditGender)
        txtEditGender = findViewById(R.id.txtEditGender)

        btnSaveProfile = findViewById(R.id.btnSaveProfile)
    }

    private fun populateExistingData(userId: Long) {
        val name = prefs.getString("name", "Dhirendra Rathod") ?: "Dhirendra Rathod"
        val email = prefs.getString("email", "dhirendra9@gmail.com") ?: "dhirendra9@gmail.com"
        val mobile = prefs.getString("mobile", "+91 98765 43210") ?: "+91 98765 43210"
        val bio = prefs.getString("bio", "Movie lover | Tech Enthusiast | Always exploring new stories.") ?: "Movie lover | Tech Enthusiast | Always exploring new stories."
        val dob = prefs.getString("dob", "15 March 2004") ?: "15 March 2004"
        val gender = prefs.getString("gender", "Male") ?: "Male"

        edtEditName.setText(name)
        edtEditEmail.setText(email)
        edtEditMobile.setText(mobile)
        edtEditBio.setText(bio)
        txtEditDob.text = dob
        txtEditGender.text = gender

        loadSavedPhoto(userId)
    }

    private fun setupClickListeners(userId: Long) {
        btnEditProfileBack.setOnClickListener { finish() }

        btnChangePhoto.setOnClickListener {
            showPhotoSourceDialog()
        }

        btnChangePhotoRow.setOnClickListener {
            showPhotoSourceDialog()
        }

        btnEditDob.setOnClickListener {
            showDatePickerDialog()
        }

        btnEditGender.setOnClickListener {
            showGenderSelectionDialog()
        }

        btnSaveProfile.setOnClickListener {
            saveProfile(userId)
        }
    }

    private fun showDatePickerDialog() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR) - 20
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(
            this,
            { _, selectedYear, selectedMonth, selectedDay ->
                val monthNames = arrayOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
                val formatted = "$selectedDay ${monthNames[selectedMonth]} $selectedYear"
                txtEditDob.text = formatted
            },
            year, month, day
        )
        dpd.show()
    }

    private fun showGenderSelectionDialog() {
        val options = arrayOf("Male", "Female", "Other", "Prefer not to say")
        AlertDialog.Builder(this)
            .setTitle("Select Gender")
            .setItems(options) { _, which ->
                txtEditGender.text = options[which]
            }
            .show()
    }

    private fun loadSavedPhoto(userId: Long) {
        val photoBytes = dbHelper.getProfilePhoto(userId)

        if (photoBytes != null) {
            val bitmap = BitmapFactory.decodeByteArray(photoBytes, 0, photoBytes.size)
            if (bitmap != null) {
                imgEditPhoto.setImageBitmap(bitmap)
                return
            }
        }

        imgEditPhoto.setImageResource(R.drawable.default_profile_avatar)
    }

    private fun saveProfile(userId: Long) {
        val name = edtEditName.text.toString().trim()
        val email = edtEditEmail.text.toString().trim()
        val mobile = edtEditMobile.text.toString().trim()
        val bio = edtEditBio.text.toString().trim()
        val dob = txtEditDob.text.toString().trim()
        val gender = txtEditGender.text.toString().trim()

        if (name.isEmpty()) {
            edtEditName.error = "Enter your name"
            return
        }

        if (email.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEditEmail.error = "Enter a valid email address"
            return
        }

        // Update profile in DB
        dbHelper.updateUserProfile(userId, name, mobile, email)

        // Save newly selected photo if picked
        if (selectedPhotoUri != null) {
            val photoBytes = photoToBytes(selectedPhotoUri!!)
            if (photoBytes != null) {
                dbHelper.saveProfilePhoto(userId, photoBytes)
            }
        }

        // Update session
        prefs.edit()
            .putString("name", name)
            .putString("email", email)
            .putString("mobile", mobile)
            .putString("bio", bio)
            .putString("dob", dob)
            .putString("gender", gender)
            .apply()

        showMessage("Profile saved successfully!")
        finish()
    }

    private fun getCircularBitmap(bitmap: Bitmap): Bitmap {
        val size = minOf(bitmap.width, bitmap.height)
        val output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val paint = Paint().apply { isAntiAlias = true }
        val rectF = RectF(0f, 0f, size.toFloat(), size.toFloat())

        val srcX = (bitmap.width - size) / 2
        val srcY = (bitmap.height - size) / 2
        val srcRect = android.graphics.Rect(srcX, srcY, srcX + size, srcY + size)

        canvas.drawARGB(0, 0, 0, 0)
        canvas.drawOval(rectF, paint)
        paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
        canvas.drawBitmap(bitmap, srcRect, android.graphics.Rect(0, 0, size, size), paint)
        return output
    }

    private fun photoToBytes(uri: Uri): ByteArray? {
        return try {
            val bitmap = contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it)
            } ?: return null

            val circular = getCircularBitmap(bitmap)
            val maxSize = 512
            val scale = minOf(1f, maxSize.toFloat() / maxOf(circular.width, circular.height))

            val resized = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    circular,
                    (circular.width * scale).toInt().coerceAtLeast(1),
                    (circular.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                circular
            }

            val output = ByteArrayOutputStream()
            resized.compress(Bitmap.CompressFormat.PNG, 100, output)

            if (resized !== circular) resized.recycle()
            if (circular !== bitmap) circular.recycle()
            bitmap.recycle()

            output.toByteArray()
        } catch (_: Exception) {
            null
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}
