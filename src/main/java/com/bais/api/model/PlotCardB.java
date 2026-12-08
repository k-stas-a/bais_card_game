package com.bais.api.model;

import java.util.List;

/**
 * Сюжетная карта типа "Цель" — определяет правила подсчёта очков в конце игры.
 * @param id уникальный идентификатор (B1, B2, B3)
 * @param name название карты
 * @param effects список эффектов (описание для игрока)
 */
public record PlotCardB(
        String id,
        String name,
        String imageUrl,
        List<EffectCardB> effects
) {}
