package com.example.geoquiz

object StatsCalculator {
    val allRegions = listOf("Европа", "Азия", "Америка", "Африка", "Океан")

    fun updateProfile(
        profile: UserProfile,
        newRecord: Int,
        addGame: Boolean,
        newStreak: Int,
        sessionRegion: String,
        sessionDifficulty: Difficulty,
        sessionCorrect: Int,
        questionsAnswered: Int
    ): UserProfile {
        val regionsToUpdate =
            if (sessionRegion == "Все") allRegions else listOf(sessionRegion)

        val newRegionStats = profile.regionStats.toMutableMap()
        val newRegionTotal = profile.regionTotal.toMutableMap()

        for (r in regionsToUpdate) {
            newRegionStats[r] = (newRegionStats[r] ?: 0) + sessionCorrect
            newRegionTotal[r] = (newRegionTotal[r] ?: 0) + questionsAnswered
        }

        val diffKey = sessionDifficulty.name
        val newDiffStats = profile.difficultyStats.toMutableMap()
        val newDiffTotal = profile.difficultyTotal.toMutableMap()
        newDiffStats[diffKey] = (newDiffStats[diffKey] ?: 0) + sessionCorrect
        newDiffTotal[diffKey] = (newDiffTotal[diffKey] ?: 0) + questionsAnswered

        return profile.copy(
            record = maxOf(newRecord, profile.record),
            totalGames = if (addGame) profile.totalGames + 1 else profile.totalGames,
            streak = maxOf(newStreak, profile.streak),
            regionStats = newRegionStats,
            regionTotal = newRegionTotal,
            difficultyStats = newDiffStats,
            difficultyTotal = newDiffTotal
        )
    }

    fun accuracy(correct: Int, total: Int): Int =
        if (total <= 0) 0 else (correct * 100) / total
}