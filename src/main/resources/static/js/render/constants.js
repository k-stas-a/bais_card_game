export const typeColors = {
    MAN: 'card-man',
    WOMAN: 'card-woman',
    VILLAIN: 'card-villain',
    PLACE: 'card-place',
    EVENT: 'card-event',
    DAY: 'card-event',
    NIGHT: 'card-event'
};

export const typeNames = {
    MAN: 'Путник',
    WOMAN: 'Спутница',
    VILLAIN: 'Лиходей',
    PLACE: 'Здание',
    EVENT: 'Событие',
    DAY: 'Событие',
    NIGHT: 'Событие'
};

export const itemNames = {
    SWORD: 'Меч',
    ARMOR: 'Доспех',
    WAND: 'Посох',
    COIN: 'Золото'
};

export function getTypeName(type) {
    return typeNames[type] || type;
}

export function getItemName(item) {
    return itemNames[item] || item;
}