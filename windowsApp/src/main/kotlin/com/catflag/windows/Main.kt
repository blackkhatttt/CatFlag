package com.catflag.windows

import com.catflag.shared.fflags.FastFlagConfiguration
import com.catflag.shared.fflags.RobloxAllowlist
import com.catflag.shared.models.FlagEntry
import com.catflag.windows.fflags.WindowsFastFlagApplier
import javafx.application.Application
import javafx.geometry.Insets
import javafx.scene.Scene
import javafx.scene.control.Alert
import javafx.scene.control.Button
import javafx.scene.control.CheckBox
import javafx.scene.control.Label
import javafx.scene.control.ListView
import javafx.scene.control.ScrollPane
import javafx.scene.control.TextField
import javafx.scene.layout.BorderPane
import javafx.scene.layout.HBox
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.stage.DirectoryChooser
import javafx.stage.FileChooser
import javafx.stage.Stage
import java.nio.file.Files

private data class FlagEditorRow(
    val checkBox: CheckBox,
    val value: TextField
)

class Main : Application() {
    private val editorRows = linkedMapOf<String, FlagEditorRow>()

    override fun start(stage: Stage) {
        val title = Label("CatFlag")
        title.style = "-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #38BDF8;"
        val subtitle = Label("GAME OPTIMIZER")
        subtitle.textFill = Color.LIGHTGRAY

        val menu = ListView<String>()
        menu.items.addAll("Dashboard", "FFlags Manager", "Roblox Allowlist", "Profiles", "Performance", "Settings")
        menu.selectionModel.select(0)

        val heading = Label("Dashboard")
        heading.style = "-fx-font-size: 25px; -fx-text-fill: white;"
        val status = Label("CatFlag 0.1.1\n\nShared Kotlin core connected.\nCPU: --\nRAM: --")
        status.textFill = Color.LIGHTGRAY
        status.isWrapText = true

        val details = Label("Select a section from the menu.")
        details.textFill = Color.LIGHTGRAY
        details.isWrapText = true

        val catalog = ListView<String>()
        catalog.items.setAll(RobloxAllowlist.entries.map { "${it.category}  •  ${it.name}" })
        catalog.prefHeight = 420.0
        catalog.selectionModel.selectedIndexProperty().addListener { _, _, index ->
            val selectedIndex = index.toInt()
            if (selectedIndex in RobloxAllowlist.entries.indices) {
                val entry = RobloxAllowlist.entries[selectedIndex]
                details.text = "${entry.name}\n\nCategory: ${entry.category}\nType: ${entry.type}\n\n${entry.description}\n\nRoblox does not publish a recommended value for this entry. Choose a value only after checking current official documentation."
            }
        }

        val content = VBox(18.0, heading, status)
        content.padding = Insets(28.0)
        content.style = "-fx-background-color: #0B1120;"

        menu.selectionModel.selectedItemProperty().addListener { _, _, selected ->
            val page = selected ?: "Dashboard"
            heading.text = page
            content.children.clear()
            content.children.add(heading)
            when (page) {
                "Roblox Allowlist" -> {
                    status.text = "Official Roblox local Fast Flag allowlist snapshot\nReviewed: ${RobloxAllowlist.REVIEWED_ON}\nEntries: ${RobloxAllowlist.entries.size}\n\n${RobloxAllowlist.STATUS}\nSource: ${RobloxAllowlist.SOURCE_URL}"
                    content.children.addAll(status, catalog, details)
                }
                "FFlags Manager" -> {
                    status.text = "Select only flags from the allowlist, enter values, then export or write the configuration to a ClientSettings folder you choose."
                    content.children.addAll(status, buildFlagEditor(stage))
                }
                "Profiles" -> {
                    status.text = "Profile management remains in development."
                    content.children.add(status)
                }
                "Performance" -> {
                    status.text = "System performance metrics remain in development."
                    content.children.add(status)
                }
                "Settings" -> {
                    status.text = "CatFlag settings."
                    content.children.add(status)
                }
                else -> {
                    status.text = "CatFlag 0.1.1\n\nShared Kotlin core connected.\nCPU: --\nRAM: --"
                    content.children.add(status)
                }
            }
        }

        val sidebar = VBox(12.0, title, subtitle, menu)
        sidebar.padding = Insets(22.0)
        sidebar.prefWidth = 230.0
        sidebar.style = "-fx-background-color: #111827;"

        val root = BorderPane()
        root.left = sidebar
        root.center = content
        stage.title = "CatFlag 0.1.1"
        stage.scene = Scene(root, 1050.0, 720.0, Color.web("#0B1120"))
        stage.minWidth = 800.0
        stage.minHeight = 560.0
        stage.show()
    }

    private fun buildFlagEditor(stage: Stage): VBox {
        editorRows.clear()
        val list = VBox(8.0)
        RobloxAllowlist.entries.forEach { allowed ->
            val check = CheckBox("${allowed.name}  •  ${allowed.category} (${allowed.type})")
            check.textFill = Color.WHITE
            val value = TextField()
            value.promptText = "Valor (sin valor recomendado)"
            value.prefWidth = 190.0
            val row = HBox(10.0, check, value)
            row.padding = Insets(8.0)
            row.style = "-fx-background-color: #172338; -fx-background-radius: 8;"
            list.children.add(row)
            editorRows[allowed.name] = FlagEditorRow(check, value)
        }

        val scroll = ScrollPane(list)
        scroll.fitToWidthProperty().set(true)
        scroll.prefViewportHeight = 430.0
        scroll.style = "-fx-background: #0B1120; -fx-background-color: #0B1120;"

        val message = Label("No se ha aplicado ninguna configuración.")
        message.textFill = Color.LIGHTGRAY
        message.isWrapText = true

        val apply = Button("Aplicar directamente")
        apply.setOnAction {
            val selected = collectSelectedFlags()
            try {
                val errors = FastFlagConfiguration.validate(selected)
                require(errors.isEmpty()) { errors.joinToString("\n") }
                val chooser = DirectoryChooser()
                chooser.title = "Selecciona la carpeta ClientSettings de Roblox"
                val directory = chooser.showDialog(stage) ?: return@setOnAction
                val result = WindowsFastFlagApplier.apply(selected, directory.toPath())
                message.text = buildString {
                    append("Archivo escrito y verificado: ${result.target}")
                    result.backup?.let { append("\nCopia de seguridad: $it") }
                    append("\nFlags escritas: ${result.appliedFlags}. Reinicia Roblox para comprobar si las acepta.")
                }
            } catch (error: Exception) {
                message.text = "No se pudo aplicar: ${error.message ?: "error desconocido"}"
            }
        }

        val export = Button("Exportar JSON")
        export.setOnAction {
            try {
                val selected = collectSelectedFlags()
                val json = FastFlagConfiguration.exportJson(selected)
                val chooser = FileChooser()
                chooser.title = "Guardar ClientAppSettings.json"
                chooser.initialFileName = "ClientAppSettings.json"
                chooser.extensionFilters.add(FileChooser.ExtensionFilter("JSON", "*.json"))
                val file = chooser.showSaveDialog(stage) ?: return@setOnAction
                Files.writeString(file.toPath(), json)
                message.text = "JSON exportado: ${file.absolutePath}"
            } catch (error: Exception) {
                message.text = "No se pudo exportar: ${error.message ?: "error desconocido"}"
            }
        }

        val restore = Button("Restaurar backup")
        restore.setOnAction {
            val backupChooser = FileChooser()
            backupChooser.title = "Selecciona una copia de seguridad de CatFlag"
            backupChooser.extensionFilters.add(FileChooser.ExtensionFilter("Backup JSON", "*.json.backup-*"))
            val backup = backupChooser.showOpenDialog(stage) ?: return@setOnAction
            val directoryChooser = DirectoryChooser()
            directoryChooser.title = "Selecciona la carpeta ClientSettings de Roblox"
            val directory = directoryChooser.showDialog(stage) ?: return@setOnAction
            try {
                val restored = WindowsFastFlagApplier.restore(backup.toPath(), directory.toPath())
                message.text = "Copia restaurada y verificada: $restored"
            } catch (error: Exception) {
                message.text = "No se pudo restaurar: ${error.message ?: "error desconocido"}"
            }
        }

        val import = Button("Importar JSON")
        import.setOnAction {
            val chooser = FileChooser()
            chooser.title = "Importar ClientAppSettings.json"
            chooser.extensionFilters.add(FileChooser.ExtensionFilter("JSON", "*.json"))
            val file = chooser.showOpenDialog(stage) ?: return@setOnAction
            try {
                val imported = FastFlagConfiguration.importJson(Files.readString(file.toPath()))
                editorRows.forEach { (_, row) ->
                    row.checkBox.isSelected = false
                    row.value.clear()
                }
                imported.forEach { flag ->
                    editorRows[flag.name]?.let { row ->
                        row.checkBox.isSelected = true
                        row.value.text = flag.value
                    }
                }
                message.text = "Se importaron ${imported.size} FastFlags permitidas."
            } catch (error: Exception) {
                message.text = "No se pudo importar: ${error.message ?: "error desconocido"}"
            }
        }

        val actions = HBox(10.0, apply, export, import, restore)
        return VBox(12.0, actions, scroll, message)
    }

    private fun collectSelectedFlags(): List<FlagEntry> =
        editorRows.mapNotNull { (name, row) ->
            if (!row.checkBox.isSelected) return@mapNotNull null
            val definition = RobloxAllowlist.entries.first { it.name == name }
            FlagEntry(
                name = name,
                value = row.value.text.trim(),
                type = definition.type,
                category = "Roblox / ${definition.category}"
            )
        }
}

fun main() {
    Application.launch(Main::class.java)
}
