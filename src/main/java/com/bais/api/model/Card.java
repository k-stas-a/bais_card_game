package com.bais.api.model;

import java.util.List;

/**
 * Неизменяемая модель игровой карты.
 * Соответствует всем данным, которые есть на физической карте.
 * @param id уникальный идентификатор (например, "dragon_1")
 * @param name название карты
 * @param type тип карты (см. CardType)
 * @param victoryPoints количество ПО, которое даётся сразу при розыгрыше
 * @param place куда кладётся карта после розыгрыша
 * @param effectText текстовое описание эффекта (может быть пустым)
 * @param isPermanent true, если у карты есть постоянный эффект (действует каждый ход)
 * @param countInDeck сколько копий этой карты в колоде
 */
public record Card(
        String id,
        String name,
        String icon,
        String imageUrl,
        CardType type,
        int victoryPoints,
        PlaceSymbol place,
        String effectText,
        boolean isPermanent,
        int countInDeck,
        List<CardType> cardTargets,
        List<ItemType> itemTargets
) {}
