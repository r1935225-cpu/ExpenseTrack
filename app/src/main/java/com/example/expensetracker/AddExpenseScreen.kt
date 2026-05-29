package com.example.expensetracker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun AddExpenseScreen(
    viewModel: ExpenseViewModel,
    onBackClick: () -> Unit = {}
) {
    var amount           by remember { mutableStateOf("") }
    var title            by remember { mutableStateOf("") }
    var note             by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Food") }
    var amountError      by remember { mutableStateOf(false) }
    var titleError       by remember { mutableStateOf(false) }

    val categories = listOf("🍕 Food", "🚌 Travel", "🛍️ Shopping", "💊 Health", "🎬 Fun")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = BgDark
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(BgDark)
                .padding(innerPadding)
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
                        text = "Add Expense ➕",
                        color = TextLight,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {

                // Amount Field
                Text(text = "Amount (₹)", fontSize = 13.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it; amountError = false },
                    placeholder = { Text("e.g. 349", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = amountError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPurple,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        cursorColor = AccentPurple,
                        focusedContainerColor = CardPurple,
                        unfocusedContainerColor = CardPurple
                    )
                )
                if (amountError) Text("Please enter an amount", color = AccentRed, fontSize = 11.sp)

                Spacer(modifier = Modifier.height(14.dp))

                // Title Field
                Text(text = "Title", fontSize = 13.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; titleError = false },
                    placeholder = { Text("e.g. Zomato Order", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = titleError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPurple,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        cursorColor = AccentPurple,
                        focusedContainerColor = CardPurple,
                        unfocusedContainerColor = CardPurple
                    )
                )
                if (titleError) Text("Please enter a title", color = AccentRed, fontSize = 11.sp)

                Spacer(modifier = Modifier.height(14.dp))

                // Category
                Text(text = "Category", fontSize = 13.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.take(3).forEach { cat ->
                        CategoryChip(
                            label      = cat,
                            isSelected = selectedCategory == cat.drop(3),
                            onClick    = { selectedCategory = cat.drop(3) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.drop(3).forEach { cat ->
                        CategoryChip(
                            label      = cat,
                            isSelected = selectedCategory == cat.drop(3),
                            onClick    = { selectedCategory = cat.drop(3) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Note Field
                Text(text = "Note (optional)", fontSize = 13.sp, color = TextMuted)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("e.g. Dinner with friends", color = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AccentPurple,
                        unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight,
                        cursorColor = AccentPurple,
                        focusedContainerColor = CardPurple,
                        unfocusedContainerColor = CardPurple
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Save Button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(AccentPurple, Color(0xFF3498DB))
                            )
                        )
                        .clickable {
                            amountError = amount.isBlank()
                            titleError  = title.isBlank()
                            if (amount.isNotBlank() && title.isNotBlank()) {
                                viewModel.addExpense(title, amount, selectedCategory, note)
                                scope.launch { snackbarHostState.showSnackbar("Expense saved! ✅") }
                                amount = ""; title = ""; note = ""; selectedCategory = "Food"
                                onBackClick()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Save Expense",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clickable { onClick() }
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) AccentPurple else CardPurple)
            .border(
                width = 1.dp,
                color = if (isSelected) AccentPurple else Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text  = label,
            fontSize = 13.sp,
            color = if (isSelected) Color.White else TextMuted
        )
    }
}