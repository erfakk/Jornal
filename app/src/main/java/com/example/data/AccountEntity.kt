package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val startingBalance: Double,
    val maxDrawdown: Double,
    val profitTarget: Double,
    val dailyRiskLimit: Double,
    val hasFloatingRisk: Boolean,
    val has80PercentRule: Boolean,
    val isReal: Boolean
)
