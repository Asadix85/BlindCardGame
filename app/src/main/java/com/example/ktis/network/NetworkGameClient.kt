package com.example.ktis.network

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.net.InetSocketAddress
import java.net.Socket


/*
 * ============================================================
 * NetworkGameClient
 * ============================================================
 *
 * پیاده‌سازی GameClient برای Multi-Device.
 *
 * به IP:PORT میزبان وصل می‌شه، حرکات رو می‌فرسته،
 * و GameStateUpdateها رو می‌گیره.
 */
class NetworkGameClient(
    private val hostIp: String,
    private val port: Int = NetworkProtocol.DEFAULT_PORT,
    private val playerName: String
) : GameClient {

    private var connection: ClientConnection? = null

    private var myPlayerId: Int = -1
    private var mySeat: Int = -1

    private val scope =
        CoroutineScope(Dispatchers.IO + Job())

    /*
     * callbackها برای UI.
     */
    var onConnected: ((playerId: Int, seat: Int) -> Unit)? = null
    var onGameStateUpdate: ((String) -> Unit)? = null
    var onDisconnected: (() -> Unit)? = null

    /*
     * ========================================================
     * اتصال به Host
     * ========================================================
     */
    fun connect() {

        if (connection != null) return

        try {

            val socket = Socket()
            socket.connect(
                InetSocketAddress(hostIp, port),
                5000
            )

            val conn = ClientConnection(
                socket = socket,
                scope = scope,
                onMessage = { raw ->
                    handleMessage(raw)
                },
                onClosed = {
                    onDisconnected?.invoke()
                }
            )

            connection = conn
            conn.start()

            /*
             * ارسال درخواست جوین.
             */
            val joinMessage = NetworkProtocol.encode(
                NetworkProtocol.TYPE_JOIN_REQUEST,
                playerName
            )
            conn.send(joinMessage)

        } catch (_: Exception) {
            onDisconnected?.invoke()
        }
    }

    /*
     * ========================================================
     * هندل پیام‌های ورودی
     * ========================================================
     */
    private fun handleMessage(raw: String) {

        val (type, payload) =
            NetworkProtocol.decode(raw)
                ?: return

        when (type) {

            NetworkProtocol.TYPE_JOIN_ACCEPTED -> {
                val parts =
                    payload.split(
                        NetworkProtocol.FIELD_SEPARATOR
                    )

                val playerId =
                    parts.getOrNull(0)?.toIntOrNull() ?: -1

                myPlayerId = playerId
                mySeat = playerId

                onConnected?.invoke(myPlayerId, mySeat)
            }

            NetworkProtocol.TYPE_JOIN_REJECTED -> {
                onDisconnected?.invoke()
            }

            NetworkProtocol.TYPE_GAME_STATE_UPDATE -> {
                onGameStateUpdate?.invoke(payload)
            }

            NetworkProtocol.TYPE_PLAYER_LEFT -> {
                // بعداً
            }

            NetworkProtocol.TYPE_GAME_OVER -> {
                // بعداً
            }

            NetworkProtocol.TYPE_ERROR -> {
                // بعداً
            }
        }
    }

    /*
     * ========================================================
     * پیاده‌سازی GameClient
     * ========================================================
     */

    override fun sendAction(action: GameAction) {

        /*
         * serialize action به string ساده.
         *
         * فعلاً فقط PlayCard و Shuffle.
         */
        val payload =
            when (action) {
                is GameAction.PlayCard ->
                    "PLAY_CARD${NetworkProtocol.FIELD_SEPARATOR}${action.playerId}"

                is GameAction.Shuffle ->
                    "SHUFFLE${NetworkProtocol.FIELD_SEPARATOR}${action.playerId}"

                is GameAction.LeaveGame ->
                    "LEAVE${NetworkProtocol.FIELD_SEPARATOR}${action.playerId}"
            }

        val message = NetworkProtocol.encode(
            NetworkProtocol.TYPE_SEND_ACTION,
            payload
        )

        connection?.send(message)
    }

    override fun requestJoin(playerName: String) {
        val message = NetworkProtocol.encode(
            NetworkProtocol.TYPE_JOIN_REQUEST,
            playerName
        )
        connection?.send(message)
    }

    override fun disconnect() {

        try {
            connection?.send(
                NetworkProtocol.encode(
                    NetworkProtocol.TYPE_DISCONNECT
                )
            )
        } catch (_: Exception) {
        }

        connection?.close()
        connection = null
    }

    /*
     * ========================================================
     * پاک‌سازی
     * ========================================================
     */
    fun dispose() {
        disconnect()
        scope.coroutineContext[Job]?.cancel()
    }

    fun getMyPlayerId(): Int = myPlayerId

    fun getMySeat(): Int = mySeat
}