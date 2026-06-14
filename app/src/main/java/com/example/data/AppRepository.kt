package com.example.data

import kotlinx.coroutines.flow.Flow

class AppRepository(private val dao: AppDao) {
    val allAccounts: Flow<List<AccountEntity>> = dao.getAllAccounts()
    val allTrades: Flow<List<TradeEntity>> = dao.getAllTrades()

    fun getAccountById(id: Long) = dao.getAccountById(id)
    fun getTradesForAccount(accountId: Long) = dao.getTradesForAccount(accountId)

    suspend fun insertAccount(account: AccountEntity) = dao.insertAccount(account)
    suspend fun deleteAccount(account: AccountEntity) = dao.deleteAccount(account)

    suspend fun insertTrade(trade: TradeEntity) = dao.insertTrade(trade)
    suspend fun updateTrade(trade: TradeEntity) = dao.updateTrade(trade)
    suspend fun deleteTrade(trade: TradeEntity) = dao.deleteTrade(trade)
}
