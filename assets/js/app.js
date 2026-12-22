/* AURA PWA foundation — interface-only prototype. */
'use strict';
const moduleInfo = {
  study: { symbol: '✳', title: 'AURA Study', description: 'Oral quizzes, topic explanations and revision tools are planned for this space.' },
  talk: { symbol: '◌', title: 'AURA Talk', description: 'A conversational assistant will live here once an AI provider is securely connected.' },
  focus: { symbol: '◷', title: 'AURA Focus', description: 'Timers, reminders and focused work sessions are planned for this space.' },
  music: { symbol: '♫', title: 'AURA Music', description: 'Music controls will be available after a supported music integration is connected.' },
  connect: { symbol: '⌘', title: 'AURA Connect', description: 'Discover and manage integrations here. No external accounts or connectors are connected yet.' },
  profile: { symbol: 'A', title: 'Household profiles', description: 'Individual profiles and secure personal spaces will be added with the authentication and privacy foundation.' },
  settings: { symbol: '⚙', title: 'Settings', description: 'Personalisation, privacy, provider and device settings will be added in later stages.' }
};
const dialog = document.querySelector('#infoDialog');
const dialogTitle = document.querySelector('#dialogTitle');
const dialogDescription = document.querySelector('#dialogDescription');
const dialogSymbol = document.querySelector('#dialogSymbol');
const installButton = document.querySelector('#installButton');
const networkStatus = document.querySelector('#networkStatus');
let deferredInstallPrompt = null;
function openModule(name) {
  const item = moduleInfo[name];
  if (!item || !dialog) return;
  dialogSymbol.textContent = item.symbol;
  dialogTitle.textContent = item.title;
  dialogDescription.textContent = item.description;
  if (typeof dialog.showModal === 'function') dialog.showModal();
  else window.alert(`${item.title}\n\n${item.description}`);
}
document.querySelectorAll('[data-module]').forEach((button) => button.addEventListener('click', () => openModule(button.dataset.module)));
document.querySelector('#profileButton')?.addEventListener('click', () => openModule('profile'));
document.querySelector('#settingsButton')?.addEventListener('click', () => openModule('settings'));
document.querySelector('#dialogClose')?.addEventListener('click', () => dialog?.close());
dialog?.addEventListener('click', (event) => { if (event.target === dialog) dialog.close(); });
dialog?.addEventListener('close', () => document.querySelector('[data-module]')?.focus({ preventScroll: true }));
function updateClock() {
  const now = new Date();
  const clock = document.querySelector('#clock');
  const date = document.querySelector('#dateLabel');
  const greeting = document.querySelector('#welcomeTitle');
  const hour = now.getHours();
  const greetingText = hour < 12 ? 'Good morning' : hour < 17 ? 'Good afternoon' : 'Good evening';
  if (clock) clock.textContent = new Intl.DateTimeFormat(undefined, { hour: '2-digit', minute: '2-digit' }).format(now);
  if (date) date.textContent = new Intl.DateTimeFormat(undefined, { weekday: 'short', day: 'numeric', month: 'short' }).format(now);
  if (greeting) greeting.innerHTML = `${greetingText}<span class="accent">.</span>`;
}
function updateNetworkStatus() {
  if (!networkStatus) return;
  const label = networkStatus.querySelector('span:last-child');
  if (label) label.textContent = navigator.onLine ? 'Demo mode' : 'Offline demo';
  networkStatus.classList.toggle('is-offline', !navigator.onLine);
}
window.addEventListener('online', updateNetworkStatus);
window.addEventListener('offline', updateNetworkStatus);
updateClock(); updateNetworkStatus();
window.setInterval(updateClock, 30_000);
window.addEventListener('beforeinstallprompt', (event) => {
  event.preventDefault(); deferredInstallPrompt = event;
  if (installButton) installButton.hidden = false;
});
installButton?.addEventListener('click', async () => {
  if (!deferredInstallPrompt) return;
  deferredInstallPrompt.prompt(); await deferredInstallPrompt.userChoice;
  deferredInstallPrompt = null; installButton.hidden = true;
});
window.addEventListener('appinstalled', () => { if (installButton) installButton.hidden = true; deferredInstallPrompt = null; });
if ('serviceWorker' in navigator && (location.protocol === 'https:' || location.hostname === 'localhost')) {
  window.addEventListener('load', () => navigator.serviceWorker.register('./sw.js')
    .then(() => console.info('AURA offline app shell registered.'))
    .catch((error) => console.warn('AURA offline support could not be registered:', error.message)));
}