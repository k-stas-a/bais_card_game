package com.bais.api.service;

import com.bais.api.dto.LobbySummaryResponse;
import com.bais.api.dto.LobbyWithTokenResponse;
import com.bais.api.exception.InvalidTokenException;
import com.bais.api.model.GameSession;
import com.bais.api.model.Lobby;
import com.bais.api.model.LobbyStatus;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Сервис лобби. Хранит лобби и имена в памяти.
 * Токены живут внутри Lobby (name → token).
 * Имя — то, что видит игрок. Токен — доказательство, что это он.
 */
@Service
public class LobbyService {

    private static final int MAX_PLAYERS = 4;
    private static final int MIN_PLAYERS_TO_START = 2;

    private final Map<String, Lobby> lobbies = new HashMap<>();
    private final Set<String> usedNames = new HashSet<>();   // глобально по всем лобби

    private final GameService gameService;
    private final GameBroadcastService broadcastService;

    public LobbyService(GameService gameService, GameBroadcastService broadcastService, TurnService turnService) {
        this.gameService = gameService;
        this.broadcastService = broadcastService;
    }

    // ============================================
    // Создание / присоединение (выдают токен)
    // ============================================

    public synchronized LobbyWithTokenResponse createLobby(String playerName) {
        validateName(playerName);
        cleanupFinishedGames();
        if (usedNames.contains(playerName)) {
            throw new IllegalArgumentException("Имя уже занято: " + playerName);
        }
        String id = UUID.randomUUID().toString();
        Lobby lobby = new Lobby(id, playerName, MAX_PLAYERS);
        String token = UUID.randomUUID().toString();
        lobby.addToken(playerName, token);

        lobbies.put(id, lobby);
        usedNames.add(playerName);
        return new LobbyWithTokenResponse(lobby, token);
    }

    public synchronized LobbyWithTokenResponse joinLobby(String lobbyId, String playerName) {
        validateName(playerName);
        cleanupFinishedGames();
        Lobby lobby = getLobby(lobbyId);

        if (lobby.getStatus() != LobbyStatus.WAITING) {
            throw new IllegalStateException("Игра уже началась — присоединиться нельзя");
        }
        if (lobby.isFull()) {
            throw new IllegalStateException("В лобби нет свободных мест");
        }
        if (lobby.getPlayers().contains(playerName)) {
            // Если игрок уже в лобби, просто возвращаем ему его токен
            String existingToken = lobby.getPlayerTokens().get(playerName);
            if (existingToken != null) {
                return new LobbyWithTokenResponse(lobby, existingToken);
            }
        }
        if (usedNames.contains(playerName)) {
            throw new IllegalArgumentException("Имя уже занято: " + playerName);
        }

        String token = UUID.randomUUID().toString();
        lobby.addPlayer(playerName);
        lobby.addToken(playerName, token);
        usedNames.add(playerName);
        return new LobbyWithTokenResponse(lobby, token);
    }

    // ============================================
    // Просмотр
    // ============================================

    public synchronized List<LobbySummaryResponse> listOpenLobbies() {
        return lobbies.values().stream()
                .filter(l -> l.getStatus() == LobbyStatus.WAITING)
                .map(l -> new LobbySummaryResponse(
                        l.getId(),
                        l.getHostName(),
                        l.getPlayers().size(),
                        l.getMaxPlayers()))
                .collect(Collectors.toList());
    }

    public synchronized Lobby getLobby(String lobbyId) {
        Lobby lobby = lobbies.get(lobbyId);
        if (lobby == null) {
            throw new IllegalArgumentException("Лобби не найдено: " + lobbyId);
        }
        return lobby;
    }

    // ============================================
    // Выход / старт (принимают токен)
    // ============================================

    public synchronized void leaveLobby(String lobbyId, String token) {
        if (token == null || token.isBlank()) {
            throw new InvalidTokenException("Токен не передан");
        }
        Lobby lobby = getLobby(lobbyId);

        String playerName = resolveNameByToken(lobby, token);

        if (!lobby.getPlayers().contains(playerName)) {
            throw new IllegalArgumentException("Игрок не в этом лобби");
        }

        if (lobby.isHost(playerName)) {
            // Хост ушёл — закрываем лобби, освобождаем все имена
            for (String name : lobby.getPlayers()) {
                usedNames.remove(name);
            }
            lobbies.remove(lobbyId);
            return;
        }

        lobby.removePlayer(playerName);
        lobby.removeToken(playerName);
        usedNames.remove(playerName);
    }

    public synchronized String startGame(String lobbyId, String token) {
        if (token == null || token.isBlank()) {
            throw new InvalidTokenException("Токен не передан");
        }
        Lobby lobby = getLobby(lobbyId);
        String playerName = resolveNameByToken(lobby, token);

        if (!lobby.isHost(playerName)) throw new IllegalStateException("Только хост может начать игру");
        if (lobby.getStatus() != LobbyStatus.WAITING) throw new IllegalStateException("Игра уже началась");
        if (lobby.getPlayers().size() < MIN_PLAYERS_TO_START)
            throw new IllegalStateException("Нужно минимум " + MIN_PLAYERS_TO_START + " игрока");

        GameSession session = gameService.createGame(lobby.getPlayers());
        session.getPlayerTokens().putAll(lobby.getPlayerTokens());

        lobby.setStatus(LobbyStatus.STARTED);
        lobby.setGameId(session.getId());

        broadcastService.broadcast(session);   // шлём начальное состояние (фаза DRAW, руки розданы)
        return session.getId();
    }
    // ============================================
    // Вспомогательное
    // ============================================

    private String resolveNameByToken(Lobby lobby, String token) {
        return lobby.getPlayerTokens().entrySet().stream()
                .filter(e -> e.getValue().equals(token))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new InvalidTokenException("Неверный токен"));
    }

    /**
     * Очищает лобби, игры которых уже закончились, и освобождает имена игроков.
     */
    private synchronized void cleanupFinishedGames() {
        java.util.Iterator<java.util.Map.Entry<String, Lobby>> iterator = lobbies.entrySet().iterator();
        while (iterator.hasNext()) {
            java.util.Map.Entry<String, Lobby> entry = iterator.next();
            Lobby lobby = entry.getValue();

            if (lobby.getStatus() == LobbyStatus.STARTED && lobby.getGameId() != null) {
                com.bais.api.model.GameSession game = gameService.getGame(lobby.getGameId());
                // Если игра закончилась или пропала (например, при рестарте сервера)
                if (game == null || game.isFinished()) {
                    for (String name : lobby.getPlayers()) {
                        usedNames.remove(name);
                    }
                    iterator.remove(); // Удаляем лобби из памяти
                }
            }
        }
    }

    private void validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя не может быть пустым");
        }
        if (name.length() > 30) {
            throw new IllegalArgumentException("Имя слишком длинное (макс. 30 символов)");
        }
    }
}
