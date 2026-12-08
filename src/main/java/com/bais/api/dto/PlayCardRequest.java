package com.bais.api.dto;

import com.bais.api.model.ItemType;
import java.util.List;

public class PlayCardRequest {
    private String cardId;
    private List<String> targetIds;   // ID выбранных карт-целей
    private ItemType chosenItem;      // выбранный предмет (если нужен)

    public String getCardId() {
        return cardId;
    }

    public void setCardId(String cardId) {
        this.cardId = cardId;
    }

    public List<String> getTargetIds() {
        return targetIds;
    }

    public void setTargetIds(List<String> targetIds) {
        this.targetIds = targetIds;
    }

    public ItemType getChosenItem() {
        return chosenItem;
    }

    public void setChosenItem(ItemType chosenItem) {
        this.chosenItem = chosenItem;
    }
}
