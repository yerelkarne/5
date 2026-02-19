package com.leosoft.kendinekoc.data

data class LessonStats(
    val lessonName: String,
    val total: Int,
    val correct: Int,
    val wrong: Int,
    val blank: Int
) {
    val net: Double
        get() = correct - (wrong / 4.0)
}
