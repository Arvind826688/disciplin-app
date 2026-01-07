package com.disciplin.app.ui.tags

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusTagsScreen(onNavigateBack: () -> Unit) {
    var tags by remember { mutableStateOf(listOf("Study", "Work", "Reading", "Exercise", "Meditation", "Coding")) }
    var showAddDialog by remember { mutableStateOf(false) }
    var newTag by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Focus Tags") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, "Add Tag")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(modifier = Modifier.padding(16.dp)) {
                        Icon(Icons.Default.Info, null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text("Tags help you categorize focus sessions and track time by activity.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            items(tags) { tag ->
                Card {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Label, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(tag, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        IconButton(onClick = { tags = tags - tag }) {
                            Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
    
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false; newTag = "" },
            title = { Text("Add Tag") },
            text = {
                OutlinedTextField(value = newTag, onValueChange = { newTag = it }, label = { Text("Tag Name") }, singleLine = true)
            },
            confirmButton = {
                Button(onClick = { if (newTag.isNotBlank()) { tags = tags + newTag; newTag = ""; showAddDialog = false } }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false; newTag = "" }) { Text("Cancel") }
            }
        )
    }
}




