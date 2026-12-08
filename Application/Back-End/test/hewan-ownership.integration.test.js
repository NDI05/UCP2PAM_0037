const assert = require('node:assert/strict');
const { randomBytes } = require('node:crypto');
const { once } = require('node:events');
const { test } = require('node:test');
const { Op } = require('sequelize');
const app = require('../src/index');
const { database } = require('../src/config/environment');
const { connectDB, db } = require('../src/models');

function jakartaDate(offsetDays = 0) {
  const parts = new Intl.DateTimeFormat('en-US', {
    timeZone: 'Asia/Jakarta',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit'
  }).formatToParts(new Date(Date.now() + offsetDays * 24 * 60 * 60 * 1000));
  const values = Object.fromEntries(parts.map(({ type, value }) => [type, value]));
  return `${values.year}-${values.month}-${values.day}`;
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

test('katalog hewan hanya dapat diakses pemiliknya', async (t) => {
  assert.ok(['127.0.0.1', 'localhost'].includes(database.host));
  assert.match(database.name, /_(?:dev|test)$/);

  const prefix = `ownership-${randomBytes(6).toString('hex')}`;
  let server;
  t.after(async () => {
    try {
      const accounts = await db.Account.findAll({
        where: {
          [Op.or]: [
            { username: { [Op.like]: `${prefix}%` } },
            { email: { [Op.like]: `${prefix}%` } },
          ],
        },
        attributes: ['id'],
      });
      const ids = accounts.map(({ id }) => id);
      if (ids.length) {
        await db.Hewan.destroy({ where: { account_id: { [Op.in]: ids } } });
        await db.Account.destroy({ where: { id: { [Op.in]: ids } } });
      }
    } finally {
      if (server?.listening) await new Promise((resolve) => server.close(resolve));
      await db.sequelize.close();
    }
  });

  await connectDB();
  server = app.listen(0, '127.0.0.1');
  await once(server, 'listening');
  const baseUrl = `http://127.0.0.1:${server.address().port}`;

  async function request(method, route, { body, authorization } = {}) {
    const headers = { accept: 'application/json' };
    if (authorization) headers.authorization = `Bearer ${authorization}`;
    if (body !== undefined) headers['content-type'] = 'application/json';
    const response = await fetch(`${baseUrl}${route}`, {
      method,
      headers,
      body: body === undefined ? undefined : JSON.stringify(body),
    });
    const text = await response.text();
    return { status: response.status, text, body: JSON.parse(text) };
  }

  function credentialsFor(key) {
    return {
      username: `${prefix}-${key}`,
      email: `${prefix}-${key}@example.test`,
      password: `sandi-${key}-${randomBytes(8).toString('hex')}`,
    };
  }

  let accountA;
  let accountB;
  let tokenA;
  let tokenB;
  let animalAId;
  let animalBId;

  function animalFor(key, overrides = {}) {
    return {
      nama: `Ternak ${key} ${prefix}`,
      jenis: 'Sapi',
      harga: 1500000,
      tanggal_lahir: null,
      ...overrides,
    };
  }

  await t.test('registrasi dan login dua akun tetap lulus', async () => {
    const credentialsA = credentialsFor('a');
    const credentialsB = credentialsFor('b');

    const registeredA = await request('POST', '/api/v1/auth/register', { body: credentialsA });
    const registeredB = await request('POST', '/api/v1/auth/register', { body: credentialsB });
    assert.equal(registeredA.status, 201);
    assert.equal(registeredB.status, 201);
    assert.equal('password' in registeredA.body.data, false);
    assert.equal('password' in registeredB.body.data, false);

    accountA = registeredA.body.data;
    accountB = registeredB.body.data;

    const loginA = await request('POST', '/api/v1/auth/login', {
      body: {
        email: ` ${credentialsA.email.toUpperCase()} `,
        password: credentialsA.password,
      },
    });
    const loginB = await request('POST', '/api/v1/auth/login', {
      body: { email: credentialsB.email, password: credentialsB.password },
    });
    assert.equal(loginA.status, 200);
    assert.equal(loginB.status, 200);
    assert.equal(loginA.body.user.id, accountA.id);
    assert.equal(loginB.body.user.id, accountB.id);
    for (const loggedIn of [loginA, loginB]) {
      assert.equal(typeof loggedIn.body.token, 'string');
      assert.equal(loggedIn.body.token.split('.').length, 3);
      assert.equal('password' in loggedIn.body.user, false);
    }

    tokenA = loginA.body.token;
    tokenB = loginB.body.token;
  });

  await t.test('payload account_id dan owner diabaikan saat POST', async () => {
    const result = await request('POST', '/api/v1/hewan', {
      authorization: tokenA,
      body: animalFor('milik-a', {
        account_id: accountB.id,
        owner: accountB.id,
        user_id: accountB.id,
      }),
    });
    assert.equal(result.status, 201);
    animalAId = result.body.data.id;
    assert.equal('account_id' in result.body.data, false);
    assert.equal(result.text.includes(accountB.id), false);

    const stored = await db.Hewan.findByPk(animalAId);
    assert.ok(stored);
    assert.equal(stored.account_id, accountA.id);
  });

  await t.test('daftar hanya memuat hewan milik akun aktif', async () => {
    const created = await request('POST', '/api/v1/hewan', {
      authorization: tokenB,
      body: animalFor('milik-b'),
    });
    assert.equal(created.status, 201);
    animalBId = created.body.data.id;

    const listA = await request('GET', '/api/v1/hewan', { authorization: tokenA });
    const listB = await request('GET', '/api/v1/hewan', { authorization: tokenB });
    assert.equal(listA.status, 200);
    assert.equal(listB.status, 200);
    assert.deepEqual(listA.body.data.map(({ id }) => id), [animalAId]);
    assert.deepEqual(listB.body.data.map(({ id }) => id), [animalBId]);
    for (const item of [...listA.body.data, ...listB.body.data]) {
      assert.equal('account_id' in item, false);
    }

    assert.equal((await request('GET', `/api/v1/hewan/${animalBId}`, {
      authorization: tokenA,
    })).status, 404);
    assert.equal((await request('GET', `/api/v1/hewan/${animalAId}`, {
      authorization: tokenB,
    })).status, 404);
  });

  await t.test('GET, PUT, dan DELETE lintas pemilik menghasilkan 404 dan data A utuh', async () => {
    const before = (await db.Hewan.findByPk(animalAId)).get({ plain: true });
    const route = `/api/v1/hewan/${animalAId}`;

    const getResult = await request('GET', route, { authorization: tokenB });
    assert.equal(getResult.status, 404);
    assert.equal(getResult.body.success, false);
    assert.equal(getResult.body.message, 'Hewan tidak ditemukan');
    assert.equal(getResult.text.includes(accountA.id), false);

    const putResult = await request('PUT', route, {
      authorization: tokenB,
      body: {
        nama: 'Dibajak akun lain',
        harga: 1,
        status: 'terjual',
        tanggal_lahir: null,
        account_id: accountB.id,
      },
    });
    assert.equal(putResult.status, 404);
    assert.equal(putResult.body.message, 'Hewan tidak ditemukan');

    const deleteResult = await request('DELETE', route, { authorization: tokenB });
    assert.equal(deleteResult.status, 404);
    assert.equal(deleteResult.body.message, 'Hewan tidak ditemukan');

    const after = (await db.Hewan.findByPk(animalAId)).get({ plain: true });
    assert.deepEqual(after, before);
    assert.equal(after.account_id, accountA.id);

    const ownerView = await request('GET', route, { authorization: tokenA });
    assert.equal(ownerView.status, 200);
    assert.equal(ownerView.body.data.nama, before.nama);
    assert.equal(ownerView.body.data.status, before.status);
    assert.equal(ownerView.body.data.tanggal_lahir, before.tanggal_lahir);
  });

  await t.test('hari ini dan kemarin diterima, besok ditolak pada field tanggal_lahir', async () => {
    const today = jakartaDate(0);
    const yesterday = jakartaDate(-1);
    const tomorrow = jakartaDate(1);

    for (const [key, value] of [['hari-ini', today], ['kemarin', yesterday], ['kosong', null]]) {
      const result = await request('POST', '/api/v1/hewan', {
        authorization: tokenA,
        body: animalFor(key, { tanggal_lahir: value }),
      });
      assert.equal(result.status, 201);
      assert.equal(result.body.data.tanggal_lahir, value);
    }

    const rejected = await request('POST', '/api/v1/hewan', {
      authorization: tokenA,
      body: animalFor('besok', { tanggal_lahir: tomorrow }),
    });
    assertValidationError(rejected, 'tanggal_lahir');
    assert.match(rejected.body.errors[0].message, /hari ini/);

    const before = await request('GET', `/api/v1/hewan/${animalAId}`, { authorization: tokenA });
    const rejectedUpdate = await request('PUT', `/api/v1/hewan/${animalAId}`, {
      authorization: tokenA,
      body: { tanggal_lahir: tomorrow },
    });
    assertValidationError(rejectedUpdate, 'tanggal_lahir');
    const after = await request('GET', `/api/v1/hewan/${animalAId}`, { authorization: tokenA });
    assert.deepEqual(after.body.data, before.body.data);
  });

  await t.test('format salah dan tanggal kalender yang tidak ada ditolak per field', async () => {
    const invalidDates = [
      '2026-02-29',
      '2026-04-31',
      '2026-13-01',
      '2026-00-10',
      '2026-12-00',
      '2026-2-03',
      '08-12-2026',
      '2026-12-08T00:00:00.000Z',
      '',
      20261208,
      true,
      [],
    ];

    for (const value of invalidDates) {
      const result = await request('POST', '/api/v1/hewan', {
        authorization: tokenA,
        body: animalFor('tanggal-salah', { tanggal_lahir: value }),
      });
      assertValidationError(result, 'tanggal_lahir');
    }

    const updateResult = await request('PUT', `/api/v1/hewan/${animalAId}`, {
      authorization: tokenA,
      body: { tanggal_lahir: '2026-02-30' },
    });
    assertValidationError(updateResult, 'tanggal_lahir');

    const leapDay = await request('POST', '/api/v1/hewan', {
      authorization: tokenA,
      body: animalFor('kabisat', { tanggal_lahir: '2024-02-29' }),
    });
    assert.equal(leapDay.status, 201);
    assert.equal(leapDay.body.data.tanggal_lahir, '2024-02-29');
  });

  await t.test('PUT parsial mempertahankan tanggal, null mengosongkan, dan owner tidak berpindah', async () => {
    const birthDate = jakartaDate(-2);
    const created = await request('POST', '/api/v1/hewan', {
      authorization: tokenA,
      body: animalFor('put-parsial', { tanggal_lahir: birthDate }),
    });
    assert.equal(created.status, 201);
    const id = created.body.data.id;
    const route = `/api/v1/hewan/${id}`;

    const partial = await request('PUT', route, {
      authorization: tokenA,
      body: { harga: 2000000 },
    });
    assert.equal(partial.status, 200);
    assert.equal(partial.body.data.tanggal_lahir, birthDate);
    let stored = await db.Hewan.findByPk(id);
    assert.equal(stored.tanggal_lahir, birthDate);

    const ownerAttempt = await request('PUT', route, {
      authorization: tokenA,
      body: {
        status: 'terjual',
        account_id: accountB.id,
        owner: accountB.id,
      },
    });
    assert.equal(ownerAttempt.status, 200);
    assert.equal(ownerAttempt.body.data.status, 'terjual');
    assert.equal('account_id' in ownerAttempt.body.data, false);
    stored = await db.Hewan.findByPk(id);
    assert.equal(stored.account_id, accountA.id);
    assert.equal(stored.status, 'terjual');
    assert.equal(stored.tanggal_lahir, birthDate);

    const cleared = await request('PUT', route, {
      authorization: tokenA,
      body: { tanggal_lahir: null },
    });
    assert.equal(cleared.status, 200);
    assert.equal(cleared.body.data.tanggal_lahir, null);
    stored = await db.Hewan.findByPk(id);
    assert.equal(stored.tanggal_lahir, null);
  });
});
