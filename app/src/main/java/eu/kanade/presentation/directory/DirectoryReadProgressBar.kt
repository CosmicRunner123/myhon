package eu.kanade.presentation.directory

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * How far a comic file was read, at the bottom of the text of its row.
 */
@Composable
fun DirectoryReadProgressBar(progress: Float) {
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .padding(top = ReadProgressBarGap)
            .fillMaxWidth()
            .height(ReadProgressBarHeight),
    )
}

private val ReadProgressBarGap = 4.dp

private val ReadProgressBarHeight = 4.dp

/** How much taller a row is for its [DirectoryReadProgressBar]. */
val DirectoryReadProgressBarSpace = ReadProgressBarGap + ReadProgressBarHeight
