const assert = require('node:assert/strict');
const { randomBytes } = require('node:crypto');
const { once } = require('node:events');
const { test } = require('node:test');
const app = require('../src/index');
const { database } = require('../src/config/environment');
const { connectDB, db } = require('../src/models');

test('kontrak Express dan MySQL TernakKu', async (t) => {
  assert.ok(['127.0.0.1', 'localhost'].includes(database.host));
  assert.match(database.name, /_(?:dev|test)$/);
  let server;
  let accountId;
  let animalId;
  t.after(async () => {
    try {
      if (animalId) await db.Hewan.destroy({ where: { id: animalId } });
      if (accountId) await db.Account.destroy({ where: { id: accountId } });
    } finally {
      if (server?.listening) await new Promise((resolve) => server.close(resolve));
      await db.sequelize.close();
    }
  });

  await connectDB();
  server = app.listen(0, '127.0.0.1');
  await once(server, 'listening');
  const baseUrl = `http://127.0.0.1:${server.address().port}`;
  const suffix = randomBytes(5).toString('hex');
  const account = {
    username: `api-test-${suffix}`,
    email: `api-test-${suffix}@example.test`,
    password: randomBytes(16).toString('hex'),
  };
  const animal = { nama: `Sapi Uji ${suffix}`, jenis: 'Sapi', harga: 1250000, tanggal_lahir: null };
  let token;

  async function request(method, route, { body, authorization } = {}) {
    const headers = { accept: 'application/json' };
    if (authorization) headers.authorization = `Bearer ${authorization}`;
    if (body !== undefined) headers['content-type'] = 'application/json';
    const response = await fetch(`${baseUrl}${route}`, { method, headers, body: JSON.stringify(body) });
    return { status: response.status, body: await response.json() };
  }

  await t.test('health terhubung ke MySQL', async () => {
    const result = await request('GET', '/health');
    assert.equal(result.status, 200);
    assert.equal(result.body.status, 'UP');
  });

  await t.test('registrasi menyimpan hash dan login mengembalikan token', async () => {
    const registered = await request('POST', '/api/v1/auth/register', { body: account });
    assert.equal(registered.status, 201);
    accountId = registered.body.data.id;
    assert.equal('password' in registered.body.data, false);
    const stored = await db.Account.findByPk(accountId);
    assert.match(stored.password, /^\$2[ab]\$/);
    const duplicate = await request('POST', '/api/v1/auth/register', { body: account });
    assert.equal(duplicate.status, 409);
    const malformed = await request('POST', '/api/v1/auth/login', { body: { email: 'invalid' } });
    assert.equal(malformed.status, 400);
    assert.ok(malformed.body.errors.every((issue) => !('value' in issue)));
    const wrong = await request('POST', '/api/v1/auth/login', {
      body: { email: account.email, password: randomBytes(16).toString('hex') },
    });
    assert.equal(wrong.status, 401);
    const loggedIn = await request('POST', '/api/v1/auth/login', {
      body: { email: ` ${account.email.toUpperCase()} `, password: account.password },
    });
    assert.equal(loggedIn.status, 200);
    assert.equal(loggedIn.body.user.email, account.email);
    assert.equal('password' in loggedIn.body.user, false);
    assert.ok(typeof loggedIn.body.token === 'string' && loggedIn.body.token.length > 0);
    token = loggedIn.body.token;
  });

  await t.test('seluruh operasi katalog meminta autentikasi', async () => {
    for (const [method, route] of [
      ['GET', '/api/v1/hewan'], ['GET', '/api/v1/hewan/1'], ['POST', '/api/v1/hewan'],
      ['PUT', '/api/v1/hewan/1'], ['DELETE', '/api/v1/hewan/1'],
    ]) {
      assert.equal((await request(method, route)).status, 401);
    }
    assert.equal((await request('GET', '/api/v1/hewan', { authorization: 'invalid-token' })).status, 403);
  });

  await t.test('harga, status, tanggal, dan ID yang invalid ditolak', async () => {
    const authorization = token;
    for (const input of [
      { harga: 0 }, { harga: 1.5 }, { status: 'diproses' }, { tanggal_lahir: '2026-02-29' },
    ]) {
      const result = await request('POST', '/api/v1/hewan', { authorization, body: { ...animal, ...input } });
      assert.equal(result.status, 400);
    }
    assert.equal((await request('GET', '/api/v1/hewan/abc', { authorization })).status, 400);
  });

  await t.test('CRUD memperbarui MySQL dan menjaga tanggal nullable', async () => {
    const authorization = token;
    const created = await request('POST', '/api/v1/hewan', { authorization, body: animal });
    assert.equal(created.status, 201);
    animalId = created.body.data.id;
    const route = `/api/v1/hewan/${animalId}`;
    assert.equal(created.body.data.status, 'tersedia');
    assert.equal(created.body.data.tanggal_lahir, null);
    const list = await request('GET', '/api/v1/hewan', { authorization });
    assert.equal(list.status, 200);
    assert.ok(list.body.data.some(({ id }) => id === animalId));
    assert.equal((await request('GET', route, { authorization })).body.data.nama, animal.nama);
    const changed = await request('PUT', route, {
      authorization, body: { status: 'terjual', tanggal_lahir: '2024-02-29' },
    });
    assert.equal(changed.status, 200);
    const persisted = await db.Hewan.findByPk(animalId);
    assert.equal(persisted.status, 'terjual');
    assert.equal(persisted.tanggal_lahir, '2024-02-29');
    const cleared = await request('PUT', route, { authorization, body: { tanggal_lahir: null } });
    assert.equal(cleared.status, 200);
    assert.equal(cleared.body.data.tanggal_lahir, null);
    assert.equal((await request('DELETE', route, { authorization })).status, 200);
    assert.equal(await db.Hewan.findByPk(animalId), null);
    assert.equal((await request('GET', route, { authorization })).status, 404);
    assert.equal((await request('PUT', route, { authorization, body: { harga: 20000 } })).status, 404);
    assert.equal((await request('DELETE', route, { authorization })).status, 404);
  });
});
