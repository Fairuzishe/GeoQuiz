package com.example.geoquiz

import org.junit.Assert.assertEquals
import org.junit.Test

class U_StatsCalculatorTest {

    private fun baseProfile() = UserProfile(
        nickname = "Test",
        record = 100,
        totalGames = 2,
        streak = 3,
        regionStats = mapOf("Европа" to 5),
        regionTotal = mapOf("Европа" to 10),
        difficultyStats = mapOf("MEDIUM" to 5),
        difficultyTotal = mapOf("MEDIUM" to 10)
    )

    @Test
    fun updateProfile_updatesRecordOnlyIfBetter() {
        val p = baseProfile()

        val better = StatsCalculator.updateProfile(
            p, 150, true, 2, "Европа", Difficulty.MEDIUM, 1, 1
        )
        assertEquals(150, better.record)

        val worse = StatsCalculator.updateProfile(
            p, 50, true, 2, "Европа", Difficulty.MEDIUM, 1, 1
        )
        assertEquals(100, worse.record)
    }

    @Test
    fun updateProfile_allRegionsUpdatesEveryRegion() {
        val p = baseProfile()

        val updated = StatsCalculator.updateProfile(
            p, 100, true, 3, "Все", Difficulty.MEDIUM, 4, 10
        )

        assertEquals(9, updated.regionStats["Европа"])
        assertEquals(4, updated.regionStats["Азия"])
        assertEquals(4, updated.regionStats["Америка"])
        assertEquals(4, updated.regionStats["Африка"])
        assertEquals(4, updated.regionStats["Океан"])

        assertEquals(20, updated.regionTotal["Европа"])
        assertEquals(10, updated.regionTotal["Азия"])
    }

    @Test
    fun updateProfile_specificRegionUpdatesOnlyThatRegion() {
        val p = baseProfile()

        val updated = StatsCalculator.updateProfile(
            p, 100, true, 3, "Азия", Difficulty.MEDIUM, 3, 8
        )

        assertEquals(5, updated.regionStats["Европа"])
        assertEquals(3, updated.regionStats["Азия"])
        assertEquals(8, updated.regionTotal["Азия"])
    }

    @Test
    fun updateProfile_addGameFalseDoesNotIncrementTotalGames() {
        val p = baseProfile()

        val updated = StatsCalculator.updateProfile(
            p, 100, false, 3, "Европа", Difficulty.MEDIUM, 1, 1
        )

        assertEquals(2, updated.totalGames)
    }

    @Test
    fun updateProfile_keepsMaxStreak() {
        val p = baseProfile()

        val lower = StatsCalculator.updateProfile(
            p, 100, true, 2, "Европа", Difficulty.MEDIUM, 1, 1
        )
        assertEquals(3, lower.streak)

        val higher = StatsCalculator.updateProfile(
            p, 100, true, 7, "Европа", Difficulty.MEDIUM, 1, 1
        )
        assertEquals(7, higher.streak)
    }

    @Test
    fun updateProfile_updatesDifficultyStats() {
        val p = baseProfile()

        val updated = StatsCalculator.updateProfile(
            p, 100, true, 3, "Европа", Difficulty.HARD, 3, 8
        )

        assertEquals(5, updated.difficultyStats["MEDIUM"])
        assertEquals(3, updated.difficultyStats["HARD"])
        assertEquals(8, updated.difficultyTotal["HARD"])
    }

    @Test
    fun accuracy_returnsZeroForEmpty() {
        assertEquals(0, StatsCalculator.accuracy(0, 0))
        assertEquals(0, StatsCalculator.accuracy(5, 0))
        assertEquals(70, StatsCalculator.accuracy(7, 10))
    }
}