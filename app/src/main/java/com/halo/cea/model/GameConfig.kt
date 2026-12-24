package com.halo.cea.model

enum class GraphicsMode { CLASSIC, ANNIVERSARY }

enum class QualityPreset(val width: Int, val height: Int, val fpsCap: Int) {
    LOW(960, 540, 30),       // Gama baja
    MEDIUM(1280, 720, 60),   // Gama media
    HIGH(1920, 1080, 60)     // Gama alta
}

enum class ControlAction(val label: String) {
    JUMP("SALTAR"),
    FIRE("DISPARAR"),
    RELOAD("RECARGAR"),
    SWITCH_WEAPON("ARMA"),
    PICKUP("AGARRAR"),
    GRENADE("GRANADA"),
    MELEE("GOLPE"),
    FLASHLIGHT("LUZ"),
    CROUCH("AGACHAR"),
    TOGGLE_GRAPHICS("TAB") // Cambia entre Clásico / Anniversary
}

data class TouchButtonConfig(
    val action: ControlAction,
    val x: Float,
    val y: Float,
    val sizeDp: Float = 56f,
    val alpha: Float = 0.7f
)

data class GameSessionConfig(
    val graphicsMode: GraphicsMode = GraphicsMode.CLASSIC,
    val qualityPreset: QualityPreset = QualityPreset.MEDIUM,
    val cameraSensitivity: Float = 1.2f,
    val halo1Path: String = "",
    val modsPath: String = ""
)
