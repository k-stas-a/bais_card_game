package com.bais.api.service.effects;

import com.bais.api.model.*;
import com.bais.api.model.*;
import com.bais.api.service.FieldService;
import com.bais.api.service.GameService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WomanEffectHandler {

    private final FieldService fieldService;
    private final GameService gameService;

    public WomanEffectHandler(FieldService fieldService, GameService gameService) {
        this.fieldService = fieldService;
        this.gameService = gameService;
    }

    public void handle(GameSession session, Player player, Card card, List<String> targetIds, ItemType chosenItem) {
        String id = card.id();
        if (id.startsWith("woman_trickster")) {
            handleTrickster(session, player, card);
        } else if (id.startsWith("woman_huntress")) {
            handleHuntress(session, player, card, targetIds);
        } else if (id.startsWith("woman_recluse")) {
            handleRecluse(session, player, card);
        } else if (id.startsWith("woman_mentor")) {
            handleMentor(session, player, card, chosenItem);
        } else if (id.startsWith("woman_seer")) {
            handleSeer(session, player, card);
        } else {
            throw new UnsupportedOperationException("Неизвестная спутница: " + id);
        }
    }

    // ---------- Плутовка ----------
    private void handleTrickster(GameSession session, Player player, Card card) {
        // 1. Начисляем 1 ПО
        player.addVictoryPoints(card.victoryPoints());

        // 2. +1 ПО за каждое разыгранное здание (в общей зоне)
        int placesCount = (int) session.getCommonZone().stream()
                .filter(c -> c.type() == CardType.PLACE)
                .count();
        player.addVictoryPoints(placesCount);

        // 3. +1 карта из колоды за каждую разыгранную Плутовку (кроме себя)
        long tricksterCount = session.getCommonZone().stream()
                .filter(c -> c.type() == CardType.WOMAN && c.id().startsWith("woman_trickster"))
                .count();
        for (int i = 0; i < tricksterCount; i++) {
            if (session.hasCardsInDeck()) {
                Card drawn = session.drawCard();
                player.addCardToHand(drawn);
            }
        }

        // 4. Карта уходит в общую зону
        session.addToCommonZone(card);
    }

    // ---------- Охотница ----------
    private void handleHuntress(GameSession session, Player player, Card card, List<String> targetIds) {
        // 1. Начисляем 2 ПО
        player.addVictoryPoints(card.victoryPoints());

        // 2. Если есть цель — забираем путника на руку
        if (targetIds != null && !targetIds.isEmpty()) {
            String targetId = targetIds.get(0);
            Card target = fieldService.findCardById(session, targetId);
            if (target != null && target.type() == CardType.MAN) {
                fieldService.moveCardToHand(session, player, target);
            }
        }

        // 3. Карта уходит в общую зону
        session.addToCommonZone(card);
    }

    // ---------- Затворница ----------
    private void handleRecluse(GameSession session, Player player, Card card) {
        // 1. Начисляем 0 ПО
        // 2. Карта выкладывается в личную зону (перед игроком)
        player.addCardInFront(card);
        // Постоянный эффект (не берёт карты, +1 к розыгрышу) уже реализован в WitchService
    }

    // ---------- Наставница ----------
    private void handleMentor(GameSession session, Player player, Card card, ItemType chosenItem) {
        // 1. Начисляем 2 ПО
        player.addVictoryPoints(card.victoryPoints());

        // 2. Если игрок выбрал предмет (посох или меч) — выдаём из пула
        if (chosenItem != null) {
            if (chosenItem == ItemType.WAND || chosenItem == ItemType.SWORD) {
                if (session.takeItem(chosenItem)) {
                    player.addItem(chosenItem);
                }
            }
        }

        // 3. Карта уходит в общую зону
        session.addToCommonZone(card);
    }

    // ---------- Ворожея ----------
    private void handleSeer(GameSession session, Player player, Card card) {
        // 1. Начисляем 1 ПО
        player.addVictoryPoints(card.victoryPoints());

        // 2. Берём карты из колоды: первая в руку, вторая в сброс
        if (session.hasCardsInDeck()) {
            Card first = session.drawCard();
            player.addCardToHand(first);

            if (session.hasCardsInDeck()) {
                Card second = session.drawCard();
                session.discardCard(second);
            }
        }

        // 3. Даём право на дополнительную карту
        session.setBonusCards(session.getBonusCards() + 1);

        // 4. Ворожея уходит в сброс
        session.discardCard(card);
    }
}
