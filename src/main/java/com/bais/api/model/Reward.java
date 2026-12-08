package com.bais.api.model;

/**
 * Награда, которую получает игрок за применение эффекта карты Путь.
 */
public record Reward(
        int points,                 // победные очки
        int cards,                  // карты из колоды
        int coin,                   // монеты из пула
        boolean takeDiscardTop,     // взять верхнюю карту из сброса (вместо колоды)
        boolean extraCardThisTurn,  // дать дополнительный розыгрыш в фазе 3 (на этот ход)
        int stealPoints             // кража очков у других игроков (сколько)
) {}
