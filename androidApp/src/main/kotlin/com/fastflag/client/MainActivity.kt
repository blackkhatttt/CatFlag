package com.fastflag.client

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CatBackground = Color(0xFF0B1120)
private val CatAccent = Color(0xFF38BDF8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CatFlagApp() }
    }
}

@Composable
private fun CatFlagApp() {
    var selected by remember { mutableStateOf("Inicio") }
    val pages = listOf("Inicio", "FFlags", "Perfiles", "Rendimiento", "Ajustes")
    MaterialTheme {
        Scaffold(
            containerColor = CatBackground,
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF172338)) {
                    pages.forEach { page ->
                        NavigationBarItem(
                            selected = selected == page,
                            onClick = { selected = page },
                            icon = { Text(page.take(1)) },
                            label = { Text(page) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("CATFLAG", color = CatAccent, style = MaterialTheme.typography.titleLarge)
                Text(selected, color = Color.White, style = MaterialTheme.typography.headlineMedium)
                Text(
                    when (selected) {
                        "Inicio" -> "CatFlag 0.1.0 — estructura inicial."
                        "FFlags" -> "Editor sencillo y avanzado: módulo en desarrollo."
                        "Perfiles" -> "Importación y exportación JSON: módulo en desarrollo."
                        "Rendimiento" -> "Monitor de métricas: módulo en desarrollo."
                        else -> "Configuración de CatFlag."
                    },
                    color = Color.LightGray
                )
            }
        }
    }
}
