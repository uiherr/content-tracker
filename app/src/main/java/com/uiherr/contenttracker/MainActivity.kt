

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

        layout.addView(titleInput)
        layout.addView(genreInput)
        layout.addView(yearInput)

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
                    status = "planned"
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

        val contentList = databaseHelper.getAllContent()

        val titles = mutableListOf<String>()

        while (contentList.moveToNext()) {
            val title = contentList.getString(
                contentList.getColumnIndexOrThrow("title")
            )
            val genre = contentList.getString(
                contentList.getColumnIndexOrThrow("genre")
            )
            val year = contentList.getInt(
                contentList.getColumnIndexOrThrow("release_year")
            )

            titles.add("$title\n$genre • $year")
        }

        contentList.close()

        val adapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            titles
        )

        listContent.adapter = adapter
        txtEmpty.visibility = if (titles.isEmpty()) {
            android.view.View.VISIBLE
        } else {
            android.view.View.GONE
        }
    }
}


