package com.bais.api.service;

import com.bais.api.model.*;
import com.bais.api.model.*;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PlotBService {

    /**
     * Точка входа. Применяет эффекты карты Б в конце игры.
     */
    public void applyPlotB(GameSession session) {
        PlotCardB plotB = session.getPlotB();
        if (plotB == null) return;

        switch (plotB.id()) {
            case "B1" -> applyIronArmy(session);
            case "B2" -> applyDragonTreasure(session);
            case "B3" -> applyKingsForge(session);
            default -> throw new UnsupportedOperationException("Неизвестная карта Б: " + plotB.id());
        }
    }

    // ============================================
    // B1. Цель: Господства
    // ============================================
    private void applyIronArmy(GameSession session) {
        // Эффект 1: пары меч + (Лиходей или Путник)
        for (Player p : session.getPlayers()) {
            int swords = p.getItems().getOrDefault(ItemType.SWORD, 0);

            int villainsAndMen = (int) p.getCardsInFront().stream()
                    .filter(c -> c.type() == CardType.VILLAIN || c.type() == CardType.MAN)
                    .count();
            int pairs = Math.min(swords, villainsAndMen);
            p.addVictoryPoints(pairs * 3);
        }

        // Эффект 2: призовые места по сумме монет + карт на руке
        List<Player> sorted = new ArrayList<>(session.getPlayers());
        sorted.sort((a, b) -> Integer.compare(scoreForB1(b), scoreForB1(a)));

        int[] pointsByPlace = {10, 5, 2, 0};
        int lastPlace = 0;
        int lastScore = Integer.MIN_VALUE;

        for (int i = 0; i < sorted.size(); i++) {
            Player p = sorted.get(i);
            int score = scoreForB1(p);

            int place;
            if (score == lastScore) {
                place = lastPlace;
            } else {
                place = i + 1;
            }
            lastPlace = place;
            lastScore = score;

            int points = (place <= 4) ? pointsByPlace[place - 1] : 0;
            p.addVictoryPoints(points);
        }
    }

    private int scoreForB1(Player p) {
        int coins = p.getItems().getOrDefault(ItemType.COIN, 0);
        return coins + p.getHand().size();
    }

    // ============================================
    // B2. Цель: Роскоши
    // ============================================
    private void applyDragonTreasure(GameSession session) {
        for (Player p : session.getPlayers()) {
            int coins = p.getItems().getOrDefault(ItemType.COIN, 0);
            int wands = p.getItems().getOrDefault(ItemType.WAND, 0);

            int sets = Math.min(coins / 3, wands);
            p.addVictoryPoints(sets * 12);
        }
    }

    // ============================================
    // B3. Цель: Богатства
    // ============================================
    private void applyKingsForge(GameSession session) {
        for (Player p : session.getPlayers()) {
            int swords = p.getItems().getOrDefault(ItemType.SWORD, 0);
            int armors = p.getItems().getOrDefault(ItemType.ARMOR, 0);
            int coins = p.getItems().getOrDefault(ItemType.COIN, 0);

            int pairs = Math.min(swords, armors);
            int virtualCoins = pairs * 3;
            int totalCoins = coins + virtualCoins;

            p.addVictoryPoints(pointsForCoins(totalCoins));
        }
    }

    private int pointsForCoins(int coins) {
        if (coins <= 1) return -4;
        if (coins == 2) return 0;
        if (coins == 3) return 2;
        if (coins == 4) return 5;
        if (coins == 5) return 10;
        if (coins == 6) return 16;
        return 20;
    }

    /**
     * Завершение игры: флаг, очки по карте Цель, победитель.
     * Раньше жил в TurnEndService.checkGameEnd.
     */
    public void finishGame(GameSession session) {
        session.setFinished(true);
        applyPlotB(session);
        determineWinner(session);
    }

    /**
     * Определяет победителя после начисления очков по карте Б.
     * Сохраняет имена победителей в session.winnerIds.
     */
    public void determineWinner(GameSession session) {
        List<Player> players = session.getPlayers();
        if (players.isEmpty()) return;

        // 1. Максимум очков
        int maxPoints = players.stream()
                .mapToInt(Player::getVictoryPoints)
                .max()
                .orElse(0);

        // 2. Претенденты
        List<Player> contenders = players.stream()
                .filter(p -> p.getVictoryPoints() == maxPoints)
                .toList();

        if (contenders.size() == 1) {
            session.setWinnerIds(List.of(contenders.get(0).getName()));
            return;
        }

        // 3. При равенстве — считаем предметы + карты на руке
        int maxTotal = contenders.stream()
                .mapToInt(p -> countItems(p) + p.getHand().size())
                .max()
                .orElse(0);

        List<String> winners = contenders.stream()
                .filter(p -> (countItems(p) + p.getHand().size()) == maxTotal)
                .map(Player::getName)
                .toList();

        session.setWinnerIds(winners);
    }

    private int countItems(Player p) {
        return p.getItems().values().stream().mapToInt(Integer::intValue).sum();
    }
}
