package eu.kanade.tachiyomi.ui.directory

import tachiyomi.domain.history.model.DirectoryHistory

/**
 * How far the file was read, from 0 to 1: all of it once read, otherwise up to the page it was left on. Null while its
 * number of pages isn't known.
 */
fun DirectoryHistory.readProgress(): Float? {
    return when {
        read -> 1f
        totalPages <= 0 -> null
        else -> ((lastPageRead + 1).toFloat() / totalPages).coerceIn(0f, 1f)
    }
}
