package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ScoreRecord
import com.example.game.GameMode
import com.example.game.HighScoresUiState
import com.example.game.ScoreFilter
import com.example.game.ScoreSort
import com.example.ui.components.formatDuration
import com.example.ui.theme.handheldColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HighScoresScreen(
    uiState: HighScoresUiState,
    onFilterSelected: (ScoreFilter) -> Unit,
    onSortSelected: (ScoreSort) -> Unit,
    onRequestClear: () -> Unit,
    onDismissClear: () -> Unit,
    onConfirmClear: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.handheldColors

    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(colors.shellHighlight, colors.shellBody, colors.shellBodyLower)
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Top Console Shell Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("scores_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back_to_game),
                        tint = colors.shellSilkscreen
                    )
                }

                Text(
                    text = stringResource(R.string.scores_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.shellSilkscreen
                )

                IconButton(
                    onClick = onRequestClear,
                    enabled = uiState.totalRuns > 0,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("scores_clear_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_clear_scores),
                        tint = if (uiState.totalRuns > 0) {
                            colors.actionButtonPrimary
                        } else {
                            colors.shellDeepShadow.copy(alpha = 0.5f)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Recessed Slate Bezel + Green LCD Records Screen
            val bezelShape = RoundedCornerShape(
                topStart = 14.dp,
                topEnd = 14.dp,
                bottomStart = 14.dp,
                bottomEnd = 28.dp
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .shadow(elevation = 6.dp, shape = bezelShape)
                    .clip(bezelShape)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(colors.bezelSurface, colors.bezelSurfaceDark)
                        )
                    )
                    .padding(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.bezelInnerWell)
                    .padding(3.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(colors.lcdBase)
                    .padding(12.dp)
            ) {
                // Career Stats Summary Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LcdStatTile(
                        label = stringResource(R.string.scores_classic_best),
                        value = String.format(Locale.US, "%04d", uiState.classicBest),
                        modifier = Modifier.weight(1f)
                    )
                    LcdStatTile(
                        label = stringResource(R.string.scores_wrap_best),
                        value = String.format(Locale.US, "%04d", uiState.wrapBest),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LcdStatTile(
                        label = stringResource(R.string.scores_total_runs),
                        value = uiState.totalRuns.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    LcdStatTile(
                        label = stringResource(R.string.scores_max_length),
                        value = uiState.maxSnakeLength.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(thickness = 1.5.dp, color = colors.lcdDarkInk)
                Spacer(modifier = Modifier.height(10.dp))

                // Filter Chips (ALL / CLASSIC / WRAP) & Sort Toggle (TOP / RECENT)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        LcdFilterChip(
                            label = stringResource(R.string.mode_all),
                            selected = uiState.selectedFilter == ScoreFilter.ALL,
                            tag = "filter_all",
                            onClick = { onFilterSelected(ScoreFilter.ALL) }
                        )
                        LcdFilterChip(
                            label = stringResource(R.string.mode_classic),
                            selected = uiState.selectedFilter == ScoreFilter.CLASSIC,
                            tag = "filter_classic",
                            onClick = { onFilterSelected(ScoreFilter.CLASSIC) }
                        )
                        LcdFilterChip(
                            label = stringResource(R.string.mode_wrap),
                            selected = uiState.selectedFilter == ScoreFilter.WRAP_AROUND,
                            tag = "filter_wrap",
                            onClick = { onFilterSelected(ScoreFilter.WRAP_AROUND) }
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        LcdFilterChip(
                            label = stringResource(R.string.scores_sort_top),
                            selected = uiState.selectedSort == ScoreSort.TOP,
                            tag = "sort_top",
                            onClick = { onSortSelected(ScoreSort.TOP) }
                        )
                        LcdFilterChip(
                            label = stringResource(R.string.scores_sort_recent),
                            selected = uiState.selectedSort == ScoreSort.RECENT,
                            tag = "sort_recent",
                            onClick = { onSortSelected(ScoreSort.RECENT) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Score Records List or Empty State
                if (uiState.displayedRecords.isEmpty()) {
                    ScoresEmptyState(modifier = Modifier.weight(1f))
                } else {
                    val dateFormatter = remember {
                        SimpleDateFormat("MMM dd, HH:mm", Locale.getDefault())
                    }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("scores_list"),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(
                            items = uiState.displayedRecords,
                            key = { _, item -> item.id }
                        ) { index, record ->
                            ScoreRecordRow(
                                rank = index + 1,
                                record = record,
                                formattedDate = dateFormatter.format(Date(record.playedAtMillis))
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = onDismissClear,
            shape = RoundedCornerShape(12.dp),
            containerColor = colors.shellHighlight,
            titleContentColor = colors.lcdDarkInk,
            textContentColor = colors.bezelSurfaceDark,
            title = {
                Text(
                    text = stringResource(R.string.scores_clear_title),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.scores_clear_message),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = onConfirmClear,
                    modifier = Modifier.testTag("confirm_clear_scores_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_confirm_clear),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.actionButtonPrimary
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissClear) {
                    Text(
                        text = stringResource(R.string.action_cancel),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.shellSilkscreen
                    )
                }
            }
        )
    }
}

@Composable
private fun LcdStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.handheldColors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(colors.lcdBaseHighlight)
            .border(1.5.dp, colors.lcdDarkInk, RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.lcdMidInk,
            maxLines = 1
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = colors.lcdDarkInk,
            maxLines = 1
        )
    }
}

@Composable
private fun LcdFilterChip(
    label: String,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.handheldColors
    Box(
        modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) colors.lcdDarkInk else colors.lcdBaseHighlight)
            .border(1.dp, colors.lcdDarkInk, RoundedCornerShape(4.dp))
            .testTag(tag)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) colors.lcdBase else colors.lcdDarkInk,
            maxLines = 1
        )
    }
}

@Composable
private fun ScoreRecordRow(
    rank: Int,
    record: ScoreRecord,
    formattedDate: String
) {
    val colors = MaterialTheme.handheldColors
    val modeShort = if (GameMode.fromStorageKey(record.mode) == GameMode.CLASSIC) {
        stringResource(R.string.mode_classic)
    } else {
        stringResource(R.string.mode_wrap)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(4.dp))
            .background(colors.lcdBaseHighlight.copy(alpha = 0.7f))
            .border(1.dp, colors.lcdMidInk.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = String.format(Locale.US, "#%02d", rank),
            style = MaterialTheme.typography.titleSmall,
            color = colors.lcdMidInk,
            modifier = Modifier.width(38.dp)
        )

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = String.format(Locale.US, "%04d", record.score),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.lcdDarkInk
                )
                Box(
                    modifier = Modifier
                        .background(colors.lcdDarkInk, RoundedCornerShape(3.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = modeShort,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.lcdBase
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "LEN ${record.snakeLength} • ${formatDuration(record.durationSeconds)}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.lcdMidInk
            )
        }

        Text(
            text = formattedDate,
            style = MaterialTheme.typography.bodySmall,
            color = colors.lcdMidInk,
            textAlign = TextAlign.End
        )
    }
}

@Composable
private fun ScoresEmptyState(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.handheldColors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.EmojiEvents,
            contentDescription = null,
            tint = colors.lcdMidInk,
            modifier = Modifier.size(44.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = stringResource(R.string.scores_empty_title),
            style = MaterialTheme.typography.titleMedium,
            color = colors.lcdDarkInk,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.scores_empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.lcdMidInk,
            textAlign = TextAlign.Center
        )
    }
}
