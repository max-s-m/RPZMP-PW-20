package com.example.pw20.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw20.viewmodel.ComponentAccent
import com.example.pw20.viewmodel.CustomSensorUiViewModel

@Composable
fun CustomLevel3(vm: CustomSensorUiViewModel = viewModel()) {
    val data by vm.sensorData.collectAsState()
    val accent by vm.accent.collectAsState()
    val scale by vm.scaleFactor.collectAsState()
    val showGrid by vm.showCompassGrid.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Просунутий компонент: акселерометр + гіроскоп", style = MaterialTheme.typography.titleMedium)

            DualSensorVectorCompass(
                accelX = data.accelX,
                accelY = data.accelY,
                angularSpeed = data.angularSpeed,
                accentColor = accent.color,
                scaleFactor = scale,
                showGrid = showGrid
            )

            Text("Вектор: (${String.format("%.1f", data.accelX)}, ${String.format("%.1f", data.accelY)}) • Гіроскоп: ${String.format("%.2f", data.angularSpeed)} рад/с")

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ComponentAccent.entries.forEach { option ->
                    FilterChip(
                        selected = accent == option,
                        onClick = { vm.setAccent(option) },
                        label = { Text(option.title) }
                    )
                }
            }

            Text("Розмір компонента: ${String.format("%.2fx", scale)}", style = MaterialTheme.typography.bodySmall)
            Slider(value = scale, onValueChange = { vm.setScaleFactor(it) }, valueRange = 0.7f..1.4f)

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = showGrid, onCheckedChange = { vm.toggleCompassGrid() })
                Text("Показувати координатну сітку компаса")
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { vm.testTiltPreset(-6.2f, 4.4f, 3.8f) }, modifier = Modifier.weight(1f)) {
                    Text("Імпульс нахилу + оберт")
                }
                OutlinedButton(onClick = { vm.testTiltPreset(0f, 0f, 0f) }, modifier = Modifier.weight(1f)) {
                    Text("Скинути")
                }
            }
        }
    }
}