---
name: aptitudes-roles
description: Usa cuando vayas a crear, cambiar o depurar algo de roles en el mod Aptitudes - roles, árbol de talentos, nodos N1-N11, sendas, piedras angulares, habilidades activas o pasivas, maná, tiempos de espera, combos, efectos de lanzamiento, parada, golpe cargado, posturas, invocaciones, legendarias, atributos Souls, XP o maestría.
---

# Roles y habilidades de Aptitudes

**Principio central:** las cifras viven en reglas puras con pruebas, el comportamiento en el kit del rol, y los ganchos comunes ya existen. Antes de escribir un sistema, comprueba que no esté hecho.

## Antes de empezar

1. Lee `.agents/skills/aptitudes-roles/references/sistemas.md` (inventario de lo que ya existe).
2. Si vas a tocar apariencia (iconos, partículas, gestos), usa la skill `aptitudes-estilo-vanilla`.
3. Lee el diseño del rol o sistema en `docs/` (p. ej. `docs/V67_ARBOL_UNIFICADO.md` §8, `docs/V77_EFECTOS_BATALLA.md`).

## Dónde va cada cosa

Rutas abreviadas bajo `src/main/java/dev/aptitudes/`.

| Qué | Dónde |
|---|---|
| Datos del nodo (nivel, rangos, coste, espera, casilla) | `role/RoleExtras` |
| Cifras (daño, alcance, duración) | `ability/<Rol>Rules`, puro |
| Comportamiento | `ability/<Rol>Kit` |
| Enganche de kits (daño, tick, muerte, desconexión, HUD) | `ability/ExtraKits` |
| Ayudas comunes (daño mágico, sonido, efectos, maná) | `ability/KitSupport` |
| Objetivos válidos | `ability/Targeting` |
| Forma visual de cada activa extra | `role/ExtraFxShapes` |
| Categoría Y1 (movimiento, daño, invocación) | `ability/Y1Rules` |
| Icono del nodo extra (objeto vanilla) | `role/NodeIcons` |

No toques `RoleMechanics`, `RolePassives`, `AbilityManager` ni `RoleEvents` para un rol: ya llaman a `ExtraKits`. El lanzamiento y el impacto de toda habilidad ya pasan por `ability/CastFx`.

## Patrón real: activa de un kit

De `ability/MonkKit`:

```java
static void registerAll() {
	Abilities.register(N + "3", MonkKit::whirlingKick);   // N = "monk_n"
}

private static boolean whirlingKick(ServerPlayerEntity p, int rank) {
	float damage = (float) kickDamage(rank, KitSupport.scale());   // MonkRules (puro)
	for (LivingEntity e : Targeting.hostilesAround(p, KICK_RADIUS)) {
		e.damage(p.getDamageSources().playerAttack(p), damage);
		e.takeKnockback(0.9, p.getX() - e.getX(), p.getZ() - e.getZ());
	}
	KitSupport.sound(p, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, 0.9f);
	return true;   // false: no tuvo efecto y no se cobra maná ni espera
}
```

Una pasiva lee su rango con `RoleManager.activeRank(p, N + "5")` (0 si el rol no está activo o no se aprendió; incluye el bono de Maestro y Definitivo).

## Receta: añadir un nodo nuevo a un rol

Los 20 roles ya tienen N1-N10 (el Chamán, además, N11). Un nodo nuevo sigue el patrón de `elementalist_n11`.

1. Añádelo **al final** de la lista del rol en `role/RoleExtras`: las ranuras equipadas y los datos guardados dependen del orden. `role/LoadoutCodec` admite 16 activas por rol (`MAX_INDEX` = 15).
2. Pon las cifras en `ability/<Rol>Rules` y amplía `<Rol>RulesTest` antes del comportamiento.
3. Implementa en `ability/<Rol>Kit`; si es activa, `Abilities.register` en `registerAll()`.
4. Si es activa: fila en `role/ExtraFxShapes` (y su número en `NUMBERS` si es nuevo) y, según lo que haga, en los conjuntos de `ability/Y1Rules`.
5. Icono: `put("<rol>_nN", Items.…)` en `role/NodeIcons`.
6. Textos: nombre `node.aptitudes.<id>` a mano en `en_us.json` y `es_es.json` (y sus copias `es_*`), fila del nombre en `tools/lang/node_catalog.py` y fila de la descripción en `tools/lang/base_desc.py`. Nunca edites la `.desc` en los JSON.
7. Actualiza las expectativas de `RoleExtrasTest` (nodos por rol) y `ExtraFxShapesTest` (total de activas).
8. Entrada en `CHANGELOG.md` y fila en el inventario si es un sistema nuevo.

Un número de balance nuevo que el autor deba ajustar va en la configuración (ver la skill `aptitudes-datos-red`).

## Comandos

```bash
python3 tools/lang/base_desc.py --apply
python3 tools/lang/gen_nodes_lang.py          # pt_br, fr_fr, de_de
python3 tools/lang/check_lang.py
python3 tools/models/gen_player_animations.py src/main/resources/assets/aptitudes --check
./gradlew test --tests 'dev.aptitudes.ability.MonkRulesTest' --tests 'dev.aptitudes.role.*'
./gradlew build
```

Textos de sendas: `tools/lang/gen_path_lang.py`; de Maestro/Definitivo: `tools/lang/gen_evolved_lang.py`; iconos de sendas: `tools/textures/gen_node_icons.py` (lleva una copia de la tabla de `role/KeystoneRules`: si cambias una, cambia la otra).

## Errores comunes

| Error | Haz esto |
|---|---|
| Insertar un nodo o un valor de enum en medio | Siempre al final; `Element` no se borra |
| Curar con `target.heal(...)` | `CombatEvents.heal(healer, target, amount, kind)` |
| Dar recurso, cura o XP al golpear el muñeco | Excluirlo con `Targeting.isDummy` |
| `setBlockState` + `schedule` para muros o zonas | `TemporaryBlocks.place(world, pos, state, ticks)`; comprueba antes que la posición sea aire |
| Modificador de atributo sin quitar el anterior | `AttributeApplier.set` con id estable |
| Filtrar objetivos en otro sitio | Ampliar `AbilityState.shouldBlockTarget` |
| Repetir sello o remate en cada habilidad | Ya lo hace `CastFx` |
| Espera propia en un campo del kit | `AbilityManager.cooldowns(p)` y `reduceCooldown` |

## Lista de cierre

- [ ] No duplica nada del inventario.
- [ ] Nada reordenado ni renombrado; ids guardados intactos.
- [ ] Cifras en clase pura con prueba.
- [ ] Servidor con autoridad; el cliente solo muestra.
- [ ] Textos en los idiomas y generadores con `--check` en verde.
- [ ] `./gradlew build` ejecutado y resultado real informado; lo no probado en partida, dicho.
