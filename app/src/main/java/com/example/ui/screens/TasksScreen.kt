package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Task
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.JarvisDataRepository
import com.example.data.JarvisNoteItem
import com.example.data.JarvisTaskItem
import com.example.ui.theme.JarvisCarbon
import com.example.ui.theme.JarvisCrimson
import com.example.ui.theme.JarvisCrimsonBorder
import com.example.ui.theme.JarvisCrimsonSurface
import com.example.ui.theme.JarvisNeonRed
import com.example.ui.theme.JarvisObsidian
import com.example.ui.theme.JarvisSteelBorder
import com.example.ui.theme.JarvisTextSecondary
import com.example.ui.theme.JarvisVoidBlack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun TasksScreen(
    dataRepository: JarvisDataRepository,
    modifier: Modifier = Modifier
) {
    val tasks by dataRepository.tasksFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val notes by dataRepository.notesFlow.collectAsStateWithLifecycle(initialValue = emptyList())

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Tasks/Reminders, 1 = Notes
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showAddNoteDialog by remember { mutableStateOf(false) }

    var taskTitleInput by remember { mutableStateOf("") }
    var taskDueInput by remember { mutableStateOf("") }

    var noteTitleInput by remember { mutableStateOf("") }
    var noteBodyInput by remember { mutableStateOf("") }

    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            containerColor = JarvisCarbon,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = JarvisTextSecondary,
            title = { Text("Create Task or Reminder") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = taskTitleInput,
                        onValueChange = { taskTitleInput = it },
                        label = { Text("Task Title / Reminder") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = JarvisCrimson,
                            unfocusedBorderColor = JarvisSteelBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    OutlinedTextField(
                        value = taskDueInput,
                        onValueChange = { taskDueInput = it },
                        label = { Text("Due Date / Time (e.g. 7 PM Today)") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = JarvisCrimson,
                            unfocusedBorderColor = JarvisSteelBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (taskTitleInput.isNotBlank()) {
                            CoroutineScope(Dispatchers.IO).launch {
                                dataRepository.saveTask(
                                    title = taskTitleInput,
                                    dueDate = taskDueInput.ifBlank { "Anytime" }
                                )
                            }
                            taskTitleInput = ""
                            taskDueInput = ""
                            showAddTaskDialog = false
                        }
                    }
                ) {
                    Text("Add Task", color = JarvisNeonRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) {
                    Text("Cancel", color = JarvisTextSecondary)
                }
            }
        )
    }

    if (showAddNoteDialog) {
        AlertDialog(
            onDismissRequest = { showAddNoteDialog = false },
            containerColor = JarvisCarbon,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = JarvisTextSecondary,
            title = { Text("Create Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = noteTitleInput,
                        onValueChange = { noteTitleInput = it },
                        label = { Text("Note Title") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = JarvisCrimson,
                            unfocusedBorderColor = JarvisSteelBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    OutlinedTextField(
                        value = noteBodyInput,
                        onValueChange = { noteBodyInput = it },
                        label = { Text("Note Content") },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = JarvisCrimson,
                            unfocusedBorderColor = JarvisSteelBorder,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        maxLines = 5
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (noteTitleInput.isNotBlank() || noteBodyInput.isNotBlank()) {
                            CoroutineScope(Dispatchers.IO).launch {
                                dataRepository.saveNote(
                                    title = noteTitleInput.ifBlank { "Untitled Note" },
                                    body = noteBodyInput
                                )
                            }
                            noteTitleInput = ""
                            noteBodyInput = ""
                            showAddNoteDialog = false
                        }
                    }
                ) {
                    Text("Save Note", color = JarvisNeonRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddNoteDialog = false }) {
                    Text("Cancel", color = JarvisTextSecondary)
                }
            }
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = JarvisVoidBlack,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (selectedTab == 0) showAddTaskDialog = true else showAddNoteDialog = true
                },
                containerColor = JarvisCrimson,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_task_fab")
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = "Add Item")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = JarvisObsidian,
                contentColor = JarvisNeonRed,
                indicator = { tabPositions ->
                    if (tabPositions.size > selectedTab) {
                        Surface(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = JarvisNeonRed,
                            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
                        ) {
                            Box(modifier = Modifier.height(3.dp))
                        }
                    }
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Tasks & Reminders") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Notes") }
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (selectedTab == 0) {
                    if (tasks.isEmpty()) {
                        item { EmptyState("No tasks or reminders", "Tap + to add a task or schedule a reminder.") }
                    } else {
                        items(tasks, key = { it.id }) { task ->
                            TaskCard(
                                task = task,
                                onToggle = { completed ->
                                    CoroutineScope(Dispatchers.IO).launch {
                                        dataRepository.updateTaskCompletion(task.id, completed)
                                    }
                                },
                                onDelete = {
                                    CoroutineScope(Dispatchers.IO).launch {
                                        dataRepository.deleteTask(task.id)
                                    }
                                }
                            )
                        }
                    }
                } else {
                    if (notes.isEmpty()) {
                        item { EmptyState("No saved notes", "Tap + to write a note.") }
                    } else {
                        items(notes, key = { it.id }) { note ->
                            NoteCard(
                                note = note,
                                onDelete = {
                                    CoroutineScope(Dispatchers.IO).launch {
                                        dataRepository.deleteNote(note.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, subtitle: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = JarvisCarbon,
        border = BorderStroke(1.dp, JarvisSteelBorder)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Task,
                contentDescription = null,
                tint = JarvisNeonRed,
                modifier = Modifier.size(36.dp)
            )
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = JarvisTextSecondary)
        }
    }
}

@Composable
private fun TaskCard(
    task: JarvisTaskItem,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = JarvisCarbon,
        border = BorderStroke(1.dp, JarvisSteelBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Checkbox(
                    checked = task.isCompleted,
                    onCheckedChange = onToggle,
                    colors = CheckboxDefaults.colors(
                        checkedColor = JarvisCrimson,
                        uncheckedColor = JarvisTextSecondary
                    )
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = task.title,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (task.dueDate.isNotBlank()) {
                        Text(
                            text = "Due: ${task.dueDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = JarvisNeonRed
                        )
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete task", tint = JarvisTextSecondary)
            }
        }
    }
}

@Composable
private fun NoteCard(
    note: JarvisNoteItem,
    onDelete: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = JarvisCarbon,
        border = BorderStroke(1.dp, JarvisSteelBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = note.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (note.body.isNotBlank()) {
                    Text(
                        text = note.body,
                        style = MaterialTheme.typography.bodyMedium,
                        color = JarvisTextSecondary
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Filled.Delete, contentDescription = "Delete note", tint = JarvisTextSecondary)
            }
        }
    }
}
