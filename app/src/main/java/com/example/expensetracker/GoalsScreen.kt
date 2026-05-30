package com.example.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GoalsContent(viewModel: ExpenseViewModel) {

    var showAddGoalDialog  by remember { mutableStateOf(false) }
    var showAddMoneyDialog by remember { mutableStateOf(false) }
    var selectedGoalId     by remember { mutableStateOf("") }
    var selectedGoalName   by remember { mutableStateOf("") }

    // total saved across all goals
    val totalSaved  = viewModel.goals.sumOf { it.savedAmount }
    val totalTarget = viewModel.goals.sumOf { it.targetAmount }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
    ) {
        // Header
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
                Text("Savings Goals ⭐", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Track your dreams", fontSize = 13.sp, color = GoldLight.copy(0.7f))

                Spacer(Modifier.height(16.dp))

                // Overall savings summary
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(0.1f))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Total Saved", fontSize = 12.sp, color = GoldLight.copy(0.7f))
                            Text("₹$totalSaved", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = GoldLight)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Target", fontSize = 12.sp, color = Color.White.copy(0.5f))
                            Text("₹$totalTarget", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Add Goal button
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Gold.copy(0.15f))
                        .clickable { showAddGoalDialog = true }
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Gold, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add New Goal", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Gold)
                    }
                }
            }

            // Empty state
            if (viewModel.goals.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("⭐", fontSize = 48.sp)
                            Spacer(Modifier.height(12.dp))
                            Text("No goals yet!", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Add a savings goal and start\nworking towards your dreams!",
                                fontSize = 13.sp,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Goals list
            items(viewModel.goals) { goal ->
                val progress = if (goal.targetAmount > 0)
                    (goal.savedAmount.toFloat() / goal.targetAmount.toFloat()).coerceIn(0f, 1f)
                else 0f
                val percent  = (progress * 100).toInt()
                val isComplete = goal.savedAmount >= goal.targetAmount

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBg)
                        .padding(16.dp)
                ) {
                    Column {
                        // Goal header row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isComplete) ForestGreen.copy(0.15f) else Gold.copy(0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = if (isComplete) "✅" else goal.emoji, fontSize = 24.sp)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = goal.title,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = if (isComplete) "Goal Achieved! 🎉" else "₹${goal.savedAmount} of ₹${goal.targetAmount}",
                                        fontSize = 12.sp,
                                        color = if (isComplete) ForestGreen else TextSecondary
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete",
                                tint = Burgundy.copy(0.4f),
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { viewModel.deleteGoal(goal.id) }
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        // Progress bar
                        LinearProgressIndicator(
                            progress   = { progress },
                            modifier   = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(8.dp)),
                            color      = if (isComplete) ForestGreen else Gold,
                            trackColor = LightTan
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("$percent% complete", fontSize = 11.sp, color = TextSecondary)
                            Text(
                                text = "₹${goal.targetAmount - goal.savedAmount} remaining",
                                fontSize = 11.sp,
                                color = if (isComplete) ForestGreen else TextSecondary
                            )
                        }

                        // Add money to goal button (only if not complete)
                        if (!isComplete) {
                            Spacer(Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(NavyDark)
                                    .clickable {
                                        selectedGoalId   = goal.id
                                        selectedGoalName = goal.title
                                        showAddMoneyDialog = true
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "+ Save Money to this Goal",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = GoldLight
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ── Add Goal Dialog ────────────────────────────────────────────────────────
    if (showAddGoalDialog) {
        AddGoalDialog(
            onDismiss = { showAddGoalDialog = false },
            onAdd     = { title, emoji, target ->
                viewModel.addGoal(title, emoji, target)
                showAddGoalDialog = false
            }
        )
    }

    // ── Add Money to Goal Dialog ───────────────────────────────────────────────
    if (showAddMoneyDialog) {
        AddMoneyToGoalDialog(
            goalName  = selectedGoalName,
            onDismiss = { showAddMoneyDialog = false },
            onAdd     = { amount ->
                viewModel.addMoneyToGoal(selectedGoalId, amount)
                showAddMoneyDialog = false
            }
        )
    }
}

// ── Add Goal Dialog ────────────────────────────────────────────────────────────
@Composable
fun AddGoalDialog(onDismiss: () -> Unit, onAdd: (String, String, Int) -> Unit) {
    var title   by remember { mutableStateOf("") }
    var target  by remember { mutableStateOf("") }
    var emoji   by remember { mutableStateOf("🎯") }

    val emojiOptions = listOf("🎯","🚗","🏠","✈️","📱","💻","💍","🎓","👟","🏖️")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = CardBg,
        shape            = RoundedCornerShape(20.dp),
        title = {
            Text("New Savings Goal", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 18.sp)
        },
        text = {
            Column {
                // Emoji picker
                Text("Choose Emoji", fontSize = 13.sp, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    emojiOptions.take(5).forEach { e ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (emoji == e) Gold.copy(0.2f) else LightTan)
                                .clickable { emoji = e },
                            contentAlignment = Alignment.Center
                        ) { Text(e, fontSize = 18.sp) }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    emojiOptions.drop(5).forEach { e ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (emoji == e) Gold.copy(0.2f) else LightTan)
                                .clickable { emoji = e },
                            contentAlignment = Alignment.Center
                        ) { Text(e, fontSize = 18.sp) }
                    }
                }
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text("Goal name e.g. New iPhone", color = TextSecondary.copy(0.5f)) },
                    label = { Text("Goal Title") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = DividerTan,
                        focusedLabelColor = Gold, focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary, cursorColor = Gold,
                        focusedContainerColor = CardBg, unfocusedContainerColor = CardBg
                    )
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    placeholder = { Text("Target amount e.g. 80000", color = TextSecondary.copy(0.5f)) },
                    label = { Text("Target Amount (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = DividerTan,
                        focusedLabelColor = Gold, focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary, cursorColor = Gold,
                        focusedContainerColor = CardBg, unfocusedContainerColor = CardBg
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && (target.toIntOrNull() ?: 0) > 0) {
                        onAdd(title.trim(), emoji, target.toInt())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyDark),
                shape  = RoundedCornerShape(10.dp)
            ) {
                Text("Add Goal", color = GoldLight, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}

// ── Add Money to Goal Dialog ───────────────────────────────────────────────────
@Composable
fun AddMoneyToGoalDialog(goalName: String, onDismiss: () -> Unit, onAdd: (Int) -> Unit) {
    var amount by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = CardBg,
        shape            = RoundedCornerShape(20.dp),
        title = {
            Text("Save to \"$goalName\"", fontWeight = FontWeight.Bold, color = TextPrimary, fontSize = 16.sp)
        },
        text = {
            Column {
                Text(
                    text = "Amount will be deducted from your balance",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    placeholder = { Text("Enter amount (₹)", color = TextSecondary.copy(0.5f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = DividerTan,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                        cursorColor = Gold, focusedContainerColor = CardBg, unfocusedContainerColor = CardBg
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(amount.toIntOrNull() ?: 0) },
                colors  = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                shape   = RoundedCornerShape(10.dp)
            ) {
                Text("Save Money 💰", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}