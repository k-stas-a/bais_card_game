package com.bais.api.service;

import com.bais.api.dto.GameStateDto;
import com.bais.api.dto.PlayerDto;
import com.bais.api.model.Card;
import com.bais.api.model.GameSession;
import com.bais.api.model.Player;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Превращает внутреннюю модель GameSession в GameStateDto.
 * Для онлайна скрывает чужие руки. Для hot-seat (нет токенов) — отдаёт всё.
 */
@Service
public class GameStateMapper {

    /**
     * @param session текущая игровая сессия
     * @param viewerName  имя игрока, для которого формируется DTO (может быть null — hot-seat)
     */
    public GameStateDto toDto(GameSession session, String viewerName) {
        boolean hideOthers = session.isOnline() && viewerName != null;

        List<PlayerDto> playerDtos = new ArrayList<>();
        for (Player p : session.getPlayers()) {
            boolean viewer = p.getName().equals(viewerName);

            // В hot-seat (hideOthers=false) показываем все руки.
            // В онлайне — только свою, чужая как количество.
            List<Card> hand;
            int handSize;
            if (!hideOthers || viewer) {
                hand = p.getHand();
                handSize = p.getHand().size();
            } else {
                hand = List.of();
                handSize = p.getHand().size();
            }

            playerDtos.add(new PlayerDto(
                    p.getName(),
                    p.getVictoryPoints(),
                    p.getItems(),
                    p.getCardsInFront(),
                    hand,
                    handSize,
                    viewer
            ));
        }

        Player current = session.getCurrentPlayer();
        String currentName = current != null ? current.getName() : null;

        return new GameStateDto(
                session.getId(),
                playerDtos,
                session.getCurrentPlayerIndex(),
                currentName,
                session.getPhase(),
                session.getDeck().size(),
                session.getDiscardPile(),
                session.getCommonZone(),
                session.getPlotA(),
                session.getPlotB(),
                session.getTimeOfDay(),
                session.isFinished(),
                session.getItemPool(),
                session.getPendingCardId(),
                session.getMandatoryCard(),
                session.getBonusCards(),
                session.getWinnerIds(),
                viewerName,
                session.isFirstTurnStarted()
        );
    }
}
