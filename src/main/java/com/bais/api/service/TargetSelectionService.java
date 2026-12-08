package com.bais.api.service;

import com.bais.api.dto.TargetsResponse;
import com.bais.api.model.Card;
import com.bais.api.model.CardType;
import com.bais.api.model.GameSession;
import com.bais.api.model.ItemType;
import com.bais.api.model.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class TargetSelectionService {

    private final FieldService fieldService;

    public TargetSelectionService(FieldService fieldService) {
        this.fieldService = fieldService;
    }

    /**
     * Возвращает доступные цели для указанной карты.
     */
    public TargetsResponse getAvailableTargets(GameSession session, Card card) {
        List<CardType> requiredCardTypes = card.cardTargets() != null ? card.cardTargets() : List.of();
        Map<CardType, List<Card>> cardTargets = new HashMap<>();

        for (CardType type : requiredCardTypes) {
            List<Card> cards = fieldService.findCardsByType(session, type);
            if (!cards.isEmpty()) {
                cardTargets.put(type, cards);
            }
        }

        List<ItemType> requiredItems = card.itemTargets() != null ? card.itemTargets() : List.of();
        Map<ItemType, Integer> itemTargets = new HashMap<>();
        for (ItemType item : requiredItems) {
            int count = session.getItemCount(item);
            if (count > 0) {
                itemTargets.put(item, count);
            }
        }

        return new TargetsResponse(cardTargets, itemTargets);
    }

    /**
     * Проверяет, что переданные cardTargets валидны для карты.
     */
    public boolean validateCardTargets(GameSession session, Card card, List<String> targetIds) {
        List<CardType> requiredTypes = card.cardTargets() != null ? card.cardTargets() : List.of();
        if (requiredTypes.isEmpty()) {
            return targetIds == null || targetIds.isEmpty();
        }

        // Если цели не переданы, проверяем, есть ли доступные цели на поле
        if (targetIds == null || targetIds.isEmpty()) {
            for (CardType type : requiredTypes) {
                List<Card> available = fieldService.findCardsByType(session, type);
                if (!available.isEmpty()) {
                    return false; // есть цели, но игрок не выбрал
                }
            }
            return true; // целей нет, можно разыграть без эффекта
        }

        // --- Остальная валидация ---
        for (String id : targetIds) {
            Card found = fieldService.findCardById(session, id);
            if (found == null) {
                return false;
            }
            if (!requiredTypes.contains(found.type())) {
                return false;
            }
        }

        // Нельзя выбрать больше одной цели одного типа
        Map<CardType, Long> countByType = targetIds.stream()
                .map(id -> fieldService.findCardById(session, id))
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Card::type, Collectors.counting()));
        for (Map.Entry<CardType, Long> entry : countByType.entrySet()) {
            if (entry.getValue() > 1) {
                return false;
            }
        }

        // Проверяем, что для каждого типа, где есть доступные карты, игрок выбрал цель
        for (CardType type : requiredTypes) {
            List<Card> available = fieldService.findCardsByType(session, type);
            if (!available.isEmpty()) {
                boolean hasTarget = targetIds.stream()
                        .anyMatch(id -> {
                            Card c = fieldService.findCardById(session, id);
                            return c != null && c.type() == type;
                        });
                if (!hasTarget) {
                    return false;
                }
            }
        }

        return true;
    }
    /**
     * Проверяет, что выбранный предмет (chosenItem) допустим для карты.
     */
    public boolean validateItemTarget(ItemType chosenItem, Card card) {
        List<ItemType> requiredItems = card.itemTargets() != null ? card.itemTargets() : List.of();
        if (requiredItems.isEmpty()) {
            return chosenItem == null;
        }
        if (chosenItem == null) {
            return false;
        }
        return requiredItems.contains(chosenItem);
    }
}
