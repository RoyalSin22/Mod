# Auditoría de memoria del servidor (OPT-1, fases 1–2)

Fecha: 2026-12-08 · Rama `claude/opt1-auditoria-memoria` · Estado: **§5 aprobado por el autor con la opción (a) para las esperas; A1–A4 migrados (§7)**.
Ficha de origen: `docs/PLAN_MAESTRO_PENDIENTES.md` § «OPT — Optimización».

## 1. Alcance y método

- Ámbito: `src/main/java` (lado servidor y común). Fuera de alcance: `src/client/**`, y `mob/ai/**` / `docs/lore/**`
  (otras sesiones; `mob/ai` no declara campos estáticos con colecciones, así que no queda nada fuera del inventario).
- Búsqueda: todos los campos `static` cuyo tipo es `Map`, `Set`, `List`, `Deque` o `Queue` con estado mutable, más los
  **singletons estáticos que guardan mapas de instancia** (`CombatTelemetry`, `ImpactFeedback`, `Parry.BOOK`,
  `XpEvents.DIMINISHING`, `RoleEvents.PLACE_DIMINISHING`, `ModNetworking.LIMITER`, `VersionedCache`).
- Resultado: **160 declaraciones en 76 archivos** (el diagnóstico del plan hablaba de ~64 archivos; la diferencia son
  tablas de datos estáticas y los singletons). De ellas, 35 son **tablas de datos** que se rellenan una vez al iniciar y no
  crecen (§4.5) y 1 solo se usa en el cliente (§4.4). Quedan **124 colecciones con estado** de jugador, criatura o mundo,
  más los 7 singletons citados.
- Para cada una se leyó en el código dónde se añade, dónde se borra y qué gancho la limpia. Ganchos registrados hoy:
  15 `DISCONNECT`, 19 `SERVER_STOPPING/STOPPED`, 9 `ENTITY_UNLOAD` y varios `AFTER_DEATH`.
- **(a) Verificado el 2026-12-09** en las fuentes de `fabric-lifecycle-events-v1` 2.6.0+0865547519 (el módulo de Fabric API
  0.116.6+1.21.1, descargado de maven.fabricmc.net): `ENTITY_UNLOAD` se dispara desde
  `ServerWorldServerEntityHandlerMixin`, al principio de `ServerWorld.ServerEntityHandler.stopTracking`, «antes de que la
  entidad se retire del mundo». Además, `LifecycleEventsImpl` lo dispara para todas las entidades cargadas cuando un mundo
  se cierra (`ServerWorldEvents.UNLOAD`), así que también salta al parar el servidor. Que vanilla llame a `stopTracking` al
  retirar una entidad por cualquier motivo (muerte, `discard()`, descarga del chunk) viene de la cadena de 1.21.1
  `Entity.remove` → `ServerEntityManager.Listener.remove` → `updateLoadStatus` → `stopTracking`; esa parte **no** se ha
  podido leer en esta sesión (sin la caché de Gradle no hay fuentes de Minecraft). Al morir, el evento llega cuando termina la
  animación de muerte (unos 20 ticks después de `AFTER_DEATH`). (b) Las colecciones *dentro* de los `State` de cada kit (p. ej., listas de
  objetivos dentro del estado del jugador) se liberan con su `State`; no se auditaron campo por campo.

### Leyenda

| Severidad | Significado |
|---|---|
| **Alta** | Crece **sin límite con el tiempo de juego** (una entrada por criatura o por evento que no se borra), o conserva estado de un mundo cerrado y **lo reutiliza en el siguiente** (servidor integrado: salir al menú y abrir otro mundo en la misma JVM). |
| **Media** | Acotado, pero no se libera cuando debería: crece con el número de **jugadores distintos** que han entrado desde que arrancó el servidor, o no se vacía al parar. |
| **Baja** | Acotado y se poda solo (caducidad, tope o recorrido periódico); solo le falta la limpieza al parar o es residual. |
| Correcto | Se borra en todos los ciclos que le aplican. |

Columnas: **D** = se limpia en `DISCONNECT` · **S** = en `SERVER_STOPPING/STOPPED` · **M/U** = al morir o descargarse la
entidad · «—» = no aplica · «tick» = se poda en el bucle del servidor.

## 2. Hallazgos de severidad alta

| # | Campo | Clave → valor | Entra | Sale | D | S | M/U | Problema |
|---|---|---|---|---|---|---|---|---|
| A1 | `ability/Signatures.DEATH_MARKS` | UUID de la **víctima** → {dueño, tick de caducidad} | `Signatures` (firma que marca) | solo en `markMultiplier`, si al volver a golpear a esa víctima la marca ya caducó | — | ✗ | ✗ | Una víctima que muere, se descarga o no se vuelve a golpear deja su entrada para siempre. Crece con cada criatura marcada. |
| A2 | `ability/NewRoles.MARKS` | UUID de la **víctima** → {dueño, caducidad, %} | `markTarget`, `registerActives` | `onKill` (si la mata un jugador con ese gancho) y al leerla caducada en `outgoing` | — | ✗ | ✗ | Igual que A1: si la víctima muere por otra causa, se descarga o desaparece, la marca no se borra nunca. |
| A3 | `ability/AbilityState.SCHEDULED` | lista de tareas `{runAt, Runnable}` | `schedule` | `tick`, al vencer | — | ✗ | — | Sin limpieza al parar. En un mundo de un jugador, al salir y abrir otro mundo, `server.getTicks()` vuelve a 0: las tareas pendientes (lambdas que capturan jugadores y mundos del mundo anterior) **retienen ese mundo en memoria y se ejecutan más tarde contra el servidor nuevo**. |
| A4 | `accessory/Accessories.PHOENIX_READY`, `logic/SkillMilestones.SECOND_CHANCE_READY`, `ability/AbilityState.FOREST_REBIRTH_READY`, `ability/Combos.KEYSTONE_COMBO_COOLDOWN` | UUID del jugador → tick del servidor en que vuelve a estar listo | `tryPhoenix`, `trySecondChance`, `tryForestRebirth`, `tryTriggerKeystoneOnCombo` | **nunca** | ✗ | ✗ | — | Memoria: una entrada por jugador distinto (media). Pero el defecto grave es funcional: el valor es un tick de `getTicks()`, que se reinicia con cada servidor. En un mundo de un jugador, tras jugar 7 h en un mundo (≈504 000 ticks) y abrir otro, el Amuleto del fénix y la Segunda oportunidad quedan bloqueados ≈7 h. **No deben borrarse al desconectar** (permitiría reiniciar la espera reconectando); deben vaciarse al parar y podarse al caducar. |

## 3. Hallazgos de severidad media

| # | Campo | Clave → valor | Sale | D | S | M/U | Problema y arreglo propuesto |
|---|---|---|---|---|---|---|---|
| M1 | `ability/ImpactFeedback` (`lastImpact`, `lastBlock`, `lastHeal`, `lastDenied`) | UUID jugador → tick | `forget` solo en `AFTER_DEATH` del jugador | ✗ | ✗ | ✓ muerte | Cuatro enteros por jugador. **Corrección:** ya estaba acotado, porque `due` vacía cada mapa al pasar de 512 entradas (`MAX_TRACKED`); faltaba olvidarlo al desconectar y al parar. |
| M2 | `ability/CombatTelemetry.samples` | (jugador, etiqueta, grupo) → muestra | solo `/aptitudes telemetry reset` | ✗ | ✗ | — | Diagnóstico: cientos de entradas por jugador (una por habilidad y escenario). Es deliberado conservarlo tras desconectar para el informe, pero no tiene tope. Propuesta: vaciar al parar y tope de entradas (como ya hace `firstHits` con `MAX_TRACKED_VICTIMS`). |
| M3 | `world/StructureIndex.QUEUE` | cola de `Pending` (mundo, tipo, posición) desde hilos de generación | `drain` cada segundo | — | ✗ | — | La cola es segura entre hilos (`ConcurrentLinkedQueue`), pero no se vuelca ni se vacía al parar. Lo que quede (≤1 s de generación) se volcaría en el índice **del mundo siguiente** con el mismo id de dimensión. Propuesta: `drain` en `SERVER_STOPPING` (los mundos aún están abiertos) y `clear` en `SERVER_STOPPED`. |
| M4 | `ability/Taunts.READY_AT` | UUID jugador → tick | `SERVER_STOPPED` | ✗ | ✓ | — | Crece con jugadores distintos de la sesión. Mismo caso que A4 (espera): podar caducados, no borrar al desconectar. |
| M5 | `ability/Signatures.BEACONS` | UUID jugador → {dimensión, posición} | al usar de nuevo la firma | ✗ | ✗ | — | Estado de juego (baliza de retorno) que hoy sobrevive a la reconexión dentro de la sesión. Vaciar al parar; si debe borrarse al desconectar es una decisión de diseño (§6). |
| M6 | `ability/HerbalistKit.IMMUNITY` | UUID del **aliado** → {efecto → caducidad} | `tick` (solo jugadores conectados) y `forget` del herbolario | ✗ aliado | ✗ | — | Si el aliado se desconecta con la inmunidad activa, su entrada queda. Añadir el aliado a la limpieza de desconexión. |

## 4. Resto del inventario

### 4.1 Por criatura, con limpieza (baja o correcto)

| Campo | Clave | Sale | D | S | M/U | Severidad |
|---|---|---|---|---|---|---|
| `ability/AbilityState.PACIFIED` | UUID criatura | al leerla caducada y poda cada 200 ticks | — | ✗ | tick | Baja (falta parada) |
| `ability/AbilityState.SUMMONS` | UUID invocación | `tick` (caduca, muere, dueño desconectado), `enforceBudget`, `discardSummonsOf` | ✓ tick | ✗ | ✓ tick | Correcto (sin parada: se poda en el primer tick del servidor siguiente) |
| `ability/AbilityState.PENDING_DISCARD` | lista de `Entity` | cada tick | — | ✗ | — | Baja (referencias fuertes hasta el siguiente tick) |
| `ability/EngineerKit.GADGET_HITS` | UUID víctima | al matar y poda cada 100 ticks | — | ✗ | ✓ | Baja |
| `ability/BerserkerKit.BLEEDS` | UUID víctima | `tickBleeds`, `forget` del dueño | ✓ dueño | ✗ | tick | Baja |
| `ability/Taunts.ACTIVE` | UUID criatura (guarda la entidad) | `tick` y parada | — | ✓ | tick | Correcto |
| `ability/Parry.BOOK` (`ParryRules.Book.marks`) | UUID criatura | `ENTITY_UNLOAD`, poda cada 100 ticks, parada | — | ✓ | ✓ | Correcto |
| `elite/Elites.BLINK_READY` | UUID élite | `ENTITY_UNLOAD`, parada | — | ✓ | ✓* | Correcto (*si U cubre la muerte, §1) |
| `elite/Elites.BARS` | UUID campeón | muerte, recorrido de `syncBossBars`, parada | — | ✓ | ✓ | Correcto |
| `elite/Elites.BOSS_HUD_VIEWERS` | `ServerPlayerEntity` | se rehace cada 20 ticks, parada | ≤1 s | ✓ | — | Correcto |
| `elite/ElitePosture.TRACKED` | UUID criatura (guarda la entidad) | `tick` (terminados), parada | — | ✓ | tick | Correcto |
| `boss/BossManager` (`LOADED`, `ABILITY_READY`, `STRIKES`) | UUID jefe | `forget` en descarga y muerte, parada | — | ✓ | ✓ | Correcto |
| `logic/ThreatManager` (`LOADED` guarda `MobEntity`, `CALLED`, `DEATH_LOOT`) | UUID criatura | descarga, `dropBonus`, parada | — | ✓ | ✓ | Correcto |
| `event/EclipsePursuit.SIGHTINGS` | UUID criatura | descarga, muerte, `forgetPlayer` (desconexión, muerte y cambio de dimensión del jugador), `tick` | ✓ | ✓ | ✓ | Correcto |
| `event/EclipseManager` (`ALIVE`, `LEFTOVERS`) | UUID criatura | descarga, muerte, fin de evento, parada | — | ✓ | ✓ | Correcto |
| `event/WorldEventManager` (`ALIVE`, `FOG_ERRANTES`, `LEFTOVERS`, `METEORS`, `PORTAL_CHECKS`, `FOG_RETIREMENTS`) | UUID / listas de evento | descarga, muerte, fin de evento, `reset` al iniciar y parar | — | ✓ | ✓ | Correcto (`LEFTOVERS` no se quita en descarga pero se vacía en `removeLeftovers`) |
| `world/BossArenas` (`ARENAS`, `LISTENERS` con `ServerPlayerEntity`) | UUID jefe / jugador | descarga, muerte, se rehace en `updateListeners`, `SERVER_STOPPING` | ✓ rehecho | ✓ | ✓ | Correcto |
| `echo/DeathEchoes` (`TRACKS`, `ACTIVE`) | UUID jugador / ecos | desconexión, muerte, `tick`, parada | ✓ | ✓ | ✓ | Correcto |
| `mob/OsarioStrikeGoal.SLOTS` | `ServerWorld` (`WeakHashMap`) → presión | descarga de jugador/Osario, parada | ✓ U | ✓ | ✓ | Correcto |

### 4.2 Por jugador, limpiados al desconectar (correcto salvo parada)

Se limpian desde `RoleManager`/`ProgressManager` (`DISCONNECT`) o desde su propio gancho. Al parar el servidor, vanilla
desconecta a todos los jugadores (`PlayerManager.disconnectAllPlayers`), así que `DISCONNECT` también cubre la parada para
estos mapas (por el flujo de vanilla; no comprobado en partida).

| Campos | Gancho |
|---|---|
| `ability/AbilityManager` (`LAST_SENT_ENERGY`, `SYNERGY_CONTEXT`), `ability/AbilityState` (`RIPOSTES`, `UNDYING`, `UNTOUCHABLE`, `INVULNERABLE`), `role/RoleResources` (4 mapas) | `AbilityManager.forget` |
| Kits de los 20 roles: `STATES` de `Berserker`, `Mage`, `Assassin`, `Herbalist`, `Engineer` (`MINES`, `DOMES`, `EXO` incl.), `Lancer`, `Swordsman`, `Paladin` (`BONDS`), `Necromancer` (`RESURGE_READY`), `Druid`, `Merchant`, `Monk`, `Elementalist`, `Shapeshifter`, `Gunslinger`, `WeaponSummoner`, `Hunter`, `Bard` (`HARMONISTS`), `Warlock`, `Tamer` (`FRENZY_READY`); `BerserkerKit.FISSURES` | `ExtraKits.forget` |
| `ability/RoleMechanics` (`STATES`, `LAST_SENT`, `LAST_SYNC_TICK`), `ability/NewRoles.STATES` | `RoleMechanics.forget` |
| `ability/Keystones` (5 mapas de espera, `LAST_SENT`, `ACTIVE`), `ability/PathEffects.CACHE` | gancho propio de `Keystones` |
| `ability/Combos.COUNTERS`, `ability/RoleArmorSets.ANNOUNCED`, `accessory/Accessories.LAST_HURT`, `logic/XpEvents` (3 líneas base y `DIMINISHING`), `logic/SkillMilestones.LAST_ABSORPTION`, `role/RoleEvents.PLACE_DIMINISHING` | `ProgressManager` |
| `unique/UniqueManager` (`NOTIFIED`, `LAST_PROGRESS`), `unique/UniqueEffects` (7 mapas), `morph/MorphManager` (`TIMED`, `BAT_FLIGHTS`), `souls/SoulsManager.RESTED` | `RoleManager` |
| `ability/Trance` (`GAUGE`, `START`), `ability/SynergyTracker` (2), `party/PartyManager` (`INVITES` también como invitador, y caducidad; `LAST_SYNC`), `guide/GrimoireManager.LAST_REQUEST`, `tutorial/TutorialManager.LAST_SENT`, `rune/RuneSocketing.LAST_USE`, `alchemy/AlchemyBrewing.OPEN_SCREENS`, `logic/ThreatManager.PLAYER_RINGS`, `network/ModNetworking.LIMITER` | gancho propio |
| `boss/GuardTracker.RAISED_AT` | recorrido por tick contra la lista de conectados, parada |
| `tutorial/TutorialManager.PAYING` | `try/finally` dentro del mismo método |

### 4.3 Por mundo o caché de generación

| Campo | Acceso | Límite | S | Severidad |
|---|---|---|---|---|
| `world/DesertTempleFeature.SITES`, `world/ThreeTowersFeature.SITES` | hilos de generación (`ConcurrentHashMap` anidado por `ServerWorld`) | se vacía al pasar de 256 por mundo | ✓ | Correcto. Observación de concurrencia: `size() > 256 → clear()` y `computeIfAbsent` no son atómicos entre sí; como `inspect` es determinista (semilla), una carrera solo repite el cálculo. `computeIfAbsent` bloquea su cubeta mientras `inspect` consulta el generador: no reentra en el mapa, así que no hay interbloqueo. |
| `world/ThreeTowersFeature.PALETTE_STATES` | hilos de generación | nº de bloques de la paleta | — | Correcto (tabla) |
| `world/StructureSearch.JOBS` | hilo del servidor | una búsqueda por petición; se retira al terminar | ✓ | Correcto |
| `world/StructureIndex.QUEUE` | productor: hilos de generación; consumidor: servidor | sin tope; vaciada cada 20 ticks | ✗ | **Media (M3)** |
| `alchemy/AlchemyBrewing.LOADED` | `ServerWorld` → {soporte → estado} | `BLOCK_ENTITY_UNLOAD`, parada | ✓ | Correcto |
| `logic/PlacementTracker.PENDING` | hilo del servidor | tope 4096, vaciada cada tick | — | Correcto |

### 4.4 Solo cliente (fuera de alcance)

`morph/MorphSize.CLIENT` vive en `src/main` pero solo lo escribe `client/ClientMorphs` (`setClient`/`clearClient`): no
consume memoria del servidor.

### 4.5 Tablas de datos (no crecen)

Se rellenan una vez en el arranque o en la primera consulta y su tamaño depende del contenido del mod, no del juego:
`role/RoleTree` (9), `role/EvolvedTree` (3), `role/NodeIcons` (4), `role/KeystoneRules.TABLE`, `role/ExtraFxShapes.TABLE`,
`role/Evolution.TRIALS`, `guide/BestiaryRules` (3 + `ENTRIES`), `ability/Abilities.REGISTRY`, `Signatures.REGISTRY`,
`Ultimates.REGISTRY`, `ability/RoleArmorSets.ATTRIBUTES`, `item/weapon/RoleWeapons` (2), `item/AscendedArmor.PIECES`,
`ability/CombatEvents.LISTENERS`, `logic/PlacementTracker.LISTENERS`, `ability/SynergyRules.WARNED` (mensajes distintos,
finito), `mob/OsarioEntity.ACTION_CLIPS`, `item/ModItems.ACCESSORIES`, `dungeon/DesertTempleLayout` (listas inmutables).

## 5. Propuesta: registro común `util/SessionCleanup`

### 5.1 Problema de diseño actual

Hoy cada sistema registra su propio gancho (15 `DISCONNECT`, 19 de parada, 9 de descarga) o se cuelga de una cadena
manual (`ProgressManager` → `ExtraKits` → 20 kits). Olvidar un eslabón no da error: es una fuga silenciosa (A1–A4, M1–M6).
Además, un `forget` que lanza una excepción corta la cadena y deja sin limpiar a los siguientes.

### 5.2 Diseño

Dos piezas, para poder probar la lógica sin Minecraft:

```java
package dev.aptitudes.util;

/** Registro puro (sin Minecraft): qué limpiar y en qué orden. JUnit. */
public final class SessionCleanup {
	public enum Scope { PLAYER_LEFT, ENTITY_GONE, SERVER_STOPPED }

	// Registro en la inicialización del mod (hilo principal); disparo en el hilo del servidor.
	// CopyOnWriteArrayList: iterar sin bloqueos y sin ConcurrentModificationException si un gancho registra otro.
	private final List<Hook<UUID>> playerLeft = new CopyOnWriteArrayList<>();
	private final List<Hook<UUID>> entityGone = new CopyOnWriteArrayList<>();
	private final List<Hook<Void>> serverStopped = new CopyOnWriteArrayList<>();

	public void onPlayerLeft(String name, Consumer<UUID> action);    // nombre único: duplicado → IllegalStateException
	public void onEntityGone(String name, Consumer<UUID> action);
	public void onServerStopped(String name, Runnable action);

	/** Atajos: registran remove/clear del mapa en los ámbitos indicados y devuelven el mismo mapa. */
	public <V> Map<UUID, V> playerMap(String name, Map<UUID, V> map);  // PLAYER_LEFT + SERVER_STOPPED
	public <V> Map<UUID, V> entityMap(String name, Map<UUID, V> map);  // ENTITY_GONE + SERVER_STOPPED
	public <T extends Collection<?>> T sessionOnly(String name, T c);  // solo SERVER_STOPPED (esperas, A4)

	/** Ejecuta todos los ganchos del ámbito en orden de registro; un fallo no impide los demás. */
	public Report firePlayerLeft(UUID id);
	public Report fireEntityGone(UUID id);
	public Report fireServerStopped();

	public record Report(int ran, List<String> failed) {}
	public static SessionCleanup global();   // instancia única del mod
}
```

```java
/** Enlace con Fabric (no se prueba con JUnit). Se llama una vez desde Aptitudes.onInitialize. */
final class SessionCleanupHooks {
	static void register() {
		DISCONNECT       → global().firePlayerLeft(uuid)
		ENTITY_UNLOAD    → si no es jugador: global().fireEntityGone(uuid)
		SERVER_STOPPED   → global().fireServerStopped()   // tras el DISCONNECT de todos
		// Los fallos se registran con LOGGER.error una vez por gancho y ronda.
	}
}
```

Uso en un sistema (ejemplo, sin cambiar comportamiento):

```java
private static final Map<UUID, Object[]> DEATH_MARKS =
		SessionCleanup.global().entityMap("signatures.death_marks", new HashMap<>());
```

### 5.3 Decisiones y límites

| Decisión | Motivo | Límite |
|---|---|---|
| Registro puro + enlace aparte | Prueba JUnit del orden, del aislamiento de fallos y de los nombres duplicados, como piden §5 y §6 de AGENTS.md | El enlace con Fabric solo se valida en partida |
| Nombres únicos por gancho | Diagnóstico en el registro de errores y detección de registros dobles | Hay que inventar 120 nombres estables (`paquete.campo`) |
| Fallos aislados (`try/catch` por gancho) | Hoy un `forget` que lanza deja sin limpiar al resto | Hay que registrar el fallo, no tragárselo (regla de `silent-failure-hunter`) |
| Las **esperas** (A4, M4) solo se vacían al parar y se podan al caducar | Borrarlas al desconectar permitiría reiniciar el Amuleto del fénix reconectando | No resuelve que sean ticks del servidor; ver §6 |
| `ENTITY_UNLOAD` como único gancho de criatura | Un solo punto en vez de `AFTER_DEATH` + descarga | §1 (a) verificado. Se mantiene también `AFTER_DEATH` en el enlace: limpia en el momento de la muerte en vez de unos 20 ticks después y olvidar dos veces es inocuo |
| No se migran los mapas que ya están bien de golpe | Minimiza el diff y el riesgo de conflictos con otras ramas | Convivirán ganchos antiguos y el registro durante la transición |
| `StructureIndex.QUEUE` queda fuera del registro genérico | Es productor/consumidor entre hilos; necesita `drain` en `SERVER_STOPPING` antes del `clear` | Se trata aparte con la skill `java-concurrency` |

### 5.4 Plan de migración (fase 3, tras aprobación)

1. `util/SessionCleanup` + `SessionCleanupHooks` + `SessionCleanupTest` (orden, aislamiento de fallos, duplicados,
   atajos `playerMap`/`entityMap`/`sessionOnly`, informe).
2. Alta: A1 y A2 con `entityMap`; A3 con `sessionOnly`; A4 con `sessionOnly` + poda periódica de caducados (sin borrar al
   desconectar).
3. Media: M1, M6 con `onPlayerLeft`; M2 con `onServerStopped` + tope; M3 con `drain` en `SERVER_STOPPING` y `clear` en
   `SERVER_STOPPED`; M4, M5 con `sessionOnly`.
4. Baja: añadir parada a `PACIFIED`, `GADGET_HITS`, `BLEEDS`, `PENDING_DISCARD`.
5. Después, y solo si el autor lo pide, mover las cadenas manuales (`ProgressManager`, `RoleManager`, `ExtraKits`) al
   registro. No es necesario para corregir las fugas.

Cada paso sin cambiar cifras ni reglas de juego; documentación en `CHANGELOG.md` y `docs/TESTING.md`.

## 6. Decisiones que necesito del autor

1. **¿Apruebas `util/SessionCleanup` tal como está en §5?** (Sin esto no se migra nada.)
2. **Esperas en memoria (A4, M4):** opción (a) mantenerlas en memoria con ticks del servidor, vaciarlas al parar y podar
   caducadas (sin cambio de juego, salvo que al cambiar de mundo o reiniciar el servidor la espera se pierde, como ya pasa
   en un servidor dedicado); opción (b) pasarlas a `CooldownBook` (persistentes, tiempo del mundo): sobrevivirían a
   reinicios, lo cual **sí** cambia el juego. Recomiendo (a).
3. **Baliza de retorno (M5):** ¿debe sobrevivir a la reconexión dentro de la misma sesión (como hoy) o borrarse al
   desconectar?
4. **Telemetría (M2):** ¿tope de entradas (propongo 20 000) o solo vaciado al parar?

## 7. Estado de la migración

| Paso | Estado |
|---|---|
| `util/SessionCleanup` (puro) + `SessionCleanupHooks` + `SessionCleanupTest` (10 pruebas) | Hecho. API final: `playerMap`, `entityMap`, `sessionOnly` (listas), `sessionMap` (mapas solo de sesión), `readyAtMap` (esperas: parada + poda cada `PERIOD_TICKS` = 1200), `pruneExpired`. |
| A1 `Signatures.DEATH_MARKS`, A2 `NewRoles.MARKS` | Hecho con `entityMap` (muerte/descarga de criatura, desconexión, parada). |
| A3 `AbilityState.SCHEDULED` | Hecho con `sessionOnly`. |
| A4 `PHOENIX_READY`, `SECOND_CHANCE_READY`, `FOREST_REBIRTH_READY`, `KEYSTONE_COMBO_COOLDOWN` | Hecho con `readyAtMap` (opción (a) aprobada). |
| M1 `ImpactFeedback` | Hecho: `onPlayerLeft` + `onServerStopped`. |
| M2 `CombatTelemetry` | Hecho: se vacía al parar, **sin tope** (decisión del autor). |
| M3 `StructureIndex.QUEUE` | Hecho: `drain` en `SERVER_STOPPING` (mundos aún abiertos, se guarda con ellos) y `discardPending` en `SERVER_STOPPED`. Lo que se genere entre ambos eventos no se indexa; `/aptitudes locate` lo encuentra con la búsqueda activa. |
| M4 `Taunts.READY_AT` | Hecho con `readyAtMap` (sigue sin borrarse al desconectar). |
| M5 `Signatures.BEACONS` | **Sin cambios** (decisión del autor: la baliza se queda como está). Riesgo conocido: en un mundo de un jugador, una baliza guardada sobrevive al cambio de mundo en la misma partida. |
| M6 `HerbalistKit.IMMUNITY` | Hecho con `playerMap` (se olvida también al desconectarse el aliado). |
| Baja (`PACIFIED`, `GADGET_HITS`, `BLEEDS`, `PENDING_DISCARD`) | Hecho: `sessionMap` (nuevo atajo: solo se vacía al parar) para los tres mapas y `sessionOnly` para la lista. Su poda periódica no cambia. Observación sin corregir: una entidad añadida a `PENDING_DISCARD` en el último tick antes de parar se guarda con el mundo en vez de retirarse (caso límite; ya ocurría antes). |
| Verificar en el jar que `ENTITY_UNLOAD` salta al morir | Hecho (§1 a): la parte de Fabric está verificada en sus fuentes; la cadena interna de vanilla no se ha podido leer. `AFTER_DEATH` se mantiene como refuerzo. |
