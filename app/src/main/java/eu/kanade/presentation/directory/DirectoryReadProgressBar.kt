package eu.kanade.presentation.directory

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * How far a comic file was read, under the text about it.
 */
@Composable
fun DirectoryReadProgressBar(
    progress: Float,
    trackColor: Color = ProgressIndicatorDefaults.linearTrackColor,
) {
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier
            .padding(top = ReadProgressBarGap)
            .fillMaxWidth()
            .height(ReadProgressBarHeight),
        trackColor = trackColor,
        // Material 3 marks the end of the track with a dot, which reads as progress reaching it
        drawStopIndicator = {},
    )
}

private val ReadProgressBarGap = 4.dp

private val ReadProgressBarHeight = 4.dp

/** How much taller a row is for its [DirectoryReadProgressBar]. */
val DirectoryReadProgressBarSpace = ReadProgressBarGap + ReadProgressBarHeight
