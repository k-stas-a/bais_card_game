package com.bais.api.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Игрок в игре "Страшные сказки".
 * Хранит состояние: имя, рука, личная зона, предметы, победные очки.
 */
public class Player {

    private final String name;                 // Имя игрока
    private final List<Card> hand;             // Карты на руке
    private final List<Card> cardsInFront;     // Карты перед игроком (личная зона)
    private final Map<ItemType, Integer> items; // Предметы (жетоны)
    private int victoryPoints;                 // Победные очки

    public Player(String name) {
        this.name = name;
        this.hand = new ArrayList<>();
        this.cardsInFront = new ArrayList<>();
        this.items = new HashMap<>();
        this.victoryPoints = 0;
    }

    // ---------- Геттеры ----------
    public String getName() {
        return name;
    }

    public List<Card> getHand() {
        return hand;
    }

    public List<Card> getCardsInFront() {
        return cardsInFront;
    }

    public Map<ItemType, Integer> getItems() {
        return items;
    }

    public int getVictoryPoints() {
        return victoryPoints;
    }

    // ---------- Работа с картами ----------
    public void addCardToHand(Card card) {
        hand.add(card);
    }

    public void removeCardFromHand(Card card) {
        hand.remove(card);
    }

    public void addCardInFront(Card card) {
        cardsInFront.add(card);
    }

    public void removeCardFromFront(Card card) {
        cardsInFront.remove(card);
    }

    // ---------- Работа с предметами ----------
    /**
     * Добавляет предмет игроку. Если предмета ещё нет — создаёт запись с количеством 1,
     * иначе увеличивает счётчик.
     */
    public void addItem(ItemType item) {
        items.put(item, items.getOrDefault(item, 0) + 1);
    }

    /**
     * Удаляет один предмет. Если количество становится 0, запись удаляется.
     * @return true, если предмет был и удалён; false, если предмета не было.
     */
    public boolean removeItem(ItemType item) {
        Integer count = items.get(item);
        if (count == null || count == 0) {
            return false;
        }
        if (count == 1) {
            items.remove(item);
        } else {
            items.put(item, count - 1);
        }
        return true;
    }

    /**
     * Проверяет, есть ли у игрока хотя бы один предмет указанного типа.
     */
    public boolean hasItem(ItemType item) {
        return items.getOrDefault(item, 0) > 0;
    }

    // ---------- Работа с очками ----------
    public void addVictoryPoints(int points) {
        this.victoryPoints += points;
    }

    // ---------- Вспомогательные методы ----------
    /**
     * @return общее количество карт на руке и перед игроком (для некоторых эффектов).
     */
    public int totalCardsOnField() {
        return hand.size() + cardsInFront.size();
    }

    @Override
    public String toString() {
        return "Player{" +
                "name='" + name + '\'' +
                ", hand=" + hand.size() +
                ", cardsInFront=" + cardsInFront.size() +
                ", items=" + items +
                ", victoryPoints=" + victoryPoints +
                '}';
    }
}
