package com.h9smartdrive.app

import android.app.Application
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.h9smartdrive.app.data.local.H9Database

class H9Application : Application() {
    val database: H9Database by lazy {
        Room.databaseBuilder(this, H9Database::class.java, "h9-smart-drive.db")
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    private companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE maintenance ADD COLUMN category TEXT NOT NULL DEFAULT 'OTHER'")
                database.execSQL("ALTER TABLE maintenance ADD COLUMN triggerMode TEXT NOT NULL DEFAULT 'FIRST'")
                database.execSQL("ALTER TABLE maintenance ADD COLUMN remindBeforeDays INTEGER DEFAULT 7")
                database.execSQL("ALTER TABLE maintenance ADD COLUMN remindBeforeKm INTEGER DEFAULT 500")
                database.execSQL("ALTER TABLE maintenance ADD COLUMN hideAfterDays INTEGER DEFAULT 30")
                database.execSQL("ALTER TABLE maintenance ADD COLUMN completedAt INTEGER")
                database.execSQL("ALTER TABLE maintenance ADD COLUMN notifiedAt INTEGER")
                database.execSQL("ALTER TABLE maintenance ADD COLUMN createdAt INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
