package com.example.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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

    val categories = listOf("🍕 Food","🚌 Travel","🛍️ Shopping","💊 Health","🎬 Fun","⚡ Bills")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Cream
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Cream)
                .padding(innerPadding)
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(NavyDark)
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = GoldLight,
                        modifier = Modifier.clickable { onBackClick() }.padding(end = 16.dp)
                    )
                    Text("Add Expense", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {

                // Amount
                Text("Amount (₹)", fontSize = 13.sp, color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it; amountError = false },
                    placeholder = { Text("e.g. 349", color = TextSecondary.copy(0.5f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = amountError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = DividerTan,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                        cursorColor = Gold, focusedContainerColor = CardBg, unfocusedContainerColor = CardBg
                    )
                )
                if (amountError) Text("Please enter amount", color = Burgundy, fontSize = 11.sp)

                Spacer(Modifier.height(14.dp))

                // Title
                Text("Title", fontSize = 13.sp, color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; titleError = false },
                    placeholder = { Text("e.g. Zomato Order", color = TextSecondary.copy(0.5f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = titleError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = DividerTan,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                        cursorColor = Gold, focusedContainerColor = CardBg, unfocusedContainerColor = CardBg
                    )
                )
                if (titleError) Text("Please enter title", color = Burgundy, fontSize = 11.sp)

                Spacer(Modifier.height(14.dp))

                // Category chips
                Text("Category", fontSize = 13.sp, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.take(3).forEach { cat ->
                        OldMoneyChip(label = cat, isSelected = selectedCategory == cat.drop(3)) { selectedCategory = cat.drop(3) }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    categories.drop(3).forEach { cat ->
                        OldMoneyChip(label = cat, isSelected = selectedCategory == cat.drop(3)) { selectedCategory = cat.drop(3) }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Note
                Text("Note (optional)", fontSize = 13.sp, color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    placeholder = { Text("e.g. Dinner with friends", color = TextSecondary.copy(0.5f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = DividerTan,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                        cursorColor = Gold, focusedContainerColor = CardBg, unfocusedContainerColor = CardBg
                    )
                )

                Spacer(Modifier.height(28.dp))

                // Save button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            brush = Brush.linearGradient(colors = listOf(NavyDark, NavyMedium))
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
                    Text("Save Expense", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldLight)
                }
            }
        }
    }
}

@Composable
fun OldMoneyChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clickable { onClick() }
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) NavyDark else CardBg)
            .border(1.dp, if (isSelected) NavyDark else DividerTan, RoundedCornerShape(20.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(text = label, fontSize = 13.sp, color = if (isSelected) GoldLight else TextSecondary)
    }
}