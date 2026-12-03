package com.github.e0ipso.tokkl.cache

import com.github.e0ipso.tokkl.model.EntryId
import com.github.e0ipso.tokkl.session.AccountDataOwner
import com.github.e0ipso.tokkl.session.SignOutPhase
import java.time.Duration
import java.time.Instant

/**
 * When the server stored the last change the phone sent to each entry, as the `at` of the server's
 * answer gives it, for the [CAPACITY] entries the phone sent changes to last. It lives in memory.
 *
 * A timer event can bring a state that the server built before it stored a change the phone sent,
 * but that reaches the phone after the answer to that change. The cache then holds the answer's
 * row, with nothing queued, and the event's older running entry must not replace it. The timer
 * event stream reads [sentAfter] for this. The server's `at` drops the fraction of a second, so a
 * change stored in the same second as the state counts as after it. The next event, refresh or
 * running entry check brings what the event left out.
 *
 * Every call may come from any thread.
 */
class SentEntryTimes : AccountDataOwner {

    override val signOutPhase = SignOutPhase.CLEAR_CACHE

    override suspend fun forgetAccount() = synchronized(lock) { times.clear() }

    private val lock = Any()

    /** By server entry id, the entry sent to last at the end. */
    private val times = LinkedHashMap<Long, Instant>()

    /** The server stored a change the phone sent to [entryId], and its answer says it changed the entry [at]. */
    fun record(entryId: Long, at: Instant) {
        synchronized(lock) {
            val latest = times.remove(entryId)?.let { maxOf(it, at) } ?: at
            times[entryId] = latest
            if (times.size > CAPACITY) times.remove(times.keys.first())
        }
    }

    /** The entries whose last change from the phone the server may have stored after [builtAt]. */
    fun sentAfter(builtAt: Instant): Set<EntryId> = synchronized(lock) {
        times.filterValues { builtAt < it + AT_RESOLUTION }.keys.mapTo(HashSet(), ::EntryId)
    }

    private companion object {
        const val CAPACITY = 64

        /** The server's `at` is in whole seconds. */
        val AT_RESOLUTION: Duration = Duration.ofSeconds(1)
    }
}
