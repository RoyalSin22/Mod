# Opciones para las decisiones de lore abiertas (LOR-1)

**Redactado el 2026-12-08** sobre `main` (`b4b088c`). Tarea LOR-1 de `docs/PLAN_MAESTRO_PENDIENTES.md`. Es solo una
propuesta: **no** cambia el lore ni `DECISIONES_PENDIENTES.md` hasta que el autor elija. Cada afirmación sobre el código
se comprobó leyendo `src/` en esa fecha (se cita el archivo). Ninguna opción introduce linajes, razas, pactos ni
herencias (`AGENTS.md` §3).

Convenciones: «Textos» = claves en `en_us.json` y `es_es.json`, más la copia de `es_es` a las seis variantes
(`AGENTS.md` §5). Las entradas nuevas de las Crónicas van **al final** de `LoreCatalog.ENTRIES` y sus ids de desbloqueo,
en `LoreRules.ALL_VALID_IDS` (los ids guardados no se renombran).

## Resumen

| Id | Estado real | Recomendación |
|---|---|---|
| D-07 | Resuelta de hecho por D-37/D-38/D-39 (Mariscal); el texto del bestiario la contradice | **Cerrar** con D-38 y explicar la corrupción como un Eco atado a la armadura (opción A) |
| D-08 | Abierta; ningún texto del juego menciona los «Cuatro Sellos» | **Insinuar sin afirmar** (opción C) |
| D-09 | Abierta; el código ya trata la Fractura como única por jugador | **Pulsan sin ensanchar** (opción A), sin código |
| D-10 | **Hecha** en v67 (G1): entrada `custodio` en `BestiaryRules` | **Cerrar** (opción A) y retocar el texto del «sello» |
| D-11 | **Resuelta** por D-40 («Damnorath») | **Cerrar** (opción A) |
| D-13 | Implementada en V71: reciben quienes están en el Overworld | **Ratificar** (opción A) y corregir el desbloqueo por Astrolabio/comando |
| D-15 | **Hecha** en V71: pestaña «Crónicas» con `Kind.CHRONICLE` | **Cerrar** (opción A) |
| D-16 | Implementada de forma implícita: «presente en el Overworld al empezar» | **Ratificar** esa definición (opción A) |
| D-23 | El código cuenta desde el **inicio** (`lastFogStart`), marcado provisional | **Desde el inicio** (opción A) |
| D-30 | Sustituida en lo del aldeano por D-36 (tablón); el resto es D-23 | **Cerrar** como sustituida (opción A) |
| D-24 | Arte del Grimorio entregado e integrado (v67 G5) | **Cerrar**, salvo que el autor quiera retratos propios del bestiario |
| D-27 | Superada: T0–T7b implementadas | **Cerrar** |
| D-29 | Es una decisión tomada, colocada por error entre las abiertas | **Mover a «Tomadas»** |

---

## D-07 · Papel narrativo del Coloso Sin Rostro

**Resumen.** La recomendación original era «sin papel fijado», pero después el autor decidió (D-37/D-38/D-39) que el
Coloso es el jefe final de las Tres Torres: el Mariscal de la Vigilia de las Tres Almenas, cuya alma, corrompida al caer
el Primer Eclipse, quedó infundida en su armadura (`docs/V86_DUNGEON_COLOSO.md` §1).

**Comprobado en el código.** `bestiary.aptitudes.faceless_colossus.lore` dice «Un gigante sin rostro, **hecho** para no
temer a nada. Nunca supo por qué»: lo presenta como constructo, no como un caballero corrompido. Tampoco hay ninguna
entrada de las Crónicas para las Tres Torres (`LoreCatalog` tiene 18 y ninguna la menciona); los textos que se encargaron
a Codex (`PROMPT_CODEX_TRES_TORRES_TEXTOS.md`, LOR-3) no se han entregado.

**Riesgo de coherencia.** `01_COSMOLOGIA` §1.6 dice que la Conciencia solo ejerce una **influencia temporal**. Si se
afirmara que el Mariscal sigue controlado por ella, se contradiría esa regla. Los **Ecos** (§1.5, residuo de Esencia
tras la muerte) explican la corrupción sin contradecirla.

| Opción | Qué afirma el lore | Coherencia con 01–09 | Qué cambia en código y datos |
|---|---|---|---|
| **A** · Cerrar con D-38 y leer la corrupción como un Eco | El Mariscal murió en el Primer Eclipse; lo que se mueve en la armadura es su Eco deformado, no la Conciencia | Total: usa §1.5 y no prolonga la influencia de la Conciencia; el Primer Eclipse sigue siendo el histórico (02, regla 1) | Textos `bestiary.aptitudes.faceless_colossus.lore` (y `.tip` si se quiere) y, si aplica, `dismantled_guardian.lore`, generados desde `tools/lang/ui_catalog.py`; entradas nuevas de las Crónicas en LOR-2/LOR-3 (`LoreCatalog`, `LoreRules`, gancho en `dungeon/TowersControllerBlockEntity`) |
| **B** · Cerrar con D-38 sin explicar el mecanismo | «Su alma se infundió en la armadura», sin decir qué es eso | Aceptable, pero deja abierta la lectura de que la Conciencia lo controla todavía | Lo mismo que A; solo cambia la redacción |
| **C** · Mantener «sin papel fijado» | Nada | **Contradice** D-37/D-38, que el autor ya tomó | Ninguno; deja la contradicción del bestiario |

**Recomendación: A.** Pasar D-07 a «Tomadas» con remisión a D-38 y corregir «hecho para no temer» en el mismo cambio en
que entren los textos de LOR-3.

---

## D-08 · ¿Relación simbólica entre los «Cuatro Sellos» y las cuatro llaves?

**Resumen.** La Orden de los Cuatro Sellos (`05_FACCIONES` §Facciones) participa en el sellado del artefacto; el
Custodio entrega cuatro llaves de metal (`temple/CustodianKeyItem`, `TempleKeyRules.Metal`: cobre, hierro, oro y
diamante) que abren cuatro cámaras. ¿Hay que unir las dos cosas?

**Comprobado en el código.** Ningún texto del juego contiene «Cuatro Sellos» (búsqueda en `es_es.json`): la facción solo
existe en la documentación. La pregunta, por tanto, no obliga a corregir nada.

| Opción | Qué afirma el lore | Coherencia con 01–09 | Qué cambia en código y datos |
|---|---|---|---|
| **A** · Sin relación | El cuatro es una coincidencia | Correcta; pierde un recurso narrativo | Ninguno; quitar la nota de `05_FACCIONES` regla 2 |
| **B** · Relación explícita | La Orden forjó las cuatro llaves y cada cámara es uno de sus sellos | Encaja con «participa en el sellado» (05) y con LORE-010 («cuatro cámaras»); fija un dato más sobre la Primera Era | Entrada nueva de las Crónicas (`LoreCatalog` y textos, desbloqueo con `LoreRules.LORE_ARTIFACT_FOUND`, sin id nuevo) o una línea de `.lore` en `CustodianKeyItem` (tooltip y textos) |
| **C** · Insinuar sin afirmar | Un documento de la Orden habla de «cuatro cierres» sin decir que sean las llaves | Es la más coherente con el arco 2: «ninguna facción conocía toda la verdad» (06, verdad 6) | Solo textos, cuando haya una entrada que hable de la Orden (p. ej. del segundo arco); sin código |

**Recomendación: C.** No obliga a nada hoy y deja la puerta abierta a B si el autor la quiere más adelante.

---

## D-09 · ¿Los Eclipses posteriores pulsan la Fractura o la ensanchan?

**Resumen.** El jugador puede invocar el Eclipse una y otra vez (D-01, D-20). Hay que decidir si cada Eclipse agrava la
Fractura Silenciosa o solo la «pulsa» sin cambiarla.

**Comprobado en el código.** `LoreRules.LORE_ECLIPSE_AFTERMATH` (Fractura) se concede **una vez** por jugador al terminar
un Eclipse (`EclipseManager.end`) y `unlocksOnEclipseSurvived` revela «El juramento inconcluso» al segundo Eclipse
superado (V72). No hay contador de Eclipses por mundo. El texto de `arc2.unfinished_oath` dice «la Fractura continuaba
existiendo», sin que aumente.

| Opción | Qué afirma el lore | Coherencia con 01–09 | Qué cambia en código y datos |
|---|---|---|---|
| **A** · Pulsan sin ensanchar | Cada Eclipse reabre la misma grieta durante el evento; al terminar, queda igual | Total: el arco 2 termina sin liberar a la Conciencia (06) y el Eclipse se puede repetir sin contradecirlo | Ninguno; como mucho una frase en `lore.aptitudes.event.eclipse_chronicle.body` |
| **B** · Acumulativos solo en el relato | La Fractura crece con cada Eclipse, sin efecto en el juego | Choca con el cierre del arco 2 si el número de Eclipses no tiene tope; exige un final | Contador por mundo en `event/EclipseState` (NBT nuevo, por defecto 0), entradas de las Crónicas por umbral (`LoreCatalog`, `LoreRules`, `LoreManager`), pruebas en `LoreFlowTest` |
| **C** · Acumulativos con efecto mecánico | Cada Eclipse lo hace más duro | Coherente en el relato, pero es un cambio de balance | Lo de B más `StrongEventRules`/`EclipseAssaultRules`, campos nuevos de configuración con límite en `validated(...)` y fila en `docs/CONFIGURATION.md`; requiere permiso para tocar el balance (`AGENTS.md` §5) |

**Recomendación: A.** Es la que ya refleja el código y no abre un cambio de balance.

---

## D-10 · Entrada de bestiario del Custodio

**Resumen.** La auditoría de la Colección II pedía añadir el Custodio de las Cuatro Llaves al bestiario como encargo de
código aparte.

**Comprobado en el código.** **Ya existe** desde v67 (G1): `BestiaryRules` añade `custodio` (entidad
`aptitudes:custodio_cuatro_llaves`, icono `custodian_key_diamond`, botín las cuatro llaves), con textos `.tip` y `.lore`.
Pero `bestiary.aptitudes.custodio.tip` dice «Guardián [...] **del sello** de un templo. [...] defiende su sello», y desde
V87 el sello visible ya no existe (es el controlador oculto `temple_controller`).

| Opción | Qué cambia | Coherencia | Qué cambia en código y datos |
|---|---|---|---|
| **A** · Cerrar como hecha | Nada | Correcta; deja la referencia al «sello» | Ninguno |
| **B** · Cerrar y retocar el texto | El Custodio «defiende su templo» o «las cámaras interiores», como en LORE-012 (`temple.last_mandate`) | Mejor: sigue V87 y V89 | Textos `bestiary.aptitudes.custodio.tip` y `.lore` en `tools/lang/ui_catalog.py` y los JSON; también pt/fr/de con sus generadores |

**Recomendación: B.** Cerrar D-10 y hacer el retoque cuando se toquen los textos de LOR-2.

---

## D-11 · Nombre definitivo del artefacto

**Resumen.** «Embrión del Umbral» se aceptó como provisional (D-21) a la espera de un nombre definitivo.

**Comprobado en el código.** D-40 lo resolvió: **Damnorath, «Embrión de la ruina»**. Existe `item/DamnorathItem`; el id de
registro sigue siendo `resonador_del_umbral` y el id de lore `behelit_lore_unlocked` (no se cambian, D-40).
`09_CADENA` y `10_PLAN` aún citan `item/BeheritItem` en algunas filas históricas.

| Opción | Qué cambia | Qué cambia en código y datos |
|---|---|---|
| **A** · Cerrar con D-40 | Nada | Ninguno; opcionalmente, una nota en 09/10 de que `BeheritItem` es hoy `DamnorathItem` |
| **B** · Reabrir para otro nombre | Nombre visible | Textos (11 idiomas), `PROMPT_ARTE_ARTEFACTOS_ECLIPSE.md`; los ids de registro y de lore **no** cambian |

**Recomendación: A.**

---

## D-13 · ¿Quién recibe los desbloqueos nacidos de un evento de mundo?

**Resumen.** La Niebla, la Lluvia y el Eclipse son globales, pero el lore es por jugador. Hay que fijar quién recibe
EVENT-001/002/003 y LORE-013/014 y qué pasa con quien estaba desconectado.

**Comprobado en el código.** Se concede a `world.getPlayers()` del Overworld en el momento exacto:
`WorldEventManager.startByPlayer` (Niebla y Lluvia, al empezar), `EclipseManager.start` (`LORE_ECLIPSE_SACRIFICE`, al
empezar) y `EclipseManager.end` (`LORE_ECLIPSE_AFTERMATH`, al terminar, también a los caídos; el «superviviente» exige no
haber caído). Quien está desconectado o en otra dimensión no recibe nada.

**Incoherencia detectada.** `EclipseManager.start` concede `LORE_ECLIPSE_SACRIFICE`, cuyo texto empieza «La llama consumió
la reliquia», **también** cuando el Eclipse empieza por calendario, por `/aptitudes eclipse start` (`forceStart`) o por el
Astrolabio del Ocaso. En esos casos no hubo sacrificio.

| Opción | Regla | Coherencia | Qué cambia en código y datos |
|---|---|---|---|
| **A** · Presentes en el Overworld (actual) | Lo vive quien está allí | Encaja con 06 «el progreso de lectura pertenece a cada jugador» y con «vivir el evento» | Ninguno para la regla. Para la incoherencia: llamar a `unlocksOnDamnorathSacrifice` solo desde la vía del Damnorath (`EclipseManager`, método de convocatoria), y conceder en las demás un id nuevo o la crónica `event.eclipse_chronicle` con otra fuente; ajustar `LoreFlowTest` |
| **B** · Presentes y, al volver, los desconectados | Quien se conecte después de un evento completado lo recibe | Generosa; puede chocar con «primer encuentro» (D-16) | Época de evento por mundo en `WorldEventState`/`EclipseState` (NBT nuevo), última época vista por jugador en `LoreState` (attachment `aptitudes:lore`, campo nuevo con valor por defecto), comprobación en `LoreManager.register` (JOIN), pruebas del códec |
| **C** · Solo participantes (radio o combate) | Hay que estar cerca o luchar | Más exigente; depende de D-16 | Seguimiento de participantes en `WorldEventManager` y `EclipseManager`, regla pura nueva con JUnit |

**Recomendación: A**, con la corrección del desbloqueo del sacrificio como tarea de código aparte (pequeña).

---

## D-15 · ¿Dónde viven las crónicas de eventos (Colección II)?

**Resumen.** La auditoría dejó abierta la estructura de las crónicas: capítulo nuevo o el mismo estado de lectura que el
lore.

**Comprobado en el código.** Resuelto en V71 (T7b): `LoreCatalog.Kind.CHRONICLE` con tres entradas
(`event.soul_fog_chronicle`, `event.ember_rain_chronicle`, `event.eclipse_chronicle`) en la pestaña «Crónicas» de
`GuideScreen` (`Page.LORE`), con el mismo attachment `aptitudes:lore` (sin persistencia paralela, como pide 08).

| Opción | Qué cambia | Qué cambia en código y datos |
|---|---|---|
| **A** · Cerrar con la solución de V71 | Nada | Ninguno |
| **B** · Separar visualmente lore y crónicas | Dos secciones o un filtro en la pestaña | Solo cliente: `client/screen/GuideScreen` (filtrar por `Kind`), textos de la cabecera; sin cambios de datos |

**Recomendación: A.** B es una mejora de interfaz opcional que no necesita decisión de lore.

---

## D-16 · «Primer encuentro documentado» y «primera participación»

**Resumen.** La Colección II pide desbloquear EVENT-001 en el «primer encuentro documentado» con la Niebla y EVENT-002
en la «primera participación» en la Lluvia, sin definir qué cuenta.

**Comprobado en el código.** De hecho se aplica «estar en el Overworld cuando el evento empieza»
(`WorldEventManager.startByPlayer`, comentario V71). Basta con estar conectado y lejos.

| Opción | Definición | Coherencia | Qué cambia en código y datos |
|---|---|---|---|
| **A** · Presencia al empezar (actual) | Encuentro = estar en el Overworld al comenzar | Sencilla y coherente con D-13 A | Ninguno; documentar la definición en 08 |
| **B** · Encuentro real | Matar una criatura del evento (Errante Velado u Osario de la Niebla; Escorificador o criaturas de la Lluvia) | Más fiel a «documentado»; parecida al bestiario | Gancho de muerte de criatura en `WorldEventManager` (ya lleva el conjunto `ALIVE` de criaturas del evento), regla pura en `LoreRules` con prueba; mover el desbloqueo de `startByPlayer` a ese gancho |
| **C** · Supervivencia | Seguir vivo al terminar el evento (como el Eclipse) | Exigente; la Niebla dura un día entero | Gancho al terminar la Niebla y la Lluvia en `WorldEventManager`, seguimiento de caídos como `EclipseState.fallen` |

**Recomendación: A.** Ya funciona, no añade ganchos en caminos calientes y concuerda con D-13. B es la mejor alternativa
si el autor quiere que la crónica haya que ganársela.

---

## D-23 · ¿Los 10 días de espera de la Niebla se cuentan desde el inicio o desde el final? (A-8)

**Resumen.** La Niebla dura un día (`fogDurationTicks = 24 000`) y se convoca desde el tablón (D-36). La diferencia
entre las dos lecturas es de un día de los diez.

**Comprobado en el código.** Desde el **inicio**: `WorldEventState.lastFogStart` se fija en `startByPlayer` y
`fogReply` usa `EventTriggerRules.ready(lastFogStart, ...)`. El Javadoc de `EventTriggerRules` lo marca «provisional».
La Lluvia también cuenta desde el inicio (`lastEmberStart`). El Eclipse, en cambio, cuenta desde el **final**
(`EclipseState.lastEndTick`, C3).

| Opción | Regla | Coherencia | Qué cambia en código y datos |
|---|---|---|---|
| **A** · Desde el inicio (actual) | 10 días desde que empieza | Igual que la Lluvia; difiere del Eclipse | Quitar «provisional» del Javadoc de `EventTriggerRules`; filas de `docs/CONFIGURATION.md` y 09 (A-8 resuelta) |
| **B** · Desde el final | 10 días desde que termina | Igual que el Eclipse | Campo `lastFogEnd` en `WorldEventState` (NBT nuevo; para mundos existentes, respaldo `lastFogStart + duración`), fijarlo al terminar la Niebla en `WorldEventManager`, `fogReply` lo usa; pruebas en `EventTriggerRulesTest` |

**Recomendación: A.** Ya está implementada y probada con JUnit; B cuesta un campo persistente para un día de diferencia.
Si el autor quiere una sola regla para todo, que diga cuál y se aplica a los tres eventos.

---

## D-30 · Mayús + clic en el aldeano y espera desde el inicio (provisionales de T1)

**Resumen.** T1 dejó dos provisionales: «hablar» con el aldeano con Mayús + clic derecho y la espera contada desde el
inicio.

**Comprobado en el código.** D-36 sustituyó al aldeano por el tablón de contratos: `ContractManager` llama a
`WorldEventManager.fogReply`/`startFogByContract`, y `world/GuildVillagers` ya no contiene ninguna lógica de la Niebla
ni de Mayús. El segundo punto es exactamente D-23.

| Opción | Qué cambia | Qué cambia en código y datos |
|---|---|---|
| **A** · Cerrar como sustituida por D-36 (aldeano) y D-23 (espera) | Nada | Ninguno; actualizar la fila T1 de `10_PLAN` (sigue citando `talkToGuildmaster`, que ya no existe) |
| **B** · Recuperar el aldeano como segunda vía | El aldeano también inicia la Niebla | `world/GuildVillagers`, `WorldEventManager`, textos; contradice D-36 y duplica la vía |

**Recomendación: A.**

---

## Cierres que hay que confirmar

| Id | Pregunta | Prueba de que está cerrada | Propuesta |
|---|---|---|---|
| D-24 | Referencia gráfica del bestiario y rediseño del Grimorio | v67 G5: piezas de pergamino de `tools/textures/source/ui/guide/` (`window`, `panel`, `portrait`, `ribbon`, emblemas…) generadas con `gen_guide_ui.py` e integradas en `client/screen/GuideUi`; `docs/V67_GRIMORIO_DISENO.md` deja huecos provisionales para la referencia | **Cerrar.** Mantenerla abierta solo si el autor quiere además retratos propios por criatura (hoy la carta muestra el modelo) |
| D-27 | Autorizar T0 y la tanda inicial y la política de ramas | D-29 las autorizó y `10_PLAN` §Estado real muestra T1–T7b implementadas | **Cerrar** como superada |
| D-29 | T0/T1 autorizadas; el caballero coronado de la imagen no es un mob | Es una decisión del autor, no una pregunta | **Mover a «Tomadas»** |

## Tareas de código que saldrían de estas recomendaciones (ninguna autorizada)

1. Desbloqueo del sacrificio solo con el Damnorath (D-13): `event/EclipseManager`, `guide/LoreRules`, `LoreFlowTest`.
2. Textos del Coloso y del Custodio (D-07 A, D-10 B): `tools/lang/ui_catalog.py` y JSON de idioma; mejor junto a LOR-2/LOR-3.
3. Limpieza de documentos: «provisional» en `EventTriggerRules` (D-23), filas T1/T5 de `10_PLAN` y referencias a
   `BeheritItem` en 09 (D-11, D-30).
