package com.example.expensetracker

import kotlinx.coroutines.launch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ProfileScreen(
    viewModel: ExpenseViewModel,
    onBackClick: () -> Unit = {}
) {
    var nameInput     by remember { mutableStateOf(viewModel.userName) }
    var balanceInput  by remember { mutableStateOf(viewModel.totalBalance.toString()) }
    var incomeInput   by remember { mutableStateOf(viewModel.monthlyIncome.toString()) }
    var budgetInput   by remember { mutableStateOf(viewModel.monthlyBudget.toString()) }

    var nameError    by remember { mutableStateOf(false) }
    var balanceError by remember { mutableStateOf(false) }
    var incomeError  by remember { mutableStateOf(false) }
    var budgetError  by remember { mutableStateOf(false) }

    // for showing success snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Purple)
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Go back",
                    tint = Color.White,
                    modifier = Modifier
                        .clickable { onBackClick() }
                        .padding(end = 16.dp)
                )
                Text(
                    text = "My Profile",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Purple, shape = RoundedCornerShape(40.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nameInput.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = nameInput.ifBlank { "Your Name" },
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Expense Tracker",
                    fontSize = 13.sp,
                    color = Color.Gray
                )
            }


            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {

                ProfileField(
                    label = "Your Name",
                    value = nameInput,
                    placeholder = "e.g. Shubham",
                    isError = nameError,
                    errorMessage = "Name cannot be empty",
                    keyboardType = KeyboardType.Text,
                    onValueChange = {
                        nameInput = it
                        nameError = false
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                ProfileField(
                    label = "Current Balance (₹)",
                    value = balanceInput,
                    placeholder = "e.g. 18350",
                    isError = balanceError,
                    errorMessage = "Enter a valid balance",
                    keyboardType = KeyboardType.Number,
                    onValueChange = {
                        balanceInput = it
                        balanceError = false
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                ProfileField(
                    label = "Monthly Income (₹)",
                    value = incomeInput,
                    placeholder = "e.g. 20000",
                    isError = incomeError,
                    errorMessage = "Enter a valid income",
                    keyboardType = KeyboardType.Number,
                    onValueChange = {
                        incomeInput = it
                        incomeError = false
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                ProfileField(
                    label = "Monthly Budget (₹)",
                    value = budgetInput,
                    placeholder = "e.g. 15000",
                    isError = budgetError,
                    errorMessage = "Enter a valid budget",
                    keyboardType = KeyboardType.Number,
                    onValueChange = {
                        budgetInput = it
                        budgetError = false
                    }
                )

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = {
                        // validate all fields
                        nameError    = nameInput.isBlank()
                        balanceError = balanceInput.toIntOrNull() == null
                        incomeError  = incomeInput.toIntOrNull() == null
                        budgetError  = budgetInput.toIntOrNull() == null

                        // only save if no errors
                        if (!nameError && !balanceError && !incomeError && !budgetError) {
                            viewModel.updateProfile(
                                name    = nameInput,
                                balance = balanceInput.toInt(),
                                income  = incomeInput.toInt(),
                                budget  = budgetInput.toInt()
                            )
                            scope.launch {
                                snackbarHostState.showSnackbar("Profile saved!")
                            }
                            onBackClick()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Purple)
                ) {
                    Text(
                        text = "Save Profile",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
@Composable
fun ProfileField(
    label: String,
    value: String,
    placeholder: String,
    isError: Boolean,
    errorMessage: String,
    keyboardType: KeyboardType,
    onValueChange: (String) -> Unit
) {
    Text(text = label, fontSize = 13.sp, color = Color.Gray)
    Spacer(modifier = Modifier.height(6.dp))
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        isError = isError,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
    )
    if (isError) {
        Text(
            text = errorMessage,
            color = Color.Red,
            fontSize = 11.sp
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ProfileScreenPreview() {
}