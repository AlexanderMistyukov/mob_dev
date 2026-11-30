package org.example.project.model

import kotlinx.serialization.Serializable

@Serializable
data class GradeItem(
    val id: Int,
    val grade: Int,
    val comment: String = "",
    // Необязательная ссылка на миниатюру товара, из рейтинга которого создана оценка.
    // Значение по умолчанию сохраняет совместимость с ранее сохранённым StateKeeper.
    val imageUrl: String? = null,
)
