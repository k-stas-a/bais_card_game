// js/handlers/modal.js
import { getGameState, getPendingCardId } from '../state.js';
import { findCardById, getBottomPlayer, isImagePath } from '../render/helpers.js';
import { canAct, currentPlayerName } from './context.js';
import { handleCardClick } from './cards.js';
import { addLogEntry } from '../render/index.js';
import { getAvailableActions } from '../api.js';
import { typeNames, typeColors } from '../render/constants.js';



export function openCardModal(cardId) {
    const state = getGameState();
    if (!state) return;
    const card = findCardById(state, cardId);
    if (!card) return;

    document.getElementById('modalTitle').textContent = card.name;
    document.getElementById('modalTitle').textContent = card.name;
    const typeEl = document.getElementById('modalType');
    const typeName = typeNames[card.type] || '';
    typeEl.textContent = typeName;
    typeEl.className = 'modal-type ' + (typeColors[card.type] || '');
    typeEl.style.display = typeName ? 'inline-block' : 'none';


        const iconEl = document.getElementById('modalIcon');
    if (isImagePath(card.imageUrl)) {
        iconEl.innerHTML = `<img src="${card.imageUrl}" alt="" class="modal-img" />`;
    } else {
        iconEl.textContent = card.icon || '🃏';
    }
    
    document.getElementById('modalText').textContent = card.effectText || '';

    const playBtn = document.getElementById('btnPlayFromModal');
    const pending = getPendingCardId();
    const viewer = getBottomPlayer(state);
    const isInHand = viewer?.hand?.some(c => c.id === cardId);
    
    const canPlay = isInHand && canAct() && state.phase === 'PLAY_CARD' && (!pending || pending === cardId);

    if (canPlay) {
        playBtn.style.display = 'inline-block';
        playBtn.dataset.cardId = cardId;
    } else {
        playBtn.style.display = 'none';
        playBtn.dataset.cardId = '';
    }
    document.getElementById('cardModal').classList.add('active');
}

export function closeCardModal() {
    document.getElementById('cardModal').classList.remove('active');
    const playBtn = document.getElementById('btnPlayFromModal');
    if (playBtn) playBtn.dataset.cardId = '';
}

export async function handlePlayFromModal() {
    const state = getGameState();
    const playBtn = document.getElementById('btnPlayFromModal');
    if (!state || !playBtn) return;
    
    const cardId = playBtn.dataset.cardId;
    if (!cardId) return;

    if (!canAct()) {
        addLogEntry(currentPlayerName(), '⚠️ Сейчас не ваш ход');
        closeCardModal();
        return;
    }
    if (state.phase !== 'PLAY_CARD') {
        addLogEntry(currentPlayerName(), '⚠️ Сейчас не фаза розыгрыша карты');
        closeCardModal();
        return;
    }

    closeCardModal();
    await handleCardClick(cardId);
}

// =====Модалка для Карт Пути и Цели =====
export async function openPlotModal(plotKey) {
    const state = getGameState();
    if (!state) return;

    const plot = plotKey === 'A' ? state.plotA : state.plotB;
    if (!plot) return;

    document.getElementById('modalTitle').textContent = plot.name;
    document.getElementById('modalType').style.display = 'none';
    const label = plotKey === 'A' ? 'Во время игры' : 'В конце игры';
        const iconEl = document.getElementById('modalIcon');
    if (plot.imageUrl) {
        iconEl.innerHTML = `<img src="${plot.imageUrl}" alt="" class="modal-img" style="max-height: 200px; border-radius: 8px; margin-top: 5px;" />`;
    } else {
        iconEl.textContent = label; // "Дорога" или "Цель", если картинки нет
    }
    
    const textEl = document.getElementById('modalText');
    const playBtn = document.getElementById('btnPlayFromModal');
    playBtn.style.display = 'none';

    const isPhase2 = plotKey === 'A' && state.phase === 'PLAY_ITEM' && canAct();

    if (!isPhase2) {
        // ТЕКСТОВЫЙ РЕЖИМ (Просто читаем)
        let effectHtml = '';
        plot.effects.forEach(e => {
            effectHtml += `<div class="plot-effect-btn disabled" style="opacity: 1; animation: none;">• ${e.description}</div>`;
        });
        textEl.innerHTML = effectHtml;
        document.getElementById('cardModal').classList.add('active');
        return;
    }

    // РЕЖИМ ФАЗЫ 2 (Кнопки)
    textEl.innerHTML = '<span class="empty">Загрузка действий...</span>';
    document.getElementById('cardModal').classList.add('active');

    try {
        const actions = await getAvailableActions(state.id);
        
        let html = '';
        plot.effects.forEach(effect => {
            const isAvailable = actions.some(a => a.effectId === effect.id);
            const btnClass = isAvailable ? 'plot-effect-btn available' : 'plot-effect-btn disabled';
            
            // Важно: пишем все в одну строку без переносов, чтобы не было лишних пробелов
            html += `<div class="${btnClass}" data-effect-id="${effect.id}" data-target-type="${effect.targetType || ''}">• ${effect.description}</div>`;
        });
        
        textEl.innerHTML = html;
    } catch (error) {
        textEl.innerHTML = `<span class="empty">Ошибка: ${error.message}</span>`;
    }
}
export function initCardModal() {
    document.getElementById('btnCloseModal')?.addEventListener('click', closeCardModal);
    document.getElementById('btnPlayFromModal')?.addEventListener('click', handlePlayFromModal);

    const modal = document.getElementById('cardModal');
    if (modal) {
        modal.addEventListener('click', (e) => {
            if (e.target === modal) closeCardModal();
        });
    }

    document.addEventListener('keydown', (e) => {
        if (e.key === 'Escape') closeCardModal();
    });
}