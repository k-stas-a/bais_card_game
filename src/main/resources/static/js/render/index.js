import { getGameState, getSelectionActive } from '../state.js';
import { isMyTurn } from './helpers.js';
import { renderInfo } from './info.js';
import { renderCommonZone } from './commonZone.js';
import { renderPlayers } from './players.js';
import { renderDiscardPile } from './cards.js';
import { renderGameOver } from './gameOver.js';
import { clearHighlights } from './highlights.js';

// Реэкспорты — чтобы снаружи импорт оставался удобным
export { addLogEntry } from './log.js';
export {
    clearHighlights,
    highlightItems,
    highlightPersonalItems,
    highlightTargets,
    markTargetSelected,
    unmarkTargetSelected,
    clearCardHighlights
} from './highlights.js';

export function renderGame() {
    
    const state = getGameState();
    if (!state) {
        console.warn('renderGame: состояние пусто');
        return;
    }
    clearHighlights();
    renderInfo(state);
    renderCommonZone(state);
    renderPlayers(state);

    const myTurn = isMyTurn(state);

    // Кнопка «Начать игру» (только хост, только онлайн)
    const btnStartFirstTurn = document.getElementById('btnStartFirstTurn');
    if (btnStartFirstTurn) {
        const isHost = state.players && state.players.length > 0
            && state.players[0].name === state.viewerName;
        const show = !!state.viewerName && isHost && !state.firstTurnStarted;
        btnStartFirstTurn.style.display = show ? 'inline-block' : 'none';
    }

    // Пропустить предмет
    const btnSkipItem = document.getElementById('btnSkipItem');
    if (btnSkipItem) {
        const canSkip = myTurn && state.phase === 'PLAY_ITEM';
        btnSkipItem.disabled = !canSkip;
        btnSkipItem.style.opacity = canSkip ? '1' : '0.5';
    }

    // Завершить ход
    const endTurnBtn = document.getElementById('btnEndTurn');
    if (endTurnBtn) {
        const selectionActive = getSelectionActive();
        if (myTurn
            && state.phase === 'PLAY_CARD'
            && state.mandatoryCard === 0
            && state.bonusCards > 0
            && !selectionActive) {
            endTurnBtn.style.display = 'flex';
        } else {
            endTurnBtn.style.display = 'none';
        }
    }

    renderDiscardPile(state);
    renderGameOver(state);
}