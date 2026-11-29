const BASE = process.env.REACT_APP_API_URL || '';

const getToken = () => localStorage.getItem('token');

/** Достаём человекочитаемое сообщение из ответа бэка ({status, message}) или из текста. */
async function readError(res) {
  const text = await res.text();
  try {
    const json = JSON.parse(text);
    if (json && json.message) return json.message;
  } catch { /* не JSON */ }
  return text || `Ошибка сервера (HTTP ${res.status})`;
}

async function send(method, path, { body, formData } = {}) {
  const token = getToken();
  const headers = {};
  if (token) headers['Authorization'] = `Bearer ${token}`;
  if (body !== undefined) headers['Content-Type'] = 'application/json';

  let res;
  try {
    res = await fetch(`${BASE}${path}`, {
      method,
      headers,
      ...(formData ? { body: formData } : {}),
      ...(body !== undefined ? { body: JSON.stringify(body) } : {}),
    });
  } catch {
    throw new Error('Не удаётся связаться с сервером. Проверьте, что бэкенд запущен.');
  }

  if (res.status === 401 && token) {
    // токен истёк или недействителен — разлогиниваем, App покажет страницу входа
    localStorage.removeItem('token');
    window.dispatchEvent(new Event('auth:logout'));
    throw new Error('Сессия истекла. Войдите снова.');
  }

  if (!res.ok) throw new Error(await readError(res));
  return res;
}

export async function request(method, path, body) {
  const res = await send(method, path, { body });
  if (res.status === 204) return null;
  const text = await res.text();
  return text ? JSON.parse(text) : null;
}

/** multipart/form-data (загрузка рендера и презентации). Content-Type выставит браузер. */
export async function upload(path, file) {
  const formData = new FormData();
  formData.append('file', file);
  await send('POST', path, { formData });
}

/** Файл, защищённый токеном (<img src> не умеет отправлять Authorization). */
export async function fetchBlob(path) {
  const res = await send('GET', path);
  return res.blob();
}
