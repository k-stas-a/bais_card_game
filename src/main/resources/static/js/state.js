// js/state.js

/* ==================================================
   СОСТОЯНИЕ ИГРЫ
   ================================================== */
let gameId = null;
let gameState = null;
let pendingCardId = null;
let selectionActive = false;

/* ==================================================
   СОСТОЯНИЕ ЛОББИ И ИГРОКА
   ================================================== */

const NAME_KEY = 'baisPlayerName';

/* ==================================================
   ИГРА
   ================================================== */
export function setGameState(newState) {
    gameState = newState;
    gameId = newState.id;
    pendingCardId = newState.pendingCardId || null;
}

export function getGameState() {
    return gameState;
}

export function getGameId() {
    return gameId;
}

export function getPendingCardId() {
    return pendingCardId;
}

export function setPendingCardId(id) {
    pendingCardId = id;
}

export function setSelectionActive(value) {
    selectionActive = value;
}

export function getSelectionActive() {
    return selectionActive;
}

/* ==================================================
   ЛОББИ (сохраняется в localStorage)
   ================================================== */
const LOBBY_KEY = 'baisLobbyId';

export function getCurrentLobbyId() {
    try {
        return localStorage.getItem(LOBBY_KEY);
    } catch {
        return null;
    }
}

export function setCurrentLobbyId(id) {
    try {
        if (id) {
            localStorage.setItem(LOBBY_KEY, id);
        } else {
            localStorage.removeItem(LOBBY_KEY);
        }
    } catch {
        // игнорируем
    }
}

/* ==================================================
   ИМЯ ИГРОКА (сохраняется в localStorage)
   ================================================== */
export function getCurrentPlayerName() {
    try {
        return localStorage.getItem(NAME_KEY);
    } catch {
        return null;
    }
}

export function setCurrentPlayerName(name) {
    try {
        if (name) {
            localStorage.setItem(NAME_KEY, name);
        } else {
            localStorage.removeItem(NAME_KEY);
        }
    } catch {
        // localStorage может быть недоступен — игнорируем
    }
}

/* ==================================================
   ТОКЕН ИГРОКА (хранится в localStorage — свой для каждой вкладки)
   ================================================== */
const TOKEN_KEY = 'baisPlayerToken';

export function getPlayerToken() {
    try {
        return localStorage.getItem(TOKEN_KEY);
    } catch {
        return null;
    }
}

export function setPlayerToken(token) {
    try {
        if (token) {
            localStorage.setItem(TOKEN_KEY, token);
        } else {
            localStorage.removeItem(TOKEN_KEY);
        }
    } catch {
        // localStorage может быть недоступен — игнорируем
    }
}

export function clearPlayerToken() {
    try {
        localStorage.removeItem(TOKEN_KEY);
    } catch {
        // игнорируем
    }
}

/* ==================================================
   ID ТЕКУЩЕЙ ИГРЫ (для rejoin после F5)
   ================================================== */
const GAME_ID_KEY = 'baisGameId';

export function getStoredGameId() {
    try {
        return localStorage.getItem(GAME_ID_KEY);
    } catch {
        return null;
    }
}

export function setStoredGameId(gameId) {
    try {
        if (gameId) localStorage.setItem(GAME_ID_KEY, gameId);
        else localStorage.removeItem(GAME_ID_KEY);
    } catch {
        // игнорируем
    }
}

export function clearStoredGameId() {
    try {
        localStorage.removeItem(GAME_ID_KEY);
    } catch {
        // игнорируем
    }
}