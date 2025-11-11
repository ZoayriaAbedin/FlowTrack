package com.example.firstone

import java.util.Date

sealed class TimelineItem {
    abstract val timestamp: Date

    data class ActivityItem(val entry: FlowTrackEntry) : TimelineItem() {
        override val timestamp: Date = entry.startTime
    }

    data class ExpenseItem(val expense: ExpenseEntry) : TimelineItem() {
        override val timestamp: Date = expense.time
    }
}
