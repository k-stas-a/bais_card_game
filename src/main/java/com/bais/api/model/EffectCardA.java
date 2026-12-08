package com.bais.api.model;

import java.util.List;

/**
 * Описание одного эффекта карты А.
 */
public record EffectCardA(
        String id,                  // уникальный идентификатор (например, "A1_effect_1")
        String description,         // текст для отображения игроку
        List<ItemType> requiredItems, // какие предметы нужны (например, ["SWORD"])
        CardType targetType,        // тип цели (VILLAIN, PLACE, MAN, WOMAN) или null
        Reward reward               // что получит игрок
) {}