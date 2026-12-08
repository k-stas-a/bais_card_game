// js/screens/lobbyRoom.js
import {
    getLobby,
    leaveLobby,
    startLobby,
    fetchState
} from '../api.js';
import {
    getCurrentLobbyId,
    getCurrentPlayerName,
    setCurrentLobbyId,
    clearPlayerToken,
    setStoredGameId
} from '../state.js';
import { connectSocket } from '../socket.js';
import {
    getLobbyRoomInterval,
    setLobbyRoomInterval,
    setOnlineMode
} from './state.js';
import { showScreen, escapeHtml } from './ui.js';
import { startLobbyListPolling } from './lobbyList.js';

export function startLobbyRoomPolling() {
    stopLobbyRoomPolling();
    pollLobbyRoom();
    setLobbyRoomInterval(setInterval(pollLobbyRoom, 1000));
}

export function stopLobbyRoomPolling() {
    const id = getLobbyRoomInterval();
    if (id) {
        clearInterval(id);
        setLobbyRoomInterval(null);
    }
}

export async function pollLobbyRoom() {
    const lobbyId = getCurrentLobbyId();
    if (!lobbyId) return;
    try {
        const lobby = await getLobby(lobbyId);
        renderLobbyRoom(lobby);

        if (lobby.status === 'STARTED' && lobby.gameId) {
            stopLobbyRoomPolling();
            await enterGameFromOnline(lobby.gameId);
        }
    } catch (err) {
        stopLobbyRoomPolling();
        setCurrentLobbyId(null);
        showScreen('lobbyList');
        startLobbyListPolling();
    }
}

export function renderLobbyRoom(lobby) {
    document.getElementById('lobbyRoomHost').textContent = lobby.hostName;

    const statusLabels = { WAITING: 'Ожидание', STARTED: 'Игра началась' };
    document.getElementById('lobbyRoomStatus').textContent =
        statusLabels[lobby.status] || lobby.status;

    const myName = getCurrentPlayerName();
    const isHost = myName === lobby.hostName;

    const playersContainer = document.getElementById('lobbyRoomPlayers');
    playersContainer.innerHTML = lobby.players.map(p => `
        <div class="lobby-player ${p === lobby.hostName ? 'is-host' : ''} ${p === myName ? 'is-me' : ''}">
            ${p === lobby.hostName ? '👑 ' : '👤 '}${escapeHtml(p)}
            ${p === myName ? ' <span class="me-mark">(вы)</span>' : ''}
        </div>
    `).join('');

    const startBtn = document.getElementById('btnStartGame');
    if (isHost && lobby.status === 'WAITING') {
        startBtn.style.display = 'inline-block';
        startBtn.disabled = lobby.players.length < 2;
        startBtn.textContent = lobby.players.length < 2
            ? '▶️ Нужно минимум 2 игрока'
            : '▶️ Начать игру';
    } else {
        startBtn.style.display = 'none';
    }
}

export async function handleStartGame() {
    const lobbyId = getCurrentLobbyId();
    if (!lobbyId) return;

    const btn = document.getElementById('btnStartGame');
    btn.disabled = true;

    try {
        await startLobby(lobbyId);
    } catch (err) {
        alert('Не удалось начать игру: ' + err.message);
        btn.disabled = false;
    }
}

export async function handleLeaveLobby() {
    const lobbyId = getCurrentLobbyId();
    if (!lobbyId) return;

    stopLobbyRoomPolling();
    try {
        await leaveLobby(lobbyId);
    } catch (err) {
        console.warn('Ошибка при выходе из лобби:', err);
    }
    clearPlayerToken();
    setCurrentLobbyId(null);
    showScreen('lobbyList');
    startLobbyListPolling();
}

export async function enterGameFromOnline(gameId) {
    try {
        setOnlineMode(true);
        stopLobbyRoomPolling();
        await fetchState(gameId);
        setStoredGameId(gameId);
        showScreen('game');
        connectSocket(gameId);
    } catch (err) {
        alert('Не удалось загрузить игру: ' + err.message);
        showScreen('menu');
    }
}