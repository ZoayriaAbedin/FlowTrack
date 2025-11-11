package com.example.firstone

import java.util.Date
import java.util.UUID

data class ExpenseEntry(
    val id: UUID = UUID.randomUUID(),
    val amount: Double,
    val categoryId: UUID,
    val time: Date = Date(),
    val note: String? = null,
    val mood: Mood? = null
)
