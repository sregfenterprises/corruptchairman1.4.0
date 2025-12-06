package com.sregfenterprises.corruptchairman

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.sregfenterprises.corruptchairman.data.ClubRepository
import com.sregfenterprises.corruptchairman.data.ClubDatabase
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.profile.UserProfileManager
import com.sregfenterprises.corruptchairman.ui.mainscreen.chairmanactivities.ChairmanProfileScreen
import com.sregfenterprises.corruptchairman.profile.CreateProfileScreen
import com.sregfenterprises.corruptchairman.ui.clubdetail.ClubDetailScreen
import com.sregfenterprises.corruptchairman.ui.home.HomeScreen
import com.sregfenterprises.corruptchairman.ui.mainscreen.MainScreen
import com.sregfenterprises.corruptchairman.ui.takeover.TakeoverTeamScreen
import com.sregfenterprises.corruptchairman.ui.theme.CorruptChairmanTheme
import com.sregfenterprises.corruptchairman.ui.welcome.WelcomeScreen
import com.sregfenterprises.corruptchairman.viewmodel.TakeoverViewModel
import com.sregfenterprises.corruptchairman.calendar.GameCalendarManager

class MainActivity : ComponentActivity() {

    // ✅ Pass Application to TakeoverViewModel
    private val takeoverViewModel: TakeoverViewModel by viewModels {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(TakeoverViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return TakeoverViewModel(application) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }

    // ✅ Lazily initialize GameCalendarManager with Application as Context
    private val gameCalendarManager by lazy { GameCalendarManager(application) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        UserProfileManager.init(application)

        // ✅ Pass Application context explicitly to ClubRepository
        val database = ClubDatabase.getDatabase(this)
        val repository = ClubRepository(
            dao = database.clubDao(),
            context = application
        )

        setContent {
            CorruptChairmanTheme {

                var currentScreen by remember { mutableStateOf("welcome") }
                var userHasProfile by remember { mutableStateOf(UserProfileManager.hasProfile()) }
                var selectedClub by remember { mutableStateOf<Club?>(null) }

                // Auto-skip to main screen if user already took over a club
                LaunchedEffect(Unit) {
                    val prefs = application.getSharedPreferences("game_data", MODE_PRIVATE)
                    if (prefs.getBoolean("hasTakenOverClub", false)) {
                        selectedClub = Club(
                            name = prefs.getString("clubName", "") ?: "",
                            league = prefs.getString("league", "") ?: "",
                            continent = prefs.getString("continent", "") ?: "",
                            country = prefs.getString("country", "") ?: "",
                            population = prefs.getInt("population", 0),
                            city = prefs.getString("city", "") ?: "",
                            kitColor = prefs.getString("kitColor", "#FF0000") ?: "#FF0000"
                        )
                        currentScreen = "main"
                    }
                }

                when (currentScreen) {

                    "welcome" -> WelcomeScreen(
                        onContinue = {
                            currentScreen =
                                if (userHasProfile) "home" else "createProfile"
                        }
                    )

                    "createProfile" -> CreateProfileScreen(
                        clubRepository = repository,
                        onProfileCreated = {
                            userHasProfile = true
                            currentScreen = "home"
                        },
                        onBack = { currentScreen = "welcome" }
                    )

                    "home" -> HomeScreen(
                        onTakeoverTeamClicked = { currentScreen = "takeover" }
                    )

                    "takeover" -> TakeoverTeamScreen(
                        viewModel = takeoverViewModel,
                        onBack = { currentScreen = "home" },
                        onClubSelected = { club ->
                            selectedClub = club
                            currentScreen = "summary"
                        }
                    )

                    "summary" -> selectedClub?.let { club ->
                        ClubDetailScreen(
                            club = club,
                            showTakeoverButton = true,
                            onTakeoverConfirmed = {
                                currentScreen = "main"
                            }
                        )
                    }

                    "main" -> selectedClub?.let { club ->
                        MainScreen(
                            clubRepository = repository,
                            myClub = club,
                            calendar = gameCalendarManager
                        )
                    }

                    "chairmanProfile" -> ChairmanProfileScreen(
                        onBack = { currentScreen = "main" }
                    )
                }
            }
        }
    }
}
