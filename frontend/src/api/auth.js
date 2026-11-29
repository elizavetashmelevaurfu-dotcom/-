import { request } from './client';

/** POST /api/auth/login — username может быть именем пользователя или email. */
export async function login(username, password) {
  const data = await request('POST', '/api/auth/login', { username, password });
  localStorage.setItem('token', data.token);
  return data;
}

export function logout() {
  localStorage.removeItem('token');
}

export function isLoggedIn() {
  return !!localStorage.getItem('token');
}
