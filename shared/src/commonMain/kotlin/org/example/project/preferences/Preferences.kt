package org.example.project.preferences

import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.okio.OkioSerializer
import androidx.datastore.core.okio.OkioStorage
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okio.BufferedSink
import okio.BufferedSource
import okio.FileSystem
import okio.Path.Companion.toPath // ВНИМАНИЕ! В FileKit есть такая же функция!
import kotlin.math.ceil
import kotlin.math.floor

// Способ округления среднего балла (настройка с тремя вариантами - диалог)
@Serializable
enum class AverageRounding {
    DOWN,     // вниз: 4.9 -> 4
    HALF_UP,  // математически: 4.49 -> 4, 4.5 -> 5
    UP;       // вверх: 4.1 -> 5

    fun round(value: Double): Int = when (this) {
        DOWN -> floor(value).toInt()
        HALF_UP -> floor(value + 0.5).toInt()
        UP -> ceil(value).toInt()
    }
}

// Одна настройка - одно свойство, каждое со значением по умолчанию
@Serializable
data class Preferences(
    // null - следовать теме системы, true - тёмная, false - светлая
    val useDarkTheme: Boolean? = null,
    // способ округления среднего (вниз, математически, вверх)
    val averageRounding: AverageRounding = AverageRounding.HALF_UP,
    // показ гистограммы оценок на главном экране (переключатель)
    val showHistogram: Boolean = true,
)

// Настройки доступны любому виджету через LocalPreferences.current
val LocalPreferences = compositionLocalOf { Preferences() }

// ignoreUnknownKeys - чтобы старый файл настроек читался после изменения класса
private val preferencesJson = Json { ignoreUnknownKeys = true }

// Формат файла на диске задаёт сериализатор DataStore
private class PreferencesSerializer : OkioSerializer<Preferences> {
    override val defaultValue: Preferences
        get() = Preferences() // значения по умолчанию

    override suspend fun readFrom(source: BufferedSource): Preferences =
        // весь файл читается как UTF-8 и декодируется объектом Json
        preferencesJson.decodeFromString<Preferences>(source.readByteString().utf8())

    override suspend fun writeTo(t: Preferences, sink: BufferedSink) {
        sink.write(preferencesJson.encodeToString(t).encodeToByteArray())
    }
}

// Хранилище создаётся один раз на процесс; путь даёт FileKit
fun createDataStore(filename: String = "preferences.json"): DataStore<Preferences> =
    DataStoreFactory.create(
        OkioStorage(
            FileSystem.SYSTEM,
            PreferencesSerializer(),
            producePath = { (appDatabasesDirPath() + "/" + filename).toPath() },
        )
    )
