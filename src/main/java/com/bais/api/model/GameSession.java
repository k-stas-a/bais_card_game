package com.bais.api.model;

import java.util.*;

/**
 * Игровая сессия — состояние всей игры.
 * Хранит игроков, колоду, сброс, общую зону, сюжетные карты и управляет ходом игры.
 */
public class GameSession {

    private final String id;                              // Уникальный ID игры
    private final List<Player> players;                   // Игроки
    private int currentPlayerIndex;                       // Индекс текущего игрока
    private GamePhase phase;                              // Текущая фаза хода
    private final Queue<Card> deck;                       // Колода (очередь карт)
    private final List<Card> discardPile;                 // Стопка сброса
    private final List<Card> commonZone;                  // Общая зона
    private final PlotCardA plotA;                        // Карта Пути
    private final PlotCardB plotB;                        // Карта Цели
    private TimeOfDay timeOfDay;                          // Текущее время суток
    private boolean finished;                             // Закончена ли игра
    private final Map<ItemType, Integer> itemPool;
    private String pendingCardId;
    private int mandatoryCard = 1;   // обязательная карта (0 или 1)
    private int bonusCards = 0;      // бонусные карты
    private List<String> winnerIds = new ArrayList<>(); // победители
    private final Map<String, String> playerTokens = new HashMap<>(); // токены игроков (name → token). Пусто для hot-seat, заполнено для онлайна.
    private boolean firstTurnStarted = false;

    /**
     * Конструктор для создания новой игры.
     */
    public GameSession(String id, List<Player> players, Queue<Card> deck,
                       PlotCardA plotA, PlotCardB plotB) {
        this.id = id;
        this.players = players;
        this.currentPlayerIndex = 0;
        this.phase = GamePhase.DRAW;
        this.deck = new ArrayDeque<>(deck);       // Создаём копию колоды
        this.discardPile = new ArrayList<>();
        this.commonZone = new ArrayList<>();
        this.plotA = plotA;
        this.plotB = plotB;
        this.timeOfDay = TimeOfDay.NIGHT;         // Игра начинается с ночи
        this.finished = false;
        this.itemPool = new EnumMap<>(ItemType.class);
        itemPool.put(ItemType.COIN, 8);
        itemPool.put(ItemType.SWORD, 4);
        itemPool.put(ItemType.ARMOR, 4);
        itemPool.put(ItemType.WAND, 4);
    }

    // ---------- Геттеры ----------
    public String getId() {
        return id;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public Player getCurrentPlayer() {
        if (players.isEmpty()) return null;
        return players.get(currentPlayerIndex);
    }

    public GamePhase getPhase() {
        return phase;
    }

    public Queue<Card> getDeck() {
        return deck;
    }

    public List<Card> getDiscardPile() {
        return discardPile;
    }

    public List<Card> getCommonZone() {
        return commonZone;
    }

    public PlotCardA getPlotA() {
        return plotA;
    }

    public PlotCardB getPlotB() {
        return plotB;
    }

    public TimeOfDay getTimeOfDay() {
        return timeOfDay;
    }

    public boolean isFinished() {
        return finished;
    }
    public int getMandatoryCard() {
        return mandatoryCard;
    }

    public int getBonusCards() {
        return bonusCards;
    }

    public List<String> getWinnerIds() {
        return winnerIds; }

    public Map<String, String> getPlayerTokens() {
        return playerTokens;
    }
    public boolean isFirstTurnStarted() { return firstTurnStarted; }


    // ---------- Сеттеры для изменяемого состояния ----------

    public void setCurrentPlayerIndex(int currentPlayerIndex) {
        this.currentPlayerIndex = currentPlayerIndex;
    }

    public void setPhase(GamePhase phase) {
        this.phase = phase;
    }

    public void setTimeOfDay(TimeOfDay timeOfDay) {
        this.timeOfDay = timeOfDay;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }
    public String getPendingCardId() {
        return pendingCardId;
    }

    public void setPendingCardId(String pendingCardId) {
        this.pendingCardId = pendingCardId;
    }

    public boolean hasPendingCard() {
        return pendingCardId != null && !pendingCardId.isEmpty();
    }

    public void setMandatoryCard(int mandatoryCard) {
        this.mandatoryCard = mandatoryCard;
    }

    public void setBonusCards(int bonusCards) {
        this.bonusCards = bonusCards;
    }

    public void setWinnerIds(List<String> winnerIds) { this.winnerIds = winnerIds; }

    public void setFirstTurnStarted(boolean firstTurnStarted) {
        this.firstTurnStarted = firstTurnStarted;
    }

    // ---------- Вспомогательные методы ----------
    /**
     * Переход хода к следующему игроку (по часовой стрелке).
     */
    public void nextPlayer() {
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
    }

    /**
     * Проверяет, есть ли карты в колоде.
     */
    public boolean hasCardsInDeck() {
        return !deck.isEmpty();
    }

    /**
     * Взять верхнюю карту из колоды (если есть).
     */
    public Card drawCard() {
        return deck.poll();
    }

    /**
     * Добавить карту в сброс.
     */
    public void discardCard(Card card) {
        if (card != null) {
            discardPile.add(card);
        }
    }

    /**
     * Добавить карту в общую зону.
     */
    public void addToCommonZone(Card card) {
        if (card != null) {
            commonZone.add(card);
        }
    }
    public Map<ItemType, Integer> getItemPool() {
        return itemPool;
    }
    /**
     * Взять предмет из общего пула.
     * @return true, если предмет был взят (был в наличии)
     */
    public boolean takeItem(ItemType type) {
        Integer count = itemPool.get(type);
        if (count == null || count <= 0) {
            return false;
        }
        itemPool.put(type, count - 1);
        return true;
    }

    /**
     * Вернуть предмет в общий пул.
     */
    public void returnItem(ItemType type) {
        itemPool.put(type, itemPool.getOrDefault(type, 0) + 1);
    }

    /**
     * Возвращает количество доступных предметов указанного типа в общем пуле.
     */
    public int getItemCount(ItemType type) {
        return itemPool.getOrDefault(type, 0);
    }

    /**
     * Определяет имя игрока по токену.
     * @return имя или null, если токен не найден
     */
    public String getPlayerNameByToken(String token) {
        if (token == null) return null;
        return playerTokens.entrySet().stream()
                .filter(e -> e.getValue().equals(token))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }

    /**
     * Онлайн ли это (есть ли токены). Если нет — hot-seat.
     */
    public boolean isOnline() {
        return !playerTokens.isEmpty();
    }

    @Override
    public String toString() {
        return "GameSession{" +
                "id='" + id + '\'' +
                ", players=" + players.size() +
                ", currentPlayer=" + getCurrentPlayer().getName() +
                ", phase=" + phase +
                ", deckSize=" + deck.size() +
                ", discardSize=" + discardPile.size() +
                ", commonZoneSize=" + commonZone.size() +
                ", timeOfDay=" + timeOfDay +
                ", finished=" + finished +
                '}';
    }


}
