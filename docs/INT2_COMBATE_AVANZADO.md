# INT-2 — Parada, mensajes en el suelo y propuesta de «combate avanzado»

Estado: **análisis y diseño.** Decisión del autor (2026-12-08): se conserva `main`; la inmunidad de 3 s (§1.5, punto 1), la postura de élites y campeones (punto 2) y el golpe de gracia dentro del tope (punto 3) ya están portados. Tarea INT-2 de `docs/PLAN_MAESTRO_PENDIENTES.md`.
Fecha: 2026-12-08. Base: `main` en `b4b088c` y `origin/claude/c7-combate-avanzado` (5 commits; base común `3381cce`, anterior a
V84–V99).

Restricciones que respeta este documento: nada de linajes, razas, pactos ni herencias; estamina y rodar (C7 · S4) quedan
**aplazados** y solo aparecen como opción; `mob/ai/**` es de IA-1 y aquí solo se define el contrato con él; no se tocan `docs/lore/**`.

---

## 1. Comparativa `main` frente a `claude/c7-combate-avanzado`

### 1.1 Qué hay en cada lado

| Pieza | `main` | Rama `c7-combate-avanzado` |
|---|---|---|
| Parada | `ability/Parry` (95 líneas) + `logic/ParryRules` (92) | `combat/Parries` (133) + `combat/ParryRules` (99) + refactor de `elite/ElitePosture.drain` |
| Mensajes en el suelo | `message/GroundMessages` (220), `GroundMessageRules` (152), `GroundMessageState` (74), `command/GroundMessageCommand` | `social/GroundMessages` (299), `GroundMessageRules` (95), `GroundMessageState` (234), `MessageCatalog` (77), `item/AshChalkItem`, `command/GroundMessageCommand`, 3 payloads, cliente `client/social/*` (2 clases, 280 líneas), textura del glifo, receta, logro |
| Ecos de muerte (S6) | `echo/DeathEchoRules`, `DeathEchoes` | — (no existe) |
| Tamaño total | ≈ 955 líneas de Java + pruebas | 59 archivos, +3 680 líneas (incluye 119 claves × 10 idiomas) |

### 1.2 Parada (C7 · S3)

| Criterio | `main` (`ability/Parry`) | Rama (`combat/Parries`) |
|---|---|---|
| Momento del gancho | `AFTER_DAMAGE` con `blocked == true`: actúa **después** de que el escudo vanilla bloquee | `ALLOW_DAMAGE` en `RoleEvents`, **antes** de las demás defensas; anula el golpe por sí misma |
| Condición «de frente» | Implícita (la decide el escudo vanilla) | Propia: `ParryRules.fromFront` replica `blockedByShield` (probada) |
| Daño que ignora escudos | Implícito (vanilla no bloquea) | Explícito: `DamageTypeTags.BYPASSES_SHIELD` |
| Ventana | `GuardRules.PERFECT_WINDOW_TICKS` (4 ticks) vía `GuardTracker` | La misma: una sola definición en ambos |
| Contra criatura normal | Lentitud VII + Debilidad V durante `parryStunTicks` y para la navegación | Lentitud V durante `parryStunTicks`, para la navegación **y anula sus golpes cuerpo a cuerpo mientras dure** |
| Contra élite | Igual que normal (aturdida) | Quita postura (`GuardRules.PARRY_POSTURE_DAMAGE` = 25) con `ElitePosture.drain`, coherente con los jefes |
| Contra campeón | Excluido | Quita postura (como élite) |
| Jefes excluidos | Animados, Wither, Dragón, Warden y jefes con etiqueta `BossKind` | **Solo** `AnimatedBossEntity`: el Warden, el Wither, el Dragón y los jefes v33 con etiqueta **podrían aturdirse** (fallo a corregir si se elige la rama) |
| Invocaciones del jugador | No excluidas explícitamente (no suelen atacar al dueño) | Excluidas (`AbilityState.isSummon`) |
| Inmunidad tras aturdir | **No hay**: un grupo puede encadenar aturdimientos (riesgo de bloqueo permanente; validar en partida) | `STUN_IMMUNITY_TICKS = 60` (3 s) |
| Empuje | No | 0,4 hacia atrás en las dos salidas |
| Golpe de gracia | `Book` puro (criatura → jugador, caducidad, `consume` una sola vez); ×1,5 acotado a [1, 4] | Mapa `EXPOSED`; ×1,5 acotado a [1, 3]; se consume al usarse |
| Dónde se aplica el ×1,5 | `RolePassives.modifyOutgoingDamage`, sobre `amount` junto al Trance: **fuera** del tope combinado del mod | Dentro de `multiplier`, **antes** del tope combinado del mod: no permite remates por encima del tope |
| Aviso al jugador | Texto en la barra de acción (`parry.aptitudes.success` / `finisher`), partículas y sonidos vanilla | Solo partículas y sonidos vanilla (sin texto) |
| Estado en memoria | `Book`; poda cada 100 ticks, `ENTITY_UNLOAD`, `SERVER_STOPPED` | Dos `HashMap`; poda cada 20 ticks y `SERVER_STOPPED` (sin `ENTITY_UNLOAD`) |
| Configuración | `parryEnabled`, `parryStunTicks` = 40 (0–200), `parryFinisherTicks` = 60 (10–200), `parryFinisherMultiplier` = 1,5 (1–4, NaN → 1,5) | `combatParryEnabled`, `parryStunTicks` = **30** (0–200), `parryGraceTicks` = 40 (0–200), `parryGraceMultiplier` = 1,5 (1–3, no finito → 1,5) |
| Pruebas | `logic/ParryRulesTest` (7), `config/ParryConfigValidationTest` (4) | `combat/ParryRulesTest` (8, incluye `fromFront`), `config/ParryConfigValidationTest` (3) |
| Payloads C2S | Ninguno | Ninguno |
| Mixins | Ninguno | Ninguno (toca `RoleEvents`, `RolePassives`, `ElitePosture`) |

### 1.3 Mensajes en el suelo (C7 · S5)

| Criterio | `main` (`message/*`) | Rama (`social/*`) |
|---|---|---|
| Cómo se escribe | `/aptitudes message <frase>` | Tiza de ceniza (`ash_chalk`, receta) sobre la cara superior de un bloque → pantalla `GroundMessageScreen` |
| Contenido | 12 frases fijas (`PHRASES`) | 12 plantillas × 61 palabras en 5 categorías (`MessageCatalog`), guardadas por clave |
| Representación | Dos entidades vanilla por nota: `text_display` + `interaction`, enlazadas por etiqueta y UUID derivado | Estado por dimensión + sincronización S2C; el cliente dibuja un glifo (`ground_glyph.png`) y lee las notas en el HUD a 4 bloques |
| Valorar | Clic derecho sobre la `interaction` (`UseEntityCallback`), una vez, nunca la propia | Payload C2S `GroundMessageRatePayload` |
| Recompensa | No | Curación (2,0) y XP (5) al autor con tope diario 5, una por valorador y día, nada dentro del grupo ni con notas de menos de 1 min; logro `ash_chronicler` (10 valoraciones) |
| Límites | 3 por jugador, espera 30 s, caducan a los 7 días | 10 por jugador (se expulsan las más antiguas), 4 por chunk, separación 2 bloques, caducan a los 30 días (0 = nunca) |
| Payloads C2S y validación | **Ninguno** (comando de Brigadier y clic sobre entidad: los valida vanilla) | `GroundMessageWritePayload(BlockPos, String≤32, String≤32)`: `RequestLimiter` (20 ticks), tiza en una mano, catálogo, no espectador, alcance 6 desde los ojos, `validSpot` (suelo sólido, hueco sin colisión ni fluido, dentro de límites), `canPlayerModifyAt` (protección de spawn), espaciado y tope por chunk. `GroundMessageRatePayload(UUID)`: limitador (10 ticks), nota existente, no espectador, no autor, no repetida, distancia ≤ 6. **Validación correcta y completa.** |
| Payloads S2C | Ninguno | `GroundMessageSyncPayload` cada 40 ticks por jugador, solo si cambia (`LAST_SENT`), radio 48, tope `MAX_NOTES` |
| Coste en servidor | Despreciable (entidades vanilla; caducidad cada 200 ticks) | Cada 40 ticks recorre **todas** las notas de la dimensión por jugador (O(jugadores × notas)); aceptable con los topes, pero escala peor; sin índice por chunk |
| Configuración | `groundMessagesEnabled`, `groundMessagesPerPlayer` = 3, `groundMessageLifetimeDays` = 7, `groundMessageCooldownSeconds` = 30 | `groundMessagesEnabled`, `groundMessagesPerPlayer` = **10**, `groundMessagesPerChunk`, `groundMessageLifetimeDays` = **30**, `groundMessageMinSpacing`, `groundMessageShowAuthor`, `groundMessageRewardHeal`, `groundMessageRewardXp`, `groundMessageRewardsPerDay` |
| Pruebas | `message/GroundMessageRulesTest` (8), `config/GroundMessageConfigValidationTest` (3) | `social/GroundMessageRulesTest` (6), `social/MessageCatalogTest` (4) |
| Idiomas | Pocas claves (`message.aptitudes.*`) | 119 claves × 10 idiomas, con filas en `tools/lang/ui_catalog.py` y `config_catalog.py` |
| Interfaz | Ninguna nueva | Pantalla propia (debe caber en 426×240) y opción en `HudConfigScreen` |

### 1.4 Coste de mantenimiento y riesgos de integrar la rama

| Riesgo | Detalle |
|---|---|
| **Colisión de configuración** | Mismos nombres con otro valor por defecto: `parryStunTicks` (40 frente a 30), `groundMessagesPerPlayer` (3 frente a 10), `groundMessageLifetimeDays` (7 frente a 30). Un mundo con el JSON de `main` mantendría los valores viejos sin que nadie lo note; haría falta una revisión de `ConfigMigration` y una decisión de balance del autor (AGENTS §5: no cambiar valores por defecto sin preguntar). |
| **Colisión de pruebas** | Las dos tienen `config/ParryConfigValidationTest` (mismo nombre y paquete: prohibido por AGENTS §6). |
| **Doble enganche** | Integrar ambas paradas a la vez aturdiría dos veces (ALLOW_DAMAGE + AFTER_DAMAGE) y multiplicaría el golpe de gracia dos veces. Es una u otra, nunca las dos. |
| **Rama envejecida** | Base anterior a V84–V99: conflictos seguros en `AptitudesConfig`, `ModItems`, `ModNetworking`, `Achievement`, `RoleEvents`, `RolePassives`, `CHANGELOG`, `ROADMAP`, `TESTING` y los 10 archivos de idioma. |
| **Superficie de red** | La rama añade 2 C2S y 1 S2C: más puntos que mantener validados (aunque hoy lo están). |
| **Jefes vanilla** | Ver §1.2: el Warden y los jefes con etiqueta no están excluidos en la rama. |

### 1.5 Recomendación

**Conservar `main` como base y portar piezas concretas de la rama**, en dos tandas independientes:

**Parada — portar de la rama a `ability/Parry` / `logic/ParryRules` (sin cambiar sus nombres ni su gancho `AFTER_DAMAGE`):**
1. **Inmunidad tras aturdir** (`STUN_IMMUNITY_TICKS`, `canStun`, `immuneUntil`) — corrige el riesgo de bloqueo encadenado. **Hecho** (`ParryRules.STUN_IMMUNITY_TICKS`, `Book.canStun`/`markStunned`).
2. **Élites y campeones con postura** en lugar de aturdimiento o exclusión: requiere el refactor `ElitePosture.drain(...)` de la rama
   (público, sin cambio de comportamiento para los golpes normales). **Hecho** (decisión del autor).
3. **Golpe de gracia dentro del tope combinado**: mover el ×1,5 al `multiplier` de `modifyOutgoingDamage` (como hace la rama) para que
   no esquive el tope. **Hecho** (decisión del autor).
4. **Anular el golpe cuerpo a cuerpo de una criatura aturdida** (en vez de confiar en Debilidad V, que reduce el daño pero no
   cancela el golpe; comprobar en partida qué efectos secundarios de ataque siguen llegando). Se puede hacer en `RolePassives.allowIncomingDamage` sin un segundo enganche.
5. `fromFront` y la prueba correspondiente **solo** si se adopta la fase A de §2 (ventana con animación) y hace falta decidir el frente
   sin depender del bloqueo vanilla; si no, no aporta.
6. Mantener de `main`: exclusión de Warden, Wither, Dragón y jefes `BossKind`; texto en la barra de acción; `ENTITY_UNLOAD`.

**Mensajes en el suelo — `main` se queda; de la rama, solo con decisión del autor:**
- **Barato y sin red nueva:** ampliar las 12 frases de `main` con el esquema «plantilla + palabra» de `MessageCatalog` (puro, con su
  prueba renombrada, p. ej. `message/MessageCatalogTest`), elegido con un segundo argumento del comando. Las notas siguen siendo
  `text_display`.
- **Opcional:** la Tiza de ceniza como forma de escribir (objeto + pantalla + 1 payload C2S con la validación de la rama), y las
  recompensas con su freno anti-granja (`GroundMessageRules.rewards`, ya probado). No es «combate»: se puede aplazar sin perder nada.
- **No portar:** el estado sincronizado por S2C y el dibujo propio del glifo (duplica lo que ya hacen las entidades vanilla y añade el
  coste O(jugadores × notas)).

Después de portar, la rama `claude/c7-combate-avanzado` se archiva sin fusionar.

---

## 2. Propuesta de «combate avanzado» por fases

### 2.0 Base que ya existe en `main` (no se reimplementa)

| Pieza | Dónde | Uso en la propuesta |
|---|---|---|
| Parada y golpe de gracia | `ability/Parry`, `logic/ParryRules`, `boss/GuardTracker`, `GuardRules` | Núcleo de la fase A |
| Postura de élites y jefes | `elite/ElitePosture`, `boss/PostureRules`, `AttackTags` | Fases A y D |
| Combos | `ability/Combos`, `logic/ComboCounter`, `hud/ComboHud` | Fase C |
| Posturas de combate (V98, piloto de 4 roles) | `logic/StanceRules`, `client/fx/StanceClient`, capa PAL 1100 | Fases B y C |
| Gestos del cuerpo (V78, PAL) | `client/fx/PlayerAnims` (capa 1500), `logic/PlayerAnimIds`, `tools/models/gen_player_animations.py` | Todas las animaciones del jugador |
| Feedback compartido (V96) | `ability/ImpactFeedback`, `logic/ImpactFeedbackRules`, `FxIds` 64–66 | Señales de parada, cargado y castigo |
| Bus de combate y telemetría (V94) | `ability/CombatEvents`, `CombatTelemetry` | Medir el efecto de cada fase antes de equilibrar |
| Efectos por evento | `network/FxEventPayload`, `logic/FxIds` (máx. 70), `FxEvents` | Ids nuevos al final (71+) |
| Ataques avisados de jefes y Osario | `boss/AnimatedBossEntity`, `BossMoveRules`, `mob/OsarioStrikeGoal` | Contrato con IA-1 (fase D) |

Principios comunes a todas las fases: autoridad del servidor (el cliente solo dibuja), fórmulas en clases puras con JUnit, cada opción
nueva con valor por defecto seguro, límite en `validated(...)`, fila en `docs/CONFIGURATION.md` y tooltip en `config_catalog.py`;
animaciones generadas (nunca JSON a mano); ningún mixin nuevo salvo necesidad demostrada.

### Fase A — Parada legible (consolidar S3 + animación propia)

> **Estado (2026-12-09): implementada salvo el clip GeckoLib `stagger` (pasa a la fase D, con IA-1). La parada tardía y la parada en PvP se añadieron después (decisiones A3 y A4).** Gestos `parry_deflect`/`parry_riposte` en `combat.json`, `FxIds.PARRY`/`RIPOSTE` (71–72) con `client/fx/ParryClientFx`, sonidos
> `parry_perfect`/`parry_riposte` y anulación del golpe cuerpo a cuerpo de la criatura aturdida. Sin probar en partida.

**Mecánica.** La parada de `main` con las piezas 1–4 de §1.5. Además, un **resultado graduado** sin cambiar la ventana:
`PERFECT` (0–4 ticks: aturde o quita postura y abre golpe de gracia) y, opcional, `LATE` (5–8 ticks: solo desvía el empuje, sin
aturdir). La ventana sigue siendo la de `GuardRules`: una sola definición para mobs y jefes.

**Animación.**
- Jugador (PAL, capa 1500, gesto corto de 6–8 ticks): `parry_deflect` (el escudo barre hacia fuera) y `parry_riposte` (estocada del
  golpe de gracia). Se disparan por un evento `FxIds.PARRY` (71) y `FxIds.RIPOSTE` (72) con el `FxEventPayload` existente; nada de
  payload nuevo.
- Mobs con GeckoLib (Osario, Custodio, Escorificador y jefes): clip `stagger` reproducido como animación disparada mientras dure el
  aturdimiento. Mobs vanilla: sin clip; basta con partículas + sonido + empuje.
- Sonido propio `parry_perfect` / `riposte` con `tools/audio/gen_sounds.py`.

**Archivos.** `ability/Parry`, `logic/ParryRules` (ampliar), `elite/ElitePosture` (`drain` público), `ability/RolePassives`,
`logic/FxIds`, `ability/FxEvents`, cliente `client/fx/FeedbackClientFx` o un `ParryClientFx` nuevo, `logic/PlayerAnimIds`,
`tools/models/gen_player_animations.py` → `player_animations/combat.json`, `tools/audio/gen_sounds.py`.

**Pruebas JUnit (puras).** `ParryRulesTest` (ampliar: inmunidad, graduado, límites de ventana 4/5/8/9, NaN), nueva
`logic/ParryOutcomeRulesTest` si el graduado se separa; `PlayerAnimationResourcesTest` cubre el JSON nuevo.

**Riesgos de balance.** La inmunidad **reduce** la fuerza actual (bien). Meter el ×1,5 dentro del tope puede bajar remates altos.
Postura en élites hace la parada más fuerte contra ellos que hoy (25 de 60 de postura por parada: tres paradas rompen a un élite).

**Decisiones del autor (2026-12-08/09).** (A1) Élites y campeones con postura: **sí**. (A2) Golpe de gracia dentro del tope: **sí**. (A3) Parada
tardía: **sí** (`parryLateTicks`, hecho). (A4) PvP: **sí, según el fuego amigo que decide el líder del grupo** (`parryPvp`, hecho).

### Fase B — Golpe cargado

> **Estado (2026-12-22): implementada** (`logic/ChargeRules`, `ability/ChargedStrikes`, `FxIds.CHARGE_READY`/`CHARGED_STRIKE` 73–74,
> gesto `charged_strike`, sonidos `charge_ready`/`charged_strike`, opciones `chargedStrike*`). La carga se deduce del jugador quieto o agachado con
> el arma; no depende de la postura visual V98 (es solo del cliente). Sin probar en partida.

**Mecánica.** Mantener el clic de ataque no existe en vanilla para cuerpo a cuerpo, así que se propone **sin entrada nueva**: un
golpe dado con el ataque totalmente cargado (`getAttackCooldownProgress == 1`) tras **quedarse quieto o agachado** `N` ticks con
el arma en mano y la postura activa (V98) se convierte en golpe cargado: +daño de postura, empuje y rompe la guardia de escudos de
criaturas. La regla pura decide «cargado / normal» a partir de ticks quieto, progreso del ataque y si la postura está activa; el
servidor lo calcula con datos que ya tiene (sin payload C2S). Alternativa con entrada propia (tecla de carga) → requiere un C2S
limitado con `RequestLimiter` y validación de arma y espera; **no recomendada** para la primera entrega.

**Animación.** PAL: `charge_hold` (bucle en la capa de posturas 1100, sustituye la postura mientras carga) y `charge_release`
(1500). Señal de carga completa: brillo del arma en el cliente y sonido corto; el cliente lo deduce de su propio estado, el servidor
decide el efecto.

**Archivos.** `logic/ChargeRules` (puro, nuevo), `ability/ChargedStrikes` (nuevo, gancho en `RolePassives.modifyOutgoingDamage`
dentro del `multiplier`), `logic/StanceRules` (exponer «quieto con postura»), cliente `fx/StanceClient`, `PlayerAnims`,
`gen_player_animations.py`.

**Pruebas.** `logic/ChargeRulesTest`: umbral exacto, carga perdida al moverse, sin arma, progreso < 1, tope de bonificación.

**Riesgos de balance.** Se apila con combos, Trance, Sendas y críticos: el bonus va **dentro** del tope combinado. Puede hacer que
quedarse quieto sea óptimo contra mobs lentos: la carga debe exigir 1–1,5 s y cancelarse al recibir daño.

**Decisiones del autor.** (B1) **Decidido: sin tecla nueva.** (B2) **Decidido: cuerpo a cuerpo, lanzas y armas de evolución.** (B3) **Decidido: sí rompe escudos de jugadores.** Texto original: (B2) ¿Solo armas cuerpo a cuerpo o también lanzas y
armas de evolución con reglas propias? (B3) ¿Rompe escudos de jugadores?

### Fase C — Encadenamiento con las posturas (estilos de pelea)

> **Estado (2026-12-22): implementada y aprobada por el autor** («Valen así», C1 y C2): cifras en `logic/ChainRules`,
> estilo por rol principal en `ability/ChainStyles`, opción `combatChains`. Cambios respecto al plan: el remate cargado con combo alto se hizo como
> «carga en la mitad de tiempo» y el Bersérker conserva el aturdimiento al parar y gana el doble de Furia. Sin probar en partida.

**Mecánica.** Unir combos, posturas, parada y golpe cargado en cadenas cortas legibles, sin teclas nuevas:
- **Parada → réplica:** el golpe de gracia cuenta +2 en el combo (`ComboCounter`).
- **Combo ≥ X → remate cargado:** si el combo está alto, el golpe cargado no necesita tiempo quieto completo (la mitad).
- **Postura por rol (EST-1):** cada rol piloto aporta un modificador pequeño a la cadena (p. ej., Lancero: alcance del golpe
  cargado; Monje: ventana de réplica más larga; Bersérker: la parada no aturde pero da Ira). Tabla de datos pura, no código por rol,
  con el enganche en `ability/ExtraKits` si un rol lo necesita.

**Animación.** Variantes de los gestos de A y B por rol piloto (4) en `player_animations/stance.json` / `combat.json`; las 16
restantes heredan las genéricas hasta EST-1/ANI-1.

**Archivos.** `logic/ChainRules` (puro, nuevo: transiciones y bonificaciones), `logic/StanceRules` (tabla por rol),
`ability/Combos`, `ability/Parry`, `ability/ChargedStrikes`, `ability/ExtraKits` (solo si un rol lo pide).

**Pruebas.** `logic/ChainRulesTest` (tabla de transiciones completa, sin bucles infinitos, topes), ampliación de
`StanceRulesTest`.

**Riesgos de balance.** Es la fase con más apilamiento: exigir telemetría (V94) antes y después; todo bonus dentro del tope.
Puede desequilibrar los roles piloto frente a los 16 sin postura: activar por rol o con opción `combatChains`.

**Decisiones del autor.** (C1) ¿Activar solo para los 4 roles piloto hasta que EST-1 cubra los 20? (C2) ¿Qué identidad de cadena
para cada rol piloto?

**Respuesta (2026-12-22): «Valen así».** (C1) La cadena común (réplica ×2 en el combo, carga rápida con combo ≥ 3, +10 de
recurso al parar) vale para los 20 roles; solo los 4 roles con postura llevan matiz propio. (C2) Bersérker ×2 de Furia al parar,
Lancero golpe cargado que empuja, Monje golpe de gracia abierto un 50 % más y Mago carga un 25 % antes.

### Fase D — Respuesta de los mobs (coordinada con IA-1)

> **Estado (2026-12-22): implementada, sin probar en partida.** Decisiones del autor: tocar `mob/ai` (IA-1 ya en main), avisos
> dorado (se para) y rojo (se esquiva), etiquetas propuestas para el Custodio y el Escorificador, y el clip `stagger` lo hace
> ChatGPT (`docs/PROMPT_CHATGPT_TAMBALEO.md`; hasta entonces el mob se queda quieto sin clip). Cambios respecto al plan: en
> lugar de una interfaz `ParryReceiver`, el goal expone dos métodos estáticos (`strikeTags`, `stagger`) que `ability/Parry`
> llama; los ataques `UNBLOCKABLE` usan el tipo de daño `aptitudes:unblockable_strike` (etiqueta `minecraft:bypasses_shield`).

**Mecánica.** Que los mobs **respondan** a las herramientas del jugador, usando el marco `mob/ai` de IA-1 cuando exista:
- Cada `TelegraphedMove` de IA-1 declara etiquetas de `AttackTags` (`PARRYABLE`, `HEAVY`, `UNBLOCKABLE`…): la parada consulta esas
  etiquetas en lugar de «cuerpo a cuerpo directo» para los mobs migrados. Un ataque avisado `UNBLOCKABLE` (aviso rojo) enseña a
  esquivar; uno `PARRYABLE` (aviso dorado) enseña a parar.
- Al ser parado, el objetivo de IA-1 pasa a su estado *recuperarse* y reproduce `stagger` en lugar de seguir el ciclo.
- Mobs con escudo o guardia (MEC-1, después): el golpe cargado de la fase B rompe su guardia.

**Contrato propuesto con IA-1 (sin tocar `mob/ai/**` desde aquí):** un método puro en el marco, p. ej.
`TelegraphedMove.tags()`, y un evento o interfaz `ParryReceiver` (`onParried(player, outcome)`) que implemente
`TelegraphedAttackGoal`; `ability/Parry` solo lo llama si la entidad lo implementa. Así la parada no depende del marco y el marco no
depende de la parada.

**Animación.** GeckoLib: cada mob migrado necesita `stagger` y, para los ataques avisados, el clip con su tick de impacto (contrato de
IA-1). Los avisos (color del brillo o partículas) los da el propio marco.

**Archivos.** Lado combate: `ability/Parry`, `logic/ParryRules` (resolver por etiquetas), `boss/AttackTags` (si faltan etiquetas). Lado
IA-1 (otra sesión): `mob/ai/TelegraphedMove`, `TelegraphedAttackGoal`, modelos y clips.

**Pruebas.** `ParryRulesTest` con etiquetas (`PARRYABLE` sí, `UNBLOCKABLE` no, sin etiquetas → regla actual).

**Riesgos de balance.** Los mobs con ataques avisados serán más fáciles para quien domine la parada y más duros para quien no:
ajustar el daño de los ataques `UNBLOCKABLE`.

**Decisiones del autor.** (D1) ¿Esperar a IA-1 o adelantar la parte de etiquetas en jefes/Osario? (D2) ¿Colores del aviso (dorado
= parable, rojo = imparable)?

**Respuesta (2026-12-22).** (D1) IA-1 ya está en main: se hace sobre su marco. Los jefes animados ya paraban por etiquetas
(`GuardRules`) y no cambian. (D2) Dorado y rojo. Etiquetas: barrido de placas `PARRYABLE`; pulso del núcleo `GROUND` (se
bloquea, no se para); sello en el suelo `UNBLOCKABLE` + `GROUND`; golpe aplastante del Escorificador `PARRYABLE` + `HEAVY`.

### Fase E (opcional, aplazada) — Estamina y esquiva

Solo como opción para cuando el autor la reabra: barra de aguante que gaste el golpe cargado, la parada fallida y una esquiva corta
(sin tecla nueva: doble toque de dirección o Mayús + salto). Reutilizaría el bloque «Barras de estado» del HUD (v66). **No es
requisito de ninguna fase anterior**: A–D funcionan sin ella.

### Orden y dependencias

| Fase | Depende de | Tamaño | Prueba en partida necesaria |
|---|---|---|---|
| A | Decisión de §1.5 | Pequeño | Sí: ventana, inmunidad, élites |
| B | A (sonidos y ids comunes) | Medio | Sí: sensación de la carga |
| C | A, B y prueba de las posturas V98 (EST-1) | Medio | Sí: balance por rol |
| D | IA-1 aprobado y en `main` | Pequeño en combate, grande en IA | Sí: avisos legibles |
| E | Decisión del autor (S4) | Grande | — |

---

## 3. Preguntas abiertas para el autor

1. **INT-2:** ¿Conservamos la parada y los mensajes de `main` y portamos solo las piezas de §1.5 (recomendado), o prefieres la
   implementación de la rama?
2. **Inmunidad tras aturdir** (3 s): ¿de acuerdo en portarla ya, como corrección?
3. **Élites y campeones:** ¿aturdidos (como hoy `main`, campeones excluidos) o con daño de postura (como la rama)?
4. **Golpe de gracia y tope combinado:** ¿lo metemos dentro del tope (puede bajar remates actuales)?
5. ~~**Valores por defecto en conflicto**~~ **Decidido (2026-12-08):** se quedan los de `main`: aturdimiento 40 ticks, 3 notas por jugador, caducidad 7 días. Sin cambios de código.
6. **Mensajes en el suelo:** ¿quieres la Tiza de ceniza y su pantalla, el catálogo «plantilla + palabra» por comando, las
   recompensas al autor, o nada de eso por ahora?
7. ~~**Golpe cargado**~~ **Decidido (2026-12-08):** sin tecla nueva (quieto o agachado con postura activa + ataque cargado al máximo); sin payload C2S.
8. **Encadenamiento:** ¿solo para los 4 roles con postura hasta completar EST-1?
9. **IA-1:** ¿esperamos a su marco para la fase D o adelantamos las etiquetas `PARRYABLE`/`UNBLOCKABLE` en jefes y Osario?
10. **Estamina y esquiva (S4):** siguen aplazadas; ¿alguna condición para reabrirlas?
11. **PvP:** ¿la parada y el golpe cargado deben seguir sin afectar a jugadores?
