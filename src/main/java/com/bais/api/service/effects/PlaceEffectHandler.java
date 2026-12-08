package com.bais.api.service.effects;

import com.bais.api.model.*;
import com.bais.api.model.*;
import org.springframework.stereotype.Component;

@Component
public class PlaceEffectHandler {

    /**
     * Обработка карт типа PLACE.
     * @param session игровая сессия
     * @param player текущий игрок
     * @param card разыгрываемая карта
     * @param chosenItem выбранный предмет (для карт с выбором)
     */
    public void handle(GameSession session, Player player, Card card, ItemType chosenItem) {
        String id = card.id();
        if (id.startsWith("place_armory")) {
            handleArmory(player, session, card, chosenItem);
        } else if (id.startsWith("place_wand_shop")) {
            handleWandShop(player, session, card, chosenItem);
        } else if (id.startsWith("place_tavern")) {
            handleTavern(player, session, card);
        } else {
            throw new UnsupportedOperationException("Неизвестное место: " + id);
        }
    }

    // ---------- Обработчики конкретных мест ----------

    /**
     * Лавка Бронника: взять золото ИЛИ доспех.
     */
    private void handleArmory(Player player, GameSession session, Card card, ItemType chosenItem) {
        // 1. Начисляем ПО (2 очка)
        player.addVictoryPoints(card.victoryPoints());

        // 2. Если игрок выбрал предмет
        if (chosenItem != null) {
            // Разрешённые предметы: COIN или ARMOR
            if ((chosenItem == ItemType.COIN || chosenItem == ItemType.ARMOR) && session.takeItem(chosenItem)) {
                player.addItem(chosenItem);
            }
            // Если предмет не разрешён или нет в пуле — игнорируем
        }

        // 3. Карта уходит в общую зону
        session.addToCommonZone(card);
    }

    /**
     * Лавка посохов: взять посох ИЛИ золото.
     */
    private void handleWandShop(Player player, GameSession session, Card card, ItemType chosenItem) {
        // 1. Начисляем ПО (2 очка)
        player.addVictoryPoints(card.victoryPoints());

        // 2. Если игрок выбрал предмет
        if (chosenItem != null) {
            // Разрешённые предметы: WAND или COIN
            if ((chosenItem == ItemType.WAND || chosenItem == ItemType.COIN) && session.takeItem(chosenItem)) {
                player.addItem(chosenItem);
            }
        }

        // 3. Карта уходит в общую зону
        session.addToCommonZone(card);
    }

    /**
     * Таверна:
     * - текущий игрок берёт 1 карту из колоды.
     * - если сейчас ДЕНЬ: все игроки берут по 1 карте.
     * - если сейчас НОЧЬ: все игроки сбрасывают по 1 карте с руки.
     */
    private void handleTavern(Player player, GameSession session, Card card) {
        // 1. Начисляем ПО (2 очка)
        player.addVictoryPoints(card.victoryPoints());

        // 2. Текущий игрок берёт 1 карту
        if (session.hasCardsInDeck()) {
            Card drawn = session.drawCard();
            player.addCardToHand(drawn);
        }

        // 3. Эффект для всех игроков (включая текущего)
        TimeOfDay time = session.getTimeOfDay();
        if (time == TimeOfDay.DAY) {
            // Каждый игрок берёт по 1 карте
            for (Player p : session.getPlayers()) {
                if (session.hasCardsInDeck()) {
                    Card drawn = session.drawCard();
                    p.addCardToHand(drawn);
                }
            }
        } else { // NIGHT
            // Каждый игрок сбрасывает по 1 карте с руки
            for (Player p : session.getPlayers()) {
                if (!p.getHand().isEmpty()) {
                    Card toDiscard = p.getHand().get(0); // берём первую карту с руки (можно сделать выбор позже)
                    p.removeCardFromHand(toDiscard);
                    session.discardCard(toDiscard);
                }
            }
        }

        // 4. Карта уходит в общую зону
        session.addToCommonZone(card);
    }
}
