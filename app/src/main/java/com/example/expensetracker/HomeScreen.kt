package com.example.expensetracker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Person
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

// ── Color Palette ─────────────────────────────────────────────────────────────
val BgDark         = Color(0xFF1A1035)   // deep dark purple background
val CardPurple     = Color(0xFF2D1F6E)   // dark purple card
val CardBlue       = Color(0xFF1A3A6E)   // dark blue card
val CardGreen      = Color(0xFF1A5C3A)   // dark green card
val CardRed        = Color(0xFF6E1A2A)   // dark red card
val CardTeal       = Color(0xFF1A5C5C)   // dark teal card
val AccentPurple   = Color(0xFF9B59B6)   // bright purple accent
val AccentGreen    = Color(0xFF2ECC71)   // bright green
val AccentRed      = Color(0xFFE74C3C)   // bright red
val AccentBlue     = Color(0xFF3498DB)   // bright blue
val AccentOrange   = Color(0xFFF39C12)   // bright orange
val AccentTeal     = Color(0xFF1ABC9C)   // bright teal
val TextLight      = Color(0xFFECF0F1)   // light text
val TextMuted      = Color(0xFF95A5A6)   // muted text
val Purple         = Color(0xFF6C3483)   // main purple

fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good Morning,"
        hour < 17 -> "Good Afternoon,"
        else      -> "Good Evening,"
    }
}

@Composable
fun HomeScreen(
    viewModel: ExpenseViewModel,
    onAddClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onStatsClick: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgDark)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 90.dp)
        ) {
            item { HeaderSection(viewModel, onProfileClick, onStatsClick) }
            item { Spacer(modifier = Modifier.height(20.dp)) }
            item { BalanceCards(viewModel) }
            item { Spacer(modifier = Modifier.height(16.dp)) }
            item { BudgetProgressSection(viewModel) }
            item { Spacer(modifier = Modifier.height(20.dp)) }
            item {
                Text(
                    text = "Recent Transactions",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
            items(viewModel.expenses) { expense ->
                TransactionItem(
                    emoji    = expense.emoji,
                    title    = expense.title,
                    date     = expense.date,
                    amount   = expense.amount,
                    isCredit = expense.isCredit,
                    onDelete = { viewModel.deleteExpense(expense) }
                )
            }
            item {
                if (viewModel.expenses.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No transactions yet!\nTap + to add one 💸",
                            color = TextMuted,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Floating Action Button
        FloatingActionButton(
            onClick = onAddClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = AccentPurple,
            shape = RoundedCornerShape(18.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                tint = Color.White
            )
        }
    }
}

@Composable
fun HeaderSection(
    viewModel: ExpenseViewModel,
    onProfileClick: () -> Unit,
    onStatsClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4A235A),
                        Color(0xFF2D1F6E),
                        BgDark
                    )
                )
            )
            .padding(20.dp)
    ) {
        Column {
            // Top Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = getGreeting(),
                        color = TextMuted,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "${viewModel.userName} 👋",
                        color = TextLight,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable { onStatsClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "Stats",
                            tint = AccentTeal,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .clickable { onProfileClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = AccentPurple,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Balance Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF6C3483),
                                Color(0xFF9B59B6)
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Text(
                        text = "Total Balance",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "₹${viewModel.totalBalance}",
                        color = Color.White,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Available Balance",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun BalanceCards(viewModel: ExpenseViewModel) {
    val totalExpenses = viewModel.expenses
        .filter { !it.isCredit }
        .sumOf { expense ->
            expense.amount
                .replace("- ₹", "")
                .replace(",", "")
                .toIntOrNull() ?: 0
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Income Card
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(CardGreen)
                .padding(16.dp)
        ) {
            Column {
                Text(text = "📈", fontSize = 24.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Income",
                    fontSize = 12.sp,
                    color = AccentGreen.copy(alpha = 0.8f)
                )
                Text(
                    text = "₹${viewModel.monthlyIncome}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentGreen
                )
            }
        }

        // Expense Card
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(CardRed)
                .padding(16.dp)
        ) {
            Column {
                Text(text = "📉", fontSize = 24.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Expenses",
                    fontSize = 12.sp,
                    color = AccentRed.copy(alpha = 0.8f)
                )
                Text(
                    text = "₹$totalExpenses",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentRed
                )
            }
        }
    }
}

@Composable
fun BudgetProgressSection(viewModel: ExpenseViewModel) {
    val totalExpenses = viewModel.expenses
        .filter { !it.isCredit }
        .sumOf { expense ->
            expense.amount
                .replace("- ₹", "")
                .replace(",", "")
                .toIntOrNull() ?: 0
        }

    val budget    = viewModel.monthlyBudget
    val progress  = (totalExpenses.toFloat() / budget.toFloat()).coerceIn(0f, 1f)
    val remaining = (budget - totalExpenses).coerceAtLeast(0)
    val percent   = (progress * 100).toInt()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(CardBlue)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Monthly Budget 💼",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Text(
                    text = "$percent%",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (percent >= 90) AccentRed else AccentBlue
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(8.dp)),
                color = if (percent >= 90) AccentRed else AccentBlue,
                trackColor = Color.White.copy(alpha = 0.1f)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "₹$totalExpenses spent",
                    fontSize = 12.sp,
                    color = TextMuted
                )
                Text(
                    text = "₹$remaining left",
                    fontSize = 12.sp,
                    color = if (percent >= 90) AccentRed else AccentGreen,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun TransactionItem(
    emoji: String,
    title: String,
    date: String,
    amount: String,
    isCredit: Boolean,
    onDelete: () -> Unit
) {
    // alternate card colors for variety
    val cardColor = if (isCredit) CardGreen.copy(alpha = 0.6f) else CardPurple

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(cardColor)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextLight
                    )
                    Text(
                        text = date,
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = amount,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCredit) AccentGreen else AccentRed
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "🗑️",
                    fontSize = 16.sp,
                    modifier = Modifier.clickable { onDelete() }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() { }