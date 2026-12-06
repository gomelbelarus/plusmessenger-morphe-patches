# Patches

> Generated from `patches-list.json` — **v2.2.0** (`main`) · **15 patches** across **1 app** · back to [README](README.md)

---

## Plus Messenger (org.telegram.plus)

**Supported versions:** `experimental 13.4.3.0`

| Patch | Details |
|---|---|
| **01 Signature Killer** | Удаляет проверку подписи приложения (Signature Killer): хэш подписи всегда сравнивается с пустой строкой, IsClone: True никогда не появляется. Выполняется самым первым. Автор: Айфона нет (4PDA).7907B891941AХэш подписи не найден в w2a.p()String.contains не найден после хэша подписиLjava/lang/String; |
| **02 Anti-delete** | Вечное анти-удаление (по AntiDelete_PlusMessenger.txt): удалённые собеседником сообщения остаются в чате с красной пометкой «удалено · ». Лимит 3000 ID. Собственное удаление работает как обычно. Автор: EgorKon (4PDA). const/4 v0, 0x1 sput-boolean v0, $ANTI_DELETE_HELPER-&gt;allowDelete:Z |
| **03 Anti-disappearing media** | Сохраняет секретные медиа (фото/видео с таймером) в устройстве после просмотра: callback уничтожения при закрытии проигрывателя пропускается для секретных сообщений.Не найден Lzpb.onAnimationEnd (закрывающая анимация SecretMediaViewer)Lzpb.onAnimationEnd не имеет кодаLjava/lang/Runnable; |
| **04 Anti-screenshot** | Разрешает скриншоты и запись экрана (убирает FLAG_SECURE 0x2000: Window.addFlags/setFlags, LayoutParams.flags, setSystemUiVisibility) и прекращает отправку уведомлений об снимке автору сообщения.Landroid/view/Window;addFlagssetFlagsconst/16 v${constInstr.registerA}, 0x0 |
| **05 App name Telegram** | Меняет имя приложения с «Plus» / «Plus Messenger» на «Telegram»: AppName и ShortAppName из res/values/strings.xml.res/values/strings.xml &lt;?xml version= |
| **06 Bypass channel restrictions** | Отключает ограничения каналов и чатов: restriction_reason пусто, sensitive-поля всегда доступны, окно запрета открытия чата не показывается, проверка открытия всегда успешна. const-string v0, |
| **07 Bypass content restrictions** | Убирает ограничения запрета пересылки (no-forwards): предикаты isChatNoForwards, isUserNoForwards, MessageObject.v5/w и прямые чтения Message.noforwards фиксируются в false. const/4 v0, 0x0 return v0 |
| **08 Clean AndroidManifest** | Удаляет рекламные разрешения (AD_ID, ACCESS_ADSERVICES_*), библиотеку android.ext.adservices и заменяет API-ключ Google в манифесте. Автор: Айфона нет (4PDA).Cleaning 🧹AndroidManifest.xml... |
| **09 Clean resources** | Удаляет папки kotlin, com, fabric, META-INF, okhttp3, org, assets/dexopt, служебные файлы в корне APK (*.properties, *.proto, version.txt, builddef.lst, DebugProbesKt.bin и т.д.), конфигурацию рекламных сервисов gma_ad_services_config (res/XrZ.xml) и лишние бинарные файлы локализаций из assets (остаются ru и en). Также меняет ссылку поддержки на t.me/DroidModded, подсказку цвета в редакторе |
| **10 Compress graphics** | Сжимает APK: удаляет дубликаты графики (drawable/mipmap) в ldpi/mdpi/hdpi/xhdpi/xxxhdpi и оставляет только xxhdpi (если xxhdpi нет — один ближайший вариант). Автор: Айфона нет (4PDA).res/**CompressGraphicsУдалено дубликатов графики: $deleted |
| **11 Remove VideoAds** | Комментирует вызовы VideoAds.load() и VideoAds.show() — видео-реклама не загружается и не показывается.Lorg/telegram/messenger/video/VideoAds;loadshownop |
| **12 Remove ads** | Отключает загрузку промо-данных: getPromoData (Lco8.W) переписывается в return-void, спонсорские сообщения не запрашиваются.return-void |
| **13 Replace resources** | Заменяет ресурсы файлами из Resources.zip: иконки (mipmap-*), drawable, colors.xml, assets/localization_ru.bin и assets/audience_network.dex. Автор: Айфона нет (4PDA).$RESOURCES_ROOT/$pathВ патче нет ресурса $pathfiles.txt |
| **14 Ukrainian to Russian language** | При выбранном украинском языке загружает русский словарь: localization_uk.bin заменяется на localization_ru.bin в mgk.a(Locale).Не найден mgk.a(Locale) — загрузчик файлов локализацииlocalization_uk.binlocalization_ru.bin |
| **15 Premium (local)** | Локальный премиум: поле TLRPC\$User.premium фиксируется в true, локальный флаг блокировки премиум (premiumLocked) никогда не записывается — аккаунт считается премиумом без подключения к реальным премиум-сервисам.premiumpremium |

---
