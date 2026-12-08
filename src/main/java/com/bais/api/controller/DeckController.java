package com.bais.api.controller;

import com.bais.api.model.Card;
import com.bais.api.service.CardLoader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST-контроллер для работы с колодой.
 * Позволяет получить полную колоду карт (с копиями) в формате JSON.
 */
@RestController
@RequestMapping("/api/deck")
public class DeckController {

    private final CardLoader cardLoader;

    public DeckController(CardLoader cardLoader) {
        this.cardLoader = cardLoader;
    }

    /**
     * Возвращает полную колоду из 48 карт (с учётом копий).
     * @return список всех карт колоды
     */
    @GetMapping
    public List<Card> getFullDeck() {
        return cardLoader.buildFullDeck();
    }
}
