<img src="assets/logo.png" width="128" alt="Aurora">

# Aurora

PvP и визуальный клиентский мод для Minecraft **1.21.11 (Fabric)**.

## Что есть
- Главное меню с живым северным сиянием и стеклянным доком
- Островок сверху: FPS и пинг, уведомления, строка песни
- World Lyrics: строки песни появляются в мире
- Интерфейс в стиле «жидкого стекла»: ClickGUI с колонками и поиском, HUD, меню
- Гардероб: шляпы, крылья, питомцы, плащи и эмоции (видны только тебе)
- HUD: Watermark, FPS/Ping, Coordinates, Keystrokes + CPS, Speed, Clock, Module List, уведомления
- Визуалы: Target HUD, Crosshair (свой прицел со шкалой удара)
- Swing Animation (6 стилей), View Model с редактором рук мышкой, Zoom на **C**
- Мир: Atmosphere (снег, сугробы, дождь), Target ESP, China Hat, Jump Circles, Hit Sparks
- Custom Sky (5 тем, северное сияние, звёзды), Block Outline
- Сугробы по чанкам на всю дальность прорисовки
- Armor / Potions / Compass / Session HUD, Trails, Fireflies, Sakura, Hit Marker, Low HP
- Своё главное меню, Custom Hotbar, Scoreboard
- FPS Boost, No Render, Kill Effect, Hit Color, Time Changer, Fullbright, Damage Numbers, Item Physics
- Бинды (средняя кнопка мыши по модулю) и пресеты настроек
- Редактор HUD: перетаскивание, привязка к краям и центру, сброс
- Оформление: два любых цвета (палитра и HEX), жидкое или простое стекло, затемнение, скругление, размер, скорость анимаций

## Управление
- **Правый Shift** — открыть или закрыть меню
- **K** — запустить или остановить песню, **J** — следующая
- **B** — повторить выбранную эмоцию
- **ЛКМ** по модулю — вкл/выкл, **ПКМ** — настройки

## World Lyrics
Положи в `config/aurora/lyrics` файл `название.lrc` (текст с метками времени, UTF-8) и, если нужна музыка, `название.ogg`
с тем же именем (Ogg Vorbis, mp3 не читается). Список песен — во вкладке «Музыка». Есть пробная `demo`.

## Установка
1. Установить Fabric Loader для 1.21.11
2. Положить в `mods` Fabric API и jar из [Releases](../../releases/tag/latest). Старый jar Cinder удали; настройки перенесутся сами

## Сборка
Собирается через GitHub Actions. Локально: `gradle build` (Java 21, Gradle 9.2+).

## Новый модуль
Создать наследника `Module` или `HudElement` и добавить его в `module/Modules.java`.

Шрифты Fira Sans и Montserrat (SIL OFL).
