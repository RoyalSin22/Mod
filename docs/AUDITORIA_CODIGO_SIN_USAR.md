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
| `SynergyRules.damageModifierForPath`, `radiusModifierForPath` | **Borrados** (2026-12-24, decisión del autor): devolvían siempre 1.0; el radio y el daño por senda ya se aplican desde `PathSynergyRules` |
| `PieceBossRules.coreDamage` | **Conectado** (2026-12-24, decisión del autor): `GuardianEntity.damage` calculaba el mismo ×1,5 al núcleo expuesto en línea; ahora llama a la regla pura. Mismo resultado de siempre |
| `PieceBossRules.deflectedSpeed`, `ORB_DEFLECT_BONUS` | **Borrados** (2026-12-24, decisión del autor): la esfera del Autómata devuelta por un jugador solo se devuelve una vez (sin toma y daca que se acelere), y sigue multiplicando su velocidad por 1,3 fijo en `AutomatonOrbEntity`, tal y como se probó en partida. El tope con velocidad máxima no se usaba |

Claves de idioma sin usar (paso 2.6): lista en el §6.

## 5. Fase 2, 2.ª parte (2026-12-23, aprobada por el autor)

| Qué | Resultado |
|---|---|
| Estudios del Osario, fases 1–4 (`studies/osario_v84/fase1…fase4`) | **Borrados** (unos 10 MB). Se quedan la fase 5, cuya animación usa el editable `osario_quebrado.bbmodel`, y la fase 6 (entrega aprobada) |
| `ref/osario_v84_fase0` y `ref/osario_v65_codex` | **Borrados** (unos 9 MB). `osario_v65_codex` se regenera desde git con `tools/models/archive_osario_v84.py` |
| Enlaces de `V84_OSARIO_FASE1…4` y `V84_OSARIO_QUEBRADO` | Apuntan al commit `7134b6c` en GitHub, donde siguen los archivos; nota MEM-1 bajo cada título |
| `docs/V88_fortaleza_concepto.png` (3,6 MB) | **Pasado a JPG** (0,55 MB, calidad 88) |
| 16 planes, encargos y pruebas cerrados | **Movidos** a `docs/historico/` con `git mv` y enlaces actualizados. `PLAN_CODEX_2`, `PLAN_CLAUDE` y `PLAN_AVANCE` se quedan en `docs/` porque los enlaza `docs/lore/` |

El historial de git no adelgaza (reescribirlo está prohibido): lo que baja es el árbol que se clona y se empaqueta.

## 6. Claves de idioma sin usar (paso 2.6, 2026-12-23)

`python3 tools/lang/find_unused_keys.py --out docs/AUDITORIA_CLAVES_SIN_USAR.md` clasifica las 4 645 claves de `en_us.json`. Se cuentan
como usadas las que aparecen tal cual (819), las que pone el juego por el id de registro (145; incluye `block.aptitudes.*`,
`effect.aptitudes.*`, `death.attack.aptitudes.*`) y las que el código arma con un prefijo más un id que existe (3 630; incluye
`config.aptitudes.field.<campo>`, las sendas `<rol>_<senda><escalón>`, `boss_<jefe>`, `key.aptitudes.ability_<n>` y
`temple.aptitudes.trial.wave_<n>`/`crypt.wave_<n>`). Quedaban **51 candidatas**, revisadas a mano una por una.

| Grupo | Claves | Por qué sobran | Las genera |
|---|---|---|---|
| `keystone.aptitudes.<plantilla>` y `.desc` | 20 | El juego muestra la piedra angular con las claves del nodo S7 (`node.aptitudes.<rol>_<senda>7`); estas nunca se leen | `gen_path_lang.py` (tabla `TEMPLATE`) y `ui_catalog.py` |
| `screen.aptitudes.paths.*`, `path.or` | 6 | Eran de la pantalla de Sendas, borrada en v67 (el árbol unificado usa `paths.button`, `confirm_*` y `learn`) | `gen_path_lang.py` |
| `screen.aptitudes.roles.*`, `uniques.*`, `tab.uniques`, `tree.*`, `shift_hint` | 11 | Textos de las pantallas anteriores al árbol unificado de v67 (roles, pestaña de legendarias y árbol antiguo) | `ui_catalog.py` y otros catálogos |
| `aptitudes.role.change_cooldown` | 1 | La opción `roleChangeCooldownMinutes` ya no avisa (MEM-1, 1.ª parte) | `ui_catalog.py` |
| `lore.aptitudes.<aviso>` (6) | 6 | Avisos de desbloqueo del lore que nunca se enviaban: `LoreManager` solo sincronizaba el grimorio | `lore_catalog.py` / `gen_lore_lang.py` |
| `advancement.aptitudes.summon_eclipse` y `.description` | 2 | El logro real es `eclipse_caller`; no hay avance `summon_eclipse` | `ui_catalog.py` |
| `eclipse.aptitudes.status.next`, `.disabled` | 2 | El estado sale de `event.aptitudes.status.*` desde los eventos rotativos | `ui_catalog.py` |
| `key.aptitudes.uniques` | 1 | No hay tecla registrada con ese nombre | `ui_catalog.py` |
| `talent.aptitudes_piloto.*` | 2 | Restos del piloto de talentos | `ui_catalog.py` |

Para borrarlas hay que quitarlas **de su generador** y regenerar los 11 idiomas; si solo se quitan del JSON, los `--check` del CI
fallan.

**Hecho (2026-12-23, decisión del autor): 45 borradas y 6 conectadas.** Se borraron de los 11 idiomas y de sus generadores:
`gen_path_lang.py` deja de escribir `keystone.aptitudes.*` (sus textos siguen en `ui_catalog.KEYSTONE_TEXT` porque dan la
descripción del nodo S7 en pt/fr/de) y las cinco claves de la vista de sendas, y `ui_catalog.py` pierde 20 filas más. Los seis
avisos del lore se **conectaron** en vez de borrarse: `LoreManager` los envía al chat al desbloquear la entrada por primera vez,
salvo en la migración al conectarse (`LoreRules.noticeKey`, `LoreNoticeRulesTest`). `find_unused_keys.py` ya no encuentra ninguna
clave sin uso (4 600 claves). Comprobado con todos los `--check` de idioma del CI, `check_lang.py` y las pruebas Python de
`tools/lang`.
