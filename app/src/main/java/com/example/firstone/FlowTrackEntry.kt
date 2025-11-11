package com.example.firstone

import java.util.Date
import java.util.UUID

data class FlowTrackEntry(
    val id: UUID = UUID.randomUUID(),
    val name: String,
    val startTime: Date = Date(),
    val endTime: Date? = null,
    val duration: Long? = null, // in milliseconds
    val categoryId: UUID? = null,
    val mood: Mood? = null
)
