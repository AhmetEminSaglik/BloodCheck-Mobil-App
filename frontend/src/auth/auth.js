// Oturum bilgisi (JWT + kullanici) localStorage'da tutulur.
const TOKEN_KEY = 'token';
const USER_KEY = 'user';

export const ROLE_ADMIN = 1;
export const ROLE_DOCTOR = 2;
export const ROLE_PATIENT = 3;

export function saveSession(accessToken, userDto) {
  localStorage.setItem(TOKEN_KEY, accessToken);
  localStorage.setItem(USER_KEY, JSON.stringify(userDto));
}

export function getToken() {
  return localStorage.getItem(TOKEN_KEY);
}

export function getUser() {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) return null;
  try {
    return JSON.parse(raw);
  } catch {
    return null;
  }
}

export function isAuthenticated() {
  return Boolean(getToken());
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}
