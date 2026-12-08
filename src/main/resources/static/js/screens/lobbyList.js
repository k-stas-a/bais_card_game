// js/screens/lobbyList.js
import {
    createLobby,
    listLobbies,
    joinLobby
} from '../api.js';
import {
    setCurrentPlayerName,
    setPlayerToken,
    setCurrentLobbyId
} from '../state.js';
import { disconnectSocket } from '../socket.js';
import {
    getLobbyListInterval,
    setLobbyListInterval,
    setOnlineMode
} from './state.js';
import { showScreen, askName, escapeHtml } from './ui.js';
import { startLobbyRoomPolling, renderLobbyRoom } from './lobbyRoom.js';

export function startLobbyListPolling() {
    stopLobbyListPolling();
    loadLobbyList();
    setLobbyListInterval(setInterval(loadLobbyList, 3000));
}

export function stopLobbyListPolling() {
    const id = getLobbyListInterval();
    if (id) {
        clearInterval(id);
        setLobbyListInterval(null);
    }
}

export async function loadLobbyList() {
    const container = document.getElementById('lobbyListContainer');
    if (!container) return;
    try {
        const lobbies = await listLobbies();
        if (!lobbies || lobbies.length === 0) {
            container.innerHTML = '<span class="empty">Пока нет открытых игр. Создайте первую!</span>';
            return;
        }
        container.innerHTML = lobbies.map(lobby => `
            <div class="lobby-item" data-lobby-id="${lobby.id}">
                <div class="lobby-item-host">🎩 ${escapeHtml(lobby.hostName)}</div>
                <div class="lobby-item-slots">${lobby.currentPlayers}/${lobby.maxPlayers}</div>
                <button class="btn btn-primary lobby-join-btn"
                        data-lobby-id="${lobby.id}"
                        ${lobby.currentPlayers >= lobby.maxPlayers ? 'disabled' : ''}>
                    ${lobby.currentPlayers >= lobby.maxPlayers ? 'Заполнено' : 'Присоединиться'}
                </button>
            </div>
        `).join('');
    } catch (err) {
        container.innerHTML = `<span class="empty">Ошибка: ${escapeHtml(err.message)}</span>`;
    }
}

export async function handleCreateLobby() {
    let errorText = '';
    while (true) {
        const name = await askName('Введите ваше имя', errorText);
        if (!name) return;
        try {
            const resp = await createLobby(name);
            setCurrentPlayerName(name);
            setPlayerToken(resp.token);
            setCurrentLobbyId(resp.lobby.id);
            stopLobbyListPolling();
            showScreen('lobbyRoom');
            renderLobbyRoom(resp.lobby);
            startLobbyRoomPolling();
            return;
        } catch (err) {
            errorText = err.message;
        }
    }
}

export async function handleJoinLobby(lobbyId) {
    let errorText = '';
    while (true) {
        const name = await askName('Введите ваше имя', errorText);
        if (!name) return;
        try {
            const resp = await joinLobby(lobbyId, name);
            setCurrentPlayerName(name);
            setPlayerToken(resp.token);
            setCurrentLobbyId(lobbyId);
            stopLobbyListPolling();
            showScreen('lobbyRoom');
            renderLobbyRoom(resp.lobby);
            startLobbyRoomPolling();
            return;
        } catch (err) {
            errorText = err.message;
        }
    }
}

export function handleBackToMenuFromList() {
    stopLobbyListPolling();
    setOnlineMode(false);
    disconnectSocket();
    showScreen('menu');
}