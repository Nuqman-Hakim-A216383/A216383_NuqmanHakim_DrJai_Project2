package com.example.a216383_nuqmanhakim_drjai_project2.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [AduanEntity::class], version = 1, exportSchema = false)
abstract class AduanDatabase : RoomDatabase() {

    abstract fun aduanDao(): AduanDao

    companion object {
        @Volatile
        private var INSTANCE: AduanDatabase? = null

        fun getDatabase(context: Context): AduanDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AduanDatabase::class.java,
                    "aduan_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
