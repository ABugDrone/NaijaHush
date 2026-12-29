package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@Database(
    entities = [BlockRule::class, UnknownCallerLog::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun blockRuleDao(): BlockRuleDao
    abstract fun unknownCallerLogDao(): UnknownCallerLogDao

    companion object {
        private const val DATABASE_NAME = "naijahush_rules.db"

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `unknown_caller_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `revealedNumber` TEXT,
                        `displayName` TEXT,
                        `presentationLabel` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        private val seedScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context.applicationContext).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            lateinit var db: AppDatabase
            db = Room.databaseBuilder(context, AppDatabase::class.java, DATABASE_NAME)
                .addMigrations(MIGRATION_1_2)
                .addCallback(object : Callback() {
                    override fun onCreate(sqlDb: SupportSQLiteDatabase) {
                        super.onCreate(sqlDb)
                        seedScope.launch {
                            db.blockRuleDao().insertAllIgnore(DefaultRules.nigerianDefaults)
                        }
                    }

                    override fun onOpen(sqlDb: SupportSQLiteDatabase) {
                        super.onOpen(sqlDb)
                        // Guarantees default Nigerian rules always exist on clean launch
                        seedScope.launch {
                            if (db.blockRuleDao().getDefaultRulesDirect().isEmpty()) {
                                db.blockRuleDao().insertAllIgnore(DefaultRules.nigerianDefaults)
                            }
                        }
                    }
                })
                .build()
            return db
        }
    }
}
