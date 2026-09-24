package com.example.ktis.network


/*
 * ============================================================
 * NetworkProtocol
 * ============================================================
 *
 * ثابت‌ها و هلپرهای پروتکل network.
 *
 * پیام‌ها به‌صورت متن ساده ارسال می‌شن.
 * هر پیام: [نوع]\n[بدنه]\n
 *
 * مثال:
 *   JOIN_REQUEST\nعلی\n
 *   JOIN_ACCEPTED\n1|0\n
 *   GAME_STATE_UPDATE\n{json}\n
 *
 * دلیل انتخاب JSON دستی:
 *  - بدون dependency اضافه
 *  - قابل debug (میشه با یه telnet تست کرد)
 *  - برای داده‌ی کوچیک کافیه
 */
object NetworkProtocol {

    /*
     * پورت پیش‌فرض سرور.
     */
    const val DEFAULT_PORT = 8888

    /*
     * جداکننده‌ی پیام‌ها.
     */
    const val MESSAGE_SEPARATOR = "\n"

    /*
     * جدانده‌ی داخل بدنه (برای پیام‌هایی که
     * چند تا فیلد دارن).
     */
    const val FIELD_SEPARATOR = "|"

    /*
     * ========================================================
     * انواع پیام
     * ========================================================
     */

    /*
     * Client → Host
     */
    const val TYPE_JOIN_REQUEST = "JOIN_REQUEST"
    const val TYPE_SEND_ACTION = "SEND_ACTION"
    const val TYPE_DISCONNECT = "DISCONNECT"

    /*
     * Host → Client
     */
    const val TYPE_JOIN_ACCEPTED = "JOIN_ACCEPTED"
    const val TYPE_JOIN_REJECTED = "JOIN_REJECTED"
    const val TYPE_GAME_STATE_UPDATE = "GAME_STATE_UPDATE"
    const val TYPE_GAME_OVER = "GAME_OVER"
    const val TYPE_PLAYER_LEFT = "PLAYER_LEFT"
    const val TYPE_ERROR = "ERROR"

    /*
     * ========================================================
     * Encode / Decode یه پیام
     * ========================================================
     *
     * پیام: [type]\n[payload]\n
     *
     * برای پیام‌های بدون payload، فقط
     * [type]\n کافیه.
     */

    fun encode(
        type: String,
        payload: String = ""
    ): String {
        return "$type$MESSAGE_SEPARATOR$payload$MESSAGE_SEPARATOR"
    }

    fun decode(
        raw: String
    ): Pair<String, String>? {

        val parts = raw.split(MESSAGE_SEPARATOR, limit = 2)

        if (parts.isEmpty()) return null

        val type = parts[0].trim()

        val payload =
            if (parts.size > 1) parts[1].trim() else ""

        if (type.isEmpty()) return null

        return type to payload
    }
}