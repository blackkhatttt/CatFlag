package com.catflag.shared.fflags

import com.catflag.shared.models.FlagType

/**
 * Snapshot of the Roblox-published local ClientAppSettings.json allowlist.
 *
 * Values are intentionally not included: Roblox publishes allowed names, not
 * recommended values for every entry. Review the source before updating this list.
 */
data class RobloxAllowedFlag(
    val name: String,
    val category: String,
    val type: FlagType,
    val description: String
)

object RobloxAllowlist {
    const val SOURCE_URL =
        "https://devforum.roblox.com/t/allowlist-for-local-client-configuration-via-fast-flags/3966569/"
    const val REVIEWED_ON = "2026-11-29"
    const val STATUS =
        "Snapshot based on Roblox's published allowlist. Roblox may change this list at any time."

    val entries: List<RobloxAllowedFlag> = listOf(
        RobloxAllowedFlag("DFIntCSGLevelOfDetailSwitchingDistance", "Geometry", FlagType.INTEGER, "Distance setting for geometry level-of-detail switching."),
        RobloxAllowedFlag("DFIntCSGLevelOfDetailSwitchingDistanceL12", "Geometry", FlagType.INTEGER, "Geometry level-of-detail distance setting (L12)."),
        RobloxAllowedFlag("DFIntCSGLevelOfDetailSwitchingDistanceL23", "Geometry", FlagType.INTEGER, "Geometry level-of-detail distance setting (L23)."),
        RobloxAllowedFlag("DFIntCSGLevelOfDetailSwitchingDistanceL34", "Geometry", FlagType.INTEGER, "Geometry level-of-detail distance setting (L34)."),

        RobloxAllowedFlag("FFlagHandleAltEnterFullscreenManually", "Rendering", FlagType.BOOLEAN, "Manual handling of the Alt+Enter fullscreen shortcut."),
        RobloxAllowedFlag("DFFlagTextureQualityOverrideEnabled", "Rendering", FlagType.BOOLEAN, "Enables the texture-quality override setting."),
        RobloxAllowedFlag("DFIntTextureQualityOverride", "Rendering", FlagType.INTEGER, "Texture-quality override level."),
        RobloxAllowedFlag("FIntDebugForceMSAASamples", "Rendering", FlagType.INTEGER, "Debug setting for multisample anti-aliasing samples."),
        RobloxAllowedFlag("DFFlagDisableDPIScale", "Rendering", FlagType.BOOLEAN, "DPI scaling behavior setting."),
        RobloxAllowedFlag("FFlagDebugGraphicsPreferD3D11", "Rendering", FlagType.BOOLEAN, "Debug preference for Direct3D 11 graphics."),
        RobloxAllowedFlag("FFlagDebugSkyGray", "Rendering", FlagType.BOOLEAN, "Debug setting related to sky rendering."),
        RobloxAllowedFlag("DFFlagDebugPauseVoxelizer", "Rendering", FlagType.BOOLEAN, "Debug control related to the voxelizer."),
        RobloxAllowedFlag("DFIntDebugFRMQualityLevelOverride", "Rendering", FlagType.INTEGER, "Debug override for the graphics quality level."),
        RobloxAllowedFlag("FIntFRMMaxGrassDistance", "Rendering", FlagType.INTEGER, "Maximum grass rendering distance setting."),
        RobloxAllowedFlag("FIntFRMMinGrassDistance", "Rendering", FlagType.INTEGER, "Minimum grass rendering distance setting."),
        RobloxAllowedFlag("FFlagDebugGraphicsPreferVulkan", "Rendering", FlagType.BOOLEAN, "Debug preference for Vulkan graphics."),
        RobloxAllowedFlag("FFlagDebugGraphicsPreferOpenGL", "Rendering", FlagType.BOOLEAN, "Debug preference for OpenGL graphics."),

        RobloxAllowedFlag("FIntGrassMovementReducedMotionFactor", "User Interface", FlagType.INTEGER, "Reduced-motion factor for grass movement.")
    )
}
