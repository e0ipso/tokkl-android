package com.github.e0ipso.tokkl.chime

import android.content.Context
import com.github.e0ipso.tokkl.preferences.ChimePreferences
import com.github.e0ipso.tokkl.preferences.StoredChimePreferences
import com.github.e0ipso.tokkl.storage.ClearableStore
import com.github.e0ipso.tokkl.storage.PreferencesFile
import kotlin.coroutines.CoroutineContext

/** Account-scoped, excluded from backups with the other private stores. */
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

    override suspend fun clear() = file.commit { clear() }
}
