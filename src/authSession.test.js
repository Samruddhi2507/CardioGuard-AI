import test from 'node:test';
import assert from 'node:assert/strict';
import { AUTH_TOKEN_KEY, AUTH_USER_KEY, clearAuthSession, hasAuthSession, storeAuthSession } from './authSession.js';

function createStorage(initial = {}) {
  const values = new Map(Object.entries(initial));
  return {
    getItem: key => values.get(key) ?? null,
    setItem: (key, value) => values.set(key, String(value)),
    removeItem: key => values.delete(key),
    has: key => values.has(key),
  };
}

test('logout clears token and user and causes the protected dashboard guard to fail', () => {
  const storage = createStorage({ unrelated: 'keep' });
  const user = { id: 7, name: 'Test User', role: 'PATIENT' };
  const token = 'test-token-only';

  storeAuthSession(user, token, storage);
  assert.equal(hasAuthSession(JSON.parse(storage.getItem(AUTH_USER_KEY)), storage.getItem(AUTH_TOKEN_KEY)), true);

  clearAuthSession(storage);

  assert.equal(storage.getItem(AUTH_USER_KEY), null);
  assert.equal(storage.getItem(AUTH_TOKEN_KEY), null);
  assert.equal(storage.getItem('unrelated'), 'keep');
  assert.equal(hasAuthSession(null, null), false);
});

test('the protected dashboard requires both user and token', () => {
  assert.equal(hasAuthSession({ name: 'Test User' }, null), false);
  assert.equal(hasAuthSession(null, 'test-token-only'), false);
  assert.equal(hasAuthSession({ name: 'Test User' }, 'test-token-only'), true);
});

test('logout clears the authenticated session for every supported role', () => {
  for (const role of ['PATIENT', 'CARDIOLOGIST', 'ADMIN']) {
    const storage = createStorage();
    const user = { id: 8, name: `Test ${role}`, role };
    storeAuthSession(user, `${role.toLowerCase()}-test-token`, storage);

    clearAuthSession(storage);

    assert.equal(storage.getItem(AUTH_USER_KEY), null, `${role} user should be removed`);
    assert.equal(storage.getItem(AUTH_TOKEN_KEY), null, `${role} token should be removed`);
    assert.equal(hasAuthSession(null, null), false, `${role} dashboard should be protected after logout`);
  }
});
