package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.ui.components.GrowthLineChart
import com.example.ui.components.WinRatePieChart
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailsScreen(
    navController: NavController,
    strings: AppStrings,
    accountId: Long,
    accounts: List<AccountEntity>,
    trades: List<TradeEntity>
) {
    val account = accounts.find { it.id == accountId }
    if (account == null) {
        navController.popBackStack()
        return
    }

    val accountTrades = trades.filter { it.accountId == accountId }
    val winCount = accountTrades.count { it.isProfit }
    val lossCount = accountTrades.count { !it.isProfit }
    val totalTrades = winCount + lossCount
    val winRate = if (totalTrades == 0) 0 else (winCount * 100) / totalTrades

    val totalProfitAmount = accountTrades.filter { it.isProfit }.sumOf { it.amount }
    val totalLossAmount = accountTrades.filter { !it.isProfit }.sumOf { it.amount }
    val currentBalance = account.startingBalance + totalProfitAmount - totalLossAmount

    val growthData = mutableListOf<Double>()
    var bal = account.startingBalance
    growthData.add(bal)
    accountTrades.sortedBy { it.dateMs }.forEach { trade ->
        if (trade.isProfit) bal += trade.amount else bal -= trade.amount
        growthData.add(bal)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(account.name, fontWeight = FontWeight.Bold, color = TextPrimary) },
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
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // High Level Stats
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(GlassySurface)
                            .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                            .padding(16.dp)
                    ) {
                        Text(strings.currentBalance, color = TextSecondary, fontSize = 14.sp)
                        Text("$currentBalance", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(strings.initialBalance, color = TextSecondary, fontSize = 14.sp)
                        Text("${account.startingBalance}", color = TextPrimary, fontSize = 16.sp)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(GlassySurface)
                            .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                            .padding(16.dp)
                    ) {
                        Text(strings.winRate, color = TextSecondary, fontSize = 14.sp)
                        Text("$winRate%", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth()) {
                            WinRatePieChart(winCount = winCount, lossCount = lossCount, modifier = Modifier.size(60.dp))
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(GlassySurface)
                        .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(strings.totalProfit, color = ProfitGreen, fontSize = 14.sp)
                        Text("+$totalProfitAmount", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(strings.totalLoss, color = LossRed, fontSize = 14.sp)
                        Text("-$totalLossAmount", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(GlassySurface)
                        .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                        .padding(16.dp)
                ) {
                    Text(strings.balance, color = TextSecondary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                        GrowthLineChart(dataPoints = growthData, modifier = Modifier.fillMaxSize())
                    }
                }
            }

            // Specs
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(GlassySurface)
                        .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DetailRow(strings.maxDrawdown, "${account.maxDrawdown}")
                    DetailRow(strings.targetProfit, "${account.profitTarget}")
                    DetailRow(strings.dailyRiskLimit, "${account.dailyRiskLimit}")
                    DetailRow(strings.floatingRisk, if (account.hasFloatingRisk) "Yes" else "No")
                    DetailRow(strings.rule80Percent, if (account.has80PercentRule) "Yes" else "No")
                    DetailRow(strings.isRealAccount, if (account.isReal) "Yes" else "No")
                }
            }
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = TextSecondary, fontSize = 16.sp)
        Text(value, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Medium)
    }
}
