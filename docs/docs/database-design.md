# Проектирование базы данных Content Tracker

## 1. Общие сведения

Для хранения информации в приложении Content Tracker планируется использовать SQLite — встроенную систему управления базами данных.

База данных предназначена для хранения информации о фильмах и сериалах, пользовательских оценок и статусов просмотра.

## 2. Структура базы данных

Для хранения информации будет использоваться основная таблица `content`.

### Таблица content

| Поле | Тип данных | Описание |
|---|---|---|
| id | INTEGER PRIMARY KEY AUTOINCREMENT | Уникальный идентификатор записи |
| title | TEXT NOT NULL | Название фильма или сериала |
| content_type | TEXT NOT NULL | Тип контента: movie или series |
| genre | TEXT | Жанр |
| release_year | INTEGER | Год выпуска |
| description | TEXT | Описание контента |
| rating | REAL | Личная оценка пользователя от 1 до 10 |
| status | TEXT NOT NULL | Статус просмотра |
| created_at | TEXT | Дата создания записи |

## 3. Возможные значения полей

**Поле content_type:**
- movie — фильм;
- series — сериал.

**Поле status:**
- planned — хочу посмотреть;
- watching — смотрю;
- watched — просмотрено.

В интерфейсе приложения значения будут отображаться на русском языке.

## 4. SQL-структура таблицы

```sql
CREATE TABLE content (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    content_type TEXT NOT NULL
        CHECK (content_type IN ('movie', 'series')),
    genre TEXT,
    release_year INTEGER,
    description TEXT,
    rating REAL
        CHECK (rating IS NULL OR rating BETWEEN 1 AND 10),
    status TEXT NOT NULL
        CHECK (status IN ('planned', 'watching', 'watched')),
    created_at TEXT DEFAULT CURRENT_TIMESTAMP
);
```

## 5. Основные операции с базой данных

В приложении будут реализованы следующие операции:

1. Добавление новой записи — INSERT.
2. Получение списка контента — SELECT.
3. Поиск по названию — SELECT с условием LIKE.
4. Фильтрация по жанру — SELECT с условием WHERE.
5. Изменение информации — UPDATE.
6. Удаление записи — DELETE.
7. Получение статистики — SELECT с использованием COUNT.

## 6. Индексы

Для ускорения поиска и фильтрации планируется создать индексы:

- индекс по полю title;
- индекс по полю genre;
- индекс по полю status.

Необходимость и эффективность индексов будут проверены в ходе оптимизации приложения.

## 7. Вывод

Разработанная структура базы данных позволяет хранить информацию о фильмах и сериалах, выполнять основные операции управления записями, осуществлять поиск и фильтрацию, а также формировать статистику просмотра.
