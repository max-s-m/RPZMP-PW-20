package com.example.pw20

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.pw20.ui.CustomLevel1
import com.example.pw20.ui.CustomLevel2
import com.example.pw20.ui.CustomLevel3
import com.example.pw20.ui.LevelSelector

private val CustomWidgetPalette = lightColorScheme(
    primary = Color(0xFF00695C),
    secondary = Color(0xFFD84315)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = CustomWidgetPalette) {
                var selectedLevel by remember { mutableStateOf(ComplexityLevel.BASIC) }
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column {
                        LevelSelector(selected = selectedLevel, onSelect = { selectedLevel = it })
                        when (selectedLevel) {
                            ComplexityLevel.BASIC -> CustomLevel1()
                            ComplexityLevel.MEDIUM -> CustomLevel2()
                            ComplexityLevel.ADVANCED -> CustomLevel3()
                        }
                    }
                }
            }
        }
    }
}