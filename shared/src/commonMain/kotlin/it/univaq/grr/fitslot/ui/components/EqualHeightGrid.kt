package it.univaq.grr.fitslot.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Griglia responsive in cui ogni elemento ha la stessa altezza del più alto.
 *
 * L'altezza comune viene ricavata dalle intrinsic delle righe, così ogni
 * riga viene misurata una sola volta. Non è lazy: pensata per elenchi
 * piccoli, come le scorciatoie della Home.
 */
@Composable
fun <T> EqualHeightGrid(
    items: List<T>,
    minColumnWidth: Dp,
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 16.dp,
    verticalSpacing: Dp = 16.dp,
    maxColumns: Int = Int.MAX_VALUE,
    content: @Composable (T) -> Unit,
) {
    BoxWithConstraints(modifier) {
        val columns = ((maxWidth + horizontalSpacing) / (minColumnWidth + horizontalSpacing))
            .toInt().coerceIn(1, maxColumns)
        val rows = items.chunked(columns)

        Layout(
            modifier = Modifier.fillMaxWidth(),
            content = {
                rows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
                    ) {
                        rowItems.forEach { item ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                            ) {
                                content(item)
                            }
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            },
        ) { measurables, constraints ->
            val width = constraints.maxWidth

            // Altezza comune dalle intrinsic: nessun Measurable viene misurato due volte.
            val rowHeight = measurables.maxOfOrNull { it.maxIntrinsicHeight(width) } ?: 0

            // Unica misura: tutte le righe forzate all'altezza della più alta.
            val measuredRows = measurables.map {
                it.measure(Constraints.fixed(width, rowHeight))
            }

            val spacingPx = verticalSpacing.roundToPx()
            val totalHeight = measuredRows.size * rowHeight +
                (measuredRows.size - 1).coerceAtLeast(0) * spacingPx

            layout(width, totalHeight) {
                var y = 0
                measuredRows.forEach { row ->
                    row.placeRelative(0, y)
                    y += rowHeight + spacingPx
                }
            }
        }
    }
}
