package com.example.ui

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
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
import com.example.data.LedgerRecord
import com.example.data.PetProfile
import com.example.viewmodel.PetViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(
    viewModel: PetViewModel,
    modifier: Modifier = Modifier
) {
    val petProfileState by viewModel.petProfile.collectAsState()
    val ledgerRecords by viewModel.allLedgerRecords.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showAddLedgerDialog by remember { mutableStateOf(false) }

    // Safe Profile Fallbacks
    val pet = petProfileState ?: PetProfile(id = 1)

    // Ledger Computations
    val totalExpense = ledgerRecords.sumOf { it.amount }
    val categoryTotals = ledgerRecords.groupBy { it.category }
        .mapValues { (_, records) -> records.sumOf { it.amount } }

    val categories = listOf("食品", "玩具", "医疗", "日用品", "其他")
    val categoryColors = mapOf(
        "食品" to Color(0xFF6750A4),   // Amethyst
        "玩具" to Color(0xFF004A77),   // Royal
        "医疗" to Color(0xFFBA1A1A),   // Crimson
        "日用品" to Color(0xFFE2C432), // Ochre yellow
        "其他" to Color(0xFF49454F)    // Slate
    )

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
                    text = "爱宠档案",
                    color = Color(0xFF49454F),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${pet.name} 的资料 Profile",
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
            // Profile Card (档案卡)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF2E7FF)), // Lavendar
                    border = BorderStroke(1.dp, Color(0xFFEADDFF))
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                        .border(2.dp, Color(0xFFBA1A1A), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = pet.avatarEmoji, fontSize = 36.sp)
                                }

                                Column {
                                    Text(
                                        text = pet.name,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF21005D)
                                    )
                                    Text(
                                        text = "${pet.animalType} · ${pet.breed}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF6750A4)
                                    )
                                }
                            }

                            IconButton(
                                onClick = { showEditProfileDialog = true },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.5f))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Profile",
                                    tint = Color(0xFF21005D),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color(0xFFEADDFF).copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Multi Info Rows
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("生 日 Birthday", fontSize = 10.sp, color = Color(0xFF6750A4), fontWeight = FontWeight.Bold)
                                Text(pet.birthday, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "年龄: ${getAgeString(pet.birthday)}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF49454F)
                                )
                            }

                            Column {
                                Text("目标体重 Goal", fontSize = 10.sp, color = Color(0xFF6750A4), fontWeight = FontWeight.Bold)
                                Text("${pet.targetWeight} kg", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("预估正常体型", fontSize = 11.sp, color = Color(0xFF49454F))
                            }

                            Column {
                                Text("目标零食 Goal", fontSize = 10.sp, color = Color(0xFF6750A4), fontWeight = FontWeight.Bold)
                                Text("${pet.dailyFoodGoal.toInt()} g/天", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text("推荐分量目标", fontSize = 11.sp, color = Color(0xFF49454F))
                            }
                        }
                    }
                }
            }

            // Ledger Card (账本统计卡片)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "日常账本 Ledger Statistics",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF1C1B1F)
                                )
                                Text(
                                    text = "累计支出: ¥${String.format("%.2f", totalExpense)}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFBA1A1A)
                                )
                            }

                            Button(
                                onClick = { showAddLedgerDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD0E4FF), contentColor = Color(0xFF004A77)),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Expense", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("记账", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Visual Category segmented bars
                        if (totalExpense > 0) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            ) {
                                categories.forEach { cat ->
                                    val catAmount = categoryTotals[cat] ?: 0.0
                                    if (catAmount > 0) {
                                        val weight = (catAmount / totalExpense).toFloat()
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .weight(weight)
                                                .background(categoryColors[cat] ?: Color.Gray)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Color Legend Metrics
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                categories.forEach { cat ->
                                    val amt = categoryTotals[cat] ?: 0.0
                                    val percent = (amt / totalExpense * 100).toInt()
                                    if (amt > 0) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(categoryColors[cat] ?: Color.Gray)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "$cat: ¥${amt.toInt()} ($percent%)",
                                                fontSize = 10.sp,
                                                color = Color(0xFF49454F),
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .background(Color(0xFFF3EDF7).copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("💡 还没有记账哦，开始添加第一笔花销吧！", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            }

            // Recent ledger items list
            item {
                Text(
                    text = "最近支出明细 Spendings History",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF49454F),
                    modifier = Modifier.padding(start = 4.dp, top = 8.dp)
                )
            }

            if (ledgerRecords.isEmpty()) {
                item {
                    Text(
                        text = "暂无支出流水记录",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            } else {
                items(ledgerRecords) { record ->
                    LedgerItem(
                        record = record,
                        color = categoryColors[record.category] ?: Color.Gray,
                        onDelete = { viewModel.deleteLedgerRecord(it) }
                    )
                }
            }
        }
    }

    // Edit profile dialog
    if (showEditProfileDialog) {
        EditProfileDialog(
            currentProfile = pet,
            onDismiss = { showEditProfileDialog = false },
            onConfirm = { name, breed, animalType, birthday, targetW, dailyFood, emoji ->
                viewModel.updateProfile(name, breed, animalType, birthday, targetW, dailyFood, emoji)
                showEditProfileDialog = false
            }
        )
    }

    // Add ledger dialog
    if (showAddLedgerDialog) {
        AddLedgerDialog(
            categories = categories,
            onDismiss = { showAddLedgerDialog = false },
            onConfirm = { cat, amt, note ->
                viewModel.addLedgerRecord(cat, amt, note)
                showAddLedgerDialog = false
            }
        )
    }
}

@Composable
fun LedgerItem(record: LedgerRecord, color: Color, onDelete: (LedgerRecord) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_item_card"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.4f))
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
                // Circular Categorization Tag
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = record.category.substring(0, 1), color = color, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Column {
                    Text(text = record.note, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1C1B1F))
                    Text(
                        text = "时间: ${DateUtils.formatTimestamp(record.timestamp)} · 类型: ${record.category}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "¥${String.format("%.2f", record.amount)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFFBA1A1A)
                )

                IconButton(onClick = { onDelete(record) }, modifier = Modifier.size(28.dp)) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray.copy(alpha = 0.6f), modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
fun EditProfileDialog(
    currentProfile: PetProfile,
    onDismiss: () -> Unit,
    onConfirm: (name: String, breed: String, animalType: String, birthday: String, targetW: Double, foodGoal: Double, avatar: String) -> Unit
) {
    var name by remember { mutableStateOf(currentProfile.name) }
    var breed by remember { mutableStateOf(currentProfile.breed) }
    var animalType by remember { mutableStateOf(currentProfile.animalType) }
    var birthday by remember { mutableStateOf(currentProfile.birthday) }
    var targetWStr by remember { mutableStateOf(currentProfile.targetWeight.toString()) }
    var dailyFoodStr by remember { mutableStateOf(currentProfile.dailyFoodGoal.toInt().toString()) }
    var avatar by remember { mutableStateOf(currentProfile.avatarEmoji) }

    val emojis = listOf("🐱", "🐶", "🐰", "🐹", "🦜", "🦎", "🦊", "🐷", "🐻")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("编辑宠物生活档案 Edit Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))

                // Emoji selectors
                Text("选择头像 Emoji Icon", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    emojis.forEach { e ->
                        val isSel = avatar == e
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isSel) Color(0xFFFFD9E2) else Color(0xFFF3EDF7))
                                .border(if (isSel) 1.5.dp else 0.dp, Color(0xFFBA1A1A), CircleShape)
                                .clickable { avatar = e },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(e, fontSize = 18.sp)
                        }
                    }
                }

                Text("宠物昵称 Name", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                TextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("例如: 小马薯") },
                    modifier = Modifier.fillMaxWidth().testTag("username_input"), // reuse tag
                    colors = OutlinedTextFieldDefaults.colors()
                )

                Text("宠物类别 Type", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf("猫咪", "狗狗", "其他宝贝").forEach { type ->
                        val isSel = animalType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) Color(0xFFE8DEF8) else Color(0xFFF3EDF7))
                                .clickable { animalType = type }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(type, fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }

                Text("品种 Breed", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                TextField(
                    value = breed,
                    onValueChange = { breed = it },
                    placeholder = { Text("例如: 英国短毛猫") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors()
                )

                Text("出生日期 Birthday", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                TextField(
                    value = birthday,
                    onValueChange = { birthday = it },
                    placeholder = { Text("例如: 2025-06-11") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("标准健康体重 (kg)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                        TextField(
                            value = targetWStr,
                            onValueChange = { targetWStr = it },
                            placeholder = { Text("6.0") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors()
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text("每日目标饮食 (g)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                        TextField(
                            value = dailyFoodStr,
                            onValueChange = { dailyFoodStr = it },
                            placeholder = { Text("180") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                        Text("取消")
                    }
                    Button(
                        onClick = {
                            val targetW = targetWStr.toDoubleOrNull() ?: currentProfile.targetWeight
                            val foodGoal = dailyFoodStr.toDoubleOrNull() ?: currentProfile.dailyFoodGoal
                            onConfirm(name, breed, animalType, birthday, targetW, foodGoal, avatar)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                        modifier = Modifier.testTag("submit_button")
                    ) {
                        Text("保存信息", color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun AddLedgerDialog(
    categories: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (category: String, amount: Double, note: String) -> Unit
) {
    var selectedCat by remember { mutableStateOf("食品") }
    var amountStr by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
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
                Text("添加生活开销 Add Expenditure", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF21005D))

                Text("选择类别 Category", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    categories.forEach { cat ->
                        val isSel = selectedCat == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSel) Color(0xFFD0E4FF) else Color(0xFFF3EDF7))
                                .clickable { selectedCat = cat }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(cat, fontSize = 11.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }

                Text("费用金额 Amount (元)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                TextField(
                    value = amountStr,
                    onValueChange = {
                        amountStr = it
                        errorText = null
                    },
                    placeholder = { Text("例如: 128.5") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("username_input"), // reuse tag inside tests
                    colors = OutlinedTextFieldDefaults.colors()
                )

                if (errorText != null) {
                    Text(text = errorText!!, color = Color.Red, fontSize = 11.sp)
                }

                Text("开销备注 / 购买商品 Detail", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6750A4))
                TextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("例如: 猫罐头4罐、体内大宠爱驱虫药") },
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
                            val amt = amountStr.toDoubleOrNull()
                            if (amt == null || amt <= 0.0) {
                                errorText = "请填写正确的费用金额哦"
                            } else {
                                val finalNote = if (note.trim().isEmpty()) {
                                    "购买了 $selectedCat 相关用品"
                                } else note
                                onConfirm(selectedCat, amt, finalNote)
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

// Age calculator from "yyyy-MM-dd"
fun getAgeString(birthdayStr: String): String {
    try {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val birthDate = sdf.parse(birthdayStr) ?: return "未知"
        val birthCal = Calendar.getInstance().apply { time = birthDate }
        val nowCal = Calendar.getInstance()

        var years = nowCal.get(Calendar.YEAR) - birthCal.get(Calendar.YEAR)
        var months = nowCal.get(Calendar.MONTH) - birthCal.get(Calendar.MONTH)

        if (months < 0) {
            years--
            months += 12
        }

        return when {
            years > 0 && months > 0 -> "$years 岁 $months 个月"
            years > 0 -> "$years 岁"
            months > 0 -> "$months 个月"
            else -> "刚出生不久 🍼"
        }
    } catch (e: Exception) {
        return "刚满 1 个月"
    }
}
