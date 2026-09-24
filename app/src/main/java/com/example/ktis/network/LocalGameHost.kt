package com.example.ktis.network

import com.example.ktis.domain.engine.GameEngine
import com.example.ktis.domain.model.GameState
import com.example.ktis.domain.model.PlayerSetup
import com.example.ktis.domain.save.GameSaveData


class LocalGameHost(
    private val gameEngine: GameEngine
) : GameHost {

    override val gameState: GameState?
        get() = gameEngineStateOrNull()

    override fun startGame(
        playerNames: List<String>,
        aiFlags: List<Boolean>
    ) {

        require(playerNames.size == aiFlags.size) {
            "playerNames and aiFlags must have the same size"
        }

        val setups =
            playerNames.mapIndexed { index, name ->
                PlayerSetup(
                    name = name.trim(),
                    seat = index,
                    isAI = aiFlags[index]
                )
            }

        gameEngine.startGame(setups)
    }

    override fun applyAction(action: GameAction): Boolean {

        return try {

            when (action) {

                is GameAction.PlayCard -> {

                    val current = gameState
                        ?: return false

                    if (current.currentPlayer.id != action.playerId) {
                        return false
                    }

                    gameEngine.playCard()
                    true
                }

                is GameAction.Shuffle -> {
                    gameEngine.shuffleBalanceDeck()
                    true
                }

                is GameAction.LeaveGame -> {
                    false
                }
            }

        } catch (_: Exception) {
            false
        }
    }

    override fun resolveRound(): Int? {
        return try {
            gameEngine.resolveRound()
        } catch (_: Exception) {
            null
        }
    }

    override fun isRoundComplete(): Boolean {
        return try {
            gameEngine.isRoundComplete()
        } catch (_: Exception) {
            false
        }
    }

    override fun shuffle() {
        gameEngine.shuffleBalanceDeck()
    }

    override fun createSaveData(): GameSaveData? {
        return try {
            gameEngine.createSaveData()
        } catch (_: Exception) {
            null
        }
    }

    override fun restoreFromSave(saveData: GameSaveData): GameState {
        return gameEngine.restoreFromSave(saveData)
    }

    override fun save() {
        // ذخیره در GameViewModel مدیریت می‌شه.
    }

    private fun gameEngineStateOrNull() =
        try {
            gameEngine.getState()
        } catch (_: Exception) {
            null
        }
}