import { findTargetElement } from './helpers.js';

export function clearHighlights() {
    document.querySelectorAll('.item-circle.highlight').forEach(el => {
        el.classList.remove('highlight');
    });
    clearCardHighlights();
}

// Для Фазы 3 (берем из общего пула в левой панели)
export function highlightItems(availableItems) {
    clearHighlights();
    const map = { COIN: 'coinCount', WAND: 'wandCount', SWORD: 'swordCount', ARMOR: 'armorCount' };
    availableItems.forEach(type => {
        const el = document.getElementById(map[type]);
        if (el) {
            const circle = el.closest('.item-circle');
            if (circle) circle.classList.add('highlight');
        }
    });
}

// Для Фазы 2 (тратим личные предметы под именем)
export function highlightPersonalItems(availableItems) {
    clearHighlights();
    const container = document.getElementById('currentPlayerItems');
    if (!container) return;
    availableItems.forEach(type => {
        const el = container.querySelector(`.item-circle[data-item="${type}"]`);
        if (el) el.classList.add('highlight');
    });
}

export function highlightTargets(targets) {
    clearHighlights();
    const centerArea = document.getElementById('centerPlayArea');
    if (centerArea) centerArea.classList.add('active');
    
    const btnConfirm = document.getElementById('btnConfirmTargets');
    if (btnConfirm) {
        btnConfirm.style.display = 'inline-flex';
        btnConfirm.disabled = true;
    }
    
    targets.forEach(target => {
        const el = findTargetElement(target.id);
        if (el) {
            el.classList.add('target-available');
            el.dataset.targetType = target.type;
        }
    });
}

export function markTargetSelected(cardId) {
    const el = findTargetElement(cardId);
    if (el) {
        el.classList.remove('target-available');
        el.classList.add('target-selected');
    }
}

export function unmarkTargetSelected(cardId) {
    const el = findTargetElement(cardId);
    if (el) {
        el.classList.remove('target-selected');
        el.classList.add('target-available');
    }
}

export function clearCardHighlights() {
    document.querySelectorAll('.card.target-available, .card.target-selected, .buff-circle.target-available, .buff-circle.target-selected').forEach(el => {
        el.classList.remove('target-available', 'target-selected');
    });
}