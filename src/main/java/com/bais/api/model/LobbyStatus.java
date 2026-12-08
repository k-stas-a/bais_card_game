package com.bais.api.model;

/**
 * Статус лобби.
 */
public enum LobbyStatus {
    WAITING,   // ждём игроков, можно присоединиться
    STARTED    // игра началась, лобби закрыто
}