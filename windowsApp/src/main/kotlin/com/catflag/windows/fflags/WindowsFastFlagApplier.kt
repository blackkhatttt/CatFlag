package com.catflag.windows.fflags

import com.catflag.shared.fflags.FastFlagConfiguration
import com.catflag.shared.models.FlagEntry
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

data class ApplyResult(
    val target: Path,
    val backup: Path?,
    val appliedFlags: Int
)

/**
 * Writes a validated ClientAppSettings.json into a folder explicitly selected
 * by the user. Existing configuration is backed up before replacement.
 */
object WindowsFastFlagApplier {
    private val stamp = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")
        .withZone(ZoneOffset.UTC)

    fun apply(flags: List<FlagEntry>, clientSettingsDirectory: Path): ApplyResult {
        val errors = FastFlagConfiguration.validate(flags)
        require(errors.isEmpty()) { errors.joinToString("\n") }
        require(Files.isDirectory(clientSettingsDirectory)) {
            "La carpeta seleccionada no existe o no es accesible."
        }

        val directory = clientSettingsDirectory.toRealPath()
        require(directory.fileName?.toString().equals("ClientSettings", ignoreCase = true)) {
            "Selecciona específicamente la carpeta ClientSettings de Roblox."
        }
        val target = directory.resolve("ClientAppSettings.json")
        val backup = if (Files.exists(target)) {
            val backupPath = directory.resolve("ClientAppSettings.json.backup-${stamp.format(Instant.now())}")
            Files.copy(target, backupPath, StandardCopyOption.COPY_ATTRIBUTES)
            backupPath
        } else null

        val temporary = Files.createTempFile(directory, "catflag-", ".json.tmp")
        try {
            Files.writeString(temporary, FastFlagConfiguration.exportJson(flags))
            try {
                Files.move(
                    temporary,
                    target,
                    StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING
                )
            } catch (_: AtomicMoveNotSupportedException) {
                Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING)
            }
        } finally {
            Files.deleteIfExists(temporary)
        }

        require(Files.isRegularFile(target) && Files.size(target) > 0L) {
            "No se pudo verificar el archivo de configuración después de escribirlo."
        }
        return ApplyResult(target, backup, flags.size)
    }

    fun restore(backupFile: Path, clientSettingsDirectory: Path): Path {
        require(Files.isRegularFile(backupFile)) { "El archivo de copia de seguridad no existe." }
        require(Files.isDirectory(clientSettingsDirectory)) { "La carpeta ClientSettings no existe." }

        val directory = clientSettingsDirectory.toRealPath()
        require(directory.fileName?.toString().equals("ClientSettings", ignoreCase = true)) {
            "Selecciona específicamente la carpeta ClientSettings de Roblox."
        }
        val target = directory.resolve("ClientAppSettings.json")
        val temporary = Files.createTempFile(directory, "catflag-restore-", ".tmp")
        try {
            Files.copy(backupFile, temporary, StandardCopyOption.REPLACE_EXISTING)
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING)
        } finally {
            Files.deleteIfExists(temporary)
        }
        require(Files.isRegularFile(target) && Files.size(target) > 0L) {
            "No se pudo verificar la restauración."
        }
        return target
    }
}
