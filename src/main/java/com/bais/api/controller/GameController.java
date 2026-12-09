package com.bais.api.controller;

import com.bais.api.dto.*;
import com.bais.api.service.*;
import com.bais.api.dto.*;
import com.bais.api.model.GameSession;
import com.bais.api.service.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/game")
public class GameController {

    private final GameService gameService;
    private final TurnService turnService;
    private final CardPhaseService cardPhaseService;
    private final GameStateMapper mapper;
    private final GameBroadcastService broadcastService;

    public GameController(GameService gameService,
                          TurnService turnService,
                          CardPhaseService cardPhaseService,
                          GameStateMapper mapper, GameBroadcastService broadcastService) {
        this.gameService = gameService;
        this.turnService = turnService;
        this.cardPhaseService = cardPhaseService;
        this.mapper = mapper;
        this.broadcastService = broadcastService;
    }

    /** Вспомогательно: имя игрока по токену. null — если токена нет (hot-seat). */
    private String resolveViewerName(GameSession session, String token) {
        if (token == null || token.isBlank()) return null;
        return session.getPlayerNameByToken(token);
    }

    @PostMapping
    public GameStateDto createGame(@RequestBody List<String> playerNames) {
        GameSession session = gameService.createGame(playerNames);
        session.setFirstTurnStarted(true);   // hot-seat стартует сразу
        turnService.startTurn(session.getId());
        return mapper.toDto(session, null);
    }

    @GetMapping("/{gameId}")
    public GameStateDto getGame(@PathVariable String gameId,
                                @RequestHeader(value = "X-Player-Token", required = false) String token) {
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new RuntimeException("Игра с ID " + gameId + " не найдена");
        return mapper.toDto(session, resolveViewerName(session, token));
    }

    @GetMapping
    public List<String> getAllGameIds() {
        return List.copyOf(gameService.getAllGameIds());
    }


    @GetMapping("/{gameId}/actions")
    public List<AvailableAction> getAvailableActions(@PathVariable String gameId) {
        return turnService.getAvailableActions(gameId);
    }

    @PostMapping("/{gameId}/apply-item")
    public GameStateDto applyItemAction(@PathVariable String gameId,
                                        @RequestBody ApplyItemRequest request,
                                        @RequestHeader(value = "X-Player-Token", required = false) String token) {
        GameSession session = turnService.applyItemAction(gameId, request.getEffectId(), request.getTargetId());
        broadcastService.broadcast(session);
        return mapper.toDto(session, resolveViewerName(session, token));
    }

    @PostMapping("/{gameId}/play-card")
    public GameStateDto playCard(@PathVariable String gameId,
                                 @RequestBody PlayCardRequest request,
                                 @RequestHeader(value = "X-Player-Token", required = false) String token) {
        GameSession session = turnService.playCard(gameId, request);
        broadcastService.broadcast(session);
        return mapper.toDto(session, resolveViewerName(session, token));
    }

    @GetMapping("/{gameId}/card-targets/{cardId}")
    public TargetsResponse getCardTargets(@PathVariable String gameId,
                                          @PathVariable String cardId) {
        return cardPhaseService.getAvailableTargets(gameId, cardId);
    }

    @PostMapping("/{gameId}/skip-item")
    public GameStateDto skipItem(@PathVariable String gameId,
                                 @RequestHeader(value = "X-Player-Token", required = false) String token) {
        GameSession session = turnService.skipItem(gameId);
        broadcastService.broadcast(session);
        return mapper.toDto(session, resolveViewerName(session, token));
    }

    @PostMapping("/{gameId}/end-turn")
    public GameStateDto endTurn(@PathVariable String gameId,
                                @RequestHeader(value = "X-Player-Token", required = false) String token) {
        GameSession session = turnService.endTurn(gameId);
        broadcastService.broadcast(session);
        return mapper.toDto(session, resolveViewerName(session, token));
    }

    @PostMapping("/{gameId}/surrender")
    public GameStateDto surrender(@PathVariable String gameId,
                                  @RequestHeader(value = "X-Player-Token", required = false) String token) {
        GameSession session = gameService.getGame(gameId);
        if (session != null) {
            String viewerName = resolveViewerName(session, token);
            session = turnService.surrender(gameId, viewerName != null ? viewerName : "Игрок");
            broadcastService.broadcast(session);
        }
        return mapper.toDto(session, resolveViewerName(session, token));
    }

}
