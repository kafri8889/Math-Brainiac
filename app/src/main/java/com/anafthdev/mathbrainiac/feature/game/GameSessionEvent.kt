package com.anafthdev.mathbrainiac.feature.game


sealed class GameSessionEvent {

    data class GameFinished(
        val isNewHighScore: Boolean,
        val isValid: Boolean
    ): GameSessionEvent()

}
