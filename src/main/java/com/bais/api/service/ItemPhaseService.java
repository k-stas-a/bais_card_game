package com.bais.api.service;

import com.bais.api.dto.AvailableAction;
import com.bais.api.model.*;
import com.bais.api.model.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class ItemPhaseService {

    private final GameService gameService;
    private final FieldService fieldService;
    private final GameBroadcastService broadcastService;

    public ItemPhaseService(GameService gameService, FieldService fieldService, GameBroadcastService broadcastService) {
        this.gameService = gameService;
        this.fieldService = fieldService;
        this.broadcastService = broadcastService;
    }

    public List<AvailableAction> getAvailableActions(String gameId) {
        GameSession session = gameService.getGame(gameId);
        if (session == null || session.isFinished() || session.getPhase() != GamePhase.PLAY_ITEM) {
            return List.of();
        }
        return buildActions(session);
    }

    /**
     * Строит список доступных действий для сессии БЕЗ проверки фазы.
     * Вызывается из TurnEndService для решения «есть ли фаза 2».
     */
    public List<AvailableAction> buildActions(GameSession session) {
        if (session == null || session.isFinished()) return List.of();

        Player currentPlayer = session.getCurrentPlayer();
        PlotCardA plotA = session.getPlotA();
        List<AvailableAction> actions = new ArrayList<>();

        for (EffectCardA effect : plotA.effects()) {
            // 1. Проверка предметов
            boolean hasAllItems = true;
            for (ItemType item : effect.requiredItems()) {
                if (!currentPlayer.hasItem(item)) {
                    hasAllItems = false;
                    break;
                }
            }
            if (!hasAllItems) continue;

            // 2. Условие входа для A2_effect_3: у игрока должен быть СВОЙ лиходей перед ним.
            //    Это НЕ цель, поэтому targetId у действия будет null.
            if (effect.id().equals("A2_effect_3")) {
                boolean hasOwnVillain = currentPlayer.getCardsInFront().stream()
                        .anyMatch(c -> c.type() == CardType.VILLAIN);
                if (!hasOwnVillain) continue;
            }

            // 3. Эффект без цели (в т.ч. A2_effect_3 после правки JSON)
            if (effect.targetType() == null) {
                String desc = effect.description();
                List<ItemType> consumes = effect.requiredItems();
                String rewardDesc = buildRewardDescription(effect.reward());
                actions.add(new AvailableAction(
                        effect.id(), null, desc, consumes, null, null, rewardDesc
                ));
                continue;
            }

            // 4. Эффект с целью (A1_effect_2, A2_effect_2 и т.д.)
            List<Card> targets = findTargets(session, effect.targetType());
            if (targets.isEmpty()) continue;

            for (Card target : targets) {
                String location = getCardLocation(session, target);
                String desc = effect.description() + " (" + location + ")";
                List<ItemType> consumes = effect.requiredItems();
                String rewardDesc = buildRewardDescription(effect.reward());
                actions.add(new AvailableAction(
                        effect.id(), target.id(), desc, consumes, target, location, rewardDesc
                ));
            }
        }
        return actions;
    }
    /**
     * Пропуск фазы 2: игрок не разыгрывает предмет, переходит в фазу 3.
     * Логирует действие сам.
     */
    public PhaseResult skipItem(GameSession session) {
        Player current = session.getCurrentPlayer();
        broadcastService.sendLog(session, current.getName() + ": ⏩ пропустил предмет");
        return PhaseResult.DONE;
    }

    public PhaseResult applyItemAction(String gameId, String effectId, String targetId) {
        GameSession session = gameService.getGame(gameId);
        if (session == null) throw new IllegalArgumentException("Игра не найдена");
        if (session.isFinished()) throw new IllegalStateException("Игра уже закончена");
        if (session.getPhase() != GamePhase.PLAY_ITEM) throw new IllegalStateException("Сейчас не фаза разыгрывания предмета");

        Player currentPlayer = session.getCurrentPlayer();
        PlotCardA plotA = session.getPlotA();

        // 1. Находим эффект по effectId
        EffectCardA effect = plotA.effects().stream()
                .filter(e -> e.id().equals(effectId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Неизвестный эффект: " + effectId));

        // 2. Проверяем наличие всех предметов до сброса
        for (ItemType item : effect.requiredItems()) {
            if (!currentPlayer.hasItem(item)) {
                throw new IllegalStateException("У игрока нет предмета: " + item);
            }
        }

        // 3. Сбрасываем предметы
        for (ItemType item : effect.requiredItems()) {
            if (!currentPlayer.removeItem(item)) {
                throw new IllegalStateException("Не удалось сбросить предмет: " + item);
            }
            session.returnItem(item);
        }

        // 4. Если есть цель — удаляем её с поля
        if (targetId != null && !targetId.isEmpty()) {
            Card target = fieldService.findCardById(session, targetId);
            if (target == null) {
                throw new IllegalArgumentException("Цель не найдена: " + targetId);
            }
            fieldService.removeCardFromField(session, target);
        }

        // 5. Применяем награду
        applyReward(session, currentPlayer, effect.reward());

        // Лог
        broadcastService.sendLog(session, currentPlayer.getName() + ": ⚡ применил эффект предмета");
        return PhaseResult.DONE;
    }

    // ---------- Вспомогательные методы ----------

    // Новый метод — дирижёр зовёт после фазы 1.

    /**
     * Проверка фазы 2: есть ли что разыгрывать.
     * @return WAIT_PLAYER — есть действия, ждём игрока.
     *         DONE — действий нет, фаза отработала впустую.
     */
    public PhaseResult checkItemPhase(GameSession session) {
        List<AvailableAction> actions = buildActions(session);
        return actions.isEmpty() ? PhaseResult.DONE : PhaseResult.WAIT_PLAYER;
    }

    private List<Card> findTargets(GameSession session, CardType targetType) {
        // Ищем цели по типу во всех зонах
        List<Card> result = new ArrayList<>();
        // Общая зона
        for (Card c : session.getCommonZone()) {
            if (c.type() == targetType) result.add(c);
        }
        // Личные зоны всех игроков
        for (Player p : session.getPlayers()) {
            for (Card c : p.getCardsInFront()) {
                if (c.type() == targetType) result.add(c);
            }
        }
        return result;
    }

    private String getCardLocation(GameSession session, Card card) {
        if (session.getCommonZone().contains(card)) return "общая зона";
        for (Player p : session.getPlayers()) {
            if (p.getCardsInFront().contains(card)) {
                return "зона игрока " + p.getName();
            }
        }
        return "неизвестно";
    }

    private String buildRewardDescription(Reward reward) {
        StringBuilder sb = new StringBuilder();
        if (reward.points() > 0) sb.append(reward.points()).append(" ПО, ");
        if (reward.cards() > 0) sb.append(reward.cards()).append(" карт, ");
        if (reward.coin() > 0) sb.append(reward.coin()).append(" монет, ");
        if (reward.takeDiscardTop()) sb.append("+ верхняя карта сброса, ");
        if (reward.extraCardThisTurn()) sb.append("+ доп. карта в этом ходу, ");
        if (reward.stealPoints() > 0) sb.append("кража ").append(reward.stealPoints()).append(" ПО у других, ");
        if (sb.isEmpty()) return "без награды";
        return sb.substring(0, sb.length() - 2);
    }

    private void applyReward(GameSession session, Player player, Reward reward) {
        if (reward == null) return;

        // 1. Очки
        if (reward.points() > 0) {
            player.addVictoryPoints(reward.points());
        }

        // 2. Карты из колоды
        if (reward.cards() > 0) {
            for (int i = 0; i < reward.cards(); i++) {
                if (session.hasCardsInDeck()) {
                    player.addCardToHand(session.drawCard());
                }
            }
        }

        // 3. Монеты из пула
        if (reward.coin() > 0) {
            for (int i = 0; i < reward.coin(); i++) {
                if (session.takeItem(ItemType.COIN)) {
                    player.addItem(ItemType.COIN);
                }
            }
        }

        // 4. Взять верхнюю карту из сброса
        if (reward.takeDiscardTop()) {
            if (!session.getDiscardPile().isEmpty()) {
                Card top = session.getDiscardPile().remove(session.getDiscardPile().size() - 1);
                player.addCardToHand(top);
            }
        }

        // 5. Дополнительная карта в этом ходу (флаг)
        if (reward.extraCardThisTurn()) {
            session.setBonusCards(session.getBonusCards() + 1);  // даём право на одну дополнительную карту
        }

        // 6. Кража очков у других игроков (A2_effect_3)
        if (reward.stealPoints() > 0) {
            Random random = new Random();
            for (Player p : session.getPlayers()) {
                if (p == player) continue;

                // Если у игрока есть ПО — теряет 1 ПО, текущий получает
                if (p.getVictoryPoints() > 0) {
                    p.addVictoryPoints(-1);
                    player.addVictoryPoints(1);
                } else {
                    // Если ПО = 0 — случайная карта с руки уходит в сброс
                    if (!p.getHand().isEmpty()) {
                        int idx = random.nextInt(p.getHand().size());
                        Card toDiscard = p.getHand().remove(idx);
                        session.discardCard(toDiscard);
                    }
                }
            }
        }
    }
}
