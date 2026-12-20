package com.restrusher.partypuzl.data.local.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Adds the optional third and fourth answers to custom quiz entries. Existing rows keep null in
 * both, and still play as two-option questions.
 */
val MIGRATION_14_15 = object : Migration(14, 15) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `custom_entries` ADD COLUMN `optionC` TEXT")
        db.execSQL("ALTER TABLE `custom_entries` ADD COLUMN `optionD` TEXT")
    }
}
