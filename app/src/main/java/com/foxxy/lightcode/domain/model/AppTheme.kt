package com.foxxy.lightcode.domain.model

enum class AppTheme {
    DEFAULT,
    LIQUID_GLASS;

    companion object {
        fun fromStorage(value: String?): AppTheme =
            entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}
