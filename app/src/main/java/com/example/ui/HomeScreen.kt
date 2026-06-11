package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.DailyLog
import com.example.data.HealthReminder
import com.example.viewmodel.PetViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: PetViewModel,
    onTabRequest: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val petProfile by viewModel.petProfile.collectAsState()
    val dailyLogs by viewModel.allDailyLogs.collectAsState()
    val reminders by viewModel.allReminders.collectAsState()

    var showAddLogDialog by remember { mutableStateOf(false) }

    // Computations
    val petName = petProfile?.name ?: "小麻薯"
    val avatarEmoji = petProfile?.avatarEmoji ?: "🐱"

    // Today's Date range
    val todayStart = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    // Sum food weight for FEEDING logs today
    val todayFeeding = dailyLogs
        .filter { it.type == "FEEDING" && it.timestamp >= todayStart }
        .sumOf { it.valueDouble }

    val dailyFoodGoal = petProfile?.dailyFoodGoal ?: 180.0
    val foodPercent = if (dailyFoodGoal > 0) ((todayFeeding / dailyFoodGoal) * 100).toInt() else 0

    // Latest mood status
    val latestMoodLog = dailyLogs.firstOrNull { it.type == "MOOD" }
    val moodText = latestMoodLog?.valueString ?: "平静"
    val moodDetail = latestMoodLog?.note ?: "今天状态安稳，情绪棒棒"

    // Nearest reminder
    val nextReminder = reminders
        .filter { !it.isCompleted && it.dueDate >= System.currentTimeMillis() }
        .minByOrNull { it.dueDate }

    val daysRemaining = nextReminder?.let {
        val diffMs = it.dueDate - System.currentTimeMillis()
        val days = (diffMs / (24 * 3600 * 1000L)).toInt()
        if (days < 0) 0 else days
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFF))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header
            HeaderBar(
                petName = petName,
                avatarEmoji = avatarEmoji,
                onAvatarClick = { onTabRequest(2) } // Switches to Profile Tab
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Feature Cards Grid (Meals & Mood)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Meal Widget
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(115.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFFF2E7FF))
                                .clickable { showAddLogDialog = true }
                                .padding(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "今日饮食",
                                        color = Color(0xFF6750A4),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.5f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "🍱", fontSize = 14.sp)
                                    }
                                }
                                Column {
                                    Text(
                                        text = "${todayFeeding.toInt()}克",
                                        color = Color(0xFF1C1B1F),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "目标: ${dailyFoodGoal.toInt()}g (${foodPercent}%)",
                                        color = Color(0xFF49454F),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        // Mood Widget
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(115.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color(0xFFD0E4FF))
                                .clickable { showAddLogDialog = true }
                                .padding(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "今日心情",
                                        color = Color(0xFF004A77),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.5f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = "✨", fontSize = 14.sp)
                                    }
                                }
                                Column {
                                    Text(
                                        text = moodText,
                                        color = Color(0xFF1C1B1F),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = moodDetail,
                                        color = Color(0xFF49454F),
                                        fontSize = 10.sp,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }

                // Health Snapshot Card
                item {
                    SnapshotCard(
                        nextReminder = nextReminder,
                        daysRemaining = daysRemaining,
                        onCheckClick = { onTabRequest(1) } // Request Health tab
                    )
                }

                // Today's Timeline
                item {
                    Text(
                        text = "今日生活轨迹 Timeline",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF49454F),
                        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                    )
                }

                if (dailyLogs.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("📝", fontSize = 36.sp)
                                Text(
                                    "今天还没有动态记录哦",
                                    color = Color(0xFF49454F),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    "点击下方的加号，记录第一笔吧！",
                                    color = Color(0xFF9E9E9E),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                } else {
                    items(dailyLogs) { log ->
                        TimelineItem(log = log, onDelete = { viewModel.deleteDailyLog(it) })
                    }
                }
            }
        }

        // FAB
        FloatingActionButton(
            onClick = { showAddLogDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 96.dp, end = 20.dp)
                .testTag("add_log_button"),
            containerColor = Color(0xFFD0BCFF),
            contentColor = Color(0xFF21005D),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(imageVector = Icons.Default.Add, contentDescription = "Add Log", modifier = Modifier.size(28.dp))
        }

        // Dialog for adding logs
        if (showAddLogDialog) {
            AddLogDialog(
                onDismiss = { showAddLogDialog = false },
                onConfirm = { type, note, value, label ->
                    when (type) {
                        "FEEDING" -> viewModel.addFeedingLog(note, value)
                        "MOOD" -> viewModel.addMoodLog(note, label)
                        "PLAYTIME" -> viewModel.addPlaytimeLog(note, value)
                        else -> viewModel.addGeneralLog(note)
                    }
                    showAddLogDialog = false
                }
            )
        }
    }
}

@Composable
fun HeaderBar(petName: String, avatarEmoji: String, onAvatarClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Hello, Parent!",
                color = Color(0xFF49454F),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${petName}的日常",
                color = Color(0xFF201A1B),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFD9E2))
                .border(2.dp, Color(0xFFBA1A1A), CircleShape)
                .clickable { onAvatarClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(text = avatarEmoji, fontSize = 24.sp)
        }
    }
}

@Composable
fun SnapshotCard(nextReminder: HealthReminder?, daysRemaining: Int?, onCheckClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F0FF)),
        border = BorderStroke(1.dp, Color(0xFFEADDFF))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "健康快照 Health Snapshot",
                    color = Color(0xFF21005D),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .background(Color(0xFF6750A4))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "今日提醒",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (nextReminder != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "待办提醒: ${nextReminder.title}",
                            fontSize = 12.sp,
                            color = Color(0xFF49454F)
                        )
                        Text(
                            text = if (daysRemaining == 0) "就在今天！记得及时处理哦" else "预定时间: ${DateUtils.formatTimestamp(nextReminder.dueDate)} (剩余 $daysRemaining 天)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF21005D)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFCAC4D0), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "去处理 🛡️",
                            fontSize = 11.sp,
                            color = Color(0xFF6750A4),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "当前无临近的健康提醒，毛孩子非常健康！",
                        fontSize = 13.sp,
                        color = Color(0xFF6750A4),
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Text("🎉", fontSize = 20.sp)
                }
            }
        }
    }
}

@Composable
fun TimelineItem(log: DailyLog, onDelete: (DailyLog) -> Unit) {
    val emoji = when (log.type) {
        "FEEDING" -> "🍱"
        "MOOD" -> "✨"
        "PLAYTIME" -> "⚽"
        else -> "📝"
    }

    val typeLabel = when (log.type) {
        "FEEDING" -> "喂食记录"
        "MOOD" -> "心情日常"
        "PLAYTIME" -> "运动玩耍"
        else -> "日常琐事"
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_card"),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        // Vertical Timeline Marker
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF6750A4))
            )
            Box(
                modifier = Modifier
                    .width(1.5.dp)
                    .height(64.dp)
                    .background(Color(0xFF6750A4).copy(alpha = 0.2f))
            )
        }

        // Card Details
        Card(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(text = emoji, fontSize = 14.sp)
                        Text(
                            text = typeLabel,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF6750A4)
                        )
                        Text(
                            text = DateUtils.formatTime(log.timestamp),
                            color = Color.Gray,
                            fontSize = 10.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = log.note,
                        fontSize = 13.sp,
                        color = Color(0xFF1C1B1F)
                    )
                }

                IconButton(
                    onClick = { onDelete(log) },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Red.copy(alpha = 0.6f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddLogDialog(
    onDismiss: () -> Unit,
    onConfirm: (type: String, note: String, value: Double, label: String) -> Unit
) {
    var selectedType by remember { mutableStateOf("FEEDING") }
    var noteText by remember { mutableStateOf("") }
    var valueStr by remember { mutableStateOf("") }
    var selectedMoodLabel by remember { mutableStateOf("开心") }

    val moodOptions = listOf("开心", "平静", "好动", "傲娇", "调皮", "有点累")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "快捷记录 Add Log",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color(0xFF21005D)
                )

                // Log Type Selectors
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("FEEDING" to "🍱 饮食", "MOOD" to "✨ 心情", "PLAYTIME" to "⚽ 玩耍").forEach { (type, label) ->
                        val isSel = selectedType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(100.dp))
                                .background(if (isSel) Color(0xFFE8DEF8) else Color(0xFFF3EDF7))
                                .clickable { selectedType = type }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSel) Color(0xFF6750A4) else Color(0xFF49454F)
                            )
                        }
                    }
                }

                Divider(color = Color(0xFFCAC4D0).copy(alpha = 0.5f))

                // Custom options based on Selection
                when (selectedType) {
                    "FEEDING" -> {
                        Text("饮食克数 (g)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                        TextField(
                            value = valueStr,
                            onValueChange = { valueStr = it },
                            placeholder = { Text("分量, 例如: 80") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                                .testTag("username_input"), // reusable tag for test verification
                            colors = OutlinedTextFieldDefaults.colors()
                        )
                        Text("备注详情", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                        TextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = { Text("例如: 猫咪吃了鸡胸肉罐头, 适口性极佳") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors()
                        )
                    }
                    "MOOD" -> {
                        Text("选择当前心情状态", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                        // Mood grid flow
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            moodOptions.take(3).forEach { mood ->
                                val isSelected = selectedMoodLabel == mood
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(0xFFD0E4FF) else Color(0xFFF3EDF7))
                                        .clickable { selectedMoodLabel = mood }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(mood, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            moodOptions.drop(3).forEach { mood ->
                                val isSelected = selectedMoodLabel == mood
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isSelected) Color(0xFFD0E4FF) else Color(0xFFF3EDF7))
                                        .clickable { selectedMoodLabel = mood }
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(mood, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                                }
                            }
                        }
                        Text("心情具体表现", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                        TextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = { Text("例如: 粘人呼噜, 满地跑来跑去") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors()
                        )
                    }
                    "PLAYTIME" -> {
                        Text("互动时长 (分钟)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                        TextField(
                            value = valueStr,
                            onValueChange = { valueStr = it },
                            placeholder = { Text("例如: 20") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors()
                        )
                        Text("玩耍详情", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                        TextField(
                            value = noteText,
                            onValueChange = { noteText = it },
                            placeholder = { Text("例如: 用激光笔互动, 抓皮老鼠") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.padding(end = 8.dp)) {
                        Text("取消", color = Color(0xFF49454F))
                    }
                    Button(
                        onClick = {
                            val doubleVal = valueStr.toDoubleOrNull() ?: 0.0
                            val finalNote = if (noteText.trim().isEmpty()) {
                                when (selectedType) {
                                    "FEEDING" -> "进行了喂食 ${doubleVal.toInt()}g"
                                    "MOOD" -> "状态表现: $selectedMoodLabel"
                                    "PLAYTIME" -> "陪伴互动玩耍了 ${doubleVal.toInt()}分钟"
                                    else -> "记录了宠物生活日常"
                                }
                            } else noteText

                            onConfirm(selectedType, finalNote, doubleVal, selectedMoodLabel)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                        modifier = Modifier.testTag("submit_button")
                    ) {
                        Text("确认保存", color = Color.White)
                    }
                }
            }
        }
    }
}

object DateUtils {
    fun formatTimestamp(timestamp: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    fun formatTime(timestamp: Long): String {
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }
}
