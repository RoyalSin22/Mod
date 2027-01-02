# ROL-1: recursos visibles — plan de implementación

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** mostrar en el HUD los recursos de nodo de los 15 roles no piloto, sin cambiar balance.

**Architecture:** una clase pura decide qué cabe y en qué fila; cada kit solo lee su estado; el paquete `MechanicPayload` no cambia.

**Tech Stack:** Java 21, Fabric 1.21.1, JUnit.

**Spec:** `docs/superpowers/specs/2026-12-28-rol1-recursos-visibles-design.md` (la tabla del §4 es la lista exacta).

## Global Constraints

- Solo visibilidad: ningún `hud(...)` crea ni modifica estado (`STATES.get`, nunca `state(p)`).
- Máximo 3 recursos de nodo por rol; paquete ≤ 8 entradas.
- Prioridad: `READY` > `COUNTER` > `TIMER` > `SAVE`; estable en empates.
- Clave nueva única: `mech.aptitudes.seconds` = `%ss`.
- `./gradlew build` no se puede ejecutar aquí (Fabric Maven bloqueado): lo puro se prueba con `javac` + JUnit; el resto, CI.

## Review Focus

1. Jugador sin `State` todavía: las pasivas con recarga se ven llenas y no se crea estado.
2. Ventana ya caducada: no aparece `0s`.
3. Dos roles llenos: 8 entradas como mucho y los recursos base primero.
4. HUD minimalista o mecánica oculta: piedra angular y sinergia no suben.
5. Rango 0 o rol inactivo: nada.

---

### Task 1: `logic/HudResourceRules`

**Files:** Create `src/main/java/dev/aptitudes/logic/HudResourceRules.java`, `src/test/java/dev/aptitudes/logic/HudResourceRulesTest.java`.

**Interfaces — Produces:**
- `enum Kind { READY, COUNTER, TIMER, SAVE }` (orden = prioridad)
- `record Resource(Kind kind, String node, int value, int max, String label)` con `ready(node)`, `counter(node, value, max)`, `timer(node, seconds)`, `save(node, available)`
- `int seconds(long now, long until)` → 0 si `until <= now`; si no, `(until - now + 19) / 20`
- `List<Resource> top(List<Resource>)` → descarta contadores y tiempos con valor ≤ 0, ordena por `Kind`, corta en `PER_ROLE = 3`
- `int[] rows(int[] widths, int gap, int available)` → fila (0, 1…) de cada ancho; un elemento más ancho que la barra ocupa su fila

- [ ] Prueba: `seconds` (0, 1 tick → 1, 20 → 1, 21 → 2, caducado → 0); `top` (orden, corte, empates, descarte de 0, `save(false)` se conserva); `rows` (cabe justo, salta, elemento enorme, vacío).
- [ ] Ejecutarla y ver que falla; implementar; ver que pasa.
- [ ] Commit `feat: reglas puras de los recursos del HUD (ROL-1)`.

### Task 2: lectura de estado en los kits y envío

**Files:** Modify `ability/{Mage,Assassin,Herbalist,Lancer,Swordsman,Necromancer,Druid,Merchant,Monk,Gunslinger,WeaponSummoner,Hunter,Bard,Warlock}Kit.java`, `ability/ExtraKits.java`, `ability/RoleMechanics.java` (`sync`), los JSON de idioma y `tools/lang/ui_catalog.py`.

**Interfaces — Consumes:** Task 1. **Produces:** en cada kit `static void hud(ServerPlayerEntity p, List<HudResourceRules.Resource> out)`.

- [ ] Un `hud` por kit según el §4 del diseño, con `RoleManager.activeRank(p, N + "x") > 0`.
- [ ] `ExtraKits.hud`: los pilotos siguen igual; el resto llena una lista, aplica `top` y convierte (`TIMER` → `Entry(node, seconds, 0, "mech.aptitudes.seconds")`).
- [ ] `sync`: base de ambos roles primero, nodos después.
- [ ] Idiomas según la skill `aptitudes-textos`; `check_lang.py` y `gen_interface_lang.py --check` en verde.
- [ ] Commit `feat: recursos de nodo de 14 roles en el HUD (ROL-1)`.

### Task 3: salto de fila en el cliente

**Files:** Modify `src/client/java/dev/aptitudes/client/hud/{AbilityHud,KeystoneHud,SynergyHud}.java`.

**Interfaces — Consumes:** `rows`. **Produces:** `static int AbilityHud.mechanicExtraHeight()` = `(filas - 1) * 15`, 0 si la mecánica está oculta.

- [ ] Medir cada entrada (16 + `7*max` rombos, o el texto a 0,7), repartir con `rows(widths, 6, barWidth())` y dibujar la fila `r` en `MECHANIC_Y - 15*r`.
- [ ] `KeystoneHud` y `SynergyHud`: restar la altura extra a `ROW_Y` y sumarla en `occupiedAbove`.
- [ ] `activeBarLayout`: incluir la altura extra.
- [ ] Commit `feat: la fila de recursos del HUD salta hacia arriba (ROL-1)`.

### Task 4: documentación y revisión

**Files:** `docs/V99_IDENTIDAD_MECANICA.md` (§5.3), `CHANGELOG.md` (final de «Sin publicar»), `docs/TESTING.md`, `docs/PLAN_MAESTRO_PENDIENTES.md`, `.agents/skills/aptitudes-interfaz/references/sistemas.md`, `.agents/skills/aptitudes-flujo/references/pruebas.md` (+ `agent_docs.py --sync`).

- [ ] Escribir las entradas, con «sin probar en partida».
- [ ] Revisión final por un agente sin contexto sobre el diff de la rama; corregir.
- [ ] Commit, push y comprobar el CI. Sin PR ni merge sin permiso del autor.
