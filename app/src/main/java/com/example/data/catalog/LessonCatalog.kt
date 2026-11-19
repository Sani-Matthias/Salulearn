package com.example.data.catalog

import com.example.model.Lesson
import com.example.model.Module

object LessonCatalog {
    val modules: List<Module> = listOf(
        LessonsPart1.module1,
        LessonsPart1.module2,
        LessonsPart1.module3,
        LessonsPart1.module4,
        LessonsPart1.module5,
        LessonsPart2.module6,
        LessonsPart2.module7,
        LessonsPart2.module8,
        LessonsPart2.module9,
        LessonsPart2.module10
    )

    val allLessons: List<Lesson> = modules.flatMap { it.lessons }

    val totalLessons: Int get() = allLessons.size

    fun getLessonById(id: String): Lesson? = allLessons.find { it.id == id }

    fun getModuleForLesson(lessonId: String): Module? =
        modules.find { m -> m.lessons.any { it.id == lessonId } }
}
