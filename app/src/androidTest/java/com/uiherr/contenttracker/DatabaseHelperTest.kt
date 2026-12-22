
package com.uiherr.contenttracker

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseHelperTest {

    @Test
    fun addAndReadAndDeleteContent() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val databaseHelper = DatabaseHelper(context)

        val testTitle = "JUnit test ${System.currentTimeMillis()}"
        var testId: Long? = null

        try {
            // Добавляем тестовую запись
            databaseHelper.addContent(
                title = testTitle,
                type = "movie",
                genre = "Драма",
                year = 2024,
                description = "Тестовая запись",
                rating = 8f,
                status = "planned"
            )

            // Проверяем, что запись появилась в базе
            val cursor = databaseHelper.getAllContent()

            while (cursor.moveToNext()) {
                val title = cursor.getString(
                    cursor.getColumnIndexOrThrow("title")
                )

                if (title == testTitle) {
                    testId = cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")
                    )
                    break
                }
            }

            cursor.close()

            assertTrue(
                "Запись не найдена в базе данных",
                testId != null
            )

        } finally {
            // Удаляем тестовую запись
            testId?.let {
                databaseHelper.deleteContent(it)
            }

            databaseHelper.close()
        }
    }

    @Test
    fun updateContentChangesSavedData() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val databaseHelper = DatabaseHelper(context)

        val originalTitle = "Original ${System.currentTimeMillis()}"
        val updatedTitle = "Updated ${System.currentTimeMillis()}"
        var testId: Long? = null

        try {
            databaseHelper.addContent(
                title = originalTitle,
                type = "movie",
                genre = "Драма",
                year = 2024,
                description = "Тест",
                rating = 5f,
                status = "planned"
            )

            val cursor = databaseHelper.getAllContent()

            while (cursor.moveToNext()) {
                if (cursor.getString(
                        cursor.getColumnIndexOrThrow("title")
                    ) == originalTitle) {
                    testId = cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")
                    )
                    break
                }
            }

            cursor.close()

            assertTrue("Запись не найдена", testId != null)

            databaseHelper.updateContent(
                id = testId!!,
                title = updatedTitle,
                type = "series",
                genre = "Комедия",
                year = 2025,
                description = "Изменённая запись",
                rating = 9f,
                status = "watched"
            )

            val updatedCursor = databaseHelper.getAllContent()
            var foundUpdated = false

            while (updatedCursor.moveToNext()) {
                if (updatedCursor.getString(
                        updatedCursor.getColumnIndexOrThrow("title")
                    ) == updatedTitle) {
                    foundUpdated = true
                    break
                }
            }

            updatedCursor.close()

            assertTrue("Изменения не сохранились", foundUpdated)

        } finally {
            testId?.let {
                databaseHelper.deleteContent(it)
            }
            databaseHelper.close()
        }
    }

    @Test
    fun deleteContentRemovesRecord() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val databaseHelper = DatabaseHelper(context)

        val testTitle = "Delete test ${System.currentTimeMillis()}"
        var testId: Long? = null

        try {
            // Создаём тестовую запись
            databaseHelper.addContent(
                title = testTitle,
                type = "movie",
                genre = "Драма",
                year = 2024,
                description = "Тест удаления",
                rating = 7f,
                status = "planned"
            )

            // Находим ID записи
            val cursor = databaseHelper.getAllContent()

            while (cursor.moveToNext()) {
                if (cursor.getString(
                        cursor.getColumnIndexOrThrow("title")
                    ) == testTitle) {
                    testId = cursor.getLong(
                        cursor.getColumnIndexOrThrow("id")
                    )
                    break
                }
            }

            cursor.close()

            assertTrue("Запись не найдена", testId != null)

            // Удаляем запись
            databaseHelper.deleteContent(testId!!)

            // Проверяем, что записи больше нет
            val checkCursor = databaseHelper.getAllContent()
            var recordExists = false

            while (checkCursor.moveToNext()) {
                if (checkCursor.getString(
                        checkCursor.getColumnIndexOrThrow("title")
                    ) == testTitle) {
                    recordExists = true
                    break
                }
            }

            checkCursor.close()

            assertTrue(
                "Запись не была удалена",
                !recordExists
            )

        } finally {
            testId?.let {
                databaseHelper.deleteContent(it)
            }

            databaseHelper.close()
        }
    }


}
