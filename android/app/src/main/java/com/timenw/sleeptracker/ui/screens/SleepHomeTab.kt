package com.timenw.sleeptracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.timenw.sleeptracker.data.model.*
import com.timenw.sleeptracker.ui.components.SleepProgressRing
import com.timenw.sleeptracker.ui.components.EmptyStateView
import com.timenw.sleeptracker.ui.components.SummaryCard
import com.timenw.sleeptracker.ui.theme.SleepDanger
import com.timenw.sleeptracker.ui.theme.SleepWarning
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepHomeTab(
    summary: DailySleepSummary,
    targetHours: Float,
    records: List<SleepRecord>,
    onAddRecord: (SleepRecord) -> Unit,
    onRemoveRecord: (Long) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val formatter = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("😴", fontSize = 24.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("睡了么", fontWeight = FontWeight.Bold)
                }
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    SleepProgressRing(
                        progress = summary.totalSleepHours / targetHours,
                        sleepHours = summary.totalSleepHours,
                        targetHours = targetHours,
                        size = 160, strokeWidth = 12
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "睡眠效率 ${String.format("%.0f", summary.avgEfficiency)}% · 深睡 ${summary.avgDeepSleep}%",
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (!summary.isTargetMet && summary.totalSleepMinutes > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "⚠️ 未达到目标睡眠时长", style = MaterialTheme.typography.labelMedium, color = SleepDanger)
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryCard(title = "睡眠时长", value = "${String.format("%.1f", summary.totalSleepHours)}h", modifier = Modifier.weight(1f), emoji = "😴")
                    Spacer(modifier = Modifier.width(8.dp))
                    SummaryCard(title = "午睡", value = "${summary.totalNapMinutes}min", modifier = Modifier.weight(1f), emoji = "☀️")
                    Spacer(modifier = Modifier.width(8.dp))
                    SummaryCard(title = "质量", value = "${String.format("%.1f", summary.avgQuality)}⭐", modifier = Modifier.weight(1f), emoji = "✨")
                }
            }

            item {
                FilledTonalButton(onClick = { showAddDialog = true }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("记录睡眠")
                }
            }

            item { Text("睡眠记录", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold) }

            if (records.isEmpty()) {
                item { EmptyStateView(emoji = "😴", title = "还没有睡眠记录", subtitle = "点击上方按钮，开始记录你的睡眠吧") }
            } else {
                items(records.reversed(), key = { it.id }) { record ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(text = record.mood.emoji, fontSize = 24.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = "${record.bedTime} → ${record.wakeTime}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    Text(text = "${String.format("%.1f", record.totalSleepHours())}h · 效率 ${String.format("%.0f", record.sleepEfficiency())}% · ${record.mood.displayName}",
                                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row {
                                    repeat(5) { i ->
                                        Text(text = if (i < record.sleepQuality) "★" else "☆",
                                            color = if (i < record.sleepQuality) SleepWarning else MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                                    }
                                }
                                IconButton(onClick = { onRemoveRecord(record.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "删除", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                            if (record.factors.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    record.factors.take(5).forEach { factor ->
                                        SuggestionChip(
                                            onClick = {},
                                            label = { Text("${factor.emoji} ${factor.displayName}", style = MaterialTheme.typography.labelSmall) },
                                            modifier = Modifier.height(28.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    if (showAddDialog) {
        SleepRecordDialog(onDismiss = { showAddDialog = false }, onSave = { record -> onAddRecord(record); showAddDialog = false })
    }
}

@Composable
fun SleepRecordDialog(onDismiss: () -> Unit, onSave: (SleepRecord) -> Unit) {
    var bedTime by remember { mutableStateOf("22:30") }
    var sleepTime by remember { mutableStateOf("23:00") }
    var wakeTime by remember { mutableStateOf("07:00") }
    var getUpTime by remember { mutableStateOf("07:30") }
    var quality by remember { mutableIntStateOf(3) }
    var mood by remember { mutableStateOf(SleepMood.NORMAL) }
    var napMinutes by remember { mutableStateOf("") }
    var selectedFactors by remember { mutableStateOf(setOf<SleepFactor>()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("记录睡眠") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = bedTime, onValueChange = { bedTime = it }, label = { Text("上床时间") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = sleepTime, onValueChange = { sleepTime = it }, label = { Text("入睡时间") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = wakeTime, onValueChange = { wakeTime = it }, label = { Text("醒来时间") }, modifier = Modifier.weight(1f), singleLine = true)
                    OutlinedTextField(value = getUpTime, onValueChange = { getUpTime = it }, label = { Text("起床时间") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                Text("睡眠质量", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(5) { i ->
                        FilterChip(selected = quality == i + 1, onClick = { quality = i + 1 }, label = { Text("${i + 1}⭐") })
                    }
                }
                Text("醒来心情", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SleepMood.values().forEach { m ->
                        FilterChip(selected = mood == m, onClick = { mood = m }, label = { Text("${m.emoji} ${m.displayName}") })
                    }
                }
                OutlinedTextField(value = napMinutes, onValueChange = { napMinutes = it.filter { c -> c.isDigit() } }, label = { Text("午睡分钟 (可选)") }, singleLine = true)
                Text("影响因素", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    SleepFactor.values().filter { it != SleepFactor.NONE }.take(5).forEach { factor ->
                        FilterChip(
                            selected = selectedFactors.contains(factor),
                            onClick = { selectedFactors = if (selectedFactors.contains(factor)) selectedFactors - factor else selectedFactors + factor },
                            label = { Text("${factor.emoji}", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(SleepRecord(
                    bedTime = bedTime, sleepTime = sleepTime, wakeTime = wakeTime, getUpTime = getUpTime,
                    sleepQuality = quality, mood = mood, napMinutes = napMinutes.toIntOrNull() ?: 0,
                    factors = selectedFactors.toList()
                ))
            }) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}
