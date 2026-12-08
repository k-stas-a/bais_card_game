package com.bais.api.service;

import com.bais.api.model.Card;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для загрузки карт из JSON-файла.
 * Загружает данные при старте приложения и сохраняет их в памяти.
 */
@Service
public class CardLoader {
    private static final String CARDS_JSON_PATH = "/cards.json";

    private final ObjectMapper objectMapper = new ObjectMapper();
    private List<Card> allCards = new ArrayList<>();

    /**
     * Загружает карты из файла cards.json в ресурсах.
     * Метод вызывается автоматически после создания бина.
     */
    @PostConstruct
    public void init() {
        try (InputStream inputStream = getClass().getResourceAsStream(CARDS_JSON_PATH)) {
            if (inputStream == null) {
                throw new RuntimeException("Файл cards.json не найден в ресурсах!");
            }
            allCards = objectMapper.readValue(inputStream, new TypeReference<>() {
            });
            System.out.println("✅ Загружено карт: " + allCards.size());
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке cards.json", e);
        }
    }

    /**
     * Возвращает список всех загруженных карт.
     * @return список уникальных карт (с учётом countInDeck)
     */

    public List<Card> getAllCards() {
        return allCards;
    }

    /**
     * Возвращает полную колоду с учётом количества копий каждой карты.
     * @return список карт для игровой колоды (48 карт)
     */
    public List<Card> buildFullDeck() {
        List<Card> deck = new ArrayList<>();
        for (Card template : allCards) {
            int copies = template.countInDeck();
            for (int i = 1; i <= copies; i++) {
                Card copy = new Card(
                        template.id() + "_" + i,
                        template.name(),
                        template.icon(),
                        template.imageUrl(),
                        template.type(),
                        template.victoryPoints(),
                        template.place(),
                        template.effectText(),
                        template.isPermanent(),
                        1,
                        template.cardTargets(),
                        template.itemTargets()
                );
                deck.add(copy);
            }
        }
        return deck;
    }
}