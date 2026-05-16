package com.example.weathersnap.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.weathersnap.data.local.dao.WeatherReportDao
import com.example.weathersnap.data.local.entity.WeatherReportEntity

@Database(
    entities = [WeatherReportEntity::class, com.example.weathersnap.data.local.entity.DraftReportEntity::class],
    version = 2,
    exportSchema = false
)
abstract class WeatherSnapDatabase : RoomDatabase() {
    abstract fun weatherReportDao(): WeatherReportDao
}
