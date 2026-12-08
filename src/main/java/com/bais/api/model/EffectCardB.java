package com.bais.api.model;

/**
 * Описание одного эффекта карты Б.
 * @param id уникальный идентификатор (например, "B1_effect_1")
 * @param description текст для отображения игроку
 */
public record EffectCardB(
        String id,
        String description
) {}