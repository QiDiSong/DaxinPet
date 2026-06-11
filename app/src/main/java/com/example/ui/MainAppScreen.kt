package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.PetViewModel

@Composable
fun MainAppScreen(
    viewModel: PetViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color(0xFFFFFBFF),
        bottomBar = {
            CustomBottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelect = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> HomeScreen(
                    viewModel = viewModel,
                    onTabRequest = { selectedTab = it }
                )
                1 -> HealthScreen(
                    viewModel = viewModel
                )
                2 -> ProfileScreen(
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
fun CustomBottomNavigationBar(
    selectedTab: Int,
    onTabSelect: (Int) -> Unit
) {
    val items = listOf(
        NavigationItem("🏠", "首页", 0),
        NavigationItem("🛡️", "健康", 1),
        NavigationItem("📁", "档案", 2)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF3EDF7))
            .border(width = 0.5.dp, color = Color(0xFFCAC4D0).copy(alpha = 0.8f))
            .navigationBarsPadding() // Safeguard system gesture bar layout overlay
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = selectedTab == item.index

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onTabSelect(item.index) }
                        .testTag("nav_tab_${item.index}")
                ) {
                    // Selection Pill background accent
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .width(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) Color(0xFFE8DEF8) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.emojiIcon,
                            fontSize = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = item.title,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color(0xFF6750A4) else Color(0xFF49454F)
                    )
                }
            }
        }
    }
}

data class NavigationItem(
    val emojiIcon: String,
    val title: String,
    val index: Int
)
