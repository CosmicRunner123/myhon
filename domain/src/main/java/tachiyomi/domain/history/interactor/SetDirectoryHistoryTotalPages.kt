package tachiyomi.domain.history.interactor

import dev.zacsweers.metro.Inject
import tachiyomi.domain.history.repository.DirectoryHistoryRepository

@Inject
class SetDirectoryHistoryTotalPages(
    private val repository: DirectoryHistoryRepository,
) {

    /** Sets the number of pages of the file [uri] in its directory history entry, if it has one. */
    suspend fun await(uri: String, totalPages: Int) {
        repository.setTotalPages(uri, totalPages)
    }
}
