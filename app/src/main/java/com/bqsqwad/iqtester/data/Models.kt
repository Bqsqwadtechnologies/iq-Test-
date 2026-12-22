package com.bqsqwad.iqtester.data

/**
 * A single question. [weights] holds the points each option is worth
 * (right/wrong questions use 1 for the correct option and 0 for the others,
 * scenario and statement questions use graded points).
 */
data class Question(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val weights: List<Int>,
    val category: String,
    val explanation: String? = null,
    /** Optional content shown for a few seconds before the question (memory tests). */
    val memorize: String? = null,
) {
    val maxPoints: Int get() = weights.maxOrNull() ?: 0
    val correctIndex: Int get() = weights.indexOf(maxPoints)
}

enum class ScoreKind { IQ, INDEX }

data class TestDef(
    val id: String,
    val title: String,
    val tagline: String,
    val description: String,
    val icon: String,
    val accent: Long,
    val accent2: Long,
    val minutes: Int,
    val questionsPerAttempt: Int,
    val kind: ScoreKind,
    val scoreLabel: String,
    val bank: List<Question>,
    val shuffleOptions: Boolean = true,
)

data class TestResult(
    val id: String,
    val testId: String,
    val timestamp: Long,
    val points: Int,
    val maxPoints: Int,
    val correct: Int,
    val total: Int,
    val seconds: Int,
    val categoryScores: Map<String, Float>,
    val unlocked: Boolean,
) {
    val ratio: Float get() = if (maxPoints == 0) 0f else points.toFloat() / maxPoints
}

data class Comment(
    val id: String,
    val author: String,
    val text: String,
    val rating: Int,
    val testId: String,
    val scoreText: String,
    val timestamp: Long,
    val mine: Boolean = false,
)
