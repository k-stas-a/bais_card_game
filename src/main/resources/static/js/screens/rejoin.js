import { fetchState, getLobby } from '../api.js';
import {
    getPlayerToken,
    getStoredGameId,
    getGameState,
    clearStoredGameId,
    clearPlayerToken,
    getCurrentLobbyId,
    setCurrentLobbyId
} from '../state.js';
import { connectSocket } from '../socket.js';
import { setOnlineMode } from './state.js';
import { showScreen } from './ui.js';

export async function tryRejoin() {
        // 1. Проверяем лобби
        const lobbyId = getCurrentLobbyId();
        if (lobbyId) {
            try {
                const { getLobby } = await import('../api.js');
                const { renderLobbyRoom, startLobbyRoomPolling } = await import('./lobbyRoom.js');

                const lobby = await getLobby(lobbyId);

                // Если лобби в статусе STARTED, значит игра уже идет или закончилась.
                // Нам нечего делать в лобби. Очищаем ID лобби и идем проверять игру.
                if (lobby.status === 'STARTED') {
                    setCurrentLobbyId(null);
                } else {
                    showScreen('lobbyRoom');
                    renderLobbyRoom(lobby);
                    startLobbyRoomPolling();
                    return true;
                }
            } catch (e) {
                console.warn('⚠️ Rejoin: лобби не найдено', e.message);
                setCurrentLobbyId(null);
            }
        }

    // 2. Проверяем игру
    const gameId = getStoredGameId();
    if (!gameId) return false;

    try {
        await fetchState(gameId);
        const state = getGameState();

        if (!state || state.finished) {
            clearStoredGameId();
            clearPlayerToken();
            return false;
        }

        if (getPlayerToken()) {
            setOnlineMode(true);
            connectSocket(gameId);
        } else {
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