<img src="assets/logo.png" width="128" alt="Claude Visuals">

# Claude Visuals

Визуальный клиентский мод для Minecraft **1.21.11 (Fabric)**.

## Что есть
- ClickGUI со скруглениями, анимациями и шрифтом Inter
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
- Оформление: акцент, прозрачность, скругление, размер, скорость анимаций

## Управление
- **Правый Shift** — открыть или закрыть меню
- **ЛКМ** по модулю — вкл/выкл, **ПКМ** — настройки

## Установка
1. Установить Fabric Loader для 1.21.11
2. Положить в `mods` Fabric API и jar из [Releases](../../releases/tag/latest)

## Сборка
Собирается через GitHub Actions. Локально: `gradle build` (Java 21, Gradle 9.2+).

## Новый модуль
Создать наследника `Module` или `HudElement` и добавить его в `module/Modules.java`.

Шрифт Inter: лицензия в `assets/claudevisuals/font/INTER_LICENSE.txt`.
