package com.foxxy.lightcode.core.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

/**
 * A single local invalidation signal for derived views that aggregate several
 * tables (dashboard, quests, achievements). It keeps recomputation predictable
 * without pretending to be a network sync.
 */
class DataRefreshBus {
    private val _revision = MutableStateFlow(0L)
    val revision: StateFlow<Long> = _revision

    fun refresh() {
        _revision.update { it + 1 }
    }
}
