import { request } from './client';

/** POST /api/auth/register */
export function register({ userName, email, password }) {
  return request('POST', '/api/auth/register', { username: userName, email, password });
}
