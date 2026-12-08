import { renderCards, renderCard } from './cards.js';
import { typeColors } from './constants.js';
import { getBottomPlayer, isImagePath } from './helpers.js';

/* Порядок типов при сортировке */
const TYPE_ORDER = ['MAN', 'WOMAN', 'VILLAIN', 'PLACE', 'EVENT', 'DAY', 'NIGHT'];

/* id без суффикса: man_merchant_1 → man_merchant */
function baseId(card) {
    return (card.id || '').replace(/_\d+$/, '');
}

/* Сортировка: сначала по типу, внутри типа — по baseId */
function sortCards(cards) {
    return [...cards].sort((a, b) => {
        const ta = TYPE_ORDER.indexOf(a.type);
        const tb = TYPE_ORDER.indexOf(b.type);
        if (ta !== tb) return ta - tb;
        return baseId(a).localeCompare(baseId(b));
    });
}

function renderHand(state) {
    const player = getBottomPlayer(state);
    const container = document.getElementById('currentPlayerHand');
    if (!container) return;
    if (!player || !player.hand) {
        container.innerHTML = '<span class="empty">Рука пуста</span>';
        return;
    }
    
    const sorted = sortCards(player.hand);
    renderCards(container, sorted, true, state.pendingCardId);

    // МАТЕМАТИКА ВЕЕРА
    const cards = container.querySelectorAll('.card');
    const count = cards.length;
    if (count === 0) return;

    // Базовые параметры
    let maxAngle = 20; 
    let maxOffset = 40; 
    let overlap = -0.6; 
    
    // Масштаб: если карт больше 10, начинаем их уменьшать
    let scaleFactor = 1;

    if (count > 10) {
        // Уменьшаем угол и сдвиг
        maxAngle = Math.max(10, 20 - (count - 10) * 1); 
        maxOffset = Math.max(15, 40 - (count - 10) * 2);
        
        // Наложение ограничиваем, чтобы не было "радуги"
        overlap = -0.6 - (count - 10) * 0.3; 
        
        // Если карт больше 14, уменьшаем их визуально
        if (count > 14) {
            scaleFactor = Math.max(0.7, 1 - (count - 14) * 0.05);
        }
    }

        cards.forEach((card, index) => {
        const pos = count === 1 ? 0 : (index / (count - 1)) * 2 - 1;
        
        const angle = pos * maxAngle;
        const offsetY = Math.abs(pos) * maxOffset;
        
        // Применяем трансформацию с учетом масштаба
        card.style.transform = `rotate(${angle}deg) translateY(${offsetY}px) scale(${scaleFactor})`;
        card.style.margin = `0 ${overlap}vw`;
        card.style.zIndex = index;

        // Убираем багованные события
        card.onmouseenter = null;
        card.onmouseleave = null;

        // Клик для поднятия и авто-возврата
        card.onclick = (e) => {
            // Опускаем все остальные карты (на всякий случай)
            cards.forEach(c => {
                if (c !== card) {
                    c.classList.remove('card-peek');
                    const i = Array.from(cards).indexOf(c);
                    const p = count === 1 ? 0 : (i / (count - 1)) * 2 - 1;
                    c.style.transform = `rotate(${p * maxAngle}deg) translateY(${Math.abs(p) * maxOffset}px) scale(${scaleFactor})`;
                    c.style.zIndex = i;
                }
            });

            // Поднимаем текущую
            card.classList.add('card-peek');
            card.style.transform = `rotate(${angle}deg) translateY(${offsetY - 40}px) scale(${scaleFactor * 1.1})`;
            card.style.zIndex = 100;

            // АВТО-ВОЗВРАТ: через 600 миллисекунд карта сама вернется на место
            setTimeout(() => {
                if (document.body.contains(card)) {
                    card.classList.remove('card-peek');
                    card.style.transform = `rotate(${angle}deg) translateY(${offsetY}px) scale(${scaleFactor})`;
                    card.style.zIndex = index;
                }
            }, 600);
        };
    });
}

// Глобальный клик, чтобы опускать карты, если кликнули мимо руки
document.addEventListener('click', (e) => {
    if (!e.target.closest('#currentPlayerHand')) {
        const container = document.getElementById('currentPlayerHand');
        if (container) {
            container.querySelectorAll('.card').forEach(c => c.classList.remove('card-peek'));
            // Вызываем перерендер (или просто снимаем классы, но перерендер надежнее)
            // Но так как renderGame часто вызывается, можно просто снять классы
        }
    }
});

function renderBottomPlayer(state) {
    const player = getBottomPlayer(state);
    if (!player) return;

    const nameEl = document.getElementById('currentPlayerName');
    if (nameEl) nameEl.textContent = player.name + (player.viewer ? ' (вы)' : '');

    const itemsContainer = document.getElementById('currentPlayerItems');
    if (itemsContainer) {
        const items = player.items || {};
        const itemTypes = ['SWORD', 'ARMOR', 'WAND', 'COIN'];
        const icons = { SWORD: '🗡️', ARMOR: '🛡️', WAND: '🪄', COIN: '🪙' };
        
        let html = '';
        itemTypes.forEach(type => {
            const count = items[type] || 0;
            if (count > 0) {
                html += `
                    <div class="item-circle" data-item="${type}">
                        <div class="item-badge">
                            <span class="item-icon">${icons[type]}</span>
                            <span class="item-count count">${count}</span>
                        </div>
                    </div>
                `;
            }
        });
        itemsContainer.innerHTML = html;
    }

    const pointsEl = document.getElementById('currentPlayerPoints');
    if (pointsEl) pointsEl.textContent = `⭐ ${player.victoryPoints}`;

    // --- ЛИЧНАЯ ЗОНА (БАФФЫ) ---
    const personalContainer = document.getElementById('currentPlayerPersonal');
    if (personalContainer) {
        const cards = player.cardsInFront || [];
        if (cards.length === 0) {
            personalContainer.innerHTML = '';
        } else {
            personalContainer.innerHTML = cards.map(c => {
                let colorClass = 'event'; 
                if (c.type === 'VILLAIN') colorClass = 'villain';
                else if (c.type === 'WOMAN') colorClass = 'woman';
                else if (c.type === 'MAN') colorClass = 'man';
                else if (c.type === 'PLACE') colorClass = 'place';

                // Проверка на картинку
                const inner = isImagePath(c.imageUrl) 
                    ? `<img src="${c.imageUrl}" alt="" class="buff-img" />` 
                    : (c.icon || '🃏');

                return `<div class="buff-circle ${colorClass}" data-card-id="${c.id}" title="${c.name}">
                    ${inner}
                </div>`;
            }).join('');
        }
    }
}

function renderOtherPlayers(state) {
    const container = document.getElementById('opponentsContainer');
    if (!container) return;

    const bottom = getBottomPlayer(state);
    if (!bottom) return;

    const others = state.players.filter(p => p.name !== bottom.name);

    if (others.length === 0) {
        container.innerHTML = '';
        return;
    }

    if (others.length === 1) {
        container.classList.add('single-opponent');
    } else {
        container.classList.remove('single-opponent');
    }

    container.innerHTML = others.map((p, index) => {
        let posClass = 'opp-center';
        if (others.length === 2) {
            posClass = index === 0 ? 'opp-left' : 'opp-right';
        } else if (others.length === 3) {
            if (index === 0) posClass = 'opp-left';
            else if (index === 1) posClass = 'opp-center';
            else posClass = 'opp-right';
        }

        const isCurrent = state.currentPlayer && state.currentPlayer.name === p.name;
        const currentClass = isCurrent ? 'current' : '';
        const handSize = p.handSize != null ? p.handSize : (p.hand || []).length;

        // --- Генерируем веер ---
        let fanHtml = '';
        if (handSize > 0) {
            const maxAngle = 30; // Угол разворота карт внутри веера
            for (let i = 0; i < handSize; i++) {
                const pos = handSize === 1 ? 0 : (i / (handSize - 1)) * 2 - 1;
                const angle = pos * maxAngle;
                 fanHtml += `<div class="card-back" style="transform: rotate(${angle}deg);">🂠</div>`;

            }
        }

        // --- Строка 2: Предметы (все 4) ---
                // --- Строка 2: Предметы (только если > 0) ---
        const items = p.items || {};
        const icons = { SWORD: '🗡️', ARMOR: '🛡️', WAND: '🪄', COIN: '🪙' };
        let itemsHtml = '';
        ['SWORD', 'ARMOR', 'WAND', 'COIN'].forEach(type => {
            const count = items[type] || 0;
            if (count > 0) {
                itemsHtml += `
                    <div class="item-badge">
                        <span>${icons[type]}</span><span class="item-count">${count}</span>
                    </div>
                `;
            }
        });

        // Если предметов нет вообще, делаем пустую строку, чтобы не выводить плашку
        const itemsRowHtml = itemsHtml ? `<div class="opponent-items-row">${itemsHtml}</div>` : '';

        // --- Бафы ---
        const cards = p.cardsInFront || [];
        let buffsHtml = '';
        if (cards.length > 0) {
            buffsHtml = `<div class="opponent-buffs">` + cards.map(c => {
                let colorClass = 'event';
                if (c.type === 'VILLAIN') colorClass = 'villain';
                else if (c.type === 'WOMAN') colorClass = 'woman';
                else if (c.type === 'MAN') colorClass = 'man';
                else if (c.type === 'PLACE') colorClass = 'place';
                
                const inner = isImagePath(c.imageUrl) 
                    ? `<img src="${c.imageUrl}" alt="" class="buff-img" />` 
                    : (c.icon || '🃏');

                return `<div class="buff-circle ${colorClass}" data-card-id="${c.id}">${inner}</div>`;
            }).join('') + `</div>`;
        }

               return `
            <div class="opponent ${posClass} ${currentClass}" data-player-name="${p.name}">
                <!-- Строка 1: Имя и Очки -->
                <div class="opponent-header">
                    <span class="player-name">${p.name}</span>
                    <span class="opponent-stats">⭐ ${p.victoryPoints}</span>
                </div>

                <!-- Строка 2: Предметы (если есть) -->
                ${itemsRowHtml}

                <!-- Строка 3: Веер и Бафы -->
                <div class="opponent-fan-wrapper">
                    <div class="opponent-fan-container">
                        ${fanHtml}
                    </div>
                    ${buffsHtml}
                </div>
            </div>
        `;
    }).join('');
}
function updateCurrentHighlight(state) {
    document.querySelectorAll('.player-zone, .opponent').forEach(z => z.classList.remove('current'));
    
    const gameScreen = document.getElementById('gameScreen');
    if (gameScreen) gameScreen.classList.remove('my-turn');

    const cur = state.currentPlayer;
    if (!cur) return;

    const bottom = getBottomPlayer(state);
    const isMyTurn = bottom && bottom.name === cur.name;

    if (isMyTurn) {
        const el = document.getElementById('currentPlayerZone');
        if (el) el.classList.add('current');
        if (gameScreen) gameScreen.classList.add('my-turn');
    } else {
        const opponentEl = document.querySelector(`.opponent[data-player-name="${cur.name}"]`);
        if (opponentEl) opponentEl.classList.add('current');
    }
}

export function renderPlayers(state) {
    renderBottomPlayer(state);
    renderHand(state);
    renderOtherPlayers(state);
    updateCurrentHighlight(state);
}