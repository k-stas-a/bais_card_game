package com.bais.api.service;

import com.bais.api.model.Card;
import com.bais.api.model.GameSession;
import com.bais.api.model.Player;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.List;

/**
 * Сервис управления Затворницей.
 * Единственное место, где Затворница сбрасывается.
 */
@Service
public class RecluseService {

    private static final String RECLUSE_TEMPLATE_ID = "woman_recluse";

    /**
     * Сброс Затворницы.
     * - Колода пуста → у ВСЕХ игроков.
     * - Иначе, если рука текущего пуста → только у текущего.
     */
    public void discardReclusesIfNeeded(GameSession session) {
        if (!session.hasCardsInDeck()) {
            for (Player p : session.getPlayers()) {
                discardRecluseFrom(p, session);
            }
            return;
        }
        Player current = session.getCurrentPlayer();
        if (current.getHand().isEmpty()) {
            discardRecluseFrom(current, session);
        }
    }

    /**
     * Сбрасывает Затворницу у конкретного игрока, если она есть.
     */
    private void discardRecluseFrom(Player player, GameSession session) {
        List<Card> front = player.getCardsInFront();
        Iterator<Card> iterator = front.iterator();
        while (iterator.hasNext()) {
            Card card = iterator.next();
            if (card.id().startsWith(RECLUSE_TEMPLATE_ID) && card.isPermanent()) {
                iterator.remove();
                session.discardCard(card);
            }
        }
    }

    /**
     * Правило Затворницы: +1 бонусная карта за каждую Затворницу в личной зоне.
     */
    public void applyBonusIfHasRecluse(GameSession session) {
        int count = countRecluses(session.getCurrentPlayer());
        if (count > 0) {
            session.setBonusCards(session.getBonusCards() + count);
        }
    }

    /**
     * Считает количество Затворниц в личной зоне игрока.
     */
    public int countRecluses(Player player) {
        return (int) player.getCardsInFront().stream()
                .filter(c -> c.id().startsWith(RECLUSE_TEMPLATE_ID) && c.isPermanent())
                .count();
    }
    /**
     * Возвращает первую Затворницу в личной зоне игрока (или null).
     */
    public Card findRecluse(Player player) {
        return player.getCardsInFront().stream()
                .filter(c -> c.id().startsWith(RECLUSE_TEMPLATE_ID) && c.isPermanent())
                .findFirst()
                .orElse(null);
    }

    /**
     * Проверяет, есть ли у игрока Затворница в личной зоне.
     * Используется в автоматизации фаз (не брать карту, дать бонус).
     */
    public boolean hasRecluse(Player player) {
        return findRecluse(player) != null;
    }
}
