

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
        val searchInput = findViewById<android.widget.EditText>(R.id.etSearch)
        val genreSpinner = findViewById<android.widget.Spinner>(R.id.spinnerGenre)


        searchInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}



            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                loadContent(
                    s.toString(),
                    genreSpinner.selectedItem.toString()
                )
            }

            override fun afterTextChanged(s: android.text.Editable?) {}
        })


        val genreOptions = listOf(
            "Все жанры",
            "Фантастика",
            "Боевик",
            "Комедия",
            "Драма",
            "Ужасы",
            "Мелодрама",
            "Триллер",
            "Приключения",
            "Анимация"
        )

        val genreAdapter = object : android.widget.ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_item,
            genreOptions
        ) {
            override fun getView(
                position: Int,
                convertView: android.view.View?,
                parent: android.view.ViewGroup
            ): android.view.View {
                val view = super.getView(position, convertView, parent)
                (view as android.widget.TextView).setTextColor(
                    android.graphics.Color.WHITE
                )
                return view
            }
        }

        genreAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        genreSpinner.adapter = genreAdapter

        genreSpinner.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    loadContent(
                        searchInput.text.toString(),
                        genreSpinner.selectedItem.toString()
                    )
                }

                override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
            }

        genreAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item,
        )

        genreSpinner.adapter = genreAdapter

        (genreSpinner.selectedView as? android.widget.TextView)?.setTextColor(
            android.graphics.Color.WHITE
        )

        genreSpinner.setOnTouchListener { view, event ->
            if (event.action == android.view.MotionEvent.ACTION_UP) {
                (view as android.widget.Spinner).performClick()
            }
            false
        }


        genreAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        databaseHelper = DatabaseHelper(this)
        loadContent()

        val btnAddContent = findViewById<Button>(R.id.btnAddContent)

        btnAddContent.setOnClickListener {
            showAddDialog()
        }
        val btnStatistics = findViewById<Button>(R.id.btnStatistics)

        btnStatistics.setOnClickListener {
            showStatistics()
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
        // Выбор типа контента
        val typeSpinner = android.widget.Spinner(this)

        val typeOptions = listOf("Фильм", "Сериал")

        val typeAdapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            typeOptions
        )

        typeAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        typeSpinner.adapter = typeAdapter

        layout.addView(typeSpinner)

        val genreInput = EditText(this).apply {
            hint = "Жанр"
        }

        val yearInput = EditText(this).apply {
            hint = "Год выпуска"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }
        val ratingSpinner = android.widget.Spinner(this)

        val ratingOptions = (0..10).map {
            if (it == 0) "Без оценки" else "$it / 10"
        }

        val ratingAdapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            ratingOptions
        )

        ratingAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        ratingSpinner.adapter = ratingAdapter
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
        layout.addView(ratingSpinner)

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
                    type = if (typeSpinner.selectedItemPosition == 0) {
                        "movie"
                    } else {
                        "series"
                    },
                    genre = genre,
                    year = year,
                    description = "",
                    rating = ratingSpinner.selectedItemPosition.toFloat(),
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


    private fun loadContent(
        searchQuery: String = "",
        selectedGenre: String = "Все жанры"
    ) {
        val listContent = findViewById<android.widget.ListView>(R.id.listContent)
        val txtEmpty = findViewById<android.widget.TextView>(R.id.txtEmpty)
        val txtStatistics = findViewById<android.widget.TextView>(R.id.txtStatistics)

        val titles = mutableListOf<String>()
        val types = mutableListOf<String>()
        val genres = mutableListOf<String>()
        val years = mutableListOf<Int>()
        val statuses = mutableListOf<String>()
        val ids = mutableListOf<Int>()
        val ratings = mutableListOf<Float>()

        var totalCount = 0
        var plannedCount = 0
        var watchingCount = 0
        var watchedCount = 0

        val cursor = databaseHelper.getAllContent()

        try {
            val idIndex = cursor.getColumnIndexOrThrow("id")
            val titleIndex = cursor.getColumnIndexOrThrow("title")
            val typeIndex = cursor.getColumnIndexOrThrow("content_type")
            val genreIndex = cursor.getColumnIndexOrThrow("genre")
            val yearIndex = cursor.getColumnIndexOrThrow("release_year")
            val statusIndex = cursor.getColumnIndexOrThrow("status")
            val ratingIndex = cursor.getColumnIndexOrThrow("rating")

            while (cursor.moveToNext()) {
                val id = cursor.getInt(idIndex)
                val title = cursor.getString(titleIndex)
                val type = cursor.getString(typeIndex)
                val genre = cursor.getString(genreIndex)
                val year = cursor.getInt(yearIndex)
                val status = cursor.getString(statusIndex)
                val rating = cursor.getFloat(ratingIndex)

                totalCount++

                when (status) {
                    "planned" -> plannedCount++
                    "watching" -> watchingCount++
                    "watched" -> watchedCount++
                }

                val matchesSearch = title.contains(searchQuery, ignoreCase = true)
                val matchesGenre = selectedGenre == "Все жанры" ||
                        genre.equals(selectedGenre, ignoreCase = true)

                if (matchesSearch && matchesGenre) {
                    ids.add(id)
                    titles.add(title)
                    types.add(type)
                    genres.add(genre)
                    years.add(year)
                    statuses.add(status)
                    ratings.add(rating)
                }
            }
        } finally {
            cursor.close()
        }

        txtStatistics.text =
            "Всего: $totalCount | Хочу посмотреть: $plannedCount | " +
                    "Смотрю: $watchingCount | Просмотрено: $watchedCount"

        val adapter = ContentAdapter(
            this,
            titles,
            types,
            genres,
            years,
            statuses,
            ratings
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
        var title = ""
        var type = "movie"
        var genre = ""
        var year = 0
        var description = ""
        var rating = 0f
        var status = "planned"

        val cursor = databaseHelper.getAllContent()

        while (cursor.moveToNext()) {
            val currentId = cursor.getInt(
                cursor.getColumnIndexOrThrow("id")
            )

            if (currentId == contentId) {
                title = cursor.getString(
                    cursor.getColumnIndexOrThrow("title")
                ) ?: ""
                type = cursor.getString(
                    cursor.getColumnIndexOrThrow("content_type")
                ) ?: "movie"

                genre = cursor.getString(
                    cursor.getColumnIndexOrThrow("genre")
                ) ?: ""

                year = cursor.getInt(
                    cursor.getColumnIndexOrThrow("release_year")
                )

                description = cursor.getString(
                    cursor.getColumnIndexOrThrow("description")
                ) ?: ""

                rating = cursor.getFloat(
                    cursor.getColumnIndexOrThrow("rating")
                )

                status = cursor.getString(
                    cursor.getColumnIndexOrThrow("status")
                ) ?: "planned"

                break
            }
        }

        cursor.close()

        val layout = android.widget.LinearLayout(this)
        layout.orientation = android.widget.LinearLayout.VERTICAL
        layout.setPadding(40, 20, 40, 10)

        val titleInput = android.widget.EditText(this)
        titleInput.hint = "Название"
        titleInput.setText(title)
        layout.addView(titleInput)

        val genreInput = android.widget.EditText(this)
        genreInput.hint = "Жанр"
        genreInput.setText(genre)
        layout.addView(genreInput)

        val yearInput = android.widget.EditText(this)
        yearInput.hint = "Год выпуска"
        yearInput.inputType =
            android.text.InputType.TYPE_CLASS_NUMBER
        yearInput.setText(year.toString())
        layout.addView(yearInput)
        val typeSpinner = android.widget.Spinner(this)

        val typeOptions = listOf("Фильм", "Сериал")

        val typeAdapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            typeOptions
        )

        typeAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        typeSpinner.adapter = typeAdapter

        typeSpinner.setSelection(
            if (type == "series") 1 else 0
        )

        layout.addView(typeSpinner)

        val ratingSpinner = android.widget.Spinner(this)
        val ratingOptions = (0..10).map {
            if (it == 0) "Без оценки" else "$it / 10"
        }

        val ratingAdapter = android.widget.ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            ratingOptions
        )

        ratingAdapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        ratingSpinner.adapter = ratingAdapter
        ratingSpinner.setSelection(
            rating.toInt().coerceIn(0, 10)
        )
        layout.addView(ratingSpinner)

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
                "watching" -> 1
                "watched" -> 2
                else -> 0
            }
        )

        layout.addView(statusSpinner)

        AlertDialog.Builder(this)
            .setTitle("Редактировать запись")
            .setView(layout)
            .setPositiveButton("Сохранить") { _, _ ->
                val newTitle = titleInput.text.toString().trim()
                val newGenre = genreInput.text.toString().trim()
                val newYear = yearInput.text.toString().toIntOrNull() ?: 0

                if (newTitle.isNotEmpty()) {
                    val newStatus = when (statusSpinner.selectedItemPosition) {
                        1 -> "watching"
                        2 -> "watched"
                        else -> "planned"
                    }

                    databaseHelper.updateContent(
                        id = contentId.toLong(),
                        title = newTitle,
                        type = if (typeSpinner.selectedItemPosition == 0) {
                            "movie"
                        } else {
                            "series"
                        },
                        genre = newGenre,
                        year = newYear,
                        description = description,
                        rating = ratingSpinner.selectedItemPosition.toFloat(),
                        status = newStatus
                    )

                    loadContent()

                    Toast.makeText(
                        this,
                        "Запись обновлена",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }


    private fun showStatistics() {
        val cursor = databaseHelper.getAllContent()

        var total = 0
        var planned = 0
        var watching = 0
        var watched = 0

        try {
            while (cursor.moveToNext()) {
                total++

                when (
                    cursor.getString(
                        cursor.getColumnIndexOrThrow("status")
                    )
                ) {
                    "planned" -> planned++
                    "watching" -> watching++
                    "watched" -> watched++
                }
            }
        } finally {
            cursor.close()
        }

        // Расчёт процента выполняется в C-модуле
        val nativeBridge = NativeBridge()
        val percent = nativeBridge.calculateCompletion(watched, total)

        val message = """
        Всего записей: $total

        Хочу посмотреть: $planned

        Сейчас смотрю: $watching

        Просмотрено: $watched

        Прогресс просмотра: $percent%
    """.trimIndent()

        android.app.AlertDialog.Builder(this)
            .setTitle("Моя статистика")
            .setMessage(message)
            .setPositiveButton("Закрыть", null)
            .show()
    }

}


