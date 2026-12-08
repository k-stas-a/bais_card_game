import { addLogEntry } from './log.js';
import { findCardById } from './helpers.js';

export function renderInfo(state) {
    const phaseLabels = {
        DRAW: 'Взять карту',
        PLAY_ITEM: 'Разыграть предмет',
        PLAY_CARD: 'Разыграть карту'
    };
    const player = state.currentPlayer;

    /* Безопасная запись текста: если элемента нет — просто пропускаем */
    function setText(id, value) {
        const el = document.getElementById(id);
        if (el) el.textContent = value;
    }

    setText('gameIdDisplay', state.id);
    setText('currentPlayerDisplay', player ? player.name : '—');
    setText('phaseDisplay', phaseLabels[state.phase] || state.phase);
    setText('timeDisplay', state.timeOfDay === 'DAY' ? '☀️ День' : '🌙 Ночь');
    setText('meDisplay', state.viewerName || '—');

    setText('deckCount', state.deckSize ?? 0);
    setText('discardCount', state.discardPile ? state.discardPile.length : 0);
    setText('pointsDisplay', player ? player.victoryPoints : 0);

    const itemPool = state.itemPool || {};
    setText('coinCount',  itemPool.COIN  || 0);
    setText('wandCount',  itemPool.WAND  || 0);
    setText('swordCount', itemPool.SWORD || 0);
    setText('armorCount', itemPool.ARMOR || 0);

    const timeCard = document.getElementById('timeCard');
    if (timeCard) {
        const isDay = state.timeOfDay === 'DAY';
        timeCard.textContent = isDay ? '☀️ День' : '🌙 Ночь';
        timeCard.className = 'time-badge ' + (isDay ? 'day' : 'night');
    }

    const pending = state.pendingCardId;
if (pending) {
    const pendingCard = findCardById(state, pending);
    const pendingName = pendingCard ? pendingCard.name : pending;
    addLogEntry('⚠️', `Обязательная карта: ${pendingName}`);
}

        const plotAEl = document.getElementById('plotADisplay');
    if (plotAEl && state.plotA) {
        plotAEl.title = state.plotA.name;
        if (state.plotA.imageUrl) {
            plotAEl.innerHTML = `<img src="${state.plotA.imageUrl}" alt="Путь" style="width:100%; height:100%; object-fit:cover; border-radius:4px;">`;
        }
    }

    const plotBEl = document.getElementById('plotBDisplay');
    if (plotBEl && state.plotB) {
        plotBEl.title = state.plotB.name;
        if (state.plotB.imageUrl) {
            plotBEl.innerHTML = `<img src="${state.plotB.imageUrl}" alt="Цель" style="width:100%; height:100%; object-fit:cover; border-radius:4px;">`;
        }
    }

    // Пульсация кнопки "Пропустить" и Карты А в Фазе 2
    const btnSkip = document.getElementById('btnSkipItem');
    const plotA = document.getElementById('plotADisplay');
    
    // Проверяем, что сейчас фаза предмета. 
    const isMyTurn = !state.viewerName || (state.currentPlayer && state.currentPlayer.name === state.viewerName);
    
    if (state.phase === 'PLAY_ITEM' && isMyTurn) {
        btnSkip?.classList.add('pulse-warning');
        plotA?.classList.add('pulse-warning');
    } else {
        btnSkip?.classList.remove('pulse-warning');
        plotA?.classList.remove('pulse-warning');
    }

        // Смена времени суток (визуальная тема)
    const gameScreen = document.getElementById('gameScreen');
    if (gameScreen) {
        if (state.timeOfDay === 'DAY') {
            gameScreen.classList.add('theme-day');
        } else {
            gameScreen.classList.remove('theme-day');
        }
    }
}