import { useEffect, useRef } from "react";
import closeIcon from "../assets/icons/close.svg";
import s from "./ChatWarningModal.module.css";

export default function ChatWarningModal({ onConfirm, onClose }) {
  const dialogRef = useRef(null);

  useEffect(() => {
    const dialog = dialogRef.current;

    if (!dialog) return;

    dialog.showModal();

    return () => {
      if (dialog.open) {
        dialog.close();
      }
    };
  }, []);

  return (
    <dialog
      ref={dialogRef}
      className={s.modal}
      onCancel={(event) => {
        event.preventDefault();
        onClose();
      }}
    >
      <button
        type="button"
        className={s.closeButton}
        onClick={onClose}
        aria-label="Закрыть"
      >
        <img src={closeIcon} alt="" />
      </button>

      <div className={s.content}>
        <h2>ВНИМАНИЕ!</h2>

        <p>
          Нажимая кнопку «Перейти в чат», Вы соглашаетесь на отправку сообщений
          и получение ответов от застройщика.
        </p>

        <p>
          Мы против спама, поэтому настоятельно рекомендуем не высылать контакты
          до Вашей полной уверенности в подходящем предложении.
        </p>

        <p>
          Если Вы не уверены, подходит ЖК или нет, рекомендуем ограничиться
          перепиской в нашем встроенном мессенджере, где мы точно гарантируем
          Вашу защиту от спама.
        </p>
      </div>

      <button type="button" className={s.confirmButton} onClick={onConfirm}>
        Перейти в чат
      </button>
    </dialog>
  );
}
