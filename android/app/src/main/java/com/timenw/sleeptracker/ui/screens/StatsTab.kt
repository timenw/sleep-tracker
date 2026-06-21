package com.timenw.sleeptracker.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.timenw.sleeptracker.data.model.DailySleepSummary
import com.timenw.sleeptracker.data.model.SleepMood
import com.timenw.sleeptracker.data.repository.SleepRepository
import com.timenw.sleeptracker.ui.components.SummaryCard
import com.timenw.sleeptracker.ui.theme.SleepDanger
import com.timenw.sleeptracker.ui.theme.SleepSafe
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsTab(
    weeklyData: List<DailySleepSummary>,
    monthlyData: List<DailySleepSummary>,
    moodAnalysis: List<SleepRepository.MoodTotal>
) {
    Column(modifier = Modifier.fillMaxSize()) {
        CenterAlignedTopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("数据统计", fontWeight = FontWeight.Bold)
                }
            }
        )

        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            item {
                val avgSleep = if (weeklyData.isNotEmpty()) weeklyData.map { it.totalSleepHours }.average().toFloat() else 0f
                val avgQuality = if (weeklyData.isNotEmpty()) weeklyData.map { it.avgQuality }.average().toFloat() else 0f
                val avgEff = if (weeklyData.isNotEmpty()) weeklyData.map { it.avgEfficiency }.average().toFloat() else 0f
                val targetMetDays = weeklyData.count { it.isTargetMet }

                Text("本周总览", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryCard(title = "平均睡眠", value = "${String.format("%.1f", avgSleep)}h", modifier = Modifier.weight(1f), emoji = "😴")
                    Spacer(modifier = Modifier.width(8.dp))
                    SummaryCard(title = "平均质量", value = "${String.format("%.1f", avgQuality)}⭐", modifier = Modifier.weight(1f), emoji = "✨")
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryCard(title = "平均效率", value = "${String.format("%.0f", avgEff)}%", modifier = Modifier.weight(1f), emoji = "📊")
                    Spacer(modifier = Modifier.width(8.dp))
                    SummaryCard(title = "达标天数", value = "${targetMetDays}天", modifier = Modifier.weight(1f), emoji = "✅")
                }
            }

            item {
                Text("本周睡眠趋势", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (weeklyData.all { it.totalSleepMinutes == 0 }) {
                            Text(text = "暂无数据，开始记录睡眠吧 😴", style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 24.dp))
                        } else {
                            SleepBarChart(weeklyData)
                        }
                    }
                }
            }

            item {
                Text("睡眠心情分析", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        if (moodAnalysis.isEmpty()) {
                            Text(text = "还没有睡眠记录", style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 16.dp))
                        } else {
                            moodAnalysis.forEach { mt ->
                                val mood = try { SleepMood.valueOf(mt.mood) } catch (e: Exception) { SleepMood.NORMAL }
                                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(text = "${mood.emoji} ${mood.displayName}", style = MaterialTheme.typography.bodyMedium)
                                    Text(text = "${mt.count}次 · 平均${String.format("%.1f", mt.avgSleepHours)}h",
                                        style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            item {
                Text("健康提示", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(8.dp))
                Card(modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f))) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("😴 健康睡眠建议：", fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("• 成人建议每晚 7-9 小时睡眠", style = MaterialTheme.typography.bodySmall)
                        Text("• 保持规律作息，每天同一时间入睡和起床", style = MaterialTheme.typography.bodySmall)
                        Text("• 睡前1小时避免使用电子设备", style = MaterialTheme.typography.bodySmall)
                        Text("• 卧室温度保持 18-22°C 最适宜睡眠", style = MaterialTheme.typography.bodySmall)
                        Text("• 避免睡前摄入咖啡因和酒精", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun SleepBarChart(data: List<DailySleepSummary>) {
    val maxSleep = data.maxOfOrNull { it.totalSleepHours } ?: 8f
    val dayFormatter = SimpleDateFormat("E", Locale.getDefault())

    Row(modifier = Modifier.fillMaxWidth().height(160.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
        data.forEach { summary ->
            val barHeight = (summary.totalSleepHours / maxSleep.coerceAtLeast(1f)).coerceIn(0f, 1f)
            val isMet = summary.isTargetMet
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom, modifier = Modifier.weight(1f)) {
                Text(text = "${String.format("%.1f", summary.totalSleepHours)}h", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Canvas(modifier = Modifier.fillMaxWidth(0.6f).height(100.dp)) {
                    val barWidth = size.width; val barH = size.height * barHeight
                    drawRect(color = if (isMet) SleepSafe else SleepDanger, topLeft = Offset(0f, size.height - barH),
                        size = androidx.compose.ui.geometry.Size(barWidth, barH))
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = try { dayFormatter.format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(summary.date) ?: Date()) } catch (e: Exception) { summary.date.takeLast(2) },
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
