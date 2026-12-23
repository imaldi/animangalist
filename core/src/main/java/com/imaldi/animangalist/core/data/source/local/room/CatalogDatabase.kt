package com.imaldi.animangalist.core.data.source.local.room

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.imaldi.animangalist.core.data.source.local.entity.CatalogCategoryEntity
import com.imaldi.animangalist.core.data.source.local.entity.CatalogEntity

@Database(
    entities = [CatalogEntity::class, CatalogCategoryEntity::class],
    version = 2,
    exportSchema = false
)
abstract class CatalogDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `catalog_new` (
                        `id` TEXT NOT NULL,
                        `mal_id` INTEGER NOT NULL,
                        `media_type` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `title_japanese` TEXT NOT NULL,
                        `image_url` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `score` REAL NOT NULL,
                        `rank` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `episodes_or_chapters` INTEGER NOT NULL,
                        `volumes` INTEGER NOT NULL,
                        `synopsis` TEXT NOT NULL,
                        `genres` TEXT NOT NULL,
                        `creators` TEXT NOT NULL,
                        `is_favorite` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT OR REPLACE INTO `catalog_new` (
                        `id`, `mal_id`, `media_type`, `title`, `title_japanese`, `image_url`,
                        `type`, `score`, `rank`, `status`, `episodes_or_chapters`, `volumes`,
                        `synopsis`, `genres`, `creators`, `is_favorite`
                    )
                    SELECT
                        `id`, `mal_id`, `media_type`, `title`, `title_japanese`, `image_url`,
                        `type`, `score`, `rank`, `status`, `episodes_or_chapters`, `volumes`,
                        `synopsis`, `genres`, `creators`, `is_favorite`
                    FROM `catalog`
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE `catalog`")
                db.execSQL("ALTER TABLE `catalog_new` RENAME TO `catalog`")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `catalog_category` (
                        `catalog_id` TEXT NOT NULL,
                        `media_type` TEXT NOT NULL,
                        `filter_tag` TEXT NOT NULL,
                        `position` INTEGER NOT NULL,
                        PRIMARY KEY(`catalog_id`, `media_type`, `filter_tag`),
                        FOREIGN KEY(`catalog_id`) REFERENCES `catalog`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS `index_catalog_category_media_type_filter_tag_position`
                    ON `catalog_category` (`media_type`, `filter_tag`, `position`)
                    """.trimIndent()
                )
            }
        }
    }
}
