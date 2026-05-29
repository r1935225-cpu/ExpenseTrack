package com.example.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
fun AccountContent(viewModel: ExpenseViewModel) {
    var nameInput    by remember { mutableStateOf(viewModel.userName) }
    var balanceInput by remember { mutableStateOf(viewModel.totalBalance.toString()) }
    var incomeInput  by remember { mutableStateOf(viewModel.monthlyIncome.toString()) }
    var budgetInput  by remember { mutableStateOf(viewModel.monthlyBudget.toString()) }

    var nameError    by remember { mutableStateOf(false) }
    var balanceError by remember { mutableStateOf(false) }
    var incomeError  by remember { mutableStateOf(false) }
    var budgetError  by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = Cream
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(Cream).padding(innerPadding),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            // Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(NavyDark)
                        .padding(20.dp)
                ) {
                    Text("My Account", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            // Avatar section
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(NavyDark, NavyMedium)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = nameInput.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                            color = GoldLight,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(text = nameInput.ifBlank { "Your Name" }, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    Text(text = "Expense Tracker Member", fontSize = 13.sp, color = TextSecondary)
                }
            }

            // Form fields
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {

                    OldMoneyField(
                        label = "Full Name",
                        value = nameInput,
                        placeholder = "e.g. Shubham",
                        isError = nameError,
                        errorMsg = "Name cannot be empty",
                        keyboardType = KeyboardType.Text
                    ) { nameInput = it; nameError = false }

                    Spacer(Modifier.height(14.dp))

                    OldMoneyField(
                        label = "Current Balance (₹)",
                        value = balanceInput,
                        placeholder = "e.g. 42580",
                        isError = balanceError,
                        errorMsg = "Enter valid balance",
                        keyboardType = KeyboardType.Number
                    ) { balanceInput = it; balanceError = false }

                    Spacer(Modifier.height(14.dp))

                    OldMoneyField(
                        label = "Monthly Income (₹)",
                        value = incomeInput,
                        placeholder = "e.g. 68000",
                        isError = incomeError,
                        errorMsg = "Enter valid income",
                        keyboardType = KeyboardType.Number
                    ) { incomeInput = it; incomeError = false }

                    Spacer(Modifier.height(14.dp))

                    OldMoneyField(
                        label = "Monthly Budget (₹)",
                        value = budgetInput,
                        placeholder = "e.g. 40000",
                        isError = budgetError,
                        errorMsg = "Enter valid budget",
                        keyboardType = KeyboardType.Number
                    ) { budgetInput = it; budgetError = false }

                    Spacer(Modifier.height(24.dp))

                    // Save button
                    Button(
                        onClick = {
                            nameError    = nameInput.isBlank()
                            balanceError = balanceInput.toIntOrNull() == null
                            incomeError  = incomeInput.toIntOrNull() == null
                            budgetError  = budgetInput.toIntOrNull() == null
                            if (!nameError && !balanceError && !incomeError && !budgetError) {
                                viewModel.updateProfile(nameInput, balanceInput.toInt(), incomeInput.toInt(), budgetInput.toInt())
                                scope.launch { snackbarHostState.showSnackbar("Profile saved! ✅") }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDark)
                    ) {
                        Text("Save Profile", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GoldLight)
                    }
                }
            }
        }
    }
}

@Composable
fun OldMoneyField(
    label: String,
    value: String,
    placeholder: String,
    isError: Boolean,
    errorMsg: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit
) {
    Text(text = label, fontSize = 13.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = TextSecondary.copy(0.5f)) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor   = Gold,
            unfocusedBorderColor = DividerTan,
            focusedTextColor     = TextPrimary,
            unfocusedTextColor   = TextPrimary,
            cursorColor          = Gold,
            focusedContainerColor   = CardBg,
            unfocusedContainerColor = CardBg
        )
    )
    if (isError) Text(text = errorMsg, color = Burgundy, fontSize = 11.sp)
}