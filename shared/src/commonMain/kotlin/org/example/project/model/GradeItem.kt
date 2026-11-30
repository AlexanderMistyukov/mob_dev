package org.example.project.model

import kotlinx.serialization.Serializable

@Serializable
data class GradeItem(
    val id: Int,
    val grade: Int,
    val comment: String = ""
)