package com.example.movierecommendationsystem

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteConstraintException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(
    private val appContext: Context
) : SQLiteOpenHelper(
    appContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    companion object {

        private const val DATABASE_NAME = "MovieFinder.db"

        // Version 9 = User Preferences, Search History, Notification Preferences, Watch Notes & Ratings
        private const val DATABASE_VERSION = 9

        // Tables
        private const val TABLE_USERS = "users"
        private const val TABLE_WATCHLIST = "watchlist"
        private const val TABLE_HISTORY = "history"
        private const val TABLE_REVIEWS = "reviews"
        private const val TABLE_SEARCH_HISTORY = "search_history"
        private const val TABLE_NOTIFICATION_PREFS = "notification_prefs"

        // Common columns
        private const val COLUMN_ID = "id"
        private const val COLUMN_USER_ID = "user_id"

        // Movie columns
        private const val COLUMN_TITLE = "title"
        private const val COLUMN_GENRE = "genre"
        private const val COLUMN_RATING = "rating"
        private const val COLUMN_DESCRIPTION = "description"
        private const val COLUMN_IMAGE_URL = "image_url"
        private const val COLUMN_VIEWED_AT = "viewed_at"

        // User columns
        private const val COLUMN_PROFILE_PHOTO = "profile_photo"

        // Review columns
        private const val COLUMN_MOVIE_ID = "movie_id"
        private const val COLUMN_REVIEW_RATING = "review_rating"
        private const val COLUMN_REVIEW_TEXT = "review_text"
        private const val COLUMN_REVIEW_DATE = "review_date"
    }


    // =========================================================
    // DATABASE CREATE
    // =========================================================

    override fun onCreate(db: SQLiteDatabase) {

        createUsersTable(db)

        createWatchlistTable(db)

        createHistoryTable(db)

        createReviewsTable(db)

        createNotificationsTable(db)

        createSearchHistoryTable(db)

        createNotificationPreferencesTable(db)
    }


    // =========================================================
    // USERS TABLE
    // =========================================================

    private fun createUsersTable(
        db: SQLiteDatabase
    ) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_USERS (
                
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                
                name TEXT NOT NULL,
                
                mobile TEXT NOT NULL UNIQUE,
                
                email TEXT NOT NULL COLLATE NOCASE UNIQUE,
                
                password_hash TEXT NOT NULL,
                
                $COLUMN_PROFILE_PHOTO BLOB
            )
            """.trimIndent()
        )
    }


    // =========================================================
    // WATCHLIST TABLE
    // =========================================================

    private fun createWatchlistTable(
        db: SQLiteDatabase
    ) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_WATCHLIST (

                $COLUMN_USER_ID INTEGER NOT NULL,

                $COLUMN_ID INTEGER NOT NULL,

                $COLUMN_TITLE TEXT,

                $COLUMN_GENRE TEXT,

                $COLUMN_RATING REAL,

                $COLUMN_DESCRIPTION TEXT,

                $COLUMN_IMAGE_URL TEXT,

                PRIMARY KEY (
                    $COLUMN_USER_ID,
                    $COLUMN_ID
                )
            )
            """.trimIndent()
        )
    }


    // =========================================================
    // HISTORY TABLE
    // =========================================================

    private fun createHistoryTable(
        db: SQLiteDatabase
    ) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_HISTORY (

                $COLUMN_USER_ID INTEGER NOT NULL,

                $COLUMN_ID INTEGER NOT NULL,

                $COLUMN_TITLE TEXT,

                $COLUMN_GENRE TEXT,

                $COLUMN_RATING REAL,

                $COLUMN_DESCRIPTION TEXT,

                $COLUMN_IMAGE_URL TEXT,

                $COLUMN_VIEWED_AT INTEGER,

                PRIMARY KEY (
                    $COLUMN_USER_ID,
                    $COLUMN_ID
                )
            )
            """.trimIndent()
        )
    }


    // =========================================================
    // REVIEWS TABLE
    // =========================================================

    private fun createReviewsTable(
        db: SQLiteDatabase
    ) {

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_REVIEWS (

                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,

                $COLUMN_USER_ID INTEGER NOT NULL,

                $COLUMN_MOVIE_ID INTEGER NOT NULL,

                $COLUMN_TITLE TEXT,

                $COLUMN_REVIEW_RATING REAL NOT NULL,

                $COLUMN_REVIEW_TEXT TEXT NOT NULL,

                $COLUMN_REVIEW_DATE INTEGER NOT NULL,

                UNIQUE (
                    $COLUMN_USER_ID,
                    $COLUMN_MOVIE_ID
                )
            )
            """.trimIndent()
        )
    }


    // =========================================================
    // DATABASE UPGRADE
    // =========================================================

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        // Version 2
        if (oldVersion < 2) {

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS $TABLE_HISTORY (

                    $COLUMN_ID INTEGER PRIMARY KEY,

                    $COLUMN_TITLE TEXT,

                    $COLUMN_GENRE TEXT,

                    $COLUMN_RATING REAL,

                    $COLUMN_DESCRIPTION TEXT,

                    $COLUMN_IMAGE_URL TEXT,

                    $COLUMN_VIEWED_AT INTEGER
                )
                """.trimIndent()
            )
        }


        // Version 3
        if (oldVersion < 3) {

            addColumnIfMissing(
                db,
                TABLE_WATCHLIST,
                COLUMN_IMAGE_URL,
                "TEXT"
            )

            addColumnIfMissing(
                db,
                TABLE_HISTORY,
                COLUMN_IMAGE_URL,
                "TEXT"
            )
        }


        // Version 4
        if (oldVersion < 4) {

            createUsersTable(db)
        }


        // Version 6
        if (oldVersion < 6) {

            addColumnIfMissing(
                db,
                TABLE_USERS,
                COLUMN_PROFILE_PHOTO,
                "BLOB"
            )
        }


        // Version 7
        if (oldVersion < 7) {

            migrateMovieTables(db)
        }


        // Version 8
        // Add Reviews
        if (oldVersion < 8) {

            createReviewsTable(db)
        }

        // Version 9
        // Add Preferences, Search History, Notification Preferences, Watch Notes & Ratings
        if (oldVersion < 9) {
            createSearchHistoryTable(db)
            createNotificationPreferencesTable(db)

            addColumnIfMissing(db, TABLE_USERS, "favorite_genres", "TEXT")
            addColumnIfMissing(db, TABLE_USERS, "favorite_actors", "TEXT")
            addColumnIfMissing(db, TABLE_USERS, "content_languages", "TEXT")

            addColumnIfMissing(db, TABLE_HISTORY, "user_rating", "REAL")
            addColumnIfMissing(db, TABLE_HISTORY, "user_notes", "TEXT")
            addColumnIfMissing(db, TABLE_HISTORY, "runtime_mins", "INTEGER")

            addColumnIfMissing(db, TABLE_WATCHLIST, "user_rating", "REAL")
            addColumnIfMissing(db, TABLE_WATCHLIST, "user_notes", "TEXT")
            addColumnIfMissing(db, TABLE_WATCHLIST, "runtime_mins", "INTEGER")
        }
    }

    private fun createSearchHistoryTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_SEARCH_HISTORY (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USER_ID INTEGER NOT NULL,
                search_query TEXT NOT NULL,
                searched_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    private fun createNotificationPreferencesTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_NOTIFICATION_PREFS (
                $COLUMN_USER_ID INTEGER PRIMARY KEY,
                reminders INTEGER DEFAULT 1,
                daily_recs INTEGER DEFAULT 1,
                watchlist_updates INTEGER DEFAULT 1
            )
            """.trimIndent()
        )
    }


    // =========================================================
    // MIGRATE OLD WATCHLIST + HISTORY
    // =========================================================

    private fun migrateMovieTables(
        db: SQLiteDatabase
    ) {

        val watchlistExists =
            tableExists(
                db,
                TABLE_WATCHLIST
            )

        val historyExists =
            tableExists(
                db,
                TABLE_HISTORY
            )


        // -----------------------------------------
        // OLD WATCHLIST
        // -----------------------------------------

        if (watchlistExists) {

            db.execSQL(
                """
                ALTER TABLE $TABLE_WATCHLIST
                RENAME TO watchlist_old
                """.trimIndent()
            )
        }


        // -----------------------------------------
        // OLD HISTORY
        // -----------------------------------------

        if (historyExists) {

            db.execSQL(
                """
                ALTER TABLE $TABLE_HISTORY
                RENAME TO history_old
                """.trimIndent()
            )
        }


        // -----------------------------------------
        // CREATE NEW TABLES
        // -----------------------------------------

        createWatchlistTable(db)

        createHistoryTable(db)


        // -----------------------------------------
        // COPY OLD DATA TO FIRST USER
        // -----------------------------------------

        val firstUserId =
            getFirstUserId(db)


        if (firstUserId != null) {

            if (
                tableExists(
                    db,
                    "watchlist_old"
                )
            ) {

                copyOldWatchlist(
                    db,
                    firstUserId
                )
            }


            if (
                tableExists(
                    db,
                    "history_old"
                )
            ) {

                copyOldHistory(
                    db,
                    firstUserId
                )
            }
        }


        // -----------------------------------------
        // DELETE OLD TABLES
        // -----------------------------------------

        if (
            tableExists(
                db,
                "watchlist_old"
            )
        ) {

            db.execSQL(
                "DROP TABLE watchlist_old"
            )
        }


        if (
            tableExists(
                db,
                "history_old"
            )
        ) {

            db.execSQL(
                "DROP TABLE history_old"
            )
        }
    }


    // =========================================================
    // COPY OLD WATCHLIST
    // =========================================================

    private fun copyOldWatchlist(
        db: SQLiteDatabase,
        userId: Long
    ) {

        db.execSQL(
            """
            INSERT OR IGNORE INTO $TABLE_WATCHLIST
            (
                $COLUMN_USER_ID,
                $COLUMN_ID,
                $COLUMN_TITLE,
                $COLUMN_GENRE,
                $COLUMN_RATING,
                $COLUMN_DESCRIPTION,
                $COLUMN_IMAGE_URL
            )

            SELECT
                ?,
                $COLUMN_ID,
                $COLUMN_TITLE,
                $COLUMN_GENRE,
                $COLUMN_RATING,
                $COLUMN_DESCRIPTION,
                $COLUMN_IMAGE_URL

            FROM watchlist_old
            """.trimIndent(),

            arrayOf(
                userId.toString()
            )
        )
    }


    // =========================================================
    // COPY OLD HISTORY
    // =========================================================

    private fun copyOldHistory(
        db: SQLiteDatabase,
        userId: Long
    ) {

        db.execSQL(
            """
            INSERT OR IGNORE INTO $TABLE_HISTORY
            (
                $COLUMN_USER_ID,
                $COLUMN_ID,
                $COLUMN_TITLE,
                $COLUMN_GENRE,
                $COLUMN_RATING,
                $COLUMN_DESCRIPTION,
                $COLUMN_IMAGE_URL,
                $COLUMN_VIEWED_AT
            )

            SELECT
                ?,
                $COLUMN_ID,
                $COLUMN_TITLE,
                $COLUMN_GENRE,
                $COLUMN_RATING,
                $COLUMN_DESCRIPTION,
                $COLUMN_IMAGE_URL,
                $COLUMN_VIEWED_AT

            FROM history_old
            """.trimIndent(),

            arrayOf(
                userId.toString()
            )
        )
    }


    // =========================================================
    // ADD COLUMN IF MISSING
    // =========================================================

    private fun addColumnIfMissing(
        db: SQLiteDatabase,
        table: String,
        column: String,
        type: String
    ) {

        val cursor =
            db.rawQuery(
                "PRAGMA table_info($table)",
                null
            )

        val exists =
            cursor.use {

                var found = false

                while (it.moveToNext()) {

                    val columnName =
                        it.getString(1)

                    if (
                        columnName.equals(
                            column,
                            ignoreCase = true
                        )
                    ) {

                        found = true

                        break
                    }
                }

                found
            }


        if (!exists) {

            db.execSQL(
                "ALTER TABLE $table ADD COLUMN $column $type"
            )
        }
    }


    // =========================================================
    // CHECK TABLE EXISTS
    // =========================================================

    private fun tableExists(
        db: SQLiteDatabase,
        tableName: String
    ): Boolean {

        db.rawQuery(
            """
            SELECT name
            FROM sqlite_master
            WHERE type = 'table'
            AND name = ?
            """.trimIndent(),

            arrayOf(tableName)

        ).use { cursor ->

            return cursor.moveToFirst()
        }
    }


    // =========================================================
    // GET FIRST USER
    // =========================================================

    private fun getFirstUserId(
        db: SQLiteDatabase
    ): Long? {

        db.rawQuery(
            """
            SELECT id
            FROM $TABLE_USERS
            ORDER BY id ASC
            LIMIT 1
            """.trimIndent(),

            null

        ).use { cursor ->

            if (cursor.moveToFirst()) {

                return cursor.getLong(0)
            }
        }

        return null
    }


    // =========================================================
    // CURRENT USER ID
    // =========================================================

    private fun getCurrentUserId(): Long {

        val prefs =
            appContext.getSharedPreferences(
                "auth_session",
                Context.MODE_PRIVATE
            )

        return prefs.getLong(
            "user_id",
            -1L
        )
    }


    // =========================================================
    // WATCHLIST
    // =========================================================

    fun addToWatchlist(
        movie: Movie
    ): Boolean {

        val userId =
            getCurrentUserId()

        if (userId == -1L) {
            return false
        }


        val values =
            ContentValues().apply {

                put(
                    COLUMN_USER_ID,
                    userId
                )

                put(
                    COLUMN_ID,
                    movie.id
                )

                put(
                    COLUMN_TITLE,
                    movie.title
                )

                put(
                    COLUMN_GENRE,
                    movie.genre
                )

                put(
                    COLUMN_RATING,
                    movie.rating
                )

                put(
                    COLUMN_DESCRIPTION,
                    movie.description
                )

                put(
                    COLUMN_IMAGE_URL,
                    movie.imageUrl
                )
            }


        val result =
            writableDatabase.insertWithOnConflict(
                TABLE_WATCHLIST,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )


        return result != -1L
    }


    // =========================================================
    // GET WATCHLIST
    // =========================================================

    fun getWatchlist(): ArrayList<Movie> {

        val movies =
            ArrayList<Movie>()

        val userId =
            getCurrentUserId()

        if (userId == -1L) {
            return movies
        }


        readableDatabase.rawQuery(
            """
            SELECT *
            FROM $TABLE_WATCHLIST

            WHERE $COLUMN_USER_ID = ?

            ORDER BY $COLUMN_ID ASC
            """.trimIndent(),

            arrayOf(
                userId.toString()
            )

        ).use { cursor ->

            while (cursor.moveToNext()) {

                movies.add(

                    Movie(

                        id =
                            cursor.getInt(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_ID
                                )
                            ),

                        title =
                            cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_TITLE
                                )
                            ),

                        genre =
                            cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_GENRE
                                )
                            ),

                        rating =
                            cursor.getDouble(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_RATING
                                )
                            ),

                        description =
                            cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_DESCRIPTION
                                )
                            ),

                        imageUrl =
                            cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_IMAGE_URL
                                )
                            ) ?: ""
                    )
                )
            }
        }


        return movies
    }


    // =========================================================
    // REMOVE WATCHLIST
    // =========================================================

    fun removeFromWatchlist(
        movieId: Int
    ): Boolean {

        val userId =
            getCurrentUserId()

        if (userId == -1L) {
            return false
        }


        val rows =
            writableDatabase.delete(

                TABLE_WATCHLIST,

                """
                $COLUMN_USER_ID = ?
                AND $COLUMN_ID = ?
                """.trimIndent(),

                arrayOf(
                    userId.toString(),
                    movieId.toString()
                )
            )


        return rows > 0
    }


    // =========================================================
    // WATCHLIST GENRES
    // =========================================================

    fun getWatchlistGenres(): List<String> {

        val genres =
            mutableListOf<String>()

        val userId =
            getCurrentUserId()

        if (userId == -1L) {
            return genres
        }


        readableDatabase.rawQuery(
            """
            SELECT $COLUMN_GENRE
            FROM $TABLE_WATCHLIST
            WHERE $COLUMN_USER_ID = ?
            """.trimIndent(),

            arrayOf(
                userId.toString()
            )

        ).use { cursor ->

            while (cursor.moveToNext()) {

                val genre =
                    cursor.getString(0) ?: ""

                genres.addAll(

                    genre.split(
                        "•",
                        ","
                    )
                        .map {
                            it.trim()
                        }
                        .filter {
                            it.isNotEmpty()
                        }
                )
            }
        }


        return genres.distinct()
    }


    // =========================================================
    // WATCH HISTORY
    // =========================================================

    fun addToHistory(
        movie: Movie
    ) {

        val userId =
            getCurrentUserId()

        if (userId == -1L) {
            return
        }


        val values =
            ContentValues().apply {

                put(
                    COLUMN_USER_ID,
                    userId
                )

                put(
                    COLUMN_ID,
                    movie.id
                )

                put(
                    COLUMN_TITLE,
                    movie.title
                )

                put(
                    COLUMN_GENRE,
                    movie.genre
                )

                put(
                    COLUMN_RATING,
                    movie.rating
                )

                put(
                    COLUMN_DESCRIPTION,
                    movie.description
                )

                put(
                    COLUMN_IMAGE_URL,
                    movie.imageUrl
                )

                put(
                    COLUMN_VIEWED_AT,
                    System.currentTimeMillis()
                )
            }


        writableDatabase.insertWithOnConflict(

            TABLE_HISTORY,

            null,

            values,

            SQLiteDatabase.CONFLICT_REPLACE
        )
    }


    // =========================================================
    // GET HISTORY
    // =========================================================

    fun getHistory(): ArrayList<Movie> {

        val movies =
            ArrayList<Movie>()

        val userId =
            getCurrentUserId()

        if (userId == -1L) {
            return movies
        }


        readableDatabase.rawQuery(
            """
            SELECT *
            FROM $TABLE_HISTORY

            WHERE $COLUMN_USER_ID = ?

            ORDER BY $COLUMN_VIEWED_AT DESC
            """.trimIndent(),

            arrayOf(
                userId.toString()
            )

        ).use { cursor ->

            while (cursor.moveToNext()) {

                movies.add(

                    Movie(

                        id =
                            cursor.getInt(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_ID
                                )
                            ),

                        title =
                            cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_TITLE
                                )
                            ),

                        genre =
                            cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_GENRE
                                )
                            ),

                        rating =
                            cursor.getDouble(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_RATING
                                )
                            ),

                        description =
                            cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_DESCRIPTION
                                )
                            ),

                        imageUrl =
                            cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_IMAGE_URL
                                )
                            ) ?: ""
                    )
                )
            }
        }


        return movies
    }


    // =========================================================
    // CLEAR HISTORY
    // =========================================================

    fun clearHistory() {

        val userId =
            getCurrentUserId()

        if (userId == -1L) {
            return
        }


        writableDatabase.delete(

            TABLE_HISTORY,

            "$COLUMN_USER_ID = ?",

            arrayOf(
                userId.toString()
            )
        )
    }

    fun removeFromHistory(movieId: Long) {
        val userId = getCurrentUserId()
        if (userId == -1L) return
        writableDatabase.delete(
            TABLE_HISTORY,
            "$COLUMN_USER_ID = ? AND $COLUMN_ID = ?",
            arrayOf(userId.toString(), movieId.toString())
        )
    }


    // =========================================================
    // REGISTER USER
    // =========================================================

    fun registerUser(
        name: String,
        mobile: String,
        email: String,
        passwordHash: String
    ): Boolean {

        val values =
            ContentValues().apply {

                put(
                    "name",
                    name.trim()
                )

                put(
                    "mobile",
                    normalizeMobile(mobile)
                )

                put(
                    "email",
                    email.trim()
                )

                put(
                    "password_hash",
                    passwordHash
                )
            }


        val result =
            writableDatabase.insertWithOnConflict(

                TABLE_USERS,

                null,

                values,

                SQLiteDatabase.CONFLICT_IGNORE
            )


        return result != -1L
    }


    // =========================================================
    // LOGIN
    // =========================================================

    fun validateUser(
        identifier: String,
        passwordHash: String
    ): ContentValues? {

        val input =
            identifier.trim()

        val mobile =
            normalizeMobile(input)


        readableDatabase.query(

            TABLE_USERS,

            arrayOf(
                "id",
                "name",
                "email",
                "mobile"
            ),

            """
            (
                LOWER(email) = LOWER(?)
                OR mobile = ?
            )
            AND password_hash = ?
            """.trimIndent(),

            arrayOf(
                input,
                mobile,
                passwordHash
            ),

            null,
            null,
            null

        ).use { cursor ->

            if (cursor.moveToFirst()) {

                return ContentValues().apply {

                    put(
                        "id",
                        cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                "id"
                            )
                        )
                    )

                    put(
                        "name",
                        cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                "name"
                            )
                        )
                    )

                    put(
                        "email",
                        cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                "email"
                            )
                        )
                    )

                    put(
                        "mobile",
                        cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                "mobile"
                            )
                        )
                    )
                }
            }
        }


        return null
    }


    // =========================================================
    // USER EXISTS
    // =========================================================

    fun userExists(identifier: String): Boolean {
        val input = identifier.trim()
        val mobile = normalizeMobile(input)
        val cursor = readableDatabase.query(
            TABLE_USERS,
            arrayOf("id"),
            "LOWER(email) = LOWER(?) OR mobile = ?",
            arrayOf(input, mobile),
            null, null, null
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }


    // =========================================================
    // DELETE USER
    // =========================================================

    fun deleteUser(userId: Long): Boolean {
        val rows = writableDatabase.delete(TABLE_USERS, "id = ?", arrayOf(userId.toString()))
        return rows > 0
    }


    // =========================================================
    // RESET PASSWORD
    // =========================================================

    fun resetPassword(
        identifier: String,
        newPasswordHash: String
    ): Boolean {

        val input =
            identifier.trim()

        val mobile =
            normalizeMobile(input)


        val values =
            ContentValues().apply {

                put(
                    "password_hash",
                    newPasswordHash
                )
            }


        val rows =
            writableDatabase.update(

                TABLE_USERS,

                values,

                """
                LOWER(email) = LOWER(?)
                OR mobile = ?
                """.trimIndent(),

                arrayOf(
                    input,
                    mobile
                )
            )


        return rows > 0
    }


    // =========================================================
    // UPDATE PROFILE
    // =========================================================

    fun updateUserProfile(
        userId: Long,
        name: String,
        mobile: String,
        email: String
    ): Boolean {

        val values =
            ContentValues().apply {

                put(
                    "name",
                    name.trim()
                )

                put(
                    "mobile",
                    normalizeMobile(mobile)
                )

                put(
                    "email",
                    email.trim()
                )
            }


        return try {

            val rows =
                writableDatabase.update(

                    TABLE_USERS,

                    values,

                    "id = ?",

                    arrayOf(
                        userId.toString()
                    )
                )


            rows > 0 || userExists(userId)

        } catch (
            _: SQLiteConstraintException
        ) {

            false
        }
    }


    // =========================================================
    // USER EXISTS
    // =========================================================

    private fun userExists(
        userId: Long
    ): Boolean {

        readableDatabase.rawQuery(

            """
            SELECT id
            FROM $TABLE_USERS
            WHERE id = ?
            """.trimIndent(),

            arrayOf(
                userId.toString()
            )

        ).use { cursor ->

            return cursor.moveToFirst()
        }
    }


    // =========================================================
    // SAVE PROFILE PHOTO
    // =========================================================

    fun saveProfilePhoto(
        userId: Long,
        photo: ByteArray
    ): Boolean {

        val values =
            ContentValues().apply {

                put(
                    COLUMN_PROFILE_PHOTO,
                    photo
                )
            }


        return writableDatabase.update(

            TABLE_USERS,

            values,

            "id = ?",

            arrayOf(
                userId.toString()
            )

        ) > 0
    }


    // =========================================================
    // GET PROFILE PHOTO
    // =========================================================

    fun getProfilePhoto(
        userId: Long
    ): ByteArray? {

        readableDatabase.rawQuery(

            """
            SELECT $COLUMN_PROFILE_PHOTO
            FROM $TABLE_USERS
            WHERE id = ?
            """.trimIndent(),

            arrayOf(
                userId.toString()
            )

        ).use { cursor ->

            if (cursor.moveToFirst()) {

                val index =
                    cursor.getColumnIndexOrThrow(
                        COLUMN_PROFILE_PHOTO
                    )


                return if (
                    cursor.isNull(index)
                ) {

                    null

                } else {

                    cursor.getBlob(index)
                }
            }
        }


        return null
    }


    // =========================================================
    // ADD / UPDATE REVIEW
    // =========================================================

    fun addReview(
        movieId: Int,
        movieTitle: String,
        rating: Float,
        reviewText: String
    ): Boolean {

        val userId =
            getCurrentUserId()

        if (userId == -1L) {
            return false
        }


        if (movieId <= 0) {
            return false
        }


        if (rating < 1f || rating > 5f) {
            return false
        }


        if (reviewText.trim().isEmpty()) {
            return false
        }


        val values =
            ContentValues().apply {

                put(
                    COLUMN_USER_ID,
                    userId
                )

                put(
                    COLUMN_MOVIE_ID,
                    movieId
                )

                put(
                    COLUMN_TITLE,
                    movieTitle
                )

                put(
                    COLUMN_REVIEW_RATING,
                    rating
                )

                put(
                    COLUMN_REVIEW_TEXT,
                    reviewText.trim()
                )

                put(
                    COLUMN_REVIEW_DATE,
                    System.currentTimeMillis()
                )
            }


        val result =
            writableDatabase.insertWithOnConflict(

                TABLE_REVIEWS,

                null,

                values,

                SQLiteDatabase.CONFLICT_REPLACE
            )


        return result != -1L
    }


    // =========================================================
    // GET CURRENT USER REVIEW
    // =========================================================

    fun getMyReview(
        movieId: Int
    ): Review? {

        val userId =
            getCurrentUserId()

        if (userId == -1L) {
            return null
        }


        readableDatabase.rawQuery(

            """
            SELECT *
            FROM $TABLE_REVIEWS

            WHERE $COLUMN_USER_ID = ?

            AND $COLUMN_MOVIE_ID = ?

            LIMIT 1
            """.trimIndent(),

            arrayOf(
                userId.toString(),
                movieId.toString()
            )

        ).use { cursor ->

            if (cursor.moveToFirst()) {

                return Review(

                    id =
                        cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                COLUMN_ID
                            )
                        ),

                    userId =
                        cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                COLUMN_USER_ID
                            )
                        ),

                    movieId =
                        cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                COLUMN_MOVIE_ID
                            )
                        ),

                    movieTitle =
                        cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                COLUMN_TITLE
                            )
                        ),

                    rating =
                        cursor.getFloat(
                            cursor.getColumnIndexOrThrow(
                                COLUMN_REVIEW_RATING
                            )
                        ),

                    reviewText =
                        cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                COLUMN_REVIEW_TEXT
                            )
                        ),

                    reviewDate =
                        cursor.getLong(
                            cursor.getColumnIndexOrThrow(
                                COLUMN_REVIEW_DATE
                            )
                        )
                )
            }
        }


        return null
    }


    // =========================================================
    // GET ALL MOVIE REVIEWS
    // =========================================================

    fun getMovieReviews(
        movieId: Int
    ): ArrayList<Review> {

        val reviews =
            ArrayList<Review>()


        readableDatabase.rawQuery(

            """
            SELECT
                r.*,
                u.name AS reviewer_name

            FROM $TABLE_REVIEWS r

            LEFT JOIN $TABLE_USERS u

            ON r.$COLUMN_USER_ID = u.id

            WHERE r.$COLUMN_MOVIE_ID = ?

            ORDER BY r.$COLUMN_REVIEW_DATE DESC
            """.trimIndent(),

            arrayOf(
                movieId.toString()
            )

        ).use { cursor ->

            while (cursor.moveToNext()) {

                val reviewerNameIndex =
                    cursor.getColumnIndex(
                        "reviewer_name"
                    )


                val reviewerName =
                    if (
                        reviewerNameIndex >= 0 &&
                        !cursor.isNull(
                            reviewerNameIndex
                        )
                    ) {

                        cursor.getString(
                            reviewerNameIndex
                        )

                    } else {

                        "Movie User"
                    }


                reviews.add(

                    Review(

                        id =
                            cursor.getLong(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_ID
                                )
                            ),

                        userId =
                            cursor.getLong(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_USER_ID
                                )
                            ),

                        movieId =
                            cursor.getInt(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_MOVIE_ID
                                )
                            ),

                        movieTitle =
                            cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_TITLE
                                )
                            ),

                        rating =
                            cursor.getFloat(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_REVIEW_RATING
                                )
                            ),

                        reviewText =
                            cursor.getString(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_REVIEW_TEXT
                                )
                            ),

                        reviewDate =
                            cursor.getLong(
                                cursor.getColumnIndexOrThrow(
                                    COLUMN_REVIEW_DATE
                                )
                            ),

                        reviewerName =
                            reviewerName
                    )
                )
            }
        }


        return reviews
    }


    // =========================================================
    // DELETE MY REVIEW
    // =========================================================

    fun deleteMyReview(
        movieId: Int
    ): Boolean {

        val userId =
            getCurrentUserId()

        if (userId == -1L) {
            return false
        }


        val rows =
            writableDatabase.delete(

                TABLE_REVIEWS,

                """
                $COLUMN_USER_ID = ?

                AND $COLUMN_MOVIE_ID = ?
                """.trimIndent(),

                arrayOf(
                    userId.toString(),
                    movieId.toString()
                )
            )


        return rows > 0
    }


    // =========================================================
    // GET MOVIE REVIEW COUNT
    // =========================================================

    fun getReviewCount(
        movieId: Int
    ): Int {

        readableDatabase.rawQuery(

            """
            SELECT COUNT(*)
            FROM $TABLE_REVIEWS

            WHERE $COLUMN_MOVIE_ID = ?
            """.trimIndent(),

            arrayOf(
                movieId.toString()
            )

        ).use { cursor ->

            if (cursor.moveToFirst()) {

                return cursor.getInt(0)
            }
        }


        return 0
    }


    // =========================================================
    // GET MOVIE AVERAGE REVIEW RATING
    // =========================================================

    fun getAverageReviewRating(
        movieId: Int
    ): Double {

        readableDatabase.rawQuery(

            """
            SELECT AVG($COLUMN_REVIEW_RATING)

            FROM $TABLE_REVIEWS

            WHERE $COLUMN_MOVIE_ID = ?
            """.trimIndent(),

            arrayOf(
                movieId.toString()
            )

        ).use { cursor ->

            if (cursor.moveToFirst()) {

                if (!cursor.isNull(0)) {

                    return cursor.getDouble(0)
                }
            }
        }


        return 0.0
    }


    // =========================================================
    // NORMALIZE MOBILE
    // =========================================================

    private fun normalizeMobile(
        value: String
    ): String {

        val digits =
            value.filter {
                it.isDigit()
            }


        return if (
            digits.length == 12 &&
            digits.startsWith("91")
        ) {

            digits.substring(2)

        } else {

            digits
        }
    }

    // =========================================================
    // NOTIFICATIONS TABLE & METHODS
    // =========================================================

    private fun createNotificationsTable(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS Notifications (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                user_id INTEGER,
                title TEXT,
                message TEXT,
                type TEXT,
                movie_id INTEGER,
                poster_url TEXT,
                backdrop_url TEXT,
                rating REAL,
                year TEXT,
                duration TEXT,
                genre TEXT,
                is_read INTEGER DEFAULT 0,
                created_at TEXT
            )
            """.trimIndent()
        )
        try { db.execSQL("ALTER TABLE Notifications ADD COLUMN poster_url TEXT") } catch (_: Exception) {}
        try { db.execSQL("ALTER TABLE Notifications ADD COLUMN backdrop_url TEXT") } catch (_: Exception) {}
        try { db.execSQL("ALTER TABLE Notifications ADD COLUMN rating REAL") } catch (_: Exception) {}
        try { db.execSQL("ALTER TABLE Notifications ADD COLUMN year TEXT") } catch (_: Exception) {}
        try { db.execSQL("ALTER TABLE Notifications ADD COLUMN duration TEXT") } catch (_: Exception) {}
        try { db.execSQL("ALTER TABLE Notifications ADD COLUMN genre TEXT") } catch (_: Exception) {}
    }

    fun insertNotification(
        userId: Long,
        title: String,
        message: String,
        type: String,
        movieId: Long,
        createdAt: String,
        posterUrl: String = "",
        backdropUrl: String = "",
        rating: Double = 8.0,
        year: String = "2024",
        duration: String = "2h 15m",
        genre: String = "Movie"
    ) {
        val db = writableDatabase
        createNotificationsTable(db)
        val values = ContentValues().apply {
            put("user_id", userId)
            put("title", title)
            put("message", message)
            put("type", type)
            put("movie_id", movieId)
            put("poster_url", posterUrl)
            put("backdrop_url", backdropUrl)
            put("rating", rating)
            put("year", year)
            put("duration", duration)
            put("genre", genre)
            put("is_read", 0)
            put("created_at", createdAt)
        }
        db.insert("Notifications", null, values)
    }

    fun getUnreadNotificationCount(userId: Long): Int {
        val db = writableDatabase
        createNotificationsTable(db)
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM Notifications WHERE user_id = ? AND is_read = 0",
            arrayOf(userId.toString())
        )
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    fun markNotificationRead(notificationId: Long, isRead: Boolean) {
        val db = writableDatabase
        createNotificationsTable(db)
        val values = ContentValues().apply {
            put("is_read", if (isRead) 1 else 0)
        }
        db.update("Notifications", values, "id = ?", arrayOf(notificationId.toString()))
    }

    fun deleteNotification(notificationId: Long) {
        val db = writableDatabase
        createNotificationsTable(db)
        db.delete("Notifications", "id = ?", arrayOf(notificationId.toString()))
    }

    fun getUserReviewsCount(userId: Long): Int {
        try {
            readableDatabase.rawQuery(
                """
                SELECT COUNT(*)
                FROM $TABLE_REVIEWS
                WHERE user_id = ?
                """.trimIndent(),
                arrayOf(userId.toString())
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    return cursor.getInt(0)
                }
            }
        } catch (_: Exception) {}
        return 0
    }

    fun getNotifications(userId: Long): ArrayList<NotificationItem> {
        val list = ArrayList<NotificationItem>()
        val db = writableDatabase
        createNotificationsTable(db)
        try {
            val cursor = db.rawQuery(
                "SELECT id, title, message, type, movie_id, is_read, created_at, poster_url, backdrop_url, rating, year, duration, genre FROM Notifications WHERE user_id = ? ORDER BY id DESC",
                arrayOf(userId.toString())
            )
            while (cursor.moveToNext()) {
                val id = cursor.getInt(0)
                val title = cursor.getString(1) ?: ""
                val message = cursor.getString(2) ?: ""
                val type = cursor.getString(3) ?: "recommendation"
                val movieId = cursor.getInt(4)
                val isRead = cursor.getInt(5) == 1
                val createdAt = cursor.getString(6) ?: "Just now"

                val posterUrl = try { cursor.getString(7) ?: "" } catch (_: Exception) { "" }
                val backdropUrl = try { cursor.getString(8) ?: "" } catch (_: Exception) { "" }
                val rating = try { cursor.getDouble(9) } catch (_: Exception) { 8.0 }
                val year = try { cursor.getString(10) ?: "2024" } catch (_: Exception) { "2024" }
                val duration = try { cursor.getString(11) ?: "2h 15m" } catch (_: Exception) { "2h 15m" }
                val genre = try { cursor.getString(12) ?: "Movie" } catch (_: Exception) { "Movie" }

                val category = when (type.lowercase()) {
                    "trending", "recommendation" -> "Recommendations"
                    "update", "watchlist" -> "Updates"
                    else -> "Offers"
                }
                val badgeSymbol = when (type.lowercase()) {
                    "trending" -> ""
                    "recommendation" -> ""
                    "watchlist" -> ""
                    else -> ""
                }

                list.add(
                    NotificationItem(
                        id = id,
                        typeName = title,
                        category = category,
                        badgeSymbol = badgeSymbol,
                        description = message,
                        fullDetails = message,
                        timestamp = createdAt,
                        posterUrl = posterUrl,
                        backdropUrl = backdropUrl,
                        movieRating = if (rating > 0) rating else 8.0,
                        movieYear = year,
                        movieDuration = duration,
                        movieGenre = genre,
                        isRead = isRead,
                        movieId = movieId
                    )
                )
            }
            cursor.close()
        } catch (_: Exception) {}
        return list
    }

    // =========================================================
    // SEARCH HISTORY & PREFERENCES METHODS (V9)
    // =========================================================

    fun addSearchQuery(userId: Long, query: String) {
        if (query.isBlank()) return
        try {
            val db = writableDatabase
            db.delete(TABLE_SEARCH_HISTORY, "$COLUMN_USER_ID = ? AND search_query = ?", arrayOf(userId.toString(), query.trim()))
            val values = ContentValues().apply {
                put(COLUMN_USER_ID, userId)
                put("search_query", query.trim())
                put("searched_at", System.currentTimeMillis())
            }
            db.insert(TABLE_SEARCH_HISTORY, null, values)
        } catch (_: Exception) {}
    }

    fun getSearchHistory(userId: Long, limit: Int = 10): List<String> {
        val list = mutableListOf<String>()
        try {
            readableDatabase.rawQuery(
                "SELECT search_query FROM $TABLE_SEARCH_HISTORY WHERE $COLUMN_USER_ID = ? ORDER BY searched_at DESC LIMIT ?",
                arrayOf(userId.toString(), limit.toString())
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    list.add(cursor.getString(0))
                }
            }
        } catch (_: Exception) {}
        return list
    }

    fun clearSearchHistory(userId: Long) {
        try {
            writableDatabase.delete(TABLE_SEARCH_HISTORY, "$COLUMN_USER_ID = ?", arrayOf(userId.toString()))
        } catch (_: Exception) {}
    }

    fun saveUserPreferences(userId: Long, favoriteGenres: String, favoriteActors: String, contentLanguages: String) {
        try {
            val values = ContentValues().apply {
                put("favorite_genres", favoriteGenres)
                put("favorite_actors", favoriteActors)
                put("content_languages", contentLanguages)
            }
            writableDatabase.update(TABLE_USERS, values, "$COLUMN_ID = ?", arrayOf(userId.toString()))
        } catch (_: Exception) {}
    }

    fun getUserPreferences(userId: Long): Triple<String, String, String> {
        var genres = "Action, Sci-Fi, Drama"
        var actors = "Tom Cruise, Shah Rukh Khan"
        var languages = "en, hi"
        try {
            readableDatabase.rawQuery(
                "SELECT favorite_genres, favorite_actors, content_languages FROM $TABLE_USERS WHERE $COLUMN_ID = ?",
                arrayOf(userId.toString())
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    genres = cursor.getString(0) ?: genres
                    actors = cursor.getString(1) ?: actors
                    languages = cursor.getString(2) ?: languages
                }
            }
        } catch (_: Exception) {}
        return Triple(genres, actors, languages)
    }

    fun getWatchStats(userId: Long): WatchStats {
        var totalWatched = 0
        var totalMinutes = 0
        var totalRating = 0.0
        var ratingCount = 0
        val genreCounts = mutableMapOf<String, Int>()

        try {
            readableDatabase.rawQuery(
                "SELECT genre, rating, user_rating, runtime_mins FROM $TABLE_HISTORY WHERE $COLUMN_USER_ID = ?",
                arrayOf(userId.toString())
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    totalWatched++
                    val genre = cursor.getString(0) ?: ""
                    val tmdbRating = cursor.getDouble(1)
                    val userRating = if (!cursor.isNull(2)) cursor.getDouble(2) else 0.0
                    val runtime = if (!cursor.isNull(3)) cursor.getInt(3) else 120

                    totalMinutes += if (runtime > 0) runtime else 120

                    val effectiveRating = if (userRating > 0) userRating else tmdbRating
                    if (effectiveRating > 0) {
                        totalRating += effectiveRating
                        ratingCount++
                    }

                    genre.split(",").forEach { g ->
                        val clean = g.trim()
                        if (clean.isNotEmpty()) {
                            genreCounts[clean] = (genreCounts[clean] ?: 0) + 1
                        }
                    }
                }
            }
        } catch (_: Exception) {}

        val avgRating = if (ratingCount > 0) String.format("%.1f", totalRating / ratingCount).toDoubleOrNull() ?: 0.0 else 0.0
        val topGenre = genreCounts.maxByOrNull { it.value }?.key ?: "Action"
        val totalHours = totalMinutes / 60

        return WatchStats(
            totalWatched = totalWatched,
            totalHours = totalHours,
            averageUserRating = avgRating,
            topGenre = topGenre
        )
    }

    fun updateUserMovieNoteAndRating(userId: Long, movieId: Int, rating: Double, notes: String) {
        try {
            val values = ContentValues().apply {
                put("user_rating", rating)
                put("user_notes", notes)
            }
            writableDatabase.update(TABLE_HISTORY, values, "$COLUMN_USER_ID = ? AND $COLUMN_ID = ?", arrayOf(userId.toString(), movieId.toString()))
            writableDatabase.update(TABLE_WATCHLIST, values, "$COLUMN_USER_ID = ? AND $COLUMN_ID = ?", arrayOf(userId.toString(), movieId.toString()))
        } catch (_: Exception) {}
    }

    fun getNotificationPreferences(userId: Long): Map<String, Boolean> {
        val map = mutableMapOf("reminders" to true, "daily_recs" to true, "watchlist_updates" to true)
        try {
            readableDatabase.rawQuery(
                "SELECT reminders, daily_recs, watchlist_updates FROM $TABLE_NOTIFICATION_PREFS WHERE $COLUMN_USER_ID = ?",
                arrayOf(userId.toString())
            ).use { cursor ->
                if (cursor.moveToFirst()) {
                    map["reminders"] = cursor.getInt(0) == 1
                    map["daily_recs"] = cursor.getInt(1) == 1
                    map["watchlist_updates"] = cursor.getInt(2) == 1
                }
            }
        } catch (_: Exception) {}
        return map
    }

    fun saveNotificationPreferences(userId: Long, reminders: Boolean, dailyRecs: Boolean, watchlistUpdates: Boolean) {
        try {
            val values = ContentValues().apply {
                put(COLUMN_USER_ID, userId)
                put("reminders", if (reminders) 1 else 0)
                put("daily_recs", if (dailyRecs) 1 else 0)
                put("watchlist_updates", if (watchlistUpdates) 1 else 0)
            }
            writableDatabase.insertWithOnConflict(
                TABLE_NOTIFICATION_PREFS,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE
            )
        } catch (_: Exception) {}
    }
}

data class WatchStats(
    val totalWatched: Int = 0,
    val totalHours: Int = 0,
    val averageUserRating: Double = 0.0,
    val topGenre: String = "Action"
)