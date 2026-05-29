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
        // Screen content — padding bottom so it doesnt hide under nav bar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 90.dp)
        ) {
            when (selectedTab) {
                0 -> HomeContent(viewModel = expenseViewModel, onAddMoneyClick = onAddMoneyClick)
                1 -> TransactionContent(viewModel = expenseViewModel)
                2 -> AnalyticsContent(viewModel = expenseViewModel)
                3 -> AccountContent(viewModel = expenseViewModel)
            }
        }

        // Bottom nav area — 90dp tall box at bottom
        // White bar occupies bottom 64dp, FAB floats above it
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(90.dp)
        ) {
            // White rounded nav bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(64.dp)
                    .shadow(
                        elevation = 12.dp,
                        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                    )
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(NavyDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Home
                    BottomNavItem(
                        icon = Icons.Default.Home,
                        label = "Home",
                        selected = selectedTab == 0,
                        modifier = Modifier.weight(1f)
                    ) { selectedTab = 0 }

                    // Transaction
                    BottomNavItem(
                        icon = Icons.Default.List,
                        label = "Transaction",
                        selected = selectedTab == 1,
                        modifier = Modifier.weight(1f)
                    ) { selectedTab = 1 }

                    // Empty space for FAB
                    Spacer(modifier = Modifier.weight(1f))

                    // Analytics
                    BottomNavItem(
                        icon = Icons.Default.BarChart,
                        label = "Analytics",
                        selected = selectedTab == 2,
                        modifier = Modifier.weight(1f)
                    ) { selectedTab = 2 }

                    // Account
                    BottomNavItem(
                        icon = Icons.Default.Person,
                        label = "Account",
                        selected = selectedTab == 3,
                        modifier = Modifier.weight(1f)
                    ) { selectedTab = 3 }
                }
            }

            // Center FAB — sits on top of nav bar
            FloatingActionButton(
                onClick = onAddExpenseClick,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(58.dp),
                shape = CircleShape,
                containerColor = Gold,
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Expense",
                    tint = NavyDark,
                    modifier = Modifier.size(28.dp)
                )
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
            tint = if (selected) Gold else Color.White.copy(alpha = 0.5f),
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            color = if (selected) Gold else Color.White.copy(alpha = 0.5f),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}