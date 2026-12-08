package com.bais.api.dto;

/**
 * Ответ на старт лобби — отдаём id созданной игры.
 */
public class StartGameResponse {

    private final String gameId;

    public StartGameResponse(String gameId) {
        this.gameId = gameId;
    }

    public String getGameId() { return gameId; }
}
