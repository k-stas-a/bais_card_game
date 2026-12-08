package com.bais.api.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Лобби — комната ожидания перед игрой.
 * Хранит игроков (пока только по именам — токены будут на Этапе 2).
 */
public class Lobby {

    private final String id;
    private final String hostName;         // имя создателя — только он может стартовать
    private final List<String> players;    // имена игроков (первый — хост)
    private final int maxPlayers;
    private LobbyStatus status;
    private String gameId;                 // null, пока не стартовали
    private final Map<String, String> playerTokens = new HashMap<>();
    // TODO: настройки — pointsVisible (сейчас всегда true), приватные столы, макс. игроков из UI

    public Lobby(String id, String hostName, int maxPlayers) {
        this.id = id;
        this.hostName = hostName;
        this.players = new ArrayList<>();
        this.players.add(hostName);
        this.maxPlayers = maxPlayers;
        this.status = LobbyStatus.WAITING;
        this.gameId = null;
    }

    // ---------- Геттеры ----------
    public String getId() { return id; }
    public String getHostName() { return hostName; }
    public List<String> getPlayers() { return players; }
    public int getMaxPlayers() { return maxPlayers; }
    public LobbyStatus getStatus() { return status; }
    public String getGameId() { return gameId; }

    // ---------- Сеттеры / изменения ----------
    public void setStatus(LobbyStatus status) { this.status = status; }
    public void setGameId(String gameId) { this.gameId = gameId; }

    public void addPlayer(String name) { players.add(name); }
    public void removePlayer(String name) { players.remove(name); }

    public boolean isFull() { return players.size() >= maxPlayers; }
    public boolean isHost(String name) { return hostName.equals(name); }

    /**
     * Токены игроков (name → token). Не попадают в JSON — только для сервера.
     */
    @JsonIgnore
    public Map<String, String> getPlayerTokens() {
        return playerTokens;
    }

    public void addToken(String name, String token) {
        playerTokens.put(name, token);
    }

    public void removeToken(String name) {
        playerTokens.remove(name);
    }
}