import { getGameState } from '../state.js';

export function getBottomPlayer(state) {
    if (!state.viewerName) return state.currentPlayer;
    return state.players.find(p => p.viewer) || state.currentPlayer;
}

export function isMyTurn(state) {
    const s = state || getGameState();
    if (!s || !s.viewerName) return true;
    return !!(s.currentPlayer && s.currentPlayer.name === s.viewerName);
}

/**
 * Универсальный поиск карты по ID во всех доступных зонах (для клиента).
 * Ищет в руке зрителя, его личной зоне, личных зонах соперников и общей зоне.
 * @param {object} state — GameStateDto
 * @param {string} cardId — ID карты
 * @returns {object|null} — найденная карта или null
 */
export function findCardById(state, cardId) {
    if (!state || !cardId) return null;

     // 1. Ищем во ВСЕХ руках (у зрителя рука заполнена, у остальных пустая)
    if (state.players) {
        for (const p of state.players) {
            if (p.hand) {
                const inHand = p.hand.find(c => c.id === cardId);
                if (inHand) return inHand;
            }
        }
    }

    // 2. Личные зоны всех игроков
    if (state.players) {
        for (const p of state.players) {
            if (p.cardsInFront) {
                const inFront = p.cardsInFront.find(c => c.id === cardId);
                if (inFront) return inFront;
            }
        }
    }

    // 3. Общая зона
    if (state.commonZone) {
        const inCommon = state.commonZone.find(c => c.id === cardId);
        if (inCommon) return inCommon;
    }

    // 4. Сброс (на будущее)
    if (state.discardPile) {
        const inDiscard = state.discardPile.find(c => c.id === cardId);
        if (inDiscard) return inDiscard;
    }

    return null;
}
export function findTargetElement(cardId) {
    if (!cardId) return null;
    
    // 1. Общая зона (стол)
    let el = document.querySelector(`#centerPlayArea .card[data-card-id="${cardId}"]`);
    if (el) return el;

    // 2. Личная зона текущего игрока
    el = document.querySelector(`#currentPlayerPersonal .buff-circle[data-card-id="${cardId}"]`);
    if (el) return el;

    // 3. Личная зона соперников
    el = document.querySelector(`.opponent-buffs .buff-circle[data-card-id="${cardId}"]`);
    if (el) return el;

    return null;
}

export function isImagePath(value) {
    if (!value || typeof value !== 'string') return false;
    return /\.(webp|png|jpg|jpeg|svg|gif)$/i.test(value) || value.startsWith('/') || value.startsWith('http');
}