package com.anafthdev.mathbrainiac.feature.game


sealed class GameSessionEvent {

    /**
     * State when the game is finished but before navigating to the result screen
     */
    data object GameFinished: GameSessionEvent()

    /**
     * State when the game session is ended and should navigate to the result screen
     */
    data class SessionEnded(
        val isNewHighScore: Boolean,
        val isValid: Boolean
    ): GameSessionEvent()

}
