// js/handlers/cards.js
import {
    playCard,
    getCardTargets,
    applyCardWithTargets,
     getAvailableActions,
    applyItemAction
} from '../api.js';
import { getGameState, getPendingCardId, setSelectionActive } from '../state.js';
import { highlightItems, highlightPersonalItems, highlightTargets, clearHighlights, addLogEntry } from '../render/index.js';
import {
    selection,
    resetSelection,
    canAct,
    logIfHotseat,
    currentPlayerName
} from './context.js';
import { updateTargetSelectionUI } from './targets.js';
import { getItemName } from '../render/constants.js';

export async function animateCardPlay(cardId) {
    // Ищем карту именно в руке
    const el = document.querySelector(`#currentPlayerHand .card[data-card-id="${cardId}"]`);
    if (!el) return; // Если карты нет (например, играем из модалки), просто выходим
    
    el.classList.add('card-playing');
    
    // Ждем 300мс, чтобы анимация проиграла
    await new Promise(resolve => setTimeout(resolve, 200));
}

export async function handleCardClick(cardId) {
    const state = getGameState();
    if (!state) return;
    const name = currentPlayerName();

    if (!canAct()) {
        addLogEntry(name, '⚠️ Сейчас не ваш ход');
        return;
    }
        if (state.phase !== 'PLAY_CARD') {
        addLogEntry(name, '⚠️ Сейчас не фаза розыгрыша карты');
        return;
    }

    // Сброс предыдущего выбора
    if (selection.awaitingCard || selection.awaitingTargetCard) {
        resetSelection();
        setSelectionActive(false);
        addLogEntry(name, '🔄 Выбор сброшен');
    }

    // Обязательная карта от Шута
    const pending = getPendingCardId();
    if (pending && pending !== cardId) {
        addLogEntry(name, `⚠️ Вы обязаны разыграть карту: ${pending}`);
        return;
    }

    // Поиск карты в руке
    const player = state.currentPlayer;
    const card = player.hand.find(c => c.id === cardId);
    if (!card) {
        addLogEntry(name, '❌ Карта не найдена в руке');
        return;
    }

    // Карта требует выбора предмета
    if (card.itemTargets && card.itemTargets.length > 0) {
        try {
            const targets = await getCardTargets(cardId);
            if (!targets || !targets.itemTargets || Object.keys(targets.itemTargets).length === 0) {
                addLogEntry(name, '⚠️ Нет доступных предметов в пуле. Карта будет разыграна без эффекта.');
                await playCard(cardId);
                logIfHotseat(name, `🎴 Разыграна карта: ${card.name}`);
                return;
            }
            const availableItems = Object.keys(targets.itemTargets);
            highlightItems(availableItems);
            selection.awaitingCard = card;
            setSelectionActive(true);
            addLogEntry(name, `🎯 Выберите предмет для карты: ${card.name}`);
        } catch (error) {
            addLogEntry(name, `❌ Ошибка при получении предметов: ${error.message}`);
        }
        return;
    }

    // Карта требует выбора целей
    if (card.cardTargets && card.cardTargets.length > 0) {
        try {
            const targets = await getCardTargets(cardId);
            if (!targets || !targets.cardTargets || Object.keys(targets.cardTargets).length === 0) {
                addLogEntry(name, '⚠️ Нет доступных целей на поле. Карта будет разыграна без эффекта.');
                await applyCardWithTargets(cardId, [], null);
                logIfHotseat(name, `🎴 Разыграна карта: ${card.name}`);
                return;
            }
            let allTargets = [];
            let requiredTypes = [];
            for (const [type, cards] of Object.entries(targets.cardTargets)) {
                requiredTypes.push(type);
                allTargets = allTargets.concat(cards);
            }
            selection.requiredTargetTypes = requiredTypes;
            selection.selectedTargets = [];
            selection.awaitingTargetCard = card;
            setSelectionActive(true);
            highlightTargets(allTargets);
            addLogEntry(name, `🎯 Выберите цели для карты: ${card.name}`);
            updateTargetSelectionUI();
        } catch (error) {
            addLogEntry(name, `❌ Ошибка при получении целей: ${error.message}`);
        }
        return;
    }

    // Карта без целей и предметов
    try {
        await animateCardPlay(cardId);
        await playCard(cardId);
        logIfHotseat(name, `🎴 Разыграна карта: ${card.name}`);
    } catch (error) {
        addLogEntry(name, `❌ Ошибка: ${error.message}`);
    }
}

/** Клик по кружку предмета (когда ждём выбор предмета для карты). */
export async function handleItemClick(circleEl) {
    const state = getGameState();
    if (!state) return;
    const name = currentPlayerName();
    
    const itemType = circleEl.dataset.item;
    if (!itemType) return;

    // СЦЕНАРИЙ 1: Выбор предмета для карты с руки (Фаза 3)
    if (selection.awaitingCard) {
        if (!circleEl.classList.contains('highlight')) return;
        const card = selection.awaitingCard;
        
        try {
            await animateCardPlay(card.id);
            await applyCardWithTargets(card.id, null, itemType);
            logIfHotseat(name, `✅ ${card.name} разыграна с предметом ${getItemName(itemType)}`);
        } catch (error) {
            addLogEntry(name, `❌ Ошибка: ${error.message}`);
        } finally {
            resetSelection();
        }
        return;
    }
}