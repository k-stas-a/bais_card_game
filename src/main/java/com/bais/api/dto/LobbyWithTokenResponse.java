package com.bais.api.dto;

import com.bais.api.model.Lobby;

/**
 * Обёртка ответа на create/join: лобби + личный токен игрока.
 * Токен отдаётся только тому, кто его запросил — чужие токены не утекают.
 */
public record LobbyWithTokenResponse(Lobby lobby, String token) {}
