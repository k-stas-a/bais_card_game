package com.bais.api.service.effects;

import com.bais.api.model.*;
import com.bais.api.model.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ManEffectHandler {

    public void handle(GameSession session, Player player, Card card, List<String> targetIds, ItemType chosenItem) {
        String id = card.id();
        if (id.startsWith("man_bard")) {
            handleBard(session, player, card);
        } else if (id.startsWith("man_jester")) {
            handleJester(session, player, card);
        } else if (id.startsWith("man_smith")) {
            handleSmith(session, player, card, chosenItem);
        } else if (id.startsWith("man_day_patron")) {
            handleDayPatron(session, player, card);
        } else {
            throw new UnsupportedOperationException("Неизвестный путник: " + id);
        }
    }

    // ---------- Бард ----------
    private void handleBard(GameSession session, Player player, Card card) {
        // 1. Взять 2 карты из колоды (если есть)
        for (int i = 0; i < 2; i++) {
            if (session.hasCardsInDeck()) {
                Card drawn = session.drawCard();
                player.addCardToHand(drawn);
            }
        }

        // 2. Подсчитать количество других Бардов в общей зоне (исключая себя)
        long otherBards = session.getCommonZone().stream()
                .filter(c -> c.type() == CardType.MAN && c.id().startsWith("man_bard"))
                .count();

        // 3. Начислить 2 ПО за каждого другого Барда
        player.addVictoryPoints((int) otherBards * 2);

        // 4. Карта уходит в общую зону
        session.addToCommonZone(card);
    }

    // ---------- Шут ----------
    private void handleJester(GameSession session, Player player, Card card) {
        // 1. Начислить 2 ПО
        player.addVictoryPoints(card.victoryPoints());

        // 2. Раскрыть верхнюю карту колоды
        if (session.hasCardsInDeck()) {
            Card drawn = session.drawCard();
            player.addCardToHand(drawn);
            // Устанавливаем обязательную карту
            session.setPendingCardId(drawn.id());
        }

        // 3. Шут уходит в общую зону
        session.addToCommonZone(card);
    }

    // ---------- Кузнец ----------
    private void handleSmith(GameSession session, Player player, Card card, ItemType chosenItem) {
        // 1. Начислить 2 ПО
        player.addVictoryPoints(card.victoryPoints());

        // 2. Если игрок выбрал предмет (доспех или меч) — выдать из пула
        if (chosenItem != null) {
            if (chosenItem == ItemType.ARMOR || chosenItem == ItemType.SWORD) {
                if (session.takeItem(chosenItem)) {
                    player.addItem(chosenItem);
                }
            }
        }

        // 3. Карта уходит в общую зону
        session.addToCommonZone(card);
    }

    // ---------- Дневной покровитель ----------
    private void handleDayPatron(GameSession session, Player player, Card card) {
        // 1. Начислить 0 ПО (непосредственно)
        // (у карты victoryPoints = 0)

        // 2. Выложить карту перед игроком (личная зона)
        player.addCardInFront(card);
        // Постоянный эффект уже реализован в TurnEndService
    }
}
