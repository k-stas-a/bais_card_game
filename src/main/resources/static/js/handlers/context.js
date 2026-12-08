// js/handlers/context.js
import { getGameState, setSelectionActive } from '../state.js';
import { isSocketConnected } from '../socket.js';
import { addLogEntry, clearHighlights } from '../render/index.js';

/**
 * Общее состояние выбора цели/предмета.
 * Живёт как объект, чтобы модули могли мутировать поля.
 */
export const selection = {
    awaitingCard: null,
    awaitingTargetCard: null,
    selectedTargets: [],
    requiredTargetTypes: [],
    selectedItem: null, // больше не используется в Фазе 2, но пусть будет
    activeEffectId: null, // старое поле, можно оставить
    awaitingItemTarget: false,
    plotEffectId: null // <--- НОВОЕ ПОЛЕ: ID эффекта Карты А (Фаза 2)
};

export function resetSelection() {
    selection.awaitingCard = null;
    selection.awaitingTargetCard = null;
    selection.selectedTargets = [];
    selection.requiredTargetTypes = [];
    selection.selectedItem = null;
    selection.activeEffectId = null;
    selection.awaitingItemTarget = false;
    selection.plotEffectId = null;
    
    clearHighlights();
    
    const centerArea = document.getElementById('centerPlayArea');
    if (centerArea) centerArea.classList.remove('active');
    
    const btnConfirm = document.getElementById('btnConfirmTargets');
    if (btnConfirm) {
        btnConfirm.style.display = 'none';
        btnConfirm.disabled = true;
    }
    setSelectionActive(false);
}

/**
 * Мой ли сейчас ход.
 * Hot-seat (нет viewerName) — можно всегда.
 */
export function canAct() {
    const state = getGameState();
    if (!state) return false;
    if (!state.viewerName) return true;
    return !!(state.currentPlayer && state.currentPlayer.name === state.viewerName);
}

/**
 * Лог только в hot-seat. В онлайне лог придёт с сервера.
 */
export function logIfHotseat(playerName, message) {
    if (!isSocketConnected()) {
        addLogEntry(playerName, message);
    }
}

/** Имя текущего игрока или заглушка. */
export function currentPlayerName() {
    const state = getGameState();
    return state?.currentPlayer?.name || 'Игрок';
}