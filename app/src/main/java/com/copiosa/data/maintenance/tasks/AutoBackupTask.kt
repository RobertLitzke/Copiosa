package com.copiosa.data.maintenance.tasks

import com.copiosa.data.backup.AutoBackupManager
import com.copiosa.data.maintenance.MaintenanceTask
import com.copiosa.data.maintenance.TaskContext
import com.copiosa.data.maintenance.TaskScope
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Writes the weekly backup to the folder chosen in Settings; does nothing until there is one.
 *
 * The backup covers every profile, so it runs for the active one only. The week is counted by
 * [AutoBackupManager] from the last *success*: the floor here is only how soon a failed attempt is
 * retried, since the runner stamps a task before running it.
 */
@Singleton
class AutoBackupTask @Inject constructor(
    private val autoBackup: AutoBackupManager,
) : MaintenanceTask {

    override val id = "auto_backup"
    override val scope = TaskScope.ACTIVE_PROFILE
    override val needsLlm = false
    override val minIntervalMs: Long = TimeUnit.HOURS.toMillis(12)

    override suspend fun run(ctx: TaskContext) = autoBackup.runIfDue(ctx.now)
}
