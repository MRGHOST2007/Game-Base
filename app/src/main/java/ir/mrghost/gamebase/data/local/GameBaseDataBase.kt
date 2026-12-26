package ir.mrghost.gamebase.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import ir.mrghost.gamebase.data.local.cache.CachedGameDao
import ir.mrghost.gamebase.data.local.cache.CachedGameEntity
import ir.mrghost.gamebase.data.local.chat.ChatMessageDao
import ir.mrghost.gamebase.data.local.chat.ChatMessageEntity
import ir.mrghost.gamebase.data.local.favorites.FavoriteDAO
import ir.mrghost.gamebase.data.local.favorites.FavoriteEntity
import ir.mrghost.gamebase.data.local.search.RecentSearchDao
import ir.mrghost.gamebase.data.local.search.RecentSearchEntity

@Database(
    entities = [FavoriteEntity::class, CachedGameEntity::class, RecentSearchEntity::class, ChatMessageEntity::class],
    version = 6,
    exportSchema = false
)
abstract class GameBaseDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDAO
    abstract fun cachedGameDao(): CachedGameDao
    abstract fun recentSearchDao(): RecentSearchDao
    abstract fun chatMessageDao(): ChatMessageDao

    companion object {
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS chat_messages (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, text TEXT NOT NULL, isUser INTEGER NOT NULL, createdAt INTEGER NOT NULL)"
                )
            }
        }

        @Volatile
        private var INSTANCE: GameBaseDatabase? = null

        fun getInstance(context: Context): GameBaseDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    GameBaseDatabase::class.java,
                    "gamebase_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
