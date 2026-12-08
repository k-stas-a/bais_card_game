package com.bais.api.dto;

/**
 * Краткая информация о лобби — для списка открытых столов.
 */
public class LobbySummaryResponse {

    private final String id;
    private final String hostName;
    private final int currentPlayers;
    private final int maxPlayers;

    public LobbySummaryResponse(String id, String hostName, int currentPlayers, int maxPlayers) {
        this.id = id;
        this.hostName = hostName;
        this.currentPlayers = currentPlayers;
        this.maxPlayers = maxPlayers;
    }

    public String getId() { return id; }
    public String getHostName() { return hostName; }
    public int getCurrentPlayers() { return currentPlayers; }
    public int getMaxPlayers() { return maxPlayers; }
}
