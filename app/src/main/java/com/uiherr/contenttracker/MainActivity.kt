

package com.uiherr.contenttracker

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var databaseHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        databaseHelper = DatabaseHelper(this)
        loadContent()

        val btnAddContent = findViewById<Button>(R.id.btnAddContent)

        btnAddContent.setOnClickListener {
            showAddDialog()
        }
    }

    private fun showAddDialog() {
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
        }

        val titleInput = EditText(this).apply {
            hint = "Название фильма или сериала"
        }

        val genreInput = EditText(this).apply {
            hint = "Жанр"
        }

        val yearInput = EditText(this).apply {
            hint = "Год выпуска"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        val statusSpinner = android.widget.Spinner(this)

        val statusOptions = listOf(
            "Хочу посмотреть",
            "Смотрю",
            "Просмотрено"
        )

        val statusAdapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            statusOptions
        )

        statusAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        statusSpinner.adapter = statusAdapter

        layout.addView(titleInput)
        layout.addView(genreInput)
        layout.addView(yearInput)
        layout.addView(statusSpinner)

        AlertDialog.Builder(this)
            .setTitle("Добавить контент")
            .setView(layout)
            .setPositiveButton("Сохранить") { _, _ ->
                val title = titleInput.text.toString().trim()
                val genre = genreInput.text.toString().trim()
                val year = yearInput.text.toString().toIntOrNull() ?: 0

                if (title.isEmpty()) {
                    Toast.makeText(
                        this,
                        "Введите название",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val result = databaseHelper.addContent(
                    title = title,
                    type = "movie",
                    genre = genre,
                    year = year,
                    description = "",
                    rating = 0f,
                    status = when (statusSpinner.selectedItemPosition) {
                        0 -> "planned"
                        1 -> "watching"
                        2 -> "watched"
                        else -> "planned"
                    }
                )

                if (result != -1L) {
                    Toast.makeText(

                        this,
                        "Фильм добавлен!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this,
                        "Ошибка сохранения",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
        loadContent()
    }

    private fun loadContent() {
        val listContent = findViewById<android.widget.ListView>(R.id.listContent)
        val txtEmpty = findViewById<android.widget.TextView>(R.id.txtEmpty)

        val cursor = databaseHelper.getAllContent()

        val titles = mutableListOf<String>()
        val genres = mutableListOf<String>()
        val years = mutableListOf<Int>()
        val statuses = mutableListOf<String>()
        val ids = mutableListOf<Int>()

        while (cursor.moveToNext()) {
            ids.add(cursor.getInt(cursor.getColumnIndexOrThrow("id")))
            titles.add(cursor.getString(cursor.getColumnIndexOrThrow("title")))
            genres.add(cursor.getString(cursor.getColumnIndexOrThrow("genre")))
            years.add(cursor.getInt(cursor.getColumnIndexOrThrow("release_year")))
            statuses.add(cursor.getString(cursor.getColumnIndexOrThrow("status")))
        }

        cursor.close()

        val adapter = ContentAdapter(
            this,
            titles,
            genres,
            years,
            statuses
        )

        listContent.adapter = adapter

        listContent.setOnItemClickListener { _, _, position, _ ->
            showContentOptions(ids[position])
        }

        txtEmpty.visibility = if (titles.isEmpty()) {
            android.view.View.VISIBLE
        } else {
            android.view.View.GONE
        }
    }

    private fun showContentOptions(contentId: Int) {
        val options = arrayOf("Редактировать", "Удалить")

        AlertDialog.Builder(this)
            .setTitle("Действия с записью")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> editContent(contentId)
                    1 -> deleteContent(contentId)
                }
            }
            .show()
    }
    private fun deleteContent(contentId: Int) {
        AlertDialog.Builder(this)
            .setTitle("Удалить запись?")
            .setMessage("Вы действительно хотите удалить этот фильм?")
            .setPositiveButton("Удалить") { _, _ ->
                databaseHelper.deleteContent(contentId.toLong())
                loadContent()

                Toast.makeText(
                    this,
                    "Фильм удалён",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
    private fun editContent(contentId: Int) {
        val cursor = databaseHelper.getAllContent()

        var title = ""
        var genre = ""
        var year = 0
        var status = "planned"

        while (cursor.moveToNext()) {
            if (cursor.getLong(cursor.getColumnIndexOrThrow("id")) == contentId.toLong()) {
                title = cursor.getString(cursor.getColumnIndexOrThrow("title"))
                genre = cursor.getString(cursor.getColumnIndexOrThrow("genre"))
                year = cursor.getInt(cursor.getColumnIndexOrThrow("release_year"))
                status = cursor.getString(cursor.getColumnIndexOrThrow("status"))
                break
            }
        }
        cursor.close()

        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(40, 20, 40, 20)
        }

        val titleInput = android.widget.EditText(this).apply {
            setText(title)
            hint = "Название"
        }

        val genreInput = android.widget.EditText(this).apply {
            setText(genre)
            hint = "Жанр"
        }

        val yearInput = android.widget.EditText(this).apply {
            setText(if (year == 0) "" else year.toString())
            hint = "Год выпуска"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        val statusSpinner = android.widget.Spinner(this)

        val statusOptions = listOf(
            "Хочу посмотреть",
            "Смотрю",
            "Просмотрено"
        )

        val statusAdapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            statusOptions
        )

        statusAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        statusSpinner.adapter = statusAdapter

        statusSpinner.setSelection(
            when (status) {
                "planned" -> 0
                "watching" -> 1
                "watched" -> 2
                else -> 0
            }
        )

        layout.addView(titleInput)
        layout.addView(genreInput)
        layout.addView(yearInput)
        layout.addView(statusSpinner)

        AlertDialog.Builder(this)
            .setTitle("Редактировать фильм")
            .setView(layout)
            .setPositiveButton("Сохранить") { _, _ ->
                val newTitle = titleInput.text.toString().trim()
                val newGenre = genreInput.text.toString().trim()
                val newYear = yearInput.text.toString().toIntOrNull() ?: 0

                if (newTitle.isNotEmpty()) {
                    databaseHelper.updateContent(
                        id = contentId.toLong(),
                        title = newTitle,
                        type = "movie",
                        genre = newGenre,
                        year = newYear,
                        description = "",
                        rating = 0f,
                        status = when (statusSpinner.selectedItemPosition) {
                            0 -> "planned"
                            1 -> "watching"
                            2 -> "watched"
                            else -> "planned"
                        }
                    )

                    loadContent()

                    Toast.makeText(
                        this,
                        "Изменения сохранены",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(this, "Введите название", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}


