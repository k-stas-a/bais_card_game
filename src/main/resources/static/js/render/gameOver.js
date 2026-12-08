export function renderGameOver(state) {
    const overlay = document.getElementById('gameOverOverlay');
    if (!overlay) return;

    if (!state.finished) {
        overlay.style.display = 'none';
        return;
    }
    overlay.style.display = 'flex';

    const winnersEl = document.getElementById('gameOverWinners');
    const winnerIds = state.winnerIds || [];
    if (winnerIds.length > 0) {
        winnersEl.innerHTML = `🏆 Победитель${winnerIds.length > 1 ? 'и' : ''}: <strong>${winnerIds.join(', ')}</strong>`;
    } else {
        winnersEl.textContent = 'Победитель не определён';
    }

    const table = document.getElementById('gameOverTable');
    const players = state.players || [];
    const sorted = [...players].sort((a, b) => b.victoryPoints - a.victoryPoints);

    table.innerHTML = `
        <tr><th>Игрок</th><th>Очки</th><th>Предметы</th><th>Карты</th></tr>
        ${sorted.map(p => {
            const itemCount = Object.values(p.items || {}).reduce((s, v) => s + v, 0);
            const isWinner = winnerIds.includes(p.name);
            return `<tr class="${isWinner ? 'winner-row' : ''}">
                <td>${isWinner ? '🏆 ' : ''}${p.name}</td>
                <td>${p.victoryPoints}</td>
                <td>${itemCount}</td>
                <td>${(p.hand || []).length || p.handSize || 0}</td>
            </tr>`;
        }).join('')}
    `;
}