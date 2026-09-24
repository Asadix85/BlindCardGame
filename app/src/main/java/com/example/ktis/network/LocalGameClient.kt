package com.example.ktis.network


/*
 * ============================================================
 * LocalGameClient
 * ============================================================
 *
 * پیاده‌سازی محلی GameClient.
 *
 * حرکات رو مستقیم به LocalGameHost می‌فرسته.
 * بعداً NetworkGameClient همین اینترفیس رو
 * پیاده می‌کنه ولی از طریق socket.
 */
class LocalGameClient(
    private val host: LocalGameHost
) : GameClient {

    override fun sendAction(action: GameAction) {
        host.applyAction(action)
    }

    override fun requestJoin(playerName: String) {
        // در حالت local، جوین کردن معنی نداره.
    }

    override fun disconnect() {
        // در حالت local، چیزی برای قطع کردن نیست.
    }
}