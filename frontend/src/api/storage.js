// Локальные пометки, для которых на бэкенде пока нет эндпоинтов:
//  • «понравился» / «просмотрен» для ЖК застройщика
//  • «предложение отправлено» для анкеты в ленте застройщика
// Ключи — id с бэкенда. Сами анкеты и ЖК хранятся на сервере.

const read = (key) => {
  try { return JSON.parse(localStorage.getItem(key)) || {}; } catch { return {}; }
};
const write = (key, value) => {
  try { localStorage.setItem(key, JSON.stringify(value)); } catch { /* ignore */ }
};

const JK_FLAGS = 'jk_flags';
const OFFERS   = 'offers_sent';

export const getJKFlags = () => read(JK_FLAGS);
export function toggleJKLike(id) {
  const all = read(JK_FLAGS);
  all[id] = { ...all[id], liked: !all[id]?.liked };
  write(JK_FLAGS, all);
}
export function markJKViewed(id) {
  const all = read(JK_FLAGS);
  all[id] = { ...all[id], viewed: true };
  write(JK_FLAGS, all);
}

export const getSentOffers = () => read(OFFERS);
export function markOfferSent(id) {
  const all = read(OFFERS);
  all[id] = true;
  write(OFFERS, all);
}
