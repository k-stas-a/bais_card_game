import { typeColors } from './constants.js';
import { isImagePath } from './helpers.js';

export function renderCard(card, isHand = false, isPending = false) {
    const colorClass = typeColors[card.type] || '';
    const handClass = isHand ? ' hand-card' : '';
    const pendingClass = isPending ? ' pending-card' : '';
    
    const artHtml = isImagePath(card.imageUrl)
        ? `<img src="${card.imageUrl}" alt="" class="card-art-img" />`
        : (card.icon || '🃏');

    return `
        <div class="card ${colorClass}${handClass}${pendingClass}" data-card-id="${card.id}">
            <div class="card-art">${artHtml}</div>
            <div class="card-overlay">
                <span class="card-points">${card.victoryPoints || 0}</span>
            </div>
        </div>
    `;
}

export function renderCards(container, cards, isHand = false, pendingId = null) {
    if (!container) return;
    if (!cards || cards.length === 0) {
        container.innerHTML = '<span class="empty">Пусто</span>';
        return;
    }
    container.innerHTML = cards.map(c => renderCard(c, isHand, c.id === pendingId)).join('');
}

export function renderDiscardPile(state) {
    const container = document.getElementById('discardPileContainer');
    if (!container) return;

    const discardPile = state.discardPile || [];
    const topCard = discardPile.length > 0 ? discardPile[discardPile.length - 1] : null;

    if (topCard) {
        container.innerHTML = renderCard(topCard);
    } else {
        container.innerHTML = '<span class="empty">Сброс</span>';
    }
}