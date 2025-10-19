package com.basic.diary.ui.compose
import com.basic.diary.R

import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.basic.diary.db.entity.DiaryEntry
import com.basic.diary.ui.DiaryEntryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryDetailScreen(
    navController: NavController,
    diaryViewModel: DiaryEntryViewModel,
    entryId: Int
) {
    val entryState by diaryViewModel.getEntryById(entryId).collectAsState(initial = null)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.details) )},
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    entryState?.let { entry ->
                        IconButton(onClick = {
                            navController.navigate("editEntry/${entry.id}")
                        }) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edytuj wpis")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        val entry = entryState

        if (entry == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {

            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Data: ${
                        SimpleDateFormat(
                            "dd MMMM yyyy, HH:mm", 
                            Locale.getDefault()
                        ).format(Date(entry.date))
                    }",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )


                if (entry.content.isNotBlank()) {
                    Text(
                        text = entry.content,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                 entry.imageUri?.takeIf { it.isNotBlank() }?.let { uriString ->
                    AsyncImage(
                        model = Uri.parse(uriString),
                        contentDescription = stringResource(R.string.image),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .padding(bottom = 16.dp),
                        contentScale = ContentScale.Fit
                    )
                }


                entry.audioUri?.takeIf { it.isNotBlank() }?.let { uriString ->
                    AudioPlayer(
                        audioUriString = uriString
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }


                if (entry.latitude != 0.0 || entry.longitude != 0.0) {
                    Text(
                        stringResource(R.string.location),
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    MiejscowoscDisplay(latitude = entry.latitude, longitude = entry.longitude)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

