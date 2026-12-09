package com.foxxy.lightcode.data.local

import com.foxxy.lightcode.domain.logic.LevelProgression
import com.foxxy.lightcode.domain.model.AccountRole
import com.foxxy.lightcode.domain.model.AccountStatus
import com.foxxy.lightcode.domain.model.AppNotification
import com.foxxy.lightcode.domain.model.AppTheme
import com.foxxy.lightcode.domain.model.NotificationType
import com.foxxy.lightcode.domain.model.User

fun UserEntity.toDomain(): User = User(
    id = id,
    publicId = publicId,
    username = username,
    email = email,
    role = runCatching { AccountRole.valueOf(role) }.getOrDefault(AccountRole.LEARNER),
    status = runCatching { AccountStatus.valueOf(status) }.getOrDefault(AccountStatus.ACTIVE),
    profileImage = profileImage,
    createdAt = createdAt,
    updatedAt = updatedAt,
    currentLevel = LevelProgression.levelForXp(totalXp),
    totalXp = totalXp,
    totalScore = totalScore,
    highestScore = highestScore,
    completedLessons = completedLessons,
    completedQuests = completedQuests,
    streakCount = streakCount,
    longestStreak = longestStreak,
    lastActiveEpochDay = lastActiveEpochDay,
    equippedTitleId = equippedTitleId,
    themePreference = themePreference?.let { runCatching { AppTheme.valueOf(it) }.getOrNull() },
    languagePreference = languagePreference,
    localDemo = localDemo,
)

fun UserEntity.withDomain(domain: User): UserEntity = copy(
    username = domain.username,
    usernameLower = domain.username.lowercase(),
    email = domain.email,
    emailLower = domain.email.lowercase(),
    profileImage = domain.profileImage,
    updatedAt = domain.updatedAt,
    totalXp = domain.totalXp,
    totalScore = domain.totalScore,
    highestScore = domain.highestScore,
    completedLessons = domain.completedLessons,
    completedQuests = domain.completedQuests,
    streakCount = domain.streakCount,
    longestStreak = domain.longestStreak,
    lastActiveEpochDay = domain.lastActiveEpochDay,
    equippedTitleId = domain.equippedTitleId,
    themePreference = domain.themePreference?.name,
    languagePreference = domain.languagePreference,
    localDemo = domain.localDemo,
)

fun NotificationEntity.toDomain(): AppNotification = AppNotification(
    id = id,
    type = runCatching { NotificationType.valueOf(type) }.getOrDefault(NotificationType.SYSTEM),
    referenceId = referenceId,
    meta = meta,
    createdAt = createdAt,
    isRead = isRead,
    isShown = isShown,
)
