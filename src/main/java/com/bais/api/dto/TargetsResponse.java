package com.bais.api.dto;

import com.bais.api.model.Card;
import com.bais.api.model.CardType;
import com.bais.api.model.ItemType;

import java.util.List;
import java.util.Map;

public class TargetsResponse {
    private final Map<CardType, List<Card>> cardTargets;
    private final Map<ItemType, Integer> itemTargets;

    public TargetsResponse(Map<CardType, List<Card>> cardTargets,
                           Map<ItemType, Integer> itemTargets) {
        this.cardTargets = cardTargets;
        this.itemTargets = itemTargets;
    }

    public Map<CardType, List<Card>> getCardTargets() {
        return cardTargets;
    }

    public Map<ItemType, Integer> getItemTargets() {
        return itemTargets;
    }

    public boolean isEmpty() {
        return (cardTargets == null || cardTargets.isEmpty()) &&
                (itemTargets == null || itemTargets.isEmpty());
    }
}
