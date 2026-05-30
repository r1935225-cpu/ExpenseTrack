package com.example.expensetracker

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// pie chart slice data
data class PieSlice(
    val label: String,
    val value: Float,
    val color: Color,
    val amount: Int
)

// colors for pie slices
val pieColors = listOf(
    Color(0xFF1C2541),  // navy
    Color(0xFFB8860B),  // gold
    Color(0xFF8B1A2C),  // burgundy
    Color(0xFF2D5A27),  // forest green
    Color(0xFF4A2F8A),  // purple
    Color(0xFF1A4A4A),  // teal
)

@Composable
fun AnalyticsContent(viewModel: ExpenseViewModel) {
    // Calculate category totals
    val categoryTotals = viewModel.expenses
        .filter { !it.isCredit }
        .groupBy { it.category }
        .mapValues { entry ->
            entry.value.sumOf { it.amount.replace("- ₹","").replace(",","").toIntOrNull() ?: 0 }
        }
        .entries
        .sortedByDescending { it.value }

    val totalSpent   = categoryTotals.sumOf { it.value }
    val totalIncome  = viewModel.expenses.filter { it.isCredit }
        .sumOf { it.amount.replace("+ ₹","").replace(",","").toIntOrNull() ?: 0 }
    val savings      = totalIncome - totalSpent

    val slices = categoryTotals.mapIndexed { index, entry ->
        PieSlice(
            label  = entry.key,
            value  = entry.value.toFloat(),
            color  = pieColors[index % pieColors.size],
            amount = entry.value
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        // Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(NavyDark)
                .padding(20.dp)
        ) {
            Text(
                text = "Analytics",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Summary row
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryBox("Total Spent", "₹$totalSpent", Burgundy, "💸", Modifier.weight(1f))
                    SummaryBox("Net Saved",   "₹$savings",    if (savings >= 0) ForestGreen else Burgundy, if (savings >= 0) "📈" else "📉", Modifier.weight(1f))
                }
            }

            // Pie chart card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardBg)
                        .padding(20.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Spending Breakdown",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(text = "View All", fontSize = 12.sp, color = Gold, fontWeight = FontWeight.SemiBold)
                        }

                        Spacer(Modifier.height(20.dp))

                        if (slices.isEmpty()) {
                            Text("No expense data yet", color = TextSecondary, fontSize = 14.sp)
                        } else {
                            // Pie chart
                            Box(contentAlignment = Alignment.Center) {
                                DonutPieChart(
                                    slices = slices,
                                    modifier = Modifier.size(200.dp)
                                )
                                // Center text
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "Total", fontSize = 11.sp, color = TextSecondary)
                                    Text(
                                        text = "₹$totalSpent",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                            }

                            Spacer(Modifier.height(20.dp))

                            // Legend below pie chart — like image 2
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                slices.forEach { slice ->
                                    val pct = if (totalSpent > 0) ((slice.value / totalSpent) * 100).toInt() else 0
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(text = "$pct%", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = slice.color)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(slice.color)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(text = slice.label, fontSize = 11.sp, color = TextSecondary)
                                        }
                                        Text(text = "₹${slice.amount}", fontSize = 11.sp, color = TextSecondary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Category breakdown cards
            item {
                Text(
                    text = "By Category",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            items(slices.size) { index ->
                val slice = slices[index]
                val pct = if (totalSpent > 0) (slice.value / totalSpent).coerceIn(0f, 1f) else 0f
                CategoryBreakdownItem(slice = slice, progress = pct, totalPct = (pct * 100).toInt())
            }
        }
    }
}

// Donut Pie Chart drawn with Canvas
@Composable
fun DonutPieChart(slices: List<PieSlice>, modifier: Modifier = Modifier) {
    val total = slices.sumOf { it.value.toDouble() }.toFloat()

    Canvas(modifier = modifier) {
        if (total == 0f) return@Canvas

        var startAngle = -90f

        slices.forEach { slice ->
            val sweep = (slice.value / total) * 360f

            // draw each slice with small gap
            drawArc(
                color      = slice.color,
                startAngle = startAngle + 1f,   // 1f gap between slices
                sweepAngle = sweep - 2f,
                useCenter  = true,
                topLeft    = Offset(0f, 0f),
                size       = Size(size.width, size.height)
            )
            startAngle += sweep
        }

        // White center hole for donut effect
        drawCircle(
            color  = Color(0xFFFAF6EF),          // card cream color
            radius = size.minDimension * 0.32f,
            center = Offset(size.width / 2f, size.height / 2f)
        )
    }
}

@Composable
fun SummaryBox(label: String, value: String, color: Color, emoji: String, modifier: Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(16.dp)
    ) {
        Column {
            Text(text = emoji, fontSize = 22.sp)
            Spacer(Modifier.height(6.dp))
            Text(text = label, fontSize = 12.sp, color = TextSecondary)
            Text(text = value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}

@Composable
fun CategoryBreakdownItem(slice: PieSlice, progress: Float, totalPct: Int) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBg)
            .padding(14.dp)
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
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(slice.color)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(text = slice.label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "₹${slice.amount}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(text = "$totalPct%", fontSize = 12.sp, color = TextSecondary)
                }
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(6.dp)),
                color = slice.color,
                trackColor = LightTan
            )
        }
    }
}
