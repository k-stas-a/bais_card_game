package com.bais.api.model;

/**
 * Результат работы фазы.
 * Фаза НЕ решает, куда идти дальше — она только докладывает дирижёру (TurnService).
 *
 * - DONE         — фаза отработала, палочка обратно дирижёру.
 * - WAIT_PLAYER  — фаза не может отдать палочку, ждёт действия игрока.
 * - TURN_ENDED   — ход закончился (только фаза 3).
 */
public enum PhaseResult {
    DONE,
    WAIT_PLAYER,
    TURN_ENDED,
    GAME_OVER
}
