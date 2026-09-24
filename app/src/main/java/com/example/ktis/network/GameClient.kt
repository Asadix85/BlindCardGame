package com.example.ktis.network


/*
 * ============================================================
 * GameClient
 * ============================================================
 *
 * اینترفیس کلاینت.
 *
 * Client فقط حرکات کاربر رو به Host می‌فرسته.
 * وضعیت بازی رو از Host می‌گیره (از طریق
 * host.gameState).
 *
 * دو پیاده‌سازی خواهیم داشت:
 *  - LocalGameClient : بدون network، مستقیم به LocalGameHost
 *  - NetworkGameClient : از طریق socket
 */
interface GameClient {

    /*
     * یه حرکت رو به Host بفرست.
     */
    fun sendAction(action: GameAction)

    /*
     * درخواست جوین به یه بازی.
     *
     * در حالت local، فعلاً استفاده نمی‌شه.
     */
    fun requestJoin(playerName: String)

    /*
     * از Host جدا شو.
     */
    fun disconnect()
}