package org.example.project.component

import com.arkivanov.decompose.ComponentContext
import org.example.project.model.GradeItem

interface DetailsComponent {
    val item: GradeItem?
    val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks
    fun onCommentChange(comment: String)
    fun goBack()
}

class DetailsComponentImpl(
    private val id: Int,
    private val items: MutableList<GradeItem>,
    private val onBack: () -> Unit,
    override val commonDropDownMenuCallbacks: CommonDropDownMenuCallbacks,
    componentContext: ComponentContext
) : DetailsComponent, ComponentContext by componentContext {

    private val position: Int get() = items.indexOfFirst { it.id == id }

    override val item: GradeItem? get() = items.getOrNull(position)

    override fun onCommentChange(comment: String) {
        val index = position
        if (index >= 0) {
            items[index] = items[index].copy(comment = comment)
        }
    }

    override fun goBack() = onBack()
}
