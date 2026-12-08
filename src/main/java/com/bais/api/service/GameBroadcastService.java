package com.bais.api.service;

import com.bais.api.dto.GameStateDto;
import com.bais.api.model.GameSession;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Рассылает состояние игры и логи всем игрокам через WebSocket.
 * Каждому — свой DTO (у каждого своя рука).
 * Только для онлайна. Hot-seat (нет токенов) — пропускаем.
 */
@Service
public class GameBroadcastService {

    private final SimpMessagingTemplate messagingTemplate;
    private final GameStateMapper mapper;

    public GameBroadcastService(SimpMessagingTemplate messagingTemplate, GameStateMapper mapper) {
        this.messagingTemplate = messagingTemplate;
        this.mapper = mapper;
    }

    /**
     * Разослать актуальное состояние игры всем игрокам лобби.
     */
    public void broadcast(GameSession session) {
        if (session == null || !session.isOnline()) return;

        for (Map.Entry<String, String> entry : session.getPlayerTokens().entrySet()) {
            String playerName = entry.getKey();
            GameStateDto dto = mapper.toDto(session, playerName);
            messagingTemplate.convertAndSendToUser(
                    playerName,
                    "/queue/game/" + session.getId(),
                    dto
            );
        }
    }

    /**
     * Разослать запись в лог всем игрокам.
     * @param text текст записи (например, "Игрок_1: 📥 взял карту")
     */
    public void sendLog(GameSession session, String text) {
        if (session == null || !session.isOnline()) return;

        for (String playerName : session.getPlayerTokens().keySet()) {
            messagingTemplate.convertAndSendToUser(
                    playerName,
                    "/queue/logs/" + session.getId(),
                    Map.of("text", text)
            );
        }
    }
}