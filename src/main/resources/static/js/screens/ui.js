// js/screens/ui.js
import { getCurrentPlayerName } from '../state.js';

export function showScreen(name) {
    document.querySelectorAll('.screen').forEach(el => el.classList.remove('active'));

    const target = document.getElementById(name + 'Screen');
    if (target) target.classList.add('active');
}

export function askName(title, initialError = '') {
    return new Promise(resolve => {
        const modal = document.getElementById('nameModal');
        const titleEl = document.getElementById('nameModalTitle');
        const input = document.getElementById('nameModalInput');
        const errEl = document.getElementById('nameModalError');
        const okBtn = document.getElementById('btnNameModalOk');
        const cancelBtn = document.getElementById('btnNameModalCancel');

        titleEl.textContent = title;
        input.value = getCurrentPlayerName() || '';
        errEl.textContent = initialError;
        modal.style.display = 'flex';
        input.focus();
        input.select();

        function cleanup() {
            modal.style.display = 'none';
            okBtn.removeEventListener('click', onOk);
            cancelBtn.removeEventListener('click', onCancel);
            input.removeEventListener('keydown', onKey);
        }
        function onOk() {
            const name = input.value.trim();
            if (!name) {
                errEl.textContent = 'Введите имя';
                return;
            }
            if (name.length > 30) {
                errEl.textContent = 'Имя слишком длинное (макс. 30)';
                return;
            }
            cleanup();
            resolve(name);
        }
        function onCancel() {
            cleanup();
            resolve(null);
        }
        function onKey(e) {
            if (e.key === 'Enter') onOk();
            if (e.key === 'Escape') onCancel();
        }

        okBtn.addEventListener('click', onOk);
        cancelBtn.addEventListener('click', onCancel);
        input.addEventListener('keydown', onKey);
    });
}

export function escapeHtml(str) {
    if (str == null) return '';
    return String(str)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#39;');
}