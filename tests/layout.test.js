'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const startLayoutServer = require('./helpers/layout-server');
const launchBrowser = require('./helpers/browser');

test('workspace layout, navigation and message sending stay usable across screen sizes', async t => {
  const fixture = await startLayoutServer();
  const temp = fs.mkdtempSync(path.join(process.env.SYNC_TEST_TMP || os.tmpdir(), 'sync-layout-browser-'));
  let browser;
  try {
    browser = await launchBrowser(temp);
    if (!browser) { t.skip('Chromium is unavailable'); return; }
    for (const [width, height] of [[1440, 900], [900, 700], [375, 812], [812, 375]]) {
      const page = await browser.page(fixture.base, fixture.token);
      await page.send('Emulation.setDeviceMetricsOverride', { width, height, deviceScaleFactor: 1, mobile: width <= 768 });
      await page.wait("!document.getElementById('app-container').classList.contains('hidden') && document.querySelector('#contacts-list .contact-item')");
      await page.evaluate(`new Promise((resolve, reject) => { const script = document.createElement('script'); script.src='/__layout-checks.js'; script.onload=resolve; script.onerror=reject; document.head.append(script); })`);
      const checks = await page.evaluate('window.runLayoutChecks()');
      for (const check of checks) assert.equal(check.ok, true, width + '×' + height + ': ' + check.name);
      const themeChecks = await page.evaluate('window.runThemeChecks()');
      for (const check of themeChecks.filter(check => !check.ok)) t.diagnostic(width + '×' + height + ': ' + check.name + ' (' + check.ratio + ')');
      for (const check of themeChecks) assert.equal(check.ok, true, width + '×' + height + ': ' + check.name + ' (' + check.ratio + ')');
    }
  } finally {
    if (browser) await browser.close();
    await fixture.close();
    fs.rmSync(temp, { recursive: true, force: true, maxRetries: 5, retryDelay: 100 });
  }
});
