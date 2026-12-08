import { addLogEntry, markTargetSelected, unmarkTargetSelected } from '../render/index.js';
import { findTargetElement, findCardById } from '../render/helpers.js';
import { selection, currentPlayerName } from './context.js';
import { getTypeName } from '../render/constants.js';
import { getGameState } from '../state.js';

export function updateTargetSelectionUI() {
    const name = currentPlayerName();

    const chosenTypes = selection.selectedTargets.map(id => {
        const el = findTargetElement(id); 
        return el?.dataset.targetType;
    }).filter(Boolean);

    const missing = selection.requiredTargetTypes.filter(t => !chosenTypes.includes(t));

    if (missing.length > 0) {
        const missingNames = missing.map(t => getTypeName(t)).join(', ');
        addLogEntry(name, `🎯 Выберите ещё цели типов: ${missingNames}`);
    } else {
        addLogEntry(name, '✅ Все цели выбраны. Нажмите "Подтвердить выбор".');
    }

    const btn = document.getElementById('btnConfirmTargets');
    if (btn) {
        btn.disabled = missing.length > 0;
    }
}

export function toggleTargetSelection(cardId) {
    const name = currentPlayerName();
    const selected = selection.selectedTargets;

    const index = selected.indexOf(cardId);

    if (index !== -1) {
        selected.splice(index, 1);
        unmarkTargetSelected(cardId);
        const card = getGameState() ? findCardById(getGameState(), cardId) : null;
        addLogEntry(name, `➖ Цель убрана: ${card ? card.name : cardId}`);
        updateTargetSelectionUI();
        return;
    }

    const el = findTargetElement(cardId);
    const clickedType = el?.dataset.targetType;
    if (!clickedType) {
        addLogEntry(name, '⚠️ Не удалось определить тип цели');
        return;
    }

    const existingIdx = selected.findIndex(id => {
        const e = findTargetElement(id);
        return e?.dataset.targetType === clickedType;
    });
    if (existingIdx !== -1) {
        const oldId = selected[existingIdx];
        selected.splice(existingIdx, 1);
        unmarkTargetSelected(oldId);
        addLogEntry(name, `🔄 Замена цели типа ${getTypeName(clickedType)}`);
    }

    selected.push(cardId);
    markTargetSelected(cardId);
    const addedCard = getGameState() ? findCardById(getGameState(), cardId) : null;
    addLogEntry(name, `➕ Цель добавлена: ${addedCard ? addedCard.name : cardId}`);
    updateTargetSelectionUI();
}