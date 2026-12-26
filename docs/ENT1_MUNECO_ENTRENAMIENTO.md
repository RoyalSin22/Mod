# ENT-1 — Muñeco de entrenamiento (propuesta)

**Estado (2026-12-26): implementado, sin probar en partida** (decisiones del §3 aprobadas: «Se fabrica», «Nunca muere», «Número
flotante + barra de acción», «Provisional por script»). De la auditoría externa (2026-12-23, aprobada por el autor).

## 1. Qué pide el punto

> Muñeco de entrenamiento con lectura de daño, sin XP ni botín.

Diagnóstico de la auditoría: la telemetría de combate (V94, `ability/CombatEvents` y `CombatTelemetry`) ya mide daño por
habilidad, derivado, vanilla e invocaciones — lo que falta es algo seguro a lo que golpear una y otra vez sin que muera,
sin darle XP a nadie y sin generar botín, para poder comparar roles con datos reales (apoya a QA-2).

## 2. Qué hay hoy que se puede reutilizar

- **Bus de combate (V94):** `ServerLivingEntityEvents.AFTER_DAMAGE` ya dispara `CombatEvents.DamageEvent` para **cualquier**
  `LivingEntity` víctima, no solo jugadores. En cuanto el muñeco sea un `LivingEntity` normal, golpearlo ya cuenta en la
  telemetría sin tocar nada de `ability/`.
- **Etiqueta de telemetría:** `/aptitudes telemetry label <texto>` ya separa sesiones de medición (`CombatTelemetry.label`).
  No hace falta inventar otro sistema de medición: basta con recordarle al jugador que ponga una etiqueta antes de entrenar.
- **Patrón de mob nuevo:** `mob/NewMobs` registra entidades sin generación natural con `Registry.register` y un huevo de
  invocación (`ESCORIFICADOR_EGG`, `ERRANTE_EGG`); el modelo provisional se genera con un script de Python
  (`tools/models/gen_mob_models.py`), igual que se hizo con el Custodio antes de su rediseño con ChatGPT.

## 3. Propuesta (decisiones del autor)

| # | Pregunta | Recomendación |
|---|---|---|
| T1 | ¿Cómo se consigue? | Objeto nuevo, `training_dummy`, que se coloca con clic derecho (como un huevo de invocación, pero sin ser invocable por un comando aleatorio). Se fabrica en la Mesa del gremio con una receta barata (paja + un palo), para no depender de modo creativo |
| T2 | ¿Puede morir o perder vida de verdad? | No: vida altísima (no baja nunca de forma visible) y sin que cuente como baja para nadie (sin `onKill`, sin logro, sin XP, sin botín). El daño que se le hace se mide igual, porque la telemetría usa el golpe real, no la vida restante |
| T3 | ¿Lectura de daño? | Número flotante por golpe (como el texto de daño de muchos mods de combate) encima del muñeco, más un contador acumulado y el DPS en la barra de acción mientras se le golpea. Agachado + clic derecho reinicia el contador (no destruye el muñeco) |
| T4 | ¿Quién puede dañarlo? | Cualquier jugador y cualquier golpe cuerpo a cuerpo, a distancia o de habilidad; no hostiles ni invocaciones de otros, para no mezclar daño en el contador |
| T5 | ¿Modelo? | Provisional, generado por script (figura de paja y palos sobre una cruz de madera, con la paleta del mod), igual que se hizo con el Custodio antes del encargo a ChatGPT. Se puede encargar arte después si el autor lo pide |
| T6 | ¿Se puede romper o mover? | Se rompe con cualquier herramienta (como un bloque) y no suelta nada; no se le puede empujar ni quemar |

## 4. Implementación propuesta

- **Entidad.** `mob/TrainingDummyEntity extends MobEntity`: sin objetivos de movimiento ni de ataque (lista de `Goal` vacía),
  vida base altísima (p. ej. 1 000 000, para que nunca llegue a 0 en una sesión de pruebas), `getXpToDrop()` y
  `shouldAlwaysDropExperience()` a 0/false, sin tabla de botín (`loot_table` vacía o ausente), inmune al fuego, al ahogo y a
  la caída, resistencia al empuje 1.0. No extiende `HostileEntity`: no cuenta para Amenaza (`ThreatRules`), ni para el sorteo
  de élites (`Elites`), ni para el presupuesto de invocaciones (`SummonBudgetRules`), porque esas reglas solo miran mobs
  hostiles o invocaciones del jugador.
- **Contador de daño.** `mob/TrainingDummyRules` (puro, JUnit): acumula el daño recibido y los golpes, calcula el DPS de
  los últimos N segundos y decide cuándo mostrar el número flotante. El estado en memoria por muñeco vive en la propia
  entidad (datos serializables en NBT para que sobreviva a un `/reload` de chunk, no al reinicio del servidor).
- **Lectura.** Texto flotante del golpe con `ServerWorld.spawnParticles` + `Text` sobre la cabeza (como hace el daño
  crítico de otros mods) o una entidad de texto (`TextDisplayEntity` de vanilla) actualizada en cada golpe; barra de acción
  con el total y el DPS mientras el jugador sigue golpeando (se apaga tras unos segundos sin golpear, igual que el
  descanso de la telemetría, `CombatTelemetryRules.IDLE_TICKS`).
- **Objeto.** `item/TrainingDummyItem`: `useOnBlock` coloca la entidad de pie sobre el bloque, mirando a quien lo coloca.
  Receta sin forma en la Mesa del gremio (T1): 3 paja + 1 palo.
- **Idiomas y configuración:** sin opción de configuración nueva (no cambia el balance de nada ya existente); textos del
  objeto, del contador y del botín en los 12 idiomas.
- **Pruebas:** `TrainingDummyRulesTest` (acumulación, DPS, reinicio) y una prueba de recursos que compare el modelo
  generado con el `.geo.json`/`.animation.json`, como las de los demás mobs.

## 5. Riesgos

- Ninguno de balance: no da XP, botín ni afecta a ningún sistema de progreso. El único riesgo es que alguien lo use para
  medir DPS fuera de las condiciones reales de combate (sin movimiento del objetivo, sin que devuelva el golpe): se nota en
  el documento de la telemetría (QA-2) para no confundir sus números con los de un combate real.
