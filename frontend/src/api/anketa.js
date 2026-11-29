import { request } from './client';
import {
  RENOVATION, RENOVATION_LABEL, PURCHASE_TIMEFRAME, PURCHASE_TIMEFRAME_LABEL,
  METRO_MINUTES, METRO_VALUE_BY_MINUTES, EURO_TYPES,
} from './enums';

const toInt = (val) => {
  const n = parseInt(val, 10);
  return Number.isNaN(n) ? 0 : n;
};

/** Состояние формы «Моя анкета» → тело POST/PUT /api/questionnaire */
export function buildQuestionnairePayload(form) {
  const {
    name = '', nameVisible = true,
    cities = [], metros = [], districts = [], metroTime = [],
    aptTypes = [], euroFormat = false, euroTypes = [],
    areaMin, areaMax, floorMin, floorMax, finishes = [],
    budgetMin, budgetMax,
    financeTools = [], financeComment = '', monthlyPayment = '',
    purchaseTerm = '', completionYearFrom, completionYearTo, isActive = true,
  } = form;

  const apartmentTypes = [...aptTypes, ...(euroFormat ? euroTypes : [])];

  return {
    name:               name.trim() || null,
    nameVisible,
    cities,
    districts,
    metroStations:      metros,
    maxWalkTimeToMetro: Math.max(0, ...metroTime.map(v => METRO_MINUTES[v] ?? 0)),
    apartmentTypes,
    minArea:            toInt(areaMin),
    maxArea:            toInt(areaMax),
    minFloor:           toInt(floorMin),
    maxFloor:           toInt(floorMax),
    // на бэке отделка одна — берём первую отмеченную
    renovation:         RENOVATION[finishes[0]] ?? null,
    purchaseTimeframe:  PURCHASE_TIMEFRAME[purchaseTerm] ?? null,
    minCompletionYear:  toInt(completionYearFrom),
    maxCompletionYear:  toInt(completionYearTo),
    minPrice:           toInt(budgetMin),
    maxPrice:           toInt(budgetMax),
    financeTools,
    financeComment:     financeComment.trim() || null,
    monthlyPayment:     monthlyPayment === '' ? null : toInt(monthlyPayment),
    active:             isActive,
  };
}

/** Ответ бэка → значения для полей формы (для редактирования существующей анкеты) */
export function questionnaireToForm(q) {
  const types = q.apartmentTypes || [];
  const euro = types.filter(t => EURO_TYPES.includes(t));
  return {
    name:               q.name || '',
    nameVisible:        true,
    cities:             q.cities || [],
    metros:             q.metroStations || [],
    districts:          q.districts || [],
    metroTime:          METRO_VALUE_BY_MINUTES[q.maxWalkTimeToMetro]
                          ? [METRO_VALUE_BY_MINUTES[q.maxWalkTimeToMetro]] : [],
    aptTypes:           types.filter(t => !EURO_TYPES.includes(t)),
    euroFormat:         euro.length > 0,
    euroTypes:          euro,
    areaMin:            String(q.minArea ?? ''),
    areaMax:            String(q.maxArea ?? ''),
    floorMin:           q.minFloor ?? 1,
    floorMax:           q.maxFloor ?? 53,
    finishes:           q.renovation ? [RENOVATION_LABEL[q.renovation]].filter(Boolean) : [],
    budgetMin:          q.minPrice ? String(q.minPrice) : '',
    budgetMax:          q.maxPrice ? String(q.maxPrice) : '',
    financeTools:       q.financeTools || [],
    financeComment:     q.financeComment || '',
    monthlyPayment:     q.monthlyPayment ? String(q.monthlyPayment) : '',
    purchaseTerm:       PURCHASE_TIMEFRAME_LABEL[q.purchaseTimeframe] || '',
    completionYearFrom: q.minCompletionYear ?? 2019,
    completionYearTo:   q.maxCompletionYear ?? 2040,
    isActive:           q.active !== false,
  };
}

export const createAnketa    = (form)     => request('POST', '/api/questionnaire', buildQuestionnairePayload(form));
export const updateAnketa    = (id, form) => request('PUT', `/api/questionnaire/${id}`, buildQuestionnairePayload(form));
export const getMyAnkety     = ()         => request('GET', '/api/questionnaire/my');
export const getAnketyFeed   = ()         => request('GET', '/api/questionnaire');
export const deleteAnketa    = (id)       => request('DELETE', `/api/questionnaire/${id}`);
