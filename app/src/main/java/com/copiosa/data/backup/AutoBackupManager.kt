package com.copiosa.data.backup

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.util.Log
import com.copiosa.di.AppScope
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/** Where automatic backup stands, for the Settings card. */
data class AutoBackupState(
    /** Name of the chosen folder; null while automatic backup is off. */
    val folderName: String? = null,
    /** When a backup last completed in this folder; 0 for never. */
    val lastSuccessAt: Long = 0L,
    /** The latest attempt failed, so [lastSuccessAt] is older than it should be. */
    val failed: Boolean = false,
    val running: Boolean = false,
)

/**
 * Writes a full [BackupService] zip to a folder the learner picked, about once a week, and keeps the
 * newest few. Off until a folder is chosen.
 *
 * Its bookkeeping sits in its own preferences file, outside the backup itself: access to the folder
 * is granted to this install, so a restored copy of the setting would point at somewhere the app may
 * no longer write.
 */
@Singleton
class AutoBackupManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val backupService: BackupService,
    @AppScope private val scope: CoroutineScope,
) {
    private val prefs = context.getSharedPreferences("auto_backup", Context.MODE_PRIVATE)
    private val mutex = Mutex()

    private val _state = MutableStateFlow(
        AutoBackupState(
            folderName = prefs.getString(KEY_FOLDER_NAME, null),
            lastSuccessAt = prefs.getLong(KEY_LAST_SUCCESS, 0L),
            failed = prefs.getBoolean(KEY_FAILED, false),
        ),
    )
    val state: StateFlow<AutoBackupState> = _state.asStateFlow()

    /** Starts using [tree], and writes the first backup now so the learner sees whether it works. */
    fun chooseFolder(tree: Uri) {
        scope.launch {
            mutex.withLock {
                val resolver = context.contentResolver
                val previous = folder()
                try {
                    resolver.takePersistableUriPermission(tree, ACCESS)
                } catch (e: SecurityException) {
                    Log.w(TAG, "The chosen folder can't be kept", e)
                    _state.update { it.copy(failed = true) }
                    return@withLock
                }
                if (previous != null && previous != tree) release(previous)
                val name = runCatching { folderName(tree) }.getOrNull() ?: tree.lastPathSegment.orEmpty()
                prefs.edit()
                    .putString(KEY_FOLDER, tree.toString())
                    .putString(KEY_FOLDER_NAME, name)
                    .remove(KEY_LAST_SUCCESS)
                    .remove(KEY_FAILED)
                    .apply()
                _state.value = AutoBackupState(folderName = name)
            }
            if (folder() == tree) runNow()
        }
    }

    /** Stops backing up. The backups already written stay where they are. */
    fun turnOff() {
        scope.launch {
            mutex.withLock {
                folder()?.let(::release)
                prefs.edit().clear().apply()
                _state.value = AutoBackupState()
            }
        }
    }

    /** Backs up if a folder is set and the last success is old enough. Called by maintenance. */
    suspend fun runIfDue(now: Long) {
        if (folder() == null || !AutoBackupPolicy.isDue(_state.value.lastSuccessAt, now)) return
        runNow(now)
    }

    private suspend fun runNow(now: Long = System.currentTimeMillis()) = mutex.withLock {
        val tree = folder() ?: return@withLock
        _state.update { it.copy(running = true) }
        try {
            withContext(Dispatchers.IO) { write(tree, now) }
            prefs.edit().putLong(KEY_LAST_SUCCESS, now).putBoolean(KEY_FAILED, false).apply()
            _state.update { it.copy(lastSuccessAt = now, failed = false) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // The folder was deleted or its access revoked, or storage is full. Settings says so;
            // maintenance tries again at its next turn.
            Log.w(TAG, "Automatic backup failed", e)
            prefs.edit().putBoolean(KEY_FAILED, true).apply()
            _state.update { it.copy(failed = true) }
        } finally {
            _state.update { it.copy(running = false) }
        }
    }

    /**
     * Writes under a partial name and renames at the end, so a run that is killed half way can't
     * leave something that looks like a backup. Older ones are removed only after that.
     */
    private suspend fun write(tree: Uri, now: Long) {
        val resolver = context.contentResolver
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val name = AutoBackupPolicy.fileName(now, ZoneId.systemDefault())
        // A generic type, because a provider may append ".zip" to a zip whose name doesn't end in it.
        val partial = DocumentsContract.createDocument(
            resolver, parent, "application/octet-stream", AutoBackupPolicy.partialName(name),
        ) ?: error("Cannot create a file in the backup folder")
        try {
            backupService.exportTo(partial)
            DocumentsContract.renameDocument(resolver, partial, name) ?: error("Cannot rename the finished backup")
        } catch (e: Throwable) {
            runCatching { DocumentsContract.deleteDocument(resolver, partial) }
            throw e
        }
        // The backup is already safe, so failing to tidy up is not a failed backup.
        runCatching { prune(tree, name) }.onFailure { Log.w(TAG, "Could not remove old backups", it) }
    }

    private fun prune(tree: Uri, justWritten: String) {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val idsByName = mutableMapOf<String, String>()
        context.contentResolver.query(
            children, arrayOf(Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME), null, null, null,
        )?.use { c ->
            while (c.moveToNext()) c.getString(1)?.let { idsByName[it] = c.getString(0) }
        }
        for (name in AutoBackupPolicy.toDelete(idsByName.keys.toList(), justWritten)) {
            val uri = DocumentsContract.buildDocumentUriUsingTree(tree, idsByName.getValue(name))
            DocumentsContract.deleteDocument(context.contentResolver, uri)
        }
    }

    private fun folder(): Uri? = prefs.getString(KEY_FOLDER, null)?.let(Uri::parse)

    private fun folderName(tree: Uri): String? {
        val doc = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        return context.contentResolver.query(doc, arrayOf(Document.COLUMN_DISPLAY_NAME), null, null, null)
            ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
    }

    private fun release(tree: Uri) {
        runCatching { context.contentResolver.releasePersistableUriPermission(tree, ACCESS) }
    }

    private companion object {
        const val TAG = "AutoBackup"
        const val KEY_FOLDER = "folder"
        const val KEY_FOLDER_NAME = "folder_name"
        const val KEY_LAST_SUCCESS = "last_success_at"
        const val KEY_FAILED = "failed"
        const val ACCESS = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    }
}
