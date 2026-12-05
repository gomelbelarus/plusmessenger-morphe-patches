# Plus Messenger — Morphe patches by «Айфона нет»

**Автор:** Айфона нет · [профиль на 4PDA](https://4pda.to/forum/index.php?showuser=1696789) · Telegram: [@DroidModded](https://t.me/DroidModded)

Патчи для **Plus Messenger** (`org.telegram.plus`) под Morphe (morphe-patcher 2.8.2,
gradle-плагин `app.morphe.patches` 2.1.2). База — **Plus Messenger 13.4.3.0 (22791)**.

Набор состоит из **13 патчей**: 9 перенесено из
[`rahul9999xda/morphe-patches`](https://github.com/rahul9999xda/morphe-patches) и переориентировано
на якоря сборки 13.4.3.0, ещё 4 — очистные, созданные с нуля. Все места в коде находятся
**фингерпринтами** (по TL-классам, строкам и сигнатурам), а не по обфусцированным именам
вроде `co8`/`qq8`, поэтому патчи переживут обновления при небольших изменениях кода.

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
`EeRy3tCmVvdonSS3DHyNDkPV4lTJpCkCbk4AZdfGKSVj0=`. Morphe Manager откажется устанавливать подменённый или изменённый файл.

## Список патчей (генерируется автоматически)

<!-- PATCHES_START -->
> **[v1.5.0](https://github.com/gomelbelarus/plusmessenger-morphe-patches/releases/tag/v1.5.0)**&nbsp;&nbsp;&middot;&nbsp;&nbsp;`main`&nbsp;&nbsp;&middot;&nbsp;&nbsp;**13 patches** across **1 app**&nbsp;&nbsp;&middot;&nbsp;&nbsp;[Full details](PATCHES.md)

| # | App | Patches | Version | Package |
|---|---|---|---|---|
| 1 | [**Plus Messenger**](PATCHES.md#plus-messenger-orgtelegramplus) | 13 | `13.4.3.0` | [`org.telegram.plus`](https://play.google.com/store/apps/details?id=org.telegram.plus) |
<!-- PATCHES_END -->

## Патчи

### 🛡 Защита и приватность

| Патч | Что делает | Где (в сборке 13.4.3.0) |
|---|---|---|
| **0 Signature Killer** | Удаляет проверку подписи приложения (Signature Killer, как в MT Manager): хэш подписи всегда сравнивается с пустой строкой, «IsClone: True» никогда не появляется. Выполняется самым первым | `w2a.p()` (classes3.dex): перед `String.contains("7907B891941A")` вставлен `const-string v3, ""` (приёмник), поэтому `contains` всегда ложна |
| **Anti-delete** (автор: **EgorKon**, 4PDA) | Вечное анти-удаление по `AntiDelete_PlusMessenger.txt`: удалённые собеседником сообщения остаются в чате с пометкой «удалено · ». **Пометка имеет серый фон** (`BackgroundColorSpan 0xFFCCCCCC`), поэтому видна на красных темах и красных сообщениях. Лимит 3000 ID. Собственное удаление работает как обычно | ШАГ 1: класс `AntiDeleteHelper` (smali без изменений) + серый фон в `colorDeleted`. ШАГ 2: `co8.l0(...)` → `allowDelete = true`. ШАГ 3: `qq8.R0(...)` перехватывает удаление. ШАГ 4: `dp2.b3` добавляет пометку «удалено · » |
| **Anti-disappearing media** | Сохраняет секретные медиа (фото/видео с таймером) в устройстве после просмотра: callback уничтожения при закрытии проигрывателя пропускается для секретных сообщений | `zpb.onAnimationEnd`: перед каждым `Runnable.run()` читается `SecretMediaViewer.w0` (MessageObject), если `if8.p4()` (isSecretMedia) — callback пропускается, но поле `D0` всё равно обнуляется |
| **Anti-screenshot notification** | Прекращает отправку уведомлений об снимке автору сообщения: снимок регистрируется локально, но уведомление не отправляется | `wzb.l0`: ветка `TL_messages_sendScreenshotNotification` обходится через общий хвост (`goto` к сборке `TL_messageService`) |
| **Bypass channel restrictions** | Отключает ограничения каналов и чатов: restriction_reason пусто, sensitive-поля всегда доступны, окно запрета открытия чата не показывается, проверка открытия всегда успешна | `co8.W1` (getRestrictionReason) → `""`; `co8.b3` (isSensitive) → `false`; `co8.F5` (showSensitiveContent) → `true`; `co8.D5` (showCantOpenAlert) → `return-void`; `co8.M` (checkCanOpenChat) → `true` |
| **Bypass content restrictions** | Убирает ограничения запрета пересылки (no-forwards): предикаты isChatNoForwards, isUserNoForwards, MessageObject.v5/w и прямые чтения Message.noforwards фиксируются в false | `co8.F2` (isChatNoForwards), `co8.j3` (isUserNoForwards), `if8.v5`/`if8.w` → `false`; прямые `IGET_BOOLEAN Message.noforwards` (`afb.T0`) → `const/4 0x0` |
| **Bypass integrity check** | Преодолевает проверку целостности: заменяет SHA-256 хэш сертификата в ConnectionsManager на оригинальный Plus и заставляет SafetyNet-проверки basicIntegrity/ctsProfileMatch возвращать true | `ConnectionsManager.<init>(I)`: вызов `Utilities.g([B)String` → `const-string` с хэшем `6EBB6222…493F276`; `fo7.u1`: `JSONObject.optBoolean("basicIntegrity"/"ctsProfileMatch")` → `true` |

### ⚡ Производительность и реклама

| Патч | Что делает | Где (в сборке 13.4.3.0) |
|---|---|---|
| **Download speed boost** | Увеличивает размер чанка загрузки до 1 МБ и максимальное число параллельных запросов до 12 | `q25.r()` (FileLoadOperation.updateParams): перед `RETURN_VOID` перезаписываются `n:I` (чанк), `o:B`/`p:B` (запросы), `q:I` (CDN-части) |
| **Remove ads** | Отключает все источники рекламы: sponsored-сообщения, промо-загрузку, рекламу в ленте/поиске и видео-рекламу | `co8.c3` (isSponsoredDisabled) → `true`; `co8.f2` (getSponsoredMessages) → `null`; `co8.W` (getPromoData) → `return-void`; `sz8.e1` (feed ads) → `return-void`; `VideoAds.load()` → `return-void` |

### 🧹 Очистка

| Патч | Что делает | Где |
|---|---|---|
| **Clean AndroidManifest** | Убирает рекламные разрешения (`AD_ID`, `ACCESS_ADSERVICES_*`), библиотеку `android.ext.adservices` и меняет API-ключ Google в манифесте | `AndroidManifest.xml` |
| **Replace resources** | Заменяет ресурсы файлами из `Resources.zip`: иконки (`mipmap-*`), drawable, `colors.xml`, `assets/localization_ru.bin` и `assets/audience_network.dex`. Лишние варианты тех же ресурсов других плотностей удаляются, чтобы не перекрывать новые | `patches/src/main/resources/plus-resources/` (262 файла) |
| **Compress graphics** | Сжимает APK: удаляет дубликаты drawable/mipmap других плотностей, оставляет только `xxhdpi` (если `xxhdpi` нет — один ближайший вариант). Работает после всех патчей | все `res/drawable-*dpi*`, `res/mipmap-*dpi*` |
| **Удаление мусорных файлов** | Удаляет из APK папки `kotlin/`, `com/`, `fabric/`, `META-INF/`, `okhttp3/`, `org/`, `assets/dexopt/` и служебные файлы в корне (`*.properties`, `*.proto`, `*.txt`, `*.lst`, `*.level`, `*.bin`). Удаляет конфигурацию рекламных сервисов `gma_ad_services_config` (`res/XrZ.xml`) и её `<property>` в манифесте, лишние бинарные файлы локализаций из `assets` (остаются ru и en). Чтобы Markdown не упал без `entities.properties`, в commonmark добавлена проверка на `null`. **Объединён с брендингом:** ссылка поддержки → `t.me/DroidModded`, подсказка цвета в редакторе темы → синий `FF2196F3`, домашняя реклама тем отключена | корень APK, `res/`, `assets/`, `AndroidManifest.xml`; `org/telegram/messenger/a` (support link); `Components/i0` (FF009688 → FF2196F3); `op2.onClick` (themes house ad) |

> Брендинг-патчи **Support link → DroidModded**, **Theme editor blue color** и **Remove themes house ad**
> применяются, но объединены в **«Удаление мусорных файлов»** — отдельных патчей и категорий за ними нет.

Anti-delete сделан **ровно по инструкции EgorKon**: smali класса не менялся
(`patches/src/main/smali/AntiDeleteHelper.smali`), вставки шагов 2–4 те же, что в txt.
Серый фон добавлен в `colorDeleted` — пометка «удалено · » окрашена в красный
(`ForegroundColorSpan 0xFFED1E4E`) и имеет серую подложку (`BackgroundColorSpan 0xFFCCCCCC`),
поэтому она читается на красных темах и красных сообщениях. Методы ищутся по тем же
условиям, что и в регулярках. Шаг 4 применяется ко всем совпадениям, как «Заменить всё» в MT Manager.
Лимит 3000 ID (`0xbb8`): чтобы его изменить, поправьте smali и пересоберите dex (см. ниже).

## Сборка `.mpp`

Нужны JDK 21+ и GitHub-токен (classic PAT с правом `read:packages`), потому что плагин Morphe
лежит в GitHub Packages.

1. Добавьте в `~/.gradle/gradle.properties`:
   ```properties
   gpr.user=ВАШ_GITHUB_ЛОГИН
   gpr.key=ghp_ВАШ_ТОКЕН
   ```
   Можно вместо этого задать переменные окружения `GITHUB_ACTOR` / `GITHUB_TOKEN`.
2. Соберите:
   ```bash
   ./gradlew buildAndroid generatePatchesList
   ```
3. Готовый файл: `patches/build/libs/patches-1.4.0.mpp`.

## Применение

* **Morphe Manager:** «Источники патчей» → добавить локальный файл `.mpp` → выбрать APK
  Plus Messenger → включить нужные патчи → Patch.
* **Morphe CLI:**
  ```bash
  java -jar morphe-desktop-all.jar patch -p patches-1.4.0.mpp plus-messenger.apk
  ```

Все патчи включены по умолчанию, и любой можно выключить отдельно.

## Вспомогательный dex

`patches/src/main/resources/extensions/plus-helpers.dex` собран из
`patches/src/main/smali/AntiDeleteHelper.smali` (дословно из txt EgorKon, с серым фоном в
`colorDeleted`) и `SecureHelper.smali`. Чтобы пересобрать его после правок:
```bash
java -cp morphe-desktop-all.jar com.android.tools.smali.smali.Main assemble \
  -o plus-helpers.dex AntiDeleteHelper.smali SecureHelper.smali
```

## Возможные проблемы

* Если после обновления Plus Messenger патч падает с `PatchException` или с ошибкой фингерпринта,
  значит, код в этом месте изменился. Пришлите новый smali, и я поправлю.
* Проверено: Plus Messenger **13.4.3.0 (22791)**, пакет `org.telegram.plus`.
  Применились все **13 патчей**, а изменения в dex, манифесте и ресурсах сверены вручную.
* Патчи **Clean AndroidManifest**, **Replace resources**, **Compress graphics** и
  **Удаление мусорных файлов** — очистные и идут в конце списка.
* «Удаление мусорных файлов»: без `okhttp3/publicsuffixes.gz` не работает разбор cookie в okhttp
  (приложение cookie не использует), а без `car-app-api.level` может не работать Android Auto.
  `assets/dexopt/` (baseline-профиль) новые версии патчера Morphe создают заново для пропатченных
  dex уже после всех патчей, поэтому в таких сборках он может остаться. Это ускоряет первый
  запуск и не мешает работе.
* Пропатченный APK подписывается ключом `plus-signing.keystore`. Для обновлений подписывайте
  тем же ключом, иначе придётся снова удалять приложение.
