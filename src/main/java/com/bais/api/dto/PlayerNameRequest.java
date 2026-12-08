package com.bais.api.dto;

/**
 * Тело запроса для create / join / leave / start.
 * Пока идентификатор игрока — только имя.
 * Токены появятся на Этапе 2.
 */
public class PlayerNameRequest {
    private String playerName;

    public String getPlayerName() { return playerName; }
    public void setPlayerName(String playerName) { this.playerName = playerName; }
}
