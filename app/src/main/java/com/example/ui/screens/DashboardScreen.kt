package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
fun DashboardScreen(
    navController: NavController,
    strings: AppStrings,
    accounts: List<AccountEntity>,
    trades: List<TradeEntity>,
    onToggleLanguage: () -> Unit
) {
    var selectedAccountId by remember { mutableStateOf<Long?>(null) } // null means "All"
    var expandedAccounts by remember { mutableStateOf(false) }

    val filteredTrades = if (selectedAccountId == null) trades else trades.filter { it.accountId == selectedAccountId }
    
    val winCount = filteredTrades.count { it.isProfit }
    val lossCount = filteredTrades.count { !it.isProfit }
    val totalTrades = winCount + lossCount
    val winRate = if (totalTrades == 0) 0 else (winCount * 100) / totalTrades

    val totalProfitAmount = filteredTrades.filter { it.isProfit }.sumOf { it.amount }
    val totalLossAmount = filteredTrades.filter { !it.isProfit }.sumOf { it.amount }
    val netProfit = totalProfitAmount - totalLossAmount

    // Growth calculation (starts from base balance of selected accounts, or 0 for total graph simplification)
    // Actually, growth is sequential balance over trades
    val growthData = mutableListOf<Double>()
    var currentBal = if (selectedAccountId == null) accounts.sumOf { it.startingBalance }
                     else accounts.find { it.id == selectedAccountId }?.startingBalance ?: 0.0
    growthData.add(currentBal)
    filteredTrades.sortedBy { it.dateMs }.forEach { trade ->
        if (trade.isProfit) currentBal += trade.amount else currentBal -= trade.amount
        growthData.add(currentBal)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.dashboard, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = TextPrimary) },
                actions = {
                    IconButton(onClick = onToggleLanguage) {
                        Icon(Icons.Default.Language, contentDescription = "Language", tint = OrangePrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                FloatingActionButton(
                    onClick = { navController.navigate("add_account") },
                    containerColor = GlassySurface,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(strings.addAccount, modifier = Modifier.padding(horizontal = 16.dp), color = OrangePrimary)
                }
                FloatingActionButton(
                    onClick = {
                        if (accounts.isEmpty()) {
                            navController.navigate("add_account")
                        } else {
                            navController.navigate("add_trade")
                        }
                    },
                    containerColor = OrangePrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Trade")
                }
            }
        },
        containerColor = DarkBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Account Filter Dropdown
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(GlassySurface)
                        .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                        .clickable { expandedAccounts = !expandedAccounts }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val selectedName = if (selectedAccountId == null) strings.allAccounts else accounts.find { it.id == selectedAccountId }?.name ?: ""
                        Text(selectedName, color = OrangePrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Icon(
                            if (expandedAccounts) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = "Expand",
                            tint = TextPrimary
                        )
                    }
                    
                    AnimatedVisibility(visible = expandedAccounts) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            // "All Accounts" option
                            Text(
                                strings.allAccounts,
                                color = if (selectedAccountId == null) OrangePrimary else TextPrimary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedAccountId = null; expandedAccounts = false }
                                    .padding(vertical = 8.dp)
                            )
                            accounts.forEach { acc ->
                                Text(
                                    acc.name,
                                    color = if (selectedAccountId == acc.id) OrangePrimary else TextPrimary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedAccountId = acc.id; expandedAccounts = false }
                                        .padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Charts Dashboard
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Pie Chart
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(GlassySurface)
                            .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(strings.winRate, color = TextSecondary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(contentAlignment = Alignment.Center) {
                            WinRatePieChart(
                                winCount = winCount,
                                lossCount = lossCount,
                                modifier = Modifier.size(100.dp)
                            )
                            Text("$winRate%", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                    
                    // Stats
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .background(GlassySurface)
                            .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(strings.totalProfit, color = ProfitGreen, fontSize = 14.sp)
                        Text("+$totalProfitAmount", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        
                        Text(strings.totalLoss, color = LossRed, fontSize = 14.sp)
                        Text("-$totalLossAmount", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        
                        Text("Net", color = if (netProfit >= 0) ProfitGreen else LossRed, fontSize = 14.sp)
                        Text("${if(netProfit >= 0) "+" else ""}$netProfit", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
            
            // Line chart
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(GlassySurface)
                        .border(1.dp, BorderColor, RoundedCornerShape(24.dp))
                        .padding(16.dp)
                ) {
                    Text(strings.balance, color = TextSecondary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                        GrowthLineChart(
                            dataPoints = growthData,
                            modifier = Modifier.fillMaxSize(),
                            lineColor = if (netProfit >= 0) ProfitGreen else LossRed
                        )
                    }
                }
            }

            // Recent Trades or Account List
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.accounts, color = OrangePrimary, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { navController.navigate("history") }) {
                        Text(strings.history, color = OrangeSecondary)
                    }
                }
            }

            items(if (selectedAccountId == null) accounts else accounts.filter { it.id == selectedAccountId }) { account ->
                // Calculate quick dynamic balance
                val accTrades = trades.filter { it.accountId == account.id }
                val accProfit = accTrades.filter { it.isProfit }.sumOf { it.amount }
                val accLoss = accTrades.filter { !it.isProfit }.sumOf { it.amount }
                val dynamicBalance = account.startingBalance + accProfit - accLoss
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GlassySurfaceHighlight)
                        .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                        .clickable { navController.navigate("account_details/${account.id}") }
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(account.name, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("${strings.balance}: $dynamicBalance", color = TextSecondary, fontSize = 14.sp)
                    }
                    Text(strings.details, color = OrangePrimary, fontSize = 14.sp)
                }
            }
            
            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}
