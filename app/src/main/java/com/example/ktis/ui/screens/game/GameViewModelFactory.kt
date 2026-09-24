package com.example.ktis.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ktis.domain.save.SaveManager
import com.example.ktis.network.GameClient
import com.example.ktis.network.GameHost
import com.example.ktis.ui.audio.KtisAudioManager


class GameViewModelFactory(
    private val host: GameHost,
    private val client: GameClient,
    private val saveManager: SaveManager,
    private val audioManager: KtisAudioManager
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {

            @Suppress("UNCHECKED_CAST")
            return GameViewModel(
                host = host,
                client = client,
                saveManager = saveManager,
                audioManager = audioManager
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}