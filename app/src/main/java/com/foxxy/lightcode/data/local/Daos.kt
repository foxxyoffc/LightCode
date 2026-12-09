package com.foxxy.lightcode.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE usernameLower = :username LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE emailLower = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY totalXp DESC, totalScore DESC")
    fun observeAll(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users ORDER BY totalXp DESC, totalScore DESC")
    suspend fun getAll(): List<UserEntity>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface ProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: ProgressEntity)

    @Query("SELECT * FROM progress WHERE userId = :userId")
    fun observeForUser(userId: String): Flow<List<ProgressEntity>>

    @Query("SELECT * FROM progress WHERE userId = :userId")
    suspend fun getForUser(userId: String): List<ProgressEntity>

    @Query("SELECT * FROM progress WHERE userId = :userId AND trackId = :trackId AND languageId = :languageId")
    fun observeTrack(userId: String, trackId: String, languageId: String): Flow<List<ProgressEntity>>

    @Query("SELECT * FROM progress WHERE userId = :userId AND trackId = :trackId AND languageId = :languageId")
    suspend fun getTrack(userId: String, trackId: String, languageId: String): List<ProgressEntity>

    @Query("SELECT * FROM progress WHERE userId = :userId AND trackId = :trackId AND languageId = :languageId AND levelNumber = :levelNumber LIMIT 1")
    suspend fun getLevel(userId: String, trackId: String, languageId: String, levelNumber: Int): ProgressEntity?

    @Query("SELECT COUNT(*) FROM progress WHERE userId = :userId AND completed = 1")
    suspend fun completedCount(userId: String): Int

    @Query("SELECT COUNT(*) FROM progress WHERE userId = :userId AND completed = 1")
    fun observeCompletedCount(userId: String): Flow<Int>

    @Query("SELECT COUNT(DISTINCT trackId) FROM progress WHERE userId = :userId")
    suspend fun tracksStarted(userId: String): Int

    @Query("SELECT COUNT(*) FROM progress WHERE userId = :userId AND completed = 1 AND levelNumber BETWEEN :from AND :to")
    suspend fun completedBetween(userId: String, from: Int, to: Int): Int

    @Query("SELECT COALESCE(SUM(bestScore), 0) FROM progress WHERE userId = :userId")
    suspend fun sumBestScores(userId: String): Int

    @Query("SELECT COUNT(*) FROM progress WHERE userId = :userId AND bestScore = 100")
    suspend fun perfectScores(userId: String): Int

    @Query("SELECT COUNT(*) FROM progress WHERE userId = :userId AND bestScore = 100 AND completedAt >= :since")
    suspend fun perfectScoresSince(userId: String, since: Long): Int

    @Query("SELECT * FROM progress WHERE userId = :userId ORDER BY completedAt DESC LIMIT 1")
    suspend fun latestCompleted(userId: String): ProgressEntity?

    @Query("SELECT COUNT(*) FROM progress")
    suspend fun countAll(): Int

    @Query("DELETE FROM progress WHERE userId = :userId")
    suspend fun clear(userId: String)
}

@Dao
interface ExamDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(exam: ExamEntity)

    @Query("SELECT * FROM exams WHERE userId = :userId")
    fun observeForUser(userId: String): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE userId = :userId")
    suspend fun getForUser(userId: String): List<ExamEntity>

    @Query("SELECT * FROM exams WHERE userId = :userId AND trackId = :trackId AND languageId = :languageId")
    fun observeTrack(userId: String, trackId: String, languageId: String): Flow<List<ExamEntity>>

    @Query("SELECT * FROM exams WHERE userId = :userId AND trackId = :trackId AND languageId = :languageId AND type = :type LIMIT 1")
    suspend fun get(userId: String, trackId: String, languageId: String, type: String): ExamEntity?

    @Query("SELECT COUNT(*) FROM exams WHERE userId = :userId AND passed = 1")
    suspend fun passedCount(userId: String): Int

    @Query("SELECT COUNT(*) FROM exams WHERE userId = :userId AND passed = 1 AND type = :type")
    suspend fun passedCountByType(userId: String, type: String): Int

    @Query("SELECT COUNT(*) FROM exams")
    suspend fun countAll(): Int

    @Query("DELETE FROM exams WHERE userId = :userId")
    suspend fun clear(userId: String)
}

@Dao
interface QuestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: QuestProgressEntity)

    @Query("SELECT * FROM quest_progress WHERE userId = :userId")
    fun observeForUser(userId: String): Flow<List<QuestProgressEntity>>

    @Query("SELECT * FROM quest_progress WHERE userId = :userId")
    suspend fun getForUser(userId: String): List<QuestProgressEntity>

    @Query("SELECT * FROM quest_progress WHERE userId = :userId AND questId = :questId AND periodKey = :periodKey LIMIT 1")
    suspend fun get(userId: String, questId: String, periodKey: String): QuestProgressEntity?

    @Query("SELECT COUNT(*) FROM quest_progress WHERE userId = :userId AND claimed = 1")
    suspend fun claimedCount(userId: String): Int

    @Query("SELECT COALESCE(SUM(updatedAt), 0) FROM quest_progress WHERE userId = :userId AND claimed = 1")
    suspend fun claimSignature(userId: String): Long

    @Query("SELECT COUNT(*) FROM quest_progress")
    suspend fun countAll(): Int

    @Query("DELETE FROM quest_progress WHERE userId = :userId")
    suspend fun clear(userId: String)
}

@Dao
interface AchievementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(achievement: AchievementEntity)

    @Query("SELECT * FROM achievements WHERE userId = :userId")
    fun observeForUser(userId: String): Flow<List<AchievementEntity>>

    @Query("SELECT * FROM achievements WHERE userId = :userId")
    suspend fun getForUser(userId: String): List<AchievementEntity>

    @Query("SELECT COUNT(*) FROM achievements WHERE userId = :userId")
    suspend fun count(userId: String): Int

    @Query("UPDATE achievements SET equipped = :equipped WHERE userId = :userId AND achievementId = :achievementId")
    suspend fun setEquipped(userId: String, achievementId: String, equipped: Boolean)

    @Query("SELECT COUNT(*) FROM achievements")
    suspend fun countAll(): Int

    @Query("DELETE FROM achievements WHERE userId = :userId")
    suspend fun clear(userId: String)
}

@Dao
interface TitleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(title: UserTitleEntity)

    @Query("SELECT * FROM user_titles WHERE userId = :userId")
    fun observeForUser(userId: String): Flow<List<UserTitleEntity>>

    @Query("SELECT * FROM user_titles WHERE userId = :userId")
    suspend fun getForUser(userId: String): List<UserTitleEntity>

    @Query("SELECT COUNT(*) FROM user_titles WHERE userId = :userId")
    suspend fun count(userId: String): Int

    @Query("UPDATE user_titles SET equipped = 0 WHERE userId = :userId")
    suspend fun unequipAll(userId: String)

    @Query("UPDATE user_titles SET equipped = 1 WHERE userId = :userId AND titleId = :titleId")
    suspend fun equip(userId: String, titleId: String)

    @Query("SELECT COUNT(*) FROM user_titles")
    suspend fun countAll(): Int

    @Query("DELETE FROM user_titles WHERE userId = :userId")
    suspend fun clear(userId: String)
}

@Dao
interface LabDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(attempt: LabAttemptEntity)

    @Query("SELECT * FROM lab_attempts WHERE userId = :userId")
    fun observeForUser(userId: String): Flow<List<LabAttemptEntity>>

    @Query("SELECT * FROM lab_attempts WHERE userId = :userId")
    suspend fun getForUser(userId: String): List<LabAttemptEntity>

    @Query("SELECT * FROM lab_attempts WHERE userId = :userId AND labId = :labId LIMIT 1")
    suspend fun get(userId: String, labId: String): LabAttemptEntity?

    @Query("SELECT COUNT(*) FROM lab_attempts WHERE userId = :userId AND completed = 1")
    suspend fun completedCount(userId: String): Int

    @Query("SELECT COUNT(*) FROM lab_attempts WHERE userId = :userId AND completed = 1 AND completedAt >= :since")
    suspend fun completedSince(userId: String, since: Long): Int

    @Query("SELECT COUNT(*) FROM lab_attempts")
    suspend fun countAll(): Int

    @Query("DELETE FROM lab_attempts WHERE userId = :userId")
    suspend fun clear(userId: String)
}

@Dao
interface LogicDao {
    @Insert
    suspend fun insert(attempt: LogicAttemptEntity): Long

    @Query("SELECT * FROM logic_attempts WHERE userId = :userId ORDER BY createdAt DESC LIMIT 20")
    fun observeForUser(userId: String): Flow<List<LogicAttemptEntity>>

    @Query("SELECT * FROM logic_attempts WHERE userId = :userId ORDER BY createdAt DESC LIMIT 20")
    suspend fun getForUser(userId: String): List<LogicAttemptEntity>

    @Query("SELECT COALESCE(MAX(score), 0) FROM logic_attempts WHERE userId = :userId")
    suspend fun bestScore(userId: String): Int

    @Query("SELECT COUNT(*) FROM logic_attempts WHERE userId = :userId")
    suspend fun attemptCount(userId: String): Int

    @Query("SELECT COUNT(*) FROM logic_attempts")
    suspend fun countAll(): Int

    @Query("DELETE FROM logic_attempts WHERE userId = :userId")
    suspend fun clear(userId: String)
}

@Dao
interface NotificationDao {
    @Insert
    suspend fun insert(notification: NotificationEntity): Long

    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC LIMIT 100")
    fun observeForUser(userId: String): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND isRead = 0")
    fun observeUnreadCount(userId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND isRead = 0")
    suspend fun unreadCount(userId: String): Int

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllRead(userId: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id AND userId = :userId")
    suspend fun markRead(id: Long, userId: String)

    @Query("SELECT COUNT(*) FROM notifications")
    suspend fun countAll(): Int

    @Query("DELETE FROM notifications WHERE userId = :userId")
    suspend fun clear(userId: String)
}

@Dao
interface ActivityDao {
    @Insert
    suspend fun insert(event: ActivityEntity): Long

    @Query("SELECT * FROM activity_events WHERE userId = :userId AND createdAt >= :since")
    suspend fun since(userId: String, since: Long): List<ActivityEntity>

    @Query("SELECT * FROM activity_events WHERE userId = :userId ORDER BY createdAt DESC LIMIT 200")
    suspend fun recent(userId: String): List<ActivityEntity>

    @Query("SELECT * FROM activity_events WHERE type = :type AND createdAt >= :since")
    suspend fun byTypeSince(type: String, since: Long): List<ActivityEntity>

    @Query("SELECT COUNT(*) FROM activity_events WHERE userId = :userId AND type = :type AND epochDay = :epochDay")
    suspend fun countOnDay(userId: String, type: String, epochDay: Long): Int

    @Query("SELECT COUNT(*) FROM activity_events")
    suspend fun countAll(): Int

    @Query("DELETE FROM activity_events WHERE userId = :userId")
    suspend fun clear(userId: String)
}
