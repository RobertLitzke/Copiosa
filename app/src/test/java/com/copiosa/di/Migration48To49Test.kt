package com.copiosa.di

import com.copiosa.data.local.FLASHCARDS_VIEW_SQL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.sql.Connection
import java.sql.DriverManager

/** Replays [MIGRATION_48_49_SQL] against real SQLite, following the [Migration47To48Test] pattern. */
class Migration48To49Test {

    @Test
    fun `drops the old table and leaves the live vocabulary alone`() {
        withDb { conn ->
            for (table in listOf("notes", "cards", "reviews", "flashcards_v42")) {
                conn.runSql("CREATE TABLE `$table` (`id` INTEGER PRIMARY KEY NOT NULL)")
                conn.runSql("INSERT INTO `$table` VALUES (1)")
            }
            conn.runSql("CREATE VIEW `flashcards` AS SELECT c.id FROM cards c JOIN notes n ON n.id = c.id")

            MIGRATION_48_49_SQL.forEach { conn.runSql(it) }

            assertFalse("flashcards_v42" in conn.objects())
            for (name in listOf("notes", "cards", "reviews", "flashcards")) {
                assertEquals(name, 1, conn.count(name))
            }
        }
    }

    @Test
    fun `is a no-op on a database that never had the table`() {
        withDb { conn ->
            conn.runSql("CREATE TABLE `cards` (`id` INTEGER PRIMARY KEY NOT NULL)")
            MIGRATION_48_49_SQL.forEach { conn.runSql(it) }
            assertEquals(setOf("cards"), conn.objects())
        }
    }

    /** The view the app reads its cards through must not lean on the table being dropped. */
    @Test
    fun `the live view does not mention the old table`() {
        assertTrue("cards" in FLASHCARDS_VIEW_SQL)
        assertFalse("flashcards_v42" in FLASHCARDS_VIEW_SQL)
    }

    private fun withDb(block: (Connection) -> Unit) {
        val dir = Files.createTempDirectory("migration_48_49_test").toFile()
        try {
            DriverManager.getConnection("jdbc:sqlite:${File(dir, "test.db").absolutePath}").use(block)
        } finally {
            dir.deleteRecursively()
        }
    }

    private fun Connection.runSql(sql: String) = createStatement().use { it.execute(sql) }

    private fun Connection.count(name: String): Int = createStatement().use { st ->
        st.executeQuery("SELECT COUNT(*) FROM `$name`").use { rs -> rs.next(); rs.getInt(1) }
    }

    private fun Connection.objects(): Set<String> = createStatement().use { st ->
        st.executeQuery("SELECT name FROM sqlite_master").use { rs ->
            buildSet { while (rs.next()) add(rs.getString(1)) }
        }
    }
}
