package com.bais.api.service;

import com.bais.api.model.Card;
import com.bais.api.model.CardType;
import com.bais.api.model.GameSession;
import com.bais.api.model.Player;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для работы с картами на игровом поле.
 * Содержит методы поиска, удаления, перемещения карт.
 */
@Service
public class FieldService {

    // ---------- Поиск карт ----------

    /**
     * Находит карту по её ID на всём поле (общая зона + личные зоны всех игроков).
     * @param session игровая сессия
     * @param cardId ID карты
     * @return карта или null, если не найдена
     */
    public Card findCardById(GameSession session, String cardId) {
        // Поиск в общей зоне
        for (Card c : session.getCommonZone()) {
            if (c.id().equals(cardId)) {
                return c;
            }
        }
        // Поиск в личных зонах игроков
        for (Player p : session.getPlayers()) {
            for (Card c : p.getCardsInFront()) {
                if (c.id().equals(cardId)) {
                    return c;
                }
            }
        }
        return null;
    }

    /**
     * Находит все карты указанного типа на поле (общая зона + личные зоны всех игроков).
     * @param session игровая сессия
     * @param type тип карты
     * @return список карт (может быть пустым)
     */
    public List<Card> findCardsByType(GameSession session, CardType type) {
        List<Card> result = new ArrayList<>();
        for (Card c : session.getCommonZone()) {
            if (c.type() == type) {
                result.add(c);
            }
        }
        for (Player p : session.getPlayers()) {
            for (Card c : p.getCardsInFront()) {
                if (c.type() == type) {
                    result.add(c);
                }
            }
        }
        return result;
    }

    /**
     * Подсчитывает количество карт указанного типа на поле.
     * @param session игровая сессия
     * @param type тип карты
     * @return количество карт
     */
    public int countCardsByType(GameSession session, CardType type) {
        return findCardsByType(session, type).size();
    }

    // ---------- Удаление и перемещение карт ----------

    /**
     * Удаляет конкретную карту с поля (из любой зоны) и отправляет в сброс.
     * @param session игровая сессия
     * @param card карта, которую нужно удалить (должна быть на поле)
     * @throws IllegalArgumentException если карта не найдена на поле
     */
    public void removeCardFromField(GameSession session, Card card) {
        // Пытаемся удалить из общей зоны
        if (session.getCommonZone().remove(card)) {
            session.discardCard(card);
            return;
        }
        // Пытаемся удалить из личных зон игроков
        for (Player p : session.getPlayers()) {
            if (p.getCardsInFront().remove(card)) {
                session.discardCard(card);
                return;
            }
        }
        throw new IllegalArgumentException("Карта " + card.id() + " не найдена на поле");
    }

    /**
     * Перемещает карту с поля в руку указанного игрока.
     * @param session игровая сессия
     * @param player игрок, которому нужно добавить карту в руку
     * @param card карта, которую нужно переместить (должна быть на поле)
     */
    public void moveCardToHand(GameSession session, Player player, Card card) {
        // Пытаемся удалить из общей зоны
        if (session.getCommonZone().remove(card)) {
            player.addCardToHand(card);
            return;
        }
        // Пытаемся удалить из личных зон игроков
        for (Player p : session.getPlayers()) {
            if (p.getCardsInFront().remove(card)) {
                player.addCardToHand(card);
                return;
            }
        }
        throw new IllegalArgumentException("Карта " + card.id() + " не найдена на поле");
    }

    /**
     * Добавляет карту в общую зону (если карта ещё не на поле).
     * @param session игровая сессия
     * @param card карта
     */
    public void moveCardToCommonZone(GameSession session, Card card) {
        // Проверяем, не находится ли карта уже на поле (чтобы не дублировать)
        if (findCardById(session, card.id()) != null) {
            return;
        }
        session.addToCommonZone(card);
    }

    /**
     * Добавляет карту в личную зону игрока (перед ним).
     * @param player игрок
     * @param card карта
     */
    public void moveCardToPlayerFront(Player player, Card card) {
        // Проверяем, не находится ли карта уже на поле (чтобы не дублировать)
        // Здесь мы не проверяем, потому что это метод просто добавляет, а не перемещает.
        // Если нужно переместить, используем removeCardFromField + addCardInFront.
        player.addCardInFront(card);
    }

    // ---------- Информационные методы ----------

    /**
     * Определяет местоположение карты на поле.
     * @param session игровая сессия
     * @param card карта
     * @return строка с описанием: "commonZone" или "playerZone:{имя игрока}" или null, если карта не найдена
     */
    public String getCardLocation(GameSession session, Card card) {
        if (session.getCommonZone().contains(card)) {
            return "commonZone";
        }
        for (Player p : session.getPlayers()) {
            if (p.getCardsInFront().contains(card)) {
                return "playerZone:" + p.getName();
            }
        }
        return null;
    }

    /**
     * Проверяет, находится ли карта на поле (общая или личная зона).
     * @param session игровая сессия
     * @param card карта
     * @return true, если карта на поле
     */
    public boolean isCardOnField(GameSession session, Card card) {
        return getCardLocation(session, card) != null;
    }
}
