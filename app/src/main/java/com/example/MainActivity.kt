package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.TradeJournalTheme
import com.example.viewmodel.JournalViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TradeJournalTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = DarkBackground) {
                    val viewModel: JournalViewModel = viewModel()
                    val navController = rememberNavController()
                    
                    val strings by viewModel.appStrings.collectAsState()
                    val accounts by viewModel.allAccounts.collectAsState()
                    val trades by viewModel.allTrades.collectAsState()

                    NavHost(navController = navController, startDestination = "dashboard") {
                        composable("dashboard") {
                            DashboardScreen(
                                navController = navController,
                                strings = strings,
                                accounts = accounts,
                                trades = trades,
                                onToggleLanguage = { viewModel.toggleLanguage() }
                            )
                        }
                        composable("history") {
                            HistoryScreen(
                                navController = navController,
                                strings = strings,
                                accounts = accounts,
                                trades = trades,
                                onDeleteTrade = { viewModel.deleteTrade(it) }
                            )
                        }
                        composable("add_trade") {
                            AddTradeScreen(
                                navController = navController,
                                strings = strings,
                                accounts = accounts,
                                tradeToEdit = null,
                                onSaveTrade = { viewModel.addTrade(it) }
                            )
                        }
                        composable(
                            route = "edit_trade/{tradeId}",
                            arguments = listOf(navArgument("tradeId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val tradeId = backStackEntry.arguments?.getLong("tradeId") ?: 0L
                            val tradeToEdit = trades.find { it.id == tradeId }
                            AddTradeScreen(
                                navController = navController,
                                strings = strings,
                                accounts = accounts,
                                tradeToEdit = tradeToEdit,
                                onSaveTrade = { viewModel.updateTrade(it) }
                            )
                        }
                        composable("add_account") {
                            AddAccountScreen(
                                navController = navController,
                                strings = strings,
                                onSaveAccount = { viewModel.addAccount(it) }
                            )
                        }
                        composable(
                            route = "account_details/{accountId}",
                            arguments = listOf(navArgument("accountId") { type = NavType.LongType })
                        ) { backStackEntry ->
                            val accountId = backStackEntry.arguments?.getLong("accountId") ?: 0L
                            AccountDetailsScreen(
                                navController = navController,
                                strings = strings,
                                accountId = accountId,
                                accounts = accounts,
                                trades = trades
                            )
                        }
                    }
                }
            }
        }
    }
}
