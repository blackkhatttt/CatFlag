package com.catflag.shared.games

enum class GameModuleStatus(val label: String) {
    ACTIVE("Available"),
    PLANNED("Planned")
}

enum class GamePlatform(val label: String) {
    WINDOWS("Windows"),
    ANDROID("Android"),
    LINUX("Linux")
}

enum class GameCapability(val label: String) {
    CONFIGURATION_IMPORT_EXPORT("Configuration import / export"),
    DIRECT_CONFIGURATION_APPLY("Direct configuration apply"),
    CONFIGURATION_BACKUP_RESTORE("Configuration backup / restore"),
    PERFORMANCE_MONITORING("Performance monitoring"),
    DIAGNOSTICS("Configuration diagnostics"),
    GRAPHICS_PRESETS("Graphics presets")
}

data class GamePlatformSupport(
    val platform: GamePlatform,
    val availableCapabilities: Set<GameCapability> = emptySet(),
    val plannedCapabilities: Set<GameCapability> = emptySet()
)

data class GameModule(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val status: GameModuleStatus,
    val platformSupport: List<GamePlatformSupport>
) {
    val platforms: Set<GamePlatform> get() = platformSupport.map { it.platform }.toSet()
    val availableCapabilities: Set<GameCapability>
        get() = platformSupport.flatMap { it.availableCapabilities }.toSet()
    val plannedCapabilities: Set<GameCapability>
        get() = platformSupport.flatMap { it.plannedCapabilities }.toSet()
}

/**
 * Static, trusted catalog for CatFlag's first multi-game milestone.
 *
 * Only Roblox currently has implemented game-specific configuration actions.
 * Other entries are catalog records, not claims of working optimizers.
 */
object GameCatalog {
    val modules: List<GameModule> = listOf(
        GameModule(
            id = "roblox",
            name = "Roblox",
            category = "Sandbox / Online",
            description = "Manage the dated local FastFlag allowlist snapshot and transfer supported ClientAppSettings JSON configurations.",
            status = GameModuleStatus.ACTIVE,
            platformSupport = listOf(
                GamePlatformSupport(
                    platform = GamePlatform.WINDOWS,
                    availableCapabilities = setOf(
                        GameCapability.CONFIGURATION_IMPORT_EXPORT,
                        GameCapability.DIRECT_CONFIGURATION_APPLY,
                        GameCapability.CONFIGURATION_BACKUP_RESTORE
                    ),
                    plannedCapabilities = setOf(
                        GameCapability.PERFORMANCE_MONITORING,
                        GameCapability.DIAGNOSTICS
                    )
                ),
                GamePlatformSupport(
                    platform = GamePlatform.ANDROID,
                    availableCapabilities = setOf(GameCapability.CONFIGURATION_IMPORT_EXPORT),
                    plannedCapabilities = setOf(
                        GameCapability.DIRECT_CONFIGURATION_APPLY,
                        GameCapability.PERFORMANCE_MONITORING,
                        GameCapability.DIAGNOSTICS
                    )
                )
            )
        ),
        GameModule(
            id = "minecraft",
            name = "Minecraft",
            category = "Sandbox / Survival",
            description = "A planned module for documented graphics options, launcher configuration and configuration backups.",
            status = GameModuleStatus.PLANNED,
            platformSupport = listOf(
                GamePlatformSupport(GamePlatform.WINDOWS, plannedCapabilities = setOf(
                    GameCapability.GRAPHICS_PRESETS,
                    GameCapability.CONFIGURATION_BACKUP_RESTORE,
                    GameCapability.PERFORMANCE_MONITORING,
                    GameCapability.DIAGNOSTICS
                )),
                GamePlatformSupport(GamePlatform.ANDROID, plannedCapabilities = setOf(
                    GameCapability.GRAPHICS_PRESETS,
                    GameCapability.CONFIGURATION_BACKUP_RESTORE,
                    GameCapability.PERFORMANCE_MONITORING
                ))
            )
        ),
        GameModule(
            id = "escape-the-backrooms",
            name = "Escape the Backrooms",
            category = "Horror / Exploration",
            description = "A planned PC module for supported graphics settings, configuration backups and performance diagnostics.",
            status = GameModuleStatus.PLANNED,
            platformSupport = listOf(
                GamePlatformSupport(GamePlatform.WINDOWS, plannedCapabilities = setOf(
                    GameCapability.GRAPHICS_PRESETS,
                    GameCapability.CONFIGURATION_BACKUP_RESTORE,
                    GameCapability.PERFORMANCE_MONITORING,
                    GameCapability.DIAGNOSTICS
                ))
            )
        ),
        GameModule(
            id = "phasmophobia",
            name = "Phasmophobia",
            category = "Horror / Co-op",
            description = "A planned module for documented settings and non-invasive performance monitoring.",
            status = GameModuleStatus.PLANNED,
            platformSupport = listOf(
                GamePlatformSupport(GamePlatform.WINDOWS, plannedCapabilities = setOf(
                    GameCapability.GRAPHICS_PRESETS,
                    GameCapability.PERFORMANCE_MONITORING,
                    GameCapability.DIAGNOSTICS
                ))
            )
        ),
        GameModule(
            id = "lethal-company",
            name = "Lethal Company",
            category = "Horror / Co-op",
            description = "A planned module for supported configuration management and performance diagnostics.",
            status = GameModuleStatus.PLANNED,
            platformSupport = listOf(
                GamePlatformSupport(GamePlatform.WINDOWS, plannedCapabilities = setOf(
                    GameCapability.CONFIGURATION_BACKUP_RESTORE,
                    GameCapability.PERFORMANCE_MONITORING,
                    GameCapability.DIAGNOSTICS
                ))
            )
        ),
        GameModule(
            id = "content-warning",
            name = "Content Warning",
            category = "Horror / Co-op",
            description = "A planned module for documented graphics options, backups and monitoring.",
            status = GameModuleStatus.PLANNED,
            platformSupport = listOf(
                GamePlatformSupport(GamePlatform.WINDOWS, plannedCapabilities = setOf(
                    GameCapability.GRAPHICS_PRESETS,
                    GameCapability.CONFIGURATION_BACKUP_RESTORE,
                    GameCapability.PERFORMANCE_MONITORING
                ))
            )
        ),
        GameModule(
            id = "sons-of-the-forest",
            name = "Sons of the Forest",
            category = "Survival / Horror",
            description = "A planned module for supported graphics settings, backups and system diagnostics.",
            status = GameModuleStatus.PLANNED,
            platformSupport = listOf(
                GamePlatformSupport(GamePlatform.WINDOWS, plannedCapabilities = setOf(
                    GameCapability.GRAPHICS_PRESETS,
                    GameCapability.CONFIGURATION_BACKUP_RESTORE,
                    GameCapability.PERFORMANCE_MONITORING,
                    GameCapability.DIAGNOSTICS
                ))
            )
        ),
        GameModule(
            id = "counter-strike-2",
            name = "Counter-Strike 2",
            category = "Competitive / FPS",
            description = "A planned module limited to documented launch options, supported settings and performance monitoring.",
            status = GameModuleStatus.PLANNED,
            platformSupport = listOf(
                GamePlatformSupport(GamePlatform.WINDOWS, plannedCapabilities = setOf(
                    GameCapability.GRAPHICS_PRESETS,
                    GameCapability.PERFORMANCE_MONITORING,
                    GameCapability.DIAGNOSTICS
                )),
                GamePlatformSupport(GamePlatform.LINUX, plannedCapabilities = setOf(
                    GameCapability.GRAPHICS_PRESETS,
                    GameCapability.PERFORMANCE_MONITORING,
                    GameCapability.DIAGNOSTICS
                ))
            )
        ),
        GameModule(
            id = "grand-theft-auto-v",
            name = "Grand Theft Auto V",
            category = "Open World / Action",
            description = "A planned module for supported graphics configuration, backups and diagnostics.",
            status = GameModuleStatus.PLANNED,
            platformSupport = listOf(
                GamePlatformSupport(GamePlatform.WINDOWS, plannedCapabilities = setOf(
                    GameCapability.GRAPHICS_PRESETS,
                    GameCapability.CONFIGURATION_BACKUP_RESTORE,
                    GameCapability.PERFORMANCE_MONITORING
                ))
            )
        ),
        GameModule(
            id = "terraria",
            name = "Terraria",
            category = "Sandbox / Adventure",
            description = "A planned lightweight module for supported configuration and performance diagnostics.",
            status = GameModuleStatus.PLANNED,
            platformSupport = listOf(
                GamePlatformSupport(GamePlatform.WINDOWS, plannedCapabilities = setOf(
                    GameCapability.CONFIGURATION_BACKUP_RESTORE,
                    GameCapability.PERFORMANCE_MONITORING,
                    GameCapability.DIAGNOSTICS
                )),
                GamePlatformSupport(GamePlatform.ANDROID, plannedCapabilities = setOf(
                    GameCapability.CONFIGURATION_BACKUP_RESTORE,
                    GameCapability.PERFORMANCE_MONITORING
                )),
                GamePlatformSupport(GamePlatform.LINUX, plannedCapabilities = setOf(
                    GameCapability.CONFIGURATION_BACKUP_RESTORE,
                    GameCapability.PERFORMANCE_MONITORING,
                    GameCapability.DIAGNOSTICS
                ))
            )
        )
    )

    fun findById(id: String): GameModule? =
        modules.firstOrNull { it.id.equals(id, ignoreCase = true) }

    fun search(query: String): List<GameModule> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return modules
        return modules.filter {
            it.name.contains(normalized, ignoreCase = true) ||
                it.category.contains(normalized, ignoreCase = true) ||
                it.description.contains(normalized, ignoreCase = true) ||
                it.platforms.any { platform -> platform.label.contains(normalized, ignoreCase = true) }
        }
    }
}
