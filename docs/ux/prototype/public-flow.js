const screens = {
  register: document.querySelector('#screen-register'),
  identity: document.querySelector('#screen-identity'),
  chats: document.querySelector('#screen-chats')
};
const progressSteps = [...document.querySelectorAll('.progress-step')];
const registerForm = document.querySelector('#register-form');
const registerError = document.querySelector('#register-error');
const syncId = document.querySelector('#sync-id');
const userHandle = document.querySelector('#user-handle');
const contactResult = document.querySelector('#contact-result');
const contactForm = document.querySelector('#contact-form');
const contactInput = document.querySelector('#contact-id');
const contactError = document.querySelector('#contact-error');
const emptyList = document.querySelector('#empty-list');
const conversationEmpty = document.querySelector('#conversation-empty');
const conversationActive = document.querySelector('#conversation-active');
const messageArea = document.querySelector('#message-area');
const messageForm = document.querySelector('#message-form');
const messageInput = document.querySelector('#message-input');
const messageStatus = document.querySelector('#message-status');
let offline = false;

function showScreen(name, step) {
  Object.entries(screens).forEach(([key, screen]) => { screen.hidden = key !== name; });
  progressSteps.forEach((item) => item.classList.toggle('is-active', item.dataset.step === String(step)));
}

registerForm.addEventListener('submit', (event) => {
  event.preventDefault();
  registerError.hidden = true;
  if (!registerForm.checkValidity()) {
    registerError.textContent = 'Completa los datos para continuar.';
    registerError.hidden = false;
    registerForm.reportValidity();
    return;
  }
  const displayName = new FormData(registerForm).get('displayName').trim();
  const handle = '@' + displayName.toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/[^a-z0-9]+/g, '.').replace(/^\.|\.$/g, '').slice(0, 24);
  userHandle.textContent = handle || '@usuario';
  syncId.textContent = String(Math.floor(1000 + Math.random() * 8999));
  showScreen('identity', 2);
});

document.querySelector('#continue-to-chat').addEventListener('click', () => showScreen('chats', 3));
document.querySelector('#copy-id').addEventListener('click', async () => {
  try { await navigator.clipboard.writeText(syncId.textContent); } catch (_) {}
  const status = document.querySelector('#copy-status');
  status.hidden = false;
  setTimeout(() => { status.hidden = true; }, 1800);
});

function openNewChat() {
  contactForm.hidden = false;
  contactError.hidden = true;
  contactInput.focus();
}

contactForm.addEventListener('submit', (event) => {
  event.preventDefault();
  const query = contactInput.value.trim().toLowerCase();
  if (!/^@[a-z0-9.]{3,24}$/.test(query) && !/^\d{4,8}$/.test(query.replace(/\s/g, ''))) {
    contactError.textContent = 'Escribe un usuario como @laura.mendez o un código de 4 a 8 dígitos.';
    contactError.hidden = false;
    return;
  }
  contactError.hidden = true;
  emptyList.hidden = true;
  contactResult.hidden = false;
  document.querySelector('#open-contact').focus();
});

document.querySelector('#new-chat').addEventListener('click', openNewChat);
document.querySelector('[data-focus-new-chat]').addEventListener('click', openNewChat);
document.querySelector('#open-contact').addEventListener('click', () => {
  conversationEmpty.hidden = true;
  conversationActive.hidden = false;
  messageInput.focus();
});
document.querySelector('#back-to-list').addEventListener('click', () => {
  conversationActive.hidden = true;
  conversationEmpty.hidden = false;
  document.querySelector('#open-contact').focus();
});

messageForm.addEventListener('submit', (event) => {
  event.preventDefault();
  const text = messageInput.value.trim();
  if (!text) return;
  const bubble = document.createElement('div');
  bubble.className = 'message sent';
  bubble.innerHTML = `<p></p><time></time>`;
  bubble.querySelector('p').textContent = text;
  bubble.querySelector('time').textContent = new Date().toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  messageArea.appendChild(bubble);
  messageInput.value = '';
  messageStatus.textContent = offline ? 'Pendiente · se enviará cuando vuelva la conexión.' : 'Enviado · conversación actualizada.';
  messageStatus.className = offline ? 'message-status' : 'message-status success';
  bubble.dataset.pending = offline ? 'true' : 'false';
  messageArea.scrollTop = messageArea.scrollHeight;
});

document.querySelector('#connection-toggle').addEventListener('click', (event) => {
  offline = !offline;
  document.querySelector('#connection-dot').classList.toggle('is-offline', offline);
  document.querySelector('#connection-label').textContent = offline ? 'Sin conexión' : 'Conectado';
  event.currentTarget.textContent = offline ? 'Simular online' : 'Simular offline';
  if (!offline && messageStatus.textContent.startsWith('Pendiente')) messageStatus.textContent = 'Conexión recuperada · mensaje listo para enviar.';
});
