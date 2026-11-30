// Лаб. работа 5
// Вариант 9
package org.example.project.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.arkivanov.decompose.ComponentContext
import org.example.project.model.GradeItem
import org.example.project.model.GradeDistribution

interface HomeComponent {
    val items: List<GradeItem>
    val inputText: String
    val inputComment: String
    val inputError: Boolean
    val pendingRemovalItem: GradeItem?
    val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks

    // Распределение оценок: среднее арифметическое и счётчики для значений 1..5.
    val distribution: GradeDistribution

    // среднее арифметическое без округления; null - оценок нет.
    // Способ округления - настройка, экран читает её из LocalPreferences
    val average: Double?

    // количество каждой оценки: ключи 1..5
    val gradeCounts: Map<Int, Int>

    fun onInputTextChange(text: String)
    fun onInputCommentChange(text: String)
    fun onAddItem()
    fun onDeleteRequest(item: GradeItem)

    // возвращает позицию и удалённый элемент, чтобы снекбар мог вернуть его на место
    fun onDeleteConfirm(): Pair<Int, GradeItem>?
    fun onDeleteDismiss()
    fun onRestoreItem(index: Int, item: GradeItem)
    fun openDetails(id: Int)
}

class HomeComponentImpl(
    private val itemsList: MutableList<GradeItem>,
    private val onOpenDetails: (Int) -> Unit,
    private val onAddGrade: (grade: Int, comment: String) -> Unit,
    override val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks,
    componentContext: ComponentContext
) : HomeComponent, ComponentContext by componentContext {

    override val items: List<GradeItem> get() = itemsList

    override var inputText by mutableStateOf("")
        private set
    override var inputComment by mutableStateOf("")
        private set
    override var inputError by mutableStateOf(false)
        private set
    override var pendingRemovalItem by mutableStateOf<GradeItem?>(null)
        private set

    override val distribution: GradeDistribution
        get() = GradeDistribution.from(itemsList)

    override val average: Double?
        get() = distribution.average

    override val gradeCounts: Map<Int, Int>
        get() = distribution.counts

    override fun onInputTextChange(text: String) {
        inputText = text
        inputError = false
    }

    override fun onInputCommentChange(text: String) {
        inputComment = text
    }

    override fun onAddItem() {
        val grade = inputText.trim().toIntOrNull()
        if (grade != null && grade in 1..5) {
            onAddGrade(grade, inputComment.trim())
            inputText = ""
            inputComment = ""
        } else {
            inputError = true
        }
    }

    override fun onDeleteRequest(item: GradeItem) {
        pendingRemovalItem = item
    }

    override fun onDeleteConfirm(): Pair<Int, GradeItem>? {
        val item = pendingRemovalItem ?: return null
        pendingRemovalItem = null
        val index = itemsList.indexOfFirst { it.id == item.id }
        if (index < 0) return null
        return index to itemsList.removeAt(index)
    }

    override fun onDeleteDismiss() {
        pendingRemovalItem = null
    }

    override fun onRestoreItem(index: Int, item: GradeItem) {
        itemsList.add(index.coerceIn(0, itemsList.size), item)
    }

    override fun openDetails(id: Int) = onOpenDetails(id)
}
