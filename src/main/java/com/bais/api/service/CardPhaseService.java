package com.bais.api.service;

import com.bais.api.dto.PlayCardRequest;
import com.bais.api.dto.TargetsResponse;
import com.bais.api.model.*;
import com.bais.api.service.effects.*;
import com.bais.api.model.*;
import com.bais.api.service.effects.*;
import org.springframework.stereotype.Service;


@Service
public class CardPhaseService {

    private final GameService gameService;
    private final TargetSelectionService targetSelectionService;
    private final PlaceEffectHandler placeHandler;
    private final EventEffectHandler eventHandler;
    private final VillainEffectHandler villainHandler;
    private final ManEffectHandler manHandler;
    private final WomanEffectHandler womanHandler;
    private final GameBroadcastService broadcastService;


    public CardPhaseService(GameService gameService,
                            TargetSelectionService targetSelectionService,
                            PlaceEffectHandler placeHandler,
                            EventEffectHandler eventHandler,
                            VillainEffectHandler villainHandler,
                            ManEffectHandler manHandler,
                            WomanEffectHandler womanHandler,
                            GameBroadcastService broadcastService) {
        this.gameService = gameService;
        this.targetSelectionService = targetSelectionService;
        this.placeHandler = placeHandler;
        this.eventHandler = eventHandler;
        this.villainHandler = villainHandler;
        this.manHandler = manHandler;
        this.womanHandler = womanHandler;
        this.broadcastService = broadcastService;
    }

    /**
     * Фаза 3: розыгрыш карты с руки.
     * Выполняет валидацию целей и делегирует обработку эффекта соответствующему обработчику.
     */
    public PhaseResult playCard(String gameId, PlayCardRequest request) {
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new IllegalArgumentException("Игра не найдена");
        if (session.isFinished()) throw new IllegalStateException("Игра уже закончена");
        if (session.getPhase() != GamePhase.PLAY_CARD) throw new IllegalStateException("Сейчас не фаза розыгрыша карты");

        Player currentPlayer = session.getCurrentPlayer();

        // Проверка обязательной карты (Шут)
        if (session.hasPendingCard()) {
            if (!session.getPendingCardId().equals(request.getCardId())) {
                throw new IllegalArgumentException("Вы обязаны разыграть карту: " + session.getPendingCardId());
            }
        }

        // Поиск карты на руке
        Card card = currentPlayer.getHand().stream()
                .filter(c -> c.id().equals(request.getCardId()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Карта не найдена на руке"));

        // Валидация целей
        if (!card.cardTargets().isEmpty() && request.getTargetIds() == null) {
            throw new IllegalArgumentException("Для этой карты нужно выбрать цели");
        }
        if (card.cardTargets().isEmpty() && request.getTargetIds() != null && !request.getTargetIds().isEmpty()) {
            throw new IllegalArgumentException("Эта карта не требует целей");
        }
        if (request.getTargetIds() != null && !request.getTargetIds().isEmpty()) {
            if (!targetSelectionService.validateCardTargets(session, card, request.getTargetIds())) {
                throw new IllegalArgumentException("Переданные цели недействительны");
            }
        }
        if (request.getChosenItem() != null) {
            if (!targetSelectionService.validateItemTarget(request.getChosenItem(), card)) {
                throw new IllegalArgumentException("Выбранный предмет не разрешён для этой карты");
            }
        }

        // Является ли карта обязательной от Шута?
        boolean isPendingCard = session.hasPendingCard();
        // Очищаем pending, если это была она
        if (isPendingCard) {
            session.setPendingCardId(null);
        }

        // Удаляем карту с руки
        currentPlayer.removeCardFromHand(card);

        // Лог разыгрыша — до обработки эффектов, чтобы переданные
        broadcastService.sendLog(session, currentPlayer.getName() + ": 🎴 разыграл «" + card.name() + "»");
        // Обработка эффекта
        switch (card.type()) {
            case PLACE -> placeHandler.handle(session, currentPlayer, card, request.getChosenItem());
            case EVENT, DAY, NIGHT -> eventHandler.handle(session, currentPlayer, card, request.getChosenItem());
            case VILLAIN -> villainHandler.handle(session, currentPlayer, card, request.getTargetIds());
            case MAN -> manHandler.handle(session, currentPlayer, card, request.getTargetIds(), request.getChosenItem());
            case WOMAN -> womanHandler.handle(session, currentPlayer, card, request.getTargetIds(), request.getChosenItem());
            default -> throw new UnsupportedOperationException("Обработка карты типа " + card.type() + " ещё не реализована");
        }

        // Тратим счётчик (только если это НЕ pending-карта)
        if (!isPendingCard) {
            if (session.getMandatoryCard() > 0) {
                session.setMandatoryCard(session.getMandatoryCard() - 1);
            } else {
                session.setBonusCards(session.getBonusCards() - 1);
            }
        }

        if (session.hasPendingCard()) {
            return PhaseResult.WAIT_PLAYER;
        }
        if (currentPlayer.getHand().isEmpty()) {
            return PhaseResult.TURN_ENDED;
        }
        if (session.getMandatoryCard() == 0 && session.getBonusCards() == 0) {
            return PhaseResult.TURN_ENDED;
        }
        return PhaseResult.WAIT_PLAYER;
    }

    /**
     * Возвращает доступные цели для указанной карты (для клиента).
     */
    public TargetsResponse getAvailableTargets(String gameId, String cardId) {
        GameSession session = gameService.getGame(gameId);
        if (session == null) {
            throw new IllegalArgumentException("Игра не найдена");
        }
        Player current = session.getCurrentPlayer();
        Card card = current.getHand().stream()
                .filter(c -> c.id().equals(cardId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Карта не найдена на руке"));

        return targetSelectionService.getAvailableTargets(session, card);
    }
}