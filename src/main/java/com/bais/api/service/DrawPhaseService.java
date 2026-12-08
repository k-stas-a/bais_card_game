package com.bais.api.service;

import com.bais.api.model.Card;
import com.bais.api.model.GameSession;
import com.bais.api.model.PhaseResult;
import com.bais.api.model.Player;
import com.bais.api.model.*;
import org.springframework.stereotype.Service;

/**
 * Фаза 1 — взятие карты. Полностью автоматическая.
 * НЕ решает, куда идти дальше. Только берёт карту и докладывает DONE.
 */
@Service
public class DrawPhaseService {

    private final RecluseService recluseService;
    private final GameBroadcastService broadcastService;

    public DrawPhaseService(RecluseService recluseService,
                            GameBroadcastService broadcastService) {
        this.recluseService = recluseService;
        this.broadcastService = broadcastService;
    }

    public PhaseResult playDrawPhase(GameSession session) {
        Player player = session.getCurrentPlayer();

        // 1. Конец игры: колода пуста + рука текущего пуста
        if (!session.hasCardsInDeck() && player.getHand().isEmpty()) {
            return PhaseResult.GAME_OVER;
        }

        // 2. Сброс Затворницы
        recluseService.discardReclusesIfNeeded(session);

        // 3. Затворница у текущего → карту не берём
        Card recluse = recluseService.findRecluse(player);
        if (recluse != null) {
            broadcastService.sendLog(session, player.getName() + ": 🧙 " + recluse.name() + " — карту не берёт");
            return PhaseResult.DONE;
        }

        // 4. Колода пуста → карту не берём
        if (!session.hasCardsInDeck()) {
            broadcastService.sendLog(session, player.getName() + ": колода пуста");
            return PhaseResult.DONE;
        }

        // 5. Берём карту
        Card drawn = session.drawCard();
        player.addCardToHand(drawn);
        broadcastService.sendLog(session, player.getName() + ": 📥 взял карту");
        return PhaseResult.DONE;
    }
}