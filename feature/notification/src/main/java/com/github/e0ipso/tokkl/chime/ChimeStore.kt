package com.github.e0ipso.tokkl.chime

import android.content.Context
import com.github.e0ipso.tokkl.preferences.ChimePreferences
import com.github.e0ipso.tokkl.preferences.StoredChimePreferences
import com.github.e0ipso.tokkl.storage.ClearableStore
import com.github.e0ipso.tokkl.storage.PreferencesFile
import com.github.e0ipso.tokkl.storage.ValueStore
import kotlin.coroutines.CoroutineContext

/**
 * Account-scoped, excluded from backups with the other private stores. It keeps the chime's
 * preferences and, under keys prefixed `timer_`, the timer the chime follows.
 */
class ChimeStore(context: Context, private val io: CoroutineContext) : ClearableStore<StoredChimePreferences> {
    private val file = PreferencesFile(context, "running_timer_chime", io)

    override suspend fun load(): StoredChimePreferences? = file.read {
        if (!contains("minutes")) return@read null
        StoredChimePreferences(
            ChimePreferences(getBoolean("enabled", true), getInt("minutes", ChimePreferences().minutes)).clamped(),
            getBoolean("unsent", false),
            getBoolean("shared", false),
        )
    }

    override suspend fun save(value: StoredChimePreferences) = file.commit {
        putBoolean("enabled", value.value.enabled)
        putInt("minutes", value.value.clamped().minutes)
        putBoolean("unsent", value.unsent)
        putBoolean("shared", value.shared)
    }

    /** The timer the chime follows and the last chime heard for it, or null while none qualifies. */
    val timers: ValueStore<ChimeTimer?> = object : ValueStore<ChimeTimer?> {
        override suspend fun load(): ChimeTimer? = file.read {
            if (!contains("timer_id")) return@read null
            ChimeTimer(
                getLong("timer_id", 0),
                getLong("timer_start", 0),
                getLong("timer_index", 0),
                getInt("timer_minutes", ChimePreferences().minutes),
            )
        }

        override suspend fun save(value: ChimeTimer?) = file.commit {
            if (value == null) {
                remove("timer_id")
                remove("timer_start")
                remove("timer_index")
                remove("timer_minutes")
            } else {
                putLong("timer_id", value.id)
                putLong("timer_start", value.start)
                putLong("timer_index", value.index)
                putInt("timer_minutes", value.minutes)
            }
        }
    }

    override suspend fun clear() = file.commit { clear() }
}
