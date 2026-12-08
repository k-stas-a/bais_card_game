package com.bais.api.dto;



import com.bais.api.model.*;
import com.bais.api.model.*;

import java.util.List;
import java.util.Map;

/**
 * Состояние игры для конкретного игрока.
 * Чужие руки скрыты. Своя — полностью.
 */
public class GameStateDto {

    private final String id;
    private final List<PlayerDto> players;
    private final int currentPlayerIndex;
    private final String currentPlayerName;
    private final GamePhase phase;
    private final int deckSize;             // колода как список (фронт показывает только размер)
    private final List<Card> discardPile;
    private final List<Card> commonZone;
    private final PlotCardA plotA;
    private final PlotCardB plotB;
    private final TimeOfDay timeOfDay;
    private final boolean finished;
    private final Map<ItemType, Integer> itemPool;
    private final String pendingCardId;
    private final int mandatoryCard;
    private final int bonusCards;
    private final List<String> winnerIds;
    private final String viewerName;                    // имя «меня» в этой сессии
    private final boolean firstTurnStarted;

    public GameStateDto(String id, List<PlayerDto> players, int currentPlayerIndex,
                        String currentPlayerName, GamePhase phase,
                        int deckSize, List<Card> discardPile, List<Card> commonZone,
                        PlotCardA plotA, PlotCardB plotB, TimeOfDay timeOfDay,
                        boolean finished, Map<ItemType, Integer> itemPool,
                        String pendingCardId, int mandatoryCard, int bonusCards,
                        List<String> winnerIds, String viewerName, boolean firstTurnStarted) {
        this.id = id;
        this.players = players;
        this.currentPlayerIndex = currentPlayerIndex;
        this.currentPlayerName = currentPlayerName;
        this.phase = phase;
        this.deckSize = deckSize;
        this.discardPile = discardPile;
        this.commonZone = commonZone;
        this.plotA = plotA;
        this.plotB = plotB;
        this.timeOfDay = timeOfDay;
        this.finished = finished;
        this.itemPool = itemPool;
        this.pendingCardId = pendingCardId;
        this.mandatoryCard = mandatoryCard;
        this.bonusCards = bonusCards;
        this.winnerIds = winnerIds;
        this.viewerName = viewerName;
        this.firstTurnStarted = firstTurnStarted;
    }

    // ---------- Геттеры ----------
    public String getId() { return id; }
    public List<PlayerDto> getPlayers() { return players; }
    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    public String getCurrentPlayerName() { return currentPlayerName; }
    public GamePhase getPhase() { return phase; }
    public int getDeckSize() { return deckSize; }
    public List<Card> getDiscardPile() { return discardPile; }
    public List<Card> getCommonZone() { return commonZone; }
    public PlotCardA getPlotA() { return plotA; }
    public PlotCardB getPlotB() { return plotB; }
    public TimeOfDay getTimeOfDay() { return timeOfDay; }
    public boolean isFinished() { return finished; }
    public Map<ItemType, Integer> getItemPool() { return itemPool; }
    public String getPendingCardId() { return pendingCardId; }
    public int getMandatoryCard() { return mandatoryCard; }
    public int getBonusCards() { return bonusCards; }
    public List<String> getWinnerIds() { return winnerIds; }
    public String getViewerName() { return viewerName; }
    public boolean isFirstTurnStarted() { return firstTurnStarted; }
    /**
     * Объект текущего игрока — для совместимости с фронтом.
     * Jackson положит его в JSON как поле "currentPlayer".
     */
    public PlayerDto getCurrentPlayer() {
        if (players == null || players.isEmpty()) return null;
        if (currentPlayerIndex < 0 || currentPlayerIndex >= players.size()) return null;
        return players.get(currentPlayerIndex);
    }
}
