package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.data.AccountEntity
import com.example.data.AppStrings
import com.example.data.TradeEntity
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    navController: NavController,
    strings: AppStrings,
    accounts: List<AccountEntity>,
    trades: List<TradeEntity>,
    onDeleteTrade: (TradeEntity) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedAccountFilter by remember { mutableStateOf<Long?>(null) } // null = All
    
    val timeLimit = System.currentTimeMillis() - (7L * 24 * 60 * 60 * 1000)

    val filteredList = trades.filter { trade ->
        val passAccount = selectedAccountFilter == null || trade.accountId == selectedAccountFilter
        val passType = when(selectedFilter) {
            "Profit" -> trade.isProfit
            "Loss" -> !trade.isProfit
            "LastWeek" -> trade.dateMs > timeLimit
            else -> true
        }
        passAccount && passType
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.history, color = TextPrimary) },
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
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Filters
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { FilterChipUi(text = strings.allTime, isSelected = selectedFilter == "All") { selectedFilter = "All" } }
                item { FilterChipUi(text = strings.lastWeek, isSelected = selectedFilter == "LastWeek") { selectedFilter = "LastWeek" } }
                item { FilterChipUi(text = strings.profit, isSelected = selectedFilter == "Profit") { selectedFilter = "Profit" } }
                item { FilterChipUi(text = strings.loss, isSelected = selectedFilter == "Loss") { selectedFilter = "Loss" } }
            }
            
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { FilterChipUi(text = strings.allAccounts, isSelected = selectedAccountFilter == null) { selectedAccountFilter = null } }
                items(accounts) { acc ->
                    FilterChipUi(text = acc.name, isSelected = selectedAccountFilter == acc.id) { selectedAccountFilter = acc.id }
                }
            }

            if (filteredList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(strings.noTrades, color = TextSecondary, fontSize = 16.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredList) { trade ->
                        TradeItemCard(trade, accounts, strings,
                            onClick = { navController.navigate("edit_trade/${trade.id}") },
                            onDelete = { onDeleteTrade(trade) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipUi(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (isSelected) OrangePrimary else GlassySurface)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(text, color = if (isSelected) DarkBackground else TextPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun TradeItemCard(trade: TradeEntity, accounts: List<AccountEntity>, strings: AppStrings, onClick: () -> Unit, onDelete: () -> Unit) {
    val accountName = accounts.find { it.id == trade.accountId }?.name ?: ""
    val color = if (trade.isProfit) ProfitGreen else LossRed
    val sign = if (trade.isProfit) "+" else "-"
    val formatter = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault())
    val dateStr = formatter.format(Date(trade.dateMs))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GlassySurface)
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(accountName, color = TextSecondary, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(dateStr, color = TextPrimary, fontSize = 16.sp)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text("$sign${trade.amount}", color = color, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("${strings.riskPercentage}: ${trade.riskPercentage}%", color = TextSecondary, fontSize = 12.sp)
            TextButton(contentPadding = PaddingValues(0.dp), modifier = Modifier.height(24.dp), onClick = onDelete) {
                Text(strings.delete, color = LossRed, fontSize = 12.sp)
            }
        }
    }
}
