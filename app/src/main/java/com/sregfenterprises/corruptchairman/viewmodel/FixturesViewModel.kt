package com.sregfenterprises.corruptchairman.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sregfenterprises.corruptchairman.data.ClubRepository
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.FixtureGenerator
import com.sregfenterprises.corruptchairman.model.Match
import com.sregfenterprises.corruptchairman.model.CompetitionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

class FixturesViewModel(
    private val repository: ClubRepository
) : ViewModel() {

    private val _fixtures = MutableStateFlow<List<Match>>(emptyList())
    val fixtures: StateFlow<List<Match>> = _fixtures

    fun loadFixtures(myClub: Club) {
        viewModelScope.launch {
            // 1️⃣ Load existing fixtures for the league
            val existingFixtures = repository.getFixturesForLeague(myClub.league)

            if (existingFixtures.isNotEmpty()) {
                // Only show matches involving the user's club
                _fixtures.value = existingFixtures.filter { match ->
                    match.homeClubName == myClub.name || match.awayClubName == myClub.name
                }
                return@launch
            }

            // 2️⃣ Generate new fixtures
            val allClubs = repository.getAllClubs().first() // collect the Flow
            val leagueClubs = allClubs.filter { it.league == myClub.league }

            if (leagueClubs.size < 2) return@launch

            val matchDays = generateMatchDays(leagueClubs.size)

            // Generate fixtures using FixtureGenerator
            val generatedFixtures = FixtureGenerator.generateLeagueFixtures(
                clubs = leagueClubs,
                startDate = matchDays.first(),
                matchDays = matchDays
            ).map { fixture ->
                // Map to your Match model (no homeClub/awayClub objects needed)
                Match(
                    homeClubName = fixture.homeClubName,
                    awayClubName = fixture.awayClubName,
                    league = fixture.league,
                    date = fixture.date,
                    competitionType = CompetitionType.LEAGUE,
                    homeGoals = 0,
                    awayGoals = 0,
                    played = false
                )
            }

            // 3️⃣ Save generated fixtures to database
            repository.insertFixtures(generatedFixtures)

            // 4️⃣ Show only matches involving the user's club
            _fixtures.value = generatedFixtures.filter { match ->
                match.homeClubName == myClub.name || match.awayClubName == myClub.name
            }
        }
    }

    private fun generateMatchDays(numberOfClubs: Int): List<String> {
        val matchCount = (numberOfClubs - 1) * 2 // Home & away matches
        val start = LocalDate.parse("2025-12-01")
        return List(matchCount) { start.plusWeeks(it.toLong()).toString() }
    }
}
