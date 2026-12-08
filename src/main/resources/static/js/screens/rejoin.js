// js/screens/rejoin.js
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

    const token = getPlayerToken();
    if (!token) {
        clearStoredGameId();
        return false;
    }

    try {
        await fetchState(gameId);
        const state = getGameState();
         if (!state || !state.viewerName || state.finished) {
            clearStoredGameId();
            clearPlayerToken();
            return false;
        }

        setOnlineMode(true);
        showScreen('game');
        connectSocket(gameId);
        console.log('✅ Rejoin: вернулись в игру', gameId);
        return true;
    } catch (err) {
        console.warn('⚠️ Rejoin не удался:', err.message);
        clearStoredGameId();
        clearPlayerToken();
        return false;
    }
}