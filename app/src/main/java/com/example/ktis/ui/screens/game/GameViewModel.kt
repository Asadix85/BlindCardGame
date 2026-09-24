package com.example.ktis.ui.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ktis.domain.engine.GameResult
import com.example.ktis.domain.model.FinalResult
import com.example.ktis.domain.model.PlayerSetup
import com.example.ktis.domain.model.PlayedCard
import com.example.ktis.domain.save.SaveManager
import com.example.ktis.network.GameAction
import com.example.ktis.network.GameClient
import com.example.ktis.network.GameHost
import com.example.ktis.ui.audio.KtisAudioManager
import com.example.ktis.ui.screens.game.GameConstants
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


/*
 * ============================================================
 * GameViewModel
 * ============================================================
 *
 * با GameHost و GameClient کار می‌کنه.
 *
 * Host مسئول منطق بازیه، Client مسئول فرستادن
 * حرکات.
 *
 * الان هر دو local هستن. بعداً می‌تونن
 * network-based بشن.
 */
class GameViewModel(
    private val host: GameHost,
    private val client: GameClient,
    private val saveManager: SaveManager,
    private val audioManager: KtisAudioManager
) : ViewModel() {

    /*
     * ========================================================
     * وضعیت بازی
     * ========================================================
     */

    var gameState by
    mutableStateOf(host.gameState)
        private set

    var message by
    mutableStateOf("")
        private set

    var highlightedWinnerId by
    mutableStateOf<Int?>(null)
        private set

    var visibleCenterPile by
    mutableStateOf<List<PlayedCard>>(emptyList())
        private set

    var animateCenterCards by
    mutableStateOf(true)
        private set

    var finalResult by
    mutableStateOf<FinalResult?>(null)
        private set

    var isActionLocked by
    mutableStateOf(false)
        private set

    var hasSavedGame by
    mutableStateOf(false)
        private set

    /*
     * ========================================================
     * AI Loop
     * ========================================================
     */

    private var aiLoopJob: Job? = null

    var onGameOver: (() -> Unit)? = null

    init {
        hasSavedGame = saveManager.hasSavedGame()
        startAILoopIfNeeded()
    }

    /*
     * ========================================================
     * شروع بازی جدید
     * ========================================================
     */
    fun startNewGame(
        players: List<PlayerSetup>
    ) {

        val names =
            players.map { it.name }

        val aiFlags =
            players.map { it.isAI }

        host.startGame(names, aiFlags)

        gameState = host.gameState
        message = ""
        highlightedWinnerId = null
        visibleCenterPile = emptyList()
        animateCenterCards = true
        finalResult = null
        isActionLocked = false

        saveCurrentGame()

        startAILoopIfNeeded()
    }

    /*
     * ========================================================
     * ادامه‌ی بازی ذخیره‌شده
     * ========================================================
     */
    fun continueSavedGame(): Boolean {

        try {

            val saveData =
                saveManager.load()
                    ?: run {
                        hasSavedGame = false
                        return false
                    }

            gameState =
                host.restoreFromSave(saveData)

            message = ""
            highlightedWinnerId = null

            visibleCenterPile =
                gameState
                    ?.centerPile
                    ?.toList()
                    ?: emptyList()

            animateCenterCards = false
            finalResult = null
            isActionLocked = false

            if (gameState?.gameOver == true) {

                finalResult =
                    GameResult.calculate(gameState!!)

                saveManager.delete()
                hasSavedGame = false

                startAILoopIfNeeded()

                return false
            }

            hasSavedGame = true

            startAILoopIfNeeded()

            return true

        } catch (_: Exception) {

            saveManager.delete()
            hasSavedGame = false
            gameState = null
            message = ""
            highlightedWinnerId = null
            visibleCenterPile = emptyList()
            finalResult = null
            isActionLocked = false

            return false
        }
    }

    /*
     * ========================================================
     * یک حرکت
     * ========================================================
     */
    fun performMove() {

        if (isActionLocked) return

        val state =
            gameState
                ?: return

        if (state.currentPlayer.remainingCards <= 0) {
            return
        }

        val playerId =
            state.currentPlayer.id

        isActionLocked = true

        try {

            audioManager.playCardDraw()

            /*
             * به‌جای host.applyAction، از client.sendAction
             * استفاده می‌کنیم. در حالت local، client
             * مستقیم host رو صدا می‌زنه.
             */
            client.sendAction(
                GameAction.PlayCard(playerId)
            )

            /*
             * بعد از action، وضعیت رو از host می‌خونیم.
             */
            gameState = host.gameState

            visibleCenterPile =
                host.gameState
                    ?.centerPile
                    ?.toList()
                    ?: emptyList()

            animateCenterCards = true

            viewModelScope.launch {
                delay(450)
                animateCenterCards = false
            }

            saveCurrentGame()

            val afterPlay = host.gameState
                ?: run {
                    isActionLocked = false
                    return
                }

            val playerWhoPlayed =
                afterPlay.players.first { it.id == playerId }

            message =
                if (playerWhoPlayed.isAI) {
                    "${playerWhoPlayed.name} کارت انداخت! 🤖"
                } else {
                    "${playerWhoPlayed.name} کارت انداخت! 🃏"
                }

            audioManager.playCardPlace()

            if (!host.isRoundComplete()) {

                viewModelScope.launch {
                    delay(800)
                    isActionLocked = false
                    startAILoopIfNeeded()
                }

                return
            }

            resolveRoundAfterDelay()

        } catch (_: Exception) {

            isActionLocked = false
        }
    }

    /*
     * ========================================================
     * حل دور
     * ========================================================
     */
    private fun resolveRoundAfterDelay() {

        viewModelScope.launch {

            try {

                delay(900)

                animateCenterCards = false

                val winner =
                    host.resolveRound()

                val resolved =
                    host.gameState

                gameState = resolved

                saveCurrentGame()

                if (winner != null) {

                    handleWinner(
                        winnerId = winner,
                        resolvedState = resolved
                            ?: return@launch
                    )

                } else {

                    handleTieOrGameOver(
                        tieState = resolved
                            ?: return@launch
                    )
                }

            } catch (_: Exception) {

                isActionLocked = false
            }
        }
    }

    /*
     * ========================================================
     * برنده‌ی دور
     * ========================================================
     */
    private suspend fun handleWinner(
        winnerId: Int,
        resolvedState: com.example.ktis.domain.model.GameState
    ) {

        highlightedWinnerId = winnerId

        val winnerPlayer =
            resolvedState.players.first {
                it.id == winnerId
            }

        message =
            if (winnerPlayer.isAI) {
                "${winnerPlayer.name} این دست رو برد! 🏆🤖"
            } else {
                "${winnerPlayer.name} این دست رو برد! 🏆"
            }

        audioManager.playRoundWin()

        delay(1500)

        highlightedWinnerId = null
        visibleCenterPile = emptyList()
        animateCenterCards = true

        val updated = host.gameState
            ?: return

        gameState = updated

        if (updated.gameOver) {

            finalResult = GameResult.calculate(updated)

            saveManager.delete()
            hasSavedGame = false

            isActionLocked = false

            onGameOver?.invoke()

        } else {

            message = ""
            isActionLocked = false

            startAILoopIfNeeded()
        }
    }

    /*
     * ========================================================
     * tie یا پایان بازی
     * ========================================================
     */
    private suspend fun handleTieOrGameOver(
        tieState: com.example.ktis.domain.model.GameState
    ) {

        if (tieState.gameOver) {

            finalResult = GameResult.calculate(tieState)

            saveManager.delete()
            hasSavedGame = false

            isActionLocked = false

            onGameOver?.invoke()

            return
        }

        message =
            "مساوی! ⚔️ فقط بازیکن‌های مساوی ادامه میدن."

        audioManager.playTie()

        visibleCenterPile =
            tieState.centerPile.toList()

        animateCenterCards = false

        delay(1000)

        message = ""
        animateCenterCards = true
        isActionLocked = false

        startAILoopIfNeeded()
    }

    /*
     * ========================================================
     * بر زدن کارت‌ها
     * ========================================================
     */
    fun shuffle() {

        if (isActionLocked) return

        audioManager.playButtonClick()

        client.sendAction(
            GameAction.Shuffle(
                playerId = gameState?.currentPlayer?.id ?: -1
            )
        )

        saveCurrentGame()

        message = "کارت‌ها بر زده شدند! 🔀"
    }

    /*
     * ========================================================
     * ذخیره
     * ========================================================
     */
    fun saveCurrentGame() {

        try {

            val saveData =
                host.createSaveData()
                    ?: return

            saveManager.save(saveData)

            hasSavedGame = true

        } catch (_: Exception) {
        }
    }

    /*
     * ========================================================
     * برگشت به منو
     * ========================================================
     */
    fun onBackToMenu() {
        saveCurrentGame()
        isActionLocked = false
        aiLoopJob?.cancel()
    }

    /*
     * ========================================================
     * AI Loop
     * ========================================================
     */
    private fun startAILoopIfNeeded() {

        val state = gameState ?: return

        if (!state.currentPlayer.isAI) return
        if (state.gameOver) return

        aiLoopJob?.cancel()

        aiLoopJob = viewModelScope.launch {

            val delayMillis =
                kotlin.random.Random.nextLong(
                    GameConstants.AIDelayMinMillis,
                    GameConstants.AIDelayMaxMillis
                )

            delay(delayMillis)

            val current =
                gameState
                    ?: return@launch

            if (!current.currentPlayer.isAI) {
                return@launch
            }

            if (current.gameOver) {
                return@launch
            }

            if (isActionLocked) {
                return@launch
            }

            performMove()
        }
    }

    /*
     * ========================================================
     * دسترسی به AudioManager
     * ========================================================
     */
    fun getAudioManager(): KtisAudioManager {
        return audioManager
    }

    /*
     * ========================================================
     * پاک‌سازی
     * ========================================================
     */
    override fun onCleared() {
        super.onCleared()
        aiLoopJob?.cancel()
    }
}