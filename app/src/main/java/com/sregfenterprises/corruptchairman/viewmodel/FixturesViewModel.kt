package com.sregfenterprises.corruptchairman.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sregfenterprises.corruptchairman.data.ClubRepository
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.FixtureGenerator
import com.sregfenterprises.corruptchairman.model.Match
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class FixturesViewModel(
    private val repository: ClubRepository
) : ViewModel() {

    private val _fixtures = MutableStateFlow<List<Match>>(emptyList())
    val fixtures: StateFlow<List<Match>> = _fixtures

    /**
     * Load all fixtures for the league but only keep those for the user's club
     */
    fun loadFixtures(myClub: Club) {
        viewModelScope.launch {

            // Get all clubs from the repository
            val clubs = repository.getAllClubs().first()

            if (clubs.isNotEmpty()) {

                // Example matchdays
                val matchDays = listOf(
                    "2025-12-01", "2025-12-08", "2025-12-15",
                    "2025-12-22", "2025-12-29"
                )

                // Generate all league fixtures
                val generatedFixtures = FixtureGenerator.generateLeagueFixtures(
                    clubs = clubs,
                    startDate = "2025-12-01",
                    matchDays = matchDays
                )

                // Filter fixtures for only the user's club
                val myFixtures = generatedFixtures.filter { match ->
                    match.homeClub.name == myClub.name || match.awayClub.name == myClub.name
                }

                _fixtures.value = myFixtures
            }
        }
    }
}
