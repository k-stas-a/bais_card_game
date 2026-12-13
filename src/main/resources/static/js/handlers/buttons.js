// js/handlers/buttons.js
import {
    skipItem,
    applyCardWithTargets,
    applyItemAction,
    endTurn,
    surrenderGame
} from '../api.js';
import { getGameState, setSelectionActive, clearStoredGameId, setCurrentLobbyId, clearPlayerToken } from '../state.js';
import { sendAction, disconnectSocket } from '../socket.js';
import { addLogEntry } from '../render/index.js';
import {
    selection,
    resetSelection,
    canAct,
    logIfHotseat,
    currentPlayerName
} from './context.js';
import { animateCardPlay } from './cards.js';


export async function handleSkipItem() {
    const state = getGameState();
    const name = currentPlayerName();
    if (!canAct()) {
        addLogEntry(name, '⚠️ Сейчас не ваш ход');
        return;
    }
    if (state.phase !== 'PLAY_ITEM') {
        addLogEntry(name, '⚠️ Сейчас не фаза предмета');
        return;
    }
    try {
        await skipItem();
        resetSelection();
        logIfHotseat(name, '⏩ Пропустил предмет');
    } catch (error) {
        addLogEntry(name, '❌ Ошибка: ' + error.message);
    }
}


export function handleStartFirstTurn() {
    const state = getGameState();
    if (!state) return;
    sendAction(`/game/${state.id}/start-first-turn`);
}

export async function handleConfirmTargets() {
    const name = currentPlayerName();

    // СЦЕНАРИЙ 1: Фаза 2 (Подтверждение цели для предмета)
    if (selection.plotEffectId) {
        if (selection.selectedTargets.length === 0) {
            addLogEntry(name, '⚠️ Выберите цель');
            return;
        }
        const targetId = selection.selectedTargets[0]; // В Фазе 2 обычно 1 цель
        try {
            addLogEntry(name, '⚡ Применяем эффект...');
            await applyItemAction(selection.plotEffectId, targetId);
        } catch (error) {
            addLogEntry(name, `❌ Ошибка: ${error.message}`);
        } finally {
            resetSelection();
        }
        return;
    }

    // СЦЕНАРИЙ 2: Фаза 3 (Подтверждение целей для карты с руки)
    if (!selection.awaitingTargetCard) return;
    if (selection.selectedTargets.length < selection.requiredTargetTypes.length) {
        addLogEntry(name, '⚠️ Выбрано недостаточно целей');
        return;
    }
    
    const card = selection.awaitingTargetCard;
    try {
        await animateCardPlay(card.id);
        await applyCardWithTargets(card.id, selection.selectedTargets, null);
        logIfHotseat(name, `✅ ${card.name} разыграна с выбранными целями`);
    } catch (error) {
        addLogEntry(name, `❌ Ошибка: ${error.message}`);
    } finally {
        resetSelection();
    }
}

export async function handleEndTurn() {
    const name = currentPlayerName();
    if (!canAct()) {
        addLogEntry(name, '⚠️ Сейчас не ваш ход');
        return;
    }
    try {
        setSelectionActive(false);
        await endTurn();
        logIfHotseat(name, '⏹️ Ход завершён');
    } catch (error) {
        addLogEntry(name, '❌ Ошибка: ' + error.message);
    }
}

export function handleCloseGameOver() {
    console.log('🔴 Нажата кнопка Закрыть финал');
    try {
        clearStoredGameId();
         setCurrentLobbyId(null); // <--- ОЧИЩАЕМ ЛОББИ
         clearPlayerToken();      // <--- ОЧИЩАЕМ ТОКЕН
        disconnectSocket();
    } catch (e) {
        console.error('Ошибка при очистке данных:', e);
    }
    // В любом случае перезагружаем страницу
    window.location.reload();
}
// Конец игры по кнопке
export async function handleConfirmSurrender() {
    try {
        await surrenderGame();
        clearStoredGameId();
        setCurrentLobbyId(null); // <--- ОЧИЩАЕМ ЛОББИ
        clearPlayerToken();
        disconnectSocket();
        window.location.reload();
    } catch (error) {
        alert("Ошибка при завершении игры: " + error.message);
        document.getElementById('surrenderModal').style.display = 'none';
    }
}
