// src/pages/AnketyPage.js
import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import { getAnketyFeed } from '../api/anketa';
import { getSentOffers, markOfferSent } from '../api/storage';
import s from './AnketyPage.module.css';

export default function AnketyPage({ onBack, onLogoClick, onGoMyJK, onGoAnkety, onGoLeads }) {
  const [raw, setRaw]         = useState([]);
  const [sent, setSent]       = useState(() => getSentOffers());
  const [loading, setLoading] = useState(true);
  const [error, setError]     = useState(null);

  useEffect(() => {
    let cancelled = false;
    getAnketyFeed()
      .then(list => { if (!cancelled) setRaw(list || []); })
      .catch(e => { if (!cancelled) setError(e.message); })
      .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, []);

  const ankety = raw.map(q => {
    const isSent = !!sent[q.id];
    return {
      id:       q.id,
      num:      q.id,
      name:     q.name || '',
      city:     q.cities?.[0] || '',
      aptType:  (q.apartmentTypes || []).join(', '),
      area:     q.minArea ? `${q.minArea}–${q.maxArea} м²` : '',
      budget:   q.maxPrice ? `${Number(q.minPrice || 0).toLocaleString('ru')}–${Number(q.maxPrice).toLocaleString('ru')} ₽` : '',
      finance:  q.financeTools?.[0] || '',
      delivery: q.minCompletionYear ? `Срок сдачи: ${q.minCompletionYear}–${q.maxCompletionYear}` : '',
      status:   isSent ? 'Отправлено предложение' : 'Не просмотрено',
    };
  });

  const handleSendOffer = (id) => {
    markOfferSent(id);
    setSent(getSentOffers());
  };

  return (
    <div className={s.page}>
      <Navbar
        onLogoClick={onLogoClick}
        onGoMyJK={onGoMyJK}
        onGoAnkety={onGoAnkety}
        onGoLeads={onGoLeads}
      />
      <div className={s.inner}>
        <h1 className={s.title}>Анкеты</h1>

        {loading && <p className={s.empty}>Загрузка...</p>}
        {error && <p className={s.empty}>⚠ {error}</p>}

        {!loading && !error && ankety.length === 0 && (
          <p className={s.empty}>
            Пока нет анкет от клиентов.
          </p>
        )}

        <div className={s.list}>
          {ankety.map(a => (
            <div key={a.id} className={s.card}>
              <div className={s.cardHeader}>
                <div className={s.cardNum}>
                  <span className={s.numBold}>№{a.num}</span>
                  {a.name && <span className={s.numName}>{a.name}</span>}
                </div>
                <span className={
                  a.status === 'Отправлено предложение'
                    ? s.statusSent
                    : s.statusNew
                }>
                  {a.status}
                </span>
              </div>

              {a.status === 'Отправлено предложение' && (
                <div className={s.cardDetails}>
                  {a.city    && <p>{a.city}</p>}
                  {a.delivery && <p>{a.delivery}</p>}
                  {a.aptType && <p>{a.aptType}</p>}
                  {a.area    && <p>{a.area}</p>}
                  {a.budget  && <p>{a.budget}</p>}
                  {a.finance && <p className={s.financeTag}>{a.finance}</p>}
                </div>
              )}

              {a.status !== 'Отправлено предложение' && (
                <div className={s.cardActions}>
                  <button
                    className={s.offerBtn}
                    onClick={() => handleSendOffer(a.id)}
                  >
                    Отправить предложение
                  </button>
                </div>
              )}
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}