# Plus Messenger — Morphe patches by «Айфона нет»

**Автор:** Айфона нет · [профиль на 4PDA](https://4pda.to/forum/index.php?showuser=1696789) · Telegram: [@DroidModded](https://t.me/DroidModded)

## Подключить в Morphe Manager как источник

1. Откройте **Morphe Manager**, перейдите в **Патчи / Источники**, нажмите **+** и выберите **Добавить источник**.
2. Вставьте адрес репозитория: `https://github.com/gomelbelarus/plusmessenger-morphe-patches`
3. Либо нажмите кнопку (на телефоне):

<a href="https://morphe.software/add-source?github=gomelbelarus/plusmessenger-morphe-patches">
  <img src=".github/assets/add-to-morphe.svg" alt="Add to Morphe" height="48">
</a>

Morphe Manager сам скачивает последний релиз (`patches-*.mpp`) и сообщает об обновлениях.
Новые релизы собираются автоматически через GitHub Actions (`release.yml`) при каждом коммите
`feat:` или `fix:` в ветку `main`.

### 🔏 Подпись релизов

Каждый релиз `patches-*.mpp` подписан ключом Ed25519. Публичный ключ — [`morphe-signing.pub`](morphe-signing.pub):
`EeRy3tCmVvdonSS3DHyNDkPV4lTJpCbk4AZdfGKSVj0=`. Morphe Manager откажется устанавливать подменённый или изменённый файл.

## Список патчей (генерируется автоматически)

<!-- PATCHES_START -->
> **[v1.4.0](https://github.com/gomelbelarus/plusmessenger-morphe-patches/releases/tag/v1.4.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**20 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Plus Messenger**](PATCHES.md#plus-messenger-orgtelegramplus) | 20 | `13.4.3.0` | [`org.telegram.plus`](https://play.google.com/store/apps/details?id=org.telegram.plus) |
<!-- PATCHES_END -->


Патчи для **Plus Messenger** (`org.telegram.plus`) под Morphe (morphe-patcher 2.8.2,
gradle-плагин `app.morphe.patches` 2.1.2). Написаны по присланному smali (AntiDelete — v10.5).
Все места в коде находятся **фингерпринтами** (по TL-классам, строкам и сигнатурам), а не по
обфусцированным именам вроде `co8`/`qq8`, поэтому есть шанс, что патчи переживут обновления.

## Патчи

| Патч | Что делает | Где (в присланной сборке) |
|---|---|---|
| **0 Signature Killer** | Удаляет проверку подписи приложения (Signature Killer, как в MT Manager): хэш подписи всегда сравнивается с пустой строкой, «IsClone: True» никогда не появляется. Выполняется самым первым | `w2a.p()` (classes3.dex): перед `String.contains("7907B891941A")` вставлен `const-string v3, ""` (приёмник), поэтому `contains` всегда ложна |
| **Hide sponsored messages** | Нет рекламных постов в каналах и ботах | `co8.f2(J)` (`TL_messages_getSponsoredMessages`) → `null`; `sz8.e1(I)` (`TL_feed_getSponsoredMessages`) → `return` |
| **Hide proxy sponsor** | Нет закреплённого канала-спонсора прокси | `co8.W(Z)` (`TL_help_getPromoData`) → `return` |
| **Hide video ads** | Нет рекламы в видео | `VideoAds.load()` → `return` |
| **Remove ads menu item** | Удаляет из меню настроек пункт «Реклама» (рекламный экран) | `l9h.<init>` (classes2.dex): удалено добавление рекламного пункта `Laqg.g(...)` (хэш-обёртка `hmg`, индекс 6 → экран `h9i`) |
| **Allow screenshots** | Скриншоты и запись экрана везде | Все вызовы `Window.addFlags`/`setFlags`, `SurfaceView.setSecure` и записи в `WindowManager.LayoutParams.flags` идут через `SecureHelper`, который убирает `FLAG_SECURE` (0x2000) |
| **Disable self-destruct timer** | Исчезающие фото/видео открываются как обычные, без размытия и таймера | `MessageObject.isSecretMedia()` (`if8.p4`) и `needDrawBluredPreview()` (`if8.t5`) → `false` |
| **Allow copying** | Копирование, сохранение и пересылка в защищённых чатах, а также в личных и секретных чатах | Все чтения `noforwards`, `noforwards_my_enabled`, `noforwards_peer_enabled` → `false`; в `ChatActivity.createMenu` (`d72.A6`) секретный чат считается обычным |
| **Hide themes app prompt** | Нет предложения установить Plus Messenger Themes | В `x24.run()` проверки `disableCheckForThemes`/`…Local` (`j0a.n3`/`o3`) заменены на `true`; баннер `j0a.E()` → `false` |
| **Clean AndroidManifest** | Убирает `AD_ID`, `ACCESS_ADSERVICES_ATTRIBUTION`/`AD_ID`/`TOPICS`, `<uses-library android.ext.adservices>`; меняет `AIzaSyDn35…` на `AIzaSyBAZZ…` | `AndroidManifest.xml` |
| **Anti-delete** (автор: **EgorKon**, 4PDA) | Вечное анти-удаление по `AntiDelete_PlusMessenger.txt` | ШАГ 1: класс `AntiDeleteHelper` дословно из txt. ШАГ 2: `co8.l0(...)` → `allowDelete = true`. ШАГ 3: `qq8.R0(...)` перехватывает удаление. ШАГ 4: `dp2.b3` добавляет пометку «удалено · » |
| **App name Telegram** | Имя приложения «Plus» / «Plus Messenger» → «Telegram» | `string/ShortAppName`, `string/AppName` |
| **Force Russian language** | Принудительно использует русский язык: всегда загружает `localization_ru.bin`, даже если в настройках выбран украинский (или другой) язык | `mgk.a(Locale)` (classes2.dex) → `return "localization_ru.bin"` |
| **Replace resources** | Заменяет файлы из `Resources.zip` (лишние варианты тех же drawable/mipmap других плотностей удаляются, чтобы не перекрывать новые) (262 файла: иконки `mipmap-*`, `drawable*`, `values/colors.xml`, `assets/localization_ru.bin`, `assets/audience_network.dex`) | `patches/src/main/resources/plus-resources/` |
| **Compress graphics** | Сжимает APK (≈76,8 → 72,2 МБ): удаляет дубликаты drawable/mipmap других плотностей, оставляет только `xxhdpi` (если `xxhdpi` нет — один ближайший вариант). Работает после всех патчей | все `res/drawable-*dpi*`, `res/mipmap-*dpi*` |
| **Remove Plus channel link** | Убирает ссылку `https://t.me/plusmsgr` и вызов `ChannelLink` | `j0a.q()`: `getString("ChannelLink")…replace(…)` → `""`; строка `ChannelLink` удалена из `strings.xml`/`public.xml` |
| **Support link DroidModded** | Ссылка на группу Plus → `https://t.me/DroidModded` | `org.telegram.messenger.a`: `https://t.me/+uufT4kle-OU0ZTJk` |
| **Remove themes house ad** | Реклама приложения тем | `op2.onClick`: `OnHouseNativeAdClicked` → `""`, ссылка Google Play и `es.rafalense.telegram.themes` → `""`, обработчик сразу выходит |
| **Theme editor blue color** | Подсказка цвета в редакторе темы | `Components/i0`: `FF009688` → `FF2196F3` |
| **Удаление мусорных файлов** | Удаляет из APK папки `kotlin/`, `com/`, `fabric/`, `META-INF/`, `okhttp3/`, `org/`, `assets/dexopt/` и служебные файлы в корне (`*.properties`, `*.proto`, `*.txt`, `*.lst`, `*.level`, `*.bin`: `builddef.lst`, `version.txt`, `DebugProbesKt.bin`, `client_analytics.proto`, `car-app-api.level` и т.д.). Удаляет конфигурацию рекламных сервисов `gma_ad_services_config` (`res/XrZ.xml`) и её `<property>` в манифесте, а также лишние бинарные файлы локализаций из `assets` (ar, be, bg, ca, hi, hr, ja, ko, nl, uk, zh_cn, zh_mo, zh_hk, zh_tw; остаются `localization_ru.bin` и `localization_en.bin`). Чтобы Markdown не упал без `entities.properties`, в commonmark (`nh6.<clinit>`) добавлена проверка на `null` | корень APK, `res/`, `assets/`, `AndroidManifest.xml` |

Anti-delete сделан **ровно по инструкции**: smali класса не менялся (`patches/src/main/smali/AntiDeleteHelper.smali`),
вставки шагов 2–4 те же, что в txt. Методы ищутся по тем же условиям, что и в регулярках.
Шаг 4 применяется ко всем совпадениям, как «Заменить всё» в MT Manager. В этой сборке совпадение одно.
Лимит 3000 ID (`0xbb8`): чтобы его изменить, поправьте smali и пересоберите dex (см. ниже).

## Сборка `.mpp`

Нужны JDK 17+ и GitHub-токен (classic PAT с правом `read:packages`), потому что плагин Morphe
лежит в GitHub Packages.

1. Добавьте в `~/.gradle/gradle.properties`:
   ```properties
   gpr.user=ВАШ_GITHUB_ЛОГИН
   gpr.key=ghp_ВАШ_ТОКЕН
   ```
   Можно вместо этого задать переменные окружения `GITHUB_ACTOR` / `GITHUB_TOKEN`.
2. Соберите:
   ```bash
   ./gradlew buildAndroid
   ```
3. Готовый файл: `patches/build/libs/patches-1.0.0.mpp`.

## Применение

* **Morphe Manager:** «Источники патчей» → добавить локальный файл `.mpp` → выбрать APK
  Plus Messenger → включить нужные патчи → Patch.
* **Morphe CLI:**
  ```bash
  java -jar morphe-cli.jar patch -p patches-1.0.0.mpp plus-messenger.apk
  ```

Все патчи включены по умолчанию, и любой можно выключить отдельно.

## Вспомогательный dex

`patches/src/main/resources/extensions/plus-helpers.dex` собран из
`patches/src/main/smali/AntiDeleteHelper.smali` (дословно из txt) и `SecureHelper.smali`.
Чтобы пересобрать его после правок:
```bash
SMALI_JAR=/путь/к/smali-2.5.2.jar sh patches/src/main/smali/build-helpers-dex.sh
```

## Возможные проблемы

* Если после обновления Plus Messenger патч падает с `PatchException` или с ошибкой фингерпринта,
  значит, код в этом месте изменился. Пришлите новый smali, и я поправлю.
* «Allow copying» в секретных чатах показывает полное меню, как в обычном чате. Пункты, которые
  в секретном чате не имеют смысла (например, «Закрепить»), могут не работать.
* Проверено: Plus Messenger **13.4.3.0 (22791)**, `plus-armStandalone`, пакет `org.telegram.plus`, Morphe Desktop 2.6.3.
  Применились все 20 патчей, а изменения в dex, манифесте и ресурсах сверены вручную.
* Патчи **Clean AndroidManifest**, **Удаление мусорных файлов**, **Remove Plus channel link**, **Remove themes house ad** и **Support link DroidModded** объединены в категорию **Cleaning 🧹**.
* «Удаление мусорных файлов»: без `okhttp3/publicsuffixes.gz` не работает разбор cookie в okhttp (приложение
  cookie не использует), а без `car-app-api.level` может не работать Android Auto. `assets/dexopt/` (baseline-профиль)
  новые версии патчера Morphe создают заново для пропатченных dex уже после всех патчей, поэтому
  в таких сборках он может остаться. Это ускоряет первый запуск и не мешает работе.
* Пропатченный APK подписан ключом `plus-signing.keystore`. Для обновлений подписывайте тем же ключом,
  иначе придётся снова удалять приложение.
