// js/socket.js

import { getPlayerToken, setGameState } from './state.js';
import { renderGame, addLogEntry } from './render/index.js';

let client = null;
let currentGameId = null;
let connected = false;

/**
 * Подключён ли WebSocket прямо сейчас.
 * Используется как маркер «мы в онлайне» — если да, действия идут в WS.
 */
export function isSocketConnected() {
    return connected && client !== null && client.connected === true;
}

/**
 * Отправить действие на сервер через WS.
 * @param {string} destination — путь БЕЗ префикса /app (например, "/game/game-1/draw")
 * @param {object|null} payload — тело (объект) или null
 * @returns {boolean} — true, если отправлено; false, если соединения нет
 */
export function sendAction(destination, payload) {
    if (!isSocketConnected()) {
        console.warn('WS не подключён, действие не отправлено:', destination);
        return false;
    }
    client.publish({
        destination: '/app' + destination,
        body: JSON.stringify(payload || {})
    });
    return true;
}

/**
 * Подключиться к WebSocket для конкретной игры.
 * @param {string} gameId
 */
export function connectSocket(gameId) {
    if (!gameId) return;

    // если уже подключены к этой игре — не пересоздаём
    if (client && client.active && currentGameId === gameId) return;

    disconnectSocket();
    currentGameId = gameId;

    const token = getPlayerToken();
    if (!token) {
        console.warn('Нет токена — WebSocket не подключаем');
        return;
    }

    client = new window.StompJs.Client({
//         brokerURL: 'ws://localhost:8080/ws',
       brokerURL: (window.location.protocol === 'https:' ? 'wss://' : 'ws://') + window.location.host + '/ws',
        connectHeaders: {
            'X-Player-Token': token
        },
        reconnectDelay: 5000,
        debug: function () {
            // console.log('[STOMP]', str);  // включи, если нужно отладить
        }
    });

    client.onConnect = function () {
        console.log('✅ WebSocket подключён');
        connected = true;

        // 1. Состояние игры (личный DTO)
        let renderScheduled = false;
        client.subscribe('/user/queue/game/' + gameId, function (message) {
            try {
                const dto = JSON.parse(message.body);
                setGameState(dto);
                
                if (!renderScheduled) {
                    renderScheduled = true;
                    requestAnimationFrame(() => {
                        renderGame();
                        renderScheduled = false;
                    });
                }
            } catch (e) {
                console.error('Ошибка обработки WS-состояния:', e);
            }
        });

        // 2. Логи (общие для всех игроков)
        client.subscribe('/user/queue/logs/' + gameId, function (message) {
            try {
                const data = JSON.parse(message.body);
                if (data && data.text) {
                    addLogEntry(null, data.text);
                }
            } catch (e) {
                console.error('Ошибка обработки WS-лога:', e);
            }
        });

        // 3. Ошибки действий
        client.subscribe('/user/queue/errors', function (message) {
            try {
                const data = JSON.parse(message.body);
                const msg = (data && data.message) ? data.message : 'Неизвестная ошибка';
                alert('Ошибка: ' + msg);
            } catch (e) {
                console.error('Ошибка обработки WS-ошибки:', e);
            }
        });
    };

    client.onStompError = function (frame) {
        console.error('STOMP error:', frame.headers['message'], frame.body);
    };

    client.onWebSocketClose = function () {
        console.log('⚠️ WebSocket закрыт, переподключение через 5 сек');
        connected = false;
    };

    client.activate();
}

/**
 * Отключиться от WebSocket.
 */
export function disconnectSocket() {
    if (client) {
        try { client.deactivate(); } catch (e) { /* ignore */ }
        client = null;
    }
    connected = false;
    currentGameId = null;
}