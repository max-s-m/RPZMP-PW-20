package com.example.pw20.viewmodel

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import com.example.pw20.data.DualSensorSnapshot
import com.example.pw20.data.DualSensorSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ComponentAccent(val title: String, val color: Color) {
    TEAL("Бірюзовий", Color(0xFF00796B)),
    ORANGE("Бурштиновий", Color(0xFFE65100)),
    INDIGO("Синій", Color(0xFF283593))
}

class CustomSensorUiViewModel(application: Application) : AndroidViewModel(application) {
    private val sensorSource = DualSensorSource(application)

    val sensorData: StateFlow<DualSensorSnapshot> = sensorSource.snapshot

    private val _accent = MutableStateFlow(ComponentAccent.TEAL)
    val accent: StateFlow<ComponentAccent> = _accent.asStateFlow()

    private val _scaleFactor = MutableStateFlow(1.0f)
    val scaleFactor: StateFlow<Float> = _scaleFactor.asStateFlow()

    private val _showCompassGrid = MutableStateFlow(true)
    val showCompassGrid: StateFlow<Boolean> = _showCompassGrid.asStateFlow()

    init {
        sensorSource.start()
    }

    fun setAccent(accent: ComponentAccent) { _accent.value = accent }
    fun setScaleFactor(scale: Float) { _scaleFactor.value = scale.coerceIn(0.7f, 1.5f) }
    fun toggleCompassGrid() { _showCompassGrid.value = !_showCompassGrid.value }

    fun testTiltPreset(ax: Float, ay: Float, gz: Float) {
        sensorSource.applyEmulatorTilt(ax, ay, gz)
    }

    override fun onCleared() {
        super.onCleared()
        sensorSource.stop()
    }
}