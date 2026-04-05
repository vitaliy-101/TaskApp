package com.example.taskapp

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.taskapp.ui.theme.AppGreen
import com.example.taskapp.ui.theme.AppGreenLight
import com.example.taskapp.ui.theme.AppWhite
import com.example.taskapp.ui.theme.TaskAppTheme
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TaskAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TaskApp(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

private data class TaskItem(
    val id: Long,
    val text: String,
    val isDone: Boolean
)

private const val TASK_PREFS = "task_app_prefs"
private const val TASKS_KEY = "tasks_json"

@Composable
private fun TaskApp(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var tasks by remember { mutableStateOf(loadTasks(context)) }
    var newTaskText by rememberSaveable { mutableStateOf("") }
    var editingTaskId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editingText by rememberSaveable { mutableStateOf("") }

    fun persist(updatedTasks: List<TaskItem>) {
        tasks = updatedTasks
        saveTasks(context, updatedTasks)
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Мои задачи",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Создавай задачи",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(20.dp))

            AddTaskBlock(
                value = newTaskText,
                onValueChange = { newTaskText = it },
                onAddClick = {
                    val cleanText = newTaskText.trim()
                    if (cleanText.isNotEmpty()) {
                        persist(
                            listOf(
                                TaskItem(
                                    id = System.currentTimeMillis(),
                                    text = cleanText,
                                    isDone = false
                                )
                            ) + tasks
                        )
                        newTaskText = ""
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))
            TaskSummary(
                totalTasks = tasks.size,
                completedTasks = tasks.count { it.isDone }
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (tasks.isEmpty()) {
                EmptyState(modifier = Modifier.fillMaxWidth())
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items = tasks, key = { it.id }) { task ->
                        TaskCard(
                            task = task,
                            isEditing = editingTaskId == task.id,
                            editingText = editingText,
                            onCheckedChange = { checked ->
                                persist(
                                    tasks.map { item ->
                                        if (item.id == task.id) item.copy(isDone = checked) else item
                                    }
                                )
                            },
                            onDeleteClick = {
                                if (editingTaskId == task.id) {
                                    editingTaskId = null
                                    editingText = ""
                                }
                                persist(tasks.filterNot { it.id == task.id })
                            },
                            onEditClick = {
                                editingTaskId = task.id
                                editingText = task.text
                            },
                            onEditingTextChange = { editingText = it },
                            onSaveEdit = {
                                val cleanText = editingText.trim()
                                if (cleanText.isNotEmpty()) {
                                    persist(
                                        tasks.map { item ->
                                            if (item.id == task.id) {
                                                item.copy(text = cleanText)
                                            } else {
                                                item
                                            }
                                        }
                                    )
                                    editingTaskId = null
                                    editingText = ""
                                }
                            },
                            onCancelEdit = {
                                editingTaskId = null
                                editingText = ""
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddTaskBlock(
    value: String,
    onValueChange: (String) -> Unit,
    onAddClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AppWhite),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Новая задача") },
                placeholder = { Text("Например, купить продукты") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onAddClick,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AppGreen,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Добавить")
            }
        }
    }
}

@Composable
private fun TaskSummary(
    totalTasks: Int,
    completedTasks: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryCard(
            title = "Всего",
            value = totalTasks.toString(),
            modifier = Modifier.weight(1f)
        )
        SummaryCard(
            title = "Готово",
            value = completedTasks.toString(),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = AppGreenLight),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun TaskCard(
    task: TaskItem,
    isEditing: Boolean,
    editingText: String,
    onCheckedChange: (Boolean) -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit,
    onEditingTextChange: (String) -> Unit,
    onSaveEdit: () -> Unit,
    onCancelEdit: () -> Unit
) {
    val cardColor = if (task.isDone) AppGreenLight else AppWhite
    val textColor = if (task.isDone) AppGreen else Color.Black

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AppGreen.copy(alpha = 0.25f), RoundedCornerShape(22.dp)),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                Checkbox(
                    checked = task.isDone,
                    onCheckedChange = onCheckedChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = AppGreen,
                        uncheckedColor = Color.Black,
                        checkmarkColor = Color.Black
                    )
                )
                Spacer(modifier = Modifier.width(8.dp))

                if (isEditing) {
                    OutlinedTextField(
                        value = editingText,
                        onValueChange = onEditingTextChange,
                        modifier = Modifier.weight(1f),
                        label = { Text("Изменить задачу") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                } else {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.text,
                            style = MaterialTheme.typography.titleMedium,
                            color = textColor,
                            fontWeight = if (task.isDone) FontWeight.SemiBold else FontWeight.Medium,
                            textDecoration = if (task.isDone) TextDecoration.LineThrough else null
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (task.isDone) "Выполнено" else "В процессе",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (isEditing) {
                    TextButton(onClick = onCancelEdit) {
                        Text("Отмена", color = Color.Black)
                    }
                    TextButton(onClick = onSaveEdit) {
                        Text("Сохранить", color = AppGreen)
                    }
                } else {
                    TextButton(onClick = onEditClick) {
                        Text("Изменить", color = Color.Black)
                    }
                    TextButton(onClick = onDeleteClick) {
                        Text("Удалить", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(AppGreenLight, RoundedCornerShape(24.dp))
            .padding(24.dp)
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = "Список пока пуст",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Добавь первую задачу выше",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun saveTasks(context: Context, tasks: List<TaskItem>) {
    val jsonArray = JSONArray()
    tasks.forEach { task ->
        jsonArray.put(
            JSONObject().apply {
                put("id", task.id)
                put("text", task.text)
                put("isDone", task.isDone)
            }
        )
    }

    context
        .getSharedPreferences(TASK_PREFS, Context.MODE_PRIVATE)
        .edit()
        .putString(TASKS_KEY, jsonArray.toString())
        .apply()
}

private fun loadTasks(context: Context): List<TaskItem> {
    val savedJson = context
        .getSharedPreferences(TASK_PREFS, Context.MODE_PRIVATE)
        .getString(TASKS_KEY, null)
        ?: return emptyList()

    return runCatching {
        val jsonArray = JSONArray(savedJson)
        buildList {
            for (index in 0 until jsonArray.length()) {
                val item = jsonArray.getJSONObject(index)
                add(
                    TaskItem(
                        id = item.getLong("id"),
                        text = item.getString("text"),
                        isDone = item.getBoolean("isDone")
                    )
                )
            }
        }
    }.getOrDefault(emptyList())
}

@Preview(showBackground = true)
@Composable
private fun TaskAppPreview() {
    TaskAppTheme {
        TaskApp()
    }
}
