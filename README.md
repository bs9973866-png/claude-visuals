<img src="assets/logo.png" width="128" alt="Cinder">

# Cinder

PvP и визуальный клиентский мод для Minecraft **1.21.11 (Fabric)**.

## Что есть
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
- **B** — повторить выбранную эмоцию
- **ЛКМ** по модулю — вкл/выкл, **ПКМ** — настройки

## Установка
1. Установить Fabric Loader для 1.21.11
2. Положить в `mods` Fabric API и jar из [Releases](../../releases/tag/latest)

## Сборка
Собирается через GitHub Actions. Локально: `gradle build` (Java 21, Gradle 9.2+).

## Новый модуль
Создать наследника `Module` или `HudElement` и добавить его в `module/Modules.java`.

Шрифты Fira Sans и Montserrat (SIL OFL).
