import React, { useState, useEffect } from 'react';
import Navbar from '../components/Navbar';
import ChatWarningModal from '../components/ChatWarningModal';
import { getPromotions } from '../api/promotions';
import { getRenderBlob } from '../api/complexes';
import s from './DeveloperOffersPage.module.css';

const CHAT_WARNING_KEY = "chat-warning-accepted";

/** Рендер ЖК: файл защищён токеном, поэтому грузим через fetch и показываем как blob-URL. */
function RenderImage({ complexId, alt, className }) {
  const [src, setSrc] = useState(null);

  useEffect(() => {
    let url = null;
    let cancelled = false;
    getRenderBlob(complexId)
      .then(blob => {
        if (cancelled) return;
        url = URL.createObjectURL(blob);
        setSrc(url);
      })
      .catch(() => { /* нет рендера — просто без картинки */ });
    return () => {
      cancelled = true;
      if (url) URL.revokeObjectURL(url);
    };
  }, [complexId]);

  return src ? <img src={src} alt={alt} className={className} /> : null;
}

export default function DeveloperOffersPage({ onBack, onLogoClick, onGoChat, onGoMyJK, onGoAnkety, onGoLeads }) {
  const [promotions, setPromotions] = useState([]);
  const [loading, setLoading]       = useState(true);
  const [error, setError]           = useState(null);
  const [isWarningOpen, setIsWarningOpen] = useState(false);

  useEffect(() => {
    let cancelled = false;
    getPromotions()
      .then(l => { if (!cancelled) setPromotions(l || []); })
      .catch(e => { if (!cancelled) setError(e.message); })
      .finally(() => { if (!cancelled) setLoading(false); });
    return () => { cancelled = true; };
  }, []);

  const handleGoChat = () => {
    const isAccepted =
      localStorage.getItem(CHAT_WARNING_KEY) === "true";

    if (isAccepted) {
      onGoChat();
      return;
    }

    setIsWarningOpen(true);
  };

  const handleConfirmWarning = () => {
    localStorage.setItem(CHAT_WARNING_KEY, "true");

    setIsWarningOpen(false);
    onGoChat();
  };

  return (
    <>
      <div className={s.page}>
        <Navbar onLogoClick={onLogoClick} onGoMyJK={onGoMyJK} onGoAnkety={onGoAnkety} onGoLeads={onGoLeads} />
        <div className={s.inner}>
          <h1 className={s.pageTitle}>Предложения от застройщиков</h1>

          <div className={s.modalWrap}>
            <div className={s.modal}>
              <button className={s.closeBtn} onClick={onBack}>×</button>

              {loading && <p>Загрузка...</p>}
              {error && <p>⚠ {error}</p>}
              {!loading && !error && promotions.length === 0 && (
                <>
                <p>Пока нет предложений от застройщиков.</p>
                {/* Временная кнопка для тестирования модалки с предупреждением*/}
                  {/* <button
                    type="button"
                    onClick={handleGoChat}
                  >
                    Перейти в чат
                  </button> */}
                </>
              )}

              {promotions.map(p => (
                <div key={p.id} className={s.card}>
                  <div className={s.left}>
                    <h2 className={s.title}>{p.complexName}</h2>
                    {p.hasRender && (
                      <RenderImage complexId={p.complexId} alt={p.complexName} className={s.image} />
                    )}
                  </div>

                  <div className={s.right}>
                    <h3 className={s.status}>{p.title}</h3>
                    <div className={s.info}>
                      <p>г. {p.complexCity}</p>
                      <p>{p.description}</p>
                    </div>
                  </div>
                </div>
              ))}
            </div>

            <div className={s.scrollbarCol}>
              <div className={s.sbTrack}>
                <div className={s.sbThumb} />
              </div>
            </div>
          </div>
        </div>
      </div>

      {isWarningOpen && (
        <ChatWarningModal
          onClose={() => setIsWarningOpen(false)}
          onConfirm={handleConfirmWarning}
        />
      )}
    </>
  );
}
