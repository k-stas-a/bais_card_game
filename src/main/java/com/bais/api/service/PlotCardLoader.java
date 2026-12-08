package com.bais.api.service;

import com.bais.api.model.PlotCardA;
import com.bais.api.model.PlotCardB;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
public class PlotCardLoader {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private List<PlotCardA> plotACards = new ArrayList<>();
    private List<PlotCardB> plotBCards = new ArrayList<>();

    @PostConstruct
    public void init() {
        try (InputStream inputStream = getClass().getResourceAsStream("/plot-cards.json")) {
            if (inputStream == null) {
                throw new RuntimeException("Файл plot-cards.json не найден!");
            }
            // Парсим JSON в обёртку
            PlotCardsWrapper wrapper = objectMapper.readValue(inputStream, PlotCardsWrapper.class);
            this.plotACards = wrapper.getPlotA();
            this.plotBCards = wrapper.getPlotB();
            System.out.println("✅ Загружено карт Пути: " + plotACards.size() + ", карт Цели: " + plotBCards.size());
        } catch (Exception e) {
            System.err.println("❌ Ошибка загрузки plot-cards.json: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Ошибка загрузки plot-cards.json", e);
        }
    }

    public List<PlotCardA> getPlotACards() {
        return plotACards;
    }

    public List<PlotCardB> getPlotBCards() {
        return plotBCards;
    }

    // Вспомогательный класс для обёртки JSON
    private static class PlotCardsWrapper {
        private List<PlotCardA> plotA;
        private List<PlotCardB> plotB;

        public List<PlotCardA> getPlotA() { return plotA; }
        public void setPlotA(List<PlotCardA> plotA) { this.plotA = plotA; }
        public List<PlotCardB> getPlotB() { return plotB; }
        public void setPlotB(List<PlotCardB> plotB) { this.plotB = plotB; }
    }
}

