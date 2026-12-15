package com.example.geoquiz

import org.junit.Assert.assertEquals
import org.junit.Test
object QuizRules {
    fun timePerQuestion(difficulty: Difficulty): Int = when (difficulty) {
        Difficulty.EASY -> 30
        Difficulty.MEDIUM -> 20
        Difficulty.HARD -> 10
    }

    fun timeForTimeAttack(difficulty: Difficulty): Int = when (difficulty) {
        Difficulty.EASY -> 90
        Difficulty.MEDIUM -> 60
        Difficulty.HARD -> 30
    }

    fun baseScore(difficulty: Difficulty): Int = when (difficulty) {
        Difficulty.EASY -> 10
        Difficulty.MEDIUM -> 20
        Difficulty.HARD -> 30
    }

    fun scoreForAnswer(difficulty: Difficulty, currentStreak: Int): Int {
        val streakBonus = (currentStreak / 3) * 5
        return baseScore(difficulty) + streakBonus
    }
}


class QuizRulesTest {

    @Test
    fun timePerQuestion_matchesDifficulty() {
        assertEquals(30, QuizRules.timePerQuestion(Difficulty.EASY))
        assertEquals(20, QuizRules.timePerQuestion(Difficulty.MEDIUM))
        assertEquals(10, QuizRules.timePerQuestion(Difficulty.HARD))
    }

    @Test
    fun timeForTimeAttack_matchesDifficulty() {
        assertEquals(90, QuizRules.timeForTimeAttack(Difficulty.EASY))
        assertEquals(60, QuizRules.timeForTimeAttack(Difficulty.MEDIUM))
        assertEquals(30, QuizRules.timeForTimeAttack(Difficulty.HARD))
    }

    @Test
    fun scoreIncreasesWithDifficultyAndStreak() {
        assertEquals(10, QuizRules.scoreForAnswer(Difficulty.EASY, 0))
        assertEquals(20, QuizRules.scoreForAnswer(Difficulty.MEDIUM, 0))
        assertEquals(30, QuizRules.scoreForAnswer(Difficulty.HARD, 0))
        assertEquals(25, QuizRules.scoreForAnswer(Difficulty.MEDIUM, 3))
        assertEquals(30, QuizRules.scoreForAnswer(Difficulty.MEDIUM, 6))
    }
}