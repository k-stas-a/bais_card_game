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

    // Прячем лоадер сразу, но если запрос длится больше 200мс — показываем
    const loadingScreen = document.getElementById('loadingScreen');
    if (loadingScreen) loadingScreen.classList.remove('active');

    const timer = setTimeout(() => {
        if (loadingScreen) loadingScreen.classList.add('active');
    }, 300);

    const rejoined = await tryRejoin();
    clearTimeout(timer); // Если ответ пришел быстрее 200мс, таймер отменяется

    if (!rejoined) {
        showScreen('menu');
    }
}

document.addEventListener('DOMContentLoaded', initApp);