package com.bais.api.service;

import com.bais.api.model.*;
import com.bais.api.model.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TurnEndService {

    private final GameBroadcastService broadcastService;

    public TurnEndService(GameBroadcastService broadcastService) {
        this.broadcastService = broadcastService;
    }

    /**
     * Уборка хода: сброс счётчиков + постоянные эффекты.
     * НЕ передаёт ход, НЕ стартует новый. Это делает дирижёр.
     */
    public PhaseResult cleanup(GameSession session) {
        session.setMandatoryCard(1);
        session.setBonusCards(0);
        Player current = session.getCurrentPlayer();
        applyPermanentEffects(session, current);
        return PhaseResult.DONE;
    }

    private void applyPermanentEffects(GameSession session, Player player) {
        // --- Сумрачный покровитель (лиходей): +2 ПО за каждую копию ночью ---
        List<Card> twilightPatrons = player.getCardsInFront().stream()
                .filter(c -> c.id().startsWith("villain_twilight_patron") && c.isPermanent())
                .toList();
        if (!twilightPatrons.isEmpty() && session.getTimeOfDay() == TimeOfDay.NIGHT) {
            int points = twilightPatrons.size() * 2;
            player.addVictoryPoints(points);
            String name = twilightPatrons.get(0).name();
            broadcastService.sendLog(session,
                    player.getName() + ": 🌙 " + name + " приносит " + points + " ПО (ночь)");
        }

        // --- Дневной покровитель (путник): +2 ПО за каждую копию днём ---
        List<Card> dayPatrons = player.getCardsInFront().stream()
                .filter(c -> c.id().startsWith("man_day_patron") && c.isPermanent())
                .toList();
        if (!dayPatrons.isEmpty() && session.getTimeOfDay() == TimeOfDay.DAY) {
            int points = dayPatrons.size() * 2;
            player.addVictoryPoints(points);
            String name = dayPatrons.get(0).name();
            broadcastService.sendLog(session,
                    player.getName() + ": ☀️ " + name + " приносит " + points + " ПО (день)");
        }
    }
}
