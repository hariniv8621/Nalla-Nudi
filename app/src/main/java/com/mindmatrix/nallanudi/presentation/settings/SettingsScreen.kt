package com.mindmatrix.nallanudi.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.mindmatrix.nallanudi.presentation.navigation.Route

@Composable
fun SettingsScreen(navController: NavHostController, viewModel: SettingsViewModel = hiltViewModel()) {
    val settings = viewModel.settings.collectAsState().value
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        SettingSwitch("Dark mode", settings.darkMode, viewModel::dark)
        SettingSwitch("Notifications", settings.notificationsEnabled, viewModel::notifications)
        SettingSwitch("Offline sync", settings.offlineSyncEnabled, viewModel::offline)
        Text("Language selector: ${settings.preferredLanguage}")
        Text("Text size")
        Slider(value = settings.textScale, onValueChange = viewModel::textScale, valueRange = 0.9f..1.4f)
        Button(onClick = {
            viewModel.logout()
            navController.navigate(Route.Login.value) { popUpTo(Route.Home.value) { inclusive = true } }
        }, modifier = Modifier.fillMaxWidth()) { Text("Logout") }
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.titleMedium)
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
