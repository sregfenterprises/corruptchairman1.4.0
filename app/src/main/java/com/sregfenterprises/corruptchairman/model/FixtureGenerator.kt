package com.sregfenterprises.corruptchairman.model

import java.time.LocalDate
import kotlin.random.Random

object FixtureGenerator {

    /**
     * Generate a round-robin league fixture list for a list of clubs.
     * Each club plays every other club twice (home & away).
     * Matches occur on weekends (Sat/Sun), starting from firstMatchWeekend.
     */
    fun generateLeagueFixtures(
        clubs: List<Club>,
        firstMatchWeekend: LocalDate = LocalDate.of(2025, 9, 6) // 6 Sep 2025
    ): MutableList<Match> {

        val fixtures = mutableListOf<Match>()
        if (clubs.size < 2) return fixtures

        var weekNumber = 1

        // Round-robin: each club plays every other club twice (home & away)
        for (i in clubs.indices) {
            for (j in clubs.indices) {
                if (i != j) {
                    val matchDate = getWeekendDate(weekNumber, firstMatchWeekend)

                    fixtures.add(
                        Match(
                            homeClubName = clubs[i].name,
                            awayClubName = clubs[j].name,
                            league = clubs[i].league,
                            date = matchDate.toString(),
                            competitionType = CompetitionType.LEAGUE,
                            homeGoals = null,   // null = not played yet
                            awayGoals = null,
                            played = false,
                            week = weekNumber
                        )
                    )

                    weekNumber++
                }
            }
        }

        // Shuffle fixtures to avoid predictable patterns
        return fixtures.shuffled(Random(System.currentTimeMillis())).toMutableList()
    }

    /**
     * Helper: Get a weekend date for a given weekNumber
     * First match weekend = 6 Sep or 7 Sep
     * Following weeks = next weekend, Sat or Sun
     */
    private fun getWeekendDate(week: Int, firstWeekendSaturday: LocalDate): LocalDate {
        val thisWeeksSaturday = firstWeekendSaturday.plusWeeks((week - 1).toLong())
        val thisWeeksSunday = thisWeeksSaturday.plusDays(1)
        return listOf(thisWeeksSaturday, thisWeeksSunday).random()
    }

    /**
     * Simulate match results for a list of matches
     * Assigns random goals only if match not played
     */
    fun simulateMatches(fixtures: List<Match>, maxGoals: Int = 5): MutableList<Match> {
        return fixtures.map { match ->
            if (!match.played) {
                match.apply {
                     played = true
                }
            } else match
        }.toMutableList()
    }
}
