# ✈️ Santa Forgot His Transponder — Android (Kotlin + Jetpack Compose)

Нативное Android-приложение для **Day 26 / 30 Christmas Coding Challenge**: интерактивная авиационная мини-симуляция с фотореалистичными кадрами из кабины пилота, живым радаром, пошаговой проверкой транспондера и процедурным звуком двигателя/ветра без внешних аудиофайлов.

- **Application ID / Namespace**: `com.nadinee.santaforgothistransponder`
- **Ориентация**: портретная (`portrait`), `enableEdgeToEdge()` + `safeDrawingPadding()`
- **Запуск в Android Studio**: открывать именно папку `android-app/` (не корневой каталог веб-проекта)

![Santa Forgot His Transponder — Preview](docs/screenshots/banner.png)

## 📸 Скриншоты

| Вираж (`19 / 52s`) | Крупный план (`29 / 52s`) | Журнал полёта (`COMPLETED`) |
|:---:|:---:|:---:|
| ![Banked Turn](docs/screenshots/cockpit_banked_turn.png) | ![Close-Up](docs/screenshots/cockpit_close_up.png) | ![Flight Log](docs/screenshots/flight_log.png) |

---

## ⚙️ Среда и совместимость версий

Версии зафиксированы так, чтобы проект собирался без конфликтов AAR metadata на `AGP 8.13.2` и `compileSdk 36` (без требования API 37):

| Параметр | Значение |
|---|---|
| Android Studio | Narwhal 3 (2025.1.3) или новее |
| Gradle Wrapper | `8.13` (`gradle-8.13-bin.zip`) |
| Android Gradle Plugin | `8.13.2` |
| Kotlin | `2.0.21` (Compose Compiler plugin) |
| Compose BOM | `2024.09.00` |
| `androidx.core:core-ktx` | `1.15.0` |
| `androidx.lifecycle:lifecycle-runtime-ktx` | `2.8.7` |
| `androidx.activity:activity-compose` | `1.9.3` |
| `minSdk` / `targetSdk` / `compileSdk` | `24` / `36` / `36` |
| Java / JVM Target | `11` |

> Дополнительные библиотеки (`navigation-compose`, `material-icons-extended`, `lifecycle-viewmodel-compose`) **не используются** — навигация и приборы реализованы чисто на Compose и `Canvas` с зависимостями из `gradle/libs.versions.toml`.

---

## 🧱 Архитектура и структура кода

Приложение построено по однонаправленному потоку данных (**UDF / MVI**):

```text
android-app/app/src/main/
├── AndroidManifest.xml                   # Иконки, portrait, Theme.SantaForgotHisTransponder
├── java/com/nadinee/santaforgothistransponder/
│   ├── MainActivity.kt                   # Entry point, enableEdgeToEdge(), by viewModels()
│   ├── animation/
│   │   └── CockpitAnimations.kt          # rememberRadarSweepAngle, rememberAircraftBobOffset,
│   │                                     # rememberTargetBlinkAlpha, rememberCloudDriftOffset
│   ├── audio/
│   │   └── CockpitSoundEngine.kt         # Процедурный звук: AudioTrack PCM + ToneGenerator
│   ├── data/
│   │   ├── FlightRepository.kt           # 3 цели радара: UNKNOWN (0000), AAL412 (4211), DAL108 (2734)
│   │   └── FlightEventProvider.kt        # Реплики Санты, подсказки приборов, стенограмма ATC
│   ├── domain/
│   │   ├── FlightModels.kt               # FlightScreen, FlightStage, CinematicShot, ReelsBeat,
│   │   │                                 # FlightEvent, FlightState, REELS_DURATION_SEC = 52
│   │   └── FlightController.kt           # Чистый reducer + applyReelsSecond() + advanceTick()
│   ├── presentation/
│   │   ├── FlightViewModel.kt            # StateFlow<FlightState>, тик 1 сек., авто-проигрывание Reels,
│   │   │                                 # запуск звука и освобождение в onCleared()
│   │   ├── cockpit/
│   │   │   └── FlightCockpitScreen.kt    # Кабина, CinematicViewport, 5-шаговый бар Reels,
│   │   │                                 # IAS/ATT/ALT/HDG, мини-радар, XPDR и 6 тумблеров
│   │   ├── components/
│   │   │   ├── AvionicsComponents.kt     # AvionicsStatusBar, StatusBadge, AvionicsSwitchButton,
│   │   │   │                             # AttitudeIndicatorCanvas, AvionicsBottomNav
│   │   │   └── CinematicViewport.kt      # Crossfade 8 ракурсов, зум, крен, wake shake, линии потока,
│   │   │                                 # ночной градиент и золотые искры
│   │   ├── radar/
│   │   │   └── RadarViewScreen.kt        # Полноразмерный радар 5.0 NM с тапом по целям
│   │   ├── encounter/
│   │   │   └── CloseEncounterScreen.kt   # Сближение TCAS (0.12 NM), BANK RIGHT и WAVE BACK
│   │   └── flightlog/
│   │       └── FlightLogScreen.kt        # Нашивка Day 26, сводка полёта и диалог с ATC
│   └── ui/
│       ├── navigation/
│       │   └── FlightNavigation.kt       # SantaFlightApp — state-driven переключение 4 экранов
│       └── theme/
│           └── Theme.kt                  # Палитра AvionicsColors, типографика, SantaFlightTheme
└── res/
    ├── drawable/                         # 10 фотореалистичных кадров + векторные слои иконки
    ├── mipmap-anydpi-v26/                # ic_launcher.xml и ic_launcher_round.xml
    └── values/                           # strings.xml и themes.xml
```

### Поток состояний
1. UI отправляет `FlightEvent` через `onEvent(event)` в `FlightViewModel`.
2. `FlightController.reduce(state, event)` вычисляет новое `FlightState` (чистая функция без побочных эффектов).
3. Каждую секунду корутина во `viewModelScope` вызывает `advanceTick(...)` для живых колебаний скорости, высоты, курса, тангажа и крена, а при включённом `REELS` переключает ракурсы через `applyReelsSecond(...)`.
4. `syncEngineIntensity(...)` подстраивает громкость и частоту звука пропеллера под текущий кадр, а звуки битов вызываются вне лямбды `_state.update`.

---

## 📱 Экраны и управление

### 1. `FlightCockpitScreen` (главный экран кабины)
- **Верхняя панель**:
  - `REELS` / `STOP Xs` — автопроигрывание 52-секундной демонстрации.
  - `NIGHT` / `DAY` — переключение дневного и ночного освещения (в ночном режиме на `CALM`/`FINALE` и `PARALLEL` подставляются отдельные ночные кадры, а на остальных манёврах накладывается мягкий синий градиент).
  - `SND` / `MUTE` — включение/выключение процедурного звука.
- **Область обзора (`CinematicViewport`)**: клик по кадру (кроме `CALM`/`FINALE`) меняет реакцию Санты и переключает ракурс `THUMBS_UP` ↔ `PIROUETTE`. Внизу отображаются быстрые кнопки:
  - Реакция Санты (или `CLEAR SKY` / `TGT X.X NM`)
  - `PIROUETTE` — резкий вираж с креном 45° и доплеровским звуком пролёта
  - `CLIMB` — ускорение упряжки и набор высоты с золотым шлейфом
  - `FINISH` — переход к финальному оверлею `IDENTIFICATION: SANTA CLAUS`
- **Панель приборов**:
  - 5-сегментная шкала `REELS STORYBOARD` (`0–5s`, `5–12s`, `12–22s`, `22–38s`, `38–52s`) с переходом по тапу.
  - 4 прибора с подсказками по нажатию: `IAS` (kts), `ATT` (живой `Canvas`-авиагоризонт), `ALT` (ft), `HDG` (°).
  - Мини-радар с вращающимся лучом (`3.6s` на оборот) и мигающей целью (цвет зависит от статуса: янтарный → красный на `CLOSE_PASS` → зелёный после подтверждения).
  - Панель `XPDR` (`SQUAWK CODE: 0000`) с кнопкой `CONFIRM`.
- **6 командных тумблеров**: `START FLIGHT`, `TRACK`, `IDENTIFY`, `PAUSE`/`RESUME`, `CAMERA`, `RESTART`.

### 2. `RadarViewScreen` (интерактивный радар)
- Развёртка `5.0 NM`, концентрические кольца и 3 цели из `FlightRepository`:
  - `UNKNOWN` (`0000`, `42°`, `4,200 FT`, `0.8 NM`)
  - `AAL412` (`4211`, `228°`, `11,200 FT`, `3.4 NM`)
  - `DAL108` (`2734`, `132°`, `9,800 FT`, `4.1 NM`)
- Тап по экрану радара (`detectTapGestures`) выбирает ближайший контакт.
- Пошаговая идентификация неизвестной цели: `IDENTIFY` (`NO SIGNAL`) → `CONFIRM` (`SANTA CLAUS`) → `CLOSE ENCOUNTER`.

### 3. `CloseEncounterScreen` (близкое сближение)
- Показывает кадр `santa_close_encounter` с предупреждением `PROXIMITY ALERT: 0.12 NM` / `TCAS: TRAFFIC` (`+45 FT`, `+32 KT`).
- `BANK RIGHT` — уклонение с увеличением дистанции до `0.45 NM` (`+220 FT`, статус `CLEAR`).
- `WAVE BACK` — переключение реплик Санты из `FlightEventProvider.encounterReactions`.

### 4. `FlightLogScreen` (журнал полёта)
- Круглая нашивка `flight_log_patch.jpg`, сетка показателей (`DURATION`, `OBJECTS DETECTED`, `UNKNOWN TARGETS`, `IDENTIFICATION`).
- Стенограмма радиообмена:
  ```text
  ATC: Identify yourself.
  PILOT: I think it's Santa.
  ATC: ...Merry Christmas, then.
  ```
- Кнопки `FLY AGAIN` (сброс и возврат в кабину) и `OPEN RADAR`.

---

## 🎬 Таймлайн режима `REELS` (52 секунды)

| Секунды | Сегмент | `CinematicShot` | Drawable | Звуковой триггер |
|---|---|---|---|---|
| `0–4s` | `0–5s` | `CALM` | `santa_cockpit_day` / `santa_cockpit_night` | Крейсерский рокот (`0.95x`) |
| `5–11s` | `5–12s` | `DISTANT` | `santa_distant_approach` | `5s`: `playRadarAlert()` |
| `12–16s` | `12–22s` | `PARALLEL` | `santa_cockpit_parallel` / `santa_cockpit_parallel_night` | `12s`: `playSantaChime()` |
| `17–21s` | `12–22s` | `PIROUETTE` | `santa_pirouette_bank` | `17s`: `playFlybyWhoosh()` (`1.65x`) |
| `22–27s` | `22–38s` | `CLOSE_PASS` | `santa_close_encounter` | `22s`: `playTcasAlert()` + `whoosh` (`1.65x`) |
| `28–33s` | `22–38s` | `THUMBS_UP` | `santa_thumbs_up_close` | `28s`: `playIdentifyFail()`, `31s`: `playSantaChime()` |
| `34–37s` | `22–38s` | `CLIMB_AWAY` | `santa_climb_away` | `34s`: `whoosh` + `chime` (`1.4x`) |
| `38–52s` | `38–52s` | `FINALE` | `santa_cockpit_day` / `santa_cockpit_night` | `38s`: `playCompleted()` |

---

## 🖼️ Фотореалистичные ресурсы и иконка

Все 10 изображений **уже скопированы** в `app/src/main/res/drawable/` (в нижнем регистре, без таймстампов):

| Исходник в `src/assets/images/` | Файл в `res/drawable/` | Назначение |
|---|---|---|
| `cockpit_sky_day_empty_*.jpg` | `santa_cockpit_day.jpg` | Спокойный полёт и финал (день) |
| `cockpit_sky_night_empty_*.jpg` | `santa_cockpit_night.jpg` | Спокойный полёт и финал (ночь, сияние) |
| `santa_distant_approach_*.jpg` | `santa_distant_approach.jpg` | Далёкий силуэт с красным маяком |
| `santa_cockpit_day_*.jpg` | `santa_cockpit_parallel.jpg` | Параллельный полёт рядом с кабиной (день) |
| `santa_cockpit_night_*.jpg` | `santa_cockpit_parallel_night.jpg` | Параллельный полёт с подсветкой саней (ночь) |
| `santa_pirouette_bank_*.jpg` | `santa_pirouette_bank.jpg` | Крутой вираж и пируэт в лётных очках |
| `santa_close_encounter_*.jpg` | `santa_close_encounter.jpg` | Пролёт вплотную у крыла |
| `santa_thumbs_up_close_*.jpg` | `santa_thumbs_up_close.jpg` | Крупный план: большой палец и часы |
| `santa_climb_away_*.jpg` | `santa_climb_away.jpg` | Резкий набор высоты с золотым шлейфом |
| `flight_log_patch_*.jpg` | `flight_log_patch.jpg` | Эмблема Day 26 в журнале полёта |

### Адаптивная иконка запуска
- `res/drawable/ic_launcher_background.xml` — тёмный радар с радиальным градиентом, кольцами, перекрестием, зелёным лучом и звёздами.
- `res/drawable/ic_launcher_foreground.xml` — силуэт Санты в санях, олень в прыжке, золотой след, рамка захвата цели и светящийся красный маяк-нос (всё строго в безопасной зоне `66×66dp`).
- `res/mipmap-anydpi-v26/ic_launcher.xml` и `ic_launcher_round.xml` — подключены через `android:icon` и `android:roundIcon` в `AndroidManifest.xml`.

---

## 🔊 Процедурный звук (`CockpitSoundEngine.kt`)

Ни одного `.mp3` / `.wav` файла в проекте не требуется:

- **Двигатель и ветер**: фоновый daemon-поток пишет `PCM 16-bit`, `22050 Hz` в `AudioTrack` (`MODE_STREAM`, `USAGE_GAME`): две расстроенные гармоники пропеллера (~`54 Hz` и `2.02x`), амплитудная модуляция лопастей `6.2 Hz` и сглаженный шум встречного ветра. Частота и громкость плавно меняются в зависимости от `CinematicShot`.
- **Доплеровский пролёт (`playFlybyWhoosh`)**: разовый `AudioTrack` (`MODE_STATIC`, `1.25s`) с полосовым фильтром, раскрывающимся к пику и затухающим.
- **Сигналы авионики (`ToneGenerator`)**: клик тумблера (`TONE_PROP_BEEP`), радар (`TONE_CDMA_ALERT_CALL_GUARD`), TCAS (`TONE_SUP_PIP`), ошибка транспондера (`TONE_SUP_ERROR`), колокольчик Санты (`TONE_PROP_ACK`), подтверждение завершения (`TONE_CDMA_CONFIRM`).
- **Жизненный цикл**: при закрытии экрана `FlightViewModel.onCleared()` останавливает поток и освобождает `AudioTrack` и `ToneGenerator`.

---

## 🚀 Запуск и проверка в Android Studio

1. Выберите **File → Open** и откройте папку `android-app/`.
2. Дождитесь завершения **Gradle Sync** (первая синхронизация скачает Gradle `8.13` и зависимости Compose).
3. Убедитесь, что в проекте выбран JDK `11+` (**Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK**).
4. Нажмите **Run** (`app`) на эмуляторе или реальном устройстве с **Android 7.0 (API 24)** и выше.
5. Сборка из терминала (из папки `android-app/`):
   ```bash
   ./gradlew assembleDebug
   ```

### Возможные нюансы
- **Ошибки `requires compileSdk 37` / `AGP 9.1.0`**: убедитесь, что Android Studio не обновила версии `coreKtx`, `lifecycleRuntimeKtx` или `activityCompose` в `gradle/libs.versions.toml` выше зафиксированных (`1.15.0` / `2.8.7` / `1.9.3`).
- **Тишина на эмуляторе**: проверьте системную громкость уведомлений/мультимедиа в настройках эмулятора и переключатель `SND` в верхней панели приложения (`ToneGenerator` использует `STREAM_SYSTEM`).
- **Перезапуск сценария**: для записи Reels нажмите `REELS` — видеосценарий автоматически пройдёт все 52 секунды от спокойного полёта до финальной карточки `IDENTIFICATION: SANTA CLAUS`.
