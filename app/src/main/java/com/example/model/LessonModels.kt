package com.example.model

enum class TextSlideStyle {
    DEFAULT,
    INFO,
    WARNING
}

sealed interface LessonStep {
    data class Intro(
        val emoji: String,
        val title: String,
        val subtitle: String
    ) : LessonStep

    data class TextSlide(
        val emoji: String? = null,
        val title: String,
        val content: String,
        val style: TextSlideStyle = TextSlideStyle.DEFAULT
    ) : LessonStep

    data class MultipleChoice(
        val question: String,
        val options: List<String>,
        val correctIndex: Int,
        val explanation: String
    ) : LessonStep

    data class TrueFalse(
        val statement: String,
        val correct: Boolean,
        val explanation: String
    ) : LessonStep

    data class Ordering(
        val question: String,
        val items: List<String>,
        val correctOrder: List<Int>,
        val explanation: String
    ) : LessonStep

    data class Complete(
        val xpEarned: Int
    ) : LessonStep
}

data class Lesson(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val colorHex: Long,
    val xpReward: Int,
    val estimatedMin: Int,
    val steps: List<LessonStep>
)

data class Module(
    val id: String,
    val title: String,
    val description: String,
    val colorHex: Long,
    val colorDarkHex: Long,
    val emoji: String,
    val lessons: List<Lesson>
)
