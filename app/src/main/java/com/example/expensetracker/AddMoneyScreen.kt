

package com.example.expensetracker

import androidx.compose.foundation.background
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
fun AddMoneyScreen(
    viewModel: ExpenseViewModel,
    onBackClick: () -> Unit = {}
) {
    var amount      by remember { mutableStateOf("") }
    var title       by remember { mutableStateOf("") }
    var amountError by remember { mutableStateOf(false) }
    var titleError  by remember { mutableStateOf(false) }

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
            // Header — green for income
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Color(0xFF1A4A2A), ForestGreen)
                        )
                    )
                    .padding(20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.clickable { onBackClick() }.padding(end = 16.dp)
                    )
                    Text("Add Money 💰", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }

            Column(modifier = Modifier.padding(20.dp)) {

                // Info card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(ForestGreen.copy(alpha = 0.1f))
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "💼", fontSize = 28.sp)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Current Balance", fontSize = 12.sp, color = TextSecondary)
                            Text("₹${viewModel.totalBalance}", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                // Amount
                Text("Amount (₹)", fontSize = 13.sp, color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it; amountError = false },
                    placeholder = { Text("e.g. 10000", color = TextSecondary.copy(0.5f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = amountError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreen, unfocusedBorderColor = DividerTan,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                        cursorColor = ForestGreen, focusedContainerColor = CardBg, unfocusedContainerColor = CardBg
                    )
                )
                if (amountError) Text("Please enter amount", color = Burgundy, fontSize = 11.sp)

                Spacer(Modifier.height(14.dp))

                // Source title
                Text("Source", fontSize = 13.sp, color = TextSecondary)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; titleError = false },
                    placeholder = { Text("e.g. Salary, Freelance", color = TextSecondary.copy(0.5f)) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    isError = titleError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreen, unfocusedBorderColor = DividerTan,
                        focusedTextColor = TextPrimary, unfocusedTextColor = TextPrimary,
                        cursorColor = ForestGreen, focusedContainerColor = CardBg, unfocusedContainerColor = CardBg
                    )
                )
                if (titleError) Text("Please enter source", color = Burgundy, fontSize = 11.sp)

                Spacer(Modifier.height(28.dp))

                // Add button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFF1A4A2A), ForestGreen)
                            )
                        )
                        .clickable {
                            amountError = amount.isBlank()
                            titleError  = title.isBlank()
                            if (amount.isNotBlank() && title.isNotBlank()) {
                                viewModel.addIncome(title, amount)
                                scope.launch { snackbarHostState.showSnackbar("Money added! 💰") }
                                amount = ""; title = ""
                                onBackClick()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("Add to Balance", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}