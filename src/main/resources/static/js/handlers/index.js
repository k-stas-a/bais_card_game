// js/handlers/index.js
import { applyItemAction } from '../api.js';
import { toggleTargetSelection } from './targets.js';
import { handleCardClick, handleItemClick } from './cards.js';
import {
    handleSkipItem,handleStartFirstTurn,
    handleConfirmTargets, handleEndTurn, handleCloseGameOver, handleConfirmSurrender
} from './buttons.js';
import { selection, resetSelection, currentPlayerName } from './context.js';
import { getGameState, setSelectionActive } from '../state.js'; 
import { addLogEntry, highlightTargets } from '../render/index.js'; 
import { openCardModal, openPlotModal, initCardModal, closeCardModal } from './modal.js';
import { getTypeName } from '../render/constants.js'; 

export function initHandlers() {
    // Кнопки
    document.getElementById('btnSkipItem')?.addEventListener('click', handleSkipItem);
    document.getElementById('btnStartFirstTurn')?.addEventListener('click', handleStartFirstTurn);
    document.getElementById('btnConfirmTargets')?.addEventListener('click', handleConfirmTargets);
    document.getElementById('btnEndTurn')?.addEventListener('click', handleEndTurn);
    document.getElementById('btnCloseGameOver')?.addEventListener('click', handleCloseGameOver);

    // Клики по руке
    const handContainer = document.getElementById('currentPlayerHand');
    if (handContainer) {
        handContainer.addEventListener('click', (event) => {
            const cardElement = event.target.closest('.card.hand-card');
            if (!cardElement) return;
            const cardId = cardElement.dataset.cardId;

            if (selection.awaitingTargetCard || selection.awaitingCard) {
                resetSelection();
                setSelectionActive(false);
                addLogEntry(currentPlayerName(), '🔄 Выбор сброшен');
                const centerArea = document.getElementById('centerPlayArea');
                if (centerArea) centerArea.classList.remove('active');
            }

            if (cardId) openCardModal(cardId);
        });
    }

    // Клики по кружочкам баффов (личная зона)
    document.addEventListener('click', (event) => {
        const buff = event.target.closest('.buff-circle');
        if (buff) {
            // Если идет выбор целей — не открываем модалку!
            if (selection.awaitingTargetCard || selection.awaitingItemTarget) return;
            
            const cardId = buff.dataset.cardId;
            if (cardId) openCardModal(cardId);
        }
    });

    // Клики по целям на поле (для карт и для предметов)
    document.addEventListener('click', function (event) {
        const cardElement = event.target.closest('.card.target-available, .card.target-selected, .buff-circle.target-available, .buff-circle.target-selected');
        if (!cardElement) return;
        
        const cardId = cardElement.dataset.cardId;
        if (!cardId) return;

        // Для Фазы 2 (Предметы)
        if (selection.awaitingItemTarget && selection.plotEffectId) {
            toggleTargetSelection(cardId); // <--- ТЕПЕРЬ ИСПОЛЬЗУЕМ ЭТУ ФУНКЦИЮ
            return;
        }

        // Для Фазы 3 (Карты)
        if (selection.awaitingTargetCard) {
            toggleTargetSelection(cardId);
        }
    });

    // ДЕЛЕГИРОВАНИЕ КЛИКОВ ПО ПРЕДМЕТАМ
    document.addEventListener('click', (e) => {
        const circle = e.target.closest('.item-circle');
        if (circle) {
            handleItemClick(circle);
        }
    });

    // Кнопка лога
    const btnToggleLog = document.getElementById('btnToggleLog');
    if (btnToggleLog) {
        btnToggleLog.addEventListener('click', () => {
            const overlay = document.getElementById('logOverlay');
            const sidebar = document.getElementById('rightSidebar');
            if (overlay) {
                overlay.classList.toggle('active');
                if (sidebar) sidebar.classList.toggle('log-open', overlay.classList.contains('active'));
            }
        });
    }

    // Клики по сбросу
    const discardContainer = document.getElementById('discardPileContainer');
    if (discardContainer) {
        discardContainer.addEventListener('click', (e) => {
            const cardEl = e.target.closest('.card');
            if (cardEl && cardEl.dataset.cardId) openCardModal(cardEl.dataset.cardId);
        });
    }

       // Клики по картам в игровой зоне (центр)
    const commonZone = document.getElementById('commonZoneContainer');
    if (commonZone) {
        commonZone.addEventListener('click', (event) => {
            const cardElement = event.target.closest('.card');
            if (!cardElement) return;
            const cardId = cardElement.dataset.cardId;
            if (!cardId) return;
            
            // Если идет выбор целей — не открываем модалку!
            if (selection.awaitingTargetCard || selection.awaitingItemTarget) return; 
            
            openCardModal(cardId);
        });
    }

    // Кнопка фуллскрина
    const btnFullscreen = document.getElementById('btnToggleFullscreen');
    if (btnFullscreen) {
        btnFullscreen.addEventListener('click', () => {
            if (!document.fullscreenElement) {
                document.documentElement.requestFullscreen().catch(err => console.warn(err));
            } else {
                if (document.exitFullscreen) document.exitFullscreen();
            }
        });
    }

    // Кнопка "Посмотреть стол"
    const btnViewBoard = document.getElementById('btnViewBoard');
    if (btnViewBoard) {
        btnViewBoard.addEventListener('click', () => {
            const centerArea = document.getElementById('centerPlayArea');
            if (centerArea) {
                const isActive = centerArea.classList.toggle('active');
                btnViewBoard.textContent = isActive ? '🚫' : '👁️';
            }
        });
    }

        // Кнопка и модалка сдачи
        document.getElementById('btnSurrender')?.addEventListener('click', () => {
            document.getElementById('surrenderModal').style.display = 'flex';
        });

        document.getElementById('btnCancelSurrender')?.addEventListener('click', () => {
            document.getElementById('surrenderModal').style.display = 'none';
        });

        document.getElementById('btnConfirmSurrender')?.addEventListener('click', handleConfirmSurrender);

    // Карты Путь и Цель
    document.getElementById('plotADisplay')?.addEventListener('click', () => openPlotModal('A'));
    document.getElementById('plotBDisplay')?.addEventListener('click', () => openPlotModal('B'));

          // Клики по эффектам в модалке Карты Путь (Фаза 2)
    document.getElementById('modalText')?.addEventListener('click', async (e) => {
        const btn = e.target.closest('.plot-effect-btn.available');
        if (!btn) return;

        const effectId = btn.dataset.effectId;
        const targetType = btn.dataset.targetType;
        
        closeCardModal(); // Закрываем модалку

        if (!targetType) {
            // Эффект не требует цели
            addLogEntry(currentPlayerName(), '⚡ Применяем эффект...');
            try {
                await applyItemAction(effectId, null);
            } catch (err) {
                addLogEntry(currentPlayerName(), `❌ Ошибка: ${err.message}`);
            }
        } else {
            // Эффект требует цель
            selection.plotEffectId = effectId;
            selection.awaitingItemTarget = true;
            selection.requiredTargetTypes = [targetType];
            selection.selectedTargets = [];

            const centerArea = document.getElementById('centerPlayArea');
            if (centerArea) centerArea.classList.add('active');

                        // Ищем цели во ВСЕХ зонах (общая + личные зоны)
            const gameState = getGameState();
            
            // 1. Общая зона
            let targets = gameState.commonZone.filter(c => c.type === targetType);
            
            // 2. Личные зоны всех игроков
            gameState.players.forEach(p => {
                if (p.cardsInFront) {
                    targets = targets.concat(p.cardsInFront.filter(c => c.type === targetType));
                }
            });

                        highlightTargets(targets);
            addLogEntry(currentPlayerName(), `🎯 Выберите цель типа ${getTypeName(targetType)}`);
        }
    });
    
    initCardModal();
    console.log('✅ Handlers инициализированы');
}