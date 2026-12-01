'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { spawnSync } = require('node:child_process');

test('native widget geometry separates clock, settings and activity at different sizes', () => {
  const root = path.resolve(__dirname, '..');
  const temp = fs.mkdtempSync(path.join(os.tmpdir(), 'sync-widget-layout-'));
  const javaHome = process.env.JAVA_HOME;
  const executable = name => javaHome ? path.join(javaHome, 'bin', name + (process.platform === 'win32' ? '.exe' : '')) : name;
  try {
    const compilation = spawnSync(executable('javac'), ['-d', temp,
      path.join(root, 'android/app/src/main/java/com/barrantesco/syncengine/WidgetLayout.java'),
      path.join(__dirname, 'helpers/WidgetLayoutCheck.java')], { encoding: 'utf8' });
    assert.equal(compilation.status, 0, compilation.stderr || String(compilation.error));
    const check = spawnSync(executable('java'), ['-cp', temp, 'com.barrantesco.syncengine.WidgetLayoutCheck'], { encoding: 'utf8' });
    assert.equal(check.status, 0, check.stderr || String(check.error));
    assert.match(check.stdout, /PASS: 18/);
  } finally {
    fs.rmSync(temp, { recursive: true, force: true });
  }
});
