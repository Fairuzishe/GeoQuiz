package com.example.geoquiz

import androidx.lifecycle.ViewModel

class GameViewModel : ViewModel() {
    var gameMode: GameMode = GameMode.FLAG
    var difficulty: Difficulty = Difficulty.MEDIUM
    var selectedRegion: String = "Все"

    var score = 0
    var streak = 0
    var correctAnswers = 0
    var wrongAnswers = 0
    var timeElapsed = 0
    var questionsAnswered = 0
    var totalQuestions = 10

    var sessionCorrect = 0
    var sessionRegion = "Все"
    var sessionDifficulty = Difficulty.MEDIUM

    fun resetForNewGame(mode: GameMode, diff: Difficulty, region: String) {
        gameMode = mode
        difficulty = diff
        selectedRegion = region
        score = 0; streak = 0; correctAnswers = 0; wrongAnswers = 0
        timeElapsed = 0; questionsAnswered = 0; sessionCorrect = 0
        sessionRegion = region
        sessionDifficulty = diff
        totalQuestions = if (mode == GameMode.TIME_ATTACK) 999 else 10
    }
}