package com.example.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun MainScreen(
    expenseViewModel: ExpenseViewModel,
    onAddExpenseClick: () -> Unit,
    onAddMoneyClick: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        // Content area
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 90.dp)
        ) {
            when (selectedTab) {
                0 -> HomeContent(viewModel = expenseViewModel, onAddMoneyClick = onAddMoneyClick)
                1 -> GoalsContent(viewModel = expenseViewModel)   // NEW — Goals instead of Transaction
                2 -> AnalyticsContent(viewModel = expenseViewModel)
                3 -> AccountContent(viewModel = expenseViewModel)
            }
        }

        // Bottom nav + FAB
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(90.dp)
        ) {
            // Navy nav bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(64.dp)
                    .shadow(12.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(NavyDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavItem(Icons.Default.Home,          "Home",      selectedTab == 0, Modifier.weight(1f)) { selectedTab = 0 }
                    BottomNavItem(Icons.Default.Star,          "Goals",     selectedTab == 1, Modifier.weight(1f)) { selectedTab = 1 }
                    Spacer(Modifier.weight(1f)) // FAB space
                    BottomNavItem(Icons.Default.BarChart,      "Analytics", selectedTab == 2, Modifier.weight(1f)) { selectedTab = 2 }
                    BottomNavItem(Icons.Default.Person,        "Account",   selectedTab == 3, Modifier.weight(1f)) { selectedTab = 3 }
                }
            }

            // Gold FAB
            FloatingActionButton(
                onClick        = onAddExpenseClick,
                modifier       = Modifier.align(Alignment.TopCenter).size(58.dp),
                shape          = CircleShape,
                containerColor = Gold,
                elevation      = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = NavyDark, modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
fun BottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Gold else Color.White.copy(0.5f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            color = if (selected) Gold else Color.White.copy(0.5f),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}