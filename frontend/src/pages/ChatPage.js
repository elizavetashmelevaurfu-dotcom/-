import Navbar from "../components/Navbar";
import leftIcon from "../assets/icons/chat/left.svg";
import attachIcon from "../assets/icons/chat/attach.svg";
import happyIcon from "../assets/icons/chat/emoji.svg";
import sentIcon from "../assets/icons/chat/sent.svg";
import s from "./ChatPage.module.css";

export default function ChatPage({
  onBack,
  onLogoClick,
  onGoMyJK,
  onGoAnkety,
  onGoLeads,
}) {
  return (
    <div className={s.page}>
      <Navbar
        onLogoClick={onLogoClick}
        onGoMyJK={onGoMyJK}
        onGoAnkety={onGoAnkety}
        onGoLeads={onGoLeads}
      />

      <main className={s.inner} aria-label="Чат с застройщиком">
        <div className={s.chatWindow}>
          <div className={s.chatPanel}>
            <div className={s.chatTopBar}>
              <button
                type="button"
                className={s.backButton}
                onClick={onBack}
                aria-label="Назад"
              >
                <img src={leftIcon} alt="" />
              </button>
              <h1>ЖК «Петровское»</h1>
            </div>

            <div className={s.chatBody} aria-label="Сообщения" />
          </div>

          <form
            className={s.messageForm}
            onSubmit={(event) => event.preventDefault()}
          >
            <textarea
              className={s.messageInput}
              placeholder="Сообщение"
              aria-label="Сообщение"
              rows={1}
            />

            <div className={s.messageActions}>
              <div className={s.messageTools}>
                <button
                  type="button"
                  className={s.iconButton}
                  aria-label="Добавить эмодзи"
                >
                  <img src={happyIcon} alt="" />
                </button>
                <button
                  type="button"
                  className={s.iconButton}
                  aria-label="Прикрепить файл"
                >
                  <img src={attachIcon} alt="" />
                </button>
              </div>

              <button
                type="submit"
                className={s.iconButton}
                aria-label="Отправить сообщение"
              >
                <img src={sentIcon} alt="" />
              </button>
            </div>
          </form>
        </div>
      </main>
    </div>
  );
}
