// Соответствие подписей на форме и значений enum на бэкенде.

// Renovation (бэк: domain/Renovation.java)
export const RENOVATION = {
  'Без отделки':                  'WITHOUT_RENOVATION',
  'Черновая':                     'ROUGH',
  'Предчистовая «белая коробка»': 'PRE_FINISHING',
  'Чистовая':                     'FINISHED',
  'С ремонтом (отделкой)':        'WITH_REPAIR',
  'С отделкой и мебелью':         'WITH_FURNITURE',
};
export const RENOVATION_LABEL = Object.fromEntries(
  Object.entries(RENOVATION).map(([label, code]) => [code, label])
);

// PurchaseTimeframe (бэк: domain/PurchaseTimeframe.java)
export const PURCHASE_TIMEFRAME = {
  'В ближайшее время':    'ASAP',
  'В ближайший месяц':    'WITHIN_MONTH',
  'В ближайшие 3 месяца': 'WITHIN_3_MONTHS',
  'В ближайшие полгода':  'WITHIN_HALF_YEAR',
};
export const PURCHASE_TIMEFRAME_LABEL = Object.fromEntries(
  Object.entries(PURCHASE_TIMEFRAME).map(([label, code]) => [code, label])
);

// Время до метро: на форме чекбоксы, на бэке одно число «максимум минут пешком» (0 — не важно)
export const METRO_MINUTES = { '5': 5, '5-10': 10, '10-15': 15, '15+': 60 };
export const METRO_VALUE_BY_MINUTES = { 5: '5', 10: '5-10', 15: '10-15', 60: '15+' };

export const EURO_TYPES = ['Евро 1к', 'Евро 2к', 'Евро 3к', 'Евро 4к', 'Евро > 4 комнат'];

// Отделка в форме застройщика — короткие подписи
export const DEV_FINISH_OPTIONS = [
  'Без отделки', 'Черновая', 'Предчистовая', 'Чистовая', 'С ремонтом', 'С отделкой и мебелью',
];
