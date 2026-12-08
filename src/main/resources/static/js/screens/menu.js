// js/screens/menu.js
import { createGame } from '../api.js';
import { setOnlineMode } from './state.js';
import { showScreen } from './ui.js';
import { startLobbyListPolling } from './lobbyList.js';

export async function handleHotseat() {
    try {
        setOnlineMode(false);
        await createGame();
        showScreen('game');
    } catch (err) {
        alert('Ошибка создания игры: ' + err.message);
    }
}

export function handleOnline() {
    setOnlineMode(true);
    showScreen('lobbyList');
    startLobbyListPolling();
}