package com.example.ktis.network

import com.example.ktis.domain.model.GameState
import com.example.ktis.domain.save.GameSaveData


/*
 * ============================================================
 * GameHost
 * ============================================================
 *
 * اینترفیس میزبان بازی.
 *
 * Host مسئول منطق بازیه:
 *  - شروع بازی
 *  - اعمال حرکات
 *  - حل دور
 *  - ذخیره/بازیابی
 *
 * دو پیاده‌سازی خواهیم داشت:
 *  - LocalGameHost : فقط یه گوشی
 *  - NetworkGameHost : با network، برای Multi-Device
 */
interface GameHost {

    /*
     * وضعیت فعلی بازی.
     */
    val gameState: GameState?

    /*
     * شروع یه بازی جدید.
     */
    fun startGame(
        playerNames: List<String>,
        aiFlags: List<Boolean>
    )

    /*
     * یه حرکت رو اعمال کن.
     *
     * @return true اگه موفق بود.
     */
    fun applyAction(action: GameAction): Boolean

    /*
     * حل دور.
     *
     * @return winnerId یا null اگه tie یا بازی تموم شد.
     */
    fun resolveRound(): Int?

    /*
     * آیا دور کامل شده؟
     */
    fun isRoundComplete(): Boolean

    /*
     * بر زدن کارت‌ها.
     */
    fun shuffle()

    /*
     * ساخت save data از وضعیت فعلی.
     */
    fun createSaveData(): GameSaveData?

    /*
     * بازیابی از save data.
     */
    fun restoreFromSave(saveData: GameSaveData): GameState

    /*
     * ذخیره‌ی فوری (مثلاً در onStop).
     */
    fun save()
}