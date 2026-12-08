package com.bais.api.controller;

import com.bais.api.dto.LobbySummaryResponse;
import com.bais.api.dto.LobbyWithTokenResponse;
import com.bais.api.dto.PlayerNameRequest;
import com.bais.api.dto.StartGameResponse;
import com.bais.api.model.Lobby;
import com.bais.api.service.LobbyService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST-контроллер лобби.
 * create/join возвращают личный токен в обёртке.
 * leave/start принимают токен в заголовке X-Player-Token.
 */
@RestController
@RequestMapping("/api/lobby")
public class LobbyController {

    private final LobbyService lobbyService;

    public LobbyController(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    /** Создать лобби. Тело: { "playerName": "Игрок_1" } */
    @PostMapping
    public LobbyWithTokenResponse createLobby(@RequestBody PlayerNameRequest request) {
        return lobbyService.createLobby(request.getPlayerName());
    }

    /** Список открытых лобби. */
    @GetMapping
    public List<LobbySummaryResponse> listOpenLobbies() {
        return lobbyService.listOpenLobbies();
    }

    /** Состояние лобби. */
    @GetMapping("/{lobbyId}")
    public Lobby getLobby(@PathVariable String lobbyId) {
        return lobbyService.getLobby(lobbyId);
    }

    /** Присоединиться. Тело: { "playerName": "Алексей" } */
    @PostMapping("/{lobbyId}/join")
    public LobbyWithTokenResponse joinLobby(@PathVariable String lobbyId,
                                            @RequestBody PlayerNameRequest request) {
        return lobbyService.joinLobby(lobbyId, request.getPlayerName());
    }

    /** Выйти. Токен — в заголовке X-Player-Token. */
    @PostMapping("/{lobbyId}/leave")
    public void leaveLobby(@PathVariable String lobbyId,
                           @RequestHeader(value = "X-Player-Token", required = false) String token) {
        lobbyService.leaveLobby(lobbyId, token);
    }

    /** Старт игры. Только хост. Токен — в заголовке X-Player-Token. */
    @PostMapping("/{lobbyId}/start")
    public StartGameResponse startGame(@PathVariable String lobbyId,
                                       @RequestHeader(value = "X-Player-Token", required = false) String token) {
        String gameId = lobbyService.startGame(lobbyId, token);
        return new StartGameResponse(gameId);
    }
}