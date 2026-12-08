export function addLogEntry(playerName, message) {
    const container = document.getElementById('logContainer');
    if (!container) return;

    const entry = document.createElement('div');
    entry.className = 'log-entry';
    entry.textContent = (playerName ? playerName + ': ' : '') + message;
    container.appendChild(entry);
    container.scrollTop = container.scrollHeight;
}