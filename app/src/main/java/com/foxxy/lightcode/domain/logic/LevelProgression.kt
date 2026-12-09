package com.foxxy.lightcode.domain.logic

import kotlin.math.max

object LevelProgression {
    fun totalXpForLevel(level: Int): Int {
        if (level <= 1) return 0
        val n = level - 1
        return 150 * n + 50 * n * (n - 1)
    }

    fun levelForXp(totalXp: Int): Int {
        var level = 1
        while (level < 99 && totalXp >= totalXpForLevel(level + 1)) {
            level++
        }
        return level
    }

    fun xpWithinLevel(totalXp: Int): Int {
        val level = levelForXp(totalXp)
        return totalXp - totalXpForLevel(level)
    }

    fun xpNeededForLevel(level: Int): Int {
        val start = totalXpForLevel(level)
        val next = totalXpForLevel(level + 1)
        return max(1, next - start)
    }

    fun progressWithinLevel(totalXp: Int): Float {
        val level = levelForXp(totalXp)
        return (xpWithinLevel(totalXp).toFloat() / xpNeededForLevel(level).toFloat()).coerceIn(0f, 1f)
    }

    fun levelLabel(level: Int): String = "LVL $level"
}
