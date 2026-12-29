---
name: aptitudes-mundo
description: Usa cuando vayas a crear, cambiar o depurar contenido de mundo del mod Aptitudes - estructuras, worldgen, Features, templos, dungeons, Tres Torres, campamentos, santuarios, cofres y botín, locate y place, bloques temporales, eventos del mundo (Niebla de almas, Lluvia de brasas, Eclipse), cripta, controladores de mazmorra o amenaza por distancia.
---

# Mundo, estructuras y eventos de Aptitudes

**Principio central:** el plano y las reglas de flujo son puros y deterministas; la `Feature` o el controlador solo los aplican. Lo ya generado en mundos guardados debe seguir funcionando.

## Antes de empezar

1. Lee `.agents/skills/aptitudes-mundo/references/sistemas.md` (inventario de lo que ya existe).
2. Lee el diseño (`docs/V89_REDISENO_TEMPLO.md`, `docs/V86_DUNGEON_COLOSO.md`, `docs/PLAN_ESTRUCTURAS.md`, `docs/AUDITORIA_ESTRUCTURAS.md`).
3. Para bloques, paletas y siluetas usa la skill `aptitudes-estilo-vanilla`.

## Dónde va cada cosa

Rutas abreviadas bajo `src/main/java/dev/aptitudes/`.

| Qué | Dónde |
|---|---|
| Features y su alta en biomas | `world/ModWorldGen` |
| Plano puro de una estructura grande | `dungeon/<Nombre>Layout` o `temple/<Nombre>Layout` |
| Flujo y estado de una mazmorra | `*FlowRules` (puro) + controlador `BlockEntity` |
| Colocación de estructuras pequeñas, cofres, campeones | `world/StructureBuilder` |
| Rareza y colocación | `data/aptitudes/worldgen/{configured_feature,placed_feature}/` bajo `src/main/resources/` |
| Cofres | `data/aptitudes/loot_table/chests/` |
| Índice, localizar y medir | `world/StructureIndex`, `StructureSearch`, `StructureLocateRules` |
| Bloques temporales | `world/TemporaryBlocks` |
| Eventos | `event/WorldEventManager`; activación en `event/EventTriggerRules` |

## Patrón real: Feature pequeña

De `world/BonfireShrineFeature`:

```java
long start = System.nanoTime();
BlockPos origin = context.getOrigin();
if (!StructureBuilder.suitable(context.getWorld(), origin, 4, 2)) return false;
StructureBuilder b = new StructureBuilder(context.getWorld(), origin, context.getRandom());
b.set(0, 0, 0, ModBlocks.BONFIRE.getDefaultState());
b.chest(2, 0, 0, "bonfire_shrine");   // loot_table/chests/bonfire_shrine.json
StructureIndex.record(context.getWorld(), "bonfire_shrine", origin);
StructureIndex.recordTime(context.getWorld(), "bonfire_shrine", origin, System.nanoTime() - start);
```

`generate` corre en hilos de generación: no toques estado del servidor desde ahí; `record` solo encola.

Una estructura que ocupa varios chunks (`DesertTempleFeature`, `ThreeTowersFeature`) usa `aptitudes:region_grid`, valida el sitio una vez por origen y cada chunk escribe **solo sus columnas**.

## Receta: estructura nueva

1. Plano y reglas puras, con prueba de dimensiones, recorrido y cofres.
2. `Feature` y registro en `ModWorldGen`, incluido su id en la lista de `addFeature`.
3. JSON `configured_feature` y `placed_feature` con el mismo id (lo usa `/aptitudes place`).
4. Loot tables en `chests/`.
5. `record` y `recordTime`; id en `StructureLocateRules.KINDS`; texto `aptitudes.structure.<id>` en los idiomas.
6. Si usa rejilla: `region_size` del JSON y `StructureLocateRules.regionSize` deben coincidir. Si es grande, además necesita su rama en `placeStructure` (`command/AptitudesCommand`).
7. Opción de configuración para desactivarla si el autor lo pide (como `threeTowersEnabled`); ver la skill `aptitudes-datos-red`.
8. `CHANGELOG.md`, inventario de referencias y `docs/TESTING.md`.

## Receta: evento del mundo

1. Regla de activación y espera en `event/EventTriggerRules`: se activan por una acción del jugador, **no** por calendario.
2. Estado persistente en `event/WorldEventState`; valores nuevos de `WorldEventKind` al final (se usa por orden en red y pesos).
3. Arranque y fin en `WorldEventManager`; criaturas y cifras en `mob/SpawnTableRules`.
4. Duración y espera configurables, validadas y documentadas en `docs/CONFIGURATION.md`.

## Comandos

```bash
./gradlew test --tests 'dev.aptitudes.world.*' --tests 'dev.aptitudes.temple.*' --tests 'dev.aptitudes.event.*'
python3 tools/textures/gen_temple_blocks.py src/main/resources/assets/aptitudes/textures/block --check
python3 tools/lang/check_lang.py
./gradlew build
```

En el juego, como operador (ver `docs/TESTING.md`): `/aptitudes place <id>`, `/aptitudes locate <id>`, `/aptitudes worldgen report <radio>`. `locate` de `custodian_temple` y `three_towers` solo consulta lo ya generado.

## Errores comunes

| Error | Haz esto |
|---|---|
| Buscar la estructura con `/locate` vanilla | Son Features: `/aptitudes locate` |
| Forzar chunks de una estructura grande | Consultar el índice (`searchable` es falso con rejilla) |
| Escribir o enlazar bloques en el chunk vecino | Cada chunk configura lo suyo |
| Romper mundos antiguos al rediseñar | Nuevo número de `layout`; los anteriores se conservan |
| Reordenar un enum de flujo guardado | Añadir al final (`Flow.TRIAL` se añadió así) |
| Borrar una Feature o bloque con ids ya generados | Mantener el registro |
| `setBlockState` + `schedule` para bloques temporales | `TemporaryBlocks.place(world, pos, state, ticks)` |
| Volver a sellos de invocación, llaves del Sello o runas | Retirados por decisión del autor |
| Generar sin comprobar agua, desnivel o bioma | Validar antes de colocar el primer bloque |

## Lista de cierre

- [ ] Plano y flujo puros, con pruebas.
- [ ] Compatible con mundos ya generados.
- [ ] Indexada, localizable, con botín y textos.
- [ ] Recompensas sin granja (una vez por estructura o por espera).
- [ ] `./gradlew build` ejecutado; recorrido, aspecto y tiempos de generación sin probar en partida se declaran.
