package com.foxxy.lightcode.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        ProgressEntity::class,
        ExamEntity::class,
        QuestProgressEntity::class,
        AchievementEntity::class,
        UserTitleEntity::class,
        LabAttemptEntity::class,
        LogicAttemptEntity::class,
        NotificationEntity::class,
        ActivityEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class LightCodeDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun progressDao(): ProgressDao
    abstract fun examDao(): ExamDao
    abstract fun questDao(): QuestDao
    abstract fun achievementDao(): AchievementDao
    abstract fun titleDao(): TitleDao
    abstract fun labDao(): LabDao
    abstract fun logicDao(): LogicDao
    abstract fun notificationDao(): NotificationDao
    abstract fun activityDao(): ActivityDao

    companion object {
        fun build(context: Context): LightCodeDatabase =
            Room.databaseBuilder(context, LightCodeDatabase::class.java, "lightcode.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
