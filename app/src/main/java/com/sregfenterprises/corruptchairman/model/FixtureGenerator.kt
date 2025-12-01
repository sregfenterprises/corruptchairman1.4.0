package com.sregfenterprises.corruptchairman.model

import kotlin.random.Random

object FixtureGenerator {

    /**
     * Generate a round-robin league fixture list for a list of clubs.
     * Each club plays every other club once at home and once away.
     * Only clubs in the same league should be passed in.
     */
    fun generateLeagueFixtures(
        clubs: List<Club>,
        startDate: String, // e.g., "2025-12-01"
        matchDays: List<String> // list of dates for each matchday (weekends)
    ): MutableList<Match> {
        val fixtures = mutableListOf<Match>()
        if (clubs.size < 2) return fixtures  // No fixtures if less than 2 clubs

        var dayIndex = 0

        // Round-robin: each club plays every other club twice (home & away)
        for (i in clubs.indices) {
            for (j in clubs.indices) {
                if (i != j) {
                    val matchDate = matchDays.getOrElse(dayIndex) { startDate }
                    fixtures.add(
                        Match(
                            homeClubName = clubs[i].name,
                            awayClubName = clubs[j].name,
                            league = clubs[i].league,
                            date = matchDate,
                            competitionType = CompetitionType.LEAGUE,
                            homeGoals = 0,
                            awayGoals = 0,
                            played = false
                        )
                    )

                    // Move to next matchday (loop if necessary)
                    dayIndex = (dayIndex + 1) % matchDays.size
                }
            }
        }

        // Shuffle fixtures to avoid predictable patterns
        return fixtures.shuffled(Random(System.currentTimeMillis())).toMutableList()
    }

    /**
     * Simulate match results for a list of matches
     * Returns a MutableList<Match> to match expectations
     */
    fun simulateMatches(fixtures: List<Match>, maxGoals: Int = 5): MutableList<Match> {
        return fixtures.map { match ->
            if (!match.played) {
                match.apply {
                    homeGoals = Random.nextInt(0, maxGoals + 1)
                    awayGoals = Random.nextInt(0, maxGoals + 1)
                    played = true
                }
            } else match
        }.toMutableList()
    }
}
