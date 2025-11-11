package com.example.firstone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.firstone.ui.theme.FirstoneTheme
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FirstoneTheme {
                FlowTrackApp()
            }
        }
    }
}

@Composable
fun FlowTrackApp(viewModel: FlowTrackViewModel = viewModel()) {
    var entryName by remember { mutableStateOf("") }
    var expenseAmount by remember { mutableStateOf("") }
    var expenseNote by remember { mutableStateOf("") }
    val sdf = remember { SimpleDateFormat("hh:mm:ss a", Locale.getDefault()) }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "FlowTrack",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Activity Logger
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = entryName,
                    onValueChange = { entryName = it },
                    label = { Text("Log a new activity") },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = {
                    viewModel.startEntry(entryName)
                    entryName = ""
                }) {
                    Text("Start")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Expense Logger
            Column {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = expenseAmount,
                        onValueChange = { expenseAmount = it },
                        label = { Text("Amount") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = expenseNote,
                        onValueChange = { expenseNote = it },
                        label = { Text("Note (optional)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Button(onClick = {
                    expenseAmount.toDoubleOrNull()?.let {
                        viewModel.addExpense(it, expenseNote.ifBlank { null })
                        expenseAmount = ""
                        expenseNote = ""
                    }
                }, modifier = Modifier.fillMaxWidth()) {
                    Text("Add Expense")
                }
            }


            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(viewModel.categories) { category ->
                    FilterChip(
                        selected = viewModel.selectedCategory == category,
                        onClick = { viewModel.selectCategory(category) },
                        label = { Text(category.name) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Mood.values()) { mood ->
                    FilterChip(
                        selected = viewModel.selectedMood == mood,
                        onClick = { viewModel.selectMood(mood) },
                        label = { Text(mood.emoji) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Combined Timeline
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                if (viewModel.leisureShoppingCorrelation) {
                    item {
                        Card(modifier = Modifier.padding(bottom = 16.dp)) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Insight ✨", style = MaterialTheme.typography.titleMedium)
                                Text("It looks like you tend to shop after leisure activities.")
                            }
                        }
                    }
                }

                item { Text("Your Goals", style = MaterialTheme.typography.titleMedium) }
                items(viewModel.goals) { goal ->
                    val progress = viewModel.goalProgress[goal] ?: 0
                    GoalView(goal = goal, progress = progress)
                    Divider()
                }

                item{ Spacer(modifier = Modifier.height(16.dp)) }

                item { Text("Time Allocation", style = MaterialTheme.typography.titleMedium) }
                item {
                    Column {
                        viewModel.categoryDurations.forEach { (category, duration) ->
                            Text("$category: ${formatDuration(duration)}")
                        }
                    }
                }

                item{ Spacer(modifier = Modifier.height(16.dp)) }

                item { Text("Spending Allocation", style = MaterialTheme.typography.titleMedium) }
                item {
                    Column {
                        viewModel.categorySpending.forEach { (category, spending) ->
                            Text("$category: ৳$spending")
                        }
                    }
                }

                item{ Spacer(modifier = Modifier.height(16.dp)) }

                item { Text("Daily Flow", style = MaterialTheme.typography.titleMedium) }
                items(viewModel.timelineItems) { item ->
                    when (item) {
                        is TimelineItem.ActivityItem -> {
                            EntryView(
                                entry = item.entry,
                                categoryName = viewModel.categories.find { it.id == item.entry.categoryId }?.name ?: "Uncategorized",
                                sdf = sdf,
                                onEndEntry = { viewModel.endEntry(item.entry) }
                            )
                        }
                        is TimelineItem.ExpenseItem -> {
                            ExpenseView(
                                expense = item.expense,
                                categoryName = viewModel.categories.find { it.id == item.expense.categoryId }?.name ?: "Uncategorized",
                                sdf = sdf
                            )
                        }
                    }
                    Divider()
                }
            }
        }
    }
}

@Composable
fun GoalView(goal: Goal, progress: Int) {
    Column(modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(goal.name, style = MaterialTheme.typography.bodyLarge)
            Text("$progress / ${goal.targetCount}", style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress.toFloat() / goal.targetCount.toFloat() },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun EntryView(entry: FlowTrackEntry, categoryName: String, sdf: SimpleDateFormat, onEndEntry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("${entry.name} ${entry.mood?.emoji ?: ""}", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(4.dp))
            val formattedStartTime = sdf.format(entry.startTime)
            Text(
                "Started: $formattedStartTime ($categoryName)",
                style = MaterialTheme.typography.bodySmall
            )
            entry.duration?.let {
                Text(
                    "Duration: ${formatDuration(it)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        if (entry.endTime == null) {
            Button(onClick = onEndEntry) {
                Text("Stop")
            }
        }
    }
}

@Composable
fun ExpenseView(expense: ExpenseEntry, categoryName: String, sdf: SimpleDateFormat) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("৳${expense.amount} ${expense.mood?.emoji ?: ""}", style = MaterialTheme.typography.bodyLarge)
            Spacer(modifier = Modifier.height(4.dp))
            val formattedTime = sdf.format(expense.time)
            Text(
                "Time: $formattedTime ($categoryName)",
                style = MaterialTheme.typography.bodySmall
            )
            expense.note?.let {
                Text(
                    "Note: $it",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

private fun formatDuration(milliseconds: Long): String {
    val hours = TimeUnit.MILLISECONDS.toHours(milliseconds)
    val minutes = TimeUnit.MILLISECONDS.toMinutes(milliseconds) % 60
    val seconds = TimeUnit.MILLISECONDS.toSeconds(milliseconds) % 60

    return when {
        hours > 0 -> String.format("%d h %d m %d s", hours, minutes, seconds)
        minutes > 0 -> String.format("%d m %d s", minutes, seconds)
        else -> String.format("%d s", seconds)
    }
}


@Preview(showBackground = true)
@Composable
fun FlowTrackAppPreview() {
    FirstoneTheme {
        FlowTrackApp()
    }
}
