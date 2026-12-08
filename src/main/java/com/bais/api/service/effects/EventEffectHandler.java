package com.bais.api.service.effects;

import com.bais.api.model.*;
import com.bais.api.model.*;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class EventEffectHandler {

    /**
     * Обработка карт типа EVENT.
     */
    public void handle(GameSession session, Player player, Card card, ItemType chosenItem) {
        String id = card.id();
        if (id.startsWith("event_day_tribute")) {
            handleDayTribute(player, session, card);
        } else if (id.startsWith("event_night_tribute")) {
            handleNightTribute(player, session, card);
        } else if (id.startsWith("event_treasury_gift")) {
            handleTreasuryGift(player, session, card, chosenItem);
        } else if (id.startsWith("event_day")) {
            handleDay(player, session, card);
        } else if (id.startsWith("event_night")) {
            handleNight(player, session, card);
        } else {
            throw new UnsupportedOperationException("Неизвестное событие: " + id);
        }
    }

    // ---------- Дневной оброк ----------
    private void handleDayTribute(Player player, GameSession session, Card card) {
        // Взять 1 карту
        if (session.hasCardsInDeck()) {
            player.addCardToHand(session.drawCard());
        }

        // Подсчёт зданий в общей зоне
        long places = session.getCommonZone().stream()
                .filter(c -> c.type() == CardType.PLACE)
                .count();

        int pointsPerPlace = (session.getTimeOfDay() == TimeOfDay.DAY) ? 2 : 1;
        player.addVictoryPoints((int) places * pointsPerPlace);

        // Карта в сброс
        session.discardCard(card);
    }

    // ---------- Ночной побор ----------
    private void handleNightTribute(Player player, GameSession session, Card card) {
        // Взять 1 карту
        if (session.hasCardsInDeck()) {
            player.addCardToHand(session.drawCard());
        }

        // Подсчёт зданий в общей зоне
        long places = session.getCommonZone().stream()
                .filter(c -> c.type() == CardType.PLACE)
                .count();

        int pointsPerPlace = (session.getTimeOfDay() == TimeOfDay.DAY) ? 1 : 2;
        player.addVictoryPoints((int) places * pointsPerPlace);

        // Карта в сброс
        session.discardCard(card);
    }

    // ---------- Дар сокровищницы ----------
    private void handleTreasuryGift(Player player, GameSession session, Card card, ItemType chosenItem) {
        // Начисляем 1 ПО
        player.addVictoryPoints(card.victoryPoints());

        // Если игрок выбрал предмет и он есть в пуле
        if (chosenItem != null) {
            if (session.takeItem(chosenItem)) {
                player.addItem(chosenItem);
            }
            // Если предмета нет в пуле — игнорируем выдачу
        }

        // Карта в сброс
        session.discardCard(card);
    }

    // ---------- День ----------
    private void handleDay(Player player, GameSession session, Card card) {
        // Начисляем 3 ПО
        player.addVictoryPoints(card.victoryPoints());

        // Меняем время суток
        session.setTimeOfDay(TimeOfDay.DAY);

        // Сбрасываем все карты НОЧЬ со стола
        discardCardsByType(session, CardType.NIGHT);

        // Карта остаётся в общей зоне
        session.addToCommonZone(card);
    }

    // ---------- Ночь ----------
    private void handleNight(Player player, GameSession session, Card card) {
        // Начисляем 2 ПО
        player.addVictoryPoints(card.victoryPoints());

        // Меняем время суток
        session.setTimeOfDay(TimeOfDay.NIGHT);

        // Сбрасываем все карты ДЕНЬ со стола
        discardCardsByType(session, CardType.DAY);

        // Карта остаётся в общей зоне
        session.addToCommonZone(card);
    }

    // ---------- Вспомогательный метод для сброса карт по типу ----------
    private void discardCardsByType(GameSession session, CardType type) {
        List<Card> toDiscard = new ArrayList<>();

        // Ищем в общей зоне
        for (Card c : session.getCommonZone()) {
            if (c.type() == type) {
                toDiscard.add(c);
            }
        }

        // Ищем в личных зонах игроков
        for (Player p : session.getPlayers()) {
            for (Card c : p.getCardsInFront()) {
                if (c.type() == type) {
                    toDiscard.add(c);
                }
            }
        }

        // Удаляем найденные карты и отправляем в сброс
        for (Card c : toDiscard) {
            // Удаляем из общей зоны
            if (session.getCommonZone().remove(c)) {
                session.discardCard(c);
                continue;
            }
            // Удаляем из личных зон
            for (Player p : session.getPlayers()) {
                if (p.getCardsInFront().remove(c)) {
                    session.discardCard(c);
                    break;
                }
            }
        }
    }
}
