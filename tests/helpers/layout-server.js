'use strict';

const fs = require('node:fs');
const path = require('node:path');
const os = require('node:os');
const vm = require('node:vm');
const http = require('node:http');
const { createRequire } = require('node:module');
const express = require('express');
const isolatedDb = require('./isolated-db');

async function startLayoutServer(port = 0) {
  const root = path.resolve(__dirname, '../..');
  const temp = fs.mkdtempSync(path.join(os.tmpdir(), 'sync-layout-'));
  const users = [
    { syncId: 'SYNC-1001', username: 'layout', formattedName: 'SYNC-1001 - Prueba visual', cleanDisplayName: 'Prueba visual' },
    { syncId: 'SYNC-1002', username: 'contact', formattedName: 'SYNC-1002 - Contacto con nombre largo para comprobar el espacio', cleanDisplayName: 'Contacto con nombre largo para comprobar el espacio' }
  ];
  const db = isolatedDb(root, temp, users);
  await db.saveTextMessage('SYNC-1002', 'SYNC-1001', 'Revisemos la distribución de la conversación y sus herramientas.');
  await db.saveTextMessage('SYNC-1001', 'SYNC-1002', 'Cada apartado necesita su propio espacio.');
  const realRequire = createRequire(path.join(root, 'server.js'));
  let server;
  const fixtureExpress = () => {
    const app = express();
    app.get('/', (req, res) => {
      const html = fs.readFileSync(path.join(root, 'public/index.html'), 'utf8')
        .replace(/<script src="https:\/\/cdn\.socket\.io\/[^>]+><\/script>/, '<script src="/socket.io/socket.io.js"></script>')
        .replace(/<link[^>]+https:\/\/fonts\.[^>]+>/g, '')
        .replace("navigator.serviceWorker.register('/sw.js').catch(() => {});", '');
      res.type('html').send(html);
    });
    app.get('/__layout-checks.js', (req, res) => res.sendFile(path.join(__dirname, 'layout-checks.js')));
    app.use(express.static(path.join(root, 'public'), { index: false }));
    return app;
  };
  Object.assign(fixtureExpress, express);
  const context = {
    __dirname: temp,
    process: { env: { NODE_ENV: 'test', PUBSUB_ENABLED: 'false', UPLOADS_DIR: path.join(temp, 'uploads') } },
    console: { log() {}, warn() {}, error() {} },
    Buffer, URL, AbortController, AbortSignal, fetch, setTimeout, clearTimeout, setInterval, clearInterval, setImmediate,
    require(name) {
      if (name === 'dotenv') return { config() {} };
      if (name === './db') return db;
      if (name === 'express') return fixtureExpress;
      if (name === 'selfsigned') return { generate: async () => null };
      if (name === 'http') return { createServer(app) { server = http.createServer(app); server.listen = () => server; return server; } };
      return realRequire(name);
    }
  };
  vm.runInNewContext(fs.readFileSync(path.join(root, 'server.js'), 'utf8') + '\nglobalThis.fixtureIo = io; globalThis.fixtureOrigins = allowedOrigins;', context);
  await new Promise(resolve => http.Server.prototype.listen.call(server, port, '127.0.0.1', resolve));
  const base = 'http://127.0.0.1:' + server.address().port;
  context.fixtureOrigins.add(base);
  return {
    base, db, token: isolatedDb.tokenFor('layout'),
    async close() {
      await new Promise(resolve => context.fixtureIo.close(resolve));
      await db.writeDb(db.testData);
      fs.rmSync(temp, { recursive: true, force: true });
    }
  };
}

module.exports = startLayoutServer;
if (require.main === module) {
  startLayoutServer(5599).then(fixture => {
    console.log('Local isolated visual fixture: ' + fixture.base);
    for (const signal of ['SIGINT', 'SIGTERM']) process.on(signal, async () => { await fixture.close(); process.exit(0); });
  }).catch(error => { console.error(error); process.exitCode = 1; });
}
