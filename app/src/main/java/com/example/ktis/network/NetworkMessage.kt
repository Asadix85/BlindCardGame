package com.example.ktis.network

import com.example.ktis.domain.save.GameSaveData


sealed class NetworkMessage {

    data class JoinRequest(
        val playerName: String
    ) : NetworkMessage()

    data class SendAction(
        val action: GameAction
    ) : NetworkMessage()

    data class JoinAccepted(
        val playerId: Int,
        val seat: Int
    ) : NetworkMessage()

    data class JoinRejected(
        val reason: String
    ) : NetworkMessage()

    data class GameStateUpdate(
        val state: GameSaveData
    ) : NetworkMessage()

    data class GameOver(
        val winnerId: Int,
        val scores: Map<Int, Float>
    ) : NetworkMessage()

    data class PlayerLeft(
        val playerId: Int
    ) : NetworkMessage()

    data class Error(
        val message: String
    ) : NetworkMessage()
}