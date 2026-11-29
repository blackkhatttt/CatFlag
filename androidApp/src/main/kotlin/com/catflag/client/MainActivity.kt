package com.catflag.client

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.catflag.shared.fflags.FFlagsManager
import com.catflag.shared.fflags.RobloxAllowlist
import com.catflag.shared.models.FlagEntry
import com.catflag.shared.models.FlagType

private val CatBackground = Color(0xFF0B1120)
private val CatSurface = Color(0xFF172338)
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

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = CatAccent,
            background = CatBackground,
            surface = CatSurface
        )
    ) {
        Scaffold(
            containerColor = CatBackground,
            bottomBar = {
                NavigationBar(containerColor = CatSurface) {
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
            when (selected) {
                "FFlags" -> FlagEditorScreen(Modifier.padding(padding))
                "Rendimiento" -> DevicePerformanceScreen(Modifier.padding(padding))
                else -> Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("CATFLAG", color = CatAccent, style = MaterialTheme.typography.titleLarge)
                    Text(selected, color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        when (selected) {
                            "Inicio" -> "CatFlag Android Optimizer 0.2.0 — diagnóstico del dispositivo y herramientas Roblox."
                            "Perfiles" -> "Los perfiles estarán disponibles en una próxima actualización."
                            "Rendimiento" -> "Diagnóstico local del dispositivo disponible."
                            else -> "Configuración de CatFlag."
                        },
                        color = Color.LightGray
                    )
                }
            }
        }
    }
}

@Composable
private fun FlagEditorScreen(modifier: Modifier = Modifier) {
    val manager = remember { FFlagsManager() }
    val flags = remember { mutableStateListOf<FlagEntry>() }
    var query by remember { mutableStateOf("") }
    var advanced by remember { mutableStateOf(false) }
    var showAllowlist by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<FlagEntry?>(null) }
    var showEditor by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf("") }

    fun refresh() {
        flags.clear()
        flags.addAll(manager.all())
    }

    val visibleFlags = manager.search(query)
    val visibleAllowedFlags = RobloxAllowlist.entries.filter {
        query.isBlank() ||
            it.name.contains(query, ignoreCase = true) ||
            it.category.contains(query, ignoreCase = true)
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("EDITOR DE FFLAGS", color = CatAccent, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Configura flags locales y consulta el catálogo permitido por Roblox.", color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !showAllowlist,
                onClick = { showAllowlist = false; query = ""; validationError = "" },
                label = { Text("Mis FFlags") }
            )
            FilterChip(
                selected = showAllowlist,
                onClick = { showAllowlist = true; query = ""; validationError = "" },
                label = { Text("Roblox Allowlist") }
            )
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(if (showAllowlist) "Buscar flag o categoría" else "Buscar por nombre o categoría") }
        )

        if (showAllowlist) {
            Card(colors = CardDefaults.cardColors(containerColor = CatSurface)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ALLOWLIST OFICIAL DE ROBLOX", color = CatAccent, fontWeight = FontWeight.Bold)
                    Text("${RobloxAllowlist.entries.size} flags incluidas en esta revisión.", color = Color.White)
                    Text(RobloxAllowlist.STATUS, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Text("Revisado: ${RobloxAllowlist.REVIEWED_ON}", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                    Text("Roblox publica los nombres permitidos, no valores recomendados. Configura cada valor bajo tu propio criterio.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                }
            }

            if (visibleAllowedFlags.isEmpty()) {
                Text("No se encontraron flags.", color = Color.LightGray)
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visibleAllowedFlags, key = { it.name }) { allowed ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = CatSurface),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(allowed.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("${allowed.category} • ${allowed.type}", color = CatAccent, style = MaterialTheme.typography.labelSmall)
                                Text(allowed.description, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                                Button(
                                    onClick = {
                                        editing = FlagEntry(
                                            name = allowed.name,
                                            value = "",
                                            type = allowed.type,
                                            category = "Roblox / ${allowed.category}"
                                        )
                                        showEditor = true
                                        validationError = ""
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Configurar en Mis FFlags")
                                }
                            }
                        }
                    }
                }
            }

            Text("Fuente oficial: Roblox Developer Forum", color = CatAccent, style = MaterialTheme.typography.labelSmall)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !advanced,
                    onClick = { advanced = false },
                    label = { Text("Sencillo") }
                )
                FilterChip(
                    selected = advanced,
                    onClick = { advanced = true },
                    label = { Text("Avanzado") }
                )
                Spacer(Modifier.weight(1f))
                Text("${flags.size} flags", color = Color.LightGray, modifier = Modifier.align(Alignment.CenterVertically))
            }

            if (validationError.isNotBlank()) {
                Text(validationError, color = MaterialTheme.colorScheme.error)
            }

            if (flags.isEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = CatSurface)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Tu lista está vacía", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Añade una FFlag o selecciona una del catálogo oficial de Roblox.", color = Color.LightGray)
                    }
                }
            } else if (visibleFlags.isEmpty()) {
                Text("No se encontraron coincidencias.", color = Color.LightGray)
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visibleFlags, key = { it.name.lowercase() }) { flag ->
                        FlagRow(
                            flag = flag,
                            advanced = advanced,
                            onClick = {
                                editing = flag
                                showEditor = true
                                validationError = ""
                            },
                            onBooleanChange = { enabled ->
                                val errors = manager.upsert(flag.copy(value = enabled.toString()))
                                validationError = errors.joinToString()
                                refresh()
                            },
                            onDelete = {
                                manager.remove(flag.name)
                                refresh()
                            }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    editing = null
                    showEditor = true
                    validationError = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("＋  Añadir FFlag")
            }
        }
    }

    if (showEditor) {
        FlagEditDialog(
            initial = editing,
            onDismiss = { showEditor = false },
            onSave = { flag ->
                val errors = manager.upsert(flag)
                if (errors.isEmpty()) {
                    refresh()
                    validationError = ""
                    showEditor = false
                    showAllowlist = false
                } else {
                    validationError = errors.joinToString("\n")
                }
            }
        )
    }
}

@Composable
private fun FlagRow(
    flag: FlagEntry,
    advanced: Boolean,
    onClick: () -> Unit,
    onBooleanChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CatSurface),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(flag.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                if (advanced) {
                    Text("${flag.type}  •  ${flag.category}", color = CatAccent, style = MaterialTheme.typography.labelSmall)
                    Text(flag.value, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                } else {
                    Text("${flag.category}  •  ${flag.type}", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                    if (flag.type != FlagType.BOOLEAN) {
                        Text(flag.value, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            if (!advanced && flag.type == FlagType.BOOLEAN) {
                Switch(
                    checked = flag.value.equals("true", ignoreCase = true),
                    onCheckedChange = onBooleanChange
                )
            } else {
                TextButton(onClick = onClick) { Text("Editar") }
            }
            if (advanced) {
                TextButton(onClick = onDelete) { Text("Quitar", color = Color(0xFFFF8A80)) }
            }
        }
    }
}

@Composable
private fun FlagEditDialog(
    initial: FlagEntry?,
    onDismiss: () -> Unit,
    onSave: (FlagEntry) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var value by remember(initial) { mutableStateOf(initial?.value ?: "") }
    var category by remember(initial) { mutableStateOf(initial?.category ?: "General") }
    var type by remember(initial) { mutableStateOf(initial?.type ?: FlagType.BOOLEAN) }
    var typeMenu by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Añadir FFlag" else "Configurar FFlag") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, singleLine = true)
                OutlinedTextField(value, { value = it }, label = { Text("Valor") }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("Categoría") }, singleLine = true)
                Box {
                    OutlinedButton(onClick = { typeMenu = true }) {
                        Text("Tipo: ${type.name}")
                    }
                    DropdownMenu(expanded = typeMenu, onDismissRequest = { typeMenu = false }) {
                        FlagType.values().forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.name) },
                                onClick = { type = option; typeMenu = false }
                            )
                        }
                    }
                }
                Text("Introduce un valor válido. CatFlag no inventa valores recomendados.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(FlagEntry(name.trim(), value, type, category.trim().ifBlank { "General" }))
            }) { Text("Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
