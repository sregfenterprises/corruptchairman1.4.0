package com.sregfenterprises.corruptchairman.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.sregfenterprises.corruptchairman.model.Club
import com.sregfenterprises.corruptchairman.model.Match

@Database(
    entities = [Club::class, Match::class], // <-- include Match entity
    version = 2, // bump version since we added a new table
    exportSchema = false
)
abstract class ClubDatabase : RoomDatabase() {

    abstract fun clubDao(): ClubDao

    companion object {
        @Volatile
        private var INSTANCE: ClubDatabase? = null

        fun getDatabase(context: Context): ClubDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ClubDatabase::class.java,
                    "club_database"
                )
                    .fallbackToDestructiveMigration() // clears old data on version change
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
