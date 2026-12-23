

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

        fun dp(value: Int): Int =
            (value * resources.displayMetrics.density).toInt()

        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(dp(24), dp(12), dp(24), dp(12))
        }

        fun createInput(hintText: String, numeric: Boolean = false): EditText {
            return EditText(this).apply {
                hint = hintText
                setHintTextColor(android.graphics.Color.parseColor("#9999AA"))
                setTextColor(android.graphics.Color.WHITE)
                textSize = 15f
                setSingleLine(true)
                setPadding(dp(12), dp(10), dp(12), dp(10))
                backgroundTintList =
                    android.content.res.ColorStateList.valueOf(
                        android.graphics.Color.parseColor("#A78BFA")
                    )

                if (numeric) {
                    inputType = android.text.InputType.TYPE_CLASS_NUMBER
                }
            }
        }

        fun addSpacing() {
            layout.addView(android.view.View(this),
                android.widget.LinearLayout.LayoutParams(
                    1, dp(8)
                )
            )
        }

        fun createSpinner(options: List<String>): android.widget.Spinner {
            val spinner = android.widget.Spinner(this)

            val adapter = android.widget.ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                options
            )

            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spinner.adapter = adapter
            spinner.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#A78BFA")
                )

            return spinner
        }

        val titleInput = createInput("Название фильма или сериала")
        val typeSpinner = createSpinner(listOf("Фильм", "Сериал"))
        val genreInput = createInput("Жанр")
        val yearInput = createInput("Год выпуска", true)

        val ratingSpinner = createSpinner(
            (0..10).map {
                if (it == 0) "Без оценки" else "$it / 10"
            }
        )

        val statusSpinner = createSpinner(
            listOf(
                "Хочу посмотреть",
                "Смотрю",
                "Просмотрено"
            )
        )

        layout.addView(titleInput)
        addSpacing()
        layout.addView(typeSpinner)
        addSpacing()
        layout.addView(genreInput)
        addSpacing()
        layout.addView(yearInput)
        addSpacing()
        layout.addView(ratingSpinner)
        addSpacing()
        layout.addView(statusSpinner)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Добавить контент")
            .setView(layout)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton("Отмена", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setTextColor(android.graphics.Color.parseColor("#A78BFA"))

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setTextColor(android.graphics.Color.parseColor("#AAAAAA"))

            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener {

                    val title = titleInput.text.toString().trim()
                    val genre = genreInput.text.toString().trim()
                    val year = yearInput.text.toString().toIntOrNull() ?: 0

                    if (title.isBlank()) {
                        titleInput.error = "Введите название"
                        return@setOnClickListener
                    }

                    if (year < 0 || year > 2100) {
                        yearInput.error = "Введите корректный год"
                        return@setOnClickListener
                    }

                    try {
                        val result = databaseHelper.addContent(
                            title = title,
                            type = if (typeSpinner.selectedItemPosition == 0)
                                "movie" else "series",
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
                                "Контент успешно добавлен!",
                                Toast.LENGTH_SHORT
                            ).show()

                            dialog.dismiss()
                            loadContent()
                        } else {
                            Toast.makeText(
                                this,
                                "Ошибка сохранения",
                                Toast.LENGTH_SHORT
                            ).show()
                        }

                    } catch (e: Exception) {
                        Toast.makeText(
                            this,
                            "Ошибка: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
        }

        dialog.show()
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

        try {
            while (cursor.moveToNext()) {
                if (cursor.getInt(cursor.getColumnIndexOrThrow("id")) == contentId) {
                    title = cursor.getString(cursor.getColumnIndexOrThrow("title")) ?: ""
                    type = cursor.getString(cursor.getColumnIndexOrThrow("content_type")) ?: "movie"
                    genre = cursor.getString(cursor.getColumnIndexOrThrow("genre")) ?: ""
                    year = cursor.getInt(cursor.getColumnIndexOrThrow("release_year"))
                    description = cursor.getString(cursor.getColumnIndexOrThrow("description")) ?: ""
                    rating = cursor.getFloat(cursor.getColumnIndexOrThrow("rating"))
                    status = cursor.getString(cursor.getColumnIndexOrThrow("status")) ?: "planned"
                    break
                }
            }
        } finally {
            cursor.close()
        }

        fun dp(value: Int): Int =
            (value * resources.displayMetrics.density).toInt()

        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(dp(24), dp(12), dp(24), dp(12))
        }


        fun createInput(hintText: String, value: String, numeric: Boolean = false): EditText {
            return EditText(this).apply {
                hint = hintText
                setText(value)

                setHintTextColor(android.graphics.Color.parseColor("#9999AA"))
                setTextColor(android.graphics.Color.WHITE)

                textSize = 15f
                setSingleLine(true)

                setPadding(dp(12), dp(10), dp(12), dp(10))

                setBackgroundColor(
                    android.graphics.Color.parseColor("#252535")
                )

                background = android.graphics.drawable.GradientDrawable().apply {
                    setColor(android.graphics.Color.parseColor("#252535"))
                    cornerRadius = dp(10).toFloat()
                    setStroke(
                        dp(1),
                        android.graphics.Color.parseColor("#45405F")
                    )
                }

                if (numeric) {
                    inputType = android.text.InputType.TYPE_CLASS_NUMBER
                }
            }
        }


        fun addSpacing() {
            layout.addView(
                android.view.View(this),
                android.widget.LinearLayout.LayoutParams(
                    android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(8)
                )
            )
        }

        fun createSpinner(options: List<String>): android.widget.Spinner {
            val spinner = android.widget.Spinner(this)

            val adapter = android.widget.ArrayAdapter(
                this,
                android.R.layout.simple_spinner_item,
                options
            )

            adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
            )

            spinner.adapter = adapter
            spinner.backgroundTintList =
                android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#A78BFA")
                )

            return spinner
        }

        val titleInput = createInput("Название", title)
        val genreInput = createInput("Жанр", genre)
        val yearInput = createInput("Год выпуска", year.toString(), true)

        val typeSpinner = createSpinner(listOf("Фильм", "Сериал"))
        typeSpinner.setSelection(if (type == "series") 1 else 0)

        val ratingSpinner = createSpinner(
            (0..10).map {
                if (it == 0) "Без оценки" else "$it / 10"
            }
        )
        ratingSpinner.setSelection(rating.toInt().coerceIn(0, 10))

        val statusSpinner = createSpinner(
            listOf("Хочу посмотреть", "Смотрю", "Просмотрено")
        )
        statusSpinner.setSelection(
            when (status) {
                "watching" -> 1
                "watched" -> 2
                else -> 0
            }
        )

        layout.addView(titleInput)
        addSpacing()
        layout.addView(typeSpinner)
        addSpacing()
        layout.addView(genreInput)
        addSpacing()
        layout.addView(yearInput)
        addSpacing()
        layout.addView(ratingSpinner)
        addSpacing()
        layout.addView(statusSpinner)

        val dialog = AlertDialog.Builder(this)
            .setTitle("Редактировать запись")
            .setView(layout)
            .setPositiveButton("Сохранить", null)
            .setNegativeButton("Отмена", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(
                android.graphics.Color.parseColor("#A78BFA")
            )

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(
                android.graphics.Color.parseColor("#AAAAAA")
            )

            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val newTitle = titleInput.text.toString().trim()
                val newGenre = genreInput.text.toString().trim()
                val newYear = yearInput.text.toString().toIntOrNull() ?: 0

                if (newTitle.isBlank()) {
                    titleInput.error = "Введите название"
                    return@setOnClickListener
                }

                if (newYear < 0 || newYear > 2100) {
                    yearInput.error = "Введите корректный год"
                    return@setOnClickListener
                }

                val newStatus = when (statusSpinner.selectedItemPosition) {
                    1 -> "watching"
                    2 -> "watched"
                    else -> "planned"
                }

                try {
                    databaseHelper.updateContent(
                        id = contentId.toLong(),
                        title = newTitle,
                        type = if (typeSpinner.selectedItemPosition == 0) "movie" else "series",
                        genre = newGenre,
                        year = newYear,
                        description = description,
                        rating = ratingSpinner.selectedItemPosition.toFloat(),
                        status = newStatus
                    )

                    dialog.dismiss()
                    loadContent()

                    Toast.makeText(
                        this,
                        "Запись обновлена",
                        Toast.LENGTH_SHORT
                    ).show()

                } catch (e: Exception) {
                    Toast.makeText(
                        this,
                        "Ошибка обновления: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }

        dialog.show()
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


