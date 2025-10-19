package com.basic.diary.ui.compose

import android.os.Bundle
import androidx.activity.ComponentActivity
import com.basic.diary.R
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.basic.diary.db.DiaryEntriesDatabase
import com.basic.diary.db.entity.DiaryEntry
import com.basic.diary.ui.DiaryEntryViewModel
import com.basic.diary.util.AppInitializer


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val diaryDatabase = DiaryEntriesDatabase.getDatabase(this)
        val diaryViewModel = DiaryEntryViewModel(diaryDatabase.diaryEntryDao())
        AppInitializer.initializeDatabase(this)

        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            NavHost(
                navController = navController,
                startDestination = "DiaryEntriesApp"
            ){
                composable(route = "DiaryEntriesApp"){
                    DiaryEntriesApp(navController = navController, diaryViewModel = diaryViewModel)
                }
                composable(route = "AddDiaryEntryScreen"){
                    AddDiaryEntryScreen(navController = navController, diaryViewModel =diaryViewModel)
                }

                composable(
                    route = "entryDetail/{entryId}",
                    arguments = listOf(navArgument("entryId") {
                        type = NavType.IntType
                    })
                ) { backStackEntry ->
                    val entryId = backStackEntry.arguments?.getInt("entryId")
                    if (entryId != null) {
                        EntryDetailScreen(
                            navController = navController,
                            diaryViewModel = diaryViewModel,
                            entryId = entryId
                        )
                    } else {
                        Text("Błąd: Nie znaleziono ID wpisu.")
                    }
                }
                composable(
                    route = "editEntry/{entryId}",
                    arguments = listOf(navArgument("entryId") {
                        type = NavType.IntType
                    })
                ) { backStackEntry ->
                    val entryId = backStackEntry.arguments?.getInt("entryId")
                    if (entryId != null) {
                        EditDiaryEntryScreen(
                            navController = navController,
                            diaryViewModel = diaryViewModel,
                            entryId = entryId
                        )
                    } else {
                        Text("Błąd: Brak ID wpisu do edycji.")
                    }
                }
            }

        }
    }
}

@Composable
fun DiaryEntriesApp(navController: NavController, diaryViewModel: DiaryEntryViewModel = viewModel()) {
    val entries by diaryViewModel.diaryEntry.collectAsState(initial = emptyList())
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        Button(onClick = {
            navController.navigate("AddDiaryEntryScreen")
        }) {
            Text(stringResource(R.string.addNewEntry))
        }
        DiaryListScreen(
            entries = entries,
            onEntryClick = { entryId ->
                navController.navigate("entryDetail/$entryId")
            }
        )
    }

}

