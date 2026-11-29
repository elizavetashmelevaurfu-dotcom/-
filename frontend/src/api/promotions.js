import { request } from './client';

export const createPromotion = ({ title, description, active = true, residentialComplexId }) =>
  request('POST', '/api/promotions', { title, description, active, residentialComplexId });

/** Активные акции; city необязателен */
export const getPromotions = (city) =>
  request('GET', `/api/promotions${city ? `?city=${encodeURIComponent(city)}` : ''}`);
