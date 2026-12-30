package com.copiosa.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneOffset

class AutoBackupPolicyTest {

    private val now = 1_800_000_000_000L
    private val day = 86_400_000L

    private fun name(daysAgo: Int) = AutoBackupPolicy.fileName(now - daysAgo * day, ZoneOffset.UTC)

    @Test
    fun dueAfterAWeekOrWhenNeverRun() {
        assertTrue(AutoBackupPolicy.isDue(0L, now))
        assertTrue(AutoBackupPolicy.isDue(now - 7 * day, now))
        assertFalse(AutoBackupPolicy.isDue(now - 6 * day, now))
    }

    @Test
    fun aLastRunInTheFutureDoesNotBlockBackups() {
        assertTrue(AutoBackupPolicy.isDue(now + 30 * day, now))
    }

    @Test
    fun keepsTheNewestThree() {
        val names = listOf(21, 0, 14, 7, 28).map(::name)
        assertEquals(setOf(name(21), name(28)), AutoBackupPolicy.toDelete(names, name(0)).toSet())
        assertEquals(emptyList<String>(), AutoBackupPolicy.toDelete(names.take(3), name(0)))
    }

    @Test
    fun theOneJustWrittenSurvivesAClockThatWentBack() {
        val justWritten = name(100)
        val doomed = AutoBackupPolicy.toDelete(listOf(0, 7, 14, 100).map(::name), justWritten)
        assertEquals(listOf(name(14)), doomed)
    }

    /** The folder is the learner's: nothing but this feature's own files may ever be deleted. */
    @Test
    fun neverTouchesAnyoneElsesFiles() {
        val others = listOf(
            "copiosa-backup.zip", "holiday.zip", "copiosa-auto-notes.zip",
            "copiosa-auto-2020-01-01-000000.zip.bak", "my copiosa-auto-2020-01-01-000000.zip",
            "copiosa-auto-2020-01-01-000000 (1).zip",
        )
        val ours = listOf(0, 7, 14, 21).map(::name)
        assertEquals(listOf(name(21)), AutoBackupPolicy.toDelete(others + ours, name(0)))
    }

    @Test
    fun clearsPartialFilesLeftByAKilledRun() {
        val partial = AutoBackupPolicy.partialName(name(3))
        assertEquals(listOf(partial), AutoBackupPolicy.toDelete(listOf(partial, name(0)), name(0)))
    }
}
