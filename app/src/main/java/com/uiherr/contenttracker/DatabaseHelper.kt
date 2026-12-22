
package com.uiherr.contenttracker

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "content_tracker.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_CONTENT = "content"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_TYPE = "content_type"
        const val COLUMN_GENRE = "genre"
        const val COLUMN_YEAR = "release_year"
        const val COLUMN_DESCRIPTION = "description"
        const val COLUMN_RATING = "rating"
        const val COLUMN_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_CONTENT (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_TYPE TEXT NOT NULL,
                $COLUMN_GENRE TEXT,
                $COLUMN_YEAR INTEGER,
                $COLUMN_DESCRIPTION TEXT,
                $COLUMN_RATING REAL DEFAULT 0,
                $COLUMN_STATUS TEXT NOT NULL DEFAULT 'planned'
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        // При изменении структуры базы здесь следует
        // добавлять миграции, сохраняя пользовательские данные.
        if (oldVersion < newVersion) {
            // Пока миграции не требуются.
        }
    }

    private fun createContentValues(
        title: String,
        type: String,
        genre: String,
        year: Int,
        description: String,
        rating: Float,
        status: String
    ): ContentValues {
        return ContentValues().apply {
            put(COLUMN_TITLE, title.trim())
            put(COLUMN_TYPE, type)
            put(COLUMN_GENRE, genre)
            put(COLUMN_YEAR, year)
            put(COLUMN_DESCRIPTION, description)
            put(COLUMN_RATING, rating.coerceIn(0f, 10f))
            put(COLUMN_STATUS, status)
        }
    }

    fun addContent(
        title: String,
        type: String,
        genre: String,
        year: Int,
        description: String,
        rating: Float,
        status: String
    ): Long {
        require(title.isNotBlank()) {
            "Название контента не может быть пустым"
        }

        require(type == "movie" || type == "series") {
            "Неизвестный тип контента"
        }

        require(status in listOf("planned", "watching", "watched")) {
            "Неизвестный статус просмотра"
        }

        val values = createContentValues(
            title, type, genre, year, description, rating, status
        )

        return writableDatabase.insertOrThrow(
            TABLE_CONTENT,
            null,
            values
        )
    }

    fun getAllContent(): Cursor {
        return readableDatabase.query(
            TABLE_CONTENT,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_TITLE ASC"
        )
    }

    fun updateContent(
        id: Long,
        title: String,
        type: String,
        genre: String,
        year: Int,
        description: String,
        rating: Float,
        status: String
    ): Int {
        require(title.isNotBlank()) {
            "Название контента не может быть пустым"
        }

        require(type == "movie" || type == "series") {
            "Неизвестный тип контента"
        }

        require(status in listOf("planned", "watching", "watched")) {
            "Неизвестный статус просмотра"
        }

        val values = createContentValues(
            title, type, genre, year, description, rating, status
        )

        return writableDatabase.update(
            TABLE_CONTENT,
            values,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun deleteContent(id: Long): Int {
        return writableDatabase.delete(
            TABLE_CONTENT,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
    }
}
