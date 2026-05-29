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
fun ProfileScreen(
    viewModel: ExpenseViewModel,
    onBackClick: () -> Unit = {}
) {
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
                        text = "My Profile 👤",
                        color = TextLight,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Avatar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(AccentPurple, AccentBlue)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nameInput.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = nameInput.ifBlank { "Your Name" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Text(
                    text = "Expense Tracker",
                    fontSize = 13.sp,
                    color = TextMuted
                )
            }

            // Form
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {

                DarkProfileField(
                    label = "Your Name",
                    value = nameInput,
                    placeholder = "e.g. Rahul",
                    isError = nameError,
                    errorMessage = "Name cannot be empty",
                    keyboardType = KeyboardType.Text,
                    onValueChange = { nameInput = it; nameError = false }
                )
                Spacer(modifier = Modifier.height(12.dp))
                DarkProfileField(
                    label = "Current Balance (₹)",
                    value = balanceInput,
                    placeholder = "e.g. 42580",
                    isError = balanceError,
                    errorMessage = "Enter valid balance",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { balanceInput = it; balanceError = false }
                )
                Spacer(modifier = Modifier.height(12.dp))
                DarkProfileField(
                    label = "Monthly Income (₹)",
                    value = incomeInput,
                    placeholder = "e.g. 68000",
                    isError = incomeError,
                    errorMessage = "Enter valid income",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { incomeInput = it; incomeError = false }
                )
                Spacer(modifier = Modifier.height(12.dp))
                DarkProfileField(
                    label = "Monthly Budget (₹)",
                    value = budgetInput,
                    placeholder = "e.g. 40000",
                    isError = budgetError,
                    errorMessage = "Enter valid budget",
                    keyboardType = KeyboardType.Number,
                    onValueChange = { budgetInput = it; budgetError = false }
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
                                colors = listOf(AccentPurple, AccentTeal)
                            )
                        )
                        .clickable {
                            nameError    = nameInput.isBlank()
                            balanceError = balanceInput.toIntOrNull() == null
                            incomeError  = incomeInput.toIntOrNull() == null
                            budgetError  = budgetInput.toIntOrNull() == null
                            if (!nameError && !balanceError && !incomeError && !budgetError) {
                                viewModel.updateProfile(
                                    nameInput,
                                    balanceInput.toInt(),
                                    incomeInput.toInt(),
                                    budgetInput.toInt()
                                )
                                scope.launch {
                                    snackbarHostState.showSnackbar("Profile saved! ✅")
                                }
                                onBackClick()
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Save Profile",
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
fun DarkProfileField(
    label: String,
    value: String,
    placeholder: String,
    isError: Boolean,
    errorMessage: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit
) {
    Text(text = label, fontSize = 13.sp, color = TextMuted)
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = TextMuted) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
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
    if (isError) Text(text = errorMessage, color = AccentRed, fontSize = 11.sp)
}