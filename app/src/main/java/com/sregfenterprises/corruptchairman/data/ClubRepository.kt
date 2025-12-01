package com.sregfenterprises.corruptchairman.data

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Match
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class ClubRepository(
    private val dao: ClubDao,
    private val context: Context
) {

    private val TAG = "ClubRepository"

    // ---------------------------
    // INITIAL CLUB SETUP
    // ---------------------------

    suspend fun initializeDataIfNeeded() {
        val continentsCount = dao.getContinents().first().size
        if (continentsCount == 0) {
            Log.d(TAG, "Database empty. Loading clubs from JSON...")
            val clubs = loadClubsFromJson()
            dao.insertClubs(clubs)
            Log.d(TAG, "Inserted ${clubs.size} clubs into DB")
        }
    }

    private suspend fun loadClubsFromJson(): List<Club> = withContext(Dispatchers.IO) {
        val jsonString = context.assets.open("clubs.json")
            .bufferedReader()
            .use { it.readText() }
        val clubType = object : TypeToken<List<Club>>() {}.type
        Gson().fromJson(jsonString, clubType)
    }

    fun getContinents(): Flow<List<String>> =
        dao.getContinents().flowOn(Dispatchers.IO)

    fun getCountriesByContinent(continent: String): Flow<List<String>> =
        dao.getCountriesByContinent(continent).flowOn(Dispatchers.IO)

    fun getClubsByCountry(country: String): Flow<List<Club>> =
        dao.getClubsByCountry(country).flowOn(Dispatchers.IO)

    fun getAllClubs(): Flow<List<Club>> =
        dao.getAllClubs().flowOn(Dispatchers.IO)

    suspend fun assignLeagueToClubs(clubs: List<Club>, leagueName: String) {
        clubs.forEach { it.league = leagueName }
        dao.insertClubs(clubs)
    }

    fun getClubsByLeague(leagueName: String): Flow<List<Club>> =
        dao.getClubsByLeague(leagueName).flowOn(Dispatchers.IO)

    // ---------------------------
    // FIXTURE DATABASE OPERATIONS
    // ---------------------------

    /** Get all fixtures for a specific league */
    suspend fun getFixturesForLeague(leagueName: String): List<Match> =
        dao.getMatchesByLeague(leagueName)

    /** Insert fixtures into the database */
    suspend fun insertFixtures(fixtures: List<Match>) {
        dao.insertMatches(fixtures)
        Log.d(TAG, "Inserted ${fixtures.size} fixtures into database")
    }

    /** Update a specific match (e.g., after simulation) */
    suspend fun updateMatch(match: Match) {
        dao.updateMatch(match)
        Log.d(TAG, "Updated match ${match.homeClubName} vs ${match.awayClubName}")
    }
}
