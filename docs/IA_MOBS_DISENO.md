# IA-1 — Marco común de ataques avisados para mobs normales (diseño)

**Estado:** aprobado por el autor el 2026-12-08 con `triggerAnim` (pregunta 1). Fase 2 integrada en `main` (PR #10). Probado en partida por el autor el 2026-12-19. Las tácticas (rodear, flanquear, distancia preferida) llegan en IA-2: `docs/IA2_TACTICA.md`.
**Ficha:** `docs/PLAN_MAESTRO_PENDIENTES.md`, sección «IA — Rediseño de la IA de los mobs».
**Rama:** `claude/ia1-ataques-avisados`.
**Alcance del código (fase 2):** `mob/ai/**` (nuevo), `mob/CustodioEntity`, `mob/EscorificadorEntity`, pruebas y documentación.
No se tocan `boss/**`, `client/**` ni el Osario.

## 1. Punto de partida (leído en el código)

| Pieza | Qué hace hoy | Lo que se aprovecha |
|---|---|---|
| `mob/OsarioStrikeRules` + `OsarioStrikeGoal` | Cuatro ataques con reloj de servidor (`world.getTime()`): `warning`, `impact`, `lastActive`, `cancelBefore`, `duration`; ventana de daño, un solo intento por objetivo (`Execution.firstAttempt`); selección ponderada determinista (semilla de la criatura ⊕ tick) con penalización por repetir; «presión» de hasta 3 Osarios por jugador (`Pressure`); cancelación si el objetivo deja de ser válido antes de `cancelBefore` (media espera); filtro `valid()` con `AbilityState.shouldBlockTarget`; la animación va por un sello `tick << 4 \| acción` en `DataTracker` y el cliente ajusta el tiempo del clip (`adjustTick`). | Casi todo el modelo de tiempos y la ficha de presión. |
| `boss/BossMoveRules` + `AnimatedBossEntity.BossAttackGoal` | Sorteo ponderado por fase, rango y espera; `windup` como cuenta atrás; el golpe es **un tick** (`strike(...)` abstracto); `triggerAnim` por id de ataque; tirada con `getRandom()`. | La idea de repertorio como datos (`Move`) y `triggerAnim` como contrato con GeckoLib. |
| `mob/CustodioEntity` | `MeleeAttackGoal` vanilla; `tryAttack` dispara `keys_turn`. | — |
| `mob/EscorificadorEntity` | `MeleeAttackGoal` vanilla; `tryAttack` dispara `slam`. | — |

**Defecto encontrado (anterior a IA-1):** `tools/models/gen_mob_models.py` (línea 216) escribe las claves del Custodio como
`animation.custodio_cuatro_llaves.idle|walk|keys_turn`, pero `CustodioEntity` pide `idle`, `walk` y `keys_turn`. GeckoLib busca la
clave exacta, así que **hoy el Custodio no reproduce ninguna animación**. El Escorificador (hecho a mano) sí usa `idle`, `walk` y
`slam`. Propuesta: en la migración, el Custodio usa los nombres completos que existen en el JSON (el generador queda como está,
porque `tools/**` está fuera del alcance); la prueba de recursos de §4.3 impide que se repita.

## 2. Estados del goal

```
            objetivo válido                elegido + ficha
 ESPERA ──────────────────────► ACERCARSE ───────────────────► AVISO ──(tick impact)──► GOLPE ──(lastActive+1)──► RECUPERACIÓN ──► ESPERA
   ▲                              │   ▲                           │                       (ventana activa)                 │
   │                              │   └── sin ficha: rodear ──────┘ objetivo inválido                                       │
   └──────── objetivo perdido ────┘       a 2,1 bloques          antes de cancelBefore ──► CANCELADO (4 ticks, media espera) ┘
```

| Estado | Entra | Hace | Sale |
|---|---|---|---|
| ESPERA | Sin objetivo válido | Nada (los goals de vagar/mirar mandan) | Objetivo válido → ACERCARSE |
| ACERCARSE | Objetivo válido, sin ataque | Repath cada 8 ticks; mira al objetivo; cada 4 ticks pide un ataque a `MoveSelectorRules` si está fuera de la espera global y lo ve | Ataque elegido **y** ficha concedida → AVISO; sin ficha → rodea a 2,1 bloques y reintenta en 10 ticks |
| AVISO | `begin` | Navegación parada, orientación bloqueada (`attackYaw`), clip disparado; en `warning` partículas/sonido del mob | `age == impact` → GOLPE; objetivo inválido con `age < cancelBefore` → CANCELADO |
| GOLPE | `impact ≤ age ≤ lastActive` | Barrido geométrico cada tick de la ventana; **un intento por objetivo y ejecución** | `age > lastActive` → RECUPERACIÓN (se libera la ficha) |
| RECUPERACIÓN | Fin de la ventana | Sigue parado hasta `duration` (castigo para el jugador) | `age ≥ duration` → ESPERA/ACERCARSE con espera global y del ataque |
| CANCELADO | Objetivo inválido antes de comprometerse | Libera la ficha, 4 ticks quieto | Media espera del ataque y media global |

Todo el tiempo es `world.getTime()` del servidor (como el Osario), no contadores que dependan de que `tick()` se llame: si el goal
pierde un tick, la ventana no se desplaza. Muerte, descarga de la entidad o cambio de dimensión llaman a `reset()` (libera la ficha).

## 3. Datos y reglas puras (`mob/ai`, sin Minecraft)

### 3.1 `TelegraphedMove` (record)

| Campo | Tipo | Significado |
|---|---|---|
| `id` | `String` | Clave estable del ataque (esperas por id) |
| `clip` | `String` | Clave **exacta** de la animación en el `.animation.json` |
| `shape` | `CONE \| RING \| CIRCLE \| LINE` | Volumen: cono frontal, anillo `[inner, radius]`, círculo centrado a `offset` bloques delante (o bajo el objetivo fijado al iniciar), rectángulo frontal `radius × width` |
| `minRange`, `maxRange` | `double` | Distancia horizontal al objetivo para poder elegirlo (en bloques, dividida por la escala del mob) |
| `radius`, `inner`, `halfAngle`, `offset`, `width`, `minY`, `maxY` | `double` | Geometría (en unidades de escala 1) |
| `warning`, `impact`, `lastActive`, `cancelBefore`, `duration` | `int` ticks | `0 ≤ warning ≤ impact ≤ lastActive < duration`, `cancelBefore ≤ impact`; el constructor lo valida |
| `cooldown` | `int` ticks | Espera propia desde el final |
| `weight` | `int ≥ 1` | Peso base |
| `preferred` | `double` | Distancia ideal: el peso se escala por `1 − |d − preferred| / (maxRange − minRange)` con suelo 0,25 |
| `damage`, `knockback`, `lift` | `double` | Multiplicador de `GENERIC_ATTACK_DAMAGE`, empuje y elevación |
| `needsSight`, `maxAngle` | `boolean`, `double` | Exigir línea de visión y ángulo máximo respecto al frente para empezarlo |

### 3.2 `MoveSelectorRules`

`choose(List<TelegraphedMove>, Context, long sample) → TelegraphedMove | null`, con `Context(distance, angle, seen,
readyAt[] o Map<String,Long>, globalReadyAt, now, last, repeats)`.

1. Sin objetivo (`distance` NaN o negativa) → `null`.
2. Antes de `globalReadyAt` → `null`.
3. Filtra por rango, espera propia, ángulo y visión; quita `last` si `repeats ≥ 2`.
4. Peso entero = `round(weight × factorDistancia × (move == last ? 0,35 : 1) × 100)`.
5. Suma 0 → `null` (objetivo fuera de alcance de todos).
6. Tirada determinista: mezcla de `sample` (UUID del mob ⊕ tick) como en `OsarioStrikeRules.choose`; recorre **en el orden del
   repertorio**, así un empate de pesos se resuelve siempre igual para la misma tirada (reproducible en JUnit).

Además, `TelegraphedGeometry` (puro): `inCone`, `inRing`, `inCircle`, `inLine` contra la caja del objetivo relativa a los pies del mob
(punto más cercano de la caja, no su centro, para que los mobs anchos no esquiven por el centro). Es una copia generalizada de
`OsarioStrikeRules.contact` sin la embestida.

### 3.3 `AttackTokenRules` — «turnos» de grupo

Generaliza `OsarioStrikeRules.Pressure`:

- Cada objetivo tiene una capacidad (por defecto **2** atacantes simultáneos para mobs normales; el Osario conserva su 3 propio).
- Cada ataque cuesta fichas: ligero 1, pesado 2 (campo `cost` del movimiento, por defecto 1). Un mob que ya tiene ficha sobre ese
  objetivo la reutiliza (idempotente).
- **Arrendamiento con caducidad:** cada ficha guarda `tick de caducidad = inicio + duration + 20`. `acquire` purga las caducadas antes
  de decidir. Así, si un mob desaparece sin pasar por `release` (crash del goal, chunk descargado a mitad), la ficha no queda
  bloqueada para siempre y el mapa está acotado por `objetivos × capacidad`.
- `release(target, mob)`, `removeTarget(target)` (jugador desconectado o descargado) y `removeHolder(mob)`.
- Solo se reparten fichas para objetivos **jugadores** (como el Osario); contra invocaciones o mascotas no hay turnos.
- Estado: una instancia por `ServerWorld` en un `WeakHashMap` y limpieza en `SERVER_STOPPED` y `ENTITY_UNLOAD`, igual que el Osario.
  Coordinación con la auditoría de memoria (`docs/AUDITORIA_MEMORIA.md`, otra sesión): este mapa nace ya con caducidad y límites;
  no se toca ese documento.

El pool es **común a todos los mobs del marco** (Custodio + Escorificador + futuros): un jugador con un Custodio y dos
Escorificadores encima recibe como mucho 2 ataques a la vez. El Osario sigue con su `Pressure` hasta que se decida migrarlo.

## 4. Contrato con GeckoLib

### 4.1 Disparo

`TelegraphedAttackGoal` no conoce GeckoLib: llama a `TelegraphedMob.playMove(move)` y la entidad hace
`triggerAnim("action", move.clip())`. Cada entidad registra un `triggerableAnim` por clip de su repertorio en el controlador `action`
(mismo patrón que `AnimatedBossEntity.registerActionAnimations`). No hace falta cambiar nada en `client/**`.

**Decisión de sincronía (recomendada):** `triggerAnim` y no el sello en `DataTracker` del Osario. Diferencia: el sello permite que
un jugador que empieza a ver al mob a mitad del ataque vea el clip en el punto exacto y que `adjustTick` corrija la deriva; con
`triggerAnim` el clip empieza al recibir el paquete (1–2 ticks de latencia más los 2 de transición del controlador) y un jugador que
llega tarde no ve el ataque en curso. Para golpes de 1–1,5 s es aceptable y evita un campo sincronizado nuevo por entidad. Si en
partida se nota el desfase, la fase siguiente añade el sello (sin cambiar las reglas puras).

### 4.2 Tiempos del clip

- `duration` (ticks) = `animation_length × 20`, redondeado; el clip **no** debe hacer `loop`.
- `impact` = tick del fotograma de contacto del clip (el arma toca el suelo o el objetivo). El daño empieza ahí.
- `warning` = tick en el que la pose de preparación ya se lee (arma en alto, núcleo encendido); ahí suenan el aviso y las partículas.
- Regla de legibilidad: `impact − warning ≥ 6` ticks (0,3 s) y `impact ≥ 10` en ataques pesados.

Medidas de los clips actuales:

| Mob | Clip (clave exacta) | Longitud | Preparación | Contacto | Propuesta |
|---|---|---|---|---|---|
| Escorificador | `slam` | 1,0 s = 20 t | brazo arriba a 0,35 s (t 7) | baja a 0,5 s (t 10), raíz más baja a 0,5 s | `warning 4`, `impact 10`, `lastActive 11`, `cancelBefore 8`, `duration 20`; círculo r 1,6 a 1,2 bloques delante |
| Custodio | `animation.custodio_cuatro_llaves.keys_turn` | 1,5 s = 30 t | brazos abiertos a 0,7 s (t 14) | cierre a 1,0 s (t 20) | `warning 8`, `impact 20`, `lastActive 21`, `cancelBefore 16`, `duration 30`; cono 70° r 3,5 |

Son movimientos **provisionales de un solo ataque**: el repertorio propio del Custodio (Barrido de placas, Pulso del núcleo, Sello en
el suelo) es MOB-1, y el del Escorificador (escala, colisión y sincronía de `slam`) es MOB-3. IA-1 solo deja el marco y la
migración con lo que ya existe.

### 4.3 Prueba de recursos

`mob/ai/TelegraphedClipResourcesTest` (JUnit, lee el JSON como texto con Gson, sin Minecraft): para cada repertorio declarado,
comprueba que la clave del clip existe, que no es `loop` y que `|animation_length × 20 − duration| ≤ 1`. Para eso el repertorio de
cada mob vive en una clase pura (`mob/ai/MobMoves`, constantes `CUSTODIO` y `ESCORIFICADOR`), no dentro de la entidad.

## 5. Diferencias con `BossAttackGoal` y por qué no se reutiliza

| Aspecto | `AnimatedBossEntity.BossAttackGoal` | `TelegraphedAttackGoal` (IA-1) | Osario (`OsarioStrikeGoal`) |
|---|---|---|---|
| Ubicación | Clase interna **privada** de `AnimatedBossEntity` | Clase pública en `mob/ai`, se añade a cualquier `MobEntity` que implemente `TelegraphedMob` | Clase de paquete del Osario |
| Tiempo | Cuenta atrás `moveTicks` decrementada en `tick()` | Reloj de servidor (`now − inicio`) | Reloj de servidor |
| Golpe | **Un tick** (`strike` abstracto); cada jefe hace su geometría | Ventana `[impact, lastActive]`, geometría común por forma | Ventana + embestida propia |
| Un golpe por objetivo | No lo garantiza (depende de `strike`) | Sí (`Set<UUID>` por ejecución) | Sí |
| Cancelación | No | Sí, antes de `cancelBefore`, con media espera | Sí |
| Recuperación | `attackRecoveryTicks` opcional | Siempre `duration − lastActive − 1` | Sí (reducida si enfurecido) |
| Selección | `getRandom()`; fase, rango, espera | Determinista (UUID ⊕ tick); rango, espera, ángulo, visión, anti-repetición, distancia preferida | Determinista con contexto propio (niebla, multitud, retirada) |
| Turnos de grupo | No (un jefe) | `AttackTokenRules` común | `Pressure` (3 por jugador) |
| Fases, barra de jefe, postura, parada | Sí | No (MEC-1 lo añadirá aparte) | No |
| Filtro de objetivos | `validAttackTarget` (por defecto solo `isAlive`) | `shouldBlockTarget` + reglas del Osario | `shouldBlockTarget` + equipo + invocaciones |
| Animación | `triggerAnim` | `triggerAnim` (§4.1) | Sello en `DataTracker` |

**Por qué no se reutiliza:** es privada y está acoplada a la herencia de `AnimatedBossEntity` (fases, `ServerBossBar`, postura,
`Elites.CHECKED`, 200 de XP, `cannotDespawn`); usarla obligaría a que Custodio y Escorificador fueran jefes o a tocar `boss/**`,
que está fuera del alcance. Además su modelo de golpe de un tick sin «un intento por objetivo» es el que queremos sustituir.
**Qué sí se reutiliza:** la idea del repertorio como datos y `triggerAnim`. No se importa nada de `boss/**` (ni `BossMoveRules.inArc`):
`mob/ai` queda independiente para que, si el autor lo aprueba más adelante, los jefes puedan pasar a `TelegraphedGeometry` y no al
revés.

**Osario:** no se migra en IA-1. Su `choose` usa contexto exclusivo (niebla densa, multitud, retirada, enfurecido por Amenaza) y la
embestida con `dashContact`; generalizar eso sin cambiar sus resultados exigiría ganchos que hoy no tienen otro usuario.
`OsarioStrikeRulesTest` queda intacta. Se revisará cuando MOB-1/MOB-3 muestren qué ganchos hacen falta de verdad.

## 6. Objetivos válidos y aliados

`TelegraphedAttackGoal.valid(target)` copia la regla del Osario: vivo, mismo mundo, atacable, no compañero de equipo
(`isTeammate`), `canTarget`, **`AbilityState.shouldBlockTarget(mob, target)`** (la única regla de filtrado, `AGENTS.md` §2), no
creativo ni espectador; si no es jugador, solo el objetivo actual, el objetivo fijado o una invocación de jugador que ataca a este
mob. El barrido de área pasa por el mismo filtro: **los mobs del marco no se dañan entre sí ni dañan a otros hostiles** (hoy
`MeleeAttackGoal` solo golpea al objetivo, así que no hay cambio de comportamiento en ese punto) y la línea de visión se comprueba con
un `raycast` de colisión desde los pies hasta el punto de contacto, como el Osario.

## 7. Efectos de balance y rendimiento

- **Daño:** multiplicador 1,0 del ataque actual (8 de daño en ambos). Hoy `MeleeAttackGoal` pega cada 20 ticks sin aviso; con el
  marco, el Escorificador pega como mucho cada `20 + 20` ticks (duración + espera global) y el Custodio cada `30 + 20`: **el DPS
  teórico baja ~50 % (Escorificador, 20 → 40 ticks) y ~60 % (Custodio, 20 → 50 ticks) y el golpe se puede esquivar**. A cambio, los golpes en área pueden tocar a dos jugadores. Si el autor quiere
  mantener la presión, la palanca es el daño del movimiento, no la frecuencia (pregunta 2).
- **Rendimiento:** `canStart()` solo comprueba el objetivo ya asignado por `ActiveTargetGoal` (sin consultas); las consultas de
  entidades ocurren solo en los 1–2 ticks de la ventana y en una caja de `radius × escala`; repath cada 8 ticks. No se cambia la
  búsqueda de objetivos (IA-3).

## 8. Plan de la fase 2 (tras la aprobación)

1. `mob/ai/TelegraphedMove`, `TelegraphedGeometry`, `MoveSelectorRules`, `AttackTokenRules`, `MobMoves` (puros) con JUnit:
   sin objetivo, fuera de alcance de todos, en espera propia y global, empate de pesos (misma tirada → mismo resultado, orden del
   repertorio), anti-repetición, validación de tiempos del record, fichas (capacidad, coste 2, idempotencia, caducidad, liberar,
   quitar objetivo), y geometría (borde del cono, anillo interior, caja que corta el borde).
2. `mob/ai/TelegraphedMob` (interfaz: `moves()`, `playMove`, `onWarning`, `onImpact`) y `mob/ai/TelegraphedAttackGoal`.
3. Migración: `CustodioEntity` y `EscorificadorEntity` sustituyen `MeleeAttackGoal` por el goal y dejan de sobrescribir `tryAttack`;
   Custodio pasa a las claves completas de su JSON. Registro del ciclo de vida de las fichas en `NewMobs.init` **o** en un
   inicializador estático de `mob/ai` (para no tocar `NewMobs`; ver pregunta 4).
4. `mob/ai/TelegraphedClipResourcesTest`.
5. `./gradlew build`; guion manual en `docs/TESTING.md`: aviso visible antes del golpe, daño solo dentro de la ventana (esquivar
   saliendo del área entre `warning` e `impact` no recibe daño), dos mobs no se golpean entre sí, un jugador rodeado por tres recibe
   como mucho dos ataques a la vez, `/effect` de invisibilidad o `shouldBlockTarget` cancela el ataque en aviso.
6. `CHANGELOG.md`, `docs/ROADMAP_APTITUDES.md`, tabla de §2 de `AGENTS.md` y lista de pruebas de §6.

## 9. Preguntas para el autor

1. **Sincronía:** ¿aceptas `triggerAnim` (§4.1) para IA-1, dejando el sello del Osario para cuando haga falta?
2. **Balance:** el DPS teórico baja ~50 % (Escorificador) y ~60 % (Custodio) al tener aviso y recuperación. ¿Lo dejo así (más justo, estilo
   Souls), o subo el multiplicador de daño del movimiento (p. ej. ×1,25)? No cambio valores por defecto sin tu respuesta.
3. **Turnos:** ¿capacidad 2 por jugador, común a todos los mobs del marco? ¿O una opción de configuración
   `mobAttackTokens` (defecto 2, límite 1–8, fila en `CONFIGURATION.md`)?
4. **Registro del ciclo de vida:** ¿puedo añadir una línea en `NewMobs.init` (fuera de la lista de archivos de la ficha) o prefieres
   que `mob/ai` se registre por su cuenta desde `CustodioEntity`/`EscorificadorEntity` la primera vez que se crea el goal?
5. **Defecto del Custodio (§1):** lo corrijo desde Java (claves completas). ¿O prefieres que se corrija en `gen_mob_models.py`
   (tarea de modelos, MOB-1)?

## 10. Decisiones tomadas

| Pregunta | Decisión |
|---|---|
| 1. Sincronía | **`triggerAnim`** (autor, 2026-12-08). |
| 2. Balance | Sin respuesta: se mantiene ×1,0 (no se cambian valores de balance sin el autor). |
| 3. Turnos | Sin respuesta: capacidad fija 2 (`AttackTokenRules.DEFAULT_CAPACITY`), sin opción de configuración. |
| 4. Registro | Sin respuesta: la limpieza de fichas usa el registro común `util/SessionCleanup` de OPT-1 (bloque estático de `TelegraphedAttackGoal`); `NewMobs` no se toca. |
| 5. Custodio | Sin respuesta: corregido desde Java con las claves completas (`MobMoves.CUSTODIO_*`); el generador no cambia. |

Diferencias de la implementación respecto a §3: la selección exige visión siempre (sin campo `needsSight`), el círculo va siempre delante
(no bajo el objetivo) y el reloj de cada ataque es una clase pura aparte (`AttackClock`), probada con JUnit. El golpe usa
`target.damage` con `mobAttack`, como el Osario: no aplica los encantamientos del arma que lleve el mob (los de este marco no llevan).
