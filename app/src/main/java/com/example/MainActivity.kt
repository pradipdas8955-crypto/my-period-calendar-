package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.PeriodDatabase
import com.example.data.PeriodRepository
import com.example.data.UserPreferencesRepository
import com.example.ui.PeriodCalendarApp
import com.example.ui.PeriodViewModel
import com.example.ui.theme.PeriodCalendarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = PeriodDatabase.getInstance(applicationContext)
        val preferencesRepository = UserPreferencesRepository(applicationContext)
        val repository = PeriodRepository(
            dao = database.periodEntryDao(),
            preferencesRepository = preferencesRepository
        )

        setContent {
            PeriodCalendarTheme {
                val periodViewModel: PeriodViewModel = viewModel(
                    factory = PeriodViewModel.Factory(repository)
                )
                PeriodCalendarApp(viewModel = periodViewModel)
            }
        }
    }
}
