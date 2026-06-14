package com.example.ui.screens

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.AccountEntity
import com.example.data.AppStrings
import com.example.data.TradeEntity
import com.example.ui.theme.*
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTradeScreen(
    navController: NavController,
    strings: AppStrings,
    accounts: List<AccountEntity>,
    tradeToEdit: TradeEntity? = null,
    onSaveTrade: (TradeEntity) -> Unit
) {
    if (accounts.isEmpty()) {
        navController.popBackStack()
        return
    }

    var selectedAccountId by remember { mutableStateOf(tradeToEdit?.accountId ?: accounts.first().id) }
    var isProfit by remember { mutableStateOf(tradeToEdit?.isProfit ?: true) }
    var amountText by remember { mutableStateOf(tradeToEdit?.amount?.toString() ?: "") }
    var riskSelected by remember { mutableStateOf(tradeToEdit?.riskPercentage ?: 1.0) }
    var dateMs by remember { mutableStateOf(tradeToEdit?.dateMs ?: System.currentTimeMillis()) }

    var expandedAccountDropdown by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val calendar = Calendar.getInstance().apply { timeInMillis = dateMs }
    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
            calendar.set(year, month, dayOfMonth)
            dateMs = calendar.timeInMillis
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (tradeToEdit == null) strings.addTrade else strings.editTrade, color = TextPrimary) },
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Profit/Loss Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (isProfit) ProfitGreen else GlassySurface)
                        .border(1.dp, if (isProfit) ProfitGreen else BorderColor, RoundedCornerShape(16.dp))
                        .clickable { isProfit = true }
                        .padding(16.dp)
                        .alpha(if (isProfit) 1f else 0.4f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(strings.profit, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (!isProfit) LossRed else GlassySurface)
                        .border(1.dp, if (!isProfit) LossRed else BorderColor, RoundedCornerShape(16.dp))
                        .clickable { isProfit = false }
                        .padding(16.dp)
                        .alpha(if (!isProfit) 1f else 0.4f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(strings.loss, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            }

            // Amount Input
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text(strings.amount, color = TextSecondary) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = OrangePrimary,
                    unfocusedBorderColor = GlassySurfaceHighlight,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(12.dp),
                textStyle = LocalTextStyle.current.copy(fontSize = 20.sp)
            )

            // Account Selection
            Box {
                OutlinedTextField(
                    value = accounts.find { it.id == selectedAccountId }?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(strings.selectAccount, color = TextSecondary) },
                    trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, "Dropdown", tint = OrangePrimary) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedAccountDropdown = true },
                    enabled = false,
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledTextColor = TextPrimary,
                        disabledBorderColor = GlassySurfaceHighlight,
                        disabledLabelColor = TextSecondary,
                        disabledTrailingIconColor = OrangePrimary
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                DropdownMenu(
                    expanded = expandedAccountDropdown,
                    onDismissRequest = { expandedAccountDropdown = false },
                    modifier = Modifier.background(DarkBackground)
                ) {
                    accounts.forEach { acc ->
                        DropdownMenuItem(
                            text = { Text(acc.name, color = TextPrimary) },
                            onClick = {
                                selectedAccountId = acc.id
                                expandedAccountDropdown = false
                            }
                        )
                    }
                }
            }

            // Risk Selection
            Text(strings.riskPercentage, color = TextSecondary, fontSize = 16.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (riskSelected == 0.5) OrangePrimary else GlassySurface)
                        .border(1.dp, if (riskSelected == 0.5) OrangePrimary else BorderColor, RoundedCornerShape(16.dp))
                        .clickable { riskSelected = 0.5 }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("0.5%", color = if (riskSelected == 0.5) DarkBackground else TextPrimary, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (riskSelected == 1.0) OrangePrimary else GlassySurface)
                        .border(1.dp, if (riskSelected == 1.0) OrangePrimary else BorderColor, RoundedCornerShape(16.dp))
                        .clickable { riskSelected = 1.0 }
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("1.0%", color = if (riskSelected == 1.0) DarkBackground else TextPrimary, fontWeight = FontWeight.Bold)
                }
            }

            // Date Selection
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassySurface)
                    .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                    .clickable { datePickerDialog.show() }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.date, color = TextSecondary, fontSize = 16.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val calStr = Calendar.getInstance().apply { timeInMillis = dateMs }
                    Text(
                        "${calStr.get(Calendar.YEAR)}/${calStr.get(Calendar.MONTH) + 1}/${calStr.get(Calendar.DAY_OF_MONTH)}",
                        color = TextPrimary,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.DateRange, tint = OrangePrimary, contentDescription = "Pick Date")
                }
            }

            Spacer(modifier = Modifier.weight(1f, fill = false))
            
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    val trade = TradeEntity(
                        id = tradeToEdit?.id ?: 0,
                        accountId = selectedAccountId,
                        isProfit = isProfit,
                        amount = amt,
                        dateMs = dateMs,
                        riskPercentage = riskSelected
                    )
                    onSaveTrade(trade)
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
