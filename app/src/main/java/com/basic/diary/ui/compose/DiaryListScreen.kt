package com.basic.diary.ui.compose

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.basic.diary.db.entity.DiaryEntry

@Composable
fun EntryItem(entry: DiaryEntry, onEntryClick: (Int) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onEntryClick(entry.id) }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = entry.title, style = MaterialTheme.typography.bodyMedium)
            //Text(text = entry.content, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun DiaryListScreen(entries: List<DiaryEntry>, onEntryClick: (Int) -> Unit) {

    Column(modifier = Modifier.padding(16.dp)) {
        LazyColumn {
            items(items = entries, key = { entry -> entry.id }) { entry ->
                EntryItem(entry = entry, onEntryClick = onEntryClick)
            }
        }
    }
}