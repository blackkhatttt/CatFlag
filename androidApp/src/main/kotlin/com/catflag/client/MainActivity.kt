package com.catflag.client

import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import com.catflag.shared.fflags.FFlagsManager
import com.catflag.shared.fflags.FastFlagConfiguration
import com.catflag.shared.fflags.RobloxAllowlist
import com.catflag.shared.models.FlagEntry
import com.catflag.shared.models.FlagType
import rikka.shizuku.Shizuku

private val CatBackground = Color(0xFF0B1120)
private val CatSurface = Color(0xFF172338)
private val CatAccent = Color(0xFF38BDF8)
private const val SHIZUKU_PERMISSION_REQUEST = 4102

private data class ShizukuUiState(
    val serviceRunning: Boolean = false,
    val permissionGranted: Boolean = false,
    val uid: Int? = null,
    val message: String = "Checking Shizuku..."
)

class MainActivity : ComponentActivity() {

    private var shizukuState by mutableStateOf(ShizukuUiState())

    private val binderReceivedListener = Shizuku.OnBinderReceivedListener {
        refreshShizukuState()
    }
    private val binderDeadListener = Shizuku.OnBinderDeadListener {
        refreshShizukuState()
    }
    private val permissionResultListener =
        Shizuku.OnRequestPermissionResultListener { requestCode, grantResult ->
            if (requestCode == SHIZUKU_PERMISSION_REQUEST) {
                refreshShizukuState()
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    shizukuState = shizukuState.copy(message = "Permission granted.")
                } else {
                    shizukuState = shizukuState.copy(message = "Permission denied.")
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Shizuku.addBinderReceivedListenerSticky(binderReceivedListener)
        Shizuku.addBinderDeadListener(binderDeadListener)
        Shizuku.addRequestPermissionResultListener(permissionResultListener)
        refreshShizukuState()
        setContent { CatFlagApp(shizukuState, ::refreshShizukuState, ::requestShizukuPermission) }
    }

    override fun onResume() {
        super.onResume()
        refreshShizukuState()
    }

    override fun onDestroy() {
        Shizuku.removeBinderReceivedListener(binderReceivedListener)
        Shizuku.removeBinderDeadListener(binderDeadListener)
        Shizuku.removeRequestPermissionResultListener(permissionResultListener)
        super.onDestroy()
    }

    private fun refreshShizukuState() {
        val running = try {
            Shizuku.pingBinder()
        } catch (_: Exception) {
            false
        }

        if (!running) {
            shizukuState = ShizukuUiState(
                message = "Service not detected. Start Shizuku and check again."
            )
            return
        }

        try {
            val granted = Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
            val uid = Shizuku.getUid()
            shizukuState = ShizukuUiState(
                serviceRunning = true,
                permissionGranted = granted,
                uid = uid,
                message = if (granted) "Shizuku is connected and authorized."
                else "Shizuku is connected; CatFlag permission is required."
            )
        } catch (_: Exception) {
            shizukuState = ShizukuUiState(
                serviceRunning = true,
                message = "Shizuku responded, but CatFlag could not check its permission."
            )
        }
    }

    private fun requestShizukuPermission() {
        if (!Shizuku.pingBinder()) {
            shizukuState = shizukuState.copy(
                message = "Start the Shizuku service first."
            )
            return
        }

        try {
            if (Shizuku.isPreV11()) {
                shizukuState = shizukuState.copy(
                    message = "This Shizuku service version is not supported. Please update it."
                )
                return
            }

            if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                refreshShizukuState()
                return
            }

            Shizuku.requestPermission(SHIZUKU_PERMISSION_REQUEST)
        } catch (error: Exception) {
            shizukuState = shizukuState.copy(
                message = "Could not request permission: ${error.message ?: "error desconocido"}"
            )
        }
    }
}

@Composable
private fun CatFlagApp(
    shizukuState: ShizukuUiState,
    onRefreshShizuku: () -> Unit,
    onRequestShizukuPermission: () -> Unit
) {
    var selected by remember { mutableStateOf("Home") }
    val pages = listOf("Home", "FFlags", "Games", "Profiles", "Performance", "Settings")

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
                "Games" -> GameLibraryScreen(Modifier.padding(padding))
                "Performance" -> ShizukuScreen(
                    state = shizukuState,
                    onRefresh = onRefreshShizuku,
                    onRequestPermission = onRequestShizukuPermission,
                    modifier = Modifier.padding(padding)
                )
                else -> Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("CATFLAG", color = CatAccent, style = MaterialTheme.typography.titleLarge)
                    Text(selected, color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        when (selected) {
                            "Home" -> "CatFlag Android Optimizer 0.2.0 — device diagnostics and Roblox tools."
                            "Profiles" -> "Profiles will be available in a future update."
                            else -> "CatFlag settings."
                        },
                        color = Color.LightGray
                    )
                }
            }
        }
    }
}

@Composable
private fun ShizukuScreen(
    state: ShizukuUiState,
    onRefresh: () -> Unit,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("ANDROID OPTIMIZER", color = CatAccent, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Shizuku connection", color = Color.White, style = MaterialTheme.typography.headlineSmall)

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CatSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Service status", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Surface(
                        color = if (state.serviceRunning) Color(0xFF14532D) else Color(0xFF7F1D1D),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            if (state.serviceRunning) "ACTIVE" else "INACTIVE",
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Text(state.message, color = Color.LightGray)
                if (state.serviceRunning) {
                    Text(
                        "CatFlag permission: ${if (state.permissionGranted) "granted" else "pending"}",
                        color = if (state.permissionGranted) Color(0xFF86EFAC) else Color(0xFFFCD34D)
                    )
                    state.uid?.let {
                        Text(
                            "Service identity: ${if (it == 0) "Root (UID 0)" else if (it == 2000) "ADB / Shell (UID 2000)" else "UID $it"}",
                            color = Color.LightGray,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Button(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
                    Text("Check connection")
                }
                Button(
                    onClick = onRequestPermission,
                    enabled = state.serviceRunning && !state.permissionGranted,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (state.permissionGranted) "CatFlag is already authorized" else "Request permission")
                }
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = CatSurface)) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("How will CatFlag use Shizuku?", color = Color.White, fontWeight = FontWeight.Bold)
                Text(
                    "The initial integration detects the service and manages permission. Advanced operations will be added individually, with clear explanations and permission checks.",
                    color = Color.LightGray
                )
                Text(
                    "Shizuku does not automatically grant root access. Available operations depend on whether it was started through ADB or root, and on the Android version.",
                    color = Color.LightGray,
                    style = MaterialTheme.typography.bodySmall
                )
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

    val context = LocalContext.current
    var transferMessage by remember { mutableStateOf("") }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            transferMessage = runCatching {
                val json = FastFlagConfiguration.exportJson(manager.all())
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(json) }
                    ?: error("Could not open the destination file.")
                "Configuration exported successfully."
            }.getOrElse { "Could not export: ${it.message ?: "error desconocido"}" }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            transferMessage = runCatching {
                val content = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Could not read the file.")
                val imported = FastFlagConfiguration.importJson(content)
                imported.forEach { flag ->
                    val errors = manager.upsert(flag)
                    require(errors.isEmpty()) { errors.joinToString("; ") }
                }
                refresh()
                "Imported ${imported.size} allowlisted FastFlags."
            }.getOrElse { "Could not import: ${it.message ?: "error desconocido"}" }
        }
    }
    val visibleFlags = manager.search(query)
    val visibleAllowedFlags = RobloxAllowlist.entries.filter {
        query.isBlank() ||
            it.name.contains(query, ignoreCase = true) ||
            it.category.contains(query, ignoreCase = true)
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("FFLAGS EDITOR", color = CatAccent, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Configure local flags and browse Roblox's published allowlist snapshot.", color = Color.LightGray, style = MaterialTheme.typography.bodyMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !showAllowlist,
                onClick = { showAllowlist = false; query = ""; validationError = "" },
                label = { Text("My FFlags") }
            )
            FilterChip(
                selected = showAllowlist,
                onClick = { showAllowlist = true; query = ""; validationError = "" },
                label = { Text("Roblox Allowlist") }
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { exportLauncher.launch("ClientAppSettings.json") },
                enabled = flags.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) { Text("Export JSON") }
            OutlinedButton(
                onClick = { importLauncher.launch(arrayOf("application/json", "text/json", "text/plain")) },
                modifier = Modifier.weight(1f)
            ) { Text("Import JSON") }
        }
        if (transferMessage.isNotBlank()) {
            Text(transferMessage, color = if (transferMessage.startsWith("No se pudo")) MaterialTheme.colorScheme.error else Color(0xFF86EFAC), style = MaterialTheme.typography.bodySmall)
        }

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = { Text(if (showAllowlist) "Search flags or categories" else "Search by name or category") }
        )

        if (showAllowlist) {
            Card(colors = CardDefaults.cardColors(containerColor = CatSurface)) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("ROBLOX ALLOWLIST SNAPSHOT", color = CatAccent, fontWeight = FontWeight.Bold)
                    Text("${RobloxAllowlist.entries.size} flags included in this snapshot.", color = Color.White)
                    Text(RobloxAllowlist.STATUS, color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    Text("Reviewed: ${RobloxAllowlist.REVIEWED_ON}", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                    Text("Roblox publishes allowed names, not recommended values. Choose values only after reviewing current official documentation.", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                }
            }

            if (visibleAllowedFlags.isEmpty()) {
                Text("No flags found.", color = Color.LightGray)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    visibleAllowedFlags.forEach { allowed ->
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
                                    Text("Configurar en My FFlags")
                                }
                            }
                        }
                    }
                }
            }

            Text("Official source: Roblox Developer Forum", color = CatAccent, style = MaterialTheme.typography.labelSmall)
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = !advanced, onClick = { advanced = false }, label = { Text("Simple") })
                FilterChip(selected = advanced, onClick = { advanced = true }, label = { Text("Advanced") })
                Spacer(Modifier.weight(1f))
                Text("${flags.size} flags", color = Color.LightGray, modifier = Modifier.align(Alignment.CenterVertically))
            }

            if (validationError.isNotBlank()) {
                Text(validationError, color = MaterialTheme.colorScheme.error)
            }

            if (flags.isEmpty()) {
                Card(colors = CardDefaults.cardColors(containerColor = CatSurface)) {
                    Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Your list is empty", color = Color.White, fontWeight = FontWeight.Bold)
                        Text("Add a FFlag or select one from Roblox's published allowlist snapshot.", color = Color.LightGray)
                    }
                }
            } else if (visibleFlags.isEmpty()) {
                Text("No matches found.", color = Color.LightGray)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    visibleFlags.forEach { flag ->
                        FlagRow(
                            flag = flag,
                            advanced = advanced,
                            onClick = { editing = flag; showEditor = true; validationError = "" },
                            onBooleanChange = { enabled ->
                                val errors = manager.upsert(flag.copy(value = enabled.toString()))
                                validationError = errors.joinToString()
                                refresh()
                            },
                            onDelete = { manager.remove(flag.name); refresh() }
                        )
                    }
                }
            }

            Button(
                onClick = { editing = null; showEditor = true; validationError = "" },
                modifier = Modifier.fillMaxWidth()
            ) { Text("＋  Add FFlag") }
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
                Switch(checked = flag.value.equals("true", ignoreCase = true), onCheckedChange = onBooleanChange)
            } else {
                TextButton(onClick = onClick) { Text("Edit") }
            }
            if (advanced) {
                TextButton(onClick = onDelete) { Text("Remove", color = Color(0xFFFF8A80)) }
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
        title = { Text(if (initial == null) "Add FFlag" else "Configure FFlag") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Name") }, singleLine = true)
                OutlinedTextField(value, { value = it }, label = { Text("Value") }, singleLine = true)
                OutlinedTextField(category, { category = it }, label = { Text("Category") }, singleLine = true)
                Box {
                    OutlinedButton(onClick = { typeMenu = true }) { Text("Type: ${type.name}") }
                    DropdownMenu(expanded = typeMenu, onDismissRequest = { typeMenu = false }) {
                        FlagType.values().forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.name) },
                                onClick = { type = option; typeMenu = false }
                            )
                        }
                    }
                }
                Text("Enter a valid value. CatFlag does not invent recommended values.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(FlagEntry(name.trim(), value, type, category.trim().ifBlank { "General" }))
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
