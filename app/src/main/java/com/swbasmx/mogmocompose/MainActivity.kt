package com.swbasmx.mogmocompose

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.swbasmx.mogmocompose.data.AppDatabase
import com.swbasmx.mogmocompose.data.Repository
import com.swbasmx.mogmocompose.ui.navigation.MogmoNavHost
import com.swbasmx.mogmocompose.ui.theme.MogmoTheme
import com.swbasmx.mogmocompose.ui.viewmodel.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val db = remember { AppDatabase.getInstance(context) }
            val repo = remember { Repository(db.accountDao(), db.movementDao()) }
            val settingsVm: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(context))
            val dark by settingsVm.darkMode.collectAsState()
            MogmoTheme(darkTheme = dark) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    MogmoNavHost(repository = repo, settingsVm = settingsVm)
                }
            }
        }
    }
}