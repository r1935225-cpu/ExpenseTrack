package com.example.expensetracker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
fun OnboardingScreen(
    viewModel: ExpenseViewModel,
    onComplete: () -> Unit
) {
    var name         by remember { mutableStateOf("") }
    var balance      by remember { mutableStateOf("") }
    var income       by remember { mutableStateOf("") }
    var budget       by remember { mutableStateOf("") }

    var nameError    by remember { mutableStateOf(false) }
    var balanceError by remember { mutableStateOf(false) }
    var incomeError  by remember { mutableStateOf(false) }
    var budgetError  by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .verticalScroll(rememberScrollState())
    ) {
        // Top header — navy gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(NavyDark, NavyMedium)
                    )
                )
                .padding(40.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "💰",
                    fontSize = 56.sp
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Expense Tracker",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldLight,
                    letterSpacing = 1.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Manage your money smartly",
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }

        // Welcome text
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Welcome! Let's set up\nyour profile 👋",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                lineHeight = 30.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Enter your details to get started",
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
        }

        // Form
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {

            // Name field
            OnboardingField(
                label       = "👤  Your Full Name",
                value       = name,
                placeholder = "e.g. Shubham Kumar",
                isError     = nameError,
                errorMsg    = "Please enter your name",
                keyboardType = KeyboardType.Text,
                onValueChange = { name = it; nameError = false }
            )

            Spacer(Modifier.height(16.dp))

            // Balance field
            OnboardingField(
                label       = "💳  Current Balance (₹)",
                value       = balance,
                placeholder = "How much money do you have now?",
                isError     = balanceError,
                errorMsg    = "Please enter valid balance",
                keyboardType = KeyboardType.Number,
                onValueChange = { balance = it; balanceError = false }
            )

            Spacer(Modifier.height(16.dp))

            // Income field
            OnboardingField(
                label       = "💼  Monthly Income (₹)",
                value       = income,
                placeholder = "Your monthly salary/income",
                isError     = incomeError,
                errorMsg    = "Please enter valid income",
                keyboardType = KeyboardType.Number,
                onValueChange = { income = it; incomeError = false }
            )

            Spacer(Modifier.height(16.dp))

            // Budget field
            OnboardingField(
                label       = "📊  Monthly Budget (₹)",
                value       = budget,
                placeholder = "How much can you spend monthly?",
                isError     = budgetError,
                errorMsg    = "Please enter valid budget",
                keyboardType = KeyboardType.Number,
                onValueChange = { budget = it; budgetError = false }
            )

            Spacer(Modifier.height(32.dp))

            // Get Started button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(NavyDark, NavyMedium)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {
                        // validate
                        nameError    = name.isBlank()
                        balanceError = balance.toIntOrNull() == null
                        incomeError  = income.toIntOrNull() == null
                        budgetError  = budget.toIntOrNull() == null

                        if (!nameError && !balanceError && !incomeError && !budgetError) {
                            viewModel.completeOnboarding(
                                name    = name.trim(),
                                balance = balance.toInt(),
                                income  = income.toInt(),
                                budget  = budget.toInt()
                            )
                            onComplete()
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    colors   = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    elevation = ButtonDefaults.buttonElevation(0.dp)
                ) {
                    Text(
                        text     = "Get Started  →",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color    = GoldLight
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Info note
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Gold.copy(alpha = 0.1f))
                    .padding(14.dp)
            ) {
                Text(
                    text = "ℹ️  You can update all these details anytime from the Account tab.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
fun OnboardingField(
    label: String,
    value: String,
    placeholder: String,
    isError: Boolean,
    errorMsg: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit
) {
    Text(
        text  = label,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    )
    Spacer(Modifier.height(6.dp))
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        placeholder   = { Text(placeholder, color = TextSecondary.copy(0.4f), fontSize = 13.sp) },
        modifier      = Modifier.fillMaxWidth(),
        shape         = RoundedCornerShape(12.dp),
        isError       = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor      = Gold,
            unfocusedBorderColor    = DividerTan,
            focusedTextColor        = TextPrimary,
            unfocusedTextColor      = TextPrimary,
            cursorColor             = Gold,
            focusedContainerColor   = CardBg,
            unfocusedContainerColor = CardBg,
            errorBorderColor        = Burgundy
        )
    )
    if (isError) {
        Text(text = errorMsg, color = Burgundy, fontSize = 11.sp)
    }
}