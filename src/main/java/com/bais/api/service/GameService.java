package com.bais.api.service;

import com.bais.api.model.*;
import com.bais.api.model.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class GameService {

    private final CardLoader cardLoader;
    private final Map<String, GameSession> games = new HashMap<>();
    private final AtomicLong gameIdCounter = new AtomicLong(1);
    private final PlotCardLoader plotCardLoader;

    public GameService(CardLoader cardLoader, PlotCardLoader plotCardLoader) {
        this.cardLoader = cardLoader;
        this.plotCardLoader = plotCardLoader;
    }

    /**
     * Создаёт новую игру с указанными именами игроков.
     * Возвращает объект GameSession с уникальным ID.
     */
    public GameSession createGame(List<String> playerNames) {
        String gameId = "game-" + gameIdCounter.getAndIncrement();

        List<Player> players = new ArrayList<>();
        for (String name : playerNames) {
            players.add(new Player(name));
        }

        // 1. Собираем полную колоду (48 карт)
        List<Card> fullDeck = cardLoader.buildFullDeck();

        // 2. Находим стартовую Ночь (первую копию с id "event_night_1")
        Card nightCard = null;
        Iterator<Card> iterator = fullDeck.iterator();
        while (iterator.hasNext()) {
            Card card = iterator.next();
            if ("event_night_1".equals(card.id())) {
                nightCard = card;
                iterator.remove();
                break;
            }
        }

        if (nightCard == null) {
            throw new RuntimeException("Стартовая карта Ночь не найдена в колоде!");
        }

        // 3. Перемешиваем оставшиеся 47 карт
        Collections.shuffle(fullDeck);
        Queue<Card> deck = new ArrayDeque<>(fullDeck);

        // 4. Выбираем сюжетные карты (пока заглушки)
        List<PlotCardA> allA = plotCardLoader.getPlotACards();
        List<PlotCardB> allB = plotCardLoader.getPlotBCards();

        Random random = new Random();
        PlotCardA plotA = allA.get(random.nextInt(allA.size()));
        PlotCardB plotB = allB.get(random.nextInt(allB.size()));
        // 5. Создаём сессию
        GameSession session = new GameSession(gameId, players, deck, plotA, plotB);

        // 6. Кладём стартовую Ночь в общую зону
        session.addToCommonZone(nightCard);

        // 7. Раздаём по 3 карты
        for (Player player : players) {
            for (int i = 0; i < 3; i++) {
                if (!session.hasCardsInDeck()) break;
                Card card = session.drawCard();
                player.addCardToHand(card);
            }
        }


        games.put(gameId, session);
        return session;
    }

    /**
     * Возвращает игру по ID.
     */
    public GameSession getGame(String gameId) {
        return games.get(gameId);
    }

    /**
     * Возвращает список ID всех активных игр.
     */
    public Collection<String> getAllGameIds() {
        return games.keySet();
    }

    /**
     * Находит игру по токену игрока.
     * @return GameSession или null, если токен нигде не найден
     */
    public GameSession findGameByToken(String token) {
        if (token == null) return null;
        for (GameSession s : games.values()) {
            if (s.getPlayerNameByToken(token) != null) {
                return s;
            }
        }
        return null;
    }
}
