// file: com.sregfenterprises.corruptchairman.calendar/GameCalendarManager.kt
package com.sregfenterprises.corruptchairman.calendar

import android.content.Context
import java.time.LocalDate

class GameCalendarManager(private val context: Context) {

    private val prefs = context.getSharedPreferences("game_calendar", Context.MODE_PRIVATE)
    private val KEY_WEEK = "current_week"
    private val KEY_DATE = "current_date" // ISO-8601 string, e.g. "2025-09-06"

    /** Ensure season is initialised. Call once when starting a new season. */
    fun initializeIfNeeded(seasonStartDate: LocalDate = LocalDate.of(2025, 9, 6)) {
        if (!prefs.contains(KEY_WEEK)) {
            prefs.edit()
                .putInt(KEY_WEEK, 1)
                .putString(KEY_DATE, seasonStartDate.toString())
                .apply()
        }
    }

    fun getCurrentWeek(): Int = prefs.getInt(KEY_WEEK, 1)

    fun getCurrentDate(): LocalDate =
        prefs.getString(KEY_DATE, LocalDate.of(2025, 9, 6).toString())?.let {
            LocalDate.parse(it)
        } ?: LocalDate.of(2025, 9, 6)

    /** Advance player week by 1 and update date + persist. */
    fun advanceWeek() {
        val week = getCurrentWeek() + 1
        val newDate = getCurrentDate().plusWeeks(1)
        prefs.edit()
            .putInt(KEY_WEEK, week)
            .putString(KEY_DATE, newDate.toString())
            .apply()
    }

    fun resetSeason(startDate: LocalDate = LocalDate.of(2025, 9, 6)) {
        prefs.edit()
            .putInt(KEY_WEEK, 1)
            .putString(KEY_DATE, startDate.toString())
            .apply()
    }
}
