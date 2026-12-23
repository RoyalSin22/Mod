# Auditoría de código y recursos sin usar (fase 1: inventario)

**2026-12-08**, sobre `main` + la rama de efectos integrada (V92–V99). Encargo del autor: localizar lo que el mod carga pero no
se ve ni se usa, lo que está a medio implementar y lo que sobra en el repositorio. **Esta fase solo inventaría: no se ha borrado
nada.** Cada borrado de la fase 2 necesita el visto bueno del autor (`AGENTS.md` §4: no borrar trabajo válido sin autorización).

## Método y fiabilidad

| Búsqueda | Cómo | Fiabilidad |
|---|---|---|
| Clases Java sin referencias | Nombre de la clase buscado en el resto de `src/` y en los JSON de mixins y `fabric.mod.json` | Alta |
| Métodos `public static` sin llamadas | Nombre del método buscado en `src/main` y `src/client` (con `::` incluido) | Media: no ve la reflexión; nombres repetidos ocultan casos |
| Texturas, modelos y animaciones | Ruta o nombre buscado en Java y JSON | **Baja**: el código arma muchas rutas en tiempo de ejecución (`"slot/" + categoria + "_" + estado`) y GeckoLib carga `<textura>_glowmask.png` solo. Cada candidato se comprobó a mano |
| Opciones de configuración | Campo leído (`.campo`) fuera de la propia configuración y su migración | Alta |
| Scripts de `tools/` | Nombre del script citado en el repositorio o en el CI | Media |

## 1. Hallazgos confirmados

### 1.1 Código del mod

| Qué | Dónde | Estado | Propuesta |
|---|---|---|---|
| `RoleMigrationRules` | `role/` | Solo lo usa su prueba; ninguna clase del juego lo llama | Comprobar si la migración de roles ya no hace falta; si es así, borrar la clase y su prueba |
| `TempleRecurrenceRules` | `temple/` | Solo lo usa su prueba; **no está conectada** (decisión D-33/D-35) | Mantener mientras D-35 siga abierta; si el autor la cierra, borrar |
| `NodeIconRenderer.drawRoleLarge`, `drawManaOrb`, `drawKeystone` | `client/screen/` | Nadie los llama | **Borrados (2026-12-08)** |
| `TowersLayout.sealedCells` | `dungeon/` | Sin llamadas: resto de los sellos retirados (D-37) | **Borrado (2026-12-08)** |
| `RoleTree.deeperNodes`, `BossArenas.raiseRuins`, `StructureSearch.running` | varios | Sin llamadas ni pruebas | **Borrados (2026-12-08)** |
| 20 métodos de reglas puras usados solo por sus pruebas (`RuneRules.leechAmount`, `PieceBossRules.coreDamage`, `SynergyRules.*ForPath`, `TempleRules.leverCount`…) | `rune/`, `boss/`, `temple/`, `ability/`… | **Probados pero no conectados al juego**: o la mecánica no se terminó, o se sustituyó | **Decisión por método**: conectar (si era la cifra buena) o borrar con su prueba |
| Opción `roleChangeCooldownMinutes` | `config/AptitudesConfig` | Marcada «Obsoleto» y no la lee nadie | Mantener el campo (por compatibilidad con los `aptitudes.json` existentes) pero **sacarlo de la pantalla de configuración** si aparece |

### 1.2 Recursos que el juego carga y no usa

| Qué | Tamaño | Comprobación | Propuesta |
|---|---|---|---|
| 20 texturas `textures/item/<rol>_weapon_master_hd.png` | 77 KB | Las usaba el modelo 3D de las armas Maestro, retirado en v81; ya ningún modelo las cita. `gen_items.py` las sigue generando | Que `gen_items.py` no las escriba si no hay `<arma>_3d.json`, y borrarlas. **Ojo:** si el autor hace los modelos de Blockbench de M1, vuelven a hacer falta |
| `textures/entity/gran_osario_quebrado_fisuras_fase3.png` | 1,4 KB | La carga `GreatOssuaryRenderer` en la fase III (MOB-5) | En uso |
| 12 modelos `models/item/<arma base>_3d.json` | 77 KB | Los carga `HandheldModels` por nombre armado en tiempo de ejecución | **Falso positivo**: se usan |
| Texturas de `gui/k_ui`, `tree_ui`, `roles_ui`, `guide_ui`, `hud/slot` (150) | ~100 KB | Rutas armadas en `KUi`, `TreeUi`, `RolesUi`, `GuideUi`, `NodeIconRenderer` | **Falso positivo**; revisar solo las piezas de `guide_ui` (portrait, ribbon, corners) que I1 pide quitar |
| Glowmasks de entidades (4) | ~11 KB | Las carga `AutoGlowingGeoLayer` de GeckoLib por convención | **Falso positivo** |
| Geo y animaciones de 6 entidades | 1,5 MB | Rutas armadas en `BossRenderers`/`MobRenderers` | **Falso positivo** |
| Sonidos `.ogg` fuera de `sounds.json` | 0 | — | Nada |

### 1.3 Repositorio (no va dentro del mod, pero pesa al clonar)

El historial de git pesa **38 MB**. Lo más pesado del árbol:

| Qué | Tamaño | Propuesta |
|---|---|---|
| `tools/models/blockbench/studies/osario_v84/fase1…fase6` (183 archivos) | 19 MB | Copias de cada fase del Osario, ya aprobado (V84). Dejar solo la fase 6 o sacarlas a un archivo comprimido fuera del repositorio |
| `tools/models/blockbench/ref/` (hojas de referencia PNG) | 12 MB | Conservar las de modelos sin terminar; mover las del Osario (aprobado) fuera |
| `faceless_colossus.bbmodel` y `faceless_colossus_rebuild.bbmodel` | 2,7 MB | Dos versiones del Coloso: decidir cuál es la buena (MOB-4) y borrar la otra |
| `docs/V88_fortaleza_concepto.png` | 3,6 MB | Concepto ya usado; puede reducirse a JPG o moverse |
| 93 documentos en `docs/` | — | Muchos son planes cerrados (v28, v40–v45, PLAN_CODEX…). Propuesta: carpeta `docs/historico/` sin borrar nada |
| `tools/textures/gen_contract_board.py`, `paint_faceless_additions.py` | — | Ningún documento ni el CI los usa. El primero probablemente lo sustituyó `gen_workstations.py`; el segundo fue de un solo uso (v65e). Borrar tras confirmarlo |

> Borrar archivos del árbol **no reduce** el historial ya subido (los 38 MB). Para eso habría que reescribir la historia,
> y `AGENTS.md` §4 lo prohíbe. Lo que sí se consigue es que cada cambio futuro y cada clon superficial pesen menos.

## 2. Fase 2 propuesta (con permiso del autor)

| Paso | Qué | Riesgo | Ejecutor |
|---|---|---|---|
| 2.1 | Borrar los métodos y la clase del §1.1 que el autor marque, con sus pruebas | Bajo: la compilación lo detecta | Claude |
| 2.2 | Decidir método a método las 20 reglas «probadas pero no conectadas» | Medio: algunas pueden ser mecánicas a medio hacer | Autor decide, Claude ejecuta |
| 2.3 | `gen_items.py` sin `_hd` cuando no hay modelo 3D; borrar los 20 PNG | Bajo | Codex |
| 2.4 | Mover a `docs/historico/` los planes cerrados y sacar los estudios del Osario | Nulo para el juego | Codex |
| 2.5 | **Optimización: auditoría de memoria del servidor** (OPT-1 de `PLAN_MAESTRO_PENDIENTES.md`): 64 archivos guardan estado en mapas estáticos y solo 15 limpian al desconectarse un jugador. Tabla por mapa y registro común de limpieza | Medio | Claude |
| 2.6 | Claves de idioma sin usar | Bajo, pero con muchos falsos positivos (claves armadas en tiempo de ejecución) | Claude, con lista para revisión |

Tras cada paso: `./gradlew build` y los `--check` del CI.

## 4. Fase 2, 1.ª parte (2026-12-22, aprobada por el autor)

Revisión contra `main` del 2026-12-22: 22 métodos públicos estáticos solo los usan sus pruebas.

| Qué | Resultado |
|---|---|
| `roleChangeCooldownMinutes` | Fuera de la pantalla (`ConfigFieldRules.editableFields`) y sin textos en los 11 idiomas; el campo sigue |
| `RuneRules.attackSpeedBonus`, `leechAmount`, `leechCooldownTicks`, `flameSeconds` | **Borrados** con su prueba: `RuneSocketing` lee las opciones `rune*` |
| `TempleRules.leverCount`, `plateCount` | **Borrados** con su prueba |
| `role/RoleMigrationRules` | **Borrado** con su prueba: el mapa de ids nunca se aplicó (los roles conservan sus ids) |
| `gen_contract_board.py`, `paint_faceless_additions.py`, `faceless_colossus.bbmodel` | **Borrados** |
| `StrongEventRules.eclipseWeight`, `netherWeight` | **Se quedan**: no son del calendario retirado; dejan a la prueba leer las tablas de pesos que el juego sí usa |
| `CustodianTempleLayout.shuffledPlateOrder`, `TempleKeyRules.isOpened` | **Se quedan**: ayudan a probar el plano histórico (`build`) y `withOpened` |
| `ParryRules.finisherDamage`, `FxMath.ringPoint`, `KScreenLayout.card`, `StructureLocateRules.pack`, `LoreRules.validLoreIds`, `AscendedRules.totalDefense` | Se quedan (ayudas de prueba) |
| `TempleRecurrenceRules` | Se queda mientras D-35 pueda reabrirse |
| `SynergyRules.damageModifierForPath`, `radiusModifierForPath`; `PieceBossRules.coreDamage`, `deflectedSpeed` | **Pendiente de decisión del autor**: conectar o borrar |

Sigue pendiente: claves de idioma sin usar (paso 2.6).

## 5. Fase 2, 2.ª parte (2026-12-23, aprobada por el autor)

| Qué | Resultado |
|---|---|
| Estudios del Osario, fases 1–4 (`studies/osario_v84/fase1…fase4`) | **Borrados** (unos 10 MB). Se quedan la fase 5, cuya animación usa el editable `osario_quebrado.bbmodel`, y la fase 6 (entrega aprobada) |
| `ref/osario_v84_fase0` y `ref/osario_v65_codex` | **Borrados** (unos 9 MB). `osario_v65_codex` se regenera desde git con `tools/models/archive_osario_v84.py` |
| Enlaces de `V84_OSARIO_FASE1…4` y `V84_OSARIO_QUEBRADO` | Apuntan al commit `7134b6c` en GitHub, donde siguen los archivos; nota MEM-1 bajo cada título |
| `docs/V88_fortaleza_concepto.png` (3,6 MB) | **Pasado a JPG** (0,55 MB, calidad 88) |
| 16 planes, encargos y pruebas cerrados | **Movidos** a `docs/historico/` con `git mv` y enlaces actualizados. `PLAN_CODEX_2`, `PLAN_CLAUDE` y `PLAN_AVANCE` se quedan en `docs/` porque los enlaza `docs/lore/` |

El historial de git no adelgaza (reescribirlo está prohibido): lo que baja es el árbol que se clona y se empaqueta.

## 6. Fase 2, 3.ª parte: claves de idioma sin usar (2026-12-23, paso 2.6)

Método: de las 4645 claves de `en_us.json`, 73 no aparecen literalmente en el código ni en los datos, ni las cubre un prefijo que el
código arma (`"node.aptitudes." + id`, `createTranslationKey`…). Revisadas una a una:

| Qué | Claves | Resultado |
|---|---:|---|
| Bloques (`block.aptitudes.*`) y efectos (`effect.aptitudes.*`) | 16 | **Se quedan**: el registro de Minecraft arma la clave |
| `death.attack.aptitudes.unblockable_strike` y `.player` | 2 | **Se quedan**: las pide el tipo de daño (`message_id`) |
| `key.aptitudes.ability_1…7` | 7 | **Se quedan**: `"key.aptitudes.ability_" + (i + 1)` |
| `temple.aptitudes.trial.wave_*` y `crypt.wave_*` | 5 | **Se quedan**: `"…wave_" + n` en `TempleControllerBlockEntity` |
| `keystone.aptitudes.<plantilla>` y `.desc` | 20 | **Se quedan**: no salen en el juego, pero son la fuente de la que `gen_path_lang.py` saca la descripción de cada S7 en pt/fr/de (vía `ui_catalog.py`) |
| Antigua pantalla de sendas (`screen.aptitudes.paths.title`, `locked`, `branch`, `keystone`, `back`) | 5 | **Borradas** de `gen_path_lang.py` (que además las quita al regenerar) |
| Antigua pantalla de habilidades únicas (`screen.aptitudes.uniques.*`, `tab.uniques`, `key.aptitudes.uniques`) | 5 | **Borradas** |
| Pantalla de roles anterior a v67 (`screen.aptitudes.roles.change_cd`, `inactive_hint`, `active_info`, `needs`, `path.or`, `tree.paths`, `tree.either`, `shift_hint`) | 8 | **Borradas** |
| `aptitudes.role.change_cooldown` (aviso de la espera para cambiar de rol, opción ya fuera de la pantalla) | 1 | **Borrada** |
| `eclipse.aptitudes.status.next`, `status.disabled` (el estado se da hoy con `event.aptitudes.status.*`) | 2 | **Borradas** |
| `talent.aptitudes_piloto.*` (restos de un piloto) | 2 | **Borradas** |

Total: **23 claves menos en cada uno de los 11 idiomas** (4622 por idioma) y sus filas de `ui_catalog.py`. Comprobado con todos los
`--check` de idioma del CI, `check_lang.py` y las pruebas Python de `tools/lang`.

