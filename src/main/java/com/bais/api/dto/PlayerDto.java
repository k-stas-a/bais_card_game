package com.bais.api.dto;

import com.bais.api.model.Card;
import com.bais.api.model.ItemType;

import java.util.List;
import java.util.Map;

/**
 * Представление игрока для конкретного клиента.
 * Своя рука — список карт. Чужая — только размер (handSize), поле hand пустое.
 */
public class PlayerDto {

    private final String name;
    private final int victoryPoints;
    private final Map<ItemType, Integer> items;
    private final List<Card> cardsInFront;
    private final List<Card> hand;      // пусто для чужих
    private final int handSize;         // для чужих — количество карт
    private final boolean viewer;

    public PlayerDto(String name, int victoryPoints, Map<ItemType, Integer> items,
                     List<Card> cardsInFront, List<Card> hand, int handSize, boolean viewer) {
        this.name = name;
        this.victoryPoints = victoryPoints;
        this.items = items;
        this.cardsInFront = cardsInFront;
        this.hand = hand;
        this.handSize = handSize;
        this.viewer = viewer;
    }

    public String getName() { return name; }
    public int getVictoryPoints() { return victoryPoints; }
    public Map<ItemType, Integer> getItems() { return items; }
    public List<Card> getCardsInFront() { return cardsInFront; }
    public List<Card> getHand() { return hand; }
    public int getHandSize() { return handSize; }
    public boolean isViewer() { return viewer; }
}
