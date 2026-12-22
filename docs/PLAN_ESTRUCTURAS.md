# Plan de estructuras (E1–E8): rediseño con ChatGPT, implementación después

> **Corrección (2026-12-22):** este plan y la auditoría parten de una base anterior a **V90**, que ya rediseñó la **torre** (21×21, cinco pisos, sótano, dos formas, daño 0–2) y el **campamento** (radio 14, cuatro formas, siete tipos, materiales por nueve biomas), y ya existen sus entradas de lore en el grimorio. Por tanto **E1 queda reducido al santuario de Hoguera** y los prompts A y D pasan a pedir solo la capa narrativa (ver `PROMPT_CHATGPT_ESTRUCTURAS.md`). Los datos antiguos de torre y campamento en `AUDITORIA_ESTRUCTURAS.md` están desfasados.

Estado: **PLAN aprobado en sus decisiones (autor, 2026-12-15); sin implementar.** Parte de
[`AUDITORIA_ESTRUCTURAS.md`](AUDITORIA_ESTRUCTURAS.md) (hallazgos, ideas y decisiones). Los prompts para ChatGPT están en
[`PROMPT_CHATGPT_ESTRUCTURAS.md`](PROMPT_CHATGPT_ESTRUCTURAS.md).

## 1. Reparto de trabajo (decisión del autor)

| Quién | Qué hace | Qué NO hace |
|---|---|---|
| **ChatGPT** | **Rediseña**: planos por nivel, salas, paletas de bloques, iluminación, variantes por bioma, enemigos (con ids ya existentes), temas de botín, textos de lore, diarios y carteles, ideas de decoración | No escribe Java ni JSON del mod; no inventa ids de registro |
| **Claude** (esta sesión) | **Plan, prompts, criterios de aceptación y revisión** del material de ChatGPT | No rediseña las estructuras |
| **Claude / Codex** (después) | **Implementan** lo que ChatGPT entregó y el autor aprobó: layout puro con JUnit, `Feature`, JSON de worldgen, textos en los 11 idiomas | No cambian el diseño aprobado sin avisar |
| **Autor** | Aprueba cada entrega de ChatGPT **antes** de que pase a código; prueba en partida | — |

Flujo por fase: `prompt → entrega de ChatGPT → revisión de Claude (checklist §5) → aprobación del autor → implementación (otra tarea, otra rama) → prueba en partida`.

## 2. Decisiones cerradas

| Tema | Decisión |
|---|---|
| Lore | Torre en ruinas, santuario de Hoguera y campamento se **alinean con la Vigilia de las Tres Almenas** (instituciones, nunca linajes: `AGENTS.md` §3) |
| Variantes por bioma | **Campamento y santuario de Hoguera**, 5 pieles: llanura/bosque, desierto, nieve, pantano y mesa |
| Templo del Custodio | **Sin variantes.** Solo en **desierto y badlands (y variantes)**; con **respaldo** de bioma árido si el mundo casi no tiene (opción B de R1) |
| Rareza del Custodio | **Sigue siendo muy raro** (región 32×32); no se baja |
| Estructuras nuevas | Solo **Overworld**: N1 Mina del Eco, N2 Observatorio del Ocaso, N3 Biblioteca hundida, N5 Cámara de espejos, N6 Aldea del Velo, N7 Puente del Mariscal, N8 Santuario del Viento. **Nether (N4) queda para después** |
| Mobs nuevos | **Por defecto no.** ChatGPT usa las criaturas ya existentes (§4.3). Si propone alguna nueva, va marcada como *opcional* y no se implementa sin tu aprobación |

## 3. Mapa de pieles por bioma (propuesta técnica de Claude, a confirmar)

| Piel | Biomas que la activan |
|---|---|
| `TEMPLADA` | llanura, bosque (todos), bosque de abedules, jungla, sabana, pradera, taiga, claros y cualquier otro no listado (valor por defecto) |
| `DESIERTO` | `desert` |
| `NIEVE` | `snowy_plains`, `snowy_taiga`, `snowy_slopes`, `grove`, `frozen_peaks`, `jagged_peaks`, `ice_spikes`, `frozen_river` y afines |
| `PANTANO` | `swamp`, `mangrove_swamp` |
| `MESA` | `badlands`, `eroded_badlands`, `wooded_badlands` |

Lo decide una función pura `StructureSkinRules.skin(biomeId)` con JUnit (la implementación llegará en E1; hoy no existe).

## 4. Fases

| Fase | Contenido | Entrega de ChatGPT | Implementa | Estado |
|---|---|---|---|---|
| **E0** | Prompt de contexto común + normas de entrega | `PROMPT_CHATGPT_ESTRUCTURAS.md` §0 | — | Hecha (este documento) |
| **E1** | Campamento y santuario con 5 pieles; paleta e iluminación comunes | Prompts A y B | Claude/Codex | Pendiente de entrega |
| **E2** | Custodio solo en desierto y badlands, con respaldo | Prompt C (solo ajustes visuales opcionales: acentos de arena roja en badlands) | Claude | **Implementada** (`AridPlacementRules`, opción `custodianTempleAridOnly`); pendiente de prueba en un mundo con `/aptitudes locate custodian_temple` en varias semillas |
| **E3** | Torre en ruinas v2 + lore Vigilia (torre, santuario, campamento) | Prompt D | Claude/Codex | Pendiente de entrega |
| **E4** | Narrativa ambiental y salas secretas del Custodio y las Tres Torres | Prompt E | Claude/Codex | Pendiente de entrega |
| **E5** | N1 Mina del Eco | Prompt F1 | Claude/Codex | Pendiente |
| **E6** | N6 Aldea del Velo (evento de Niebla) | Prompt F2 | Claude/Codex | Pendiente |
| **E7** | N2 Observatorio, N3 Biblioteca hundida | Prompts F3 y F4 | Claude/Codex | Pendiente |
| **E8** | N5 Cámara de espejos, N7 Puente del Mariscal, N8 Santuario del Viento | Prompts F5, F6 y F7 | Claude/Codex | Pendiente |

Orden recomendado de entrega a ChatGPT: **D → A → B → E → F1 → F2 → F3…** (la torre fija el lenguaje de la Vigilia que luego usan A y B).

### Dependencias y riesgos

- **E2 no depende del diseño** y se puede hacer primero; sí debe probarse con `/aptitudes locate custodian_temple` en varias semillas
  (riesgo R1 de la auditoría: mundo sin Custodio = sin Damnorath ni Vasos de vida).
- **Frecuencias** (no cambiar sin avisar): campamento 1/200, santuario 1/150, torre 1/240 (`rarity_filter`), Tres Torres región 24, Custodio región 32.
  Las estructuras nuevas deben proponer su frecuencia **relativa** a estas.
- **Límite técnico**: una `Feature` solo escribe dentro de un radio de 15 bloques (31×31) y no puede crear entidades al generar; los jefes los despierta un bloque controlador.
- **Cantidad de bloques/pruebas** crece con cada piel: tope de 5 pieles por estructura.
- **Mundos ya generados** conservan lo existente; solo los chunks nuevos usan el diseño nuevo.

## 5. Checklist de revisión de Claude (se aplica a cada entrega de ChatGPT)

1. ¿Cabe en 31×31 (radio 15) y en la altura prevista? ¿Indica cota de suelo y techo por nivel?
2. ¿Todos los bloques son de **Minecraft 1.21.1** (ids válidos) y la paleta es consistente con la pieza?
3. ¿Cada sala tiene **medidas, posición relativa al origen, función y conexión** con la siguiente?
4. ¿El recorrido se puede completar (accesos, escaleras, puertas) y no hay sala inalcanzable?
5. ¿Los enemigos usan **ids existentes**? ¿Hay ritmo (tensión → calma → clímax → recompensa)?
6. ¿La iluminación evita zonas que generen mobs vanilla sin querer, salvo donde se pida?
7. ¿El lore cumple `AGENTS.md` §3 (sin linajes, razas, pactos ni herencias) y la cronología (`lore/02`)?
8. ¿Los textos están en español con claves propuestas (`structure.aptitudes.<id>.*`) y cortos (≤150 caracteres los de configuración; los de lore, por párrafos)?
9. ¿Esmeraldas? Ninguna estructura **genera** esmeraldas como economía (decisión del autor); el botín propuesto lo respeta.
10. ¿Cada variante por bioma tiene **la misma planta** y solo cambia piel, vegetación y detalles?

## 6. Qué se entrega a la implementación (formato fijo)

Para que Claude/Codex puedan implementarlo sin volver a preguntar, cada entrega de ChatGPT sigue la **plantilla de entrega** de
`PROMPT_CHATGPT_ESTRUCTURAS.md` §0.3: ficha, medidas, planos ASCII por nivel con leyenda, tabla de salas, paleta por zona y por piel,
iluminación, enemigos y botín (temas), textos con claves, y una lista de «pendientes de decisión».

## 7. Criterios de aceptación globales (para las implementaciones futuras)

- Layout en **clase pura** con JUnit (recorrido alcanzable, nada fuera del radio, medidas de jefes).
- `./gradlew build` real antes de decir que compila; textos en los 11 idiomas; `docs/CONFIGURATION.md` si hay opciones nuevas.
- `StructureIndex.record` y `/aptitudes locate|place` para cada estructura nueva.
- Una versión por tarea y por rama; documentación (`CHANGELOG.md`, `AGENTS.md`, `ROADMAP`) al día.
