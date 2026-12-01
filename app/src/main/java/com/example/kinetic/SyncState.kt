package com.example.kinetic

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Starea sincronizării, observabilă din UI.
 *
 * Până acum eșecurile de sync erau doar scrise în log: utilizatorul nu știa
 * dacă o serie a ajuns pe server. Starea de aici e actualizată de
 * [SyncRepository] și afișată ca pastilă discretă în dashboard.
 */
enum class SyncStatus {
    /** Nu s-a încercat încă nimic în sesiunea curentă. */
    IDLE,

    /** Se trimit/descarcă date. */
    SYNCING,

    /** Ultima operație a reușit. */
    SYNCED,

    /** Ultima operație a eșuat din lipsă de rețea; datele așteaptă în coadă. */
    OFFLINE,

    /** Eroare care nu ține de rețea (server, autentificare). */
    ERROR
}

object SyncStateStore {
    private val _status = MutableStateFlow(SyncStatus.IDLE)
    val status: StateFlow<SyncStatus> = _status.asStateFlow()

    private val _lastSyncedAt = MutableStateFlow(0L)
    val lastSyncedAt: StateFlow<Long> = _lastSyncedAt.asStateFlow()

    private val _pendingCount = MutableStateFlow(0)
    val pendingCount: StateFlow<Int> = _pendingCount.asStateFlow()

    fun set(status: SyncStatus) {
        _status.value = status
    }

    fun markSynced() {
        _lastSyncedAt.value = System.currentTimeMillis()
        _pendingCount.value = 0
        _status.value = SyncStatus.SYNCED
    }

    fun markPending(count: Int) {
        _pendingCount.value = count
        _status.value = if (count > 0) SyncStatus.OFFLINE else SyncStatus.SYNCED
    }
}
