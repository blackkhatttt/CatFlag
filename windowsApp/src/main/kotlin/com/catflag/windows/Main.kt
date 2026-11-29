package com.catflag.windows

import com.catflag.shared.fflags.RobloxAllowlist
import javafx.application.Application
import javafx.geometry.Insets
import javafx.scene.Scene
import javafx.scene.control.Label
import javafx.scene.control.ListView
import javafx.scene.layout.BorderPane
import javafx.scene.layout.VBox
import javafx.scene.paint.Color
import javafx.stage.Stage

class Main : Application() {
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
        status.setWrapText(true)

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
                details.text = "${entry.name}\n\nCategory: ${entry.category}\nType: ${entry.type}\n\n${entry.description}\n\nRoblox does not publish a recommended value for this entry. Set a value only after checking the official documentation."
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
                    status.text = "Editor sencillo y avanzado de FFlags. La integración con perfiles y almacenamiento persistente sigue en desarrollo."
                    content.children.add(status)
                }
                "Profiles" -> {
                    status.text = "Creación, importación y exportación de perfiles JSON. Módulo en desarrollo."
                    content.children.add(status)
                }
                "Performance" -> {
                    status.text = "Monitor de métricas del sistema. Módulo en desarrollo."
                    content.children.add(status)
                }
                "Settings" -> {
                    status.text = "Configuración de CatFlag."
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
        stage.scene = Scene(root, 1050.0, 680.0, Color.web("#0B1120"))
        stage.minWidth = 760.0
        stage.minHeight = 520.0
        stage.show()
    }
}

fun main() {
    Application.launch(Main::class.java)
}
