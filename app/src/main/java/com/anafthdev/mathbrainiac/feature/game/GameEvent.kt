package com.anafthdev.mathbrainiac.feature.game


sealed class GameEvent {

    data class GameFinished(
        val isNewHighScore: Boolean
    ): GameEvent()

}
