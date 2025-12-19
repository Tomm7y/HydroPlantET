package com.hydroplant.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.hydroplant.app.data.model.Cultivo

@Database(entities = [Cultivo::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun cultivoDao(): CultivoDao
}