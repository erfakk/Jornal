package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JournalViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).appDao()
    private val repository = AppRepository(dao)

    val allAccounts: StateFlow<List<AccountEntity>> = repository.allAccounts
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allTrades: StateFlow<List<TradeEntity>> = repository.allTrades
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _currentLanguage = MutableStateFlow(AppLanguage.FA)
    val appStrings: StateFlow<AppStrings> = combine(_currentLanguage) { lang ->
        if (lang[0] == AppLanguage.EN) EnStrings else FaStrings
    }.stateIn(viewModelScope, SharingStarted.Lazily, FaStrings)

    fun toggleLanguage() {
        val next = if (_currentLanguage.value == AppLanguage.EN) AppLanguage.FA else AppLanguage.EN
        _currentLanguage.value = next
    }

    fun addAccount(account: AccountEntity) {
        viewModelScope.launch { repository.insertAccount(account) }
    }

    fun deleteAccount(account: AccountEntity) {
        viewModelScope.launch { repository.deleteAccount(account) }
    }

    fun addTrade(trade: TradeEntity) {
        viewModelScope.launch { repository.insertTrade(trade) }
    }

    fun updateTrade(trade: TradeEntity) {
        viewModelScope.launch { repository.updateTrade(trade) }
    }

    fun deleteTrade(trade: TradeEntity) {
        viewModelScope.launch { repository.deleteTrade(trade) }
    }
}
