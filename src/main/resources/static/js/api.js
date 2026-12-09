// js/api.js

/* ==================================================
   ИМПОРТЫ И КОНСТАНТЫ
   ================================================== */
import { getGameState, setGameState, getGameId, getPlayerToken, setStoredGameId, clearPlayerToken } from './state.js';
import { renderGame } from './render/index.js';
import { isSocketConnected, sendAction } from './socket.js';

// const API_BASE = 'http://localhost:8080';
const API_BASE = '';

/* ==================================================
   ВСПОМОГАТЕЛЬНОЕ
   ================================================== */

async function extractError(response) {
    try {
        const text = await response.text();
        try {
            const json = JSON.parse(text);
            return json.message || json.error || text;
        } catch {
            return text;
        }
    } catch {
        return 'Неизвестная ошибка';
    }
}

/**
 * Обёртка над fetch, добавляет заголовок X-Player-Token.
 */
async function authFetch(url, options = {}) {
    const token = getPlayerToken();
    const headers = { ...(options.headers || {}) };
    if (token) headers['X-Player-Token'] = token;
    return fetch(url, { ...options, headers });
}

/* ==================================================
   ЛОББИ (REST) — не меняется
   ================================================== */

export async function createLobby(playerName) {
    const response = await fetch(`${API_BASE}/api/lobby`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ playerName })
    });
    if (!response.ok) throw new Error(await extractError(response));
    return await response.json();
}

export async function listLobbies() {
    const response = await fetch(`${API_BASE}/api/lobby`);
    if (!response.ok) throw new Error(await extractError(response));
    return await response.json();
}

export async function getLobby(lobbyId) {
    const response = await fetch(`${API_BASE}/api/lobby/${lobbyId}`);
    if (!response.ok) throw new Error(await extractError(response));
    return await response.json();
}

export async function joinLobby(lobbyId, playerName) {
    const response = await fetch(`${API_BASE}/api/lobby/${lobbyId}/join`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ playerName })
    });
    if (!response.ok) throw new Error(await extractError(response));
    return await response.json();
}

export async function leaveLobby(lobbyId) {
    const response = await authFetch(`${API_BASE}/api/lobby/${lobbyId}/leave`, {
        method: 'POST'
    });
    if (!response.ok) throw new Error(await extractError(response));
}

export async function startLobby(lobbyId) {
    const response = await authFetch(`${API_BASE}/api/lobby/${lobbyId}/start`, {
        method: 'POST'
    });
    if (!response.ok) throw new Error(await extractError(response));
    return await response.json();
}

/* ==================================================
   ИГРА — ЧТЕНИЕ
   ================================================== */

/** Создать hot-seat игру (только hot-seat, всегда REST). */
export async function createGame() {
    const response = await fetch(`${API_BASE}/api/game`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(['Игрок_1', 'Игрок_2', 'Игрок_3', 'Игрок_4'])
    });
    if (!response.ok) throw new Error(await extractError(response));
    const data = await response.json();
    setGameState(data);
     setStoredGameId(data.id);
     clearPlayerToken();
    renderGame();
    return data;
}

/** Получить состояние игры (обычно при входе в онлайн-игру). */
export async function fetchState(explicitGameId) {
    const gameId = explicitGameId || getGameId();
    if (!gameId) return;
    const response = await authFetch(`${API_BASE}/api/game/${gameId}`);
    if (!response.ok) throw new Error(await extractError(response));
    const data = await response.json();
    setGameState(data);
    renderGame();
    return data;
}

/* ==================================================
   ИГРОВЫЕ ДЕЙСТВИЯ
   WS — если подключён. Иначе — REST (hot-seat).
   ================================================== */

/** Фаза 2: пропустить предмет. */
export async function skipItem() {
    const gameId = getGameId();
    if (!gameId) return;

    if (isSocketConnected()) {
        sendAction(`/game/${gameId}/skip-item`);
        return;
    }

    const response = await fetch(`${API_BASE}/api/game/${gameId}/skip-item`, { method: 'POST' });
    if (!response.ok) throw new Error(await extractError(response));
    const data = await response.json();
    setGameState(data);
    renderGame();
    return data;
}

/** Фаза 2: применить эффект предмета. */
export async function applyItemAction(effectId, targetId) {
    const gameId = getGameId();
    if (!gameId) return;

    if (isSocketConnected()) {
        sendAction(`/game/${gameId}/apply-item`, { effectId, targetId });
        return;
    }

    const response = await fetch(`${API_BASE}/api/game/${gameId}/apply-item`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ effectId, targetId })
    });
    if (!response.ok) throw new Error(await extractError(response));
    const data = await response.json();
    setGameState(data);
    renderGame();
    return data;
}

/** Фаза 3: разыграть карту с руки (без целей). */
export async function playCard(cardId) {
    const gameId = getGameId();
    if (!gameId) return;

    if (isSocketConnected()) {
        sendAction(`/game/${gameId}/play-card`, { cardId });
        return;
    }

    const response = await fetch(`${API_BASE}/api/game/${gameId}/play-card`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ cardId })
    });
    if (!response.ok) throw new Error(await extractError(response));
    const data = await response.json();
    setGameState(data);
    renderGame();
    return data;
}

/** Фаза 3: разыграть карту с целями и/или предметом. */
export async function applyCardWithTargets(cardId, targetIds, chosenItem) {
    const gameId = getGameId();
    if (!gameId) return;

    if (isSocketConnected()) {
        sendAction(`/game/${gameId}/play-card`, { cardId, targetIds, chosenItem });
        return;
    }

    const response = await fetch(`${API_BASE}/api/game/${gameId}/play-card`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ cardId, targetIds, chosenItem })
    });
    if (!response.ok) throw new Error(await extractError(response));
    const data = await response.json();
    setGameState(data);
    renderGame();
    return data;
}

/** Завершить ход. */
export async function endTurn() {
    const gameId = getGameId();
    if (!gameId) return;

    if (isSocketConnected()) {
        sendAction(`/game/${gameId}/end-turn`);
        return;
    }

    const response = await fetch(`${API_BASE}/api/game/${gameId}/end-turn`, { method: 'POST' });
    if (!response.ok) throw new Error(await extractError(response));
    const data = await response.json();
    setGameState(data);
    renderGame();
    return data;
}

/* ==================================================
   ЦЕЛИ КАРТ (REST — только чтение)
   ================================================== */

export async function getAvailableActions(gameId) {
    if (!gameId) return null;
    const response = await fetch(`${API_BASE}/api/game/${gameId}/actions`);
    if (!response.ok) throw new Error(await extractError(response));
    return await response.json();
}

export async function getCardTargets(cardId) {
    const gameId = getGameId();
    if (!gameId) return null;
    const response = await fetch(`${API_BASE}/api/game/${gameId}/card-targets/${cardId}`);
    if (!response.ok) throw new Error(await extractError(response));
    return await response.json();
}
/* ==================================================
   Принуждение к концу игры
   ================================================== */
export async function surrenderGame() {
    const gameId = getGameId();
    if (!gameId) return;

    if (isSocketConnected()) {
        sendAction(`/game/${gameId}/surrender`);
        return;
    }

    const response = await fetch(`${API_BASE}/api/game/${gameId}/surrender`, { method: 'POST' });
    if (!response.ok) throw new Error(await extractError(response));
    return await response.json();
}