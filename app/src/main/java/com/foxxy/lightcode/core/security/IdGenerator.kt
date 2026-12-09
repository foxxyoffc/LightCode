package com.foxxy.lightcode.core.security

import java.security.SecureRandom
import java.util.UUID

object IdGenerator {
    private const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val random = SecureRandom()

    fun internalId(): String = UUID.randomUUID().toString()

    fun publicUserId(): String = buildString(6) {
        repeat(6) { append(ALPHABET[random.nextInt(ALPHABET.length)]) }
    }

    fun recoveryCode(): String {
        fun block() = buildString(4) {
            repeat(4) { append(ALPHABET[random.nextInt(ALPHABET.length)]) }
        }
        return "LC-${block()}-${block()}-${block()}"
    }

    fun avatarSeed(): String = (1..12).map { ALPHABET[random.nextInt(ALPHABET.length)] }.joinToString("")
}
