package com.example.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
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

// ── OLD MONEY COLORS ──────────────────────────────────────────────────────────
val Cream         = Color(0xFFF5EDD6)
val NavyDark      = Color(0xFF1C2541)
val NavyMedium    = Color(0xFF2E3F6E)
val Gold          = Color(0xFFB8860B)
val GoldLight     = Color(0xFFD4A853)
val ForestGreen   = Color(0xFF2D5A27)
val Burgundy      = Color(0xFF8B1A2C)
val CardBg        = Color(0xFFFAF6EF)
val TextPrimary   = Color(0xFF1C2541)
val TextSecondary = Color(0xFF7D7260)
val DividerTan    = Color(0xFFE2D5B7)
val LightTan      = Color(0xFFEDE4CC)
val TealDark      = Color(0xFF1A4A4A)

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
    val totalExpenses = viewModel.expenses
        .filter { !it.isCredit }
        .sumOf { it.amount.replace("- ₹","").replace(",","").toIntOrNull() ?: 0 }

    val budget   = viewModel.monthlyBudget
    val progress = if (budget > 0) (totalExpenses.toFloat() / budget.toFloat()).coerceIn(0f,1f) else 0f
    val percent  = (progress * 100).toInt()

    // LazyColumn — saare transactions scroll karke dekh sakte hain
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {

        // ── Header ────────────────────────────────────────────────────────────
        item {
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
                    Text(text = getGreeting(), color = Color.White.copy(0.6f), fontSize = 13.sp)
                    Text(text = viewModel.userName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)

                    Spacer(Modifier.height(16.dp))

                    // Balance Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(18.dp)
                    ) {
                        Column {
                            Text(text = "Total Balance", color = GoldLight.copy(0.8f), fontSize = 13.sp, letterSpacing = 0.5.sp)
                            Spacer(Modifier.height(4.dp))
                            // balance auto-updates because mutableStateOf watches it
                            Text(text = "₹${viewModel.totalBalance}", color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Add money button
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Gold)
                                        .clickable { onAddMoneyClick() }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("+ Add Money", color = NavyDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(text = "Budget", color = Color.White.copy(0.5f), fontSize = 11.sp)
                                    Text(text = "₹${viewModel.monthlyBudget}", color = GoldLight, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // ── Income/Expense Cards ───────────────────────────────────────────────
        item {
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(colors = listOf(Color(0xFF1A4A2A), ForestGreen)))
                        .padding(16.dp)
                ) {
                    Column {
                        Text("📈 Income", fontSize = 12.sp, color = Color.White.copy(0.7f))
                        Spacer(Modifier.height(4.dp))
                        Text("₹${viewModel.monthlyIncome}", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF90EE90))
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(colors = listOf(Color(0xFF5A0A1A), Burgundy)))
                        .padding(16.dp)
                ) {
                    Column {
                        Text("💸 Spent", fontSize = 12.sp, color = Color.White.copy(0.7f))
                        Spacer(Modifier.height(4.dp))
                        Text("₹$totalExpenses", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFB3B3))
                    }
                }
            }
        }

        // ── Budget Progress ────────────────────────────────────────────────────
        item {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CardBg)
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Monthly Budget", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                        Text("$percent% used", fontSize = 13.sp, color = if (percent >= 90) Burgundy else Gold, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress    = { progress },
                        modifier    = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp)),
                        color       = if (percent >= 90) Burgundy else Gold,
                        trackColor  = LightTan
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text  = "₹${(budget - totalExpenses).coerceAtLeast(0)} remaining of ₹$budget",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }
            }
        }

        // ── All Transactions heading ───────────────────────────────────────────
        item {
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("All Transactions", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                Text(
                    text     = "${viewModel.expenses.size} entries",
                    fontSize = 12.sp,
                    color    = TextSecondary
                )
            }
            Spacer(Modifier.height(10.dp))
        }

        // ── ALL transactions — no limit, scroll to see all ────────────────────
        if (viewModel.expenses.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("💸", fontSize = 40.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("No transactions yet!", color = TextSecondary, fontSize = 15.sp)
                        Text("Tap + to add your first expense", color = TextSecondary.copy(0.6f), fontSize = 12.sp)
                    }
                }
            }
        }

        items(viewModel.expenses) { expense ->
            HomeTransactionItem(
                expense  = expense,
                onDelete = { viewModel.deleteExpense(expense) }
            )
        }
    }
}

@Composable
fun HomeTransactionItem(expense: Expense, onDelete: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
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
                        .background(if (expense.isCredit) ForestGreen.copy(0.12f) else Burgundy.copy(0.08f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = expense.emoji, fontSize = 22.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(text = expense.title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(text = expense.date, fontSize = 11.sp, color = TextSecondary)
                    // Category tag
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(LightTan)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(text = expense.category, fontSize = 10.sp, color = TextSecondary)
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text       = expense.amount,
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color      = if (expense.isCredit) ForestGreen else Burgundy
                )
                Spacer(Modifier.height(6.dp))
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = Burgundy.copy(0.4f),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onDelete() }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomePreview() { }

