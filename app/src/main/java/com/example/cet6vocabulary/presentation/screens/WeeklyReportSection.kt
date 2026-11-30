package com.example.cet6vocabulary.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.cet6vocabulary.data.model.shortDateLabel
import com.example.cet6vocabulary.data.model.weekdayLabel
import com.example.cet6vocabulary.presentation.model.WeeklyDay
import com.example.cet6vocabulary.presentation.model.WeeklyStudySummary
import com.example.cet6vocabulary.ui.components.CET6SectionTitle
import com.example.cet6vocabulary.ui.components.MaoDanCard
import com.example.cet6vocabulary.ui.theme.MaoDanDimens
import com.example.cet6vocabulary.ui.theme.MaoDanShapes

@Composable
fun MyWeeklySection(summary: WeeklyStudySummary, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MaoDanDimens.space12)
    ) {
        CET6SectionTitle("学习周报")
        MaoDanCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaoDanDimens.cardContent),
                verticalArrangement = Arrangement.spacedBy(MaoDanDimens.space16)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(MaoDanDimens.space4)) {
                        Text(
                            "最近 7 天",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "${shortDateLabel(summary.startDay)} – ${shortDateLabel(summary.endDay)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        "学习 ${summary.current.activeDays} 天",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaoDanDimens.space12)
                ) {
                    WeeklyMetric(
                        label = "学习词汇",
                        value = "${summary.current.studiedWords} 词",
                        change = summary.studiedWordsChange,
                        unit = "词",
                        modifier = Modifier.weight(1f)
                    )
                    WeeklyMetric(
                        label = "练习词汇",
                        value = "${summary.current.practisedWords} 词",
                        change = summary.practisedWordsChange,
                        unit = "词",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaoDanDimens.space12)
                ) {
                    WeeklyMetric(
                        label = "练习次数",
                        value = "${summary.current.practiceCount} 次",
                        change = summary.practiceCountChange,
                        unit = "次",
                        modifier = Modifier.weight(1f)
                    )
                    WeeklyMetric(
                        label = "正确率",
                        value = "${summary.current.accuracyPercent}%",
                        change = summary.accuracyChange,
                        unit = "个百分点",
                        modifier = Modifier.weight(1f)
                    )
                }
                if (summary.current.studiedWords == 0) {
                    Text(
                        "最近 7 天还没有学习记录。完成一个词的背诵或练习后，周报会在这里生成。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    WeeklyBars(summary.days)
                    WeeklyLegend()
                }
            }
        }
    }
}

@Composable
private fun WeeklyMetric(
    label: String,
    value: String,
    change: Int,
    unit: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MaoDanDimens.space4)
    ) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            weeklyChangeText(change, unit),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun weeklyChangeText(change: Int, unit: String): String = when {
    change > 0 -> "较前7天 ↑$change$unit"
    change < 0 -> "较前7天 ↓${-change}$unit"
    else -> "较前7天 持平"
}

@Composable
private fun WeeklyBars(days: List<WeeklyDay>, modifier: Modifier = Modifier) {
    val maxCount = days.maxOfOrNull { maxOf(it.studiedWords, it.practisedWords) } ?: 0
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MaoDanDimens.space4)
    ) {
        days.forEach { day ->
            val studiedHeight = if (maxCount == 0) 4.dp
            else (6 + 42 * day.studiedWords / maxCount).dp
            val practisedHeight = if (maxCount == 0) 4.dp
            else (6 + 42 * day.practisedWords / maxCount).dp
            Column(
                modifier = Modifier
                    .weight(1f)
                    .semantics(mergeDescendants = true) {
                        contentDescription = "${shortDateLabel(day.dayIndex)}，学习 ${day.studiedWords} 词，练习 ${day.practisedWords} 词"
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaoDanDimens.space4)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(studiedHeight)
                            .clip(MaoDanShapes.small)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(practisedHeight)
                            .clip(MaoDanShapes.small)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
                Text(
                    "${day.studiedWords}/${day.practisedWords}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (day.isToday) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    weekdayLabel(day.dayIndex),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (day.isToday) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun WeeklyLegend(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        WeeklyLegendSwatch(isPractice = false)
        Spacer(Modifier.width(MaoDanDimens.space4))
        Text(
            "学习",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(MaoDanDimens.space12))
        WeeklyLegendSwatch(isPractice = true)
        Spacer(Modifier.width(MaoDanDimens.space4))
        Text(
            "练习",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(MaoDanDimens.space12))
        Text(
            "每日数字：学习/练习",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun WeeklyLegendSwatch(isPractice: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(8.dp)
            .clip(MaoDanShapes.small)
            .background(
                if (isPractice) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
            )
    )
}
