package com.example.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StatisticsScreen(
    viewModel: ExpenseViewModel,
    onBackClick: () -> Unit = {}
) {
    val categoryTotals = viewModel.expenses
        .filter { !it.isCredit }
        .groupBy { it.category }
        .mapValues { entry ->
            entry.value.sumOf { expense ->
                expense.amount
                    .replace("- ₹", "")
                    .replace(",", "")
                    .toIntOrNull() ?: 0
            }
        }
        .entries
        .sortedByDescending { it.value }

    val totalSpent = categoryTotals.sumOf { it.value }

    val totalIncome = viewModel.expenses
        .filter { it.isCredit }
        .sumOf { expense ->
            expense.amount
                .replace("+ ₹", "")
                .replace(",", "")
                .toIntOrNull() ?: 0
        }

    val savings = totalIncome - totalSpent

    // category colors list
    val barColors = listOf(
        AccentPurple, AccentBlue, AccentTeal,
        AccentOrange, AccentGreen, AccentRed
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF4A235A), BgDark)
                    )
                )
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.1f))
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = TextLight,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = "Statistics 📊",
                    color = TextLight,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Summary Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Spent
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardRed)
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(text = "💸", fontSize = 22.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "Total Spent", fontSize = 11.sp, color = AccentRed.copy(alpha = 0.8f))
                            Text(text = "₹$totalSpent", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AccentRed)
                        }
                    }
                    // Income
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(CardGreen)
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(text = "💰", fontSize = 22.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = "Total Income", fontSize = 11.sp, color = AccentGreen.copy(alpha = 0.8f))
                            Text(text = "₹$totalIncome", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AccentGreen)
                        }
                    }
                }
            }

            // Savings Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF1A5C3A),
                                    Color(0xFF2D1F6E)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Net Savings 🏦", fontSize = 14.sp, color = TextMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "₹$savings",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (savings >= 0) AccentGreen else AccentRed
                            )
                            Text(
                                text = if (savings >= 0) "Great job! 🎉" else "Overspent! ⚠️",
                                fontSize = 12.sp,
                                color = if (savings >= 0) AccentGreen.copy(0.7f) else AccentRed.copy(0.7f)
                            )
                        }
                        Text(text = if (savings >= 0) "😊" else "😟", fontSize = 44.sp)
                    }
                }
            }

            // Category heading
            item {
                Text(
                    text = "Spending by Category",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
            }

            // Category Bars
            items(categoryTotals.size) { index ->
                val entry = categoryTotals[index]
                val categoryName = entry.key
                val categoryAmount = entry.value
                val percentage = if (totalSpent > 0)
                    (categoryAmount.toFloat() / totalSpent.toFloat()).coerceIn(0f, 1f)
                else 0f
                val barColor = barColors[index % barColors.size]
                val emoji = when (categoryName) {
                    "Food"     -> "🍕"
                    "Travel"   -> "🚌"
                    "Shopping" -> "🛍️"
                    "Health"   -> "💊"
                    "Fun"      -> "🎬"
                    else       -> "💸"
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CardPurple)
                        .padding(16.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(barColor.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = emoji, fontSize = 20.sp)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = categoryName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextLight
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "₹$categoryAmount",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = barColor
                                )
                                Text(
                                    text = "${(percentage * 100).toInt()}%",
                                    fontSize = 11.sp,
                                    color = TextMuted
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { percentage },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = barColor,
                            trackColor = Color.White.copy(alpha = 0.08f)
                        )
                    }
                }
            }

            // Total transactions
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardTeal)
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "Total Transactions", fontSize = 13.sp, color = TextMuted)
                            Text(
                                text = "${viewModel.expenses.size} entries",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = AccentTeal
                            )
                        }
                        Text(text = "📋", fontSize = 36.sp)
                    }
                }
            }
        }
    }
}
