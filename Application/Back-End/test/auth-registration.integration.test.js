const assert = require('node:assert/strict');
const { randomBytes } = require('node:crypto');
const { once } = require('node:events');
const { test } = require('node:test');
const bcrypt = require('bcrypt');
const { Op } = require('sequelize');
const app = require('../src/index');
const { database } = require('../src/config/environment');
const { connectDB, db } = require('../src/models');

function collectKeys(value, keys = new Set()) {
  if (Array.isArray(value)) {
    value.forEach((item) => collectKeys(item, keys));
  } else if (value && typeof value === 'object') {
    for (const [key, item] of Object.entries(value)) {
      keys.add(key);
      collectKeys(item, keys);
    }
  }
  return keys;
}

function assertNoCredentials(result, secrets = []) {
  const keys = collectKeys(result.body);
  assert.equal(keys.has('password'), false);
  assert.equal(keys.has('passwordHash'), false);
  assert.equal(keys.has('hash'), false);
  assert.doesNotMatch(result.text, /\$2[aby]\$\d{2}\$[./A-Za-z0-9]{53}/);
  for (const secret of secrets) {
    if (secret.length >= 8) assert.equal(result.text.includes(secret), false);
  }
}

function assertValidationError(result, field) {
  assert.equal(result.status, 400);
  assert.equal(result.body.success, false);
  assert.ok(Array.isArray(result.body.errors) && result.body.errors.length > 0);
  assert.ok(result.body.errors.some((issue) => issue.field === field));
  for (const issue of result.body.errors) {
    assert.deepEqual(Object.keys(issue).sort(), ['field', 'message']);
    assert.equal(typeof issue.message, 'string');
    assert.notEqual(issue.message.length, 0);
  }
}

test('kontrak registrasi Mobile pada Express dan MySQL', async (t) => {
  assert.ok(['127.0.0.1', 'localhost'].includes(database.host));
  assert.match(database.name, /_(?:dev|test)$/);

  const prefix = `reg-${randomBytes(6).toString('hex')}`;
  let server;
  t.after(async () => {
    try {
      await db.Account.destroy({
        where: {
          [Op.or]: [
            { username: { [Op.like]: `${prefix}%` } },
            { email: { [Op.like]: `${prefix}%` } },
          ],
        },
      });
    } finally {
      if (server?.listening) await new Promise((resolve) => server.close(resolve));
      await db.sequelize.close();
    }
  });

  await connectDB();
  server = app.listen(0, '127.0.0.1');
  await once(server, 'listening');
  const baseUrl = `http://127.0.0.1:${server.address().port}`;

  async function request(method, route, { body, rawBody, authorization } = {}) {
    const headers = { accept: 'application/json' };
    if (authorization) headers.authorization = `Bearer ${authorization}`;
    let payload;
    if (rawBody !== undefined) {
      headers['content-type'] = 'application/json';
      payload = rawBody;
    } else if (body !== undefined) {
      headers['content-type'] = 'application/json';
      payload = JSON.stringify(body);
    }
    const response = await fetch(`${baseUrl}${route}`, { method, headers, body: payload });
    const text = await response.text();
    return { status: response.status, text, body: JSON.parse(text) };
  }

  function payloadFor(key, overrides = {}) {
    return {
      username: `${prefix}-${key}`,
      email: `${prefix}-${key}@example.test`,
      password: `sandi-${key}-123`,
      ...overrides,
    };
  }

  const base = payloadFor('utama', {
    username: `  ${prefix}-utama  `,
    email: `  ${prefix.toUpperCase()}@Example.TEST  `,
  });
  const normalized = {
    username: `${prefix}-utama`,
    email: `${prefix}@example.test`,
    password: base.password,
  };
  let token;

  await t.test('registrasi sukses menyimpan hash dan akun baru dapat login', async () => {
    const registered = await request('POST', '/api/v1/auth/register', { body: base });
    assert.equal(registered.status, 201);
    assert.deepEqual(Object.keys(registered.body).sort(), ['data', 'message']);
    assert.equal(registered.body.message, 'Registrasi Berhasil');
    assert.deepEqual(Object.keys(registered.body.data).sort(), ['email', 'id', 'username']);
    assert.match(registered.body.data.id, /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/);
    assert.equal(registered.body.data.username, normalized.username);
    assert.equal(registered.body.data.email, normalized.email);
    assertNoCredentials(registered, [base.password]);

    const stored = await db.Account.findByPk(registered.body.data.id);
    assert.ok(stored);
    assert.equal(stored.username, normalized.username);
    assert.equal(stored.email, normalized.email);
    assert.notEqual(stored.password, base.password);
    assert.match(stored.password, /^\$2[aby]\$\d{2}\$/);
    assert.equal(await bcrypt.compare(base.password, stored.password), true);

    const loggedIn = await request('POST', '/api/v1/auth/login', {
      body: { email: ` ${normalized.email.toUpperCase()} `, password: base.password },
    });
    assert.equal(loggedIn.status, 200);
    assert.equal(typeof loggedIn.body.token, 'string');
    assert.equal(loggedIn.body.token.split('.').length, 3);
    assert.deepEqual(Object.keys(loggedIn.body.user).sort(), ['email', 'id', 'username']);
    assert.equal(loggedIn.body.user.id, registered.body.data.id);
    assert.equal(loggedIn.body.user.email, normalized.email);
    assertNoCredentials(loggedIn, [base.password, stored.password]);
    token = loggedIn.body.token;
  });

  await t.test('duplikat email dan username ditolak 409 tanpa membuat akun kedua', async () => {
    const duplicateEmail = payloadFor('duplikat-email', {
      email: ` ${normalized.email.toUpperCase()} `,
    });
    const emailResult = await request('POST', '/api/v1/auth/register', { body: duplicateEmail });
    assert.equal(emailResult.status, 409);
    assert.equal(emailResult.body.success, false);
    assert.equal(emailResult.body.message, 'Email atau username sudah digunakan');
    assertNoCredentials(emailResult, [duplicateEmail.password]);
    assert.equal(await db.Account.count({ where: { email: normalized.email } }), 1);

    const duplicateUsername = payloadFor('duplikat-username', {
      username: ` ${normalized.username.toUpperCase()} `,
    });
    const usernameResult = await request('POST', '/api/v1/auth/register', { body: duplicateUsername });
    assert.equal(usernameResult.status, 409);
    assert.equal(usernameResult.body.success, false);
    assert.equal(usernameResult.body.message, 'Email atau username sudah digunakan');
    assertNoCredentials(usernameResult, [duplicateUsername.password]);
    assert.equal(await db.Account.count({ where: { username: normalized.username } }), 1);
  });

  await t.test('field hilang, tipe salah, dan batas nilai ditolak 400 per field', async () => {
    const cases = [
      { key: 'tanpa-username', overrides: { username: undefined }, field: 'username' },
      { key: 'tanpa-email', overrides: { email: undefined }, field: 'email' },
      { key: 'tanpa-password', overrides: { password: undefined }, field: 'password' },
      { key: 'username-angka', overrides: { username: 123 }, field: 'username' },
      { key: 'email-angka', overrides: { email: 123 }, field: 'email' },
      { key: 'password-angka', overrides: { password: 123 }, field: 'password' },
      { key: 'username-null', overrides: { username: null }, field: 'username' },
      { key: 'email-null', overrides: { email: null }, field: 'email' },
      { key: 'password-null', overrides: { password: null }, field: 'password' },
      { key: 'username-pendek', overrides: { username: 'ab' }, field: 'username' },
      { key: 'username-panjang', overrides: { username: 'a'.repeat(256) }, field: 'username' },
      { key: 'username-spasi', overrides: { username: `${prefix}-spasi dalam` }, field: 'username' },
      { key: 'username-tab', overrides: { username: `${prefix}-tab\tdalam` }, field: 'username' },
      { key: 'email-salah', overrides: { email: 'bukan-email' }, field: 'email' },
      { key: 'email-spasi', overrides: { email: `${prefix}-spasi @example.test` }, field: 'email' },
      { key: 'email-panjang', overrides: { email: `${'a'.repeat(243)}@example.test` }, field: 'email' },
      { key: 'password-pendek', overrides: { password: '1234567' }, field: 'password' },
      { key: 'password-panjang', overrides: { password: 'a'.repeat(73) }, field: 'password' },
    ];

    for (const scenario of cases) {
      const value = payloadFor(scenario.key);
      for (const [name, override] of Object.entries(scenario.overrides)) {
        if (override === undefined) delete value[name];
        else value[name] = override;
      }
      const result = await request('POST', '/api/v1/auth/register', { body: value });
      assertValidationError(result, scenario.field);
      assertNoCredentials(result, [String(value.password || '')]);
    }
  });

  await t.test('body JSON rusak ditolak 400 dengan field body', async () => {
    const secret = 'rahasia-yang-tidak-boleh-bocor';
    const malformed = `{"username":"rusak","email":"rusak@example.test","password":"${secret}",`;
    const result = await request('POST', '/api/v1/auth/register', { rawBody: malformed });
    assertValidationError(result, 'body');
    assert.equal(result.body.message, 'Body JSON tidak valid');
    assertNoCredentials(result, [secret]);

    for (const rawBody of ['null', '"teks"', '123', 'true']) {
      const primitive = await request('POST', '/api/v1/auth/register', { rawBody });
      assertValidationError(primitive, 'body');
      assert.equal(primitive.body.message, 'Body JSON tidak valid');
    }

    const arrayBody = await request('POST', '/api/v1/auth/register', { body: [] });
    assertValidationError(arrayBody, 'username');
    assertValidationError(arrayBody, 'email');
    assertValidationError(arrayBody, 'password');
  });

  await t.test('batas password dihitung dalam byte UTF-8 dan email dibatasi 255 karakter', async () => {
    const sixBytes = payloadFor('byte-enam', { password: '密碼' });
    assertValidationError(
      await request('POST', '/api/v1/auth/register', { body: sixBytes }),
      'password',
    );

    const accepted = [
      ['byte-sembilan', '密碼強', 9],
      ['byte-delapan', 'é'.repeat(4), 8],
      ['byte-tujuhpuluh-dua', '😀'.repeat(18), 72],
    ];
    for (const [key, password, bytes] of accepted) {
      assert.equal(Buffer.byteLength(password, 'utf8'), bytes);
      const result = await request('POST', '/api/v1/auth/register', {
        body: payloadFor(key, { password }),
      });
      assert.equal(result.status, 201);
      const stored = await db.Account.findByPk(result.body.data.id);
      assert.equal(await bcrypt.compare(password, stored.password), true);
      assertNoCredentials(result, [password]);
    }

    const seventySixBytes = payloadFor('byte-tujuhpuluh-enam', { password: '😀'.repeat(19) });
    assertValidationError(
      await request('POST', '/api/v1/auth/register', { body: seventySixBytes }),
      'password',
    );
    const seventyThreeBytes = payloadFor('byte-tujuhpuluh-tiga', { password: 'a'.repeat(73) });
    assertValidationError(
      await request('POST', '/api/v1/auth/register', { body: seventyThreeBytes }),
      'password',
    );

    const longEmails = [
      ['email-254', `${'a'.repeat(64)}@${'b'.repeat(63)}.${'c'.repeat(63)}.${'d'.repeat(61)}`],
      ['email-255', `${'a'.repeat(242)}@example.test`],
    ];
    for (const [key, email] of longEmails) {
      assert.equal(email.length, key === 'email-254' ? 254 : 255);
      const longEmail = await request('POST', '/api/v1/auth/register', {
        body: payloadFor(key, { email }),
      });
      assert.equal(longEmail.status, 201);
      assert.equal(longEmail.body.data.email, email);
    }
  });

  await t.test('login tetap menerima kata sandi non-kosong lalu menolak kredensial salah', async () => {
    const shortWrong = await request('POST', '/api/v1/auth/login', {
      body: { email: normalized.email, password: 'x' },
    });
    assert.equal(shortWrong.status, 401);
    assert.equal(shortWrong.body.success, false);
    assertNoCredentials(shortWrong, ['x']);
  });

  await t.test('dua registrasi serentak menghasilkan tepat satu 201 dan satu 409', async () => {
    const race = payloadFor('serentak');
    const [first, second] = await Promise.all([
      request('POST', '/api/v1/auth/register', { body: race }),
      request('POST', '/api/v1/auth/register', { body: race }),
    ]);
    assert.deepEqual([first.status, second.status].sort(), [201, 409]);
    const winner = first.status === 201 ? first : second;
    const loser = first.status === 201 ? second : first;
    assert.equal(winner.body.data.email, race.email);
    assertNoCredentials(winner, [race.password]);
    assertNoCredentials(loser, [race.password]);

    const matching = await db.Account.findAll({ where: { email: race.email } });
    assert.equal(matching.length, 1);
    assert.equal(await bcrypt.compare(race.password, matching[0].password), true);

    const loggedIn = await request('POST', '/api/v1/auth/login', {
      body: { email: race.email, password: race.password },
    });
    assert.equal(loggedIn.status, 200);
    assert.equal(loggedIn.body.user.email, race.email);
    assertNoCredentials(loggedIn, [race.password, matching[0].password]);
  });

  await t.test('token registrasi tetap membuka katalog', async () => {
    const catalog = await request('GET', '/api/v1/hewan', { authorization: token });
    assert.equal(catalog.status, 200);
    assert.ok(Array.isArray(catalog.body.data));
    assertNoCredentials(catalog);
  });
});
