package eu.kanade.tachiyomi.ui.directory

import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode
import tachiyomi.domain.history.model.DirectoryHistory
import kotlin.time.Instant

@Execution(ExecutionMode.CONCURRENT)
class DirectoryReadProgressTest {

    @Test
    fun `progress runs up to the page left on`() {
        history(lastPageRead = 0, totalPages = 4).readProgress() shouldBe 0.25f
        history(lastPageRead = 2, totalPages = 4).readProgress() shouldBe 0.75f
        history(lastPageRead = 3, totalPages = 4).readProgress() shouldBe 1f
    }

    @Test
    fun `read file is read to the end`() {
        history(read = true, lastPageRead = 0, totalPages = 4).readProgress() shouldBe 1f
        history(read = true, lastPageRead = 0, totalPages = 0).readProgress() shouldBe 1f
    }

    @Test
    fun `progress is unknown without the number of pages`() {
        history(lastPageRead = 2, totalPages = 0).readProgress().shouldBeNull()
    }

    @Test
    fun `progress stays between 0 and 1`() {
        // The file may have had more pages when it was read
        history(lastPageRead = 9, totalPages = 4).readProgress() shouldBe 1f
        history(lastPageRead = -2, totalPages = 4).readProgress() shouldBe 0f
    }

    private fun history(read: Boolean = false, lastPageRead: Int, totalPages: Int) = DirectoryHistory(
        uri = "file:///storage/emulated/0/Comics/Akira%20v01.cbz",
        folderUri = "file:///storage/emulated/0/Comics",
        folderName = "Comics",
        name = "Akira v01.cbz",
        lastModified = 0,
        size = 0,
        lastPageRead = lastPageRead,
        read = read,
        lastRead = Instant.fromEpochMilliseconds(0),
        totalPages = totalPages,
    )
}
