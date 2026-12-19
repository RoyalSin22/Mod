# MOB-5 — Gran Osario: capas, núcleos y clips ligados a la fase (F8)

**Estado:** programado. Sin probar en partida (guion en `docs/TESTING.md`, «MOB-5»).

## 1. Problema

El modelo V85 (`docs/V85_GRAN_OSARIO_MEDIDAS.md`) lleva las tres fases a la vez, pero el cliente no sabía en qué fase
estaba el jefe:

| Qué | Antes | Efecto |
|---|---|---|
| Fase en el cliente | Solo en el servidor (campo privado de `AnimatedBossEntity`) | El cliente no podía elegir qué dibujar |
| Cristales izquierdo y derecho, brazos de fase III | Siempre visibles | La fase III se veía desde el principio (315 cubos en fase I) |
| Máscara emisiva (`_glowmask`) | Ningún renderizador la cargaba | Los cristales no brillaban |
| Fisuras verdes (`_fisuras_fase3.png`) | Nadie las cargaba | Textura muerta |
| Clip `phase_three` | Nunca se disparaba: la base lanzaba `phase_two` también al entrar en fase III | Los brazos no brotaban |
| Clips `spawn`, `hurt` y `death` | Nunca se disparaban | Aparecía de golpe, no reaccionaba a los golpes y caía girando 90° como un mob vanilla |

## 2. Qué se ve en cada fase

Regla pura en `boss/GreatOssuaryVisualRules` (JUnit: `boss/GreatOssuaryVisualRulesTest`).

| Fase | Se ve además | Cubos en reposo |
|---|---|---:|
| I (> 66 %) | Cristal del pecho (`core_main_live`); engastes izquierdo y derecho apagados | 297 |
| II (≤ 66 %) | Cristal izquierdo (`core_left_live`) | 298 |
| III (≤ 33 %) | Cristal derecho (`core_right_live`), brazos `p3_arm_a` y `p3_arm_b`, fisuras verdes | 315 |

Las cifras coinciden con las medidas de V85, y la prueba las recalcula contra el `.geo.json` real. Los clips de transición
hacen crecer justo esos huesos desde casi cero (`phase_two` el cristal izquierdo; `phase_three` el derecho y los brazos), y
la prueba comprueba también esa correspondencia.

## 3. Cómo funciona

- **Servidor → cliente:** `GreatOssuaryEntity` sincroniza la fase con un `TrackedData` (`VISUAL_PHASE`). Se actualiza cada
  tick si cambia y al cargar de disco. La fase real (vida, ataques) sigue en el servidor.
- **Base de jefes:** `AnimatedBossEntity.phaseClip(int)` decide el clip de la transición. Por defecto sigue siendo
  `phase_two`, así que el Coloso, el Guardián y el Autómata no cambian. El Gran Osario devuelve `phase_three` en la fase III.
- **Renderizador** (`client/render/GreatOssuaryRenderer`, sustituye al genérico de `BossRenderers`):
  - antes de dibujar cada jefe oculta los huesos que su fase aún no destapa (el modelo horneado es compartido, así que se
    fija en cada dibujado);
  - capa emisiva de GeckoLib con `gran_osario_quebrado_glowmask.png`;
  - en la fase III, capa aditiva a brillo completo con las fisuras (`RenderLayer.getEyes`), que no se dibuja si el jefe es
    invisible o tiene contorno;
  - el cadáver no gira, porque el clip `death` ya lo derriba.
- **Clips disparados:**
  - `spawn` (3 s) a los 2 ticks de nacer, para que los clientes cercanos ya sigan a la entidad. Mientras dura, ni anda ni
    ataca. Un jefe cargado de disco no lo repite.
  - `hurt` (0,4 s) en un controlador propio (`shock`), porque solo mueve ese hueso y así no corta los ataques. Como mucho una
    sacudida cada 8 ticks.
  - `death` en el controlador de acciones, quieto en el último fotograma; dura 1 s y cabe en los 20 ticks de la muerte
    vanilla.
- **Postura:** el aturdimiento por postura ya lanzaba `stun` desde la base y no cambia.

## 4. Límites y riesgos

- La pasada emisiva recorre el modelo entero, como la del Coloso. El Osario común limita la suya al núcleo; si el banco de
  rendimiento P1/P3 de V84 lo pide, se puede hacer lo mismo aquí.
- La fase visual viaja en el `DataTracker`: un jefe ya cargado antes de esta versión muestra su fase correcta al primer tick.
- Sin cambios de balance ni de ids. El servidor solo añade 60 ticks quieto al aparecer.
