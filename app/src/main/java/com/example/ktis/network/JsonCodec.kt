package com.example.ktis.network

import com.example.ktis.domain.save.CardSaveData
import com.example.ktis.domain.save.GameSaveData
import com.example.ktis.domain.save.PlayedCardSaveData
import com.example.ktis.domain.save.PlayerSaveData
import com.example.ktis.domain.save.PlayerStatsSaveData


/*
 * ============================================================
 * JsonCodec
 * ============================================================
 *
 * تبدیل GameSaveData به/از JSON.
 *
 * JSON دستی، بدون کتابخانه.
 *
 * دلیل:
 *  - بدون dependency اضافه
 *  - برای داده‌ی کوچیک کافیه
 *  - قابل debug
 *
 * بعداً اگه خواستیم می‌تونیم kotlinx.serialization
 * اضافه کنیم.
 */
object JsonCodec {

    /*
     * ========================================================
     * GameSaveData → JSON
     * ========================================================
     */
    fun gameSaveDataToJson(data: GameSaveData): String {

        val sb = StringBuilder()

        sb.append("{")

        /*
         * players
         */
        sb.append("\"players\":[")
        data.players.forEachIndexed { index, player ->
            if (index > 0) sb.append(",")
            sb.append(playerSaveDataToJson(player))
        }
        sb.append("],")

        /*
         * currentPlayerIndex
         */
        sb.append("\"currentPlayerIndex\":")
        sb.append(data.currentPlayerIndex)
        sb.append(",")

        /*
         * centerPile
         */
        sb.append("\"centerPile\":[")
        data.centerPile.forEachIndexed { index, played ->
            if (index > 0) sb.append(",")
            sb.append(playedCardSaveDataToJson(played))
        }
        sb.append("],")

        /*
         * balanceDeck
         */
        sb.append("\"balanceDeck\":[")
        data.balanceDeck.forEachIndexed { index, card ->
            if (index > 0) sb.append(",")
            sb.append(cardSaveDataToJson(card))
        }
        sb.append("],")

        /*
         * roundNumber
         */
        sb.append("\"roundNumber\":")
        sb.append(data.roundNumber)
        sb.append(",")

        /*
         * gameOver
         */
        sb.append("\"gameOver\":")
        sb.append(data.gameOver)
        sb.append(",")

        /*
         * tiedPlayerIds
         */
        sb.append("\"tiedPlayerIds\":[")
        data.tiedPlayerIds.forEachIndexed { index, id ->
            if (index > 0) sb.append(",")
            sb.append(id)
        }
        sb.append("],")

        /*
         * roundPlayerIds
         */
        sb.append("\"roundPlayerIds\":[")
        data.roundPlayerIds.forEachIndexed { index, id ->
            if (index > 0) sb.append(",")
            sb.append(id)
        }
        sb.append("],")

        /*
         * roundPlayedPlayerIds
         */
        sb.append("\"roundPlayedPlayerIds\":[")
        data.roundPlayedPlayerIds.forEachIndexed { index, id ->
            if (index > 0) sb.append(",")
            sb.append(id)
        }
        sb.append("],")

        /*
         * playerStats
         */
        sb.append("\"playerStats\":[")
        data.playerStats.forEachIndexed { index, stats ->
            if (index > 0) sb.append(",")
            sb.append(playerStatsSaveDataToJson(stats))
        }
        sb.append("]")

        sb.append("}")

        return sb.toString()
    }

    /*
     * ========================================================
     * JSON → GameSaveData
     * ========================================================
     */
    fun gameSaveDataFromJson(json: String): GameSaveData? {

        return try {

            val players =
                parseArrayField(json, "players")
                    .mapNotNull { playerSaveDataFromJson(it) }

            val currentPlayerIndex =
                parseIntField(json, "currentPlayerIndex") ?: 0

            val centerPile =
                parseArrayField(json, "centerPile")
                    .mapNotNull { playedCardSaveDataFromJson(it) }

            val balanceDeck =
                parseArrayField(json, "balanceDeck")
                    .mapNotNull { cardSaveDataFromJson(it) }

            val roundNumber =
                parseIntField(json, "roundNumber") ?: 1

            val gameOver =
                parseBooleanField(json, "gameOver") ?: false

            val tiedPlayerIds =
                parseIntArrayField(json, "tiedPlayerIds")

            val roundPlayerIds =
                parseIntArrayField(json, "roundPlayerIds")

            val roundPlayedPlayerIds =
                parseIntArrayField(json, "roundPlayedPlayerIds")

            val playerStats =
                parseArrayField(json, "playerStats")
                    .mapNotNull { playerStatsSaveDataFromJson(it) }

            GameSaveData(
                players = players,
                currentPlayerIndex = currentPlayerIndex,
                centerPile = centerPile,
                balanceDeck = balanceDeck,
                roundNumber = roundNumber,
                gameOver = gameOver,
                tiedPlayerIds = tiedPlayerIds,
                roundPlayerIds = roundPlayerIds,
                roundPlayedPlayerIds = roundPlayedPlayerIds,
                playerStats = playerStats
            )

        } catch (_: Exception) {
            null
        }
    }

    /*
     * ========================================================
     * PlayerSaveData
     * ========================================================
     */
    private fun playerSaveDataToJson(player: PlayerSaveData): String {

        val sb = StringBuilder()

        sb.append("{")
        sb.append("\"id\":").append(player.id).append(",")
        sb.append("\"name\":\"").append(escape(player.name)).append("\",")
        sb.append("\"seat\":").append(player.seat).append(",")
        sb.append("\"isAI\":").append(player.isAI).append(",")

        sb.append("\"drawPile\":[")
        player.drawPile.forEachIndexed { index, card ->
            if (index > 0) sb.append(",")
            sb.append(cardSaveDataToJson(card))
        }
        sb.append("],")

        sb.append("\"collectedCards\":[")
        player.collectedCards.forEachIndexed { index, card ->
            if (index > 0) sb.append(",")
            sb.append(cardSaveDataToJson(card))
        }
        sb.append("]")

        sb.append("}")

        return sb.toString()
    }

    private fun playerSaveDataFromJson(json: String): PlayerSaveData? {

        return try {

            val id = parseIntField(json, "id") ?: return null
            val name = parseStringField(json, "name") ?: return null
            val seat = parseIntField(json, "seat") ?: 0
            val isAI = parseBooleanField(json, "isAI") ?: false

            val drawPile =
                parseArrayField(json, "drawPile")
                    .mapNotNull { cardSaveDataFromJson(it) }

            val collectedCards =
                parseArrayField(json, "collectedCards")
                    .mapNotNull { cardSaveDataFromJson(it) }

            PlayerSaveData(
                id = id,
                name = name,
                seat = seat,
                isAI = isAI,
                drawPile = drawPile,
                collectedCards = collectedCards
            )

        } catch (_: Exception) {
            null
        }
    }

    /*
     * ========================================================
     * CardSaveData
     * ========================================================
     */
    private fun cardSaveDataToJson(card: CardSaveData): String {
        return "{\"suit\":\"${escape(card.suit)}\",\"rank\":\"${escape(card.rank)}\"}"
    }

    private fun cardSaveDataFromJson(json: String): CardSaveData? {

        return try {

            val suit = parseStringField(json, "suit") ?: return null
            val rank = parseStringField(json, "rank") ?: return null

            CardSaveData(suit = suit, rank = rank)

        } catch (_: Exception) {
            null
        }
    }

    /*
     * ========================================================
     * PlayedCardSaveData
     * ========================================================
     */
    private fun playedCardSaveDataToJson(played: PlayedCardSaveData): String {

        return "{\"playerId\":${played.playerId},\"card\":${cardSaveDataToJson(played.card)}}"
    }

    private fun playedCardSaveDataFromJson(json: String): PlayedCardSaveData? {

        return try {

            val playerId = parseIntField(json, "playerId") ?: return null
            val cardJson = parseObjectField(json, "card") ?: return null
            val card = cardSaveDataFromJson(cardJson) ?: return null

            PlayedCardSaveData(playerId = playerId, card = card)

        } catch (_: Exception) {
            null
        }
    }

    /*
     * ========================================================
     * PlayerStatsSaveData
     * ========================================================
     */
    private fun playerStatsSaveDataToJson(stats: PlayerStatsSaveData): String {

        return "{\"playerId\":${stats.playerId},\"roundWins\":${stats.roundWins},\"tieCount\":${stats.tieCount}}"
    }

    private fun playerStatsSaveDataFromJson(json: String): PlayerStatsSaveData? {

        return try {

            val playerId = parseIntField(json, "playerId") ?: return null
            val roundWins = parseIntField(json, "roundWins") ?: 0
            val tieCount = parseIntField(json, "tieCount") ?: 0

            PlayerStatsSaveData(
                playerId = playerId,
                roundWins = roundWins,
                tieCount = tieCount
            )

        } catch (_: Exception) {
            null
        }
    }

    /*
     * ========================================================
     * هلپرها
     * ========================================================
     */

    private fun escape(s: String): String {
        return s
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
    }

    private fun unescape(s: String): String {
        return s
            .replace("\\n", "\n")
            .replace("\\r", "\r")
            .replace("\\\"", "\"")
            .replace("\\\\", "\\")
    }

    /*
     * پیدا کردن مقدار یه فیلد عددی.
     */
    private fun parseIntField(json: String, field: String): Int? {

        val pattern = "\"$field\":"
        val index = json.indexOf(pattern)
        if (index < 0) return null

        val start = index + pattern.length
        val end = findFieldEnd(json, start)

        return json.substring(start, end).trim().toIntOrNull()
    }

    /*
     * پیدا کردن مقدار یه فیلد boolean.
     */
    private fun parseBooleanField(json: String, field: String): Boolean? {

        val pattern = "\"$field\":"
        val index = json.indexOf(pattern)
        if (index < 0) return null

        val start = index + pattern.length
        val end = findFieldEnd(json, start)

        return json.substring(start, end).trim().toBooleanStrictOrNull()
    }

    /*
     * پیدا کردن مقدار یه فیلد string.
     */
    private fun parseStringField(json: String, field: String): String? {

        val pattern = "\"$field\":\""
        val index = json.indexOf(pattern)
        if (index < 0) return null

        val start = index + pattern.length
        val end = findStringEnd(json, start)

        if (end < 0) return null

        return unescape(json.substring(start, end))
    }

    /*
     * پیدا کردن یه فیلد object (بین { و }).
     */
    private fun parseObjectField(json: String, field: String): String? {

        val pattern = "\"$field\":"
        val index = json.indexOf(pattern)
        if (index < 0) return null

        val start = index + pattern.length

        if (start >= json.length) return null
        if (json[start] != '{') return null

        val end = findMatchingBrace(json, start)
        if (end < 0) return null

        return json.substring(start, end + 1)
    }

    /*
     * پیدا کردن یه فیلد array (بین [ و ]).
     * برمی‌گردونه به‌صورت لیستی از رشته‌ها (هر عنصر جدا).
     */
    private fun parseArrayField(json: String, field: String): List<String> {

        val pattern = "\"$field\":["
        val index = json.indexOf(pattern)
        if (index < 0) return emptyList()

        val start = index + pattern.length - 1  // اشاره به [

        if (json[start] != '[') return emptyList()

        val end = findMatchingBracket(json, start)
        if (end < 0) return emptyList()

        val inner = json.substring(start + 1, end)

        return splitTopLevel(inner)
    }

    /*
     * پیدا کردن array از اعداد صحیح.
     */
    private fun parseIntArrayField(json: String, field: String): List<Int> {

        val pattern = "\"$field\":["
        val index = json.indexOf(pattern)
        if (index < 0) return emptyList()

        val start = index + pattern.length - 1

        if (json[start] != '[') return emptyList()

        val end = findMatchingBracket(json, start)
        if (end < 0) return emptyList()

        val inner = json.substring(start + 1, end).trim()
        if (inner.isEmpty()) return emptyList()

        return inner.split(",").mapNotNull { it.trim().toIntOrNull() }
    }

    /*
     * پیدا کردن انتهای یه مقدار ساده (نه object نه array).
     */
    private fun findFieldEnd(json: String, start: Int): Int {

        var i = start

        while (i < json.length) {
            val c = json[i]
            if (c == ',' || c == '}' || c == ']') {
                return i
            }
            i++
        }

        return json.length
    }

    /*
     * پیدا کردن انتهای یه string (با احتساب escape).
     */
    private fun findStringEnd(json: String, start: Int): Int {

        var i = start
        var escaped = false

        while (i < json.length) {
            val c = json[i]

            if (escaped) {
                escaped = false
            } else if (c == '\\') {
                escaped = true
            } else if (c == '"') {
                return i
            }

            i++
        }

        return -1
    }

    /*
     * پیدا کردن } متناظر با {.
     */
    private fun findMatchingBrace(json: String, start: Int): Int {

        var depth = 0
        var i = start

        while (i < json.length) {
            when (json[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return i
                }
            }
            i++
        }

        return -1
    }

    /*
     * پیدا کردن ] متناظر با [.
     */
    private fun findMatchingBracket(json: String, start: Int): Int {

        var depth = 0
        var i = start

        while (i < json.length) {
            when (json[i]) {
                '[' -> depth++
                ']' -> {
                    depth--
                    if (depth == 0) return i
                }
            }
            i++
        }

        return -1
    }

    /*
     * تقسیم یه محتوای array به عناصر سطح اول.
     *
     * مثال: "1,2,3" → ["1", "2", "3"]
     *       '{"a":1},{"b":2}' → ['{"a":1}', '{"b":2}']
     */
    private fun splitTopLevel(inner: String): List<String> {

        if (inner.isBlank()) return emptyList()

        val result = mutableListOf<String>()

        var depth = 0
        var inString = false
        var escaped = false
        var start = 0

        var i = 0
        while (i < inner.length) {

            val c = inner[i]

            if (escaped) {
                escaped = false
            } else if (c == '\\') {
                escaped = true
            } else if (c == '"') {
                inString = !inString
            } else if (!inString) {
                when (c) {
                    '{', '[' -> depth++
                    '}', ']' -> depth--
                    ',' -> {
                        if (depth == 0) {
                            result.add(inner.substring(start, i).trim())
                            start = i + 1
                        }
                    }
                }
            }

            i++
        }

        if (start < inner.length) {
            result.add(inner.substring(start).trim())
        }

        return result.filter { it.isNotEmpty() }
    }
}