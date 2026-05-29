package com.example.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

// ── OLD MONEY COLOR PALETTE ───────────────────────────────────────────────────
val Cream         = Color(0xFFF5EDD6)   // warm parchment background
val NavyDark      = Color(0xFF1C2541)   // deep navy (primary)
val Gold          = Color(0xFFB8860B)   // dark gold accent
val GoldLight     = Color(0xFFD4A853)   // lighter gold
val ForestGreen   = Color(0xFF2D5A27)   // income green
val Burgundy      = Color(0xFF8B1A2C)   // expense red
val CardBg        = Color(0xFFFAF6EF)   // card cream
val TextPrimary   = Color(0xFF1C2541)   // navy text
val TextSecondary = Color(0xFF7D7260)   // warm brown-gray
val DividerTan    = Color(0xFFE2D5B7)   // tan divider
val LightTan      = Color(0xFFEDE4CC)   // subtle accent bg
val NavyMedium    = Color(0xFF2E3F6E)   // medium navy for cards
val TealDark      = Color(0xFF1A4A4A)   // dark teal

fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good Morning,"
        hour < 17 -> "Good Afternoon,"
        else      -> "Good Evening,"
    }
}

@Composable
fun HomeContent(
    viewModel: ExpenseViewModel,
    onAddMoneyClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        item { HomeHeader(viewModel = viewModel, onAddMoneyClick = onAddMoneyClick) }
        item { Spacer(modifier = Modifier.height(16.dp)) }
        item { QuickStats(viewModel = viewModel) }
        item { Spacer(modifier = Modifier.height(20.dp)) }
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Transactions",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "View all",
                    fontSize = 13.sp,
                    color = Gold,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // show only last 5 on home
        items(viewModel.expenses.take(5)) { expense ->
            HomeTransactionItem(
                expense = expense,
                onDelete = { viewModel.deleteExpense(expense) }
            )
        }

        item {
            if (viewModel.expenses.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No transactions yet!", color = TextSecondary, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun HomeHeader(viewModel: ExpenseViewModel, onAddMoneyClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(NavyDark, NavyMedium)
                )
            )
            .padding(20.dp)
    ) {
        Column {
            // Greeting
            Text(
                text = getGreeting(),
                color = Color.White.copy(alpha = 0.6f),
                fontSize = 14.sp
            )
            Text(
                text = viewModel.userName,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Balance Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF2A3A6E),
                                Color(0xFF1C2541)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Total Balance",
                        color = GoldLight.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "₹${viewModel.totalBalance}",
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Add Money button
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Gold)
                                .clickable { onAddMoneyClick() }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = "+ Add Money",
                                color = NavyDark,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        // Budget info
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Budget Left",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 11.sp
                            )
                            Text(
                                text = "₹${viewModel.monthlyBudget}",
                                color = GoldLight,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuickStats(viewModel: ExpenseViewModel) {
    val totalExpenses = viewModel.expenses
        .filter { !it.isCredit }
        .sumOf { it.amount.replace("- ₹","").replace(",","").toIntOrNull() ?: 0 }
    val budget   = viewModel.monthlyBudget
    val progress = (totalExpenses.toFloat() / budget.toFloat()).coerceIn(0f, 1f)
    val percent  = (progress * 100).toInt()

    Column(modifier = Modifier.padding(horizontal = 20.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // Income card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF1A4A2A), ForestGreen)
                        )
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Text(text = "💰 Income", fontSize = 12.sp, color = Color.White.copy(0.7f))
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "₹${viewModel.monthlyIncome}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF90EE90)
                    )
                }
            }
            // Expense card
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF5A0A1A), Burgundy)
                        )
                    )
                    .padding(16.dp)
            ) {
                Column {
                    Text(text = "💸 Spent", fontSize = 12.sp, color = Color.White.copy(0.7f))
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "₹$totalExpenses",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFB3B3)
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // Budget progress card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(CardBg)
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Monthly Budget", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(
                        text = "$percent% used",
                        fontSize = 13.sp,
                        color = if (percent >= 90) Burgundy else Gold,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
                    color = if (percent >= 90) Burgundy else Gold,
                    trackColor = LightTan
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "₹${(budget - totalExpenses).coerceAtLeast(0)} remaining of ₹$budget",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun HomeTransactionItem(expense: Expense, onDelete: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (expense.isCredit) ForestGreen.copy(0.15f) else Burgundy.copy(0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = expense.emoji, fontSize = 22.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(text = expense.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(text = expense.date, fontSize = 11.sp, color = TextSecondary)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = expense.amount,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (expense.isCredit) ForestGreen else Burgundy
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.ArrowForwardIos,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(14.dp).clickable { onDelete() }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomePreview() { }

