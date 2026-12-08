// js/screens/state.js
// Общее состояние экранов: режим, интервалы polling.

let onlineMode = false;
let lobbyListIntervalId = null;
let lobbyRoomIntervalId = null;

export function getOnlineMode() { return onlineMode; }
export function setOnlineMode(v) { onlineMode = v; }

export function getLobbyListInterval() { return lobbyListIntervalId; }
export function setLobbyListInterval(id) { lobbyListIntervalId = id; }

export function getLobbyRoomInterval() { return lobbyRoomIntervalId; }
export function setLobbyRoomInterval(id) { lobbyRoomIntervalId = id; }