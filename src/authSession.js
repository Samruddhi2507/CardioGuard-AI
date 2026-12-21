export const AUTH_USER_KEY = 'cg-user';
export const AUTH_TOKEN_KEY = 'cg-token';

export function storeAuthSession(user, token, storage = globalThis.localStorage) {
  storage.setItem(AUTH_USER_KEY, JSON.stringify(user));
  storage.setItem(AUTH_TOKEN_KEY, token);
}

export function clearAuthSession(storage = globalThis.localStorage) {
  storage.removeItem(AUTH_USER_KEY);
  storage.removeItem(AUTH_TOKEN_KEY);
}

export function hasAuthSession(user, token) {
  return Boolean(user && token);
}
