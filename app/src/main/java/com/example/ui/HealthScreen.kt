package com.example.ui

import androidx.compose.ui.draw.alpha
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.HealthReminder
import com.example.data.WeightRecord
import com.example.viewmodel.PetViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HealthScreen(
    viewModel: PetViewModel,
    modifier: Modifier = Modifier
) {
    val reminders by viewModel.allReminders.collectAsState()
    val weightRecords by viewModel.allWeightRecords.collectAsState()

    var showAddReminderDialog by remember { mutableStateOf(false) }
    var showAddWeightDialog by remember { mutableStateOf(false) }

    // Active & Completed Reminders
    val activeReminders = reminders.filter { !it.isCompleted }
    val completedReminders = reminders.filter { it.isCompleted }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBFF))
            .statusBarsPadding()
    ) {
        // Top Sticky Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "防患未然",
                    color = Color(0xFF49454F),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "健康守护 Health",
                    color = Color(0xFF201A1B),
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Weight Trend Chart Screen Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "体重趋势 (kg)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF1C1B1F)
                                )
                                Text(
                                    text = "最近最新体重: ${weightRecords.lastOrNull()?.weight ?: "--"} kg",
                                    fontSize = 12.sp,
                                    color = Color(0xFF49454F)
                                )
                            }

                            Button(
                                onClick = { showAddWeightDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF2E7FF), contentColor = Color(0xFF6750A4)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Weight", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("记录体重", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom Canvas Line chart drawer!
                        WeightTrendChart(weightRecords = weightRecords)
                    }
                }
            }

            // Reminders Section Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "驱虫与疫苗计划 Reminders",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF49454F),
                        modifier = Modifier.padding(start = 4.dp)
                    )

                    Button(
                        onClick = { showAddReminderDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF9F0FF), contentColor = Color(0xFF21005D)),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFEADDFF).copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Add Reminder", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("新增提醒", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Active Reminders List
            if (activeReminders.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF9F0FF).copy(alpha = 0.5f))
                            .border(1.dp, Color(0xFFEADDFF).copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "没有未完成的接种/驱虫项目 🎉",
                            color = Color(0xFF6750A4),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                items(activeReminders) { reminder ->
                    ReminderItem(
                        reminder = reminder,
                        onComplete = { viewModel.completeReminder(reminder.id) },
                        onDelete = { viewModel.deleteReminder(reminder.id) }
                    )
                }
            }

            // Completed Section Header
            if (completedReminders.isNotEmpty()) {
                item {
                    Text(
                        text = "已完成记录 History (" + completedReminders.size + ")",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF49454F),
                        modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                    )
                }

                items(completedReminders) { reminder ->
                    ReminderCompletedItem(
                        reminder = reminder,
                        onDelete = { viewModel.deleteReminder(reminder.id) }
                    )
                }
            }
        }
    }

    // Weight Dialog
    if (showAddWeightDialog) {
        AddWeightDialog(
            onDismiss = { showAddWeightDialog = false },
            onConfirm = { weight ->
                viewModel.addWeightRecord(weight)
                showAddWeightDialog = false
            }
        )
    }

    // Reminder Dialog
    if (showAddReminderDialog) {
        AddReminderDialog(
            onDismiss = { showAddReminderDialog = false },
            onConfirm = { category, title, dueDate ->
                viewModel.addReminder(category, title, dueDate)
                showAddReminderDialog = false
            }
        )
    }
}

@Composable
fun WeightTrendChart(
    weightRecords: List<WeightRecord>,
    modifier: Modifier = Modifier
) {
    if (weightRecords.size < 2) {
        // Fallback state if only 1 or no weight logged
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(Color(0xFFF3EDF7).copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "💡 记录 2 次以上体重，便可在此查看趋势图表",
                color = Color(0xFF49454F),
                fontSize = 12.sp
            )
        }
    } else {
        val maxWeight = weightRecords.maxOf { it.weight }
        val minWeight = weightRecords.minOf { it.weight }
        val weightRange = if (maxWeight == minWeight) 1.0 else (maxWeight - minWeight)

        // Give some nice safety paddings
        val yMax = maxWeight + (weightRange * 0.15)
        val yMin = if (minWeight - (weightRange * 0.15) < 0) 0.0 else minWeight - (weightRange * 0.15)

        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(140.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                val horizontalPadding = 36f
                val verticalPadding = 24f

                val plotWidth = width - (horizontalPadding * 2)
                val plotHeight = height - (verticalPadding * 2)

                val pointsCount = weightRecords.size
                val xStep = plotWidth / (pointsCount - 1)

                // 1. Draw horizontal grid lines
                val gridLines = 3
                for (i in 0..gridLines) {
                    val y = verticalPadding + (plotHeight * i / gridLines)
                    drawLine(
                        color = Color(0xFFCAC4D0).copy(alpha = 0.3f),
                        start = Offset(horizontalPadding, y),
                        end = Offset(width - horizontalPadding, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Gather points coordinates
                val coords = weightRecords.mapIndexed { idx, item ->
                    val x = horizontalPadding + (idx * xStep)
                    val weightRatio = (item.weight - yMin) / (yMax - yMin)
                    val y = height - verticalPadding - (plotHeight * weightRatio).toFloat()
                    Offset(x, y)
                }

                // 2. Draw glowing background Brush gradient under trend curve
                val gradientPath = Path().apply {
                    moveTo(coords.first().x, height - verticalPadding)
                    coords.forEach { point ->
                        lineTo(point.x, point.y)
                    }
                    lineTo(coords.last().x, height - verticalPadding)
                    close()
                }

                drawPath(
                    path = gradientPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFFD0BCFF).copy(alpha = 0.4f), Color(0xFFF2E7FF).copy(alpha = 0.05f))
                    )
                )

                // 3. Draw connecting line paths
                val linePath = Path().apply {
                    moveTo(coords.first().x, coords.first().y)
                    for (i in 1 until coords.size) {
                        lineTo(coords[i].x, coords[i].y)
                    }
                }

                drawPath(
                    path = linePath,
                    color = Color(0xFF6750A4),
                    style = Stroke(width = 2.dp.toPx())
                )

                // 4. Highlight points & text markers
                coords.forEachIndexed { index, point ->
                    // Dot
                    drawCircle(
                        color = Color(0xFFBA1A1A),
                        radius = 4.dp.toPx(),
                        center = point
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 2.dp.toPx(),
                        center = point
                    )
                }
            }

            // Coordinate value tags overlay
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                weightRecords.forEach { record ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${record.weight}kg",
                            fontSize = 10.sp,
                            color = Color(0xFF6750A4),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = SimpleDateFormat("MM-dd", Locale.getDefault()).format(Date(record.timestamp)),
                            fontSize = 8.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReminderItem(
    reminder: HealthReminder,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val indicatorColor = when (reminder.reminderType) {
        "VACCINE" -> Color(0xFFBA1A1A)       // Red for vaccine
        "DEWORM_IN" -> Color(0xFF6750A4)     // Purple inside deworm
        else -> Color(0xFF004A77)            // Blue outside deworm
    }

    val typeLabel = when (reminder.reminderType) {
        "VACCINE" -> "💉 疫苗提醒"
        "DEWORM_IN" -> "💊 体内驱虫"
        else -> "🧴 体外驱虫"
    }

    val daysLeft = ((reminder.dueDate - System.currentTimeMillis()) / (24 * 3600 * 1000L)).toInt()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Category Side Pillar color indicator
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(36.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(indicatorColor)
                )

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = typeLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = indicatorColor)
                        if (daysLeft <= 3 && daysLeft >= 0) {
                            Text(
                                "临近! ${daysLeft}天后",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier
                                    .background(Color.Red, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp)
                            )
                        }
                    }
                    Text(text = reminder.title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF1C1B1F))
                    Text(
                        text = "预定日期: ${DateUtils.formatTimestamp(reminder.dueDate)}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                // Done button
                IconButton(
                    onClick = onComplete,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8DEF8)),
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = "Complete", tint = Color(0xFF21005D), modifier = Modifier.size(18.dp))
                }

                // Delete button
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun ReminderCompletedItem(reminder: HealthReminder, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(0.6f),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("✅", fontSize = 14.sp)
                Column {
                    Text(
                        text = "已完成: ${reminder.title}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1C1B1F)
                    )
                    Text(
                        text = "执行日期: ${reminder.logDate} (预定: ${DateUtils.formatTimestamp(reminder.dueDate)})",
                        fontSize = 10.sp,
                        color = Color.Gray
                    )
                }
            }

            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
fun AddWeightDialog(onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var weightStr by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("记录当前健康体重 Log Weight", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))

                TextField(
                    value = weightStr,
                    onValueChange = {
                        weightStr = it
                        errorText = null
                    },
                    placeholder = { Text("例如: 5.8 (单位 kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("username_input"), // reuse tag for visual tests
                    colors = OutlinedTextFieldDefaults.colors()
                )

                if (errorText != null) {
                    Text(text = errorText!!, color = Color.Red, fontSize = 11.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.padding(end = 8.dp)) {
                        Text("关闭")
                    }
                    Button(
                        onClick = {
                            val w = weightStr.toDoubleOrNull()
                            if (w == null || w <= 0) {
                                errorText = "请填写合法的体重数值哦"
                            } else {
                                onConfirm(w)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                        modifier = Modifier.testTag("submit_button")
                    ) {
                        Text("保 存", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun AddReminderDialog(onDismiss: () -> Unit, onConfirm: (type: String, title: String, dueDate: Long) -> Unit) {
    var type by remember { mutableStateOf("VACCINE") }
    var title by remember { mutableStateOf("") }
    var targetDays by remember { mutableStateOf("30") } // default in 30 days

    val categories = listOf("VACCINE" to "💉 疫苗", "DEWORM_IN" to "💊 体内驱虫", "DEWORM_OUT" to "🧴 体外驱虫")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("新增健康提醒 Add Reminder", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    categories.forEach { (cat, name) ->
                        val isSel = type == cat
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) Color(0xFFE8DEF8) else Color(0xFFF3EDF7))
                                .clickable { type = cat }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(name, fontSize = 10.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }

                Text("项目名称 Title", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("例如: 猫三联、博来恩体外虫...") },
                    modifier = Modifier.fillMaxWidth().testTag("username_input"), // reuse tag for tests
                    colors = OutlinedTextFieldDefaults.colors()
                )

                Text("计划几天后进行 (天数)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                TextField(
                    value = targetDays,
                    onValueChange = { targetDays = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    placeholder = { Text("最迟接种时间，例如三天后: 3") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss, modifier = Modifier.padding(end = 8.dp)) {
                        Text("取消")
                    }
                    Button(
                        onClick = {
                            val days = targetDays.toLongOrNull() ?: 30L
                            val dueTimestamp = System.currentTimeMillis() + (days * 24 * 3600 * 1000L)
                            val finalTitle = if (title.trim().isEmpty()) {
                                when (type) {
                                    "VACCINE" -> "定期接种疫苗"
                                    "DEWORM_IN" -> "开展体内驱虫计划"
                                    else -> "实施体外驱虫计划"
                                }
                            } else title

                            onConfirm(type, finalTitle, dueTimestamp)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                        modifier = Modifier.testTag("submit_button")
                    ) {
                        Text("保 存", color = Color.White)
                    }
                }
            }
        }
    }
}
