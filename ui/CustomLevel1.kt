package com.example.pw20.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw20.viewmodel.CustomSensorUiViewModel

@Composable
fun CustomLevel1(vm: CustomSensorUiViewModel = viewModel()) {
    val data by vm.sensorData.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Базовий компонент: індикатор нахилу", style = MaterialTheme.typography.titleMedium)
        TiltBubbleIndicator(accelX = data.accelX, accelY = data.accelY)
        Text("X=${String.format("%.2f", data.accelX)}, Y=${String.format("%.2f", data.accelY)} м/с²")
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { vm.testTiltPreset(-5.5f, 3.2f, 0f) }, modifier = Modifier.weight(1f)) {
                Text("Тест нахилу 1")
            }
            OutlinedButton(onClick = { vm.testTiltPreset(4.8f, -4.0f, 0f) }, modifier = Modifier.weight(1f)) {
                Text("Тест нахилу 2")
            }
        }
    }
}