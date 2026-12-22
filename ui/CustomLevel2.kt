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
fun CustomLevel2(vm: CustomSensorUiViewModel = viewModel()) {
    val data by vm.sensorData.collectAsState()
    val accent by vm.accent.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Середній компонент: кругова шкала", style = MaterialTheme.typography.titleMedium)
        AnimatedRadialTiltGauge(totalAccel = data.totalAccel, accentColor = accent.color)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { vm.testTiltPreset(6.5f, 5.0f, 0f) }, modifier = Modifier.weight(1f)) {
                Text("Струс")
            }
            OutlinedButton(onClick = { vm.testTiltPreset(0f, 0f, 0f) }, modifier = Modifier.weight(1f)) {
                Text("Спокій")
            }
        }
    }
}