# Muñeco de entrenamiento (ENT-1) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: superpowers:subagent-driven-development o superpowers:executing-plans. Pasos con casillas (`- [ ]`).

**Goal:** un blanco fabricable que muestra el daño recibido y no da ninguna recompensa.

**Architecture:** entidad `MobEntity` propia sin IA; la lectura es una regla pura probada con JUnit; los cortes de recompensa se hacen
en los puntos de enganche existentes, sin mixins nuevos.

**Tech Stack:** Fabric 1.21.1, Yarn build.3, Java 21, JUnit 5.

**Spec:** `docs/superpowers/specs/2026-12-24-muneco-entrenamiento-design.md`

## Global Constraints
- Id `aptitudes:training_dummy` (objeto y entidad). Sin mixins ni dependencias nuevas. Sin opciones de configuración.
- Java con tabuladores; idiomas JSON con 2 espacios, sin reformatear; `es_es` se copia a `es_mx/ar/cl/ec/uy/ve`; pt/fr/de por `tools/lang/ui_catalog.py`.
- Entrada de `CHANGELOG.md` al **final** de «Sin publicar».
- `gradlew build` no corre en este contenedor: las pruebas puras se ejecutan con `javac` + JUnit local y el resto en el CI.

## Review Focus
1. Un golpe mayor que la vida del muñeco (supremas acumuladas): no muere ni suelta nada.
2. `/kill` y caída al vacío: sí lo eliminan.
3. Dos jugadores a la vez: cada uno ve su propia cuenta.
4. Gólems de hierro y mobs cercanos: no lo atacan (no implementa `Monster`).
5. Robo de vida y recursos: pegarle no cura ni carga nada.

---

### Task 1: regla de lectura
**Files:** Create `src/main/java/dev/aptitudes/logic/DummyMeterRules.java`, `src/test/java/dev/aptitudes/logic/DummyMeterRulesTest.java`.
**Produces:** `DummyMeterRules.IDLE_RESET_TICKS = 100`; `record Reading(float last, float total, double dps)`; `static final class Meter { Reading hit(long tick, float amount) }`.
DPS = `total / ((tick − primero + 20) / 20.0)`. Reinicia si `tick − último >= 100`.

- [ ] Escribir la prueba:
```java
@Test void sustainedHitsGiveStableDps() {
	Meter m = new Meter();
	assertEquals(10.0, m.hit(0, 10f).dps(), 1e-6);
	assertEquals(10.0, m.hit(20, 10f).dps(), 1e-6);
	Reading r = m.hit(30, 5f);
	assertEquals(5f, r.last()); assertEquals(25f, r.total()); assertEquals(10.0, r.dps(), 1e-6);
}
@Test void idleWindowResets() {
	Meter m = new Meter();
	m.hit(0, 10f);
	assertEquals(14f, m.hit(99, 4f).total());
	assertEquals(4f, m.hit(199, 4f).total());
}
```
- [ ] Verla fallar, implementar, verla pasar, commit.

### Task 2: entidad, objeto, receta y cliente
**Files:** Create `training/TrainingDummyEntity.java`, `training/TrainingDummies.java`, `training/TrainingDummyItem.java`,
`src/client/java/dev/aptitudes/client/render/TrainingDummyRenderer.java`, `data/aptitudes/recipe/training_dummy.json`,
`assets/aptitudes/models/item/training_dummy.json`, `tools/textures/gen_training_dummy.py`. Modify `Aptitudes.java`, `AptitudesClient`,
`item/ModItems.java`, `tools/textures/gen_items.py`, los 11 idiomas, `ui_catalog.py`, `world/GuildRecipeResourcesTest.java`.
**Consumes:** `DummyMeterRules.Meter`. **Produces:** `TrainingDummyEntity`, `TrainingDummies.TYPE`, `ModItems.TRAINING_DUMMY`.

- [ ] Prueba en `GuildRecipeResourcesTest`: `training_dummy.json` es `aptitudes:guild_crafting`, patrón `[" H ","SHS"," S "]`,
      `H = minecraft:hay_block`, `S = minecraft:stick`, resultado 1.
- [ ] Entidad: `MobEntity` sin objetivos, `setAiDisabled(true)`, persistente, no empujable, sin experiencia ni botín; vida 1024, armadura 0,
      resistencia al retroceso 1. Caja 0,6 × 1,95.
- [ ] `applyDamage` mide `vida antes − vida después` (incluida absorción), repone la vida y envía `aptitudes.dummy.reading` a la barra de acción del
      jugador que devuelva `CombatEvents.ownerOf(source.getAttacker())`, con un `Meter` por UUID (sin persistir).
- [ ] `ServerLivingEntityEvents.ALLOW_DEATH`: `false` para el muñeco salvo fuentes que ignoran la invulnerabilidad (`/kill`, vacío).
- [ ] Recogida: en `damage`, atacante jugador directo, agachado, mano principal vacía y con permiso de modificar el mundo → suelta el objeto y se descarta.
- [ ] Objeto: coloca sobre la cara pulsada, mirando al jugador, y se gasta fuera de creativo.
- [ ] Textos (en/es): «Muñeco de entrenamiento»; lectura `Golpe %s · Total %s · DPS %s`; tooltip con cómo recogerlo.
- [ ] Commit; CI en verde.

### Task 3: enemigo para las habilidades, sin recompensas
**Files:** Modify `ability/Targeting.java`, `ability/RolePassives.java`, `ability/Trance.java`, `ability/Keystones.java`.
**Consumes:** `TrainingDummyEntity`.

- [ ] `Targeting.isHostileImpactTarget`: devuelve `true` para el muñeco.
- [ ] `RolePassives.modifyOutgoingDamage`: con el muñeco como blanco no llamar a `drain` (ni el de esbirros), `RoleArmorSets.afterOutgoing`,
      `NewRoles.afterOutgoing` ni `ExtraKits.afterOutgoing`. El cálculo del daño no cambia.
- [ ] `Trance` y el AFTER_DAMAGE de `Keystones` (Legión): salir si el blanco es el muñeco.
- [ ] Auditar `ElementEffects`, `ElementFusions`, `ElementEvolution` y los `ability/*Kit` por ganancias **al impactar** (afinidad, cargas, curación)
      y cortarlas igual; anotar en la spec lo que no se pueda cortar.
- [ ] Verificar que `elite/Elites` y `logic/ThreatManager` no lo tocan (exigen `Monster`).
- [ ] Commit; CI en verde.

### Task 4: documentación
**Files:** `CHANGELOG.md`, `README.md`, `AGENTS.md` (fila y prueba nueva), `docs/TESTING.md`, `docs/QA1_RONDA_PRUEBAS.md`,
`docs/PLAN_MAESTRO_PENDIENTES.md` (ENT-1 «En código, sin probar»), `docs/ROADMAP_APTITUDES.md`, `docs/BALANCE.md`.

- [ ] `docs/TESTING.md` recoge los cinco puntos de «Review Focus» como pasos en partida.
- [ ] Comprobaciones de idioma en verde; commit; CI en verde.
