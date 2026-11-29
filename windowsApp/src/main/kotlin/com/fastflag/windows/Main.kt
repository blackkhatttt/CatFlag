package com.fastflag.windows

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
        menu.items.addAll("Dashboard", "FFlags Manager", "Profiles", "Performance", "Settings")
        menu.selectionModel.select(0)

        val heading = Label("Dashboard")
        heading.style = "-fx-font-size: 25px; -fx-text-fill: white;"
        val status = Label("CatFlag 0.1.0\n\nShared Kotlin core connected.\nCPU: --\nRAM: --\n\nLos módulos de edición y monitorización se implementarán en las siguientes etapas.")
        status.textFill = Color.LIGHTGRAY
        status.setWrapText(true)

        val content = VBox(18.0, heading, status)
        content.padding = Insets(28.0)
        content.style = "-fx-background-color: #0B1120;"

        menu.selectionModel.selectedItemProperty().addListener { _, _, selected ->
            heading.text = selected ?: "Dashboard"
            status.text = when (selected) {
                "FFlags Manager" -> "Editor sencillo y avanzado de FFlags. Módulo en desarrollo."
                "Profiles" -> "Creación, importación y exportación de perfiles JSON. Módulo en desarrollo."
                "Performance" -> "Monitor de métricas del sistema. Módulo en desarrollo."
                "Settings" -> "Configuración de CatFlag."
                else -> "CatFlag 0.1.0\n\nShared Kotlin core connected.\nCPU: --\nRAM: --"
            }
        }

        val sidebar = VBox(12.0, title, subtitle, menu)
        sidebar.padding = Insets(22.0)
        sidebar.prefWidth = 230.0
        sidebar.style = "-fx-background-color: #111827;"

        val root = BorderPane()
        root.left = sidebar
        root.center = content
        stage.title = "CatFlag 0.1.0"
        stage.scene = Scene(root, 1050.0, 680.0, Color.web("#0B1120"))
        stage.minWidth = 760.0
        stage.minHeight = 520.0
        stage.show()
    }
}

fun main() {
    Application.launch(Main::class.java)
}
