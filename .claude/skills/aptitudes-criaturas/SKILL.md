---
name: aptitudes-criaturas
description: Usa cuando vayas a crear, cambiar o depurar criaturas del mod Aptitudes - mobs, jefes, bosses, entidades GeckoLib, modelos y animaciones, ataques avisados, IA, tácticas, postura y punto débil, afinidades elementales, apariciones (spawn), botín, bestiario, barra de jefe, arenas, Custodio, Errante, Osario, Escorificador o Coloso.
---

# Criaturas y jefes de Aptitudes

**Principio central:** el combate de una criatura son datos puros (ataques, tiempos, afinidades, apariciones) que se prueban sin Minecraft; la entidad solo los ejecuta y muestra, con el reloj del servidor.

## Antes de empezar

1. Lee `.agents/skills/aptitudes-criaturas/references/sistemas.md` (inventario de lo que ya existe).
2. Diseño: `docs/IA_MOBS_DISENO.md`, `docs/V63_JEFES.md` (contrato de modelos) y el documento del mob (`docs/MOB1_CUSTODIO.md`, `docs/MOB5_GRAN_OSARIO.md`…).
3. Para modelo, textura, partículas y sonido, usa la skill `aptitudes-estilo-vanilla`.
4. Antes de usar una API de GeckoLib 4.7.7 o Fabric, consúltala (Context7 o el jar de la caché de Gradle).

## Dónde va cada cosa

Rutas abreviadas bajo `src/main/java/dev/aptitudes/`.

| Qué | Dónde |
|---|---|
| Registro de entidad, huevo y atributos | `mob/NewMobs`, `mob/OsarioEntities`, `boss/BossEntities` |
| Ataques de un mob normal | `mob/<Mob>Rules` o `mob/ai/MobMoves` |
| Jefe animado con fases | extiende `boss/AnimatedBossEntity`; reglas en `boss/BossMoveRules` o una clase pura propia |
| Jefe sobre entidad vanilla | `boss/BossManager`, `boss/BossRules` |
| Apariciones | `mob/SpawnTableRules` (única tabla) y `mob/ModSpawns` |
| Postura y punto débil | `mob/MobPostureRules` |
| Debilidades y resistencias | `mob/ElementAffinityRules` |
| Carta del bestiario | `guide/BestiaryRules` |
| Botín | `data/aptitudes/loot_table/entities/` bajo `src/main/resources/` |
| Render | `src/client/java/dev/aptitudes/client/render/` (`MobRenderers`, `BossRenderers`) |
| Modelo, clips y textura | `geo/entity/`, `animations/entity/`, `textures/entity/` bajo `src/main/resources/assets/aptitudes/` |

## Patrón real: ataque avisado

De `mob/CustodioRules` (ticks: aviso, impacto, fin de ventana, límite para cancelar, duración, espera):

```java
public static final TelegraphedMove PLATE_SWEEP = new TelegraphedMove("plate_sweep", PREFIX + "keys_turn",
		new Timing(8, 20, 21, 16, 30, 30),
		Area.cone(3.5, 35, 0, 2.4),
		new Reach(0, 3.2, 2.0, 30, 3, 1),
		new Hit(1.0, .5, 0))
		.withTags(Tag.PARRYABLE);   // PARRYABLE se para; UNBLOCKABLE atraviesa el escudo
```

La entidad implementa `mob/ai/TelegraphedMob`, añade el goal y registra un controlador sin transición (de `mob/CustodioEntity`):

```java
goalSelector.add(2, new TelegraphedAttackGoal<>(this, 1.0));
// en registerControllers:
new AnimationController<>(this, "action", ACTION_TRANSITION_TICKS, state -> PlayState.STOP);
// por cada move: actions.triggerableAnim(move.clip(), RawAnimation.begin().thenPlay(move.clip()));
// en playTelegraphedMove: triggerAnim("action", move.clip());
```

El clip es la clave **exacta** del `.animation.json` (con prefijo en unos mobs y sin él en otros), no es un bucle y dura `duration` ticks (±1). Con otra transición distinta de 0 el golpe visual llega tarde respecto al daño.

## Receta: criatura nueva

1. Regla pura con ataques y cifras, y su prueba JUnit primero.
2. Entidad (`GeoEntity` + `TelegraphedMob`, o subclase de `AnimatedBossEntity`); registro, atributos, huevo en la pestaña creativa y regla de aparición en el suelo.
3. Geometría, clips y textura con los ids del registro; render en el cliente con `DefaultedEntityGeoModel`.
4. Amplía `TelegraphedClipResourcesTest` (`src/test/java/dev/aptitudes/mob/ai/`) con sus clips.
5. Aparición natural o de evento: solo en `mob/SpawnTableRules`, respetando `modSpawnScale`.
6. Botín, textos (`entity.aptitudes.<id>`, huevo, `bestiary.aptitudes.<id>.*`), modelo de ítem del huevo.
7. Bestiario: entrada **al final** de `BestiaryRules` y actualizar sus pruebas.
8. Si procede: postura, afinidades (2 y 2) y etiquetas elementales `data/aptitudes/tags/entity_type/`.
9. `CHANGELOG.md`, inventario de referencias y `docs/TESTING.md` con los pasos de prueba en partida.

## Generadores y comandos

```bash
python3 tools/models/gen_mob_models.py src/main/resources/assets/aptitudes --check
python3 tools/models/gen_boss_models.py src/main/resources/assets/aptitudes --check
python3 tools/models/check_custodio_delivery.py --assets src/main/resources/assets/aptitudes
./gradlew test --tests 'dev.aptitudes.mob.*' --tests 'dev.aptitudes.boss.*'
./gradlew build
```

`gen_mob_models.py` no sobrescribe los mobs de su lista `HAND_MADE` (Escorificador, Errante y Osario): sus recursos se editan a mano o en Blockbench. Ni este `--check` ni el de jefes corren en el CI: ejecútalos tú.

## Errores comunes

| Error | Haz esto |
|---|---|
| El mob no anima | La clave del clip no coincide con la del JSON |
| Daño desfasado del golpe | Transición 0 y tiempos del `Timing` iguales a los del clip |
| Contar ticks en la entidad | Usar `TelegraphedAttackGoal` (reloj del servidor) |
| Registrar `STAGGER` sin clip | `*_STAGGER_READY` sigue en `false` hasta que el clip exista |
| Cifras de aparición en cada evento | Solo `SpawnTableRules` |
| Recompensas que se pueden granjear | Criterio de participación de `boss/BossContribution` en jefes; botín de evento solo si nació en él |
| Editar un PNG o JSON generado | Cambiar el generador y regenerar |
| Sin etiquetas en un ataque nuevo | Decidir `PARRYABLE`/`UNBLOCKABLE` y comprobar `StrikeTagsTest` |

## Lista de cierre

- [ ] Ids de registro nuevos; ninguno existente cambiado.
- [ ] Reglas puras con pruebas; prueba de clips ampliada.
- [ ] Aviso legible antes de cada golpe (`TelegraphedClipResourcesTest` exige al menos 6 ticks entre aviso e impacto).
- [ ] Bestiario, botín, apariciones y textos completos.
- [ ] `./gradlew build` ejecutado; lo no visto en partida (modelo, animación, IA) declarado como sin probar.
