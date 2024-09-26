package com.anafthdev.mathbrainiac.data

enum class PowerUpActivationType {
    /**
     * Activates the power-up immediately upon purchase.
     */
    Immediately,

    /**
     * Activates the power-up before the game starts, usually from the game setup or selection screen.
     */
    BeforeGameStart,

    /**
     * Activates the power-up during the game, often triggered by the player in response to game conditions.
     */
    DuringGame
}
