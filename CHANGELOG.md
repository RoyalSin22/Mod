# Registro de cambios

Formato basado en [Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/); versiones con
[Versionado Semántico](https://semver.org/lang/es/). Las «vNN» son las etapas internas de desarrollo.

## [Sin publicar]

### Documentación (ECO-1, inventario de materiales)
- Nuevo `docs/ECO1_INVENTARIO_MATERIALES.md`: fuentes y usos de 30 materiales, extraídos del código y los datos. Sin cambios de juego.
- Deja anotados, sin corregir: la ficha de expedición no tiene fuente, el primer Eclipse depende de Damnorath y las tiradas extra de
  botín pueden saltarse el filtro de la Niebla. Sin probar en partida.

### Corregido (V103: Dualidad, Vacío, Reacción, Colapso, Eco y Forma)
- **Dualidad** cura como mucho 4 de vida por aliado y pulso (cambio de equilibrio; antes no tenía tope).
- **Vacío** se centra a los pies de la criatura hostil a la que apuntas (hasta 16 bloques). Sin ella, donde termina la mirada, como antes.
- La espera de la **Reacción elemental** ya no se reinicia al desconectar y volver a entrar.
- El **Colapso de elementos** ya no gasta el recurso del rol ni sale como potenciado, porque no usa el rango extra.
- El **Eco** de Agua durante la Forma de Agua solo apaga al objetivo: su cura se saltaba el límite de 1 por segundo.
- La **Forma elemental** termina si dejas de tener el rol de Chamán activo, y retira los efectos que dio (antes seguían la esquiva, las curas,
  la lentitud y la inmunidad). Las pociones no se tocan.
- **Sin probar en partida.**

### Mantenimiento (MEM-1, mecánicas del Guardián Desmontado y el Autómata)
- `PieceBossRules.coreDamage` se **conecta**: `GuardianEntity.damage` calculaba el mismo ×1,5 al núcleo expuesto repetido en línea;
  ahora llama a la regla pura. Mismo resultado de siempre, sin cambio de balance.
- `PieceBossRules.deflectedSpeed` y `ORB_DEFLECT_BONUS` se **borran** con su prueba (decisión del autor): la esfera del Autómata
  devuelta por un jugador solo se devuelve una vez, sin un toma y daca que la acelere, así que el tope de velocidad no se usaba; la
  devolución sigue multiplicando por 1,3 fijo en `AutomatonOrbEntity`, tal y como se probó en partida. Cierra MEM-1 (fase 2).

### Corregido (V103 fase 4: Huracán, recurso potenciado y Forma de Agua)
- **Huracán** expulsaba a los enemigos: el retroceso del golpe ganaba a la atracción. Ahora la velocidad hacia ti se fija después del
  golpe (a menos de 1,5 bloques se quedan sin velocidad horizontal).
- La **Técnica elemental** y las **tres supremas** ya no gastan el recurso del rol ni salen como potenciadas, porque no usan el rango
  extra. La Convergencia (sin suprema disponible) lo sigue usando.
- La **Forma de Agua** curaba 1 por cada golpe y cada enemigo. Ahora cura como mucho 1 por segundo; la cura pasiva de cada 2 s
  comparte esa espera. La cura por golpe fuera de la Forma no cambia.
- **Sin probar en partida.**

### Mantenimiento (CI, marcadores de conflicto)
- El CI falla si algún archivo versionado conserva marcadores de conflicto de Git, como llegó a pasar en `main` con `AGENTS.md` y
  `CHANGELOG.md`. Sin cambios en el mod.

### Corregido (FIX-06, sinergia de movimiento Y1)
- La bonificación de movimiento (`synergyBonusY1Radius`, ×1,20) solo llegaba a las activas que buscan enemigos alrededor. Ahora cada
  activa de movimiento mejora algo:
  - **Alcance**: Paso sombrío, Parpadeo, Garfio, Abalanzarse (también su impulso), Corte relámpago, Cadena de sombras (distancia entre
    saltos), Salto de espadachín (también su tope de impulso) y Ragnarök.
  - **Impulso**: Propulsores (solo horizontal), Estocada y Patada voladora (también el recorrido que golpea).
  - **Radio**: Salto aplastante, Salto del dragón y las embestidas de Maestro/Definitivo, como hasta ahora.
- **Cambio de equilibrio:** las sendas con **esquiva** activan también la mejora de movimiento (Mago C, Monje A y B, Espadachín A,
  Cambiaformas B).
- El tooltip del árbol dice «radio», «alcance» o «impulso» según la activa. **Sin probar en partida**: las distancias recorridas hay
  que medirlas en el juego.

### Corregido (FIX-04, curaciones por el punto común)
- `CombatEvents.heal()` ahora pide el **tipo** de curación (`logic/HealRules`, puro, con `HealRulesTest`), que separa tres decisiones:
  - **Bono de la postura de Apoyo (+10 %)**: solo el apoyo por una acción (habilidades, firmas, definitivas, combos de apoyo) y las dos
    curaciones de mascotas del Domador y del festín feral.
  - **Señal** (partículas y sonido): solo el apoyo, incluido el periódico.
  - **Telemetría**: todas. `/aptitudes telemetry` mantiene la «curación de apoyo» comparable y desglosa aparte la propia, el robo de vida,
    la regeneración, los objetos y las mascotas.
- **Cambio de equilibrio:** *Drenaje de almas* deja de llevar el +10 % (es robo de vida). El Estus, la regeneración pasiva y el robo de
  vida siguen sin bono.
- Incluye las curaciones de piedras angulares y remates de combo (FIX-02) y las del Chamán (V103 fase 4). En el Chamán, el **tótem de
  Agua** y la **forma de Luz** siguen llevando el +10 %, como antes (decisión del autor). **Sin probar en partida.**

### Mantenimiento (MEM-1, claves de idioma sin usar y avisos del lore)
- Nuevo `tools/lang/find_unused_keys.py`: clasifica las claves de `en_us.json` (literales, de registro, armadas en el código o sin
  rastro) y escribe `docs/AUDITORIA_CLAVES_SIN_USAR.md`. Solo informa.
- 51 claves revisadas a mano (`docs/AUDITORIA_CODIGO_SIN_USAR.md` §6). Por decisión del autor, **45 borradas** de los 11 idiomas y de
  sus generadores (restos de la antigua pantalla de sendas, de la de habilidades únicas y de la de roles anterior a v67, el aviso de
  la espera para cambiar de rol, dos textos de estado del Eclipse, piedras angulares duplicadas del nodo S7, un logro que no existe
  y restos del piloto de talentos) y **6 conectadas**:
- **Avisos del lore:** al desbloquear por primera vez la Niebla, la Lluvia de brasas, la caída del Custodio, la cámara de diamante, el
  sacrificio del Damnorath o el final del Eclipse, sale en el chat una línea morada en cursiva. No sale al migrar mundos antiguos.
  `LoreRules.noticeKey` (`LoreNoticeRulesTest`). **Sin probar en partida.**

### Documentación (plan maestro, auditoría externa)
- `docs/PLAN_MAESTRO_PENDIENTES.md` suma 26 puntos aprobados por el autor (de `ENT-1` a `PRO-1`), con diagnóstico, archivos y riesgo
  de balance en la ficha AUD, y dos decisiones pendientes en §5. Sin cambios de código.

### Aclarado (FIX-03, `modSpawnScale` muy bajo)
- Con `modSpawnScale` de 0 a 4 no salen el Osario ni el Errante en la Niebla y no se consiguen los materiales del Ancla del Velo. Ahora lo
  avisan el tooltip de la opción (todos los idiomas), `docs/CONFIGURATION.md` y el registro al cargar la configuración. Las apariciones y
  el valor por defecto (100) no cambian (`SpawnTableRulesTest`).

### Corregido (FIX-05, indicador de la Resonancia de grupo Y2)
- La Resonancia multiplica la **bonificación** de XP de grupo, no la XP total: los comentarios del código decían «+15 % XP».
- El indicador (y la cuenta para «Sinergista») solo se activa si la Resonancia añade al menos 1 de XP. Antes se encendía aunque la
  ganancia fuese 0. La XP repartida no cambia (`PartyRulesTest`). **Sin probar en partida.**

### Añadido (DET-2, aviso antes del Eclipse convocado, 2026-12-23; decisiones del autor)
- **F6:** el Eclipse convocado con el Astrolabio del Ocaso o con el sacrificio del Damnorath ya no empieza al instante: mensaje a todo el
  servidor, campana a quien está en el Overworld y cuenta atrás en 60, 30, 10 y 5–1 s. Mientras dura no se puede convocar otro, ni empiezan
  la Niebla de almas (el contrato la da por ocupada), la Lluvia de brasas o `/aptitudes event start`. La cuenta
  atrás se guarda con el mundo (`summon_at` en `aptitudes_eclipse`), así que sobrevive a un reinicio; si al llegar el momento el Eclipse está
  desactivado o ya empezó otro por comando, la convocatoria se pierde. El logro `eclipse_caller` se concede al convocar. Opción
  `eclipseSummonWarningSeconds` (60; 0 = al instante, como antes). Regla pura `event/EclipseCountdownRules` (`EclipseCountdownRulesTest`).
- **D5:** el Astrolabio se sigue fabricando como hasta ahora (receta en la Mesa del gremio con un Fragmento de eclipse); no se añade botín
  ni trueque. **Sin probar en partida.**

### Añadido (V103 fase 4: Técnica, Tótem, Forma, Guarda y supremas del Chamán)
- **Técnica elemental** (nodo nuevo, nivel 40): Supernova, Océano, Huracán, Tormenta, Gea, Sol o Vacío, según el elemento activo, que debe estar a nivel 3.
- **Tótem y Forma** actúan distinto con cada elemento. La Forma se queda con el elemento con el que se lanzó. El Tótem de Agua cura en vez de atacar.
- **Tres supremas** sustituyen a la definitiva si sus elementos están a nivel 2: Desintegración, Diluvio celeste y Dualidad.
- El capítulo Chamán del grimorio explica cada variante.

### Cambiado (V103 fase 4)
- **Guarda elemental** protege solo de lo que corresponde al elemento activo. **Reacción elemental** tiene 12 s de espera, con cuenta atrás en el HUD. La
  **Forma** ya no da Resistencia I, salvo la de Tierra (Resistencia II).

### Corregido (V103 fase 4)
- La bonificación mágica de Reacción elemental no se aplicaba a los hechizos del propio Chamán.
- Sin probar en partida.

### Añadido (FIX-02 parte 2, seis piedras angulares más en el remate de combo)
- Las 6 plantillas que no hacían nada en el remate de combo ya tienen efecto (cifras aprobadas por el autor), con la misma espera de
  20 s: **Carnicería** cura un 10 % y da Prisa II 5 s; **Sobrecarga** adelanta en 1 la habilidad gratuita; **Detonación** hace 4 de
  daño a 3 bloques del rematado; **Contagio** pasa sus efectos a 2 enemigos (máximo 5 s); **Legión** cura un 20 % a tus esbirros y a
  ti 1 por esbirro (máximo 3); **Fortuna** dobla la probabilidad de botín extra si matas al rematado en 5 s (jefes no).
- Balance: con una de estas en el rol principal, la del secundario ya solo salta si la principal no hace nada. Sin opciones de
  configuración nuevas. Detalle en `docs/FIX02_REMATE_ANGULAR.md`. **Sin probar en partida.**

### Cambiado (reparto del Gran Osario: daño de las invocaciones)
- El daño de las invocaciones y mascotas de un jugador suma entero para el mínimo del trofeo (`osarioBossMinDamagePercent`) si él hizo
  en persona al menos el 2 % de la vida del jefe (6,8 de 340); sin ese mínimo solo cuenta el suyo. Decisión del autor. Se atribuye con
  `CombatEvents.ownerOf`, como en la telemetría, y se guarda aparte en el NBT del jefe (los ya guardados se leen sin problema).
  Pruebas en `OsarioBossRulesTest`. **Sin probar en partida.**

### Corregido (FIX-02 parte 1, piedra angular en el remate de combo)
- El remate de combo (sinergia Y5) elegía la primera piedra angular por el orden interno de la lista. Con dos roles, 655 de las 1.230
  combinaciones con alguna válida elegían una sin efecto en el remate. Ahora manda la del rol principal y, si no hace nada, se
  prueba la del secundario (`role/ComboKeystoneRules`, puro, con `ComboKeystoneRulesTest`).
- La sinergia solo se marca, y la espera de 20 s solo se gasta, si hubo efecto. Antes se gastaban siempre.
- La chispa de Tempestad del remate ahora sí daña al enemigo rematado: la invulnerabilidad breve tras el golpe la anulaba. Tampoco
  cuenta ya como primer golpe del combo siguiente.
- Carnicería, Sobrecarga, Detonación, Contagio, Legión y Fortuna no tenían efecto en el remate: llegan en la parte 2.
  **Sin probar en partida.**

### Corregido (FIX-07, sinergia Y4 desfasada)
- El bono de **armadura y senda (Y4)** solo se recalculaba al cambiar de rol, aprender un nodo o reaparecer: al ponerse la Armadura
  Ascendida no llegaba y al quitársela se quedaba puesto. Ahora se revisa cada segundo y sigue a la armadura puesta. El valor no cambia
  (`synergyBonusY4Defense`). El aviso de sinergia sale al activarse, no cada segundo (`ArmorSynergyRulesTest`). **Sin probar en partida.**

### Corregido (FIX-01, reparto del Gran Osario)
- El golpe que mata al Gran Osario ya cuenta para el mínimo de `osarioBossMinDamagePercent`. Antes se anotaba después del reparto y
  quien llegaba al mínimo justo con ese golpe se quedaba sin trofeo. Ahora el daño se anota en `applyDamage`, antes de `onDeath`.
- El reparto se cierra una sola vez: `OsarioBossRules.settle` elige a los jugadores y vacía las cuentas de daño. Pruebas del umbral
  exacto en `OsarioBossRulesTest`. El daño de las invocaciones sigue sin contar. **Sin probar en partida.**

### Documentación (ART-5, créditos y licencias)
- `CREDITS.md` actualizado: procedencia de cada parte del arte (IA con su encargo, programa, Blockbench o «por confirmar»), audio,
  textos y código; quita unas líneas del README que se habían colado en sus notas.
- `LICENSES.md` nuevo: dependencias con versión, papel y licencia (incluida Player Animation Library) y aclaración de que el JAR
  no lleva bibliotecas de terceros dentro.

### Añadido (V103 fase 3: Luz y Sombra)
- **Luz y Sombra se pueden elegir:** una al nivel 40 del Chamán y la otra al 50, en casillas propias. Entre los dos niveles se puede cambiar una por otra
  gastando un cambio; no se pueden cambiar por un elemento base.
- **Evolución por uso**, como los base: Alba → Resplandor → Sol y Penumbra → Eclipse (Sombra) → Vacío, con color propio por nivel.
- **Luz:** cada lanzamiento os cura 1 a ti y a los aliados a 6 bloques (nivel 2) e inmunidad a Ceguera y Oscuridad (nivel 3).
- **Sombra:** +10 % de daño por la espalda (nivel 2), visión nocturna y detección a un 40 % menos de distancia (nivel 3), y +10 % de daño de noche.
- **Cuatro fusiones:** Llama sagrada (Luz + Fuego), Agua bendita (Luz + Agua), Fosa (Sombra + Tierra) y Susurro (Sombra + Viento).
- **Mixin nuevo** `DetectionMixin`, sobre el mismo factor de distancia que usan agacharse y la invisibilidad.
- Sin probar en partida.

### Mantenimiento (MEM-1, fase 2, 2.ª parte)
- Fuera del árbol los estudios de las fases 1–4 del Osario y las referencias `osario_v84_fase0` y `osario_v65_codex` (unos 19 MB);
  siguen en el historial de git y los enlaces de los documentos V84 apuntan al commit `7134b6c`. Se quedan la fase 5 (la usa el
  editable) y la fase 6. El concepto de la fortaleza V88 pasa a JPG (de 3,6 a 0,55 MB).
- 16 planes, encargos y protocolos ya cerrados pasan a `docs/historico/` (con índice) y se actualizan sus enlaces. Sin cambios en el mod.

### Añadido (CFG-1 fase 2, perfiles de dificultad)
- Botón **Perfil…** en la pantalla de configuración (solo operadores): compara el valor actual con Casual, Normal y Souls y, tras
  confirmar, el servidor aplica de una vez 10 opciones de dificultad (XP base de habilidades y roles, pérdida al morir, élites,
  Eclipse, Amenaza, parada tardía y reinicio propio). Normal son exactamente los valores por defecto; nada se sale de los límites
  (`ConfigProfileRulesTest`). El resto de la configuración no cambia y no se cambia ningún valor por defecto. **Sin probar en partida.**

### Corregido (FIX-08, pruebas de Herbolista y Druida en bucle)
- **Flores y brotes con rendimiento decreciente**, el mismo del Ingeniero (`xpDiminishing*`): a partir de 20 por minuto la XP de rol baja.
- **La prueba de Maestro no cuenta repeticiones:** ni romper una flor que colocó un jugador, ni plantar donde ya se plantó sin que
  después se talara un árbol allí. Antes bastaba con colocar y romper la misma flor (500) o el mismo brote (300).
- Cultivos maduros, antorcha brillante y bayas siguen dando XP completa y cuentan siempre.
- `PlacementTracker` ahora marca también las flores (antes ninguna planta) y la marca se consulta una sola vez por rotura, en `XpEvents`,
  que pasa el resultado a `RoleEvents.onHarvest`. Los huecos plantados se guardan solo en memoria: reiniciar el servidor los olvida.
- Pruebas: `GatherRulesTest`. **Sin probar en partida.**

### Añadido (EST-1, postura del Chamán, 2026-12-22)
- Con el rediseño V103 ya en `main` (su arma sigue siendo el orbe elemental), el Chamán tiene postura de **Foco arcano**: orbe a la altura del pecho
  entre las dos manos (`stance_elementalist`) y la mecánica de esa plantilla (+10 % de energía y −2 de armadura en combate; +25 % de energía fuera
  de combate). Con esto los 20 roles tienen postura. **Sin probar en partida.**

### Documentación (DET-1, documentación desfasada)
- **Política de Git** igual en `AGENTS.md` §4 y `docs/CONTEXTO_CODEX.md` §4 (decisión del autor, 2026-12-22): commit en la rama
  propia de la tarea sin pedir autorización; push, PR y merge a `main` solo con autorización expresa para esa tarea. Desaparece la
  rama fija `claude/v63d-correcciones`.
- `AGENTS.md` §7 remite a la tabla maestra de `docs/PLAN_MAESTRO_PENDIENTES.md` y aclara qué «T4–T6» se probaron. `CONTEXTO_CODEX.md`:
  repositorio `RoyalSin22/Mod`, `LoadoutCodec` de 4 bits, Mesa sin armaduras de rol y lista de pruebas remitida a `AGENTS.md` §6.
- `README.md` ya no dice que la transformación conserve la caja del jugador (v26); `ROADMAP` ya no pide las 80 piezas de armadura (V80).
- `docs/PENDIENTES.md`: los textos de la convocatoria del Eclipse ya son claves de idioma. Solo documentación, sin cambios de código.

### Añadido (CFG-1 fase 1, categorías de la configuración)
- La pantalla de configuración tiene un botón **Categoría** (abajo a la izquierda; Mayús + clic, hacia atrás) que filtra las 222
  opciones por Progresión, Combate, Roles, Eventos, Mundo, Jefes, Interfaz o Rendimiento, y se combina con la búsqueda.
- Tabla explícita en `config/ConfigCategoryRules` (`ConfigCategoryRulesTest` falla si una opción nueva no tiene categoría o la
  tabla nombra una que no existe). No cambia ningún valor ni ningún valor por defecto. Los perfiles (Casual / Normal / Souls) llegan
  en la fase 2, cuando el autor apruebe sus cifras.

### Añadido (V103 fase 2: afinidad de los elementos del Chamán)
- **Afinidad por uso:** cada lanzamiento que daña a un enemigo o cura a un aliado da 1 punto a su elemento (0,5 a cada base en una
  fusión). Con 150 llega al nivel 2 y con 600 al 3. Repetir el mismo objetivo rinde menos a partir de 10 lanzamientos. Se conserva al
  morir y al cambiar de elemento.
- **Pasiva de combate (nivel 2, solo el elemento activo)** y **utilidad (nivel 3, cualquier elemento colocado)** para los 5 elementos base.
  Con Rayo a nivel 3, agacharse y usar el Orbe elemental llama a la lluvia una vez por día de juego.
- **Entorno (+10 %):** Agua bajo la lluvia, Fuego en el Nether y Tierra bajo tierra.
- **Aspecto por nivel:** nombre, color, cantidad de partículas y sonido. El Magma a nivel 3 se llama Volcán.
- **Comando** `/roles admin affinity <jugador> <elemento> <0-600>` para probarlo.
- Las curas de los Estallidos de Agua y Luz pasan por `CombatEvents.heal`: ahora cuentan en la telemetría y dan la señal de curación.
- Sin probar en partida.

### Cambiado (V103 fase 1: elementos y mezclas del Chamán)
- **Elementos:** de 14 a **5 base** (Fuego, Agua, Viento, Rayo, Tierra), con casillas a nivel 1, 10 y 20. Cada 5 niveles se gana un
  cambio para sustituir uno por otro; antes la elección era permanente.
- **Mezcla al vuelo:** lanza con un elemento, cambia y vuelve a lanzar antes de 4 s: Proyectil, Estallido, Ráfaga y Lanza salen como
  la fusión de los dos. Diez fusiones nuevas sustituyen a las doce que solo se añadían al Estallido. El HUD muestra la carga.
- **Ventaja elemental** (+20 % / −15 %) por etiquetas de datos `element_*`.
- **Rueda de elementos** al mantener `G`; un toque sigue pasando al siguiente (ahora al soltar la tecla).
- **Nodos:** Cambio de marea alarga además la ventana 1 s por rango; Reacción en cadena y Fusión estable valen con cualquier fusión
  y la segunda gana 15 s de espera. «Tormenta» (Maestro) se llama «Furia elemental» y «Tempestad I–III» (Senda), «Marejada I–III».
- **Mundos anteriores:** los elementos retirados se convierten al cargar (Magma→Fuego, Hielo→Agua, Planta→Tierra, Vacío→Sombra; el resto
  y los repetidos quedan como elección libre). Luz y Sombra se conservan desde el nivel 40 y 50, pero aún no se pueden elegir.
- **Corregido:** con Afinidad a rango 3 el Fuego se convertía en Magma antes de comprobar las fusiones y perdía las suyas.
- Sin probar en partida.

### Retirado (sistema de runas, por decisión del autor)
- **Fuera del mod:** las 8 runas con sus recetas, texturas y modelos, el engarce en la Mesa del gremio, dos sonidos, 17 opciones
  `rune*` y el logro «Forjador de runas» (el logro del jefe pasa a colgar de la raíz). Quedan 22 logros.
- **Mundos anteriores** (`item/LegacyRunes`, reglas puras en `LegacyRuneRules`): los ids `rune_*` son alias de registro del
  Fragmento de alma, así que las runas guardadas en inventarios y cofres se convierten al cargar. Las armas engarzadas
  pierden los datos y los modificadores al pasar por el inventario y devuelven un fragmento por runa.
- **Sinergia Y3 (elementos ↔ runas) y `synergyBonusY3Damage`:** eliminadas. «Sinergista» pide ahora las cuatro restantes.
- **Cambiado, contrato «Forja en la Mesa del gremio»:** solo avanzaba con runas desde que V80 quitó las armaduras de rol. Ahora
  cuenta cualquier equipo no apilable fabricado en la Mesa, salvo el grimorio.
- **Balance:** las armas de rol pierden esos efectos sin compensación (`docs/BALANCE.md`). Sin probar en partida.

### Cambiado (MEC-2 adaptado a los elementos de V103)
- Hielo, Magma y Planta de la tabla pasan a ser las fusiones Hielo, Magma y Madera. Los retirados se sustituyen: Sonido por
  Tierra (Osario, Gran Osario y Guardián), Cristal por Imán (Coloso) y Vacío por Tierra (Errante).
- Una fusión usa su propia afinidad si la criatura la tiene; si no, la media de sus dos elementos.
- Contra estas ocho criaturas manda esta tabla y no se suma el ciclo de ventaja elemental. Con `elementAffinities` en `false` vuelve el ciclo.

### Añadido (OPT-3, presupuesto de partículas de los efectos, 2026-12-22)
- **Presupuesto común** para todas las partículas que dibujan los efectos de batalla del mod (los 20 roles, firmas, definitivas, piedras angulares,
  parada y golpe cargado): opción de cliente `fxParticleBudget` (2400 por segundo, margen de un segundo; 0 = sin límite). Por debajo de la mitad del
  margen cada efecto nuevo pone menos partículas, hasta un 25 %, en lugar de cortarse a medias; vacío, las que no caben se descartan. Los trozos de
  bloque cuestan 3. Se aplica en `FxClient.spawn`, `chunk` y `n`, así que cubre a todos los efectos sin tocarlos. Regla pura
  `logic/ParticleBudgetRules` (`ParticleBudgetRulesTest`); `/aptfx budget` muestra el gasto. No toca las partículas de vanilla ni las del servidor.
  **Sin medir en partida.**

### Añadido (MEC-1, el punto débil en el bestiario)
- La carta del **Custodio, el Escorificador, el Osario y el Errante** dice dónde está su punto débil: zona y lado, sin
  cifras («Punto débil: chimenea, por la espalda»). Es la primera línea de Consejos, en dorado, y se revela con ellos a las
  5 muertes; el consejo ocupa una línea menos. Desaparece con `mobPosture` en `false`. Textos en los 5 idiomas.
- Regla pura `MobPostureRules.byEntityId` y `weakPointKey` (`WeakPointBestiaryTest`). **Sin probar en partida.**

### Añadido (EST-1, posturas de combate para los 20 roles, 2026-12-22; cifras aprobadas por el autor)
- **15 posturas nuevas** (todos los roles salvo el Chamán, que espera a su rediseño V103), en seis plantillas: Hoja ligera, Guardia de hoja, Arma
  pesada, Foco arcano, Tirador y Apoyo. Los cuatro pilotos de V98 entran en la suya. También salen con el arma de Maestro del rol.
- **Mecánica** (opción `stanceMechanics`, activada): con el arma base o de Maestro del **rol principal** en la mano, ventaja y contrapartida en
  combate y un efecto fuera de combate. Hoja ligera +8 % velocidad de ataque / −2 armadura / +20 % velocidad agachado; Guardia de hoja +0,5 bloques de
  alcance / −5 % velocidad / +2 bloques de caída sin daño; Arma pesada +20 % resistencia al empuje y +1 armadura / −6 % velocidad / +10 % minado; Foco
  arcano +10 % energía / −2 armadura / +25 % energía; Tirador +5 % velocidad / −2 armadura / +10 % energía; Apoyo +10 % curación / −5 % daño cuerpo a
  cuerpo / +1 suerte. Cifras en `logic/StanceRules` (puro, `StanceRulesTest`); servidor en `ability/StanceMechanics`. Diseño en `docs/EST1_POSTURAS.md`.

### Añadido (GEN-2, el alba disuelve al Errante natural)
- Un **Errante Velado natural** se disuelve al amanecer si está bajo el cielo abierto, como dice su lore («vaga hasta que el
  alba la disuelve»). Lo hace con el mismo efecto de almas que al cerrarse la Niebla, sin botín ni experiencia, y con un
  pequeño desfase para que no desaparezcan todos a la vez. Bajo los árboles, en cuevas o en la Cripta sigue.
- No cambia a los Errantes de la Niebla ni a los del Gran Osario. Regla pura `FogErranteRules.dissolvesAtDawn`
  (`ErranteDawnRulesTest`). **Sin probar en partida.**

### Añadido (GEN-2, tabla única de apariciones de los mobs del mod)
- **Tabla única** `mob/SpawnTableRules` (`SpawnTableRulesTest`): las apariciones naturales, la Niebla, la Lluvia de brasas y la
  Cripta leen de ahí sus cifras. Con la escala al 100 % todo aparece exactamente igual que antes, y la prueba lo comprueba
  tirada a tirada.
- **Apariciones naturales nuevas, raras:** el Osario Quebrado en la Superficie de noche (peso 3, más raro que la bruja) y el
  Errante Velado en bosque oscuro, pantano y manglar (peso 4). No sueltan el botín de la Niebla, así que no se pueden
  granjear sus materiales. El Custodio sigue siendo solo el guardián del templo.
- **Reglas de aparición:** el Osario y el Errante aparecen en el suelo y a oscuras. El Escorificador natural ya no puede
  salir en el aire o sobre lava.
- **Opción `modSpawnScale`** (0–200, por defecto 100): escala los mobs del mod en todas esas fuentes, sin tocar guardianes
  ni invocaciones de jefes. Las apariciones naturales piden reiniciar. Diseño en `docs/GEN2_APARICIONES.md`.
  **Sin probar en partida.**

### Añadido (E2, Templo del Custodio solo en desierto y badlands)
- **E2 · El Templo del Custodio solo se genera en desierto y badlands.** Nueva regla pura `world/AridPlacementRules` (con `AridPlacementRulesTest`):
  en cada región de 32×32 chunks se sortean 16 candidatos (el 0 es el chunk designado de siempre, así que un mundo empezado no cambia donde ya había
  desierto; todos respetan el margen de 3 chunks del templo de 7×7) y gana el primero cuyo centro y esquinas de la huella son bioma árido. Sin ninguno,
  la región queda sin templo. Los biomas se reconocen por id de vanilla y por las etiquetas `c:is_desert`, `c:is_badlands` y `minecraft:is_badlands`,
  también en `DesertTempleFeature` (V89), así que los de otros mods cuentan en ambos sitios. En mundos de bioma único (superplano) se usa la regla antigua. Opción `custodianTempleAridOnly` (por defecto `true`;
  `false` = regla anterior). Solo afecta a chunks sin generar. **Sin probar en un mundo:** conviene `/aptitudes locate custodian_temple` en varias
  semillas. Plan en `docs/PLAN_ESTRUCTURAS.md`.

### Eliminado (MEM-1 fase 2, código y archivos sin usar)
- La opción `roleChangeCooldownMinutes` ya no sale en la pantalla de configuración: no la lee nadie desde que el cambio de rol
  se hace en la Hoguera. El campo sigue en `AptitudesConfig` para que los `aptitudes.json` existentes carguen igual.
- Cifras fijas de las runas de v32 (`RuneRules.attackSpeedBonus`, `leechAmount`, `leechCooldownTicks`, `flameSeconds`),
  sustituidas en v35 por las opciones `rune*`; cantidad de palancas y placas por anillo del puzle antiguo
  (`TempleRules.leverCount`, `plateCount`); `role/RoleMigrationRules` (mapa de ids de roles que nunca se aplicó). Todo con sus pruebas.
- Archivos: `tools/textures/gen_contract_board.py`, `tools/textures/paint_faceless_additions.py` y el Coloso antiguo
  `tools/models/blockbench/faceless_colossus.bbmodel` (el editable es `faceless_colossus_rebuild.bbmodel`).

### Añadido (MEC-2, debilidades y resistencias a los elementos)
- **Ocho criaturas** (Custodio, Escorificador, Osario, Errante, Gran Osario, Coloso, Guardián y Autómata) tienen dos
  elementos débiles (+25 % de daño, dentro del tope) y dos que resisten (−25 %). Ejemplos: el Rayo hiere más a los
  constructos y el Fuego menos al Escorificador. Tabla en `mob/ElementAffinityRules` (`ElementAffinityRulesTest`).
- Vale para el proyectil y el estallido de elementos (Elementalista, también desde sus firmas y definitivas), las fusiones (la media
  de sus dos elementos) y el efecto por elemento de los nodos del Elementalista.
- **Bestiario:** la carta muestra «Débil a» y «Resiste» con las estadísticas; el bloque pasa a 4 líneas.
- Opción `elementAffinities` (activada). El Veneno, retirado, no aparece en la tabla. Diseño en `docs/MEC2_AFINIDADES.md`.
  **Sin probar en partida.**

### Corregido (INT-3, `/aptitudes locate` sin generación síncrona, 2026-12-22)
- `locate custodian_temple` y `locate three_towers` consultan solo el índice de estructuras ya generadas. Antes la búsqueda generaba
  el chunk designado de cada región desde el hilo del servidor; cada chunk de estas estructuras (49 y 64 chunks de huella, con su
  validación del terreno) podía bloquear el tick mucho más que el presupuesto de 25 ms y congelar el servidor. `StructureSearch.start`
  rechaza ahora esos tipos. `tower`, `bonfire_shrine` y `camp` conservan la búsqueda activa. Corrección de Codex
  (`codex/locate-estructuras`, 128eb6f), revisada e integrada sin su encargo visual de la V91, que ya está superado.

### Añadido (MEC-1, postura y puntos débiles de los mobs del mod)
- **Postura** en el Osario Quebrado, el Errante Velado, el Custodio y el Escorificador: cada golpe le quita tanta postura
  como daño hace. Al vaciarse se queda aturdido 2 s y el jugador que la rompió tiene el golpe de gracia de la parada;
  después tiene 8 s de inmunidad. El Custodio y el Escorificador se tambalean y cortan su ataque; el Osario y el
  Errante se quedan quietos.
- **Un punto débil por mob** (doble de postura y +25 % de daño, dentro del tope): el núcleo del Custodio y del Osario,
  de frente; la chimenea del Escorificador, por detrás; la cabeza del Errante. Vale para golpes y flechas, y saltan chispas
  al acertar.
- Opción `mobPosture` (activada). Reglas puras en `mob/MobPostureRules` (`MobPostureRulesTest`, que compara las zonas
  con los modelos); `PostureRules.drain` con tiempos propios; `Parry.openPostureBreak`. Diseño en `docs/MEC1_POSTURA.md`.
  Los élites y campeones conservan su postura. **Sin probar en partida.**

### Añadido (IA-2, tácticas del Custodio y del Escorificador)
- **Rodear:** si ya hay 2 atacantes sobre el jugador, el resto le da vueltas a unos 4 bloques (cada uno hacia su lado,
  cambiando cada 4 s) en vez de quedarse plantado a un paso.
- **Flanquear:** el segundo atacante se coloca a un costado del primero (70°) en lugar de detrás de él.
- **Distancia preferida:** con el Sello listo, el Custodio se queda entre 4,5 y 7,5 bloques; si te acercas, retrocede
  mirándote.
- Opción `mobTactics` (activada); desactivada, vuelven al comportamiento de IA-1. Reglas puras en `mob/ai/TacticsRules`
  (`TacticsRulesTest`); `AttackTokenRules.holders`. Diseño en `docs/IA2_TACTICA.md`. Sin cambios de daño, vida ni esperas.
  **Sin probar en partida.**

### Añadido (INT-2, combate avanzado, fase D: respuesta de los mobs avisados, 2026-12-22; decisiones del autor)
- **Etiquetas en los ataques avisados de IA-1** (`TelegraphedMove.tags`, con `AttackTags`; sin etiquetas = `NORMAL`, regla de siempre). La parada
  consulta la etiqueta del golpe (`ParryRules.parryableStrike`): solo un ataque `PARRYABLE` se para. Custodio: barrido de placas `PARRYABLE`, pulso del
  núcleo `GROUND` (el escudo lo bloquea, pero no se para) y sello en el suelo `UNBLOCKABLE`. Escorificador: golpe aplastante `PARRYABLE` y `HEAVY`.
- **Imbloqueable:** un ataque `UNBLOCKABLE` atraviesa el escudo con el tipo de daño nuevo `aptitudes:unblockable_strike` (etiqueta
  `minecraft:bypasses_shield`, mensajes de muerte en los 12 idiomas). Hay que esquivarlo.
- **Avisos de color (D2):** durante el aviso, chispas doradas alrededor del mob si se puede parar y círculo rojo en el área si atraviesa el escudo.
- **Al ser parado**, el mob del marco corta el ataque (espera completa), se queda quieto lo que dure el aturdimiento y reproduce su clip `stagger`. El
  clip lo hace ChatGPT (`docs/PROMPT_CHATGPT_TAMBALEO.md`, validador `tools/models/check_stagger_clip.py`; el del Custodio va en su rediseño). Hasta
  entonces `*_STAGGER_READY = false` y no se dispara. Nueva prueba `mob/ai/StrikeTagsTest`; `ParryRulesTest` +3. **Sin probar en partida.**

### Cambiado (crónica del Eclipse con el comando, 2026-12-22)
- `/aptitudes eclipse start` anota ahora la crónica del Eclipse (`eclipse_witnessed_lore`) a quienes están en el Overworld, igual que el
  Astrolabio del Ocaso. No desbloquea «La llama consumió la reliquia», que sigue exigiendo el sacrificio del Damnorath. El calendario
  rotativo retirado no lo hace (D-13).

### Añadido (INT-2, combate avanzado, fase C: encadenamiento, 2026-12-22)
- **Parada → réplica → combo → golpe cargado** (opción `combatChains`, activada): el golpe de gracia cuenta como 2 golpes de combo (puede llevar al remate
  de combo); con 3 o más de combo el golpe cargado se carga en la mitad de tiempo; cada parada perfecta carga 10 del recurso del rol principal (los 20 roles).
- **Matiz de los cuatro roles con postura (V98):** Bersérker, el doble de Furia al parar; Lancero, su golpe cargado empuja; Monje, el golpe de gracia queda
  abierto un 50 % más; Mago, el golpe se le carga un 25 % antes. Aprobado por el autor («Valen así», preguntas C1 y C2): todas las cifras
  están en `logic/ChainRules` (puro, `ChainRulesTest`, 5 pruebas); el estilo sale del rol principal (`ability/ChainStyles`).
- Sin gestos ni efectos nuevos: usa los de las fases A y B. **Sin probar en partida.**

### Añadido (LOR-2, lore de las Tres Torres y los campamentos, 2026-12-16)
- **Tres entradas nuevas en las Crónicas del Grimorio** (ahora 21): «El Mariscal de las Tres Almenas» (al vencer al Coloso),
  «Los Vasallos sin Rostro» (al caer el primer Guardián Desmontado) y «Los Campamentos del Camino» (al vencer al campeón de un
  campamento). Cada una tiene su id de desbloqueo en `LoreRules` (`marshal_fallen_lore`, `vassal_fallen_lore`, `camp_champion_lore`).
- **Textos en doce idiomas** (`tools/lang/lore_catalog.py` y `lore_i18n_pt/fr/de.py`, generados con `gen_lore_lang.py`). Son borradores
  del redactor que el autor debe revisar; los metadatos están en `tools/lore/lore_entries.json`.
- **Coherencia:** el Mariscal es un eco atado a la armadura (D-07, D-38, D-39); no se presenta a la Conciencia controlando nada.

### Añadido (INT-2, combate avanzado, fase B: golpe cargado, 2026-12-22; decisiones del autor)
- **Golpe cargado sin tecla nueva.** Quieto (o agachado) `chargedStrikeTicks` (20) ticks con un arma cuerpo a cuerpo, una lanza o un arma de evolución
  cuerpo a cuerpo, el siguiente golpe con el ataque totalmente recargado hace +35 % de daño (`chargedStrikeBonus`, dentro del tope combinado), quita 15 de
  postura extra a élites y campeones y **rompe 5 s el escudo** de un jugador que bloquea (solo si el fuego amigo del grupo o el PvP del servidor permiten
  el daño). Moverse, soltar el arma o recibir daño descarga el golpe. Lo calcula todo el servidor (`ability/ChargedStrikes`, `logic/ChargeRules`, puro):
  no hay tecla ni paquete del cliente.
- **Señales:** destello ámbar en la mano y tintineo (solo para quien carga) al estar listo (`FxIds.CHARGE_READY`, 73); gesto PAL `charged_strike`
  (en `combat.json`), onda de polvo, chispas y sacudida al golpear (`FxIds.CHARGED_STRIKE`, 74, cliente `fx/ChargeClientFx`); sonidos `charge_ready` y
  `charged_strike` con subtítulos en los 10 idiomas; aviso «¡Golpe cargado!».
- Pruebas: `logic/ChargeRulesTest` (6) y `config/ChargedStrikeConfigValidationTest` (3). **Sin probar en partida.**

### Añadido (MOB-5, el Gran Osario según su fase)
- **Núcleos y brazos por fase:** en la fase I solo late el cristal del pecho; la II enciende el izquierdo y la III el derecho,
  los dos brazos que brotan de las masas y las **fisuras verdes**. Antes se veía todo desde el principio. Regla pura en
  `boss/GreatOssuaryVisualRules` (`GreatOssuaryVisualRulesTest`, que recalcula los 297/298/315 cubos de V85 contra el modelo).
- **Brillo:** los cristales usan por fin la máscara emisiva (`gran_osario_quebrado_glowmask.png`).
- **Clips que faltaban:** la fase III lanza `phase_three` (antes repetía `phase_two`); el jefe entra en escena con `spawn`
  (3 s quieto), se sacude con `hurt` sin cortar sus ataques y cae con `death` en vez de girar 90°.
- La fase se sincroniza al cliente con el `DataTracker`. `AnimatedBossEntity.phaseClip` permite a cada jefe elegir su clip de
  transición; los demás jefes no cambian. Diseño en `docs/MOB5_GRAN_OSARIO.md`. Sin cambios de balance. **Sin probar en partida.**

### Añadido (INT-2, parada tardía y parada en PvP, 2026-12-09; decisiones del autor)
- **Parada tardía:** un bloqueo hasta `parryLateTicks` (4) ticks después de la ventana perfecta no aturde ni quita postura, pero abre un golpe de
  gracia con la mitad del extra (×1,25 con el valor por defecto). Aviso «¡Parada tardía!», chispas plateadas más pequeñas y sonido más grave.
- **Parada en PvP** (`parryPvp`, activada): funciona contra jugadores cuando el daño entre ellos está permitido (el líder del grupo decide el fuego
  amigo con el interruptor que ya existía; fuera de grupo manda el PvP del servidor). Contra un jugador: aturdimiento de 1 s como mucho, sin
  Debilidad, su golpe cuerpo a cuerpo no llega mientras dure y el golpe de gracia funciona igual (dentro del tope combinado).
- `ParryRules`: `Timing` (PERFECT/LATE/NONE), `timing`, `stunTicks`, `lateFinisherMultiplier`, `Book.consumeTiming`; `canParry` recibe la
  opción de PvP. 7 pruebas nuevas en `ParryRulesTest` y 1 en `ParryConfigValidationTest`. **Sin probar en partida.**

### Añadido (INT-2, combate avanzado, fase A: parada legible, 2026-12-09)
- **Gestos de parada y golpe de gracia** (Player Animation Library, comunes a los 20 roles): `parry_deflect` (el escudo barre hacia fuera,
  impacto en el tick 2) y `parry_riposte` (estocada de remate, tick 1), en el nuevo `player_animations/combat.json` (generado con
  `tools/models/gen_player_animations.py`). Siguen la opción de cliente `playerAnimations`.
- **Efectos propios** `FxIds.PARRY` (71) y `FxIds.RIPOSTE` (72), dibujados por `client/fx/ParryClientFx`: abanico de chispas doradas hacia el
  atacante (rojizas y con brasas si es un élite o campeón que pierde postura), destello, sacudida corta para quien para; tajo diagonal y chispas
  en el golpe de gracia. Sustituyen a las partículas vanilla que mandaba el servidor. Siguen `impactFeedback` y `fxIntensity`.
- **Sonidos propios** `parry_perfect` y `parry_riposte` (síntesis original con `tools/audio/gen_sounds.py`), con subtítulos en los 10 idiomas.
- **Una criatura aturdida por una parada ya no golpea cuerpo a cuerpo** mientras dura el aturdimiento (antes solo la Debilidad le rebajaba el
  daño, pero el golpe y sus efectos llegaban). `ParryRules.Book.isStunned`, gancho en `RolePassives.allowIncomingDamage` vía
  `Parry.allowIncoming`. Sus proyectiles y explosiones sí llegan. 2 pruebas nuevas en `ParryRulesTest`.
- Fuera de esta fase: el clip GeckoLib `stagger` de los mobs del mod (se coordinará con el marco `mob/ai` de IA-1, fase D) y la parada tardía
  (`LATE`, pendiente de decisión). **Sin probar en partida.**

### Corregido (INT-2, parada, 2026-12-08)
- **Parada sin aturdimientos encadenados.** Tras aturdir a una criatura con una parada, esa criatura no puede volver a aturdirse hasta 3 s después de
  que acabe el aturdimiento (`ParryRules.STUN_IMMUNITY_TICKS` = 60, idea portada de la rama `claude/c7-combate-avanzado`). Antes, uno o varios jugadores
  podían dejarla inmóvil sin fin. Durante la inmunidad la parada sigue anulando el golpe y abriendo el golpe de gracia; solo se omite el aturdimiento.
  Se conserva la implementación de `main` (decisión del autor; análisis en `docs/INT2_COMBATE_AVANZADO.md`). 4 pruebas nuevas en `ParryRulesTest`.
  Sin opción nueva de configuración. **Sin probar en partida.**
- **Parada contra élites y campeones con postura** (decisión del autor). Ya no se aturden ni quedan excluidos: la parada les quita 25 de postura
  (`GuardRules.PARRY_POSTURE_DAMAGE`, el mismo daño que el parry contra los jefes) mediante `ElitePosture.drain`, ahora público; al romperse la postura
  se pausa su IA como siempre. Siguen abriendo golpe de gracia. Los campeones pasan de excluidos a parables. `ParryRules.canParry` ya no recibe el
  campeón y `ParryRules.response` decide aturdir o quitar postura.
- **El golpe de gracia entra en el tope combinado** (decisión del autor). Antes multiplicaba el daño fuera de `maxDamageMultiplier`; ahora es un factor
  más del multiplicador combinado de `RolePassives.modifyOutgoingDamage` (`Parry.finisherMultiplier`). Puede bajar remates que ya estaban cerca del tope.

### Corregido (textos desactualizados del grimorio y del Chamán)
- **Chamán:** la descripción decía «hasta 3 de 9 elementos»; la pantalla de roles ofrece los **14** (v14). Corregido en los
  11 idiomas. La tabla de elementos del `README.md` añade Luz, Vacío, Veneno, Cristal y Sonido, leídos de
  `ability/ElementEffects`, y la evolución del Fuego a Magma.
- **Grimorio, página de eventos:** describía el calendario rotativo (cada 10 días desde el día 10, campana de aviso), retirado
  en T5. Ahora explica cómo se empieza cada evento (Damnorath o Astrolabio en la Hoguera, contrato «Convocar la Niebla de
  almas», encender un portal al Nether) con sus esperas por defecto, y las horas cuentan desde el inicio del evento.
- **Grimorio, página de contratos:** listaba 8 tipos de los 13 que hay; se añaden Caza en el Nether, Criaturas nuevas,
  Expedición, Convocar la Niebla de almas y Campamento.
- Las traducciones pt/fr/de también se cambiaron en `tools/lang/ui_catalog.py` y `tools/lang/guide_catalog.py`.

### Corregido (texto del Cráneo del Gran Osario)
- La descripción decía «Aún no tiene ningún uso», pero desde V69 es ingrediente de la **Llave del Velo**. Ahora lo dice en los
  11 idiomas; las traducciones pt/fr/de también se cambiaron en `tools/lang/ui_catalog.py`.

### Corregido (MOB-3, Escorificador de Hierro)
- **Caja de colisión de 1,4 × 2,7 bloques** (antes 1,0 × 1,8). El pecho, el horno y la cabeza quedaban fuera y no recibían golpes
  ni flechas. El tamaño visual (3,25 bloques con la chimenea) no cambia. Medidas en `mob/EscorificadorRules`.
- **Sincronía de los golpes avisados:** el controlador de acciones de GeckoLib tenía 2 ticks de transición que retrasaban el clip
  respecto al daño del servidor. Ahora es 0 en el Escorificador y en el Custodio (`TelegraphedMob.ACTION_TRANSITION_TICKS`).
- Prueba `mob/EscorificadorResourcesTest` (caja frente al modelo y tick de impacto de `slam` frente a la animación). Diseño en
  `docs/MOB3_ESCORIFICADOR.md`. En el Nether aparecerá algo menos en cuevas bajas (necesita 3 bloques de hueco). Probado en partida por el autor (2026-12-19).

### Añadido (MOB-1, combate propio del Custodio de las Cuatro Llaves)
- **Tres ataques avisados** sobre el marco de IA-1, con cifras en `mob/CustodioRules` (puro, `CustodioRulesTest`):
  *Barrido de placas* (cono de 70° y 3,5 bloques, de cerca), *Pulso del núcleo* (anillo de 2 a 5 bloques; pegarse a él lo
  esquiva) y *Sello en el suelo* (círculo de 2 bloques bajo el objetivo con 1 s de aviso, a distancia). Avisos con partículas
  y sonidos vanilla. Diseño en `docs/MOB1_CUSTODIO.md`.
- **Dos animaciones nuevas** del Custodio (`core_pulse`, `ground_seal`) generadas con `tools/models/gen_mob_models.py`.
- **Marco IA-1:** forma `MARK` (círculo fijado bajo el objetivo) y aviso continuo `telegraphHold`.
- **Opción `custodioHealthBonus`** (0–200 %, por defecto 0): vida extra al aparecer. Textos en los cinco idiomas.
- **Balance:** daño base sin cambios; el Custodio gana un ataque a distancia. Probado en partida por el autor (2026-12-19).

### Cambiado (crónica del Eclipse con el Astrolabio, 2026-12-09)
- **La crónica del Eclipse** (`event.eclipse_chronicle`, EVENT-003) se anota ahora con las dos convocatorias: Damnorath y Astrolabio del Ocaso.
  La entrada del sacrificio («La llama consumió la reliquia») sigue exigiendo el Damnorath. La crónica tiene fuente propia,
  `LoreRules.LORE_ECLIPSE_WITNESSED` (`eclipse_witnessed_lore`); `unlocksOnEclipseStart` la concede en ambos casos. El comando y el
  calendario siguen sin desbloquear nada al empezar.
- **Migración al entrar** (`LoreRules.migrateOnJoin`, gancho en `LoreManager`): quien ya tenía la crónica por el sacrificio recibe el id nuevo
  y no la pierde. Prueba `guide/EclipseChronicleRulesTest`; `LoreRulesTest` y `LoreFlowTest` ajustadas al nuevo comportamiento.

### Cambiado (V93, campamentos)
- Los cuatro campamentos tienen perímetros abiertos y plantas distintas: plaza radial,
  fortín con vigía, camino entre carros y terraza escalonada con pabellón.
- Cada tipo de campamento incorpora un puesto propio, desde el secadero de los cazadores
  hasta la excavación con fósil de los buscadores.
- Los caminos mezclan materiales locales y dejan parches de terreno natural. Las tiendas
  ganan altura, remiendos de lona, umbrales de losa y bases de piedra para los postes.
- Los faroles marcan accesos, giros y puestos. Los bancos y los suministros se agrupan
  según la actividad de cada escena.
- La alarma avisa al grupo con una campana y alcanza a miembros que se cargan después.
  El centinela del círculo vigila desde un punto con visión al acceso sur.
- El exportador genera los 28 esquemas y láminas para revisar las plantas, las escenas y la luz.
  Cada variante incluye un plano por altura, cuatro fachadas y un corte por el capitán.
  El laboratorio de Minecraft guarda las capturas de día y de noche y las mediciones
  de colocación en llano y pendiente.
- La terraza tiene dos bancales, subidas laterales, un patio con fogata y un mirador
  abierto con cubierta de lona y faroles colgados.
- El cofre oculto se integra en el puesto de cada campamento. Cada temática tiene una
  cubierta que sirve de pista para encontrar el alijo.
- Los siete puestos ganan una escena secundaria de trabajo, descanso o deterioro,
  como una cocina apagada entre la mercancía y una mesa de clasificación junto a la cata.

### Corregido (V93, campamentos)
- Los enemigos de campamentos nuevos reciben su grupo, oficio y equipo antes de que Minecraft
  guarde sus datos en el chunk. Así se conserva la información que usan la alarma y los
  contratos de limpieza al cargar la zona.
- Las nuevas colocaciones conservan los troncos en los márgenes libres. Si un árbol
  ocupa un paso o un edificio, se descarta el sitio antes de colocar el campamento.

### Añadido (IA-1, marco común de ataques avisados para mobs normales)
- **Ataques avisados para Custodio y Escorificador** (`mob/ai`). Sustituyen a `MeleeAttackGoal`: el mob se para, avisa con el clip de GeckoLib
  (`triggerAnim`, decisión del autor), partículas y sonido, y solo hace daño en la ventana de impacto, una vez por objetivo, con un área propia
  (cono del Custodio, círculo frontal del Escorificador) que respeta paredes y `AbilityState.shouldBlockTarget` y no golpea a otros mobs.
- **Turnos de grupo** (`AttackTokenRules`): como mucho dos atacantes a la vez por jugador entre todos los mobs del marco; fichas con caducidad, limpiadas con `SessionCleanup` (OPT-1).
- Reglas puras `TelegraphedMove`, `MoveSelectorRules`, `TelegraphedGeometry`, `AttackClock` y `MobMoves`, con cuatro clases de pruebas JUnit,
  incluida la del contrato con los `.animation.json`. Diseño en `docs/IA_MOBS_DISENO.md`. El Osario no cambia.
- **Corregido:** el Custodio no reproducía ninguna animación (pedía `idle` y su JSON tiene `animation.custodio_cuatro_llaves.idle`).
- **Balance:** daño por golpe sin cambios (×1,0); el daño por segundo teórico baja ~50 % (Escorificador) y ~60 % (Custodio) porque ahora avisan y se
  recuperan. Probado en partida por el autor (2026-12-19).

### Corregido (OPT-1, limpieza de memoria del servidor, 2026-12-08)
- **Registro común `util/SessionCleanup`** (puro, `SessionCleanupTest`) y su enlace `SessionCleanupHooks` (desconexión, descarga y muerte de criaturas,
  poda cada minuto y parada del servidor). Un gancho que falla no impide los demás y se registra en el log. Auditoría y diseño en `docs/AUDITORIA_MEMORIA.md`.
- **Fugas de severidad alta corregidas** (A1–A4): las marcas por víctima del Asesino (`Signatures.DEATH_MARKS`) y del Cazador (`NewRoles.MARKS`) se olvidan
  cuando la criatura muere o se descarga; las tareas diferidas de habilidades (`AbilityState.SCHEDULED`) se vacían al parar el servidor (antes, en un mundo
  de un jugador, se ejecutaban en el siguiente mundo); las esperas en memoria del Amuleto del fénix, Segunda oportunidad, Renacer del bosque y la piedra
  angular por combo se vacían al parar y se podan al cumplirse. Siguen sin borrarse al desconectar (reconectar no reinicia la espera). Antes, al cambiar de
  mundo en la misma partida, podían quedar bloqueadas horas porque el tick del servidor vuelve a 0.
- **Severidad media (M1–M4, M6):** la retroalimentación de impactos se olvida al desconectar; la telemetría de combate se vacía al parar el servidor
  (sin tope); el índice de estructuras hace un último volcado al parar y vacía su cola; la espera de la provocación se poda al cumplirse; la inmunidad
  del Herbolista se olvida también al desconectarse el aliado. La baliza de retorno (M5) no cambia, por decisión del autor.
- **Severidad baja:** criaturas apaciguadas, golpes de artilugio del Ingeniero, sangrados del Bersérker y entidades pendientes de retirar se vacían al
  parar el servidor (`SessionCleanup.sessionMap`, nuevo).
- Sin cambios de balance. Única diferencia observable: una marca de 10–15 s se pierde si su criatura se descarga (o el jugador marcado se desconecta) antes de
  caducar. **Sin probar en partida.**

### Corregido y cambiado (decisiones de lore LOR-1, 2026-12-08)
- **Crónicas del Eclipse:** la entrada del sacrificio («La llama consumió la reliquia») solo se desbloquea al sacrificar un Damnorath en la
  Hoguera. Antes se desbloqueaba al empezar cualquier Eclipse (Astrolabio del Ocaso, `/aptitudes eclipse start` o calendario). Regla pura
  `LoreRules.unlocksOnEclipseStart`, con prueba; `EclipseManager.startBySummon` recibe si hubo sacrificio (D-13).
- **Bestiario:** el consejo y el lore del Custodio ya no nombran el «sello» retirado en V87 (D-10); el lore del Coloso Sin Rostro lo presenta
  como la armadura del Mariscal movida por un Eco (D-07). Cinco idiomas.
- **Decisiones de lore cerradas** en `docs/lore/DECISIONES_PENDIENTES.md`: D-07, D-08, D-09, D-10, D-11, D-13, D-15, D-16, D-23, D-24, D-27,
  D-29 y D-30.

### Cambiado (limpieza y escalado de atributos, 2026-12-08)
- **`attributeScaling` vuelve a `LINEAR` por defecto** (decisión del autor). El commit `8f12150` lo había dejado en `SOFTCAP` sin querer, aunque
  la documentación siempre decía LINEAR. Migración de configuración **revisión 85**: un `SOFTCAP` guardado antes de esa revisión pasa a `LINEAR`
  (`ConfigMigration.attributeScaling`, con prueba). SOFTCAP y SATURATION siguen disponibles.
- **Código sin uso borrado** (auditoría `docs/AUDITORIA_CODIGO_SIN_USAR.md` §1.1): `NodeIconRenderer.drawRoleLarge/drawManaOrb/drawKeystone`,
  `TowersLayout.sealedCells`, `RoleTree.deeperNodes`, `BossArenas.raiseRuins` y `StructureSearch.running`.
- **Texturas `_hd` de las 20 armas Maestro borradas**: desde v81 esas armas van como lámina plana y nadie cargaba las `*_weapon_master_hd.png`.
  `gen_items.py` solo escribe `<arma>_hd.png` si existe un `<arma>_3d.json` hecho en Blockbench y borra la textura sobrante en otro caso.

### Añadido (V92–V99, efectos de batalla de los 20 roles e identidad de roles; rama integrada y renumerada)
- **Renumeración.** Estas entradas venían de una rama paralela que usaba V83–V98; al integrarla se renumeran como V92–V99
  (equivalencias en `docs/RELEVO_ROLES.md`). Nada de V92–V99 se ha probado en partida salvo el Bersérker (V77–V78).
- **V99 (1.ª entrega) — Identidad mecánica de los cinco pilotos: inventario y visibilidad.** Auditoría de los recursos de Bersérker, Elementalista,
  Cambiaformas, Paladín e Ingeniero (`docs/V99_IDENTIDAD_MECANICA.md`). Los recursos de sus nodos que no se veían en ningún sitio se muestran ahora
  junto a la mecánica del rol, mientras valen algo: cicatrices (Bersérker), Armonía elemental (Elementalista), Presa fácil y Tercer cambio
  (Cambiaformas), Ira justa (Paladín) y minas de proximidad (Ingeniero). Solo visibilidad: `ExtraKits.hud` + `RoleMechanics.sync`, mismo paquete y mismo
  dibujo del HUD, sin textos nuevos. Sin cambios de balance ni mecánicas nuevas. **Sin probar en partida.**
- **V98 — Posturas de combate (piloto).** Bersérker, Lancero, Monje y Mago adoptan una postura en bucle mientras sostienen su arma y hay combate (golpean,
  reciben daño o hay un hostil a menos de 10 bloques); se mantiene 3 s tras el último motivo para no parpadear. Nunca se muestra corriendo, nadando,
  planeando, montado, durmiendo, trepando, usando un objeto ni muerto: ahí manda la locomoción vanilla. Capa propia de Player Animation Library de
  prioridad 1100 (por debajo de los gestos de habilidad, 1500) que solo mueve brazos, torso, cabeza y cuerpo (las piernas siguen siendo vanilla). Se ve en
  tercera persona y en los demás jugadores; en primera persona no cambia nada. Se basa en el arma, no en el rol, así que no sincroniza datos nuevos. Opción de
  cliente `combatStances` (activada). `logic/StanceRules` (puro, `StanceRulesTest`), `client/fx/StanceClient` y `stance.json` (generado). Sin cambios de
  balance. **Sin probar en partida**: las poses son de primera intención y hay que verlas.
- **V97 (5.ª tanda) — Activas de los nodos extra (N1–N10).** Las 100 activas nuevas (N3, N4, N6, N8 y N10 de los 20 roles) usan ya el guion de
  batalla: cada una se asigna a una de las diez formas de V97·4 (rayo, cono, zona, vórtice, aura, escudo, curación, embestida, nova,
  invocación) en `role/ExtraFxShapes` (puro, con `ExtraFxShapesTest`), con su gesto, su sonido y su capa de partículas con el color del rol;
  N8 y N10 (Ascenso) suben la intensidad. Se engancha en `CastFx.onCast`. Las pasivas (100) no tienen guion propio. Sin cambios de balance y
  sin nuevos recursos (se reutilizan gestos y sonidos). La forma de cada nodo se eligió por su nombre: **conviene revisarla en partida**.
- **V97 (4.ª tanda) — Activas de Maestro y Definitivo.** Las 80 activas de las filas de evolución comparten diez plantillas (Nova, Rayo, Cono,
  Embestida, Zona, Vórtice, Aura, Curación, Escudo e Invocación) y ahora cada plantilla tiene su guion: gesto de cuerpo breve
  (`evolved_cast`), sonido propio (`evolved_<plantilla>`, 10 nuevos), capa de partículas con el color del rol y cámara; el Definitivo multiplica
  la cantidad y el movimiento de cámara. Un evento por lanzamiento (`FxIds.EVOLVED`, 70) desde `EvolvedAbilities`, dibujado por
  `client/fx/EvolvedClientFx`. El área real sigue dibujándola el servidor y los sonidos de vanilla quedan más bajos como cuerpo del golpe. Sin
  cambios de balance. **Sin probar en partida.** Quedan los 10 nodos extra de cada rol.
- **V97 (3.ª tanda) — Firmas y definitivas de los otros 15 roles.** `GrandFx` cubre ya los 20 roles: cada uno tiene motivo de partículas
  propio (humo para Asesino y Brujo, notas para el Bardo, hojas para Herbolista y Druida, llama de almas para el Nigromante, etc.) y un
  sonido propio (`grand_<rol>`, 15 nuevos, sintetizados con un timbre por rol: campana, soplo, golpe, filo, bordón, madera, monedas,
  gong, disparo, halcón, laúd, cuerno). Mismos gestos de cuerpo y cámara que los pilotos. Sin cambios de balance. **Sin probar en partida**
  (sonidos solo medidos, no oídos).
- **V97 (2.ª tanda) — Piedras angulares.** Las diez plantillas del escalón S7 (Matanza, Baluarte, Sobrecarga, Detonación, Contagio, Legión,
  Espectro, Fortuna, Tempestad y Santuario) tienen guion visual propio con el color del rol, un evento por disparo (`FxIds.KEYSTONE`, 69) desde
  `Keystones` y dibujo en `client/fx/KeystoneClientFx`. Cada guion es breve y barato porque se dispara a menudo; solo Baluarte y Detonación mueven la
  cámara de quien los dispara. Los sonidos por plantilla ya existían. Legión no tiene disparo (es pasiva). Sin cambios de balance. **Sin probar en partida.**
- **V97 (1.ª tanda) — Firmas y definitivas de los cinco roles piloto.** Bersérker, Elementalista, Cambiaformas, Paladín e Ingeniero tienen guion
  propio para la firma (Z) y la definitiva (R): gesto de cuerpo nuevo (`grand_signature`, `grand_ultimate`), carga de energía, anillos de choque,
  motivo de partículas por rol, pilar en la definitiva, cámara/FOV/viñeteado y sonido propio (`grand_*` más un retumbo común). Un único evento
  (`FxIds.GRAND_SIGNATURE`/`GRAND_ULTIMATE`) desde `ability/GrandFx`, enganchado en `CastFx.onCast`; dibuja `client/fx/GrandClientFx`. Las partículas del
  mundo que ya hacían las firmas y definitivas se conservan. Sin cambios de balance. **Sin probar en partida** (sonidos solo medidos, no oídos).
  Quedan: piedras angulares, los otros 15 roles, evoluciones y nodos extra; la Baliza del Ingeniero aún no distingue colocar/teletransportar.
- **V96 — Feedback compartido de combate.** Un lenguaje común de señales, igual para los 20 roles, en `ability/ImpactFeedback`: golpe de
  habilidad (chispas del color del rol), **golpe pesado** (≥ 20 % de la vida de la víctima o ≥ 8 de daño: ráfaga, anillo y golpe grave),
  **crítico** vanilla (destello y estrella con acento agudo), **bloqueo con escudo** (chispas metálicas y choque), **curación efectiva**
  (ascenso de luz verde y nota cálida) y **recurso insuficiente** (golpecito discreto solo para quien lo intenta). Los golpes vanilla
  normales y el daño de invocaciones no dan señal, para no saturar. La curación pasa por `CombatEvents.heal`, que distingue **curación
  efectiva** de **sobrecuración** y las suma a la telemetría (`curación X (Y % sobra)` en `/aptitudes telemetry`); la usan Bálsamo, Lluvia
  sanadora, Consagración y Sifón de almas. Opción de cliente `impactFeedback` (activada) para apagarlo; se escala con `fxIntensity`.
  Cinco sonidos sintetizados con subtítulos en los 11 idiomas. **Sin ver en partida.**
- **V95 — Presupuesto de invocaciones y daño autónomo atribuido.** Cada jugador tiene un presupuesto de puntos de invocación (opción
  `summonBudget`, 16 por defecto, 0 = sin límite): esbirro y esqueleto 2, diablillo 1, lobo 3, golem y torreta 4. La suma de las activas
  de **cualquier rol** no puede pasar del presupuesto: al lanzar una nueva se retiran las más antiguas hasta que quepa, y la nueva
  nunca se rechaza. Esto limita los ejércitos que sumaban varios roles (Nigromante + Druida + Ingeniero…) sin tocar el tope propio de
  cada rol (`Minions.MAX_MINIONS`). Política nueva: las invocaciones se retiran al morir su dueño y, al cambiar de dimensión, las que
  quedaron en la anterior. La telemetría de V94 atribuye ahora al dueño el **daño autónomo** de invocaciones y mascotas domesticadas
  (columna «autónomo» de `/aptitudes telemetry`). **Cambio de balance:** el presupuesto solo recorta las combinaciones que superan 16
  puntos; ajustable o desactivable en la configuración.
- **V94 — Bus de eventos de combate y telemetría (primera entrega).** Un único punto del servidor (`ability/CombatEvents`) detecta los
  lanzamientos aceptados, el daño que causan los jugadores y sus bajas, y los reparte a oyentes. Cada activa se ejecuta en un «alcance»
  que sobrevive a las tareas diferidas (`AbilityState.schedule`), de modo que el daño se atribuye a la habilidad que lo causó; el daño que
  provocan los oyentes llega marcado como **derivado** y con su profundidad (tope `MAX_DEPTH` = 3) para cortar cadenas de pasivas.
  `CombatTelemetry` acumula en memoria el daño por origen (habilidad, derivado, vanilla), el gasto de energía, las bajas y el tiempo medio
  hasta derrotar, por jugador, escenario y rol principal; los jugadores sin rol forman el grupo `VANILLA`, la **línea base** del combate
  normal. Comando `/aptitudes telemetry` (`me` para todos; `roles`, `label <escenario>` y `reset` para operadores, con MSPT). No cambia
  ningún valor de juego. Pendiente: curación efectiva, esmeraldas consumidas y migrar los `*Kit` al bus.
- **V93 — Efectos de batalla, fase 10 (Elementalista).** El Proyectil, el Estallido, la Ráfaga y el Aura elementales dibujan ahora con un
  estilo propio por cada uno de los 14 elementos (llamas y lava, copos y esquirlas de hielo, rayos en zigzag con cadena, escombros de
  tierra, espirales de viento, burbujas, hojas, sombras, vacío, destellos de luz, baba, cristales de amatista y notas). Dos animaciones del
  cuerpo (`elementalist.json`) y ocho sonidos sintetizados por familia de elemento con subtítulos en los 11 idiomas. El Proyectil elemental
  ya no dibuja nada si no hay objetivo. La Firma y la Definitiva del Elementalista reutilizan el mismo Estallido. Con esto quedan
  cubiertos los 20 roles. **Sin ver en partida.**
- **V93 — Efectos de batalla, fase 9 (Cazador, Bardo, Brujo abisal y Domador).** Cazador: Marca (sello que se cierra), Trampa de oso
  (dientes que saltan al cerrarse), Lluvia de flechas y Golpe de halcón (picado con plumas). Bardo: Canción de valor, Balada de escudo y
  Réquiem (espirales de notas de color distinto) y Disonancia (onda de notas rotas que sacude la cámara). Brujo abisal: Maldición de
  agonía (hilo carmesí que late), Rayo abismal, Diablillos (anillo de azufre) y Perdición (sello de almas y sentencia). Domador: Azuzar,
  Vínculo vital y Rugido del alfa (anillos de color, aureola en cada mascota) y Estampida (arrasa en línea con polvo y pezuñas). Doce
  animaciones del cuerpo (`hunter.json`, `bard.json`, `warlock.json`, `tamer.json`), once sonidos sintetizados con subtítulos en los 11
  idiomas. Con esto quedan cubiertos todos los roles salvo el Elementalista. **Sin ver en partida.**
- **V93 — Efectos de batalla, fase 8 (Mago pistolero, Invocador de armas y Cambiaformas).** Mago pistolero: Disparo arcano, Disparo en
  abanico, Rebote (rayo dorado de objetivo en objetivo) y Ojo de halcón (mira que se cierra sobre cada marca y disparos certeros).
  Invocador de armas: Andanada y Lluvia de espadas (espadas espectrales con estela y esquirlas), Espadón espectral (arco enorme de luz) y
  Prisión de espadas (filos que se cierran sobre el objetivo). Cambiaformas: Abalanzarse (estela violeta y tres zarpazos) y Aullido de
  la bestia (tres anillos sónicos). Seis animaciones del cuerpo (`gunslinger.json`, `weaponsummoner.json`, `shapeshifter.json`), seis
  sonidos sintetizados con subtítulos en los 11 idiomas. El Disparo arcano, el Espadón y la Prisión ya no dibujan nada si fallan.
  El Elementalista no se toca: sus efectos dependen del elemento activo y ya los dibuja `ElementEffects`. **Sin ver en partida.**
- **V93 — Efectos de batalla, fase 7 (Nigromante, Druida, Mercader táctico y Monje).** Nigromante: Lanza de hueso (línea de polvo óseo
  con astillas) y Sifón de almas (pulso que respira e hilos de alma de cada enemigo hacia el nigromante). Druida: Manada (ola de hojas y
  anillo de luz bajo cada lobo al aparecer) y Tormenta de espinas (zarzas en espiral). Mercader táctico: Lanzamiento de moneda (estela
  dorada y monedas que saltan) y Guardia dorada (domo de motas y monedas que giran). Monje: Patada voladora (estela de ki y onda de choque)
  y Cien puños (un destello y un anillo de choque por golpe, el último más fuerte). Ocho animaciones del cuerpo en primera persona
  (`necromancer.json`, `druid.json`, `merchant.json`, `monk.json`), ocho sonidos sintetizados con subtítulos en los 11 idiomas. La Lanza de
  hueso, el Sifón, la Tormenta de espinas y la Moneda ya no dibujan nada si fallan. **Sin ver en partida.**
- **V93 — Efectos de batalla, fase 6 (Lancero, Espadachín y Paladín).** Lancero: Salto del dragón (ráfaga de aire, estela de aliento
  de dragón y aterrizaje con escombros físicos y onda violeta) y Estocada perforante (línea recta de viento y chispas). Espadachín:
  Iaido (estela de acero con tajos) y Mil cortes (un tajo diagonal con chispas y tono distinto por golpe). Paladín: Consagración
  (círculo dorado que se abre, pilares de luz y un pulso por segundo) y Martillo de la justicia (rayo dorado, columna de luz y anillo).
  Siete animaciones del cuerpo en primera persona (`lancer.json`, `swordsman.json`, `paladin.json`), siete sonidos sintetizados con
  subtítulos en los 11 idiomas. El Martillo de la justicia y la Estocada ya no dibujan nada si fallan. Embestida del Lancero no cambia.
  **Sin ver en partida.**
- **V92 — Efectos de batalla, fase 5 (Ingeniero).** El Garfio dispara un cable de chispas que se tensa y se clava con un estallido de
  metal (con tirón de cámara para quien lo lanza), y la Granada de pulso describe un arco, parpadea cada vez más rápido y estalla en un
  anillo eléctrico con esquirlas de hierro justo cuando el servidor aplica el daño. Dos animaciones del cuerpo en primera persona
  (`engineer.json`), tres sonidos sintetizados con subtítulos en los 11 idiomas. Propulsores y Torreta conservan su efecto genérico.
  **Sin ver en partida.**
- **V92 — Efectos de batalla, fase 4 (Herbolista).** Bálsamo, Lluvia sanadora y Nube de esporas tienen coreografía propia: ondas de hojas y
  remolinos de curación sobre cada aliado, una nube con gotas y un círculo luminoso mientras llueve, y una vaina que describe un arco y
  estalla en una niebla verde y violeta. Tres animaciones del cuerpo en primera persona (`herbalist.json`), tres sonidos sintetizados con
  subtítulos en los 11 idiomas y los efectos sincronizados con el golpe de cada animación. Espinas venenosas conserva su efecto genérico.
  **Sin ver en partida.**
- **V92 — Efectos de batalla, fase 3 (Asesino).** Desaparecer, Paso de sombra, Abanico de cuchillas y Shuriken tienen coreografía propia:
  bomba de humo con jirones que suben mientras dura la invisibilidad y túnel oscuro en la cámara, estela de posimágenes y estocada al
  reaparecer, abanico de tajos con esquirlas de hierro que caen, y cuchillas y shuriken que giran con su estela y se clavan. Cuatro
  animaciones del cuerpo en primera persona (`assassin.json`), cinco sonidos sintetizados con subtítulos en los 11 idiomas y los efectos
  sincronizados con el golpe de cada animación. Desaparecer, Paso de sombra, Abanico y Shuriken ya no dibujan nada si fallan (antes la
  línea y el sonido salían aunque no hubiera objetivo). **Sin ver en partida.**
- **V92 — Efectos de batalla, fase 2 (Mago).** Proyectil arcano, Salto arcano, Distorsión temporal y Misiles arcanos tienen coreografía propia:
  carga en la mano y rayo helicoidal con fragmentos de amatista que caen, estela y estallido en el salto, relojes que giran y motas congeladas
  al frenar el tiempo, y misiles con arco. Cinco animaciones del cuerpo en primera persona (`mage.json`), seis sonidos sintetizados con
  subtítulos y los efectos sincronizados con el golpe de cada animación. El proyectil arcano ya no dibuja nada si no hay objetivo.
  **Sin ver en partida.**

### Cambiado (V91, pulido de fachadas y torres)
- Las alas tienen aleros salientes y repisas; las torres refuerzan su base, muestran contrafuertes
  altos, aspilleras y estandartes. El estudio y los dormitorios reciben revestimientos y muebles
  propios, y los caminos mezclan parches irregulares de tierra y piedra. El muro usa un degradado
  vertical dentro de la paleta de cada anillo. La sala del Coloso y las rutas conservan sus cotas.
- La lista fija de alas deja de crearse en cada consulta de celda. La vista previa exporta las
  cuatro elevaciones de fachada además de plantas e isométrica. Sin prueba en partida todavía.

### Cambiado (V91, Fases 1 a 3)
- Las Tres Torres reciben contrafuertes, cubiertas inclinadas, atalayas, ventanas, cornisas,
  barbacana y brechas con escombros, además de mobiliario y cofres ocultos señalados en las salas.
  La entrada del Mariscal queda libre; el controlador habilita al Coloso al caer los dos Guardianes.
  La reja antigua se conserva para estructuras ya generadas y para el templo.
- Paleta pura por anillo y bioma, compartida por generación y vista previa. El exportador Gradle
  genera un `.schem` y plantas/isométrica para revisión visual. No se ha probado V91 en partida;
  el autor enviará capturas antes de aprobar el aspecto.
- Fase 3: arcada rota y figuras sin rostro con bloques vanilla en el patio. El generador evita
  escribir las celdas de despeje que ya contienen aire; la mejora de TPS queda pendiente de medir.

### Cambiado (V90)
- Torre menor de 21×21 con patio amurallado roto, dos contornos (cuadrado y redondo), tres grados de ruina, sótano,
  cinco pisos y Centinela en la azotea. Conserva los generadores de los pisos 2 y 3, los botines `tower_*` y la
  tirada de 1/240 chunks. Los élites visibles y la paleta siguen el anillo de Amenaza y el bioma.
- Campamentos de hasta 29×29 con cuatro formas y siete temáticas. Cada capitán conserva `CAMP_CHAMPION`; centinelas,
  patrullas, durmientes y guardias participan en una alarma local. Los cuatro tipos nuevos tienen botín modesto y
  cada temática tiene un contrato propio. La tirada sigue siendo 1/200 chunks. Véase
  `docs/V90_REDISENO_TORRE_CAMPAMENTOS.md`.

### Cambiado (V89)
- El Templo del Custodio nuevo es una ruina subterránea desértica de 112×112, con cisterna central, tres niveles, cripta opcional, recorrido en espiral y salida posterior al jefe. Solo intenta generarse en desierto y badlands, sin solaparse con candidatos de pirámide vanilla. Conserva Autómata, prueba, Custodio, Relicario, cámaras, llaves y cripta. Plano y comprobaciones manuales en `docs/V89_REDISENO_TEMPLO.md`.

### Cambiado (V88)
- **Las Tres Torres Señoriales son ahora una fortaleza gótica en ruinas de 128×128 bloques.** Un plano puro por columna
  (`FortressLayout`) construye 64 chunks desde el origen de cada región. Conserva los dos Guardianes, el Coloso, el logro y la
  Plantilla de ascensión; añade barbacana, anillo de murallas rotas, monasterio con campeón opcional, estudio, dormitorios,
  ala de alquimia y encantamientos, cofres de suministros ocultos y cámara del tesoro tras el Coloso. El controlador conserva
  el estado de los diseños antiguos y funciona con jugadores lejos de su chunk. Plano y pruebas manuales pendientes en
  `docs/V88_REDISENO_ESTRUCTURAS.md`.

### Eliminado (V87)
- **Piedra sellada, Sello del templo y Llave del templo se retiran del mod** (decisión del autor). La Piedra sellada pasa a ser la **Reja de la
  Vigilia** (`vigil_gate`, interina; el rediseño de la torre y del templo lo encarga `docs/PROMPT_CODEX_REDISENO_ESTRUCTURAS.md`). El Sello es ahora un
  **controlador oculto** (`temple_controller`, sin interacción ni objeto; `TempleControllerBlockEntity`) y el Relicario **se abre solo cuando cae el
  guardián**, sin llave. Se borra el templo antiguo de puzle (`world/TempleFeature` y su configuración) y su tipo `temple` de `/aptitudes locate`.
  Los avances, el bestiario (el Custodio suelta las cuatro llaves de cámara) y los 11 idiomas se actualizan. Se rompen los mundos de prueba que ya
  tuvieran esos bloques. Detalle en `docs/V87_RETIRADA_SELLOS.md`.

### Corregido
- **Avance roto `aptitudes_achievements/summon_eclipse`.** Fallaba al cargar en cada arranque («No key id»: el icono
  usaba `item` en lugar de `id`), ningún código lo concedía y lo sustituye «Quien llama a la noche» (`eclipse_caller`).
  Se elimina; como nunca llegó a cargarse, ningún mundo tiene progreso guardado en él.

### Cambiado
- **El artefacto de la Hoguera se llama «Damnorath» («Embrión de la ruina») (D-40).** Sustituye a «Resonador del Umbral» y al término interno «Behelit» en los textos
  visibles (5 idiomas), la clase `DamnorathItem` (antes `BeheritItem`), `ModItems.DAMNORATH`, `EclipseSummoningRules.damnorath(...)`, `LoreRules.LORE_ARTIFACT_FOUND`, las pruebas y los
  documentos vivos. **No cambian** los ids guardados: registro `resonador_del_umbral` y lore `behelit_lore_unlocked`. Prompt de arte nuevo en
  `docs/PROMPT_ARTE_ARTEFACTOS_ECLIPSE.md` (Damnorath y Astrolabio del Ocaso, ambos sin textura todavía).
- **La Niebla de almas se convoca desde el tablón de contratos (D-36).** Nuevo tipo de contrato `SOUL_FOG` («Convocar la Niebla de
  almas»), añadido al final del enum para no mover los guardados: entre las 3 ofertas del día puede salir una a partir de
  dificultad Normal. Al aceptarla empieza el evento para todo el mundo (respeta la espera de `fogCooldownDays`, que no haya otro
  evento ni el interruptor `worldEventWeightSoulFog = 0`; si no puede empezar, no se acepta y se avisa) y el contrato se completa al
  sobrevivirlo. El aldeano del gremio **ya no** inicia la Niebla (solo comercia). `WorldEventManager.fogReply` y
  `startFogByContract` sustituyen a `talkToGuildmaster`. Pruebas: `SoulFogContractRulesTest`.
- **Sellos de invocación: decisión de no recuperarlos (D-37).** El Coloso Sin Rostro será el jefe final de un dungeon nuevo y el
  Guardián Desmontado su subjefe, dormidos al generarse y una sola vez por estructura. Aún sin implementar (pendiente de diseño).
- **S3 Parada y contraataque se queda activada por defecto** (confirmado por el autor).

### Eliminado
- **V86 fase 5 · restos de los sellos de invocación.** Borrados `boss/SummonSealItem`, `SummonRules`, `SummonState` y `SummonRulesTest` (nada más los
  usaba desde que T6 retiró los tres objetos), el gancho `AnimatedBossEntity.onDeath` que solo registraba derrotas para la reinvocación, el método
  `restorePhase` (y su override en el Coloso, que solo llamaba el sello) y las tres filas de `tools/textures/gen_items.py` que regeneraban los PNG
  retirados (la plantilla `seal` se conserva: la usan el Sello del gremio y la Ficha de expedición, cuyos PNG salen idénticos). Ya no hay que borrar
  PNG a mano tras ejecutar `gen_items.py`. Los mundos antiguos conservan, inofensivo, el archivo de datos de `SummonState`. Sin cambios de balance.

### Añadido
- **Astrolabio del Ocaso y espera común del Eclipse (C3).** El Astrolabio (clic derecho en la Hoguera) solo lo usan
  los operadores o el líder del grupo (decisión E1) y ya no se consume si se rechaza. Comparte con el Embrión del
  Umbral (Behelit) la espera de `eclipseSummonCooldownDays` (3 por defecto, 0 = sin espera) días de juego por mundo,
  contados desde el fin del último Eclipse (`EclipseState.lastEndTick`, guardado con compatibilidad hacia atrás), y la
  regla de «un evento a la vez». Solo en el Mundo Normal. Reglas puras en `event/EclipseSummoningRules`
  (`EclipseSummoningRulesTest`), mensajes de rechazo en los 11 idiomas y logro «Quien llama a la noche»
  (`eclipse_caller`, hijo de «Superviviente del Eclipse»; también al usar el Behelit). El Behelit ya respeta la espera,
  avisa al jugador cuando se rechaza y no se gasta en Creativo. No toca el calendario rotativo (E10 sigue pendiente).
  El arte de ambos objetos va en la entrada siguiente.
- **Astrolabio del Ocaso en 32×32.** Dibujo propio de mayor detalle (bronce con marcas grabadas, aro de suspensión y un sol eclipsado con la corona
  desplazada arriba a la derecha), generado por `tools/textures/hd_items.py` y usado por `gen_items.py` antes de la plantilla de 16×16.
  El Damnorath sigue en 16×16.
- **Arte del Astrolabio del Ocaso y del Damnorath.** Plantillas `astrolabe` (disco de bronce con el sol eclipsado) y `embryo` (embrión enroscado dentro de un frasco de cristal con líquido violeta, tapón y aro de oro, sin rostro) en `tools/textures/gen_items.py`, texturas 16×16 y modelos de objeto. En el inventario el objeto se llama «Damnorath» (D-40); «Embrión del Umbral» queda como nombre de lore para el grimorio. Decisión del autor: la textura es literalmente un embrión de la ruina (anula la cautela del diseño de aro hueco). El id `resonador_del_umbral` no cambia. Arte de plantilla provisional.
- `tools/advancements/gen_advancements.py`: la lista del generador incluye ya «Sinergista», que existía solo como JSON.
- **V86 fase 3 · Las Tres Torres Señoriales cobran vida.** Nuevo bloque controlador irrompible (`three_towers_controller`, en el centro del
  patio; reutiliza las texturas del sello del templo) con su entidad de bloque (`dungeon/TowersControllerBlockEntity`) y reglas puras
  (`TowersFlowRules`, `TowersFlowRulesTest`). Los jefes «duermen» porque **no existen** hasta que un jugador entra en su sala:
  **oleadas únicas** de criaturas élite con armadura completa en cada planta de combate; un **Guardián Desmontado** en la cima de cada torre
  vasalla; al vencer a los dos se **abre la puerta sellada** de la Torre del Señor, y al entrar en su sala despierta el **Coloso Sin Rostro**.
  Al vencerlo salen **un cofre por jugador cercano (hasta 5)** con la **Plantilla de ascensión garantizada** más botín (`chests/three_towers_reward`)
  y se concede el logro **«Fin de la Vigilia»** (`THREE_TOWERS`, hijo de `slay_boss`, generado con `gen_advancements.py`). **Dificultad alta:** anillo de
  Amenaza = el del lugar +1 con mínimo III y tope V (vida de los jefes +25 % por anillo, la de las criaturas +15 %). Estado persistente que **nunca
  retrocede**: una sola vez por estructura, sin sellos ni reaparición. Sin nada en dificultad Pacífica. Los textos de los avisos son
  **provisionales** (los reescribe Codex). **Sin probar en partida.** El script de logros ahora incluye también «Sinergista» (su JSON ya existía).
- **V86 fase 2 · Las Tres Torres Señoriales generan en el mundo.** `world/ThreeTowersFeature` traduce `TowersLayout` a bloques (piedra
  musgosa, cimiento de pizarra, patio despejado, ventanas de barrotes, antorchas de almas, escaleras y empuñaduras de pizarra) y no crea
  entidades. Rareza por región de **24×24 chunks** (el Custodio usa 32: las torres son ~1,8 veces **más frecuentes**; el Custodio **no se toca**, decisión del autor: es aún más raro que las torres), registrada en
  `ModWorldGen`, `placed_feature/three_towers.json` y `StructureLocateRules` (`/aptitudes locate|place three_towers`). Opción
  `threeTowersEnabled`. Exige terreno con desnivel ≤ 4, sin agua ni lava bajo el patio y altura libre. **Limitaciones hasta la fase 3:** el
  controlador es un `lodestone` marcador, la puerta del Señor es una piedra sellada rompible y no hay jefes. **No se pudo probar en un
  servidor** (ver `docs/TESTING.md`): solo están comprobados el layout y la coherencia de los JSON con el código (`ThreeTowersResourcesTest`).
- **V86 fase 1 · Las Tres Torres Señoriales: layout puro.** `dungeon/TowersLayout` distribuye tres torres de superficie dentro del
  radio 15: dos vasallas de 11×11 (techo en y 26, 3 plantas de combate y sala del Guardián de 9×9×7) y la Torre del Señor de 13×13 (techo
  en y 34, 4 plantas y sala del Coloso de 11×11×9) con puerta sellada 3×3, escaleras rectas por planta, ventanas, faroles, parapetos con
  almenas y una empuñadura de espada gigante como remate. `TowersLayoutTest` (12 pruebas) recorre el edificio con una búsqueda real que sube
  las escaleras; se comprobó que falla si se rompe un peldaño. **Aún no genera nada en el mundo** (fase 2). Diseño y lluvia de ideas del
  nombre de la orden en `docs/V86_DUNGEON_COLOSO.md`; encargo de textos para Codex en `docs/PROMPT_CODEX_TRES_TORRES_TEXTOS.md`.
- **C7 · S6 Ecos de muerte.** Al morir un jugador, un **eco** (su cabeza, con su skin y brillante) aparece donde cayó y **repite sus
  últimos 5 segundos** en bucle mientras haya otro jugador a menos de 24 bloques; sin público no cuesta nada. Dura 120 s y
  hay un máximo de 6 a la vez (se retira el más antiguo). Sin cliente ni mixins: un `item_display` de vanilla movido desde
  el servidor (≈10 pasos por segundo; sin interpolación en 1.21.1), y los ecos guardados en un chunk se retiran tras un
  reinicio. Recorrido en `echo/DeathEchoRules` (`DeathEchoRulesTest`), gestor en `echo/DeathEchoes`. **Desactivado por
  defecto** (`deathEchoesEnabled = false`) porque genera entidades y no está probado en partida; tres opciones
  (`deathEcho*`), textos en 5 idiomas y fila en `docs/CONFIGURATION.md`. Es una versión reducida de la idea original
  (una silueta de cuerpo entero exigiría un renderizador de cliente).
- **C7 · S5 Mensajes en el suelo.** `/aptitudes message <frase>` deja una nota con una de **12 frases predefinidas** (nunca
  texto libre: no hay nada que moderar); los demás la leen y la **valoran una vez** con clic derecho (el texto muestra
  `[+N]`). Cada jugador tiene un máximo de notas (3), una espera entre notas (30 s) y las notas caducan (7 días);
  `/aptitudes message remove` retira la propia más cercana y un operador, cualquiera. **Sin cliente ni mixins nuevos:** cada nota
  son dos entidades de vanilla, un `text_display` de cara al lector y una `interaction` para el clic. Estado y valoraciones
  en `message/GroundMessageState` (`aptitudes_ground_messages`); reglas puras en `message/GroundMessageRules`
  (`GroundMessageRulesTest`); las entidades etiquetadas que el estado no conoce se retiran al cargarse. Cuatro opciones
  (`groundMessages*`), textos en 5 idiomas y fila en `docs/CONFIGURATION.md`. **Sin probar en partida** (guion en `docs/TESTING.md`).
- **C7 · S3 Parada y contraataque.** Bloquear con el escudo un golpe cuerpo a cuerpo de una criatura dentro de la ventana de
  la guardia perfecta (4 ticks desde que el escudo es efectivo, la misma de los jefes: `GuardRules.PERFECT_WINDOW_TICKS` y
  `GuardTracker`) la **aturde** y abre un **golpe de gracia**: el siguiente golpe directo del jugador, en un plazo de 3 s,
  hace ×1,5. No afecta a jugadores (sin PvP), jefes del mod ni de vanilla (Wither, Dragón, Warden) ni campeones. Sin
  mixins ni cliente nuevo (`AFTER_DAMAGE` de Fabric). Reglas puras en `logic/ParryRules` (`ParryRulesTest`), gestor en
  `ability/Parry`, gancho en `RolePassives.modifyOutgoingDamage`. Cuatro opciones nuevas (`parryEnabled`,
  `parryStunTicks`, `parryFinisherTicks`, `parryFinisherMultiplier`) con límites, texto en los 5 idiomas y fila en
  `docs/CONFIGURATION.md`. **Activada por defecto (decisión de balance: pide tu confirmación).** Sin probar en partida
  (guion en `docs/TESTING.md`).

### Corregido
- **Revisión C1 (auditoría transversal de v42–v58).** `SynergyRules` tragaba en silencio cualquier excepción de Y2, Y3 y
  Y4 y la sinergia dejaba de aplicarse sin rastro: ahora se registra una vez por lugar. `Elites.BLINK_READY` (indexado por
  el UUID de cada élite) crecía sin tope: se retira al descargarse la entidad. Informe, alcance y observaciones sin
  cambiar en `docs/historico/C1_REVISION.md`.
- **Rendimiento R1–R3 (C2).** `PathEffects.all` (420+ especificaciones por llamada, en cada golpe y cada segundo por
  jugador) y `Keystones.active` (en cada golpe, esquiva, muerte y daño) usan ahora una caché por jugador
  (`role/VersionedCache`) que se invalida sola: `RoleData` lleva un contador de versión que suben `setRank`, `clearRanks`,
  `setPrimary`, `setSecondary` y `setTier`, y la caché compara además la identidad del objeto (reinicio o copia al morir).
  `RoleData.ranks()` pasa a ser de solo lectura para que nada evite la versión. `RoleTree.keystone(id)` usa un mapa
  construido una vez. Se vacían al desconectarse. Los resultados cacheados son de solo lectura. **R4 (medir con spark en
  un servidor con 5–10 jugadores) sigue pendiente**: no se midió la mejora.
- **Espera de 3 días del Behelit (T5, D-25).** El Resonador del Umbral solo puede sacrificarse una vez cada
  `eclipseSummonCooldownDays` días (3 por defecto, 0 = sin espera) por mundo, **contados desde el fin del Eclipse anterior** y **compartida con el Astrolabio del Ocaso** (se fusionó con la implementación paralela del otro chat, que es la que quedó; mi `BeheritRules` y mi `beheritCooldownDays` se retiraron).
  Si se intenta antes, el objeto **no se consume** y la barra de acción indica las horas de juego que faltan; también
  avisa si hay otro evento en curso o el Eclipse está desactivado. El último fin se guarda en `EclipseState`
  (`last_end`). Reglas puras en `event/EclipseSummoningRules` (`EclipseSummoningRulesTest`). Si el Eclipse está desactivado en la configuración (`eclipseEnabled = false`) el Behelit y el Astrolabio se rechazan con un aviso en lugar de empezar un Eclipse que se cerraría al tick siguiente (`Verdict.DISABLED`).
- **Niebla de almas y Lluvia de brasas no podían activarse en configuraciones nuevas.** `240484f` dejó
  `worldEventWeightSoulFog` y `worldEventWeightEmberRain` a 0 por defecto, pero esos pesos son el interruptor de cada
  evento: con 0 el aldeano no responde, el portal no dispara nada y un evento en curso se cerraba al tick siguiente.
  Vuelven a 1 y la **migración de configuración (revisión 84)** restaura los 0 heredados; `docs/CONFIGURATION.md` ya no
  los llama «ignorados». Límite: un 0 puesto a mano antes de la revisión 84 no se distingue y también se restaura.
- **Calendario rotativo apagado de verdad (D-26).** `calendarWeights` ya no programa ningún evento y `kindFor` ignora
  los guardados en mundos antiguos, de modo que un `config` con `worldEventWeightEclipse > 0` o un Eclipse programado
  antes de esta versión no se dispara ya por fecha.
- **Coloso Sin Rostro.** La embestida mantiene su avance durante los ocho ticks previstos, se detiene ante
  obstáculos y cancela el impulso al invalidarse el objetivo o al aturdirse. Banco de doce pruebas en Minecraft
  para combate, selección, colisión, navegación y persistencia, más comprobación de render con dos clientes.
- **Errante Velado.** Cancela la preparación si cambia de objetivo antes de emitir el aviso, incluido el tick 6.
  Tras el aviso conserva la dirección anunciada. Detiene la navegación durante la reacción al daño, también
  sin objetivo. Once motas cian adicionales delinean el sector real de 120° y su radio, con la escala del
  ejemplar. Se añade a la etiqueta vanilla de no muertos, por lo que Heraldo de la Muerte y las reglas
  vanilla de Castigo, pociones, respiración y selección del Wither reconocen su naturaleza.
  Se registra la confirmación del autor sobre las pruebas previas y su aparición en la Niebla.

### Documentación
- `docs/C5_PENDIENTES.md` reescrito (Y1–Y5 estaban ya aplicados); estado real de T5–T7 en
  `docs/lore/10_PLAN_DE_IMPLEMENTACION.md`; evidencias de C1–C7 en `docs/PLAN_CLAUDE.md`; nuevo `docs/PENDIENTES.md`.
- **Puesta al día del estado (2026-11-24, solo documentación).** `docs/C5_PENDIENTES.md` reescrito: Y1–Y5 están aplicadas
  (`Targeting.java:46`, `PartyManager.java:131`, `ElementFusions.java:79`, `Combos.java:173`) y solo queda validarlas en
  partida. `docs/lore/10_PLAN_DE_IMPLEMENTACION.md` y `docs/PLAN_CLAUDE.md` con el estado real y su evidencia. Hallazgos
  que no cambian código y quedan como decisión del autor: la espera de 3 días del Behelit no está implementada, los sellos se
  retiraron sin migración, el Astrolabio del Ocaso no tiene textura ni logro y C1, C2 y C7 no se han hecho. Nuevo
  `docs/PENDIENTES.md` con la lista consolidada. Sin cambios de código ni de balance.
- **v84 — Osario Quebrado, Fases 0–5.** Verificación del encargo y las referencias, respaldos históricos y
  calibración de ejes. Bloqueo y rig aprobados; geometría detallada de 169 cubos sobre los mismos 30 huesos:
  cráneo fracturado, mandíbula hueca, costillas separadas, falanges y masa funeraria articulada. Altura 29,783 u,
  hombros 12 u y apoyos en el suelo conservados. Holgura del núcleo hasta escala 1,35 y exportación/reapertura
  de las 169 piezas comprobadas. Fases 0–2 aprobadas. Atlas 256² a 2 px/u con 25 colores, cinco capas editables
  y máscara independiente de 84 píxeles. Ajuste autorizado del tórax aplicado y Fase 3 aprobada.
  Diez animaciones con poses, claves y verificación de contactos en `docs/V84_OSARIO_FASE4.md`.
  Puerta 4 aprobada. Integración con cuatro ataques de servidor, diez clips, máscara emisiva, diez sonidos propios
  y textos del bestiario en los 11 idiomas. Compilación y recursos comprobados. La pasada emisiva recorre
  los huesos que transforman el núcleo y emite solo sus cinco cubos. Las pruebas de juego y las medidas
  exploratorias se registran en `docs/V84_OSARIO_FASE6.md`.

### Cambiado
- **v83 — Criaturas más difíciles.** Valores por defecto nuevos: anillos de Amenaza de 700 bloques (antes 1000), vida +25 % por anillo
  (antes 15 %), daño +15 % (antes 10 %) y `eliteChance` 0,08 (antes 0,05); los `config/aptitudes.json` con los valores antiguos se migran una
  vez (`configRevision` 83) y los elegidos a mano se respetan. **Tácticas por anillo** (`threatTactics`, `logic/ThreatTactics`): llamada de auxilio
  desde el anillo I (avisan a hasta 6 hostiles cercanos), esquiva de proyectiles desde el II (`threatDodgePerRing`, tope 25 %), furia
  una vez al bajar del 35 % de vida desde el III (Velocidad y Fuerza) y +8 % de resistencia al retroceso por anillo. Excluye jefes,
  invocaciones y eventos. Pruebas `ThreatTacticsTest` y migración en `ConfigMigrationTest`; `docs/BALANCE.md` y `docs/CONFIGURATION.md`.
- **v83 — Descripciones de habilidades más claras (primera tanda).** Se reescriben las 15 más densas de los talentos activos (Relámpago en cadena,
  Muro de espadas, Distorsión temporal, Remolino, Posturas, Respuesta, Rayo sagrado, Maldición, Marca explosiva, Moneda, Luz sagrada, Semilla,
  Muro elemental, Hacha arrojadiza y Cicatrices) en los 5 idiomas: frases cortas, alcance y duración en una frase aparte y, al final, una sola línea
  «Rango 1 / 2 / 3» con todas las cifras que cambian. Fuente: `tools/lang/base_desc.py` (`--apply`).

### Añadido
- **V78.1 — Animaciones visibles en primera persona y más dinámicas.** Las animaciones no se veían porque PAL las deja transparentes en
  primera persona por defecto; ahora se activa el modo `THIRD_PERSON_MODEL` mientras suenan. Las cinco animaciones del Bersérker se
  rehacen con preparación, sobrepaso, congelado en el impacto, rebote y brazos desfasados, son más cortas (Furia 1,0 s, Grito 0,8 s,
  aterrizaje 0,75 s) y las partículas, la cámara y el estruendo del aterrizaje caen en el fotograma de impacto. Encargo para animar otros
  roles en `docs/PROMPT_ANIMACIONES_CODEX.md`. **Sin ver en partida.**
- **V78 — Animaciones del cuerpo del jugador (Player Animation Library).** Dependencia obligatoria nueva, aprobada por el autor:
  PAL 1.1.6+mc.1.21.1 (MIT). Furia, Grito de guerra, Salto demoledor y Torbellino animan el cuerpo del jugador (también a ojos de los
  demás), con transición suave entre el salto y el aterrizaje. Poses generadas con `tools/models/gen_player_animations.py`, probadas con
  el cargador real de la librería, opción de cliente `playerAnimations` y comando de cliente `/aptfx anim <nombre>` para verlas.
  **Los jugadores deben instalar PAL junto al mod.** Las poses no se han visto en partida (signos de giros laterales por confirmar).
- **V77 — Efectos de batalla, fase 1 (Bersérker).** Furia, Grito de guerra, Salto demoledor y Torbellino tienen coreografía propia: brasas
  que se apagan, escombros con física real (gravedad, rebote y giro), grietas en abanico, onda de choque, pulso de FOV, retroceso
  suave de cámara, sacudida con ruido continuo y viñeteado, todo atenuado por distancia, más seis sonidos sintetizados y subtítulos.
  Un solo paquete (`FxEventPayload`) por efecto; el cliente dibuja con su calidad. Nueva opción de cliente `fxIntensity` (0–1,5).
  Diseño y cómo extenderlo a otros roles en `docs/V77_EFECTOS_BATALLA.md`. **No verificado en partida** y sin animación del cuerpo
  del jugador en tercera persona (necesitaría una biblioteca o un mixin al modelo).
- **v65 C5 — Sinergias (Y1–Y5).** Y1 senda ↔ activas (radio, daño y coste), Y2 resonancia de grupo (XP), Y3 elementos ↔ runas
  (daño de fusión), Y4 armadura ↔ senda (resistencia al empuje) e Y5 combos ↔ piedras angulares (la piedra angular se dispara
  en el remate, con espera). Ocho opciones nuevas (`enableSynergies`, `synergyBonusY1…Y4`, `synergyY5KeystoneCooldownSeconds`),
  indicadores en el HUD (`SynergyHud`, avisados por `SynergyPayload`), partículas al activarse, logro «Sinergista» (las cinco en
  una sesión) y `/aptitudes synergy status`. **Y1 usa los efectos reales** de los nodos aprendidos de la senda elegida del rol (`Y1Rules`, pura y probada): SPEED amplía el radio de las activas de movimiento, CRIT/EXECUTE el daño de las ofensivas, MINION_POWER el de las invocaciones y (MANA_REGEN o MAX_HEALTH) con RESOURCE_GAIN abarata las activas; el radio lo consume `Targeting.hostilesAround` mientras se lanza la habilidad. **Cobertura de Y1:** las 80 activas base, las 100 activas nuevas (v67, clasificadas a mano por lo que hacen) y las evolucionadas por plantilla (NOVA, BEAM, CONE, ZONE y DASH dañan; DASH también cuenta como movimiento; SUMMON invoca); una activa puede ser de varias categorías. Los golpes diferidos (giros del Torbellino, oleadas) conservan el bonus de la habilidad que los programó. El tooltip del árbol muestra qué aporta la senda a cada activa. **Limitaciones conocidas:** sin pruebas en partida (`docs/historico/V65_C5_TESTING_PLAN.md`).

### Cambiado
- **v82 — Limpieza y créditos.** Las 8 runas tienen **glifo propio** (llama, gota, ala, puño, eclipse, copo, rayo, escudo) dentro del mismo
  aro; antes eran idénticas salvo el color. Se borran las 25 ilustraciones de cabecera del grimorio y `gen_guide_headers.py` (ya no se
  dibujaban desde la v81). Nuevo `CREDITS.md` con la procedencia del arte (parte generada con IA, parte por programa), audio
  sintetizado y dependencias, enlazado desde el README. `docs/PROMPTS_REDISENO.md`: inventario y un prompt por sección pendiente.

### Cambiado
- **v81 — Correcciones tras la prueba en partida.** (1) La barra de **campeones y jefes** pasa **arriba, centrada**, como las barras de
  jefe del juego (antes iba sobre la barra de acción y tapaba la vista). (2) El bloque de estado ya no dibuja la barra verde
  de «aguante»: solo repetía la barra de hambre; las barras de recurso de rol llevan ahora su nombre encima. (3) **Grimorio más
  limpio**: cabecera sin ilustración ni icono grande, índice solo de texto y pestañas sin cajas de color. (4) **Hoguera
  rediseñada**: anillo de 14 piedras irregulares, lecho de brasas, troncos cruzados, espada con espiral y tres cruces de
  llama (`tools/models/gen_bonfire_model.py`, mismo formato que exporta Blockbench, con `--check` en CI). (5) Las **20 armas
  Maestro** se ven en la mano como una lámina plana limpia (icono de 32×32 extruido): se retiran sus modelos vóxel
  (`MASTER_VOXEL` en `gen_weapon_models.py`); un modelo hecho en Blockbench con el nombre `<arma>_3d.json` se carga solo.

### Cambiado
- **v80 — Armadura Ascendida: un único set, mejora de la netherita.** Sustituye por completo a las 20 armaduras de rol (80 piezas,
  recetas, modelos, texturas, textos y el material de rol del aldeano; sin migración: son mundos de prueba). Se fabrica en la
  **mesa de herrería** con una **Plantilla de ascensión** + una pieza de netherita + un **Corazón de campeón** por pieza. Defensa
  4/7/9/4 (la netherita da 3/6/8/3), dureza 4, resistencia al retroceso 0,15 y más durabilidad. Con las cuatro piezas: −10 % de
  coste y esperas, +10 % de daño de habilidades (+4 % cuerpo a cuerpo) y el **aspecto de tu rol principal** (los 20 efectos por rol
  de `RoleArmorSets`, que ya no piden llevar un set distinto). La plantilla sale del Vale de armería (ahora lo canjea por una; el
  aldeano lo vende por 32 esmeraldas y 4 fragmentos de alma), de los cofres del Custodio y de la cripta, de torres y campamentos y,
  con un 10 %, de los campeones. Diseño propio en `tools/textures/gen_ascended_armor.py`: netherita violeta, oro brasa y runas del
  Velo. Grimorio, idiomas (5), pruebas (`AscendedRulesTest`, `AscendedArmorResourcesTest`) y CI actualizados.

### Cambiado
- **v79 — Armaduras de rol con identidad propia.** Las 20 armaduras eran el mismo dibujo teñido según el peso (pesada, media, ligera).
  Ahora cada rol lleva: un **emblema** 6×5 en el pecho (y en la espalda del modelo), un **adorno de casco** propio (cuernos, estrella,
  máscara, antena de hoja, gafas, pico, diadema, halo, calavera, astas, corona, gema, orejas, sombrero, runas, notas, ojo o colmillos),
  un **ribete** de color propio en lugar del dorado común y una base más oscura (fantasía oscura) para que el color del rol destaque.
  Los iconos 16×16 y las capas 64×32 salen de las mismas tablas (`EMBLEM`, `CREST`/`BROW`, `TRIM` de `tools/textures/gen_armor.py`).
  Solo texturas: el modelo, los ids y las estadísticas no cambian. Falta revisión en partida.

### Corregido
- **v76.2 — Armas en la mano con relieve biselado («modelo a mano»).** El grosor del modelo 3D ya no es uniforme: crece desde la
  orilla de la silueta hacia el interior (`weapon_art.bevel_depth_map`, distancia de ajedrez al vacío, múltiplos de 0,25), de modo que
  las hojas quedan con arista central, los mangos redondeados y las gemas abombadas. Cada arma tiene su perfil (orilla, máximo) en
  `PROFILE` de `tools/models/gen_weapon_models.py`: 1,0 para hojas finas, 1,25 por defecto, 1,5–2,0 para mazas, laúd y cráneos. Los 20
  modelos `*_3d.json` se regeneraron (más piezas: unos 3 MB en total) y `--check` los valida. Prueba nueva en `test_weapon_art.py`
  (26 pruebas). Revisado con un renderizador oblicuo propio; falta la comprobación en partida.
- **v76.1 — Armas en la mano sin borde morado ni bultos.** En partida el modelo 3D de las armas se veía con un borde morado grueso y
  la hoja llena de relieve irregular. Causas: (1) el contorno de 1 píxel que dibuja el generador de imágenes viene mezclado con el
  fondo magenta (por ejemplo `#5A065B`), y las caras laterales del modelo 3D heredaban ese color; (2) el grosor 3D variaba con la
  luminosidad (2 en lo oscuro, 1 en lo claro). Ahora el importador rehace el contorno contaminado como un contorno oscuro neutro
  derivado del color vecino (`weapon_art.defringe`, sin tocar los morados intencionados) y el modelo usa un grosor uniforme, como
  los objetos de vanilla. Las 20 armas se reimportaron desde las imágenes originales; los modelos pasan de 235–430 piezas a 64–152.
  Pruebas Python: 25.

### Cambiado
- **v76 — Arte de las 20 armas de evolución Maestro.** Se integra el arte entregado (generado con ChatGPT siguiendo
  `docs/PROMPT_ARTE_ARMAS.md`): las 20 armas, una por rol, a 64×64. Cada arma tiene `<arma>.png` (32×32, inventario y HUD) y
  `<arma>_hd.png` (64×64, textura del modelo 3D de la mano, de 235 a 430 piezas por modelo). Arte fuente en
  `tools/textures/source/weapons/`; el diseño provisional por plantilla queda de respaldo. El importador detecta ahora los
  huecos cerrados (el interior de un anillo de cuentas) y ajusta solo el radio de unión de las piezas sueltas (espadas flotantes).
  Vista previa en `docs/V75_armas_externas_preview.png`. Pendiente: verlas en la mano y en el inventario en partida.

### Corregido
- **v75.1 — Importación de hojas de armas.** El importador cortaba las hojas en una cuadrícula fija y se estropeaba cuando el generador
  de imágenes no respetaba las celdas (armas de menos, una como astilla, otro tamaño). Ahora `--sheet auto` detecta cada arma por sí
  mismo (componentes conexas, orden de lectura por filas), une las chispas pegadas, descarta las motas y se detiene sin escribir
  nada si el recuento no coincide con los roles; `--debug-split` muestra lo detectado. Quita también el marco negro y las esquinas transparentes de las capturas, descarta restos pegados al borde y rechaza las piezas demasiado estrechas (astillas o rayas) antes de reescalarlas. Probado con la imagen real de ChatGPT del primer encargo. El encargo recomienda una arma por imagen y
  recoge los fallos conocidos. 20 pruebas Python.

### Añadido
- **v75 — Canal para el arte externo de las armas de evolución.** Encargo para ChatGPT en `docs/PROMPT_ARTE_ARMAS.md` (20 armas
  Maestro en 4 tandas de 5, con concepto, color y reglas de pixel art) y herramienta `tools/textures/import_weapon_art.py`: corta
  hojas o toma imágenes sueltas, quita el fondo magenta, reduce a 16×16 con bordes duros y paleta limitada, valida (`--check`) y
  guarda en `tools/textures/source/weapons/`. `gen_items.py` usa ese arte en lugar del diseño provisional y
  `gen_weapon_models.py` extruye el modelo 3D de la mano del propio PNG. Alta densidad: 64×64 por defecto (32 o 16 con `--size`); el inventario usa una versión reducida a 32×32 y el modelo 3D la de 64×64 (`<arma>_hd.png`). Encargo de arte con dirección de fantasía oscura (estoico y dinámico), técnica de pixel art por píxel y una ficha por arma con su nombre oficial. 11 pruebas Python (`test_weapon_art.py`).

### Añadido
- **v77 — Localizar las estructuras del mod.** `/locate` de vanilla no conoce las estructuras de Aptitudes porque son `Feature`s.
  Nuevos comandos de operador: `/aptitudes locate <estructura>` (la más cercana registrada, con coordenadas pulsables para
  teletransportarse) y `/aptitudes place <estructura>` (genera una en un sitio llano a 24–96 bloques, para probar sin explorar).
  Estructuras: `custodian_temple`, `temple`, `tower`, `bonfire_shrine`, `camp`. Índice por mundo (`aptitudes_structures.dat`) que
  se rellena al generarse cada estructura (cola desde los hilos de generación y volcado en el hilo del servidor); solo recoge las
  generadas con esta versión o posterior. Si no hay ninguna cerca, `locate` **busca en terreno sin explorar**: genera chunks en
  anillos repartidos entre ticks (sin congelar el servidor) y avisa del progreso. El templo del Custodio pasa de «1 de cada 120
  chunks» a una **cuadrícula de regiones** de 32×32 chunks con un único chunk designado por región (modificador de colocación
  `aptitudes:region_grid`, determinista con la semilla), así que sigue siendo raro (aprox. uno cada mil bloques) pero se sabe dónde
  mirar: la búsqueda cuesta un chunk por región. Textos en los 5 idiomas y `StructureLocateRulesTest`. Verificado en un servidor con
  mundo nuevo: `locate` encontró un templo hondo a 1205 bloques y las coordenadas coincidían con la estructura real (rampa,
  patio y sello con `layout = 4`).

### Eliminado
- **v74 — Sin armas de evolución Definitivo.** Se retiran del mod las 20 armas `<rol>_weapon_ultimate`: objetos, texturas, modelos,
  nombres en los 11 idiomas, nodo de arma de la fila Definitivo del árbol y rama del Definitivo en las hojas y los focos.
  Borrado completo del registro (decisión del autor: los mundos actuales son de prueba), así que quien las tuviera pierde el
  objeto. El Definitivo conserva la habilidad definitiva y su rango extra; las 20 armas Maestro se mantienen. Textos de la guía
  actualizados.

### Cambiado
- **v73 — Armas de evolución rediseñadas.** (Desde la v74 solo las 20 Maestro.) Las 40 armas Maestro y Definitivo tenían cuatro plantillas compartidas y solo
  cambiaba el color. Ahora cada rol tiene su silueta: hacha de barba y de doble filo, dagas, hoz y guadaña de lianas, lanza
  y alabarda alada, espadas, mazas, bastón de monje, garras, espadas flotantes, machete y hoja de caza, maza de domador,
  báculos, guadaña con calavera, rama viva, llave inglesa y cañón, orbes, revólver, laúd y grimorio. Maestro con acero, oro y
  gema del rol; Definitivo con metal oscuro, gema encendida y destellos. Diseños en `tools/textures/evolved_weapons.py`
  (primitivas sobre rejilla de 16×16) y modelos 3D regenerados.
- **v72 — El juramento sin cumplir.** La última entrada de las Crónicas se revela al sobrevivir a un **segundo Eclipse** (la
  primera vez solo anota una marca interna; quien cae no cuenta). El Santuario de las Dos Verdades, su fuente original,
  sigue sin existir. Sin estado nuevo: usa dos ids de `LoreRules`. Las 18 entradas ya tienen fuente.
- **v70.1 — Balance de las oleadas.** Las oleadas de la Cripta de la Niebla pasan de 4/6/8 a **5/7/9** y la sala de pruebas del
  Piso 2 usa sus propias bases (4 y 6), siempre por debajo de las de la Cripta, que es el final opcional. Con pruebas
  (`CryptRulesTest`).

### Añadido
- **v71 — Crónicas del Grimorio (T7b).** Nueva pestaña «Crónicas» con las 18 entradas de lore y crónicas de eventos (las
  del bestiario siguen en sus cartas): las desbloqueadas se leen con desplazamiento y las demás aparecen como «Bloqueada»
  sin revelar su título. El desbloqueo se cablea al juego: Niebla de almas y Lluvia de brasas (a quien está en el
  Overworld al empezar), caída del Custodio (a quien está a menos de 48 bloques), apertura de la cámara de diamante, inicio
  y final del Eclipse y Cripta de la Niebla; tres entradas son visibles desde el principio y una (el último arco) aún no
  tiene fuente. El estado se sincroniza al desbloquear. Catálogo puro `guide/LoreCatalog` con pruebas, cinco textos en los 5
  idiomas y banner generado `chronicles.png`.
- **v70 — Templo del Custodio hondo.** Los templos nuevos son totalmente subterráneos: un foso con rampa en la superficie y tres
  pisos (atrio del Autómata, sala de pruebas con dos oleadas y cámara del Custodio con sus cuatro cámaras de recompensa), con la
  Cripta de la Niebla como cuarto nivel. Se retira el puzle de palancas y placas: cada piso termina en un combate y las escaleras
  se abren al vencerlo. Distribuciones nuevas 3 y 4; las anteriores (0, 1 y 2) siguen funcionando igual. Nuevo estado de flujo
  `TRIAL` (al final del enum), seis textos en los 5 idiomas y pruebas del plano (`DeepTempleLayoutTest`). Diseño en
  `docs/V70_TEMPLO_HONDO.md`.
- **v69 — Llave del Velo y Cripta de la Niebla.** Nueva receta sin forma en la Mesa del gremio (1 Cráneo del Gran Osario +
  3 Jirón de Velo Espectral + 4 fragmentos de alma) que da la **Llave del Velo** (un solo uso). Los Templos del Custodio
  nuevos pueden incluir bajo su cámara una **Cripta de la Niebla** (`layout = 2`): al vencer al Custodio aparece una
  trampilla que solo abre la llave; dentro, tres oleadas (4/6/8, escaladas por jugadores y anillo de Amenaza) y un clímax
  (Osario Quebrado campeón con dos Errantes). Se reinicia sin gastar otra llave si la sala queda vacía. Recompensa: cofre
  con botín y lore sin poder nuevo y desbloqueo de lore (`crypt_cleared_lore`). Tres opciones (`cryptEnabled`,
  `cryptIdleResetSeconds`, `cryptWaveSizePercent`), textos en los 5 idiomas, reglas puras `CryptRules` y plano
  `CustodianTempleLayout` con pruebas. No sustituye las cuatro llaves ni cambia los templos ya generados (sin cripta);
  si hay fluidos o no cabe sobre el fondo del mundo, el templo se genera sin ella.
- **v68 — Gran Osario Quebrado, jefe de la Niebla y su trofeo.** Jefe animado (GeckoLib) que la Niebla de almas levanta al
  75 por ciento de su duración, una vez por sesión, junto a un jugador. Cinco ataques avisados (zarpazo, anillo de niebla,
  latigazo que lo cura, lamento que invoca Errantes y cosecha de almas) y el pacto de almas (35 por ciento menos de daño
  mientras vivan sus Errantes, que no dan Jirón ni XP). Se disuelve a los 5 minutos de cerrarse la Niebla, sin botín.
  Cada jugador con al menos el 10 por ciento de su vida en daño recibe el **Cráneo del Gran Osario** (material
  narrativo: no es un núcleo de arma y no cambia el tope de +1,5) y de 6 a 10 fragmentos de alma. Entrada 14 del
  bestiario (el logro «Cronista» pasa a pedir 14; quien ya lo tiene lo conserva). Cuatro opciones de configuración
  (`osarioBossEnabled`, `osarioBossFogPercent`, `osarioBossLingerTicks`, `osarioBossMinDamagePercent`), textos en los 5
  idiomas, modelo y animaciones provisionales (`tools/models/gen_boss_models.py`) y reglas puras `OsarioBossRules` con
  pruebas. La receta del trofeo y la mazmorra interna llegan en la v69.
- **v67 — Lore narrativo en pt/fr/de.** Las 23 entradas del Grimorio (cosmología, gremios, cronología, eventos,
  bestiario y crónicas) se traducen a portugués, francés y alemán en `tools/lang/lore_i18n_pt/fr/de.py`; el generador las
  usa por idioma y recurre al inglés si una entrada nueva aún no está traducida. Revisión nativa pendiente.
- **v67 — Avisos de desbloqueo del lore en pt/fr/de.** Los seis avisos (Niebla, Lluvia de brasas, Custodio, Behelit,
  sacrificio y fin del Eclipse) se traducen a portugués, francés y alemán en `lore_catalog.py` (`MESSAGES`); las entradas
  del lore siguen con el respaldo en inglés. Revisión nativa pendiente.
- **v67 — Logro «Cronista».** Se concede al descubrir las 13 criaturas del bestiario (al menos una muerte de cada
  una; no exige revelar todas las secciones). Regla pura `BestiaryRules.complete` (con `BestiaryAchievementTest`),
  concedido al registrar una muerte nueva (`GrimoireManager`) y revisado al entrar (`Achievements.checkState`), de modo
  que los mundos con bestiario ya completo lo reciben. Es un avance nuevo (`bestiary_complete`, hijo de la raíz) y
  textos en los 5 idiomas. El capítulo «Logros» del grimorio ya indica 20 logros (decía 17) y suma una sección de
  templos y bestiario.
- **v67 (T7a–T7b) — Lore del Grimorio.** Estado de desbloqueos por jugador (`LoreState`, attachment `aptitudes:lore`,
  `copyOnDeath`), reglas puras de desbloqueo por evento (`LoreRules`, 6 hooks), gestor de desbloqueos (`LoreManager`),
  sincronización S2C (`LorePayload`) y cliente (`ClientLore`). Desbloqueos en: hablar con aldeano (Niebla/Lluvia),
  encuentro con Custodio, cámara de diamante, sacrificio del Behelit, fin del Eclipse. Claves de lore provisionales en
  en_us y 7 idiomas (es_*, pt_br, fr_fr, de_de). Tests JUnit de codec e inmutabilidad. Registro en `AptitudesClient`.
  Infraestructura lista para integración en `GuideScreen`.
- **v67 — Arte del grimorio (G5).** El libro y las cartas del bestiario usan el arte de referencia: marco de la
  ventana con ojo y libro, hoja de página, marco del retrato, cinta del nombre, filete con rombo y remate de esquina.
  Del arte grande (`tools/textures/prepare_guide_art.py`) salen piezas reducidas en `tools/textures/source/ui/guide/` y
  `tools/textures/gen_guide_ui.py` (con `--check`) las valida y copia a `textures/gui/guide_ui/`. Los marcos repiten un
  tramo limpio de borde en lugar de estirar el original (el ojo, el libro y las cintas se deformarían), y el ojo y el libro
  van como emblemas aparte. `GuideUi` conserva el dibujo con rellenos como respaldo. El retrato deja 7 px de marco al
  modelo de la criatura. Falta verlo en partida.

### Corregido
- **v67 — Cifras de firma y definitiva.** La firma (rango 3 + etapa) y la definitiva se lanzan con rango 4–6, pero 13
  descripciones mostraban cifras de los rangos 1–3 (p. ej. «15/18/21» o «8/10/12»), imposibles en el juego. Ahora dan los
  valores reales («Maestro / Definitivo: 20 / 22 de daño», 27 de daño del Mediodía, 14,5 por impacto del Bombardeo
  orbital…) en los 5 idiomas. Las 27 restantes no dependen del rango. Fuente: `tools/lang/ui_catalog.py` y en/es de los JSON.


### Seguridad
- **v66 — Auditoría de red y configuración.** Se revisaron todos los payloads cliente → servidor (12 antes de retirar los pedidos, 11 después): todos validan su entrada en el
  servidor y los de forja, frascos y grimorio ya tenían sus propios controles. Cambios: límite de frecuencia por jugador y
  acción (`network/RequestLimiter`) para estadísticas, accesorios, contratos e invitaciones de grupo; `Accessories.open`
  exige jugador vivo y no espectador; la compra de niveles de alma acumula el coste en `long`; y 40 campos numéricos de
  la configuración reciben un máximo (antes solo se exigía no negativo y finito), sin cambiar ningún valor por defecto.
  `docs/CONFIGURATION.md` documenta los 42 campos que faltaban y `AGENTS.md` lista las 86 clases de prueba reales.

### Retirado
- **v67 — Vistas antiguas del árbol.** Se borran `TreeScreen`, `PathsScreen` y `SpriteButton` (sin acceso desde J desde
  el árbol unificado) y la opción de cliente `newTreeScreen`; un `aptitudes-client.json` que la tenga la ignora.
- **v66 — Coloso de Hierro.** Se retira el mob de prueba de modelos: entidad, huevo de aparición, renderizador, geometría,
  animaciones, texturas, partículas y textos. Los mundos que lo tuvieran lo descartan al cargar. El Coloso Sin Rostro no cambia.
- **v65 — Talentos por datapack.** Se retira el piloto de la v55: `role/datapack/*`, los payloads
  `TalentCatalogPayload` y `TalentPurchasePayload`, la pantalla «Talentos del pack», el ejemplo `docs/examples/talentos-piloto`,
  sus pruebas y las siete claves de texto. El campo `datapack_ranks` deja de guardarse: las partidas antiguas lo
  ignoran y los puntos gastados en esas ramas vuelven a estar disponibles.

### Añadido
- **v67 — Tooltips de la pantalla de configuración.** Al pasar el ratón por el nombre de una opción se muestra su
  descripción y su valor por defecto (leído de `new AptitudesConfig()`, sin copiar cifras). La búsqueda de la pantalla
  también mira las descripciones. Las 192 opciones editables tienen texto (`config.aptitudes.field.<campo>`) en español
  e inglés; pt/fr/de se traducen en `tools/lang/config_catalog.py` (una fila por campo, que
  `gen_interface_lang.py` exige completa). Reglas puras en `config/ConfigTooltipRules`; prueba `ConfigTooltipRulesTest`, que
  exige una descripción en es/en para cada opción editable nueva. Sin opciones de configuración nuevas.
- **v67 (G1–G4) — Grimorio y bestiario de pergamino.** Diseño aprobado en `docs/V67_GRIMORIO_DISENO.md`.
  - **Bestiario solo del mod (G1):** el catálogo pasa de 57 a 13 entradas: Osario quebrado, Errante velado, Escorificador
    de hierro y Custodio de las Cuatro Llaves (nuevo en el bestiario), los 3 jefes animados, los 4 jefes propios, élite y
    campeón. Se retiran las criaturas y jefes de Minecraft y sus 34 consejos; los recuentos guardados de esas criaturas se
    descartan al cargar. Las entradas nuevas se añaden al final.
  - **Revelado progresivo (G1):** cada parte de la carta se ve con cierto número de muertes: 1 (nombre y modelo), 3
    (estadísticas), 5 (consejos y botín) y 10 (lore); los jefes, 1 / 1 / 1 / 2. Lógica pura en `BestiaryRules`
    (`Section`, `revealAt`, `revealed`, `killsMissing`).
  - **Carta de criatura (G2):** retrato con el modelo, sello de muertes y región, cinta con el nombre, estadísticas
    (leídas de los atributos de la criatura), consejos, botín y lore; las partes aún ocultas indican cuántas muertes
    faltan. Maqueta pura en `logic/GuideCardLayout`.
  - **Estilo de pergamino (G3):** `client/screen/GuideUi` dibuja la ventana, la hoja, el retrato, la cinta y los filetes
    con marco dorado en todas las páginas del libro. Son piezas **provisionales** (rellenos, sin texturas) hasta que
    llegue el arte (`docs/PROMPT_ARTE_GRIMORIO.md`).
  - **Textos (G4):** consejo del Custodio, lore de las 13 entradas (provisional hasta que lo defina la sesión narrativa),
    pistas de revelado y títulos de sección, en los 5 idiomas.
  - **Pruebas:** `BestiaryRulesTest` actualizada, `BestiaryRevealRulesTest` y `GuideCardLayoutTest`.
- **v67 (F7) — 30 habilidades nuevas: Bardo, Brujo abisal y Domador.** Con esta tanda los 20 roles tienen sus 10
  habilidades nuevas (5 pasivas y 5 activas) en Talentos, Veterano y Ascenso; diseño aprobado en
  `docs/V67_F7_DISENO.md`.
  - **Bardo:** Armonía de grupo, Estribillo pegadizo, Nota cortante, Arrullo, Coro, Estruendo, Pulso del compás, Marcha
    de victoria, Contrapunto y Gran final.
  - **Brujo abisal:** Sed de maldiciones, Sacrificio de sangre, Mal de ojo, Cadenas de sombra, Ansia de alma, Nube de
    pestilencia, Desesperación, Forma demoníaca, Cosecha oscura y Fosa abisal.
  - **Domador:** Pelaje denso, Frenesí de caza, Convocar a la manada, Zarpazos coordinados, Cuidado veterano, Manto
    protector, Olfato de la manada, Furia animal, Vínculo de sangre y Llamada del rey.
  - **Código:** `BardKit`, `WarlockKit` y `TamerKit` con sus reglas puras (`*Rules`), enganchados solo en
    `ability/ExtraKits`; sin ganchos nuevos en el resto del juego. El Domador usa las mascotas que ya consulta el rol
    (`NewRoles.pets`).
  - **Textos:** 60 claves nuevas en los 5 idiomas; iconos provisionales con objetos vanilla y encargo de arte en
    `docs/PROMPT_ARTE_ICONOS_F7.md`. Sin opciones de configuración nuevas (usa `extraSkillDamageScale`).
  - **Pruebas:** `BardRulesTest`, `WarlockRulesTest`, `TamerRulesTest` y `RoleExtrasTest` ampliada a los veinte roles.
  - **Diferencias con el diseño aprobado:** ver §6 de `docs/V67_F7_DISENO.md` (por ejemplo, Sacrificio de sangre exige
    tener Corrupción).
- **v67 (F6) — 40 habilidades nuevas: Cambiaformas, Mago pistolero, Invocador de armas y Cazador.** Cada rol tiene 10
  (5 pasivas y 5 activas) en Talentos, Veterano y Ascenso, igual que en F2–F5; diseño aprobado en
  `docs/V67_F6_DISENO.md`.
  - **Cambiaformas:** Metabolismo animal, Sangre fría animal, Mordisco salvaje, Cambio relámpago, Piel de repuesto,
    Zarpazo múltiple, Presa fácil, Furia de la bestia, Tercer cambio y Estampida primigenia.
  - **Mago pistolero:** Manos firmes, Cabeza fría, Bala aturdidora, Granada de pólvora, Presión, Disparo a través,
    Sin remordimientos, Doble pistola, Pulso de tirador y Ejecución.
  - **Invocador de armas:** Espadas afiladas, Equilibrio, Espada boomerang, Muro de espadas, Hoja de repuesto, Danza de
    acero, Filo perfecto, Armería viva, Eco de acero y Juicio de acero.
  - **Cazador:** Mira certera, Presa herida, Red de caza, Flecha explosiva, Trampero experto, Disparo en abanico,
    Cazador paciente, Vista de halcón, Botín de caza y Cacería final.
  - **Código:** `ShapeshifterKit`, `GunslingerKit`, `WeaponSummonerKit` y `HunterKit` con sus reglas puras (`*Rules`),
    enganchados en `ability/ExtraKits`. Estos roles ya tenían su estado en `NewRoles` (espadas flotantes, marcas,
    tambor), así que se añadieron accesores (`bladeCount`, `isMarkedBy`, `markTarget`…) y ganchos de una línea en
    `NewRoles` (daño de espadas, tope y ritmo de espadas, Eco de acero, duración de trampas y bala explosiva).
  - **Textos:** 80 claves nuevas en los 5 idiomas; iconos provisionales con objetos vanilla y encargo de arte en
    `docs/PROMPT_ARTE_ICONOS_F6.md`. Sin opciones de configuración nuevas (usa `extraSkillDamageScale`).
  - **Pruebas:** `ShapeshifterRulesTest`, `GunslingerRulesTest`, `WeaponSummonerRulesTest`, `HunterRulesTest` y
    `RoleExtrasTest` ampliada a los diecisiete roles con datos.
  - **Diferencias con el diseño aprobado:** ver §7 de `docs/V67_F6_DISENO.md` (por ejemplo, Juicio de acero hace 6 de
    daño por espada y Botín de caza da experiencia).
- **v67 (F5) — 40 habilidades nuevas: Druida, Mercader táctico, Monje y Chamán.** Cada rol tiene 10 (5 pasivas y 5
  activas) en Talentos, Veterano y Ascenso, igual que en F2–F4; diseño aprobado en `docs/V67_F5_DISENO.md`.
  - **Druida:** Hierba alta, Zarpas desgarradoras, Látigo de lianas, Rebrote, Letargo, Rugido del oso, Roble firme,
    Forma de huargo, Flujo estacional y Despertar del bosque.
  - **Mercader táctico:** Monedero, Dividendos, Moneda rebotona, Subasta, Crédito, Caravana, Libro mayor, Inversión,
    Cacería de recompensas y Gran liquidación.
  - **Monje:** Manos vacías, Combinación, Patada giratoria, Onda de chi, Cuerpo sereno, Palma explosiva, Punto de
    presión, Postura del tigre, Eco de puño y Palma del vacío.
  - **Chamán:** Cambio de marea, Eco del elemento, Lanza elemental, Muro elemental, Reacción en cadena, Tótem elemental,
    Fusión estable, Forma elemental, Armonía elemental y Elementos desatados.
  - **Código:** `DruidKit`, `MerchantKit`, `MonkKit` y `ElementalistKit` con sus reglas puras (`*Rules`), enganchados solo
    en `ability/ExtraKits`. Sin ganchos nuevos en el resto del juego, salvo uno: Monedero y Crédito del Mercader se
    enganchan en `AbilitiesExtra.consume` (y `Abilities.consumeOne` lo usa), el único sitio donde las activas gastan
    esmeraldas. El Chamán aplica los efectos de sus 14 elementos con un conmutador propio (`applyElement`).
  - **Textos:** 80 claves nuevas en los 5 idiomas; iconos provisionales con objetos vanilla y encargo de arte en
    `docs/PROMPT_ARTE_ICONOS_F5.md`. Sin opciones de configuración nuevas (usa `extraSkillDamageScale`).
  - **Pruebas:** `DruidRulesTest`, `MerchantRulesTest`, `MonkRulesTest`, `ElementalistRulesTest` y `RoleExtrasTest`
    ampliada a los trece roles con datos.
  - **Diferencias con el diseño aprobado:** ver §7 de `docs/V67_F5_DISENO.md` (por ejemplo, Reacción en cadena y Fusión
    estable se ajustan porque las fusiones del Chamán son instantáneas y no cuestan maná).
- **v67 (F4) — 40 habilidades nuevas: Lancero, Espadachín, Paladín y Nigromante.** Cada rol tiene 10 (5 pasivas y 5
  activas) en Talentos, Veterano y Ascenso, igual que en F2 y F3; diseño aprobado en `docs/V67_F4_DISENO.md`.
  - **Lancero:** Mantener la distancia, Punta clavada, Jabalina, Muro de picas, Ensartar, Abanico de picas, Primer
    contacto, Lanza ancestral, Doble estocada y Ráfaga de jabalinas.
  - **Espadachín:** Duelo, Filo penetrante, Tajo ascendente, Molinete, Racha de victorias, Salto de espadachín, Voluntad
    de acero, Estado de flujo, Desenvainado y Corte final.
  - **Paladín:** Fe contra la oscuridad, Triunfo compartido, Rayo de luz, Golpe de escudo, Oración, Muro de luz, Vínculo
    de escudo, Estandarte sagrado, Ira justa y Columna de luz.
  - **Nigromante:** Orden de ataque, Banquete, Mano de huesos, Sacrificio, Aura putrefacta, Tierra maldita, Resurgir,
    Frenesí necrótico, Vínculo de huesos y Tormenta de almas.
  - **Código:** un kit por rol (`LancerKit`, `SwordsmanKit`, `PaladinKit`, `NecromancerKit`) con sus reglas puras
    (`*Rules`), enganchados solo en `ability/ExtraKits`. Tres ganchos nuevos: muertes causadas por esbirros
    (`RoleEvents`, `ExtraKits.onMinionKill`), daño recibido por esbirros (`RolePassives`, `ExtraKits.minionIncoming`) y
    daño posterior al golpe con el objetivo (`ExtraKits.afterOutgoing`); Voluntad de acero y Resurgir pueden anular un
    golpe mortal.
  - **Textos:** 80 claves nuevas en los 5 idiomas; iconos provisionales con objetos vanilla y encargo de arte en
    `docs/PROMPT_ARTE_ICONOS_F4.md`. Sin opciones de configuración nuevas (usa `extraSkillDamageScale`).
  - **Pruebas:** `LancerRulesTest`, `SwordsmanRulesTest`, `PaladinRulesTest`, `NecromancerRulesTest` y `RoleExtrasTest`
    ampliada a los nueve roles con datos.
  - **Diferencias con el diseño aprobado:** ver §7 de `docs/V67_F4_DISENO.md` (por ejemplo, el aturdimiento y la mano
    de huesos se implementan con lentitud máxima, y Ira justa se carga por porcentaje de vida perdida).
- **v67 (F3) — 40 habilidades nuevas: Mago, Asesino, Herbolista e Ingeniero.** Cada rol tiene 10 (5 pasivas y 5 activas)
  repartidas en Talentos, Veterano y Ascenso, como el Bersérker; diseño aprobado en `docs/V67_F3_DISENO.md`.
  - **Mago:** Plenitud arcana, Escarcha latente, Rayo encadenado, Escudo especular, Concatenación, Tormenta de granizo,
    Reserva de emergencia, Forma de arcano puro, Maná cristalizado y Nova estelar.
  - **Asesino:** Punto débil, Eslabón, Humo cegador, Corte relámpago, Sombra persistente, Cadena de sombras, Veneno
    concentrado, Velo de muerte, Cosecha silenciosa y Noche eterna.
  - **Herbolista:** Primavera, Polinización, Semilla explosiva, Raíz curativa, Corteza viva, Plaga de langostas,
    Antídoto universal, Floración colosal, Raíz profunda y Lluvia de semillas vivas.
  - **Ingeniero:** Aislante, Reciclaje, Mina de proximidad, Dron de apoyo, Calor residual, Domo protector, Modo ahorro,
    Exotraje, Cadena de montaje y Torre Tesla.
  - **Código:** un kit por rol (`MageKit`, `AssassinKit`, `HerbalistKit`, `EngineerKit`) con sus reglas puras
    (`*Rules`) y un único punto de enganche, `ability/ExtraKits`, que sustituye al cableado directo del Bersérker.
    Nuevas utilidades: `CooldownBook.reduce` y `AbilityManager.reduceCooldown` (recortar una espera y avisar al HUD).
    Concatenación y Forma de arcano puro tocan el coste de maná (`AbilityManager`); Calor residual engancha el fin de
    Sobrecarga.
  - **Textos:** 80 claves nuevas en los 5 idiomas; iconos provisionales con objetos vanilla y encargo de arte en
    `docs/PROMPT_ARTE_ICONOS_F3.md`. Sin opciones de configuración nuevas (usa `extraSkillDamageScale`).
  - **Pruebas:** `MageRulesTest`, `AssassinRulesTest`, `HerbalistRulesTest`, `EngineerRulesTest`,
    `CooldownBookReduceTest` y `RoleExtrasTest` ampliada a los cinco roles con datos.
  - **Diferencias con el diseño aprobado:** ver §7 de `docs/V67_F3_DISENO.md` (por ejemplo, Reciclaje no cuenta las
    muertes de la torreta).
- **T4 de la cadena narrativa — llaves y cámaras (T4a y T4b).** El Custodio del templo nuevo suelta ahora **cuatro
  llaves a la vez** (`custodian_key_copper`, `_iron`, `_gold` y `_diamond`), además de la llave del Relicario. Cada llave lleva
  el templo del que procede y abre solo la **puerta de cámara** de su metal (`chamber_door_<metal>`), y solo con el Custodio
  vencido; la llave se consume. Reglas puras en `temple/TempleKeyRules` (`TempleKeyRulesTest`); el sello guarda las puertas y
  las cámaras abiertas con campos al final del NBT. Texturas generadas, textos en cinco idiomas y `ChamberKeyResourcesTest`.
  **T4b:** el Templo del Custodio incluye ya **cuatro cámaras de recompensa** (cobre y diamante a los lados de la cámara
  del Custodio, hierro y oro tras su muro norte), cada una tras su puerta de 1×2 y con un cofre con la tabla de botín de
  su metal (`loot_table/chests/custodian_<metal>.json`: objetos vanilla, bloques de minerales, manzanas doradas, y objetos
  del mod; la de diamante es la más rica y albergará el Behelit en T5). El Relicario con el Vaso de vida se mantiene y
  los dos cofres antiguos se sustituyen por las cámaras. `CustodianTempleLayout` (puro) y sus pruebas cubren que cada
  cámara es inaccesible hasta abrir su puerta. Valores del botín provisionales en `docs/BALANCE.md`.
- **T3 de la cadena narrativa — Templo del Custodio (T3a a T3d).** Base del flujo nuevo: la **Puerta del
  Custodio** (`aptitudes:custodian_door`, irrompible) solo cede al **Ancla del Velo**, que se consume al abrirla, y
  únicamente cuando el puzle está resuelto. El controlador del sello (`TempleSealBlockEntity`) gana una distribución
  nueva (`layout = 1`) con las fases Autómata → puzle → escalera → puerta → Custodio (`temple/TempleFlowRules`, puro,
  con `TempleFlowRulesTest`); los templos antiguos leen `layout = 0` y conservan su comportamiento exacto. Textura
  nueva con `tools/textures/gen_temple_blocks.py`, textos en cinco idiomas y `CustodianDoorResourcesTest`. La
  **T3b:** `world/CustodianTempleFeature` y `temple/CustodianTempleLayout` (pura, con
  `CustodianTempleLayoutTest`): templo de 31×31 en dos niveles con casco macizo bajo tierra, atrio, sala del puzle con
  trampilla, escalera, antesala, Puerta del Custodio y cámara con el Relicario. Registrado como `aptitudes:custodian_temple`
  pero **todavía no se genera solo**. **T3c:** el **Autómata Antiguo** duerme en el atrio y despierta al cruzar el umbral (con +25 % de vida por anillo
  de Amenaza); hasta que cae, el puzle no responde. Se protege contra duplicados al recargar el chunk. El cambio de
  generación (T3d): **los chunks nuevos generan ya el Templo del Custodio** en lugar del templo sellado antiguo (**1 de cada 120
  chunks**; el templo antiguo era 1 de cada 400, y la subida compensa que ahora cada templo solo se completa una vez). Los templos antiguos de mundos existentes siguen funcionando igual y su feature
  sigue registrado. La regeneración de templos (`TempleRecurrenceRules`) sigue **sin estar conectada al juego**. Diseño: `docs/lore/11_DISENO_T3_TEMPLO.md`.
- **T2 de la cadena narrativa — materiales de la Niebla.** El **Osario Quebrado** suelta ahora el **Núcleo del Osario**
  (85 % al matarlo un jugador, solo si nació en la Niebla de almas). Con tres Jirones de Velo Espectral, dos Núcleos, tres
  Fragmentos de alma y un diamante se fabrica en la Mesa del gremio el **Ancla del Velo**, el objeto que abrirá la puerta de
  la sala del Custodio (T3; hasta entonces no hace nada). Objetos nuevos `aptitudes:nucleo_osario` y
  `aptitudes:ancla_del_velo` (nombres elegidos por el redactor, cambiables antes de publicar), con texturas generadas
  (`tools/textures/gen_items.py`, plantilla `anchor`), textos en cinco idiomas y el botín informativo del bestiario al día.
  Prueba `world/VeilAnchorResourcesTest`. Valores provisionales en `docs/BALANCE.md`.
- **T1 de la cadena narrativa — eventos por activación.** La **Niebla de almas** ya no sale por calendario: la inicia
  un jugador con Mayús + clic derecho sobre el aldeano del gremio, afecta a todo el mundo, dura un día de Minecraft
  (24 000 ticks) y tiene 10 días de espera; en espera, el aldeano dice «los muertos se han ido, pero volverán». La
  **Lluvia de brasas** empieza al encender un portal al Nether en el Overworld, con 5 días de espera. El calendario
  rotativo solo programa ya el Eclipse. Campos nuevos: `fogCooldownDays`, `fogDurationTicks` y
  `emberRainCooldownDays` (los pesos `worldEventWeightSoulFog` y `worldEventWeightEmberRain` solo las desactivan con
  0). Lógica pura en `event/EventTriggerRules` con `EventTriggerRulesTest` y `EventTriggerConfigValidationTest`;
  estado en `WorldEventState` (`last_fog_start`, `last_ember_start`). Sin mixins: el portal se detecta con
  `UseBlockCallback`. El texto de fin de la Niebla ya no dice «con el alba». Diseño: `docs/lore/09_CADENA_DE_PROGRESION.md`.
- **v67 (F2) — 10 habilidades nuevas del Bersérker.**
  - **Talentos:** Cicatrices (los golpes fuertes reducen el daño siguiente), Sangre hirviente (bajo la mitad de vida,
    tus golpes queman), Hacha arrojadiza (atraviesa, desangra y vuelve) y Cadena de sangre (arrastra al enemigo y
    carga el siguiente golpe).
  - **Veterano (nueva sección, niveles 34–38):** Rugido intimidante, Tajos desgarradores (sangrado acumulable) y
    Juramento de sangre (Furia más larga y con robo de vida a cambio de vida).
  - **Ascenso (nueva sección, exige Maestro, niveles 42–48):** Avatar de la guerra (más grande y fuerte, sin empuje
    ni Lentitud), Eco de batalla (onda tras Torbellino o Tajo sísmico) y Ragnarök (salto y fisura ardiente).
  - Opción `extraSkillDamageScale` para el daño de las habilidades nuevas. Textos en los 5 idiomas. Iconos
    provisionales con objetos vanilla; encargo de arte en `docs/PROMPT_ARTE_ICONOS_BERSERKER.md`.
  - Equipamiento de activas con 4 bits por ranura (hasta 16 activas por rol); los formatos guardados anteriores se
    siguen leyendo.
  - Pruebas: `BerserkerRulesTest`, `RoleExtrasTest`, `LoadoutCodecV4Test` y dos casos nuevos en `UnifiedTreeLayoutTest`.
- **v67 (F1) — Árbol de habilidades unificado.**
  - **Un solo lienzo** en la pantalla de roles (J), con el kit «Berserker»: Talentos, Sendas (tres columnas S1–S7 con
    los conectores del kit, bifurcación y unión), Maestro, Definitivo y Maestría, cada sección con su cabecera.
  - **Pestañas como accesos directos:** Talentos, Sendas, Maestro y Definitivo llevan a su sección y se resaltan
    según la sección visible. Hay un minimapa lateral para saltar entre secciones.
  - **Navegación:** la rueda desplaza el árbol y Ctrl + rueda hace zoom.
  - **Confirmaciones:** aprender la primera senda o una rama de la bifurcación pide confirmación, como en la vista
    anterior.
  - **Botón «Reiniciar»** en el pie de la pantalla (antes solo estaba en la vista de sendas).
  - **Geometría pura con pruebas:** `logic/UnifiedTreeLayout`. Las secciones Veterano y Ascenso están preparadas y
    aparecerán cuando tengan habilidades (F2 en adelante).
  - **Textos nuevos** en los 5 idiomas.
  - **Puntos de árbol:** al evolucionar, Maestro da 15 (antes 10) y Definitivo 10 (antes 5): 76 puntos a nivel 50 con
    las dos evoluciones (antes 66). Los archivos de configuración con los valores antiguos por defecto se migran solos
    (`ConfigMigration`, revisión 67); un valor elegido a mano se respeta. Detalle en `docs/BALANCE.md`.

  Sin validar en partida.
- **v66 — Fichas de categoría con emblema (pantalla de roles).** Las cinco fichas pasan a ser emblemas detallados
  (espada y hacha, estrella arcana, luna y daga, escudo con brote, engranaje y martillo) con marco de remaches y tres
  estados: normal, hover (nuevo) y activa. Se dibujan a doble densidad: piezas de 48×32 en el hueco de 24×16, nítidas a
  escala de interfaz 2 y 4. De las tres versiones recibidas se eligió la más legible a tamaño real.
  `gen_roles_ui.py` las valida sin la rejilla de 2×2 y con un máximo de 48 colores. Encargo en
  `docs/PROMPT_ARTE_FICHAS_CATEGORIA.md`. Sin validar en partida.
- **v66 — Correcciones tras la prueba en partida (interfaz y HUD).**
  - **HUD:** se quita la barra de vida de arriba a la izquierda (duplicaba los corazones). El aguante, los recursos de
    rol y el elemento activo pasan a un bloque de píldoras finas sobre la barra de hambre, de su mismo ancho y por
    encima de las burbujas de aire. La opción `soulsBars` se llama ahora «Barras de estado».
  - **Esfera de maná:** pasa a 14×14 (la de 28 a la mitad, exacta en píxel), con el maná actual dentro y sin texto al
    lado.
  - **Barra de jefes:** usa el panel y el canal del kit de K y una barra de brasa derivada de la de XP
    (`gen_k_ui.py`, pieza `barras/vida_jefe.png`).
  - **Ficha de detalle del árbol:** zona de lectura dentro del marco de piedra; los botones Equipar usan el kit.
  - **Pantalla K:** coste sin cortar, punteado de las cabeceras tras el título, textos de la ficha y de las
    estadísticas dentro de sus paneles, hitos en columna fija y pasivas que se reducen hasta el 75 % antes de cortarse.
  - **Talentos, Maestro y Definitivo:** panel de piedra, marcos de nodo del kit por categoría, conectores de 2 px en la
    paleta del kit, títulos de carril sobre placa y filete con rombo; la vista y la ficha quedan dentro del marco.
  - **Configuración del HUD:** panel, pestañas y botones del kit de K; interruptores encendidos y apagados con piezas
    distintas.
  - **Arte por encargar:** emblemas de categoría (`docs/PROMPT_ARTE_FICHAS_CATEGORIA.md`).

  Sin validar en partida.
- **v66 — Árbol redistribuido con los conectores del kit «Berserker».** Los escalones pasan a estar cada 32 px (nodo de
  24 + 8 px de hueco) y los conectores del kit sustituyen a las líneas de 2 px: verticales entre S1–S4 y S6–S7,
  bifurcación de S4 a S5x/S5y (las opciones se separan a ±22 px para caer bajo las patas de la pieza) y unión de S5 en
  S6 (la bifurcación volteada, generada por `gen_tree_ui.py`). Cada tramo se enciende si el escalón al que lleva está
  aprendido; en la bifurcación y la unión, solo la mitad de la rama elegida. Los engarces de la pieza quedan ocultos
  tras los nodos. La ventana mide 344 px de alto (240 del panel + cuatro hiladas de 26 px: cabe sin desplazar a escala
  3 en 1080p) y el relleno vertical del panel usa una franja múltiplo de la hilada para no descuadrar las juntas. Nuevas
  pruebas en `TreeScreenLayoutTest` (alineación de conectores con los centros de los nodos, engarces ocultos,
  bifurcación dentro de su columna, fase del ladrillo). Sin validar en partida.
- **v66 — Pantalla de roles (J) con el kit «fantasía oscura v2».** Botones largos (normal, pulsado y desactivado) en
  todas las acciones, pestañas Talentos/Sendas/Maestro/Definitivo en tres estados, filas de la lista de roles (la
  seleccionada con realce dorado; el icono y el nombre se apartan 4 px), fichas de las cinco categorías por color (el
  nombre sigue en el tooltip: la abreviatura no cabía en el hueco de 6 px), filete con rombo central en las cabeceras
  y franja bajo el título. Todas las piezas son 9-slice con bordes de 6 px y tramos repetidos (reutiliza
  `KScreenLayout.tiles`, con pruebas); el rombo del filete se dibuja aparte para no deformarse. Arte fuente en
  `tools/textures/source/ui/roles/`; generador `tools/textures/gen_roles_ui.py` (admite `--check`). Distribución,
  controles y validaciones del servidor sin cambios; sin las piezas se usa el dibujo anterior. La vista de sendas de
  respaldo (`PathsScreen`) conserva sus pestañas. Sin validar en partida.
- **v66 — Kit «Berserker» en la pantalla del árbol.** Sustituye al kit anterior (salvo los marcos de nodo, que se
  conservan): panel de piedra con grietas y remaches, ficha de detalle, cabeceras de Sangre, Acero y Trueno, etiquetas
  S1–S7, habilidad definitiva, barra de maestría de 20 casillas (320×18) y botones Equipar (antes «genérico»),
  Reiniciar y Cerrar, los tres con icono a la izquierda. Los paneles se estiran desde el centro: cada mitad queda anclada
  a su borde y el hueco se rellena con la franja anterior al centro, más allá de los adornos (40 px), para que las
  grietas no se repitan (`TreeScreenLayout.anchoredTiles`, con pruebas). La maestría baja a su propia fila bajo los
  botones, sin solaparse en ningún ancho. Sin validar en partida.
- **v66 — Pantalla K con la dirección de arte.** Atributos y Habilidades usan el kit de 34 piezas
  (`docs/PROMPT_ARTE_PANTALLA_K.md`): panel principal (o de Hoguera, con su emblema en la cabecera), pestañas en tres
  estados ajustadas al texto, columnas hundidas, ficha de detalle, filas de atributo y flechas de reparto, cabeceras de
  sección, botones de confirmar/deshacer/cerrar, y tarjetas de habilidad en cuatro estados (normal, hover, máxima y
  recién subida, que parpadea) con hitos y barra de XP recortada por el progreso. Se conservan la ventana de 430×262,
  las 10 tarjetas en 5 × 2, las pestañas, los controles y todas las validaciones del servidor. Los paneles son 9-slice
  con esquinas de 12 px y las pestañas y botones repiten su tramo central (nunca se estiran). Geometría pura con
  pruebas (`logic/KScreenLayout`); arte fuente en `tools/textures/source/ui/k/`; generador `tools/textures/gen_k_ui.py`
  (admite `--check`). Si el paquete de recursos no trae las piezas, se usa el dibujo anterior. Sin validar en partida.
- **v66 — Pantalla del árbol de habilidades con la nueva dirección de arte.** `TreeScreen` muestra las tres sendas del rol en
  columnas con sus siete escalones (S5 con las dos opciones de la bifurcación), cabecera con icono, nivel, puntos y experiencia,
  barra de maestría de 20 gemas, habilidad definitiva y ficha del escalón elegido, con paneles 9-slice, cabeceras de senda,
  marcos de nodo por categoría y estado (bloqueado, disponible, comprado, elegido y descartado), etiquetas S1–S7 y botones del
  kit. Aprender, la confirmación de senda y de rama, y las ranuras de equipar usan el mismo flujo y las mismas validaciones del
  servidor que antes. La geometría es una clase pura con pruebas (`logic/TreeScreenLayout`). Arte fuente en
  `tools/textures/source/ui/`; generador `tools/textures/gen_tree_ui.py` (admite `--check`). Con `newTreeScreen = false` en
  `aptitudes-client.json`, o si el paquete de recursos no trae las piezas, se usa la vista de sendas anterior. Incluye el
  botón «Reiniciar»: devuelve todos los puntos del árbol del rol a cambio de niveles de experiencia de Minecraft
  (`treeRespecEnabled`, `treeRespecLevelsBase`, `treeRespecLevelsPerPoint`, `treeRespecLevelsMax`; el modo creativo no paga).
  El coste se calcula con `role/RespecRules` (pura, con pruebas); el servidor lo valida y lo cobra
  (`RoleActionPayload.RESPEC_TREE`, con límite de frecuencia), y el cliente solo muestra el coste y pide confirmación. El
  nivel y la evolución del rol no cambian. Coste por defecto aprobado por el autor: 20 niveles fijos (base 20, 0 por punto,
  máximo 20), sea cual sea el número de puntos gastados. Sin validar en partida.
- **v66 — Ajustes visuales tras la prueba en partida (árbol, Maestro y Definitivo).** Los nodos bloqueados del árbol enseñan su
  icono atenuado con un candado pequeño (el candado del marco lo tapaba), los nombres largos de las sendas se parten en dos
  líneas en vez de cortarse, el texto de «Reiniciar» y «Volver» ya no pisa el icono del botón y el texto desactivado se lee
  mejor. En `RolesScreen`, las pestañas Maestro y Definitivo reparten las mejoras a distancia fija y centradas, con más zoom
  (medios pasos para conservar el píxel). Sin validar en partida.
- **v66 — HUD: marcos de las casillas de habilidad.** Cada casilla de la barra de habilidades usa un marco de la nueva
  dirección de arte según la categoría del rol (marcial, arcano, sombra, guardián u oficio) y su estado: lista, en espera,
  sin energía, seleccionada al lanzar y definitiva. 20×20 px, el tamaño actual de la casilla, así que la disposición no
  cambia. Arte fuente en `tools/textures/source/hud/casillas/` (ilustraciones suaves de 44×44, no pixel art con rejilla);
  generador `tools/textures/gen_hud_sprites.py` (admite `--check`). Si el paquete de recursos no trae el marco, o la
  casilla está vacía, se mantiene el dibujo anterior. Sin validar en partida.
- **v66 — HUD: esfera de maná.** El maná se muestra con una esfera de 28×28 px junto a la hotbar (a la izquierda, donde
  estaba la barra) que se llena de forma continua; el texto «Maná a/b» queda a su izquierda. Sustituye solo a la barra o
  píldora de maná, en el modo clásico y en el de barras Souls: la vida y el hambre no cambian. Sin el sprite se mantiene
  la barra anterior. Pendiente de la misma entrega: barras de experiencia y de jefe, indicadores de combo y trance y
  avisos de evento. Sin validar en partida.
- **v66 — Iconos de rol de la dirección de arte.** Los 20 roles usan los iconos de la nueva dirección de arte en la pantalla
  de roles, las sendas, el grimorio y el HUD (la insignia principal): 16×16 para el tamaño del árbol y 32×32 para usos
  grandes. Arte fuente en `tools/textures/source/roles/`; generador `tools/textures/gen_role_icons.py` (admite `--check`).
  Si el paquete de recursos no trae el icono, se usa el sello anterior. Los tooltips y las insignias de firma y definitiva
  siguen con los sellos anteriores. Sin validar en partida.
- **v65 — Tablón por niveles.** Los contratos de Oficial y Veterano pagan más esmeraldas, fragmentos y más vales. Tres
  encargos nuevos: caza en el Nether, criaturas nuevas (Osario, Errante, Escorificador y Custodio) y expedición. Sin
  validar en partida.
- **v65 — Enemigos nuevos.** El Errante Velado aparece en la Niebla de almas (10 % de las apariciones, junto al
  Osario Quebrado con otro 10 %) y tiene huevo de aparición y entrada en el bestiario. El Custodio de las Cuatro
  Llaves sustituye al guardián vanilla de los templos sellados. El generador conserva los recursos del Custodio
  y deja fuera los del Errante, que se mantienen en su proyecto independiente de Blockbench.
- **v65 — Errante Velado.** Modelo y atlas de 256 × 256, seis animaciones, siete sonidos originales y Rasgado
  Espectral con aviso visible, daño en arco y Debilidad I. Los Errantes de la Niebla se retiran por turnos al
  cerrar el evento. Las muertes válidas dan una tirada por un Jirón de Velo Espectral.
- **v65 — Rediseño de jefes (hoja de arte).** El Coloso Sin Rostro tiene una caja de colisión de 3,8 bloques de alto y adopta netherita,
  pizarra y energía roja. El Guardián Desmontado tiene escudo carmesí con cruz dorada y cuerpo de piedra lisa. El
  Autómata Antiguo usa piedra tallada, bronce, cobre, ojo ámbar y dos esferas auxiliares. La esfera del Autómata tiene
  sprite propio: bronce y núcleo ámbar, y cian al ser devuelta (indicador de aturdimiento). Sin validar en partida.
- **v65 — Coloso Sin Rostro reconstruido.** Modelo de Blockbench de 3,4 bloques visuales con espadón y capa
  articulados, siete animaciones y dos atlas pintados de 512 × 512. La armadura agrietada y su emisión se
  seleccionan según la fase persistente del servidor. Conserva su caja de colisión y sus ataques.
- **v65 — Trance de combate (F2; valores ajustados, ver «Cambiado»).** La sintonía se llena con golpes críticos a criaturas (+10) y con habilidades (+15).
  Al llegar a 100 se entra en trance durante 10 s con +20 % de daño saliente. Se muestra en la barra de acción. Sin
  validar en partida.
- **v65 — Pedidos del gremio (F4, servidor; retirado, ver «Cambiado»).** Estado por mundo (`OrderBookState`), acciones de servidor (`OrderBook`:
  publicar, entregar, recoger y cancelar) y reglas puras con pruebas (`OrderBookRules`).
- **v65 — Pedidos del gremio (F4, pantalla; retirado, ver «Cambiado»).** El tablón tiene una página «Pedidos» con tres filas por página, botón
  de publicar con el objeto de la mano y selector de nivel. Entregar, recoger y cancelar pasan por el servidor
  (`OrderViewPayload`, `OrderActionPayload`). La lista se pagina de tres en tres. Sin validar en partida.
- **v65 — Mancha de XP (F3).** Al volver a morir antes de recuperar la mancha, se pierde un 25 % y el resto se suma a
  la nueva mancha, en el lugar de la muerte. Antes se perdía entera. Sin validar en partida.
- **v65 — Expediciones de Amenaza (F5, primera parte).** La ficha de expedición inicia un recorrido de cuatro módulos
  (combate, élite, jefe, evento o recolección de fragmentos) dentro de 48 bloques, con límite de 15 minutos y
  recompensa provisional. Los miembros de la party en la zona comparten la expedición. La ficha está en la pestaña
  creativa. Cada expedición tiene dos de seis modificadores (niebla, lluvia de brasas, oleada élite, hambre, jefe
  aturdido, botín abundante). Sin validar en partida.

- **v65 — Escorificador de Hierro.** Nuevo modelo de Blockbench de 3,25 bloques de altura visual, rejilla de cinco
  barras, chimenea hueca y textura de 256×256. Usa los clips `idle`, `walk` y `slam`. Aparece en el Nether y en
  la Lluvia de brasas, con huevo y entrada en el bestiario. La sincronización visual de `slam` queda pendiente de
  validación en partida.
- **v65 — Huevos y Osario.** Los huevos del Osario Quebrado y del Errante Velado aparecen en la pestaña creativa de
  Aptitudes. El Osario emite ectoplasma y polvo de tierra alrededor de los pies. Sin validar en partida.

- **v65 — Fase 3 de los jefes.** El Guardián Desmontado acelera `volley` y `dive` (enfriamientos de 30 y 50 ticks).
  El Autómata Antiguo lanza dos esferas en abanico y su rayo barre un cono de 60°. Sin validar en partida.

- **v65 — Ruinas de batalla del Coloso.** Al invocar al Coloso con el sello, se levantan ocho columnas rotas (20 min) y
  una sala circular de 21 bloques y 4 bloques de alto que se cierra con niebla mientras se lucha dentro. Si el
  terreno no deja cerrarla, los participantes lo ven en el chat. Sin validar en partida.
- **v63 — Jefes animados.** El mod requiere ahora **GeckoLib 4.7.7**. Tres jefes animados: el Coloso Sin
  Rostro (tajo en arco, golpe descendente con onda y, con la armadura agrietada, embestida), el Guardián
  Desmontado (piezas que hay que romper en orden; con las tres caídas, el núcleo recibe más daño) y el
  Autómata Antiguo (esferas que se pueden devolver para aturdirlo, pisotón y, en fase 2, un rayo que se corta
  en los bloques). De momento se invocan con sus huevos; sus estructuras llegarán después. Tienen página en el
  bestiario.
- **v64 — Templos sellados y Vasos de vida.** Un templo de 15×15 aparece en el Mundo Normal con el
  aspecto y el puzle de su anillo de Amenaza: imita con las palancas las luces sobre la puerta sellada
  y, desde el anillo II, pisa las placas en el orden de sus velas. Al abrirse despierta el Guardián del
  templo, cuya llave abre el Relicario: cada jugador recibe un Vaso de vida (+1 corazón permanente,
  hasta 5, `lifeVesselMax`). Un vaso no se puede usar dos veces ni copiar. Dos logros nuevos.
- **v55 — Talentos por datapack (retirado en v65).** El pack de ejemplo añade Paso ligero y Paso firme al Espadachín.
  Con el pack activo, abre **Talentos del pack** desde J para consultar y aprender la rama con puntos
  del rol. Cada rango da +2 % de velocidad de movimiento, hasta +6 % entre ambos roles activos.
  Al retirar el pack o perder un requisito, recuperas los puntos de los rangos afectados.
- **v48 — Reforja y Templado.** Aplica Reserva o Impulso a una hoja o foco de evolución en la Mesa del
  gremio. Templa el arma hasta el rango II en la Hoguera con Corazones de campeón y Fragmentos de alma.
  Los talleres muestran el efecto actual, el resultado y los ingredientes requeridos antes de confirmar.
  El arma conserva su rango al cambiar de afijo y mantiene sus runas, núcleos y encantamientos.
- **v45 — Traducciones, T8 fase 1**: traducción inicial de interfaz y objetos a portugués de Brasil
  (`pt_br`), francés (`fr_fr`) y alemán (`de_de`), que conviene revisar con hablantes nativos.
  Cada idioma contiene las 3512 claves de inglés en el mismo orden: 1386 traducidas en esta fase;
  grimorio y nodos/sendas (2126 claves) conservan el inglés hasta las fases 2 y 3.
  Los rótulos de interfaz generados se mantienen en sus generadores. Nuevo comprobador de duplicados,
  claves, orden y marcadores de formato, con pruebas de errores y ejecución en GitHub Actions.
- **v45 — Traducciones, T8 fase 2**: traducción inicial de los 23 capítulos del grimorio a los tres
  idiomas, que conviene revisar con hablantes nativos. Incluye sendas, las diez piedras angulares,
  logros, contratos, eventos y alquimia; las recetas se consultan en el juego.
  Catálogo y generador reproducibles, con el párrafo de evolución en su generador original, comprobación
  de ancho con la fuente de Minecraft y pruebas de conservación de las demás traducciones.
  Acumulado: 1432 claves traducidas por idioma; los 2080 textos de nodos/sendas esperan la fase 3.
- **v45 — Traducciones, T8 fase 3**: traducción inicial de los nodos base, legendarios, evolucionados
  y sendas completas S1–S7 a portugués de Brasil, francés y alemán, que conviene revisar con hablantes
  nativos. Las 3512 claves de cada idioma están cubiertas, con el mismo orden y marcadores que el inglés.
  Los dos generadores originales incorporan los tres idiomas y `--check`; se comprueban los números,
  las bifurcaciones y las piedras angulares. Inglés y los siete archivos de español no cambian.
  El generador de evolución reconoce el párrafo vigente del grimorio y evita duplicar el antiguo al regenerar.

### Cambiado
- **v67 — Descripciones de habilidades en estilo llano (5 idiomas).** Primero qué hace, hablándole al jugador; las
  condiciones, con palabras; al final las cifras de cada rango («Rango 1 / 2 / 3: +2 % / +4 % / +6 %»). Se quitan las
  coletillas («Las sendas son exclusivas…», «Bifurcación…», «Potencia S4», «Se suma a las Sendas», «Los valores son los
  de la configuración por defecto», el prefijo «MECÁNICA:»). Abarca 300 nodos base (`tools/lang/base_desc.py`, nueva
  fuente única con `--apply` y `--check` en CI), 480 de senda, 200 de evolución y las 10 piedras angulares.
- **v67 — Versión según el número de commits.** `build.gradle` calcula la versión con `git rev-list --count HEAD`
  (123 → 1.2.3; 240 → 2.4.0). Sin historial (ZIP o clon superficial) usa `mod_version` de `gradle.properties`, que pasa
  a 2.4.0. El CI clona el historial completo (`fetch-depth: 0`).
- **v67 — Revisión de mixins.** Los 10 mixins coinciden con Yarn 1.21.1 (`docs/REVISION_MIXINS.md`). El dibujo de una
  forma (Cambiaformas) ya no cierra el juego si el renderizador de esa criatura falla: se registra una vez y se dibuja
  el jugador normal.
- **v65 — Ajustes tras la prueba en partida.** Se retira el sistema de pedidos del gremio (no encaja con un servidor de
  amigos). Los pasos del tutorial ya no dan esmeraldas. El trance va más lento: +5 crítico, +8 habilidad, 6 s y +10 % de
  daño por defecto. Las texturas de los jefes ya están en `main`.
- **v62 — Armas y objetos.** Las 40 armas de evolución y 12 armas de rol tienen volumen en la mano, en
  el suelo y en los marcos; el inventario conserva su icono plano. Las texturas ganan destellos en
  metales y gemas y veta en madera y cuero. Los tooltips muestran el sello del rol, el daño por
  segundo de las armas cuerpo a cuerpo, las cifras de los disparos y la rareza. Los objetos de rol
  comunes pasan a poco comunes (solo cambia el color del nombre).
- **v61 — Grimorio.** Nueva pestaña Bestiario: cada criatura o jefe abre su página al vencerla, con
  modelo, estadísticas, debilidades, consejos y botín; el grupo cercano también la desbloquea.
  Pestaña Progreso con logros, bestiario, jefes, escalones de senda y piedras angulares. Buscador
  global (capítulos, objetos, criaturas descubiertas y roles) y marcadores con ☆. En Sendas, cada rol
  muestra sus tres sendas con iconos y piedra angular. Con el grimorio en el inventario, U sobre un
  objeto de Aptitudes abre su ficha. Si hay un paso de tutorial pendiente, una pestaña lleva a su
  capítulo. Los capítulos estrenan ilustraciones de cabecera.
- **v60 — Arenas de jefe.** La niebla rodea al Centinela, al Oráculo y al Campeón en estructuras
  nuevas cuando entras a luchar. Al sellarse la arena suena un tema original. La niebla se retira
  al vencer al jefe o si no queda nadie combatiendo dentro.
- **v60 — Mejora de frascos.** Descansa en una Hoguera y abre Frascos. Usa Fragmentos de alma y
  un núcleo de jefe para añadir una carga y aumentar la recuperación de Estus o Éter. La mejora
  queda guardada en el propio frasco.
- **v59 — Editor del HUD.** Mayús + O ofrece tres disposiciones para la barra de habilidades y un
  modo minimalista. Las barras de vida, maná y XP y los avisos cambian con transiciones suaves.
  La tarjeta de XP se ilumina al subir de nivel. Puedes desactivar estas animaciones.
- **v59 — Barra de jefes.** Los jefes y campeones de Aptitudes comparten un panel centrado cerca de la
  parte inferior. Muestra su vida, la fase de los jefes y un recuento si hay más enemigos cerca.
- **v57 — Atlas y Sendas.** Las dos opciones de la bifurcación tienen filas separadas y el rango
  queda alineado a la derecha. La ficha envuelve los requisitos y el lienzo de Talentos despeja
  el fondo y usa conectores más finos.
- **v56 — Encuentros en estructuras.** Los jefes dan un segundo de aviso antes del golpe final.
  Sal del círculo del Centinela, cruza al centro seguro del anillo del Oráculo o esquiva de lado
  el cono del Campeón. Una pared sólida detiene el golpe.
- **v54 — Animaciones de lanzamiento.** Cinco remates 3D por categoría de rol, desde el tajo marcial
  hasta el engranaje de Oficio. Se ven en primera o tercera persona según el ángulo y también los
  ven los jugadores cercanos. El interruptor Animaciones 3D está en Mayús + O.
- **v53 — Atlas de talentos.** En J, abre Talentos, Sendas, Maestro o Definitivo desde la cabecera
  del rol. Los sellos, iconos y acentos identifican cada rol. La ficha muestra el rango y los
  requisitos del nodo seleccionado y el cursor revela la descripción completa.
  Los 20 roles tienen paleta y emblema propios en el atlas y en Sendas. Las pestañas distinguen
  selección y foco, y las de Sendas muestran el nombre completo al pasar el cursor.
- **v52 — Persecución del Eclipse.** Las criaturas del evento y su Heraldo buscan jugadores visibles
  a su alrededor. Si pierden de vista al objetivo, intentan llegar al último punto en el que lo vieron
  durante un máximo de seis segundos. Soborno y camuflaje siguen protegiendo al jugador.
- **v51 — Mesa y Tablón del gremio.** Separamos la cuadrícula, el resultado y el inventario de la Mesa.
  El Tablón muestra ofertas y contratos activos en columnas, con una fila de acciones por ficha.
  Al pasar el cursor se pueden leer el objetivo y la recompensa completos. El árbol usa un lienzo común e indica que se elige una senda.
- **v50 — HUD e iconos del árbol.** El árbol y la barra de habilidades comparten iconos propios.
  Los sellos identifican el rol, las activas muestran sus marcas y los nodos evolucionados distinguen
  Maestro y Definitivo. La barra separa piedras angulares y mecánicas, muestra teclas y costes con
  fondo de contraste y se ajusta al espacio disponible incluso al arrastrarla en Mayús + O.
- **v47 — Asalto del Eclipse, fase 1**: oleadas de 4 criaturas por jugador en Penumbra y 8 en Totalidad,
  con élites y campeones garantizados cuando sus probabilidades están activadas y hay espacio/presupuesto.
  Equipo completo visible en unidades de élite, sin soltarlo al morir; conservan los multiplicadores previos.
  Presupuestos compartidos por proximidad, tope por zona y por mundo, turnos rotativos y búsqueda del jugador.
  El Heraldo se organiza por encuentros próximos, incluso con grupos dispersos; al llegar al límite puede
  sustituir una unidad ordinaria sin botín. No aparece sobre el jugador si falta un emplazamiento seguro.
  Finalización protegida contra cobros repetidos, exclusión de creativo/espectador y recuento restaurado
  tras reiniciar. Siete opciones nuevas validadas y capítulo del grimorio actualizado en once idiomas.
- **v49 — Mesa del gremio y Hoguera.** La Mesa del gremio se fabrica en la mesa de trabajo y reúne
  el resto de las recetas de fabricación de Aptitudes, incluidas la Hoguera y el Grimorio. La Mesa
  estrena un panel 3×3 de madera, latón y jade. La Hoguera incorpora un brasero de piedra, llamas
  animadas y una cabecera propia al descansar. El grimorio indica qué mesa requiere cada receta.

### Corregido
- **Coloso Sin Rostro.** La caja mide 1,6 × 3,4 bloques y los ojos quedan a la altura del visor. El Coloso
  completa el recobro de sus ataques y mantiene la dirección anunciada. La embestida golpea por contacto
  durante el desplazamiento, y las paredes interrumpen los golpes.
- **v56 — Generación de jefes.** Torres, santuarios y campamentos guardan sus jefes con el terreno al
  generarse. Esto corrige el bloqueo que podía detener el mundo e impedir abrir o romper bloques.
- **v58 — Cambiaformas.** El murciélago bate las alas al verse en tercera persona. La gallina
  agita las alas al caer y el slime se estira durante el salto. El poder del murciélago da un
  vuelo corto que se dirige con la mirada.
- **Aldeano del gremio.** Un aldeano sin trabajo ahora se convierte en Maestro del gremio al encontrar una Mesa
  del gremio. Vanilla solo ofrece como puesto de trabajo los tipos de su etiqueta
  `minecraft:acquirable_job_site`; el mod la amplía con un dato de etiqueta, sin mixins.
- **Modelos de los jefes.** Los tres jefes tienen más piezas y detalle (placas, remaches, capa, púas,
  pistones, lente y cañón). La textura pasa a 256 px.

### Añadido (GEN-1, informe de generación)
- `/aptitudes worldgen report <radio>` (operador; de 16 a 100 000 bloques): por cada tipo de estructura ya generada alrededor de quien
  lo ejecuta, muestra el recuento, la distancia media a la vecina más cercana del mismo tipo y los percentiles 50 y 95 del tiempo de
  colocación. En el Templo del Custodio y las Tres Torres el tiempo es la suma de sus trozos. `StructureIndex` guarda los tiempos en un
  campo nuevo y opcional (`placement_times`); los índices anteriores se leen igual, sin tiempos. Cálculos en
  `world/WorldgenReportRules` (puro), con `WorldgenReportRulesTest` y `StructureIndexNbtTest`. **Sin probar en partida.**

### Mantenimiento (MEM-1, sinergias por senda)
- Borrados `SynergyRules.radiusModifierForPath` y `damageModifierForPath` y sus pruebas: devolvían siempre 1.0 y nada en el juego los
  llamaba. La sinergia de radio y daño por senda sigue igual (`PathSynergyRules`). Sin cambios en el juego.

### Cambiado
- La prueba de Maestro del Druida cuenta **árboles crecidos**, no brotes plantados: cada árbol que nace de un brote suyo suma 1
  (los gigantes de 2×2 suman 1). Plantar sigue dando XP. Los brotes pendientes se guardan con el mundo; si el dueño no está
  conectado, el árbol cuenta cuando vuelva. El progreso ya acumulado se conserva. Criar animales y usar el cayado cuentan igual
  que antes. Los brotes plantados antes de este cambio no cuentan.

### Cambiado (BES-1, revelado del bestiario por rareza)
- El revelado de las cartas del bestiario depende ahora de la rareza de la entrada (`BestiaryRules.Rarity`, `rarityOf`), no solo de su
  tipo. Muertes para ver identidad / estadísticas / consejos / lore: común 1/3/5/10, raro 1/2/3/5, guardián 1/1/1/2 y jefe excepcional
  1/1/1/1. El Custodio pasa a raro (el lore, de 10 a 5 muertes) y el Gran Osario Quebrado a excepcional; el resto de jefes siguen como
  guardianes y las demás criaturas como comunes. Las sobrecargas por tipo se conservan y `GuideScreen` usa las nuevas por entrada.
  Pruebas en `BestiaryRevealRulesTest`. **Sin probar en partida.**

### Cambiado (COOP-1, contribución en multijugador; decisión del autor)
- **Presencia:** la XP de grupo (y su bonificación), los contratos de caza, campamento y jefe y el bestiario solo cuentan para quien
  está en la misma dimensión y a 64 bloques o menos de la criatura (opción nueva `partyShareRange`; 0 = sin límite). Quien mata
  cuenta siempre. Antes la XP y los contratos llegaban a todo el grupo conectado.
- **Participación:** el trofeo del Gran Osario y los cofres y el logro de las Tres Torres exigen estar presente y aportar el 10 % de la
  vida del jefe (`osarioBossMinDamagePercent`) sumando daño, curación efectiva a otros participantes y golpes del jefe recibidos o
  bloqueados; las invocaciones solo suman si lo propio llega al 2 %. Siempre hay al menos un cofre en las Torres.
- Reglas puras en `logic/ContributionRules`. **Sin probar en partida.**

### Añadido (ENT-1, muñeco de entrenamiento, 2026-12-24)
- Objeto y entidad `aptitudes:training_dummy`: se fabrica en la Mesa del gremio (1 bloque de heno y 3 palos), se coloca con clic
  y se recoge golpeándolo agachado con la mano vacía. No se mueve, no ataca, no tiene armadura ni muere; `/kill` y el vacío sí lo
  eliminan.
- La barra de acción muestra a cada jugador su último golpe, su daño total y su DPS; la cuenta se reinicia tras 5 s sin golpes. El
  daño de invocaciones y mascotas cuenta para su dueño.
- Invocaciones, mascotas, dron y torre Tesla lo atacan solo si no hay un enemigo real. No admite Infestación ni se puede copiar
  con Espejo.
- Las habilidades lo tratan como enemigo, pero golpearlo no da XP, botín, avance de contratos, curas ni recurso de rol. Las
  excepciones están en «Límites conocidos» de `docs/superpowers/specs/2026-12-24-muneco-entrenamiento-design.md`.
- La regla de lectura tiene prueba (`DummyMeterRulesTest`). **Sin probar en partida.**

### Cambiado (arte: iconos de las armas de evolución más nítidos, 32×32)
- Los 20 iconos de las armas Maestro siguen en **32×32** (se probó 16×16 y el autor lo descartó). El arte fuente de 64×64 no cambia.
- La reducción toma un color existente por bloque (sin promediar), conserva las partes finas y limita la paleta a 40 tonos.
- **Sin probar en partida.** El Astrolabio del Ocaso sigue en 32×32 (no es un arma).

### Mantenimiento (guías para agentes: Claude Code y Codex)
- `AGENTS.md` pasa de 66 KiB a unos 11 KiB: Codex solo leía los primeros 32 KiB y no veía las reglas ni la política de Git.
- Nueve skills por área en `.agents/skills/` (copiadas en `.claude/skills/`); la tabla de sistemas, las pruebas y los pendientes
  se movieron sin reescribirlos a sus `references/`.
- `tools/agents/agent_docs.py` copia y comprueba las guías; el CI ejecuta `--check`.

### Añadido (ROL-1: recursos de nodos en el HUD; sin probar en partida)
- El HUD muestra contadores, bonos preparados, pasivas con recarga y los segundos de las formas y ventanas de los nodos
  de 14 roles. El Domador no guarda ningún estado que mostrar. Como mucho 3 por rol, además del recurso base.
- Los recursos base van primero; si la fila no cabe, continúa hacia arriba (antes se descartaba lo que sobraba) y suben
  los indicadores de piedra angular y sinergia. Solo visibilidad: no cambia ninguna cifra.

### Añadido (LOR-4: pistas parciales de las Crónicas de la cripta; sin probar en partida)
- Tras vencer al Custodio, las 4 entradas que exigen la cripta (Concilio, Concordia, Frontera Invisible y Permanencia)
  muestran su título y primer párrafo. El resto se revela al superar la cripta. No cuentan como leídas.

### Añadido (ECO-2, usos para sobrantes)
- La **Ficha de expedición** se fabrica en la Mesa del gremio (1 brújula, 2 fragmentos de alma y 2 papeles). Antes no tenía fuente.
- El **Damnorath** sale siempre, 1 por cofre, en el cofre de la cámara de diamante del Custodio (antes ≈10 %).
- Nuevo contrato **Entrega de sobrante** (Difícil o superior): pide 1 núcleo de jefe, Emblema de maestría, Plantilla de ascensión, Vale de
  armería o Cráneo del Gran Osario. Paga 10 esmeraldas y 6 fragmentos de alma, más XP de rol y reputación.
- Las ofertas del día pueden cambiar al actualizar; los contratos ya aceptados no cambian.
- Los contratos encadenados quedan fuera. **Sin probar en partida.**

### Añadido (ENT-1, armadura ajustable del muñeco, 2027-01-01)
- Clic derecho con la mano vacía alterna la armadura del muñeco entre 0, 10 y 20 puntos, para comparar el daño contra blancos
  blandos y duros. El valor se guarda con el muñeco y cambiarlo reinicia las cuentas. **Sin probar en partida.**

### Corregido (comprobaciones de texturas; no cambia nada en el juego)
- Los `--check` del atlas del árbol y de la niebla de arena fallaban aunque la imagen fuera idéntica: comparaban bytes y la
  compresión PNG depende de quien escribe el archivo. Ahora comparan píxeles.
- `gen_status_effects.py` no reproducía los iconos de maná, frenesí y velo de eclipse: añadía un destello especular que el
  arte en uso no tiene. Se desactiva para esos iconos.
- Las tres comprobaciones entran en el CI.

### Corregido (expediciones: puzle de recolección)
- El módulo de recolección ya no se completa soltando o guardando fragmentos de alma y recuperándolos: solo cuenta lo que
  supere el máximo que el grupo ha llevado durante la expedición. Si gastas fragmentos, debes superar ese máximo antes de
  volver a sumar. Los guardados antes de empezar la expedición y sacados después siguen contando. **Sin probar en partida.**

### Corregido (fallos de ECO-1; sin probar en partida)
- Las tiradas extra de botín (Amenaza y piedra angular Fortuna) respetan el mismo filtro que la muerte normal: un Errante u
  Osario que no soltaría Jirón o Núcleo ya no lo da por la tirada extra. No cambian las probabilidades.
- El grimorio describe las fuentes actuales de botín, recetas, aldeano del gremio y Plantilla de ascensión en todos los idiomas.

### Cambiado (LOR-4: una fuente de pista por entrada; sin probar en partida)
- Cada entrada de la cripta da su pista con un hito distinto: el Concilio al caer el Mariscal de las Tres Torres, la
  Concordia al vencer a un campeón de campamento, la Frontera Invisible al convocar la Niebla de almas y la Permanencia al
  vencer al Custodio. La pista muestra los dos primeros párrafos (antes, uno) y sigue sin contar como leída.

### Corregido (grimorio: capítulo Élites; y lore LOR-5; sin probar en partida)
- El capítulo Élites decía 5 % de élites (son 8 % por defecto) y que los campeones soltaban una pieza de armadura de rol
  (sueltan Plantilla de ascensión el 10 % de las veces). Corregido en todos los idiomas y en el README.
- Documentación: `docs/lore/12_COHERENCIA_DEL_MUNDO.md` fija la explicación de la Hoguera, las élites, la mancha de
  experiencia, los Vasos de vida, los dos roles y la Amenaza (D-42 a D-47). No añade textos al juego.

### Añadido (EVT-1: la Niebla de almas en cinco etapas; sin probar en partida)
- La Niebla pasa por cinco etapas: Bruma, Velo, Marea, Llamada y Reflujo. La Llamada empieza cuando aparece el Gran Osario
  (`osarioBossFogPercent`, 75 % por defecto) y el Reflujo, al 90 %.
- Al entrar en cada etapa hay un aviso en el chat y un sonido, una sola vez aunque se reinicie el servidor. El HUD muestra
  «Niebla de almas · <etapa>» y la niebla se vuelve más o menos densa según la etapa.
- Solo cambia lo que se percibe: las oleadas, las criaturas y el Gran Osario siguen igual.

## [1.4.0] — 2026-11-06

Más opciones para jugar en grupo y seguir progresando: contratos, logros, sendas hasta el nivel 50,
piedras angulares, alquimia, maestría y zonas de amenaza. Incluye un tutorial guiado y el grimorio actualizado.

### Añadido
- **Grupos**: abre el menú con P, invita a tus compañeros, comparte XP y presta apoyo a aliados.
  El grupo conserva sus miembros, opciones y nombres al reiniciar el mundo; el fuego amigo es configurable.
- **Contratos del gremio**: tres ofertas diarias por jugador, con encargos de caza, entrega, pesca,
  encantamiento, oficio, forja, eventos y jefes. Completa contratos para ganar recompensas y reputación.
- **17 logros** en la pestaña «Aptitudes» de los avances, con reconocimiento al entrar de los objetivos
  de estado que ya habías conseguido.
- **Roles hasta el nivel 50** y una senda exclusiva por rol, elegida entre tres. Siete escalones con una
  bifurcación de elección única y una piedra angular final; la vista «Sendas» permite consultar la progresión.
  Si tenías dos sendas, se conserva la de más rangos y se devuelven los puntos de la otra.
- **Piedras angulares**: 60 nodos finales con diez plantillas de efectos, sonidos e indicador en el HUD.
  Carnicería, Baluarte, Sobrecarga, Detonación, Contagio, Legión, Espectro, Fortuna, Tempestad y Santuario.
- **Maestría**: la XP nueva que sobra al máximo mejora las pasivas de habilidades y la eficiencia
  energética de roles. Cada punto aporta +0,5 %, hasta +10 % por defecto. K muestra los puntos en dorado;
  conserva sus diez tarjetas. La XP administrativa y los modos creativo/espectador no generan maestría.
- **Amenaza**: los hostiles nuevos del Mundo Normal se fortalecen por anillos de 1000 bloques desde la
  aparición del mundo, hasta V. Por anillo: +15 % de vida base, +10 % de daño, más probabilidad de élite
  y 10 % de probabilidad de una tirada extra de botín normal por baja de supervivencia. El HUD avisa al
  cambiar de anillo. Se excluyen jefes, invocaciones, criaturas de eventos y nombres previos.
- **Alquimia del Herbolista**: pociones de Maná, Frenesí, Velo del eclipse y Vigor del bosque; pétalos
  extraíbles del saquito de hierbas. Un Herbolista elegible acelera el destilado un 50 % y amplía su
  duración un 50 %. La XP por destilar tiene rendimiento decreciente; no se acumulan ampliaciones.
- **Tutorial de seis pasos**, con una esmeralda por paso y cobro único. El recordatorio se puede ocultar
  en Mayús + O; `/aptitudes tutorial status` consulta el progreso y `skip` lo omite de forma irreversible.
- **Grimorio actualizado**, con 23 capítulos, sendas, piedras angulares, logros y alquimia; consulta las
  recetas reales del juego. Los nodos de senda tienen iconos propios en el árbol y en la vista de sendas.
- **Configuración en el juego** para operadores, desde `/aptitudes config`, K o Mod Menu opcional.
  Los cambios pasan por validación del servidor y se sincronizan con los clientes.

### Cambiado
- **Eventos rotativos**: el Eclipse se alterna con la Niebla de almas y la Lluvia de brasas, sin repetir
  el evento anterior. La Niebla solo trae no muertos a pie, con variantes según el bioma.
- **Eclipse reforzado**: armadura y equipo en las oleadas, +25 % de vida y daño durante la Totalidad y
  esqueletos wither. La Lluvia de brasas incorpora meteoritos grandes/enormes y criaturas del Nether.
- **Interfaz**: K se desplaza si no cabe; el indicador del Eclipse deja libre la barra de acción.
  Textos nuevos en inglés y español, con seis variantes regionales idénticas al español de España.
  Portugués, francés y alemán quedan para una actualización posterior.

### Corregido
- El nombre guardado del líder del grupo se conserva al cargar, aunque no esté conectado.
- En Mayús + O, el texto de escala y la ayuda ya no se superponen a los botones.

### Validación
- T4–T6 probadas en partida según confirmación del autor el 2026-11-06; v15–v19 y v29–v41, el 2026-11-03.
  Las pruebas de regresión y limitaciones siguen documentadas en `docs/TESTING.md` y `README.md`.

## [1.3.7] — 2026-11-02

Primera versión preparada para publicar. Las etapas v34–v37 aún no se han probado en partida
(ver `docs/TESTING.md`).

### Añadido
- **v37 — Sonidos propios**: aviso, inicio y totalidad del Eclipse, llegada del Heraldo, remate de combo y
  engarzar/quitar runas (sintetizados por programa, con subtítulos).
- **v36 — Anti-granjas persistente**: el registro de bloques colocados se guarda con cada mundo.
- **v35 — Runas+**: runas de Escarcha, Trueno y Guardia; quitar la última runa en la Mesa del gremio
  (Mayús + clic derecho, cuesta esmeraldas); valores de las runas configurables.
- **v34 — El Eclipse**: evento cada 10 días con cielo rojo, oleadas de élites y campeones, el Heraldo del
  Eclipse y recompensas (Fragmentos, Núcleo y Runa del Eclipse). Comando `/aptitudes eclipse`.
- **v33 — Jefes propios** con fases en torres, santuarios y campamentos; sus núcleos mejoran armas de evolución.
- **v32 — Runas** engarzables en armas de rol (dos por arma).
- **v28 — Combos** de combate con bonificación de daño y remates por categoría de rol.
- **v27 — Mesa del gremio**: las armaduras de rol se fabrican en ella.
- **v26** — Colisión de las transformaciones ajustada al tamaño de la forma.
- **v25** — Texturas de las 80 piezas de armadura de rol.
- **v24** — Animaciones de lanzamiento e impacto de todas las habilidades.
- **v23** — El árbol crece al evolucionar: filas Maestro y Definitivo (200 nodos nuevos).
- **v22** — Texturas nuevas de armas y objetos clave.
- **v20–v21** — Grimorio interactivo con recetas reales; habilidad de Encantamiento; pantalla K animada.
- **v19** — Desplazamiento en la pantalla de roles; filtro de objetivos para criaturas con IA Brain.
- **v18** — Tiempos de espera persistentes y muros temporales seguros.
- **v17** — Anti-granjas de colocar y romper bloques.
- **v15** — Habilidad de Pesca y rendimiento decreciente de XP por fuente repetida.
- **v14** — Grimorio, elementos con fusiones y armas de evolución.
- **v10–v13** — Árbol ramificado, 20 roles, legendarias, estructuras, aldeano del gremio, élites, campeones
  y accesorios.

### Cambiado
- **v27** — Valores de los atributos −30 % por defecto.
- **v35** — Las esperas de las runas viven en memoria (el arma ya no se re-equipa al curar).
- **v37** — Los sonidos del Eclipse usan la categoría «Criaturas hostiles».

### Corregido
- Auditoría de seguridad: desbordamiento de enteros en la Hoguera, validación de la configuración y tope
  global del multiplicador de daño.
- v16: la Defensa solo da XP por daño recibido de verdad; los esbirros no se convierten en ahogados; el
  Bombardeo orbital no hiere a aliados.
- v15.1–v15.2: bloqueo de legendarias exclusivas en el árbol; la marca del grimorio sobrevive a la muerte.

### Pendiente
- Decidir si `attributeScaling = SOFTCAP` pasa a ser el valor por defecto.
