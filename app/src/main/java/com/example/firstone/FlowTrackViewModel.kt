package com.example.firstone

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import java.util.Date
import java.util.UUID
import java.util.concurrent.TimeUnit

class FlowTrackViewModel : ViewModel() {
    val entries = mutableStateListOf<FlowTrackEntry>()
    val expenseEntries = mutableStateListOf<ExpenseEntry>()
    val categories = mutableStateListOf<Category>()
    val goals = mutableStateListOf<Goal>()
    var selectedCategory by mutableStateOf<Category?>(null)
    var selectedMood by mutableStateOf<Mood?>(null)

    val timelineItems: List<TimelineItem> by derivedStateOf {
        (entries.map { TimelineItem.ActivityItem(it) } + expenseEntries.map { TimelineItem.ExpenseItem(it) })
            .sortedByDescending { it.timestamp }
    }

    val categoryDurations: Map<String, Long> by derivedStateOf {
        entries
            .filter { it.duration != null && it.categoryId != null }
            .groupBy { entry -> categories.find { it.id == entry.categoryId }?.name ?: "Uncategorized" }
            .mapValues { (_, entries) -> entries.sumOf { it.duration!! } }
    }

    val categorySpending: Map<String, Double> by derivedStateOf {
        expenseEntries
            .groupBy { expense -> categories.find { it.id == expense.categoryId }?.name ?: "Uncategorized" }
            .mapValues { (_, expenses) -> expenses.sumOf { it.amount } }
    }

    val goalProgress: Map<Goal, Int> by derivedStateOf {
        goals.associateWith { goal ->
            entries.count { it.categoryId == goal.categoryId && it.endTime != null }
        }
    }

    val leisureShoppingCorrelation: Boolean by derivedStateOf {
        val leisureCategoryId = categories.find { it.name == "Leisure" }?.id
        val shoppingCategoryId = categories.find { it.name == "Shopping" }?.id

        if (leisureCategoryId == null || shoppingCategoryId == null) return@derivedStateOf false

        val leisureActivities = entries.filter { it.categoryId == leisureCategoryId && it.endTime != null }
        val shoppingExpenses = expenseEntries.filter { it.categoryId == shoppingCategoryId }

        leisureActivities.any { leisureActivity ->
            // Check for shopping expenses within 1 hour after the leisure activity ended
            val timeWindowEnd = leisureActivity.endTime!!.time + TimeUnit.HOURS.toMillis(1)
            shoppingExpenses.any { shoppingExpense ->
                shoppingExpense.time.time >= leisureActivity.endTime!!.time && shoppingExpense.time.time <= timeWindowEnd
            }
        }
    }

    init {
        // Add some default categories
        val defaultCategories = listOf(
            Category(name = "Sleep"),
            Category(name = "Workout"),
            Category(name = "Work"),
            Category(name = "Food"),
            Category(name = "Leisure"),
            Category(name = "Shopping"),
            Category(name = "Reading")
        )
        categories.addAll(defaultCategories)

        // Add some sample goals
        val workoutCategory = defaultCategories.find { it.name == "Workout" }!!
        val readingCategory = defaultCategories.find { it.name == "Reading" }!!

        goals.addAll(listOf(
            Goal(name = "Workout 3x a week", categoryId = workoutCategory.id, type = GoalType.GROW, targetCount = 3),
            Goal(name = "Read 5x a week", categoryId = readingCategory.id, type = GoalType.GROW, targetCount = 5)
        ))
    }

    fun startEntry(name: String) {
        if (name.isNotBlank()) {
            val newEntry = FlowTrackEntry(
                name = name,
                categoryId = selectedCategory?.id,
                startTime = Date(),
                mood = selectedMood
            )
            entries.add(0, newEntry)
        }
    }

    fun endEntry(entry: FlowTrackEntry) {
        val index = entries.indexOfFirst { it.id == entry.id }
        if (index != -1) {
            val existingEntry = entries[index]
            if (existingEntry.endTime == null) { // Only end entries that haven't ended
                val endTime = Date()
                val duration = endTime.time - existingEntry.startTime.time
                val updatedEntry = existingEntry.copy(
                    endTime = endTime,
                    duration = duration
                )
                entries[index] = updatedEntry
            }
        }
    }

    fun addExpense(amount: Double, note: String?) {
        selectedCategory?.let {
            val newExpense = ExpenseEntry(
                amount = amount,
                categoryId = it.id,
                note = note,
                mood = selectedMood
            )
            expenseEntries.add(0, newExpense)
        }
    }

    fun addGoal(name: String, categoryId: UUID, type: GoalType, targetCount: Int) {
        val newGoal = Goal(name = name, categoryId = categoryId, type = type, targetCount = targetCount)
        goals.add(newGoal)
    }

    fun selectCategory(category: Category) {
        selectedCategory = category
    }

    fun selectMood(mood: Mood) {
        selectedMood = mood
    }
}
