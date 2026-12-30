package com.copiosa.data.backup

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

/**
 * The rules of the automatic backup that need no Android: when one is due, what its file is called,
 * and which older files it replaces. The folder belongs to the learner and may hold anything, so a
 * file is only ever deleted when its name is exactly one this object produces.
 */
object AutoBackupPolicy {

    /** How many finished backups stay in the folder. */
    const val KEEP = 3

    val INTERVAL_MS: Long = TimeUnit.DAYS.toMillis(7)

    private const val PARTIAL_SUFFIX = ".partial"
    private val STAMP = DateTimeFormatter.ofPattern("uuuu-MM-dd-HHmmss")
    private val FINISHED = Regex("""copiosa-auto-\d{4}-\d{2}-\d{2}-\d{6}\.zip""")
    private val PARTIAL = Regex("""copiosa-auto-\d{4}-\d{2}-\d{2}-\d{6}\.zip\.partial""")

    /** A clock set back past the last backup counts as due rather than blocking until it catches up. */
    fun isDue(lastSuccessAt: Long, now: Long): Boolean =
        now - lastSuccessAt >= INTERVAL_MS || lastSuccessAt > now

    /** Sorts by name in time order, which is what [toDelete] relies on. */
    fun fileName(now: Long, zone: ZoneId): String =
        "copiosa-auto-${STAMP.format(Instant.ofEpochMilli(now).atZone(zone))}.zip"

    /** The name a backup is written under until it is complete. */
    fun partialName(fileName: String): String = fileName + PARTIAL_SUFFIX

    /**
     * What to remove once [justWritten] is safely in place: finished backups past the newest [KEEP],
     * and partial files a killed run left behind. [justWritten] always survives, even if the clock
     * has gone back and older names sort after it.
     */
    fun toDelete(names: List<String>, justWritten: String): List<String> {
        val older = names.filter { FINISHED.matches(it) && it != justWritten }.sortedDescending()
        return older.drop(KEEP - 1) + names.filter { PARTIAL.matches(it) }
    }
}
