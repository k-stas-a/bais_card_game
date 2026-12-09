package com.bais.api.controller;

import com.bais.api.dto.ApplyItemRequest;
import com.bais.api.dto.PlayCardRequest;
import com.bais.api.model.GameSession;
import com.bais.api.model.Player;
import com.bais.api.service.GameBroadcastService;
import com.bais.api.service.GameService;
import com.bais.api.service.TurnService;
import com.bais.api.service.*;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.Map;

@Controller
public class GameSocketController {

    private final GameService gameService;
    private final TurnService turnService;
    private final GameBroadcastService broadcastService;

    public GameSocketController(GameService gameService,
                                TurnService turnService,
                                GameBroadcastService broadcastService) {
        this.gameService = gameService;
        this.turnService = turnService;
        this.broadcastService = broadcastService;
    }

    @MessageMapping("/game/{gameId}/start-first-turn")
    public void startFirstTurn(@DestinationVariable String gameId, Principal principal) {
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new IllegalArgumentException("Игра не найдена");
        if (principal == null) throw new IllegalStateException("Не авторизован");

        Player host = session.getPlayers().isEmpty() ? null : session.getPlayers().get(0);
        if (host == null || !host.getName().equals(principal.getName())) {
            throw new IllegalStateException("Только хост может начать игру");
        }
        if (session.isFirstTurnStarted()) {
            throw new IllegalStateException("Игра уже началась");
        }

        session.setFirstTurnStarted(true);
        turnService.startTurn(gameId);
        broadcastService.broadcast(session);
    }

    @MessageMapping("/game/{gameId}/skip-item")
    public void skipItem(@DestinationVariable String gameId, Principal principal) {
        getSessionAndCheckTurn(gameId, principal);
        GameSession session = turnService.skipItem(gameId);
        broadcastService.broadcast(session);
    }

    @MessageMapping("/game/{gameId}/apply-item")
    public void applyItem(@DestinationVariable String gameId,
                          @Payload ApplyItemRequest request,
                          Principal principal) {
        getSessionAndCheckTurn(gameId, principal);
        GameSession session = turnService.applyItemAction(
                gameId, request.getEffectId(), request.getTargetId());
        broadcastService.broadcast(session);
    }

    @MessageMapping("/game/{gameId}/play-card")
    public void playCard(@DestinationVariable String gameId,
                         @Payload PlayCardRequest request,
                         Principal principal) {
        getSessionAndCheckTurn(gameId, principal);
        GameSession session = turnService.playCard(gameId, request);
        broadcastService.broadcast(session);
    }

    @MessageMapping("/game/{gameId}/end-turn")
    public void endTurn(@DestinationVariable String gameId, Principal principal) {
        getSessionAndCheckTurn(gameId, principal);
        GameSession session = turnService.endTurn(gameId);
        broadcastService.broadcast(session);
    }

    @MessageExceptionHandler
    @SendToUser("/queue/errors")
    public Map<String, String> handleException(Exception e) {
        String msg = e.getMessage() != null ? e.getMessage() : "Ошибка";
        System.err.println("❌ WS-действие: " + msg);
        return Map.of("message", msg);
    }

    @MessageMapping("/game/{gameId}/surrender")
    public void surrender(@DestinationVariable String gameId, Principal principal) {
        // Здесь не проверяем чей ход, сдаться можно всегда
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new IllegalArgumentException("Игра не найдена");
        if (session.isFinished()) throw new IllegalStateException("Игра уже закончена");

        session = turnService.surrender(gameId, principal.getName());
        broadcastService.broadcast(session);
    }

    private GameSession getSessionAndCheckTurn(String gameId, Principal principal) {
        if (principal == null) throw new IllegalStateException("Игрок не авторизован в WebSocket");
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new IllegalArgumentException("Игра не найдена: " + gameId);
        if (session.isFinished()) throw new IllegalStateException("Игра уже закончена");
        if (!session.isFirstTurnStarted()) throw new IllegalStateException("Игра ещё не начата");
        Player current = session.getCurrentPlayer();
        if (current == null || !current.getName().equals(principal.getName())) {
            throw new IllegalStateException("Сейчас не ваш ход");
        }
        return session;
    }

}
