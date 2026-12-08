package com.bais.api.model;

/**
 * Куда кладётся карта после розыгрыша.
 * Соответствует символам на карте.
 */
public enum PlaceSymbol {
    DISCARD,        // В стопку сброса
    BEFORE_PLAYER,  // Перед игроком (личная зона)
    COMMON_ZONE     // В общую зону (центр стола)
}
