package eu.kanade.tachiyomi.ui.directory

import android.content.Context
import androidx.core.net.toUri
import com.hippo.unifile.UniFile
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import eu.kanade.tachiyomi.ui.reader.loader.archivePageNames
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import logcat.LogPriority
import mihon.core.archive.EpubReader
import mihon.core.archive.archiveReader
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.history.interactor.SetDirectoryHistoryTotalPages
import tachiyomi.domain.history.model.DirectoryHistory
import tachiyomi.source.local.io.Format
import java.util.concurrent.ConcurrentHashMap

/**
 * Counts the pages of the files of the directory history saved before their number was kept, so they can show how far
 * they were read.
 */
@Inject
@SingleIn(AppScope::class)
class DirectoryPageCounter(
    private val context: Context,
    private val setDirectoryHistoryTotalPages: SetDirectoryHistoryTotalPages,
) {

    // Each count maps a whole archive, and the history can ask for many at once
    private val counts = Semaphore(2)

    private val requestedUris = ConcurrentHashMap.newKeySet<String>()

    /**
     * Counts in [scope] the pages of the files of [history] that aren't read and whose number isn't known, and saves
     * it to their entries. Each file is counted once per process; one that can't be read is skipped.
     */
    fun countMissing(scope: CoroutineScope, history: Collection<DirectoryHistory>) {
        history.forEach { entry ->
            if (entry.read || entry.totalPages > 0 || !requestedUris.add(entry.uri)) return@forEach
            scope.launch(Dispatchers.IO) {
                try {
                    val totalPages = counts.withPermit { countPages(entry.uri) }
                    if (totalPages > 0) setDirectoryHistoryTotalPages.await(entry.uri, totalPages)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    logcat(LogPriority.WARN, e) { "Failed to count the pages of ${entry.uri}" }
                }
            }.invokeOnCompletion { cause ->
                // Cancelled, even before it started, so it may be counted the next time it's shown
                if (cause != null) requestedUris.remove(entry.uri)
            }
        }
    }

    /**
     * The number of pages the reader shows of the comic file [uri]. Throws when it can't be read.
     */
    private fun countPages(uri: String): Int {
        val file = UniFile.fromUri(context, uri.toUri()) ?: error("Invalid URI $uri")
        return when (val format = Format.valueOf(file)) {
            is Format.Archive -> format.file.archiveReader(context).use { archivePageNames(it).count() }
            // EpubReader reads the archive as it's made, so the mapping is released when the file isn't one
            is Format.Epub -> format.file.archiveReader(context).use { EpubReader(it).getImagesFromPages().size }
            is Format.Directory -> error("$uri is a folder")
        }
    }
}
