# Morvex Render

Рендер-основа для Morvex Client (Minecraft 26.3, Fabric, Java 25, имена Mojang, без маппингов).
**Статус: порт на 26.3 собран (`gradle build`). Новый GPU-слой 26.3 (RenderPearl) подключён, самотесты проходят. Игра не запускалась: шейдеры и отрисовка в игре не проверены.**

## Архитектура

- `core` (чистая Java, без Minecraft): цвета, easing, анимации, радиусы, кодек вершинных данных, градиенты, упаковщик атласа, раскладка текста, план блюра, настройки качества. Проверяется `gradle selfTest`.
- `mc`: `RenderCore` (владелец), `Render2D` (фасад), `ShapeRenderer`, `GradientRenderer`, `ShadowRenderer`, `TextureRenderer`, `TextRenderer` + `GlyphAtlas`, `BlurRenderer`, `WorldRenderer`, `RenderResourceManager`, `MorvexPipelines`, `GpuCompat`.
- Анимации: `core.AnimationRenderer` (ключевое хранилище, чистит устаревшие записи).
- GUI рисуется через `GuiRenderState` (извлечение, затем отложенное рисование), мир через `VertexConsumerProvider` и свои `RenderLayer`.
- Фигуры считаются SDF в фрагментном шейдере, сглаживание через `fwidth`, градиенты через цвета углов. Сырого OpenGL и миксинов нет, нужен один access widener (поле `GuiGraphicsExtractor.guiRenderState`).

## Использование

```java
RenderCore core = RenderCore.get();
Render2D r = core.render2d();
r.begin(graphics);                      // один раз на экран/HUD за кадр
r.shadow(x, y, w, h, CornerRadii.of(8), 12, 0, 4, 0x66000000);
r.roundRect(x, y, w, h, CornerRadii.of(8), 0xFF202436);
r.glass(x, y, w, h, CornerRadii.of(10), 0x30FFFFFF);
core.text().draw(r, "Привет", x + 8, y + 8, 9f, 0xFFFFFFFF);
r.end();
```

Тестовый экран: команда `/morvexrender test` (лучше в мире, чтобы было что размывать).

## Сборка

`./gradlew selfTest` (только ядро), затем `./gradlew build`. В GitHub Actions: `.github/workflows/build.yml`. Нужен JDK 25. Готовый jar: `build/libs/morvex-client-0.1.0.jar` (копия в `dist/`).
Пакет `dev.morvex.render` выбран как предположение: реальный пакет Morvex Client неизвестен.
