package com.example.ktis.network


sealed class GameAction {

    data class PlayCard(
        val playerId: Int
    ) : GameAction()

    data class Shuffle(
        val playerId: Int
    ) : GameAction()

    data class LeaveGame(
        val playerId: Int
    ) : GameAction()
}