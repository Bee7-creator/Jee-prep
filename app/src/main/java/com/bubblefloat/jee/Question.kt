package com.bubblefloat.jee

data class Question(
    val id: String,
    val subject: String,
    val chapter: String,
    val year: Int,
    val isOutOfSyllabus: Boolean = false,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val hint1Formula: String,
    val hint2FirstStep: String,
    val solutionStandard: String,
    val solutionShortcut: String,
)
