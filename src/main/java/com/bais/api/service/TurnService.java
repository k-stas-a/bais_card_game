package com.bais.api.service;

import com.bais.api.dto.AvailableAction;
import com.bais.api.dto.PlayCardRequest;
import com.bais.api.model.GamePhase;
import com.bais.api.model.GameSession;
import com.bais.api.model.PhaseResult;
import com.bais.api.model.Player;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TurnService {

    private final GameService gameService;
    private final DrawPhaseService drawPhaseService;
    private final ItemPhaseService itemPhaseService;
    private final CardPhaseService cardPhaseService;
    private final RecluseService recluseService;
    private final TurnEndService turnEndService;
    private final GameBroadcastService broadcastService;
    private final PlotBService plotBService;

    public TurnService(GameService gameService,
                       DrawPhaseService drawPhaseService,
                       ItemPhaseService itemPhaseService,
                       CardPhaseService cardPhaseService,
                       RecluseService recluseService,
                       TurnEndService turnEndService,
                       GameBroadcastService broadcastService, PlotBService plotBService) {
        this.gameService = gameService;
        this.drawPhaseService = drawPhaseService;
        this.itemPhaseService = itemPhaseService;
        this.cardPhaseService = cardPhaseService;
        this.recluseService = recluseService;
        this.turnEndService = turnEndService;
        this.broadcastService = broadcastService;
        this.plotBService = plotBService;
    }

    // ============================================
    // ПУБЛИЧНОЕ API — зовётся контроллерами
    // ============================================

    /** Старт хода: первый или после смены игрока. */
    public void startTurn(String gameId) {
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new IllegalArgumentException("Игра не найдена");
        runTurn(session);
    }

    /** Фаза 2: игрок применил предмет. */
    public GameSession applyItemAction(String gameId, String effectId, String targetId) {
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new IllegalArgumentException("Игра не найдена");

        itemPhaseService.applyItemAction(gameId, effectId, targetId);
        enterPlayCardPhase(session);
        return session;
    }

    /** Фаза 2: игрок пропустил предмет. */
    public GameSession skipItem(String gameId) {
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new IllegalArgumentException("Игра не найдена");
        if (session.isFinished()) throw new IllegalStateException("Игра уже закончена");
        if (session.getPhase() != GamePhase.PLAY_ITEM) throw new IllegalStateException("Сейчас не фаза разыгрывания предмета");

        itemPhaseService.skipItem(session);
        enterPlayCardPhase(session);
        return session;
    }

    /** Фаза 3: игрок разыграл карту. */
    public GameSession playCard(String gameId, PlayCardRequest request) {
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new IllegalArgumentException("Игра не найдена");

        PhaseResult result = cardPhaseService.playCard(gameId, request);
        switch (result) {
            case TURN_ENDED -> advanceTurn(session);
            case WAIT_PLAYER, DONE -> { /* ждём игрока или продолжаем */ }
        }
        return session;
    }

    /** Ручное завершение хода (кнопка «Завершить ход»). */
    public GameSession endTurn(String gameId) {
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new IllegalArgumentException("Игра не найдена");
        if (session.isFinished()) throw new IllegalStateException("Игра уже закончена");
        if (session.getPhase() != GamePhase.PLAY_CARD) throw new IllegalStateException("Сейчас не фаза розыгрыша карты");

        advanceTurn(session);
        return session;
    }

    /** Игрок сдается и завершает игру. */
    public GameSession surrender(String gameId, String playerName) {
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new IllegalArgumentException("Игра не найдена");
        if (session.isFinished()) return session;

        broadcastService.sendLog(session, playerName + ": 🏳️ сдался и завершил игру");

        // Начисляем очки по картам Б и завершаем игру
        plotBService.finishGame(session);

        return session;
    }

    /** Фаза 2: доступные действия (для отрисовки кнопок). */
    public List<AvailableAction> getAvailableActions(String gameId) {
        return itemPhaseService.getAvailableActions(gameId);
    }

    // ============================================
    // ВНУТРЕННЕЕ — только дирижёр решает, кто следующий
    // ============================================

    /**
     * Полный ход: фаза 1 → фаза 2 → (если пусто) фаза 3 → ждём игрока.
     */
    private void runTurn(GameSession session) {
        // ---- Фаза 1 ----
        session.setPhase(GamePhase.DRAW);
        PhaseResult drawResult = drawPhaseService.playDrawPhase(session);

        if (drawResult == PhaseResult.GAME_OVER) {
            plotBService.finishGame(session);
            return;
        }

        // ---- Фаза 2 ----
        session.setPhase(GamePhase.PLAY_ITEM);
        PhaseResult itemResult = itemPhaseService.checkItemPhase(session);

        if (itemResult == PhaseResult.DONE) {
            enterPlayCardPhase(session);
        }
    }

    /**
     * Переход в фазу 3: технический переход модели + бонус Затворницы.
     * Единственное место, где начисляется бонус.
     */
    private void enterPlayCardPhase(GameSession session) {
        session.setPhase(GamePhase.PLAY_CARD);
        recluseService.applyBonusIfHasRecluse(session);
    }

    /**
     * Завершение хода: уборка → смена игрока → старт нового → проверка конца игры.
     */
    private void advanceTurn(GameSession session) {
        turnEndService.cleanup(session);

        session.nextPlayer();
        Player next = session.getCurrentPlayer();
        broadcastService.sendLog(session, "➡️ Ходит " + next.getName());

        runTurn(session);
    }
}
