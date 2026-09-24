package com.example.ktis.network

import com.example.ktis.domain.model.GameState
import com.example.ktis.domain.save.GameSaveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.net.ServerSocket
import java.net.Socket


class NetworkGameHost(
    private val localHost: LocalGameHost,
    private val port: Int = NetworkProtocol.DEFAULT_PORT
) : GameHost {

    override val gameState: GameState?
        get() = localHost.gameState

    private var serverSocket: ServerSocket? = null

    private val pendingConnections =
        mutableMapOf<Socket, ClientConnection>()

    private val connections =
        mutableMapOf<Int, ClientConnection>()

    private val joinedPlayerNames =
        mutableListOf<String>()

    private val usedSeats =
        mutableSetOf<Int>()

    private var acceptJob: Job? = null

    private val scope =
        CoroutineScope(Dispatchers.IO + Job())

    var onPlayerJoined: ((String) -> Unit)? = null
    var onPlayerLeft: ((Int) -> Unit)? = null

    /*
     * شروع سرور.
     */
    fun startServer() {

        if (serverSocket != null) return

        try {

            serverSocket = ServerSocket(port)

            acceptJob = scope.launch {

                while (isActive) {

                    val socket = try {
                        serverSocket?.accept() ?: break
                    } catch (_: Exception) {
                        break
                    }

                    registerPendingClient(socket)
                }
            }

        } catch (_: Exception) {
        }
    }

    fun stopServer() {

        acceptJob?.cancel()
        acceptJob = null

        pendingConnections.values.forEach { it.close() }
        pendingConnections.clear()

        connections.values.forEach { it.close() }
        connections.clear()

        try {
            serverSocket?.close()
        } catch (_: Exception) {
        }

        serverSocket = null
    }

    fun getPort(): Int {
        return serverSocket?.localPort ?: port
    }

    /*
     * ثبت کلاینت جدید (هنوز join نکرده).
     */
    private fun registerPendingClient(socket: Socket) {

        val connection = ClientConnection(
            socket = socket,
            scope = scope,
            onMessage = { raw ->
                onMessageFromSocket(socket, raw)
            },
            onClosed = {
                onSocketClosed(socket)
            }
        )

        connection.start()

        pendingConnections[socket] = connection
    }

    /*
     * پیام از یه کلاینت.
     */
    private fun onMessageFromSocket(
        socket: Socket,
        raw: String
    ) {

        val decoded =
            NetworkProtocol.decode(raw)
                ?: return

        val (type, payload) = decoded

        when (type) {

            NetworkProtocol.TYPE_JOIN_REQUEST -> {
                onJoinRequest(socket, payload)
            }

            NetworkProtocol.TYPE_SEND_ACTION -> {
                onSendAction(socket, payload)
            }

            NetworkProtocol.TYPE_DISCONNECT -> {
                onSocketClosed(socket)
            }
        }
    }

    /*
     * هندل JoinRequest.
     */
    private fun onJoinRequest(
        socket: Socket,
        playerName: String
    ) {

        val connection =
            pendingConnections[socket] ?: return

        val seat = usedSeats.size

        if (seat >= 8) {

            connection.send(
                NetworkProtocol.encode(
                    NetworkProtocol.TYPE_JOIN_REJECTED,
                    "ظرفیت پر است"
                )
            )
            connection.close()
            pendingConnections.remove(socket)
            return
        }

        usedSeats.add(seat)
        joinedPlayerNames.add(playerName)
        connections[seat] = connection
        pendingConnections.remove(socket)

        connection.send(
            NetworkProtocol.encode(
                NetworkProtocol.TYPE_JOIN_ACCEPTED,
                "$seat"
            )
        )

        onPlayerJoined?.invoke(playerName)
    }

    /*
     * هندل SendAction.
     *
     * پیاده‌سازی کامل بعداً.
     */
    private fun onSendAction(
        socket: Socket,
        payload: String
    ) {
        // TODO
    }

    /*
     * وقتی یه اتصال قطع می‌شه.
     */
    private fun onSocketClosed(socket: Socket) {

        pendingConnections.remove(socket)

        val seatEntry =
            connections.entries.firstOrNull {
                !it.value.isClosed()
            }

        if (seatEntry != null) {

            val seat = seatEntry.key
            connections.remove(seat)
            usedSeats.remove(seat)

            if (seat in joinedPlayerNames.indices) {
                joinedPlayerNames.removeAt(seat)
            }

            onPlayerLeft?.invoke(seat)
        }
    }

    /*
     * Broadcast وضعیت جدید.
     */
    fun broadcastGameState() {

        val saveData =
            localHost.createSaveData()
                ?: return

        val json =
            JsonCodec.gameSaveDataToJson(saveData)

        val message = NetworkProtocol.encode(
            NetworkProtocol.TYPE_GAME_STATE_UPDATE,
            json
        )

        connections.values.forEach { it.send(message) }
    }

    /*
     * GameHost پیاده‌سازی.
     */

    override fun startGame(
        playerNames: List<String>,
        aiFlags: List<Boolean>
    ) {
        localHost.startGame(playerNames, aiFlags)
        broadcastGameState()
    }

    override fun applyAction(action: GameAction): Boolean {
        val result = localHost.applyAction(action)
        if (result) broadcastGameState()
        return result
    }

    override fun resolveRound(): Int? {
        val result = localHost.resolveRound()
        broadcastGameState()
        return result
    }

    override fun isRoundComplete(): Boolean {
        return localHost.isRoundComplete()
    }

    override fun shuffle() {
        localHost.shuffle()
        broadcastGameState()
    }

    override fun createSaveData(): GameSaveData? {
        return localHost.createSaveData()
    }

    override fun restoreFromSave(saveData: GameSaveData): GameState {
        val state = localHost.restoreFromSave(saveData)
        broadcastGameState()
        return state
    }

    override fun save() {
        localHost.save()
    }

    fun dispose() {
        stopServer()
        scope.coroutineContext[Job]?.cancel()
    }
}