package com.littlecall.dialer.ui

import kotlin.random.Random

data class MathChallenge(
    val left: Int,
    val right: Int,
) {
    val questionText: String get() = "$left + $right = ?"
    val expectedAnswer: Int get() = left + right

    fun isCorrect(input: String): Boolean {
        val parsed = input.trim().toIntOrNull() ?: return false
        return parsed == expectedAnswer
    }

    companion object {
        fun generate(random: Random = Random.Default): MathChallenge =
            MathChallenge(
                left = random.nextInt(3, 13),
                right = random.nextInt(3, 13),
            )
    }
}
