import { request, upload, fetchBlob } from './client';

/** Состояние формы застройщика → тело POST/PUT /api/complexes */
export function buildComplexPayload(form) {
  const {
    complexName = '', cities = [], metros = [], districts = [],
    apartmentTypes = [], euroFormat = false, euroTypes = [],
    areaMin, areaMax, floorMax, finishes = [], financeTools = [], completionYearFrom,
  } = form;

  return {
    name:                 complexName.trim(),
    city:                 cities[0] || '',          // на бэке у ЖК один город
    metroStations:        metros,
    districts,
    apartmentTypes,
    euroFormats:          euroFormat ? euroTypes : [],
    minArea:              parseInt(areaMin, 10),
    maxArea:              parseInt(areaMax, 10),
    floor:                parseInt(floorMax, 10),   // этажность дома
    renovationTypes:      finishes,
    financialInstruments: financeTools,
    completionYear:       parseInt(completionYearFrom, 10),
    removeRender:         false,
    removePresentation:   false,
  };
}

export const createComplex = (form) => request('POST', '/api/complexes', buildComplexPayload(form));
export const getMyComplexes = () => request('GET', '/api/complexes/my');
export const deleteComplex = (id) => request('DELETE', `/api/complexes/${id}`);

export const uploadRender = (id, file) => upload(`/api/complexes/${id}/render`, file);
export const uploadPresentation = (id, file) => upload(`/api/complexes/${id}/presentation`, file);
export const getRenderBlob = (id) => fetchBlob(`/api/complexes/${id}/render`);
