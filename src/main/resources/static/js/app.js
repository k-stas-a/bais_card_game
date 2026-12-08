// js/app.js
import { initHandlers } from './handlers/index.js';
import { initScreens, tryRejoin, showScreen } from './screens/index.js';

/**
 * Точка входа приложения.
 * 1. Навешивает обработчики.
 * 2. Пробует восстановить игру после F5.
 * 3. Если не удалось — показывает меню.
 */
async function initApp() {
    initHandlers();
    initScreens();

    const rejoined = await tryRejoin();
    if (!rejoined) {
        showScreen('menu');
    }
}

document.addEventListener('DOMContentLoaded', initApp);