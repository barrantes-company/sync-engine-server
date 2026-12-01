'use strict';

window.runLayoutChecks = async function () {
  const results = [];
  const byId = id => document.getElementById(id);
  const visible = element => element && element.getBoundingClientRect().width > 0 && element.getBoundingClientRect().height > 0 && getComputedStyle(element).visibility !== 'hidden';
  const box = id => byId(id).getBoundingClientRect();
  const check = (name, ok) => results.push({ name, ok: Boolean(ok) });
  const frame = () => new Promise(resolve => setTimeout(resolve, 650));
  const nav = view => document.querySelector('[data-se-view="' + view + '"]').click();
  nav('chats');
  await frame();
  const shell = box('app-container');
  const rail = box('sync-engine-nav-rail');
  const sidebar = box('sidebar-panel');
  check('navigation stays inside shell', rail.left >= shell.left - 1 && rail.right <= shell.right + 1);
  if (innerWidth > 768) {
    const workspace = box('chat-panel-container');
    check('desktop zones do not overlap', rail.right <= sidebar.left + 1 && sidebar.right <= workspace.left + 1);
    check('workspace has useful width', workspace.width >= 280 && workspace.right <= shell.right + 1);
  } else {
    check('list leaves room for bottom navigation', sidebar.bottom <= rail.top + 1);
    check('mobile navigation has at most five destinations', [...document.querySelectorAll('[data-se-view]')].filter(visible).length <= 5);
  }
  nav('profile');
  await frame();
  check('profile does not display a fictitious phone', !byId('input-profile-phone'));
  check('profile omits redundant immutable badge', !byId('edit-profile-modal').textContent.includes('Inmutable'));
  check('profile keeps its original sidebar location', byId('sidebar-panel').contains(byId('edit-profile-modal')));
  const profile = box('edit-profile-modal');
  check('profile stays within its reserved panel', visible(byId('edit-profile-modal')) && profile.left >= sidebar.left - 1 && profile.right <= sidebar.right + 1);
  if (innerWidth > 768) check('profile does not cover the conversation', profile.right <= box('chat-panel-container').left + 1);
  const profileIdRange = document.createRange();
  profileIdRange.selectNodeContents(byId('profile-sync-id'));
  check('profile identifier keeps a readable single line', profileIdRange.getClientRects().length === 1 && box('profile-sync-id').width >= profileIdRange.getBoundingClientRect().width);
  check('identifier copy control reserves only its touch area', box('copy-sync-id-btn').width >= 44 && box('copy-sync-id-btn').width <= 48);
  check('closed settings cannot receive focus', !visible(byId('drawer-settings')));
  byId('close-profile-modal-btn').click();
  await frame();
  check('back from profile restores conversations', !visible(byId('edit-profile-modal')) && document.querySelector('[data-se-view="chats"]').getAttribute('aria-current') === 'page');
  nav('settings');
  await frame();
  const settings = box('drawer-settings');
  check('settings keep their original sidebar location', byId('sidebar-panel').contains(byId('drawer-settings')));
  check('settings stay within their reserved panel', visible(byId('drawer-settings')) && settings.left >= sidebar.left - 1 && settings.right <= sidebar.right + 1);
  document.querySelector('[data-settings-tab="chats"]').click();
  check('settings tabs preserve controls', visible(byId('pane-chats')) && !visible(byId('pane-style')));
  byId('btn-close-settings-drawer').click();
  await frame();
  const contact = byId('contacts-list').querySelector('.contact-item, [data-sync-id]');
  check('real contact is available', Boolean(contact));
  if (contact) {
    contact.click();
    await new Promise(resolve => setTimeout(resolve, 250));
    const timeline = box('chat-messages');
    const composer = box('input-container');
    const header = box('chat-header-bar');
    check('header, messages and composer occupy separate rows', header.bottom <= timeline.top + 1 && timeline.bottom <= composer.top + 1);
    check('composer stays within viewport', composer.bottom <= innerHeight + 1 && composer.left >= -1 && composer.right <= innerWidth + 1);
    check('attachment remains available on small phones', visible(byId('attach-btn')));
    check('header prioritizes the contact name without repeating its identifier', !byId('active-chat-name').textContent.includes('SYNC-1002') && byId('active-chat-name').textContent.includes('Contacto'));
    for (const id of ['active-chat-id', 'active-chat-status']) {
      const range = document.createRange();
      range.selectNodeContents(byId(id));
      const bounds = range.getBoundingClientRect();
      check(id + ' stays readable within the header', bounds.left >= header.left && bounds.right <= header.right && bounds.top >= header.top && bounds.bottom <= header.bottom && bounds.height <= 24);
    }
    byId('toggle-chat-search-btn').click();
    await frame();
    const search = box('chat-search-bar');
    check('search does not cover messages', search.bottom <= box('chat-messages').top + 1);
    check('search fits viewport', search.right <= innerWidth + 1 && byId('chat-search-input').getBoundingClientRect().width >= 60);
    byId('chat-search-close-btn').click();
    byId('chat-textarea').value = 'Mensaje de prueba local de distribución';
    byId('chat-textarea').dispatchEvent(new Event('input', { bubbles: true }));
    byId('chat-form').requestSubmit();
    await new Promise(resolve => setTimeout(resolve, 300));
    check('message send remains functional', byId('chat-messages').textContent.includes('Mensaje de prueba local de distribución'));
    if (innerWidth <= 768) {
      byId('back-to-contacts-btn').click();
      await frame();
      check('mobile back restores list and navigation', visible(byId('sidebar-panel')) && visible(byId('sync-engine-nav-rail')) && !visible(byId('chat-panel-container')));
    }
  }
  check('no horizontal page overflow', document.documentElement.scrollWidth <= innerWidth + 1);
  return results;
};

window.runThemeChecks = async function () {
  const results = [];
  const settleStyle = document.createElement('style');
  settleStyle.textContent = '*,*::before,*::after{transition-duration:0s!important;animation-duration:0s!important;}';
  document.head.append(settleStyle);
  const nav = view => document.querySelector('[data-se-view="' + view + '"]').click();
  const wait = (ms = 100) => new Promise(resolve => setTimeout(resolve, ms));
  const color = value => {
    const numbers = value.match(/[\d.]+/g).map(Number);
    return [numbers[0], numbers[1], numbers[2], numbers[3] ?? 1];
  };
  const over = (front, back) => front.slice(0, 3).map((v, i) => v * front[3] + back[i] * (1 - front[3])).concat(1);
  const luminance = rgb => rgb.slice(0, 3).map(v => v / 255).map(v => v <= 0.04045 ? v / 12.92 : ((v + 0.055) / 1.055) ** 2.4).reduce((sum, v, i) => sum + v * [0.2126, 0.7152, 0.0722][i], 0);
  const inspect = (theme, selector) => {
    document.querySelectorAll(selector).forEach(element => {
      if (!element.getBoundingClientRect().width || !element.textContent.trim() && !element.value && !['TEXTAREA', 'svg'].includes(element.tagName)) return;
      const ancestry = [];
      for (let parent = element; parent; parent = parent.parentElement) ancestry.unshift(parent);
      let background = [255, 255, 255, 1];
      ancestry.forEach(parent => { background = over(color(getComputedStyle(parent).backgroundColor), background); });
      const foreground = over(color(getComputedStyle(element).color), background);
      const a = luminance(foreground), b = luminance(background);
      const ratio = (Math.max(a, b) + 0.05) / (Math.min(a, b) + 0.05);
      results.push({ name: theme + ' contrast ' + (element.id || element.getAttribute('class') || element.tagName), ok: ratio >= 4.5, ratio: Number(ratio.toFixed(2)) });
    });
  };
  const options = [...document.querySelectorAll('[data-interface-theme]')];
  results.push({ name: 'at least six distinct color themes are available', ok: options.length >= 6 });
  for (const option of options) {
    const theme = option.dataset.interfaceTheme;
    nav('settings');
    document.querySelector('[data-settings-tab="style"]').click();
    option.click();
    await wait(320);
    results.push({ name: theme + ' applies and persists selection', ok: document.documentElement.dataset.seTheme === theme && localStorage.getItem('sync-engine-theme') === theme && option.getAttribute('aria-checked') === 'true' });
    inspect(theme, '.interface-theme-option strong, .interface-theme-option small, .settings-group-label, #settings-profile-btn, #settings-profile-btn span');
    document.querySelector('[data-settings-tab="notifs"]').click();
    inspect(theme, '#pane-notifs strong, #pane-notifs small, #pane-notifs button');
    document.getElementById('btn-test-notification').click();
    inspect(theme, '#popup-notifications > div');
    nav('profile');
    inspect(theme, '#edit-profile-modal .wa-field-label, #edit-profile-modal input, #profile-sync-id, #profile-email-display');
    nav('chats');
    document.querySelector('#contacts-list .contact-item').click();
    for (let attempt = 0; attempt < 40 && !document.querySelector('.chat-bubble-received'); attempt++) await wait();
    results.push({ name: theme + ' renders both sides of the conversation', ok: !!document.querySelector('.chat-bubble-received') && !!document.querySelector('.chat-bubble-sent') });
    document.getElementById('chat-textarea').value = 'Comprobar contraste';
    document.getElementById('chat-textarea').dispatchEvent(new Event('input', { bubbles: true }));
    document.getElementById('chat-textarea').focus();
    inspect(theme, '#active-chat-name, #active-chat-id, #active-chat-status, #active-chat-avatar, #chat-textarea, .chat-bubble-inner, .message-footer-bar button, .message-footer-bar button span, #chat-header-bar .header-tool-btn svg, #attach-btn svg, #emoji-btn svg, #send-btn svg');
    for (const [selector, token] of [['#chat-header-bar', '--chat-header-bg'], ['#normal-input-bar', '--search-bg'], ['.chat-bubble-received', '--bubble-incoming-bg'], ['.chat-bubble-sent', '--bubble-outgoing-bg']]) {
      const probe = document.createElement('span');
      probe.style.backgroundColor = getComputedStyle(document.documentElement).getPropertyValue(token);
      document.body.append(probe);
      results.push({ name: theme + ' ' + selector + ' uses its theme surface', ok: getComputedStyle(document.querySelector(selector)).backgroundColor === getComputedStyle(probe).backgroundColor });
      probe.remove();
    }
  }
  nav('settings');
  document.querySelector('[data-settings-tab="style"]').click();
  options[0].click();
  settleStyle.remove();
  return results;
};
