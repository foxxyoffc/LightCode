package com.foxxy.lightcode.data.repository

import com.foxxy.lightcode.BuildConfig
import com.foxxy.lightcode.core.security.DebugDemoAccount
import com.foxxy.lightcode.core.security.IdGenerator
import com.foxxy.lightcode.core.security.PasswordHasher
import com.foxxy.lightcode.core.util.TimeKeys
import com.foxxy.lightcode.data.local.UserDao
import com.foxxy.lightcode.data.local.UserEntity
import com.foxxy.lightcode.data.local.toDomain
import com.foxxy.lightcode.data.prefs.SettingsStore
import com.foxxy.lightcode.domain.logic.Validation
import com.foxxy.lightcode.domain.model.AccountRole
import com.foxxy.lightcode.domain.model.AccountStatus
import com.foxxy.lightcode.domain.model.AuthResult
import com.foxxy.lightcode.domain.model.RegistrationResult
import com.foxxy.lightcode.domain.model.User
import kotlin.math.max
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val userDao: UserDao,
    private val settingsStore: SettingsStore,
) {

    @OptIn(ExperimentalCoroutinesApi::class)
    val session: Flow<User?> = settingsStore.settings.flatMapLatest { settings ->
        val id = settings.sessionUserId
        if (id == null) {
            flowOf(null)
        } else if (settings.sessionExpiresAt in 1L..System.currentTimeMillis()) {
            settingsStore.clearSession()
            flowOf(null)
        } else {
            userDao.observeById(id).map { entity ->
                entity?.toDomain()?.takeIf { it.status == AccountStatus.ACTIVE }
            }
        }
    }

    suspend fun register(
        username: String,
        email: String,
        password: String,
        confirmPassword: String,
    ): RegistrationResult {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()
        Validation.usernameError(cleanUsername)?.let { return RegistrationResult(false, error = it) }
        Validation.emailError(cleanEmail)?.let { return RegistrationResult(false, error = it) }
        Validation.passwordError(password)?.let { return RegistrationResult(false, error = it) }
        if (password != confirmPassword) {
            return RegistrationResult(false, error = "PASSWORD_MISMATCH")
        }
        val usernameLower = cleanUsername.lowercase()
        val emailLower = cleanEmail.lowercase()
        if (userDao.findByUsername(usernameLower) != null) {
            return RegistrationResult(false, error = "USERNAME_TAKEN")
        }
        if (userDao.findByEmail(emailLower) != null) {
            return RegistrationResult(false, error = "EMAIL_TAKEN")
        }
        val now = System.currentTimeMillis()
        val recovery = IdGenerator.recoveryCode()
        val entity = UserEntity(
            id = IdGenerator.internalId(),
            publicId = IdGenerator.publicUserId(),
            username = cleanUsername,
            usernameLower = usernameLower,
            email = cleanEmail,
            emailLower = emailLower,
            role = AccountRole.LEARNER.name,
            status = AccountStatus.ACTIVE.name,
            profileImage = null,
            createdAt = now,
            updatedAt = now,
            totalXp = 0,
            totalScore = 0,
            highestScore = 0,
            completedLessons = 0,
            completedQuests = 0,
            streakCount = 1,
            longestStreak = 1,
            lastActiveEpochDay = TimeKeys.epochDay(now),
            equippedTitleId = null,
            themePreference = null,
            languagePreference = null,
            localDemo = false,
            passwordHash = PasswordHasher.hash(password),
            recoveryHash = PasswordHasher.hash(recovery),
        )
        userDao.upsert(entity)
        return RegistrationResult(
            success = true,
            userId = entity.id,
            username = entity.username,
            recoveryCode = recovery,
        )
    }

    suspend fun login(identifier: String, password: String, rememberMe: Boolean): AuthResult {
        val clean = identifier.trim()
        if (clean.isBlank() || password.isEmpty()) {
            return AuthResult(false, message = "CREDENTIALS_EMPTY")
        }
        val lower = clean.lowercase()
        val entity = userDao.findByUsername(lower) ?: userDao.findByEmail(lower)
            ?: return AuthResult(false, message = "ACCOUNT_NOT_FOUND")
        if (entity.status != AccountStatus.ACTIVE.name) {
            return AuthResult(false, message = "ACCOUNT_SUSPENDED")
        }
        if (!PasswordHasher.verify(password, entity.passwordHash)) {
            return AuthResult(false, message = "WRONG_PASSWORD")
        }
        val touched = touchStreak(entity)
        val duration = if (rememberMe) REMEMBER_SESSION_MS else SHORT_SESSION_MS
        settingsStore.setSession(touched.id, System.currentTimeMillis() + duration, rememberMe)
        return AuthResult(
            success = true,
            username = touched.username,
            user = touched.toDomain(),
        )
    }

    suspend fun recover(username: String, recoveryCode: String, newPassword: String, confirmPassword: String): AuthResult {
        val cleanUsername = username.trim()
        val cleanCode = recoveryCode.trim().uppercase()
        Validation.usernameError(cleanUsername)?.let { return AuthResult(false, message = it) }
        Validation.passwordError(newPassword)?.let { return AuthResult(false, message = it) }
        if (newPassword != confirmPassword) {
            return AuthResult(false, message = "PASSWORD_MISMATCH")
        }
        val entity = userDao.findByUsername(cleanUsername.lowercase())
            ?: return AuthResult(false, message = "ACCOUNT_NOT_FOUND")
        if (!PasswordHasher.verify(cleanCode, entity.recoveryHash)) {
            return AuthResult(false, message = "RECOVERY_INVALID")
        }
        val updated = entity.copy(
            passwordHash = PasswordHasher.hash(newPassword),
            updatedAt = System.currentTimeMillis(),
        )
        userDao.upsert(updated)
        return AuthResult(success = true, username = updated.username, user = updated.toDomain())
    }

    suspend fun startSession(userId: String, rememberMe: Boolean = true) {
        val duration = if (rememberMe) REMEMBER_SESSION_MS else SHORT_SESSION_MS
        settingsStore.setSession(userId, System.currentTimeMillis() + duration, rememberMe)
    }

    suspend fun logout() {
        settingsStore.clearSession()
    }

    suspend fun updateProfile(
        userId: String,
        username: String,
        email: String,
    ): AuthResult {
        val cleanUsername = username.trim()
        val cleanEmail = email.trim()
        Validation.usernameError(cleanUsername)?.let { return AuthResult(false, message = it) }
        Validation.emailError(cleanEmail)?.let { return AuthResult(false, message = it) }
        val entity = userDao.getById(userId) ?: return AuthResult(false, message = "ACCOUNT_NOT_FOUND")
        val usernameLower = cleanUsername.lowercase()
        val emailLower = cleanEmail.lowercase()
        val sameUsername = userDao.findByUsername(usernameLower)
        if (sameUsername != null && sameUsername.id != userId) {
            return AuthResult(false, message = "USERNAME_TAKEN")
        }
        val sameEmail = userDao.findByEmail(emailLower)
        if (sameEmail != null && sameEmail.id != userId) {
            return AuthResult(false, message = "EMAIL_TAKEN")
        }
        val updated = entity.copy(
            username = cleanUsername,
            usernameLower = usernameLower,
            email = cleanEmail,
            emailLower = emailLower,
            updatedAt = System.currentTimeMillis(),
        )
        userDao.upsert(updated)
        return AuthResult(success = true, username = updated.username, user = updated.toDomain())
    }

    suspend fun changePassword(userId: String, currentPassword: String, newPassword: String, confirmPassword: String): AuthResult {
        val entity = userDao.getById(userId) ?: return AuthResult(false, message = "ACCOUNT_NOT_FOUND")
        if (!PasswordHasher.verify(currentPassword, entity.passwordHash)) {
            return AuthResult(false, message = "WRONG_PASSWORD")
        }
        Validation.passwordError(newPassword)?.let { return AuthResult(false, message = it) }
        if (newPassword != confirmPassword) {
            return AuthResult(false, message = "PASSWORD_MISMATCH")
        }
        userDao.upsert(entity.copy(passwordHash = PasswordHasher.hash(newPassword), updatedAt = System.currentTimeMillis()))
        return AuthResult(success = true, username = entity.username, user = entity.toDomain())
    }

    suspend fun currentUser(): User? {
        val settings = settingsStore.current()
        val id = settings.sessionUserId ?: return null
        if (settings.sessionExpiresAt in 1L..System.currentTimeMillis()) {
            settingsStore.clearSession()
            return null
        }
        return userDao.getById(id)?.toDomain()
    }

    suspend fun ensureDebugDeveloperAccount() {
        if (!BuildConfig.DEBUG) return
        if (userDao.findByUsername(DebugDemoAccount.USERNAME) != null) return
        val now = System.currentTimeMillis()
        userDao.upsert(
            UserEntity(
                id = IdGenerator.internalId(),
                publicId = "DEV001",
                username = DebugDemoAccount.USERNAME,
                usernameLower = DebugDemoAccount.USERNAME,
                email = DebugDemoAccount.EMAIL,
                emailLower = DebugDemoAccount.EMAIL,
                role = AccountRole.DEVELOPER.name,
                status = AccountStatus.ACTIVE.name,
                profileImage = null,
                createdAt = now,
                updatedAt = now,
                totalXp = 0,
                totalScore = 0,
                highestScore = 0,
                completedLessons = 0,
                completedQuests = 0,
                streakCount = 1,
                longestStreak = 1,
                lastActiveEpochDay = TimeKeys.epochDay(now),
                equippedTitleId = null,
                themePreference = null,
                languagePreference = null,
                localDemo = true,
                passwordHash = PasswordHasher.hash(DebugDemoAccount.PASSWORD),
                recoveryHash = PasswordHasher.hash(DebugDemoAccount.RECOVERY_CODE),
            ),
        )
    }

    private suspend fun touchStreak(entity: UserEntity): UserEntity {
        val today = TimeKeys.epochDay()
        if (entity.lastActiveEpochDay == today) return entity
        val streak = if (entity.lastActiveEpochDay == today - 1) entity.streakCount + 1 else 1
        val updated = entity.copy(
            streakCount = streak,
            longestStreak = max(entity.longestStreak, streak),
            lastActiveEpochDay = today,
            updatedAt = System.currentTimeMillis(),
        )
        userDao.upsert(updated)
        return updated
    }

    companion object {
        private const val SHORT_SESSION_MS = 12L * 60 * 60 * 1000
        private const val REMEMBER_SESSION_MS = 30L * 24 * 60 * 60 * 1000
    }
}
