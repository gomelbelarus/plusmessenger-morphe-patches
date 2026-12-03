# Patches

> Generated from `patches-list.json` — **v1.1.0** (`main`) · **11 patches** across **1 app** · back to [README](README.md)

---

## Plus Messenger (org.telegram.plus)

**Supported versions:** `13.4.3.0`

| Patch | Details |
|---|---|
| **Allow copying** | Разрешает копирование, сохранение и пересылку в защищённых чатах/каналах и в личных и секретных чатах (игнорирует noforwards и запрет копирования). Автор: Айфона нет (4PDA). |
| **Allow screenshots** | Разрешает скриншоты и запись экрана везде: снимает FLAG_SECURE со всех окон (секретные чаты, исчезающие медиа, защищённые каналы, пароль и т.д.). Автор: Айфона нет (4PDA). |
| **Anti-delete** | Вечное анти-удаление (по AntiDelete_PlusMessenger.txt): удалённые собеседником сообщения остаются в чате с красной пометкой «удалено · ». Лимит 3000 ID. Собственное удаление работает как обычно. Автор: Айфона нет (4PDA). |
| **App name Telegram** | Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram». Автор: Айфона нет (4PDA). |
| **Clean AndroidManifest** | Удаляет рекламные разрешения (AD_ID, ACCESS_ADSERVICES_*), библиотеку android.ext.adservices и заменяет API-ключ Google в манифесте. Автор: Айфона нет (4PDA). |
| **Disable self-destruct timer** | Исчезающие (одноразовые / с таймером) фото и видео открываются как обычные медиа: без размытия, без SecretMediaViewer и без запуска таймера самоуничтожения. Автор: Айфона нет (4PDA). |
| **Hide proxy sponsor** | Убирает спонсорский канал, который закрепляет прокси (promo data). Автор: Айфона нет (4PDA). |
| **Hide sponsored messages** | Убирает рекламные (спонсорские) посты в каналах и ботах. Автор: Айфона нет (4PDA). |
| **Hide themes app prompt** | Убирает предложение установить приложение тем Plus Messenger (диалог при запуске и баннер в списке чатов). Автор: Айфона нет (4PDA). |
| **Hide video ads** | Убирает рекламу в видео. Автор: Айфона нет (4PDA). |
| **Replace resources** | Заменяет ресурсы файлами из Resources.zip: иконки (mipmap-*), drawable, colors.xml, assets/localization_ru.bin и assets/audience_network.dex. Автор: Айфона нет (4PDA). |

---
