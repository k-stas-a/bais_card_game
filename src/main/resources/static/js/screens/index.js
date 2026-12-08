// js/screens/index.js
import {
    handleHotseat,
    handleOnline
} from './menu.js';
import {
    handleCreateLobby,
    handleJoinLobby,
    handleBackToMenuFromList
} from './lobbyList.js';
import {
    handleStartGame,
    handleLeaveLobby
} from './lobbyRoom.js';

// Реэкспорты для app.js и других потребителей
export { showScreen } from './ui.js';
export { tryRejoin } from './rejoin.js';

export function initScreens() {
    // Меню
    document.getElementById('btnHotseat')?.addEventListener('click', handleHotseat);
    document.getElementById('btnOnline')?.addEventListener('click', handleOnline);

    // --- GitHub ---
const btnGithub = document.getElementById('btnGithub');
btnGithub.addEventListener('click', () => {
    window.open('https://github.com/k-stas-a/bais_card_game.git', '_blank');
});

// --- Правила ---
const rulesModal = document.getElementById('rulesModal');
const btnRules = document.getElementById('btnRules');
const btnRulesClose = document.getElementById('btnRulesClose');

btnRules.addEventListener('click', () => {
    rulesModal.style.display = 'flex';
});
btnRulesClose.addEventListener('click', () => {
    rulesModal.style.display = 'none';
});


    // Список лобби
    document.getElementById('btnCreateLobby')?.addEventListener('click', handleCreateLobby);
    document.getElementById('btnBackToMenuFromList')?.addEventListener('click', handleBackToMenuFromList);

    document.getElementById('lobbyListContainer')?.addEventListener('click', (e) => {
        const btn = e.target.closest('.lobby-join-btn');
        if (!btn || btn.disabled) return;
        const lobbyId = btn.dataset.lobbyId;
        if (lobbyId) handleJoinLobby(lobbyId);
    });

    // Комната лобби
    document.getElementById('btnStartGame')?.addEventListener('click', handleStartGame);
    document.getElementById('btnLeaveLobby')?.addEventListener('click', handleLeaveLobby);

    console.log('✅ Screens инициализированы');
}