package com.bais.api.service.effects;

import com.bais.api.model.Card;
import com.bais.api.model.CardType;
import com.bais.api.model.GameSession;
import com.bais.api.model.Player;
import com.bais.api.model.*;
import com.bais.api.service.FieldService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class VillainEffectHandler {

    private final FieldService fieldService;

    public VillainEffectHandler(FieldService fieldService) {
        this.fieldService = fieldService;
    }

    /**
     * Точка входа для обработки всех лиходеев.
     * @param session игровая сессия
     * @param player текущий игрок
     * @param card карта-лиходей (экземпляр)
     * @param targetIds список ID выбранных целей (для Колосса и Присвоителя)
     */
    public void handle(GameSession session, Player player, Card card, List<String> targetIds) {
        String id = card.id();
        if (id.startsWith("villain_colossus")) {
            handleColossus(session, player, card, targetIds);
        } else if (id.startsWith("villain_usurper")) {
            handleUsurper(session, player, card, targetIds);
        } else if (id.startsWith("villain_overlord")) {
            handleOverlord(session, player, card, targetIds);
        } else if (id.startsWith("villain_twilight_patron")) {
            // Сумрачный покровитель — аура, выкладывается перед игроком
            player.addCardInFront(card);
        } else {
            throw new UnsupportedOperationException("Неизвестный лиходей: " + id);
        }
    }

    // ---------- Колосс «Молот Руин» ----------
    private void handleColossus(GameSession session, Player player, Card card, List<String> targetIds) {
        // Если цели не переданы или пустые — просто сбрасываем карту.
        if (targetIds == null || targetIds.isEmpty()) {
            session.discardCard(card);
            return;
        }

        int discardedCount = 0;
        for (String targetId : targetIds) {
            Card target = fieldService.findCardById(session, targetId);
            if (target == null) continue; // цель уже не существует

            // Проверяем, что цель подходит по типу (здание или путник)
            if (target.type() == CardType.PLACE || target.type() == CardType.MAN) {
                fieldService.removeCardFromField(session, target);
                discardedCount++;
            }
        }

        // Начисляем ПО (2 за каждое удаление)
        player.addVictoryPoints(discardedCount * 2);

        // Колосс уходит в сброс
        session.discardCard(card);
    }

    // ---------- Присвоитель ----------
    private void handleUsurper(GameSession session, Player player, Card card, List<String> targetIds) {
        // Сначала начисляем ПО (у Присвоителя 2 ПО)
        player.addVictoryPoints(card.victoryPoints());

        // Если цели не переданы — просто выкладываем карту перед игроком.
        if (targetIds == null || targetIds.isEmpty()) {
            player.addCardInFront(card);
            return;
        }

        for (String targetId : targetIds) {
            Card target = fieldService.findCardById(session, targetId);
            if (target == null) continue;

            // Проверяем, что цель подходит по типу (здание или спутница)
            if (target.type() == CardType.PLACE || target.type() == CardType.WOMAN) {
                fieldService.moveCardToHand(session, player, target);
            }
        }

        // Присвоитель выкладывается перед игроком (личная зона)
        player.addCardInFront(card);
    }

    // ---------- Повелитель лиходеев ----------
    private void handleOverlord(GameSession session, Player player, Card card, List<String> targetIds) {
        // Находим всех разыгранных лиходеев на поле (общая + личные зоны)
        List<Card> allVillains = fieldService.findCardsByType(session, CardType.VILLAIN);
        int otherVillainsCount = allVillains.size();

        // Начисляем 2 ПО за каждого другого лиходея
        player.addVictoryPoints(otherVillainsCount * 2);

        // Сбрасываем выбранное здание (если игрок его выбрал и оно есть на поле)
        if (targetIds != null && !targetIds.isEmpty()) {
            Card placeToDiscard = fieldService.findCardById(session, targetIds.get(0));
            if (placeToDiscard != null && placeToDiscard.type() == CardType.PLACE) {
                fieldService.removeCardFromField(session, placeToDiscard);
            }
        }

        // Повелитель лиходеев уходит в сброс
        session.discardCard(card);
    }
}
