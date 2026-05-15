package com.mindmatrix.nallanudi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mindmatrix.nallanudi.data.local.entities.RecentSearchEntity
import com.mindmatrix.nallanudi.data.local.entities.SavedWordEntity
import com.mindmatrix.nallanudi.data.local.entities.TechnicalTermEntity
import com.mindmatrix.nallanudi.data.local.entities.UserPreferenceEntity

@Database(
    entities = [
        TechnicalTermEntity::class,
        SavedWordEntity::class,
        RecentSearchEntity::class,
        UserPreferenceEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class NallaNudiDatabase : RoomDatabase() {
    abstract fun dao(): NallaNudiDao
}
