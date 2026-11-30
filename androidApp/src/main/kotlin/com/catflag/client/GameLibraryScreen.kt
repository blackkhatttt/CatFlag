package com.catflag.client

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.catflag.shared.games.GameCatalog
import com.catflag.shared.games.GameModuleStatus

@Composable
fun GameLibraryScreen(modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    val games = GameCatalog.search(query)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "GAME LIBRARY",
            color = Color(0xFF38BDF8),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Browse supported and planned game modules. Each game only exposes actions verified for that title and platform.",
            color = Color.LightGray,
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text("Search games or categories") }
        )
        Text(
            "${games.size} games in the catalog",
            color = Color.LightGray,
            style = MaterialTheme.typography.labelMedium
        )

        games.forEach { game ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF172338))
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row {
                        Text(
                            game.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            game.status.label.uppercase(),
                            color = if (game.status == GameModuleStatus.ACTIVE) Color(0xFF86EFAC) else Color(0xFFFCD34D),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Text(game.category, color = Color(0xFF38BDF8), style = MaterialTheme.typography.labelSmall)
                    Text(game.description, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Platforms: ${game.platforms.joinToString { it.label }}",
                        color = Color.LightGray,
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (game.availableCapabilities.isNotEmpty()) {
                        Text("Available now", color = Color(0xFF86EFAC), fontWeight = FontWeight.SemiBold)
                        game.availableCapabilities.forEach { capability ->
                            Text("• ${capability.label}", color = Color.White, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    if (game.plannedCapabilities.isNotEmpty()) {
                        Text(
                            if (game.status == GameModuleStatus.ACTIVE) "Planned additions" else "Planned capabilities",
                            color = Color(0xFFFCD34D),
                            fontWeight = FontWeight.SemiBold
                        )
                        game.plannedCapabilities.forEach { capability ->
                            Text("• ${capability.label}", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        if (games.isEmpty()) {
            Text("No games match your search.", color = Color.LightGray)
        }
        Text(
            "Game modules are built into CatFlag in this release. Downloadable third-party code modules are not supported.",
            color = Color.Gray,
            style = MaterialTheme.typography.labelSmall
        )
    }
}
