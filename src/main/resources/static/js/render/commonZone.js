import { renderCard } from './cards.js';

/* Группировка по id без суффикса: man_smith_1 → man_smith */
function baseId(card) {
    return card.id.replace(/_\d+$/, '');
}

/* Определяем тип CSS-класса по типу карты */
function typeClass(type) {
    switch (type) {
        case 'MAN':     return 'man';
        case 'WOMAN':   return 'woman';
        case 'VILLAIN': return 'villain';
        case 'PLACE':   return 'place';
        case 'EVENT':   return 'event';
        default:        return 'event';
    }
}

/* Группы, которые показываем в общей зоне */
const GROUP_DEFS = [
    { key: 'MAN',   label: 'Путники'   },
    { key: 'WOMAN', label: 'Спутницы'  },
    { key: 'PLACE', label: 'Здания'    }
];

export function renderCommonZone(state) {
    const container = document.querySelector('.common-zone');
    if (!container) return;

    const commonZone = state.commonZone || [];

    // 1. Группируем по типу
    const byType = {};
    for (const def of GROUP_DEFS) byType[def.key] = [];

    for (const card of commonZone) {
        if (byType[card.type]) byType[card.type].push(card);
    }

    // 2. Внутри типа — подстопки по baseId
    let html = '';
    for (const def of GROUP_DEFS) {
        const cards = byType[def.key];
        if (cards.length === 0) continue; // Пропускаем пустые группы

        // Группируем в подстопки по базовому ID (например,  man_smith)
        const stacks = new Map();
        for (const card of cards) {
            const key = card.id.replace(/_\d+$/, ''); // отрезаем _1, _2
            if (!stacks.has(key)) stacks.set(key, []);
            stacks.get(key).push(card);
        }

        // Рисуем подстопки
        let rowHtml = '';
        for (const [, group] of stacks) {
            const top = group[0]; // Берем любую карту из группы для отображения
            const size = group.length;

            rowHtml += `
                <div class="card-wrapper">
                    ${renderCard(top)}
                    ${size > 1 ? `<div class="card-badge">x${size}</div>` : ''}
                </div>
            `;
        }

        html += `
            <div class="card-group">
                <div class="group-row">${rowHtml}</div>
            </div>
        `;
    }

    container.innerHTML = html;
}