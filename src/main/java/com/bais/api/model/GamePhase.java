package com.bais.api.model;

/**
 * Фазы хода игрока.
 */
public enum GamePhase {
    DRAW,           // Фаза 1: взять карту из колоды
    PLAY_ITEM,      // Фаза 2: разыграть предмет (по желанию)
    PLAY_CARD       // Фаза 3: разыграть карту с руки (обязательно)
}