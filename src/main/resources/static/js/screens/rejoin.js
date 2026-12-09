import { fetchState } from '../api.js';
import {
    getPlayerToken,
    getStoredGameId,
    getGameState,
    clearStoredGameId,
    clearPlayerToken
} from '../state.js';
import { connectSocket } from '../socket.js';
import { setOnlineMode } from './state.js';
import { showScreen } from './ui.js';

export async function tryRejoin() {
    const gameId = getStoredGameId();
    if (!gameId) return false;

    try {
        // Пытаемся загрузить игру (с токеном или без)
        await fetchState(gameId);
        const state = getGameState();

        // Если игры нет или она уже завершена
        if (!state || state.finished) {
            clearStoredGameId();
            clearPlayerToken();
            return false;
        }

        // Если есть токен — это онлайн, подключаем WebSocket
        if (getPlayerToken()) {
            setOnlineMode(true);
            connectSocket(gameId);
        } else {
            // Если токена нет — это хот-сит
            setOnlineMode(false);
        }

        showScreen('game');
        console.log('✅ Rejoin: вернулись в игру', gameId);
        return true;
    } catch (err) {
        console.warn('⚠️ Rejoin не удался:', err.message);
        clearStoredGameId();
        clearPlayerToken();
        return false;
    }
}