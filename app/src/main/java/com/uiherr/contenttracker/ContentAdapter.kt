
package com.uiherr.contenttracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView

class ContentAdapter(
    private val context: android.content.Context,
    private val titles: List<String>,
    private val types: List<String>,
    private val genres: List<String>,
    private val years: List<Int>,
    private val statuses: List<String>,
    private val ratings: List<Float>
) : ArrayAdapter<String>(context, 0, titles) {

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {

        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_content, parent, false)

        // Название и тип контента
        val txtTitle = view.findViewById<TextView>(R.id.txtTitle)

        txtTitle.text = "${titles[position]} (${
            if (types[position] == "series") "Сериал" else "Фильм"
        })"

        // Жанр и год выпуска
        view.findViewById<TextView>(R.id.txtGenreYear).text =
            "${genres[position]} • ${years[position]}"

        // Статус просмотра
        val statusView = view.findViewById<TextView>(R.id.txtStatus)

        statusView.text = getStatusLabel(statuses[position])
        statusView.setTextColor(getStatusColor(statuses[position]))

        // Оценка
        view.findViewById<TextView>(R.id.txtRating).text =
            "★ ${ratings[position].toInt()}/10"

        return view
    }

    // Получение названия статуса
    private fun getStatusLabel(status: String): String {
        return when (status) {
            "planned" -> "Хочу посмотреть"
            "watching" -> "Смотрю"
            "watched" -> "Просмотрено"
            else -> status
        }
    }

    // Получение цвета статуса
    private fun getStatusColor(status: String): Int {
        val color = when (status) {
            "planned" -> "#60A5FA"
            "watching" -> "#FBBF24"
            "watched" -> "#4ADE80"
            else -> "#FFFFFF"
        }

        return android.graphics.Color.parseColor(color)
    }
}
