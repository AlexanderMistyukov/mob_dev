package org.example.project.model

/**
 * Распределение оценок варианта 9: среднее арифметическое и частоты оценок 1–5.
 * Метод describe() оставлен частью модели для демонстрации влияния R8 на отражение.
 */
data class GradeDistribution(
    val average: Double?,
    val counts: Map<Int, Int>,
) {
    fun describe(): String =
        "average=${average ?: "—"}; " + counts.toSortedMap().entries.joinToString { (grade, count) ->
            "$grade:$count"
        }

    companion object {
        fun from(items: Iterable<GradeItem>): GradeDistribution {
            val grades = items.map { it.grade }
            return GradeDistribution(
                average = grades.takeIf { it.isNotEmpty() }?.average(),
                counts = (1..5).associateWith { grade -> grades.count { it == grade } },
            )
        }
    }
}
