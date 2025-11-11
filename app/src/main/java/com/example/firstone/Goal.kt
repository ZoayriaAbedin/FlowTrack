package com.example.firstone

import java.util.UUID

enum class GoalType {
    GROW,
    REDUCE
}

data class Goal(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val categoryId: UUID,
    val type: GoalType,
    val targetCount: Int // e.g., 5 times a week
)
