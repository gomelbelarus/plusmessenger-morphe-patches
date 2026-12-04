# Patches

> Generated from `patches-list.json` — **v1.4.0** (`main`) · **20 patches** across **1 app** · back to [README](README.md)

---

## Plus Messenger (org.telegram.plus)

**Supported versions:** `13.4.3.0`

| Patch | Details |
|---|---|
| **0 Signature Killer** | Удаляет проверку подписи приложения (Signature Killer): хэш подписи всегда сравнивается с пустой строкой, IsClone: True никогда не появляется. Выполняется самым первым. Автор: Айфона нет (4PDA). |
| **Allow copying** | Разрешает копирование, сохранение и пересылку в защищённых чатах/каналах и в личных и секретных чатах (игнорирует noforwards и запрет копирования). Автор: Айфона нет (4PDA). |
| **Allow screenshots** | Разрешает скриншоты и запись экрана везде: снимает FLAG_SECURE со всех окон (секретные чаты, исчезающие медиа, защищённые каналы, пароль и т.д.). Автор: Айфона нет (4PDA). |
| **Anti-delete** | Вечное анти-удаление (по AntiDelete_PlusMessenger.txt): удалённые собеседником сообщения остаются в чате с красной пометкой «удалено · ». Лимит 3000 ID. Собственное удаление работает как обычно. Автор: EgorKon (4PDA). |
| **App name Telegram** | Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram». Автор: Айфона нет (4PDA). |
| **Clean AndroidManifest** | Удаляет рекламные разрешения (AD_ID, ACCESS_ADSERVICES_*), библиотеку android.ext.adservices и заменяет API-ключ Google в манифесте. Автор: Айфона нет (4PDA). |
| **Compress graphics** | Сжимает APK: удаляет дубликаты графики (drawable/mipmap) в ldpi/mdpi/hdpi/xhdpi/xxxhdpi и оставляет только xxhdpi (если xxhdpi нет — один ближайший вариант). Автор: Айфона нет (4PDA). |
| **Disable self-destruct timer** | Исчезающие (одноразовые / с таймером) фото и видео открываются как обычные медиа: без размытия, без SecretMediaViewer и без запуска таймера самоуничтожения. Автор: Айфона нет (4PDA). |
| **Force Russian language** | Принудительно использует русский язык: всегда загружает localization_ru.bin, даже если в настройках выбран украинский (или другой) язык. Автор: Айфона нет (4PDA). |
| **Hide proxy sponsor** | Убирает спонсорский канал, который закрепляет прокси (promo data). Автор: Айфона нет (4PDA). |
| **Hide sponsored messages** | Убирает рекламные (спонсорские) посты в каналах и ботах. Автор: Айфона нет (4PDA). |
| **Hide themes app prompt** | Убирает предложение установить приложение тем Plus Messenger (диалог при запуске и баннер в списке чатов). Автор: Айфона нет (4PDA). |
| **Hide video ads** | Убирает рекламу в видео. Автор: Айфона нет (4PDA). |
| **Remove Plus channel link** | Удаляет ссылку https://t.me/plusmsgr и вызов строки «ChannelLink» в j0a.q(), а также саму строку ChannelLink из strings.xml и public.xml. Автор: Айфона нет (4PDA). |
| **Remove ads menu item** | Удаляет из меню настроек пункт «Реклама» (рекламный экран). Автор: Айфона нет (4PDA). |
| **Remove themes house ad** | В op2: «OnHouseNativeAdClicked» → "", удалены ссылка на Google Play и пакет es.rafalense.telegram.themes; нажатие на рекламу тем ничего не делает. Автор: Айфона нет (4PDA). |
| **Replace resources** | Заменяет ресурсы файлами из Resources.zip: иконки (mipmap-*), drawable, colors.xml, assets/localization_ru.bin и assets/audience_network.dex. Автор: Айфона нет (4PDA). |
| **Support link DroidModded** | Заменяет ссылку на группу Plus (https://t.me/+uufT4kle-OU0ZTJk) на https://t.me/DroidModded. Автор: Айфона нет (4PDA). |
| **Theme editor blue color** | Подсказка HEX-цвета в редакторе темы (i0): FF009688 (зелёный Plus) → FF2196F3 (синий). Автор: Айфона нет (4PDA). |
| **Удаление мусорных файлов** | Удаляет папки kotlin, com, fabric, META-INF, okhttp3, org, assets/dexopt, служебные файлы в корне APK (*.properties, *.proto, version.txt, builddef.lst, DebugProbesKt.bin и т.д.), конфигурацию рекламных сервисов gma_ad_services_config (res/XrZ.xml) и лишние бинарные файлы локализаций из assets (остаются ru и en). Автор: Айфона нет (4PDA). |

---
