package com.bais.api.dto;

import com.bais.api.model.Card;
import com.bais.api.model.ItemType;

import java.util.List;

/**
 * Доступное действие для игрока в фазе 2 (розыгрыш предмета).
 */
public class AvailableAction {

    private String effectId;
    private String targetId; // может быть null
    private String description;
    private List<ItemType> consumes;
    private Card target;
    private String targetLocation;
    private String rewardDescription;

    public AvailableAction(String effectId, String targetId, String description,
                           List<ItemType> consumes,
                           Card target, String targetLocation,
                           String rewardDescription) {
        this.effectId = effectId;
        this.targetId = targetId;
        this.description = description;
        this.consumes = consumes;
        this.target = target;
        this.targetLocation = targetLocation;
        this.rewardDescription = rewardDescription;
    }

    public String getEffectId() {
        return effectId;
    }

    public String getTargetId() {
        return targetId;
    }

    public String getDescription() {
        return description;
    }

    public List<ItemType> getConsumes() {
        return consumes;
    }

    public Card getTarget() {
        return target;
    }

    public String getTargetLocation() {
        return targetLocation;
    }

    public String getRewardDescription() {
        return rewardDescription;
    }
}
