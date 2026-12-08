package com.bais.api.model;

import java.util.List;

/**
 * Сюжетная карта типа "Путь" — определяет правила использования предметов во время игры.
 * @param id уникальный идентификатор (A1, A2, A3)
 * @param name название карты
 * @param effects список эффектов (пока просто строки, позже заменим на объекты)
 */
public record PlotCardA(
        String id,
        String name,
        String imageUrl,
        List<EffectCardA> effects
) {}
