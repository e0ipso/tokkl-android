package com.github.e0ipso.tokkl.preferences

import com.github.e0ipso.tokkl.api.ApiClientProvider
import com.github.e0ipso.tokkl.api.ChimeChange
import com.github.e0ipso.tokkl.api.MePreferences
import com.github.e0ipso.tokkl.session.CurrentAccount
import com.github.e0ipso.tokkl.storage.ClearableStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlin.coroutines.CoroutineContext

/** Tokkl plan 17: a chime every [minutes] of a running timer's displayed time, when [enabled]. */
data class ChimePreferences(val enabled: Boolean = true, val minutes: Int = 15) {
    fun clamped() = copy(minutes = minutes.coerceIn(MINUTES))
    companion object {
        val MINUTES = 5..120
    }
}

/**
 * The chime's preferences as the phone keeps them, whether the server still has to get them,
 * and whether a refresh found its two keys there.
 */
typealias StoredChimePreferences = StoredPreference<ChimePreferences>

/**
 * The running timer chime's account preferences, kept and sent as [ReminderSetting] keeps the
 * reminder's. The server keeps them only when a refresh finds both keys: older Tokkl and Toggl
 * use the phone. Only these keys go to POST /me/preferences. The preferences load from [store] as
 * this is made, in [scope], off the main thread.
 */
class ChimeSetting(
    store: ClearableStore<StoredChimePreferences>,
    client: ApiClientProvider,
    account: CurrentAccount,
    scope: CoroutineScope,
    io: CoroutineContext,
) : SyncedPreference<ChimePreferences>(
    store,
    client,
    account,
    scope,
    io,
    default = ChimePreferences(),
    codec = object : PreferenceCodec<ChimePreferences> {
        override fun loaded(value: ChimePreferences) = value.clamped()

        override fun fromServer(preferences: MePreferences) = preferences.chimePreferences()

        override fun body(value: ChimePreferences) = value.body()
    },
    sharing = object : PreferenceSharing {
        override suspend fun sendsChange(shared: Boolean) = shared

        override fun found(preferences: MePreferences?, keepsPreferences: Boolean, shared: Boolean) = when {
            !keepsPreferences -> false
            preferences == null -> shared
            else -> KEYS.all(preferences::has)
        }
    },
) {

    /** The preferences the chime follows: the defaults until they load from the store. */
    val state: StateFlow<ChimePreferences> get() = value

    suspend fun current(): ChimePreferences {
        ready()
        return state.value
    }

    /** Shows [value] at once, once loaded, keeps it on the phone and sends it in the background. */
    override fun change(value: ChimePreferences): Job = super.change(value.clamped())

    private companion object {
        val KEYS = listOf(ChimeChange.ENABLED, ChimeChange.MINUTES)
    }
}

internal fun ChimePreferences.body() = ChimeChange(enabled, clamped().minutes)

/** The server's chime values. A missing or invalid value gives its default. */
fun MePreferences.chimePreferences(): ChimePreferences {
    val default = ChimePreferences()
    val enabled = boolean(ChimeChange.ENABLED) ?: default.enabled
    val number = number(ChimeChange.MINUTES)
    val minutes = number
        ?.takeIf { it % 1.0 == 0.0 && it >= ChimePreferences.MINUTES.first && it <= ChimePreferences.MINUTES.last }
        ?.toInt()
        ?: default.minutes
    return ChimePreferences(enabled, minutes)
}
