package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.AccountEntity
import com.example.data.AppStrings
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAccountScreen(
    navController: NavController,
    strings: AppStrings,
    onSaveAccount: (AccountEntity) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var initialBal by remember { mutableStateOf("") }
    var currentBal by remember { mutableStateOf("") }
    var maxDrawdown by remember { mutableStateOf("") }
    var targetedProfit by remember { mutableStateOf("") }
    var dailyRisk by remember { mutableStateOf("") }
    
    var floatingRisk by remember { mutableStateOf(false) }
    var rule80 by remember { mutableStateOf(false) }
    var isReal by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.addAccount, color = TextPrimary) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = OrangePrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        containerColor = DarkBackground
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(strings.accountName, color = TextSecondary) },
                modifier = Modifier.fillMaxWidth(),
                colors = styledTextFieldColors(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = currentBal,
                onValueChange = { currentBal = it },
                label = { Text(strings.currentBalance, color = TextSecondary) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = styledTextFieldColors(),
                shape = RoundedCornerShape(12.dp)
            )
            
            OutlinedTextField(
                value = initialBal,
                onValueChange = { initialBal = it },
                label = { Text(strings.initialBalance, color = TextSecondary) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = styledTextFieldColors(),
                shape = RoundedCornerShape(12.dp)
            )
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = maxDrawdown,
                    onValueChange = { maxDrawdown = it },
                    label = { Text(strings.maxDrawdown, color = TextSecondary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = styledTextFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = targetedProfit,
                    onValueChange = { targetedProfit = it },
                    label = { Text(strings.targetProfit, color = TextSecondary) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = styledTextFieldColors(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
            
            OutlinedTextField(
                value = dailyRisk,
                onValueChange = { dailyRisk = it },
                label = { Text(strings.dailyRiskLimit, color = TextSecondary) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = styledTextFieldColors(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            StyledCheckbox(strings.floatingRisk, floatingRisk) { floatingRisk = it }
            StyledCheckbox(strings.rule80Percent, rule80) { rule80 = it }
            StyledCheckbox(strings.isRealAccount, isReal) { isReal = it }

            Spacer(modifier = Modifier.weight(1f, fill = false))

            Button(
                onClick = {
                    val account = AccountEntity(
                        name = name,
                        startingBalance = currentBal.toDoubleOrNull() ?: 0.0,
                        maxDrawdown = maxDrawdown.toDoubleOrNull() ?: 0.0,
                        profitTarget = targetedProfit.toDoubleOrNull() ?: 0.0,
                        dailyRiskLimit = dailyRisk.toDoubleOrNull() ?: 0.0,
                        hasFloatingRisk = floatingRisk,
                        has80PercentRule = rule80,
                        isReal = isReal
                    )
                    onSaveAccount(account)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = OrangePrimary)
            ) {
                Text(strings.save, color = DarkBackground, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun styledTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = OrangePrimary,
    unfocusedBorderColor = GlassySurfaceHighlight,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary
)

@Composable
fun StyledCheckbox(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = OrangePrimary, checkmarkColor = DarkBackground, uncheckedColor = TextSecondary)
        )
        Text(label, color = TextPrimary)
    }
}
