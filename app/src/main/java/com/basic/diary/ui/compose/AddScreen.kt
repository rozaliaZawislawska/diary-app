package com.basic.diary.ui.compose
import com.basic.diary.R

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.basic.diary.db.entity.DiaryEntry
import com.basic.diary.ui.DiaryEntryViewModel
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddDiaryEntryScreen(
    navController: NavController,
    diaryViewModel: DiaryEntryViewModel,
) {
    var title by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }
    var imageUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var audioUriString by rememberSaveable { mutableStateOf<String?>(null) }
    var latitude by rememberSaveable { mutableStateOf(0.0) }
    var longitude by rememberSaveable { mutableStateOf(0.0) }



    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.addNewEntry)) })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                if (title.isNotBlank() && content.isNotBlank()) {
                    val newEntry = DiaryEntry(
                        title = title,
                        content = content,
                        imageUri = imageUriString ?: "",
                        audioUri = audioUriString ?: "",
                        longitude = longitude,
                        latitude = latitude,
                        date = Date().time
                    )
                    diaryViewModel.addDiaryEntry(newEntry)
                    navController.popBackStack()
                    }
            }) {
                Icon(Icons.Filled.Save, contentDescription = "Zapisz wpis")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.title)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                )
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text(stringResource(R.string.content)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 150.dp),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences
                )
            )

            // Sekcja dodawania obrazka
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                ImageSection(
                    onImageUriChanged = { newImageString ->
                        imageUriString = newImageString
                    })
            }
            imageUriString?.let { uriStr ->
                AsyncImage(
                    model = Uri.parse(uriStr),
                    contentDescription = "Wybrany obrazek",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
            }

            // Wybór audio
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                AudioSection(
                    audioUriString = audioUriString,
                    onAudioUriChanged = { newUriString ->
                        audioUriString = newUriString
                    }
                )
            }

            // Wybór lokalizacji

            LocationSection(
                latitudeChange = {newLatitude -> latitude = newLatitude},
                longitudeChange = {newLongitude -> longitude = newLongitude}
            )


            Spacer(modifier = Modifier.height(64.dp))
        }
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDiaryEntryScreen(
    navController: NavController,
    diaryViewModel: DiaryEntryViewModel,
    entryId: Int
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var imageUriString by remember { mutableStateOf<String?>(null) }
    var audioUriString by remember { mutableStateOf<String?>(null) }
    var latitude by remember { mutableStateOf(0.0) }
    var longitude by remember { mutableStateOf(0.0) }
    var originalDate by remember { mutableStateOf(0L) }

    LaunchedEffect(key1 = entryId) {
        diaryViewModel.getEntryById(entryId).collect { entryToEdit ->
            if (entryToEdit != null) {
                title = entryToEdit.title
                content = entryToEdit.content
                imageUriString = entryToEdit.imageUri
                audioUriString = entryToEdit.audioUri
                latitude = entryToEdit.latitude
                longitude = entryToEdit.longitude
                originalDate = entryToEdit.date
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.edit_entry)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    if (title.isNotBlank()) {
                        val updatedEntry = DiaryEntry(
                            id = entryId,
                            title = title,
                            content = content,
                            imageUri = imageUriString,
                            audioUri = audioUriString,
                            latitude = latitude,
                            longitude = longitude,
                            date = originalDate
                        )
                        diaryViewModel.updateDiaryEntry(updatedEntry)
                        Toast.makeText(context, "Wpis zaktualizowany!", Toast.LENGTH_SHORT).show()
                        navController.popBackStack()
                    } else {
                        Toast.makeText(context, "Tytuł nie może być pusty.", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Icon(Icons.Filled.Save, contentDescription = "Zapisz zmiany")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.title)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text(stringResource(R.string.content)) },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 150.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))


            ImageSection(onImageUriChanged = { newUri -> imageUriString = newUri })
            imageUriString?.takeIf { it.isNotBlank() }?.let { uriStr ->
                Text(stringResource(R.string.image))
                AsyncImage(
                    model = Uri.parse(uriStr),
                    contentDescription = stringResource(R.string.image),
                    modifier = Modifier.fillMaxWidth().height(200.dp).padding(vertical = 8.dp),
                    contentScale = ContentScale.Fit
                )
            }
            Spacer(modifier = Modifier.height(16.dp))

            AudioSection(
                audioUriString = audioUriString,
                onAudioUriChanged = { newUri -> audioUriString = newUri }
            )
            Spacer(modifier = Modifier.height(16.dp))


            Text("Zapisana lokalizacja:")
            Text(stringResource(R.string.latitude) +  latitude + stringResource(R.string.longitude) + longitude)
            MiejscowoscDisplay(latitude = latitude, longitude = longitude)
        }
    }
}


