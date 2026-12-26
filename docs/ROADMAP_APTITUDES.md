# Roadmap de Aptitudes

La publicación sigue aplazada.
Versión objetivo verificada: **Minecraft 1.21.1 · Fabric Loader 0.16.14 · Fabric API 0.116.6 · Loom 1.10 · Java 21**.

## Estado real

### ENT-1 — Muñeco de entrenamiento (Claude, sin validar en partida)

- Hecho: objeto y entidad `aptitudes:training_dummy` con receta en la Mesa del gremio, lectura de último golpe, total y DPS por
  jugador, y corte de las recompensas por golpearlo. Prueba `DummyMeterRulesTest`. Diseño y límites en
  `docs/superpowers/specs/2026-12-24-muneco-entrenamiento-design.md`.
- Pendiente: prueba en partida (`docs/TESTING.md`, ENT-1).

### GEN-2 — Tabla única de apariciones (Claude, sin validar en partida)

- Hecho: `mob/SpawnTableRules` como fuente única (natural, Niebla, Lluvia y Cripta). Osario y Errante naturales y raros
  en la Superficie, reglas de aparición en el suelo y opción `modSpawnScale`. Prueba `SpawnTableRulesTest`. Diseño en
  `docs/GEN2_APARICIONES.md`.
- Hecho después: el Errante natural se disuelve al alba bajo el cielo abierto (`FogErranteRules.dissolvesAtDawn`).
- Pendiente: prueba en partida (`docs/TESTING.md`, GEN-2).

### MEC-2 — Debilidades y resistencias a los elementos (Claude, sin validar en partida)

- Hecho: tabla de ocho criaturas (2 débiles y 2 resistencias, ±25 %; adaptada a los elementos de V103), ámbito de elemento en proyectil, estallido, fusiones y
  nodos del Elementalista, líneas en la carta del bestiario y opción `elementAffinities`. Prueba `ElementAffinityRulesTest`.
  Diseño en `docs/MEC2_AFINIDADES.md`.
- Pendiente: prueba en partida (`docs/TESTING.md`, MEC-2).

### INT-3 — Localizar estructuras grandes sin congelar el servidor (sin validar en partida)
- `/aptitudes locate three_towers` y `custodian_temple` usan solo el índice persistente y no generan terreno al buscar; en un mundo
  sin explorar hay que explorar o usar `/aptitudes place`. Pendiente: medir en partida el tiempo del comando y el MSPT.
- Mejora posible (sin decidir): predecir el sitio sin generar, evaluando la validación del terreno en un hilo aparte.

### MEC-1 — Postura y puntos débiles de los mobs del mod (Claude, sin validar en partida)

- Hecho: postura en Osario, Errante, Custodio y Escorificador (2 s de aturdimiento y golpe de gracia), un punto débil por
  mob y la opción `mobPosture`. Prueba `MobPostureRulesTest`. Diseño en `docs/MEC1_POSTURA.md`.
- Hecho: la carta del bestiario dice dónde está el punto débil (primera línea de Consejos, a las 5 muertes;
  `WeakPointBestiaryTest`).
- Pendiente: prueba en partida (`docs/TESTING.md`, MEC-1).

### IA-2 — Tácticas del Custodio y del Escorificador (Claude, sin validar en partida)

- Hecho: rodear al esperar turno, flanquear y distancia preferida del Custodio con el Sello listo; opción `mobTactics`.
  Prueba `TacticsRulesTest`. Diseño en `docs/IA2_TACTICA.md`. La retirada con poca vida se descartó (decisión del autor).
- Pendiente: prueba en partida (`docs/TESTING.md`, IA-2).

### MOB-5 — Gran Osario según su fase (Claude, sin validar en partida)

- Hecho: fase sincronizada al cliente, núcleos y brazos de fase III ocultos hasta su fase, máscara emisiva, fisuras de la fase
  III, clips `phase_three`, `spawn`, `hurt` y `death`. Prueba `GreatOssuaryVisualRulesTest`. Diseño en `docs/MOB5_GRAN_OSARIO.md`.
- Pendiente: prueba en partida (`docs/TESTING.md`, MOB-5); limitar la pasada emisiva a los cristales si el banco de rendimiento
  lo pide.

### MOB-3 — Caja y sincronía del Escorificador (Claude, PR #16; probado en partida ✔)

- Hecho: caja de colisión 1,4 × 2,7 ajustada al modelo y controlador de acciones sin transición (golpe visual en el mismo tick que
  el daño, también en el Custodio). Prueba `EscorificadorResourcesTest`. Diseño en `docs/MOB3_ESCORIFICADOR.md`.
- Probado en partida por el autor el 2026-12-19.

### MOB-1 — Combate propio del Custodio (Claude, PR #14; probado en partida ✔)

- Hecho: tres ataques avisados (`mob/CustodioRules`), dos clips nuevos, forma `MARK` y aviso continuo en el marco IA-1, opción
  `custodioHealthBonus`. Diseño en `docs/MOB1_CUSTODIO.md`.
- Probado en partida por el autor el 2026-12-19. Pendiente: rediseño visual por ChatGPT con el encargo
  `docs/PROMPT_CHATGPT_REDISENO_CUSTODIO.md` (entrega en `tools/models/blockbench/ref/custodio_v2/`, validada con
  `tools/models/check_custodio_delivery.py`) e integración por Claude.

### Campamentos — Rediseño de estructuras V93
- Cuatro plantas abiertas y siete escenas temáticas. El laboratorio genera planos, esquemas y
  capturas de Minecraft en llano y pendiente. La terraza de dos bancales
  tiene un patio bajo, dos accesos laterales y un mirador con faroles.
- La prioridad 8 integra el cofre oculto en cada puesto mediante una cubierta temática.
  La prioridad 9 completa los siete puestos con escenas secundarias de oficio o deterioro.
  La [auditoría de campamentos](estructuras/11_CAMPAMENTOS.md) registra el diseño y las pruebas.
- La prioridad 10 corrige el guardado de los ocupantes en chunks nuevos. Se verificaron
  seis sitios naturales de dos semillas. En ambos sitios de llanura se comprobó la alarma,
  la descarga y recarga, y el progreso de dos contratos por jugador con una segunda conexión
  simulada. El balance de la Plantilla de ascensión queda documentado sin cambiar el botín.
  Los textos narrativos siguen como propuestas. Queda la validación con dos clientes humanos.

### IA-1 — Marco común de ataques avisados (Claude, sin validar en partida)

- Hecho: `mob/ai` (`TelegraphedMove`, `MoveSelectorRules`, `TelegraphedGeometry`, `AttackClock`, `AttackTokenRules`, `MobMoves`,
  `TelegraphedMob`, `TelegraphedAttackGoal`); Custodio y Escorificador migrados con un ataque provisional cada uno; animaciones del Custodio corregidas.
- Probado en partida por el autor el 2026-12-19; repertorios propios hechos en MOB-1 (Custodio) y MOB-3 (Escorificador). Pendiente: decidir si el daño
  sube para compensar el aviso; turnos configurables (`mobAttackTokens`) si hace falta; migrar el Osario solo si sus pruebas quedan idénticas.

### V92–V99 — Efectos de batalla de los 20 roles e identidad de roles (rama integrada)
- **Integrado el 2026-12-08** desde `claude/aptitudes-lore-audit-htenjq`, que usaba V83–V98; renumerado como V92–V99
  (equivalencias en [`RELEVO_ROLES.md`](RELEVO_ROLES.md)). Efectos y gestos de los 19 roles restantes (V92–V93), bus de combate
  y telemetría (V94), presupuesto de invocaciones (V95), feedback de golpe (V96), firmas, definitivas, piedras angulares y
  evoluciones con guion propio (V97), posturas piloto (V98) e identidad mecánica de los pilotos (V99).
- **Sin probar en partida** salvo el Bersérker. Planificados: V100 validación y accesibilidad, V101 equilibrio, V102 activas en PvP.

### V91 — Fortaleza visual, Fases 1 a 3
- Herramientas de revisión y geometría implementadas: `FortressPalette`, exportación `.schem`,
  vistas Pillow, fachadas con profundidad, cubiertas inclinadas, ruinas, salas amuebladas y cofres
  ocultos. La Fase 3 añade una arcada rota y dos figuras sin rostro, y evita escribir aire donde
  el mundo ya tiene aire. La entrada del Mariscal no tiene reja nueva; el controlador conserva la progresión.
  [Plano y comprobaciones](V91_FORTALEZA_REVISION.md). Falta aprobar las capturas reales del autor,
  recorrerla y medir la generación en partida.
- **Pulido posterior en rama:** aleros, repisas, bases y contrafuertes de torres, aspilleras,
  revestimientos y muebles por sala, pavimento irregular y cuatro fachadas exportadas para revisión.
  Sigue pendiente de prueba en partida e integración.

### V90 — Torre menor y campamentos
- **Forma implementada, pendiente de prueba en partida:** planos puros `TowerCompoundLayout` y `CampLayout`,
  traducción de bloques en las `Feature` existentes, siete contratos de limpieza y alarma local.
  Las pruebas puras comprueban variantes y rutas; falta revisar generación, encuentros y botín en un mundo real.
  [Plano y lista de comprobación](V90_REDISENO_TORRE_CAMPAMENTOS.md).

### V89 — Templo del Custodio desértico
- **Implementado, pendiente de prueba en partida:** templo nuevo de 112×112 por columnas y 49 chunks, solo desierto/badlands. Atrio, cisterna, alas, prueba, santuario, cuatro cámaras y cripta opcional; salida rápida tras el Custodio. Los layouts antiguos se conservan. [Plano y lista de comprobación](V89_REDISENO_TEMPLO.md). Pendiente: medir generación, frecuencia en varias semillas y recorrido real.

### V88 — Fortaleza de las Tres Torres
- **Forma implementada, pendiente de prueba en partida:** fortaleza 128×128 en anillo de murallas rotas, generada por columna
  y por chunk. Dos torres de vigilancia, Torre del Mariscal, salas y cofres repartidos; el tesoro principal sigue tras el Coloso.
  Ver [plano y recorrido](V88_REDISENO_ESTRUCTURAS.md).

> **Pendientes consolidados:** `docs/PENDIENTES.md` (revisión del 2026-11-24). Estado de C5 en `docs/C5_PENDIENTES.md`; de la
> cadena narrativa T1–T7, en `docs/lore/10_PLAN_DE_IMPLEMENTACION.md` («Estado real»); de C1–C7, en `docs/PLAN_CLAUDE.md`.

### v84 — Osario Quebrado (por fases)

- **Fases 0–2 aprobadas:** geometría de 169 cubos sobre los 30 huesos
  aprobados; medidas, apoyos, holgura del núcleo hasta escala 1,35 y reapertura del geo comprobados.
  Recuento y capturas en [`V84_OSARIO_FASE2.md`](V84_OSARIO_FASE2.md); copias de las fases conservadas.
- **Fase 3 aprobada:** UV a 2 px/u, atlas 256² de 25 colores en cinco capas y máscara independiente de 84 px.
  Ajuste autorizado del tórax aplicado. Informe y capturas en [Fase 3](V84_OSARIO_FASE3.md).
- **Fase 4 aprobada:** diez clips, contactos y cierres medidos, secuencias y claves en [Fase 4](V84_OSARIO_FASE4.md).
- **Fase 5 aprobada:** cuatro ataques de servidor, recursos de producción, emisión, audio y textos.
  Build en verde con 924 pruebas.
  [Informe de integración](V84_OSARIO_FASE5.md).
- **Fase 6 aprobada por el autor:** combate probado en el servidor y emisión comprobada en el cliente.
  El autor confirmó las verificaciones manuales de rendimiento, latencia y aviso del zarpazo.
  [Informe de Fase 6](V84_OSARIO_FASE6.md).

### v67 — Árbol unificado, descripciones llanas y versión por commits
- **F1 hecha:** Talentos, Sendas, Maestro, Definitivo y Maestría en un solo lienzo de J (`RolesScreen` +
  `logic/UnifiedTreeLayout`). Puntos de evolución 15/10 (76 a nivel 50) con migración. Se borraron `TreeScreen`,
  `PathsScreen` y `SpriteButton`, y la opción `newTreeScreen`.
- **Descripciones:** las 980 descripciones de nodos (300 base, 480 de senda, 200 de evolución) y las 10 piedras
  angulares, reescritas en estilo llano en los 5 idiomas. Las 40 de firma y definitiva ya dan las cifras reales de rango (13 corregidas). Los tooltips
  de configuración están hechos.
- **Versión:** número de commits → `a.b.c`. Revisión de mixins en `docs/REVISION_MIXINS.md`.
- **F2 hecha:** 10 habilidades del Bersérker (Talentos, Veterano y Ascenso), equipamiento de 4 bits y encargo de
  iconos. Pendiente: validarlas en partida y el arte de sus iconos.
- **F3 hecha:** 40 habilidades de Mago, Asesino, Herbolista e Ingeniero (`docs/V67_F3_DISENO.md`) y encargo de sus
  iconos (`docs/PROMPT_ARTE_ICONOS_F3.md`). Pendiente: validarlas en partida y el arte.
- **F4 hecha:** 40 habilidades de Lancero, Espadachín, Paladín y Nigromante (`docs/V67_F4_DISENO.md`) y encargo de sus
  iconos (`docs/PROMPT_ARTE_ICONOS_F4.md`). Pendiente: validarlas en partida y el arte.
- **F5 hecha:** 40 habilidades de Druida, Mercader táctico, Monje y Chamán (`docs/V67_F5_DISENO.md`) y encargo de sus
  iconos (`docs/PROMPT_ARTE_ICONOS_F5.md`). Pendiente: validarlas en partida y el arte.
- **F6 hecha:** 40 habilidades de Cambiaformas, Mago pistolero, Invocador de armas y Cazador
  (`docs/V67_F6_DISENO.md`) y encargo de sus iconos (`docs/PROMPT_ARTE_ICONOS_F6.md`). Pendiente: validarlas en partida
  y el arte.
- **F7 hecha:** 30 habilidades de Bardo, Brujo abisal y Domador (`docs/V67_F7_DISENO.md`) y encargo de sus iconos
  (`docs/PROMPT_ARTE_ICONOS_F7.md`). Con ella los 20 roles tienen sus 10 habilidades nuevas. Pendiente: validarlas en
  partida y el arte.
- **Grimorio hecho (G1–G5):** bestiario solo del mod (13 entradas), cartas con revelado progresivo y estilo de pergamino
  (`docs/V67_GRIMORIO_DISENO.md`). **G5 integrado:** el arte de referencia (ventana, panel, retrato, cinta, divisor y
  esquina) ya se dibuja desde `textures/gui/guide_ui/`. **T7a:** infraestructura de lore por jugador (attachment, reglas
  puras, desbloqueos por evento, sincronización S2C). Pendiente: validar en partida, interfaz de lore (T7b) y arte.
- **Tooltips de configuración hechos:** descripción y valor por defecto de las 192 opciones en los 5 idiomas (pt/fr/de en
  `tools/lang/config_catalog.py`; revisión nativa pendiente).
- **Siguiente:** el arte de los iconos y del grimorio. Validar F1–F7, el grimorio y los tooltips en partida.

### v65 — Errante Velado: combate, Niebla y botín
- **Pruebas previas en partida confirmadas por el autor**, incluida la aparición durante Niebla de almas.
  La confirmación general se conserva sin atribuirle métricas ni escenarios adicionales.
- **Pulido implementado:** cancelación al cambiar de objetivo hasta emitir el aviso, dirección fija después,
  pausa de navegación durante hurt y contorno cian del sector real. Clasificación vanilla de no muerto
  para Heraldo de la Muerte y sus interacciones asociadas. Comprobaciones de regresión en
  `tools/testing/errante/`; resultados y límites en `TESTING.md`, sección del Errante.
- Modelo editable independiente en `tools/models/blockbench/errante_velado.bbmodel`, atlas de 256 × 256 y seis
  clips GeckoLib. El renderer conserva la escala de la entidad y el afijo Gigante.
- Rasgado Espectral resuelto por el servidor: aviso al tick 6, barrido al 10, recuperación hasta el 20.
  Puede herir a varios objetivos válidos, respeta obstáculos y aplica Debilidad I durante 40 ticks.
- Los Errantes de la Niebla conservan la sesión de origen. Al cerrar el evento, se retiran en 20–120 ticks,
  sin botín ni XP. Una muerte de combate con crédito de jugador durante la sesión puede dar un
  `aptitudes:jiron_velo_espectral` (85 %, una tirada). Las invocaciones administrativas quedan fuera de esa cadena.
- **V68 hecha:** el jefe (Gran Osario Quebrado) y su trofeo ya existen (`docs/V68_JEFE_OSARIO.md`); falta probarlos en partida.
- **V71 hecha:** interfaz de lore (T7b): pestaña «Crónicas» del Grimorio y ganchos de desbloqueo en el juego. Pendiente:
  validarla en partida, el arte propio de la pestaña y (el juramento sin cumplir ya se revela al sobrevivir a un segundo Eclipse, V72).
- **V70 hecha:** Templo del Custodio hondo (tres pisos subterráneos, foso con rampa, sin puzle, prueba de combate en el Piso 2;
  `docs/V70_TEMPLO_HONDO.md`); falta probarlo en partida y ajustar el balance.
- **V69 hecha:** Llave del Velo (Cráneo + Jirón + fragmentos de alma) y Cripta de la Niebla bajo el Templo del Custodio
  (`docs/V69_CRIPTA_DE_LA_NIEBLA.md`); falta probarlas en partida y ajustar el balance. Solo los templos generados tras
  este cambio tienen cripta. La mazmorra de las Cuatro Llaves sigue sin existir como tal.

### v65 — Pedidos, expediciones, trance, mancha, afijos, jefes y ruinas (Claude, sin validar en partida)
- Trance de combate (F2), mancha de XP con 25 % (F3), pedidos del gremio entre jugadores (F4), retirados después de la
  prueba en partida por no encajar con un servidor de amigos, y expediciones de Amenaza (F5: ficha, módulos, grupo, modificadores).
- Afijos de élite Espinoso y Abrasador (11 en total). Fase 3 del Guardián y del Autómata.
- Coloso Sin Rostro reconstruido a 3,4 bloques visuales, con caja de 1,6 × 3,4. Sus ataques conservan la
  dirección del aviso y esperan el fin del clip antes de volver a atacar. El autor revisó el aspecto con los
  recursos provisionales. El cierre técnico ejecuta doce GameTests de Minecraft y comprueba animaciones,
  armadura y emisión en dos clientes LAN. Los escenarios y la recarga del mundo se registran en `docs/TESTING.md`.
- Ruinas de batalla del Coloso: sala de 21 bloques que se levanta al invocarlo, con aviso si el terreno no deja cerrarla.
- Opciones nuevas en `docs/CONFIGURATION.md` con los valores por defecto del código; valores provisionales en `docs/BALANCE.md`.
- Pendiente: validar todo en partida (equilibrio del trance, pedidos, expediciones, arena y combate de fase 3); las
  texturas de Codex (`codex/texturas-jefes`, no está en el remoto); revisar el CI de GitHub en `main`.

### v63c — Guardián Desmontado y Autómata Antiguo (Claude)
- `boss/GuardianEntity` (piezas en orden, núcleo expuesto ×1,5) y `boss/AutomatonEntity` + `AutomatonOrbEntity`
  (esferas devolvibles, aturdimiento ×2, rayo que se corta en bloques). Reglas en `boss/PieceBossRules` (JUnit).
- Modelos, animaciones y texturas de prueba generados por `tools/models/gen_boss_models.py`; huevos, bestiario
  con nueve jefes y textos en 11 idiomas. Verificados en el cliente: invocación, nombres y barras.
- Pendiente: validar el combate en partida y las fases 3 de ambos.

### v63a — Base de GeckoLib (C4, Claude)
- GeckoLib 4.7.7 obligatoria (sin transitivas). `boss/AnimatedBossEntity`: fases, `BossMoveRules`
  (JUnit), aviso y golpe en el servidor, animaciones disparadas en el cliente, barra de jefe.
- Coloso Sin Rostro jugable con modelo, animaciones y textura de prueba (`tools/models/gen_boss_models.py`),
  huevo y página de bestiario. Verificado en el cliente de desarrollo (render, barra, golpes).
- Diseño de los tres jefes y contrato de modelos: `docs/V63_JEFES.md`. Pendiente: Guardián Desmontado y
  Autómata Antiguo, modelos definitivos (K5) y estructuras.

### v64 — Templos sellados y Vasos de vida (K6, hecho por Claude)
- `world/TempleFeature` (15×15, radio 7, sin entidades al generarse; rareza 1/400 por chunk) con paleta y
  puzle por anillo: 3–4 palancas con patrón visible, placas por velas desde el anillo II (3 o 4).
- `temple/TempleSealBlockEntity` (puzle en el servidor cada 10 ticks, solo con jugadores a 24 bloques;
  puerta de `sealed_stone`; guardián élite campeón con +25 % de vida por anillo que reaparece si se pierde),
  `ReliquaryBlockEntity` (llave ligada al templo, un vaso por jugador), `LifeVesselItem` (id único,
  `LifeVesselState` por mundo), attachment `LIFE_VESSELS` (`copyOnDeath`), reglas puras con JUnit.
- Verificado en el cliente de desarrollo: generación, palancas, apertura, guardián con barra, llave,
  Relicario (y segundo intento rechazado), vaso (20 → 22 de vida) y los dos logros.
- Pendiente: probar en partida las placas (anillos II–V) y el guardián evocador (IV–V).

### v62 — Objetos y armas 3D (K4, hecho por Claude)
- A1: 52 modelos 3D generados por `tools/models/gen_weapon_models.py` a partir de las plantillas de
  `gen_items.py` (grosor por material, misma textura y orientación). `client/model/HandheldModels` los
  descubre en cada recarga y `HandheldModel` usa el icono 2D en la interfaz y el 3D en el resto. Sin
  dependencias ni mixins; con un motor sin la API de renderizado de Fabric se ve el icono plano.
- A6: más detalle en `gen_items.py` (destellos y veta), glifos de rol (`gen_role_glyphs.py`, fuente
  `aptitudes:role_icons`), tooltips con rol, daño por segundo, cifras de disparo y rareza
  (`logic/ItemStatRules`, JUnit). Verificado en el cliente de desarrollo (mundo creativo, capturas).
- Pendiente: probar en partida real con otros mods de renderizado (Sodium/Indium).

### v61 — Grimorio (K3, hecho por Claude)
- G1 Bestiario: 40 páginas (32 criaturas, Wither, Dragón, élite, campeón y los 4 jefes propios),
  catálogo puro `guide/BestiaryRules`, attachment `aptitudes:bestiary` con `copyOnDeath`, desbloqueo
  para quien remata y su grupo a 64 bloques. Modelo 3D, estadísticas base, debilidades por etiqueta,
  consejo y botín.
- G2 Buscador global, marcadores (cliente, `guideBookmarks`), enlace desde el tutorial (pestaña con el
  capítulo recomendado) y desde los tooltips (tecla U en inventarios).
- G3 Progreso: logros (servidor), bestiario, jefes, escalones de senda y piedras angulares.
- G4 Cabeceras generadas por `tools/textures/gen_guide_headers.py` (25 ilustraciones, `--check`).
- G5 Sendas por rol con iconos S1–S7 y piedra angular.
- Pendiente: revisión nativa de los textos nuevos en pt_br/fr_fr/de_de; el logro del bestiario («Cronista») ya está hecho.

### v60 — Frascos y arenas (K2)
- Fase 1. Mejora de Estus y Éter en la Hoguera con núcleos y Fragmentos de alma. Vista previa,
  confirmación de un solo uso, rango por objeto y tope de compra configurable.
- Fase 2. Las torres, santuarios y campamentos generados con v60 anclan una arena al jefe.
  La niebla ocupa huecos de aire durante el encuentro y se retira cuando termina. El tema
  se envía a los jugadores de la arena. Las estructuras generadas con versiones previas
  conservan su encuentro original.

### v59 — HUD (K1)
- Panel inferior para jefes y campeones de Aptitudes. Reúne hasta cuatro encuentros cercanos,
  muestra su vida y la fase del jefe. Prioriza jefes sobre campeones y, dentro de cada tipo,
  el orden es por cercanía. Conserva los radios existentes de entrada y salida
  y ofrece la barra habitual a las conexiones que no admiten el nuevo mensaje.
- Fase 2. Mayús + O separa disposición e indicadores. Incluye los presets Clásico, Centrado y
  Compacto, modo minimalista y transiciones ajustables para barras y avisos.

### v58 — Cambiaformas
- Animación del murciélago, la gallina y el slime en el modelo de transformación. El poder del
  murciélago permite dirigir el vuelo corto con la mirada.

### v57 — Espaciado del atlas
- Sendas separa la bifurcación en dos filas y reserva una columna para los rangos. Talentos despeja
  el área de nodos. Prioridades de interfaz y propuestas de criaturas en [V57_DISENO_VISUAL.md](V57_DISENO_VISUAL.md).

### v56 — Encuentros en estructuras
- Fase 1. Generación segura del Centinela, el Oráculo y el Campeón en su propia región de chunks.
  Los golpes de fase final se anuncian un segundo antes y respetan la cobertura y los filtros de objetivos.
- Fase 2. El Centinela usa un círculo, el Oráculo un anillo con centro seguro y el Campeón un cono.
  El cono fija su dirección al anunciarse, por lo que se puede esquivar lateralmente.

### v55 — Talentos por datapack (integrado en main; retirado en v65)
- Retirado: el piloto no cumplía lo esperado y se eliminó con su código, pantalla, pruebas y documentación.
- Fase 1. Catálogo opcional y recarga por revisión.
- Fase 2. Vista en J, compras validadas por revisión y rango, puntos compartidos y reembolso al perder
  requisitos. La plantilla piloto da +2 % de velocidad por rango, hasta +6 % entre ambos roles activos.

### v54 — Animaciones de habilidades (fase 1)
- Remates geométricos por categoría, con duración y escala distintas para cada tipo de lanzamiento.
  Se muestran al lanzador y a los clientes cercanos que rastrean su entidad. La prueba multijugador queda pendiente.

### v53 — Atlas de talentos (integrado en main)
- Fase 1. Cuatro entradas en J y ficha adaptable. Sendas reúne S1–S7 y la ficha de S1 muestra su requisito en Talentos.
- Fase 2. Paletas y grabados para los 20 roles, con pestañas que distinguen selección y foco en ambas vistas.
  Pruebas visuales en partida pendientes.

### v52 — Persecución del Eclipse
- Búsqueda escalonada de jugadores visibles a 48 bloques y recuerdo temporal de la última posición vista.
- Usa el filtro de objetivos del servidor y trabaja sobre los mobs cargados del Eclipse. Prueba en partida pendiente.
- Escalada temporal y rotura opcional de barreras siguen propuestas en [V51_DISENO_Y_FASES.md](V51_DISENO_Y_FASES.md).

### v51 — Mesa y Tablón con más espacio (integrados en main)
- Mesa con zonas separadas y Tablón con fichas para ofertas y contratos activos.
- Lienzo unificado y corrección del rótulo de sendas exclusivas. Maqueta y propuestas de asedio y roles
  en [V51_DISENO_Y_FASES.md](V51_DISENO_Y_FASES.md).

### v50 — HUD e iconos del árbol (integrados en main)
- Atlas con 570 iconos propios para los nodos del árbol, los sellos de rol y las piedras angulares
  del HUD. Los 480 PNG de Sendas siguen siendo los mismos.
- Barra con teclas y costes más legibles, dos filas auxiliares y ajuste al área visible. La vista previa
  usa la misma geometría. Pruebas en partida pendientes.
- Siguientes fases del bloque: animaciones de habilidades y encuentros en estructuras (el árbol por datapack
  se descartó).

### v49 — Puestos del gremio y la Hoguera (integrados en main)
- Modelos y texturas propios, llamas animadas, panel 3×3 exclusivo del gremio y cabecera de descanso.
- La Mesa se fabrica en la mesa de trabajo. Las demás recetas de Aptitudes, incluidas la Hoguera
  y el Grimorio, usan la Mesa del gremio. El grimorio muestra la estación leída de la receta.
- Pendientes las pruebas en partida de la interfaz, la fabricación y la convivencia con Reforja y
  Templado en la misma instalación.

### v47 — Eclipse y experiencia del mod (fase 1: asalto implementado)
- Oleadas configurables 4/8 por jugador, mínimos de élites y campeones, unidades con armadura completa
  visible y sin equipo como botín. Se conservan probabilidades y multiplicadores anteriores fuera de las garantías.
- Presupuesto por proximidad, con o sin grupo, y topes de zona/mundo; turnos rotativos, control del espacio
  y chunks cargados. Recuento de criaturas restaurado al arrancar y finalización idempotente sin pagos
  a jugadores muertos, creativo o espectador. El Heraldo depende de encuentros próximos, no de un grupo lejano.
- Siete opciones acotadas, reglas puras con JUnit y texto del grimorio en los once idiomas. Pruebas en partida
  pendientes. Diseño y límites en `docs/V47_ECLIPSE.md`.
- Fases posteriores solicitadas: bloques y Mesa del gremio con menús propios, HUD/iconos,
  animaciones de habilidades y encuentros en estructuras. Se permite evaluar una biblioteca de animación;
  ninguna se añade aquí. El piloto del árbol por datapack se retiró en v65.

### v48 — Reforja y Templado (implementados)
- Dos afijos de arma en la Mesa del gremio y dos rangos de Templado en la Hoguera con trofeos existentes.
- Vista previa y confirmación de un solo uso validadas por el servidor. Costes, efectos y casos en partida
  en [V48_REFORJA_TEMPLADO.md](V48_REFORJA_TEMPLADO.md).

### v45 — Traducciones (T8, fases 1–3 implementadas)
- Portugués de Brasil, francés y alemán: archivos completos de 3512 claves, en el orden de `en_us`,
  con 1386 textos de interfaz/objetos, 46 del grimorio y 2080 de nodos/sendas traducidos por idioma.
  Cobertura de las 3512 claves, incluidos nodos base, legendarios, evolucionados y las 60 sendas S1–S7.
- Catálogo reproducible y rótulos de los dos generadores ampliados; no se modifican inglés ni español.
  El comprobador detecta duplicados, claves ausentes/sobrantes, orden y marcadores `%`; CI lo ejecuta.
- Los 23 capítulos incluyen valores y mecánicas de sendas, piedras angulares, logros, eventos y alquimia.
  Generador del grimorio que conserva las demás fases; párrafo de evolución traducido en su generador.
  Cabeceras y cuerpos medidos con glifos vanilla en el ancho mínimo; no cambia `GuideScreen`.
- Los generadores de evolución y sendas escriben los tres idiomas y admiten `--check`, con números,
  efectos y plantillas compartidos con sus tablas previas. Catálogo explícito para nodos base y
  generador conjunto que exige cobertura exacta. Regenerar conserva los ocho idiomas anteriores;
  el párrafo de evolución del grimorio se mantiene al día en el generador, sin duplicarlo.
- Traducción inicial pendiente de revisión con hablantes nativos y comprobación visual en el juego.
  Integración de fases 2–3 autorizada por el autor tras validación local y CI. No se publica en plataformas.

### 1.4.0 — Preparación de publicación (T7)
- Versión 1.4.0, notas para jugadores con fecha 2026-11-06, descripción pública y limitaciones actualizadas.
- T4–T6 probadas en partida según confirmación del autor el 2026-11-06; T6 integrada tras CI aprobada.
- T7 integrada en `main` (`e76b62f`) tras CI aprobada; no publicada en Modrinth/CurseForge por decisión del autor.

### v43 — Maestría y amenaza (T6, fases 1 y 2 implementadas)
- Maestría de las diez habilidades y los veinte roles: XP nueva al máximo, curva pura, +0,5 % por punto
  con tope inicial +10 %. Campo opcional `mastery` en el progreso por claves, compatible con datos previos.
- Pasivas de habilidad escaladas en servidor y predicción cliente; eficiencia energética por rol. El
  reparto deja de omitir al atacante al máximo y concede cada parte una sola vez. XP de comandos y modos
  creativo/espectador excluida. K conserva 430×262 y diez tarjetas (5×2), con números dorados y tooltip.
- Maestría: cuatro opciones validadas, ocho idiomas y pruebas de reglas/codec/configuración.
- Amenaza: anillos 0–V desde la aparición del Mundo Normal, siete opciones validadas, vida idempotente,
  daño acotado, tirada única de botín y una sola tirada natural de élite. Instantánea por criatura;
  exclusiones para jefes, invocaciones, eventos y nombres previos. HUD S2C al cambiar de anillo.
  Reglas, codec y límites probados; pruebas en partida confirmadas por el autor el 2026-11-06.

### v42 — Alquimia (T5, fases 1 y 2 implementadas)
- Cuatro pociones registradas en 1.21.1 y recetas con `FabricBrewingRecipeRegistryBuilder`:
  Maná, Frenesí, Velo del eclipse y Vigor del bosque. Pétalos nuevos extraíbles del saquito, autorizados
  por el autor; se conservan los objetos y usos existentes. Iconos de efectos generados y ocho idiomas.
- Recuperación de energía acotada, modificador de Frenesí idempotente y Velo solo contra criaturas
  marcadas por los eventos; reglas puras con pruebas. Pruebas en partida confirmadas por el autor el 2026-11-06.
- Fase 2: +50 % de velocidad y duración para Herbolista, XP decreciente persistente, siete opciones
  validadas y capítulo «Alquimia» que consulta el registro de destilado. Acceso a un campo del contador,
  sin mixins nuevos. Un único beneficiario por elaboración, exclusión de creativo/espectador y limpieza
  de soportes al descargar chunks. Pruebas en partida de ambas fases confirmadas por el autor el 2026-11-06.

### Implementado e integrado en main
- Habilidades por uso (10: Pesca desde la v15, Encantamiento desde la v21) con hitos cada 10 niveles.
- Atributos Souls (8) comprados en la Hoguera con XP vanilla; afinidad por rol; mancha de XP al morir.
- 20 roles en 5 categorías, principal + secundario, árbol de 23 nodos + legendario, 3 Sendas (2 elegibles),
  4 activas por rol (2 equipadas), mecánica propia, 2 reactivas, recurso de rol, evolución Maestro/Definitivo
  con característica (Z) y definitiva (R).
- Legendarias (antes "únicas"): nodo final del árbol, tecla H. Exclusividad por servidor **opcional**
  (`legendaryExclusive`, ver "Decisiones").
- Sets de armadura por rol, objetos de alma, accesorios (2 anillos + amuleto), élites y campeones,
  estructuras (torres, santuarios, campamentos), aldeano de gremio.
- HUD configurable, efectos visuales, árbol arrastrable con zoom.

### Pedidos del usuario implementados en el bloque v14 (compilado)
- **Grimorio de Aptitudes**: guía con 18 capítulos (Hoguera, atributos, habilidades, roles, árbol,
  evolución, armas, Elementalista, armaduras, objetos de alma, accesorios, élites, estructuras, gremio,
  recetas, botín, teclas). Se entrega una vez al entrar; receta libro + pepita de oro.
- **5 elementos nuevos** (Luz, Vacío, Veneno, Cristal, Sonido; 14 en total) con proyectil, estallido,
  pasiva y muro, y **10 fusiones** que se activan con el Estallido si dominas la pareja.
- **Armas de evolución**: 40 armas (hoja o foco según el rol) que se entregan al evolucionar a Maestro y
  a Definitivo; casillas en la fila superior del árbol con botón Reclamar validado en el servidor
  (sin duplicados: comprueba inventario y cofre de Ender).
- **Efectos de impacto**: estallido del color del rol al golpear con habilidades, disparos y armas de rol;
  fogonazo e impacto en las armas de disparo.

### v15 — Pesca y rendimiento decreciente (implementado)
- **Pesca**: novena habilidad por uso. Sin mixins: se lee la estadística vanilla `FISH_CAUGHT`.
  Pasivas: suerte y captura doble. Hitos: Paciencia (XP vanilla), Aletas (Gracia del delfín),
  Tesoro hundido (5 %), Hijo del mar (Poder del conducto), Señor de las mareas (10 %, Corazón del mar).
  Pantalla K: 5 filas de tarjetas de 40 px.
- **Rendimiento decreciente de XP** por fuente repetida (Combate, Tiro con arco, Defensa y Pesca),
  configurable y activo por defecto. Lógica pura en `XpDiminishing` con 5 pruebas.

### Propuestas (evaluadas, no implementadas)
- Activar `attributeScaling = SOFTCAP` por defecto tras probarlo en el servidor.
- Pesca: un hito que acorte el tiempo de picada requeriría un mixin en `FishingBobberEntity`; se descartó
  en v15 para no añadir mixins.

## Cambios de este bloque (auditoría)

| Prioridad | Cambio | Estado |
|---|---|---|
| 1 Seguridad | Desbordamiento de enteros en la subida de nivel de la Hoguera (`{MAX, MAX, 50}` reasignaba puntos gratis) | Corregido + prueba de regresión |
| 1 Integridad | Modificadores de esbirros: quitar antes de añadir (idempotente) | Corregido |
| 1 Integridad | Auditoría de modificadores del jugador (identificadores estables, quitar+añadir) | Verificado, sin fallos |
| 1 Sincronización | Velocidad de rotura cliente/servidor (bloques fantasma) | Verificado correcto |
| 1 Exclusiones | Conceptos de "pacto" (Brujo, Nigromante) retematizados sin cambiar mecánicas; ids internos conservados | Hecho |
| 2 Configuración | Validación general de números (negativos/NaN → defecto con aviso en el log) | Hecho |
| 2 Balance | `attributeScaling` (LINEAR por defecto, SOFTCAP, SATURATION) | Hecho, desactivado por defecto |
| 2 Balance | `maxDamageMultiplier` = 6 (remates de ×29,5 medidos) | Hecho |
| 2 Balance | Desviar proyectiles: tope 50 % | Hecho |
| 6 Rendimiento | Estado del HUD de mecánicas: como mucho una vez por tick y jugador | Hecho |
| Pruebas | 17 pruebas unitarias JUnit 4 + `testImplementation` en Gradle | Hecho, 17/17 OK localmente |

## Decisiones

- **Exclusividad de legendarias.** La política pide conservar la exclusividad por servidor si existía.
  Existía hasta la v11, pero en la v12 el usuario eligió explícitamente convertirlas en nodos de árbol
  sin límite. Se respeta esa decisión por defecto y se añade `legendaryExclusive` para recuperar la regla
  de forma autoritativa (servidor, almacén persistente `UniqueState`, una por jugador y un dueño por
  legendaria, liberación al perder el nodo). Sin liberación por inactividad ni transferencia por muerte.
- **Ids internos con "pact"** (`pact_talisman`, `demonic_pact`, `dark_pact`) se mantienen solo para no romper
  objetos y rangos guardados; todo lo visible está retematizado.
- **Fórmulas principales:** no se cambian por defecto; las alternativas quedan como opciones documentadas.

## Problemas conocidos / pendientes
- Hasta la v15 todo compila en el PC del autor; falta probar en partida (ver docs/TESTING.md).
- ~~La marca del grimorio podría perderse al morir~~ **Corregido (v15.2):** se copia en
  `ServerPlayerEvents.COPY_FROM`, así que nunca se entrega un segundo libro.
- Pruebas JUnit 5 de Codex: siguen fuera del repositorio hasta que se compartan.

### v16 — limitaciones conocidas resueltas
| Área | Antes | Ahora |
|---|---|---|
| Defensa (XP) | Daba XP con golpes bloqueados por el escudo y en ticks de invulnerabilidad | `AFTER_DAMAGE`: solo daño recibido de verdad (daño base, antes de armadura) |
| Invocaciones | Un zombi esbirro bajo el agua junto a su dueño podía acabar como ahogado hostil | Se disuelve al empezar la conversión (`isConvertingInWater`), sin mixin |
| Bombardeo orbital | Explosión real: dañaba al lanzador, jugadores, aldeanos y esbirros | Impactos que solo dañan y empujan a enemigos (7 + 1,5·rango en 3 bloques) |

### v17 — anti-granjas de colocar y romper
| Área | Antes | Ahora |
|---|---|---|
| XP de habilidades | Colocar y romper troncos, tierra o piedra daba XP sin límite | Los bloques colocados por jugadores no dan XP al romperse (`PlacementTracker` + `PlacedBlockLog`, puro y con 4 pruebas) |
| Hitos | Veta rica (Minería 30) duplicaba minerales colocados con Toque de seda | Los bloques colocados no activan extras de hitos |
| XP de Ingeniero/Druida | Se daba al hacer clic con el objeto, aunque la colocación fallara | Solo con colocación confirmada al final del tick; Ingeniero con rendimiento decreciente |

### v18 — persistencia de esperas y muros temporales
| Área | Antes | Ahora |
|---|---|---|
| Tiempos de espera | En memoria con `server.getTicks()`: se perdían al reiniciar **y al desconectarse** (salir y entrar recargaba la definitiva de 180 s) | `CooldownBook` en un Data Attachment (`aptitudes:cooldowns`, `copyOnDeath`) con tiempo de juego absoluto del mundo principal; 5 pruebas |
| Legendaria e Inmortalidad carmesí | Mapas propios en memoria | Mismo almacén persistente (claves `legendary` y `crimson_immortality`); la espera de la legendaria también se ve en el HUD tras reconectar |
| Muro elemental | Programado en memoria: si el servidor se cerraba, el muro quedaba para siempre; sus bloques (cobre, amatista, obsidiana llorosa…) se podían picar | `TemporaryBlocks` (estado persistente por mundo) + `TemporaryBlockSchedule` (puro, 4 pruebas): retirada a su hora tras reinicios, sin drops ni XP al romperlos; hojas persistentes |

Decisiones: tope de espera aceptado de 1 día real (datos corruptos o mundos con otro reloj no bloquean
para siempre), máximo 256 esperas por jugador y 4096 bloques temporales por mundo; un bloque temporal
solo se retira si en su posición sigue el mismo bloque.

### v28 — sistema de combos
Golpes cuerpo a cuerpo encadenados a criaturas (ventana 2,5 s): +3 % de daño por golpe (máx. +15 %, dentro
del tope ×6). Con 5 golpes, el siguiente es un remate según la categoría del rol principal (golpe sísmico,
ejecución, descarga en cadena, golpe sagrado que cura, sobrecarga eléctrica), con espera de 4 s. Un golpe
recibido de más de 6 de daño rompe el combo. Cada golpe carga el recurso de rol (+2; Asesino +4). Sin combos
en PvP. HUD: «×N» junto a la mira y «¡REMATE!». `ability/Combos` + `logic/ComboCounter` (puro, 4 pruebas).
Contratos (v30): ver `docs/historico/V28_PROPUESTA.md`.

### v29 — grupos (implementación en la rama `codex/v29-grupos-v2`)

- Menú en `P`, invitaciones clicables con expiración de 60 s y comandos `/party`.
- Grupos de hasta cinco miembros persistidos en `PartyState` del Mundo Normal; el líder configura cuota de XP,
  fuego amigo y expulsiones.
- XP de combate y rol de combate compartida a miembros conectados, con bonificación de hasta 20 %; reglas puras
  de límites en `PartyRules`.
- La regla de aliados protege el fuego amigo, limita curas/aura a jugadores del grupo y alimenta el escalado de
  oleadas y Heraldos. HUD indica rol, vida y estado de conexión/dimensión.
- Build de esta rama pendiente de confirmación en el entorno (la base v41 está verificada por el autor).

### v27 — Mesa del gremio y atributos
- **Armaduras de rol solo en la Mesa del gremio**: tipo de receta `aptitudes:guild_crafting`
  (`GuildShapedRecipe`, mismo JSON que una receta con forma), cuadrícula 3×3 propia (`GuildDeskScreenHandler`
  y `GuildDeskScreen`) al hacer clic derecho en la mesa (`GuildDeskBlock`, mismo id). Las 80 recetas de
  armadura cambian de tipo; la mesa de trabajo ya no las fabrica. El grimorio indica «Mesa del gremio».
- **Atributos −30 %** por punto (ver `docs/BALANCE.md`). SOFTCAP sigue opcional.
- Corrección de documentación: con `pointsPerSkillLevel = 0` (defecto), Pesca y Encantamiento no cambiaron
  los puntos de atributo.

### v26 — colisión de las transformaciones
Mixin `PlayerEntity#getBaseDimensions` (con `require = 0`: si no existiera el método, el juego arranca igual
y se avisa una vez en el registro) + `morph/MorphSize` (servidor: forma guardada; cliente: forma recibida) +
`MorphSizeRules` (puro, 3 pruebas: ancho 0,3–1,2, alto 0,35–2,6, ojos dentro del cuerpo). Recalculo al
transformarse, destransformarse y entrar; el cliente corrige cada tick a los jugadores que aparecen después.

### v25 — texturas de las armaduras de rol
`tools/textures/gen_armor.py`: 80 iconos (16×16) y 40 capas del modelo puesto (64×32, mapa UV estándar).
Estilo según el peso del rol: pesada (placas tintadas, visera, cresta, remaches, gema en el pecho,
hombreras y cinturón con hebilla), media (cuero con escamas del color del rol) y ligera (capucha con la cara
abierta, túnica con franja dorada, fajín y puños). Semilla fija: las texturas salen iguales en cada
ejecución. Con esto, todas las texturas de objetos del mod están rehechas.

### v24 — animaciones de habilidades
Para TODAS las habilidades (antiguas y evolucionadas), centralizado en `CastFx.onCast`: gesto del brazo
visible para todos, sello rúnico animado (anillo y estrella de 6 puntas que giran y siguen al jugador) y un
remate por categoría de rol con sonido (marcial: tajo en arco; arcana: orbes que orbitan; sombra: humo y
estela; guardián: pilar de luz; oficio: chispas y engranaje). HUD: la ranura destella con el color del rol y
el icono rebota al lanzar. Árbol: al aprender un rango, el nodo late en dorado y emite una onda.

### v23 — el árbol crece al evolucionar
+5 nodos con Maestro y +5 con Definitivo en cada rol (200 en total): 120 pasivas sobre `PathEffect`
(×1,5 por rango en Maestro, ×3 en Definitivo) y 80 activas sobre 10 plantillas (`EvolvedAbilities`). Filas
bloqueadas visibles con candado hasta evolucionar; +10/+5 puntos de talento; 8 activas por rol con un
formato de equipamiento de 3 bits compatible con los mundos guardados (`LoadoutCodec`). Detalle en
`docs/V23_DISENO_ARBOL.md`.

### v22 — texturas de armas y objetos clave
86 texturas nuevas de 16×16 generadas con `tools/textures/gen_items.py`: plantillas a mano por arquetipo
(espada, mandoble, katana, daga, hacha, lanza, martillo, bastones, focos, armas de fuego, tomo, anillos,
amuletos, frascos…), rampas de 5 tonos por material con desplazamiento de matiz, luz arriba-izquierda,
contorno selectivo, brillos y halos. Armas de evolución con el color de su rol: Maestro con guarda dorada,
Definitivo con mandoble de guarda alada o foco doble con destellos. (Las 80 piezas de armadura de rol que quedaban
pendientes se borraron en V80: las sustituye la Armadura Ascendida.)

### v19 — interfaz y mobs con IA Brain
| Área | Antes | Ahora |
|---|---|---|
| Pantalla de roles | Mínimo 322 px de alto: con escala 4 en 1080p (270 px útiles) los botones inferiores quedaban fuera | Desplazamiento vertical (rueda fuera del árbol, RePág/AvPág) con barra; conserva zoom y posición del árbol |
| Mobs con IA Brain (piglins, brutos, hoglins, zoglins, warden) | Ignoraban el Soborno y el camuflaje: no usan `setTarget` | `BrainTargetFilter`: cada 5 ticks borra `ATTACK_TARGET` (y `ANGRY_AT` contra esa víctima) si `shouldBlockTarget` protege al objetivo |

Decisión: sin mixin sobre el cerebro (no sabe a qué entidad pertenece y un nombre equivocado impediría
arrancar). Coste: un barrido de 32 bloques por jugador cada 5 ticks, solo mobs con memoria de objetivo.

Decisiones v17: sin mixins (se compara el bloque antes y después del clic); las plantas no se registran
(un brote se convierte en el tronco de un árbol natural y los cultivos son el juego normal de Agricultura);
registro en memoria con tope de 100 000 posiciones por mundo (FIFO).
- ~~La pantalla del árbol no conoce `legendaryExclusive`~~ **Corregido (v15.1):** la sincronización de
  legendarias incluye el modo exclusivo; el botón Mejorar se desactiva y la ficha del nodo dice quién la
  tiene o que ya tienes otra. Al reservar o liberar una legendaria se avisa a todos los jugadores. El
  servidor sigue validando (`claimLegend`).
- `UniqueState` puede contener dueños antiguos de antes de la v12: si se activa `legendaryExclusive`,
  liberar con `/unique revoke <legendaria>` los que sobren.
- Clases grandes (`RolesScreen` 850 líneas, `NewRoles` 900): dividir solo cuando se toquen por otro motivo.

### v32 — Runas para armas (RETIRADO)
- Cuatro runas fabricables en la Mesa del gremio y engarzables al hacer clic en la mesa con un arma de rol en una mano y una runa en la otra.
- Dos ranuras persistentes por arma; una runa de cada tipo como máximo. Efectos: Fuego (ignición 3 s), Robo de vida (1 salud/4 s), Aceleración (+10 % ataque; focos −2 ticks) y Fuerza (+1 daño).
- Prueba pura: `rune/RuneRulesTest`. Build y pruebas pendientes.

### v33 — Jefes propios (implementado en rama local)
- Tres arquetipos de jefe aparecen en las estructuras existentes: Centinela de la Torre (torre), Oráculo del Santuario (santuario) y Campeón del Campamento (siete variantes temáticas desde V90).
- Cada uno usa tres fases persistentes por umbrales de salud, avisos de transición y ataques de área en fase final. Reutiliza la entidad base y barra de campeón vanilla/élite; no registra entidades nuevas.
- Cada jefe suelta un núcleo distinto. En la Mesa del gremio, cada material se aplica una vez a un arma de evolución y suma +0,5 daño; máximo +1,5 con los tres.

### v34 — El Eclipse (evento del mundo)
- Eclipse solar cada 10 días (desde el día 10), de 6:00 a 18:00 en el Mundo Normal, con aviso la tarde anterior.
  Fases: Penumbra, Totalidad (oleadas cada 30 s, 50 % élites y 10 % campeones), Heraldo a mediodía y Retirada.
- Criaturas del eclipse con +50 % de vida y daño, casco oscuro irrompible (no arden de día) y tope de 12 por
  jugador. Se disuelven al terminar o si se cargan fuera del evento.
- Heraldo del Eclipse: nuevo `BossKind.ECLIPSE_HERALD` (al final del enum), uno por grupo de jugadores (64
  bloques), con vida ×1–×4 según el grupo. Suelta el Núcleo del eclipse (cuarto núcleo; el tope sigue en 3 por arma).
- Recompensas: Fragmentos del eclipse, Runa del Eclipse (`RuneKind.ECLIPSE`, al final del enum; +15 % de daño
  contra élites, campeones y jefes) y XP de rol y Combate para los supervivientes.
- Cielo rojo con mixins de cliente (`require = 0`, sin `@Shadow`): cielo, nubes, niebla y sol eclipsado;
  viñeta, ceniza y relámpagos visuales sin mixins. Opción de cliente `eclipseSkyEffects`.
- Comando `/aptitudes eclipse [status|next|start|stop]` (iniciar y detener: permiso 2).
- Lógica pura `event/EclipseRules` con `event/EclipseRulesTest` (8 pruebas). Especificación: `docs/V34_ECLIPSE.md`.
- Integrado con grupos (v29), contratos (v30) y logros (v31); «Templado en la
  Hoguera» (trofeos ganados en combate), más adelante.

### v35 — Runas+ (RETIRADO)
- Tres runas nuevas al final de `RuneKind`: Escarcha (Lentitud), Trueno (descarga en cadena a monstruos) y
  Guardia (absorción). Recetas en la Mesa del gremio; texturas generadas con `gen_items.py`.
- Quitar la última runa: Mayús + clic derecho en la Mesa del gremio con el arma en la mano y la otra vacía
  (`UseBlockCallback`, porque al agacharse con objetos el juego no llama a `onUse`). Cuesta esmeraldas y la runa
  se pierde; se retira también su modificador de atributo.
- Valores de todas las runas configurables (17 campos con límites).
- Las esperas de las runas pasan a memoria por jugador: antes se escribían en el arma en cada golpe y el
  objeto se «re-equipaba» en la mano.
- Prueba pura nueva: `rune/RuneBalanceTest` (6 pruebas).

### v36 — Anti-granjas persistente
- `logic/PlacedBlocksState` (`PersistentState` por mundo, `long[]` en orden de inserción) guarda el registro de
  bloques colocados; se carga con `ServerWorldEvents.LOAD` y se olvida en `UNLOAD` (tras guardar), para no
  mezclar partidas distintas abiertas en el mismo cliente (antes el registro estático se compartía).
- `PlacedBlockLog` gana `snapshot`, `load` y `clear`; prueba nueva `logic/PlacedBlockPersistenceTest` (3 pruebas).
- Limitación que sigue: un bloque movido con pistón deja de estar marcado.

### v37 — Sonidos propios
- 7 sonidos originales generados por síntesis con `tools/audio/gen_sounds.py` (numpy + ffmpeg/libvorbis,
  mono 44,1 kHz, semilla fija: el resultado es idéntico en cada ejecución). Registro en `sound/ModSounds`,
  declaración en `assets/aptitudes/sounds.json` y subtítulos traducidos.
- Uso: aviso, inicio y totalidad del Eclipse y Heraldo (categoría Hostil), remate de combo (además del sonido
  de cada categoría) y engarzar/quitar runas (antes, sin sonido / afilador vanilla).
- Pendiente opcional: sustituirlos por grabaciones propias manteniendo los mismos nombres de archivo.

### v38 — Versión publicable
- Versión `1.3.7` (`gradle.properties`, decisión del autor); `CHANGELOG.md` con el historial; icono 128×128 generado
  (`tools/textures/gen_icon.py`); autor, icono y enlaces en `fabric.mod.json`.
- Guía de publicación: `docs/PUBLICACION.md` (incluye decisiones del autor: licencia y visibilidad del repositorio).

### v39 — Interfaz con escala grande
Revisión estática de tamaños (Minecraft garantiza al menos 320×240 de GUI; casos reales: 1080p a escala 4 →
480×270, 768p a escala 3 → 455×256, 720p a escala 3 → 426×240).

| Pantalla / HUD | Tamaño | Resultado |
|---|---|---|
| Pantalla K (`AptitudesScreen`) | 430×262 fijo | No cabía en alto con 768p/720p a escala 3 ni con poco margen a 1080p/4 → **desplazamiento vertical** con la rueda y barra dorada, como la pantalla de roles |
| Roles (`RolesScreen`) | mín. 440×322 | Ya se desplaza (v19) |
| Grimorio (`GuideScreen`) | mín. 380×236 | Índice de 22 capítulos con filas de 9 px en la ventana mínima (T3); cuerpos con ajuste y desplazamiento; en ancho < 380 se recorta un poco |
| Mesa del gremio, accesorios | 176×166 | Caben |
| Ajustes del HUD | 8 filas (≈ 176 px) | Caben en 240 |
| HUD del Eclipse | centrado abajo | Estaba a la altura de la barra de acción (h − 72) y tapaba los avisos de runas → **subido a h − 92** |
| HUD de combos | junto a la mira | Sin cambios |

Pendiente: comprobarlo en el juego (ver `docs/TESTING.md`, v39).

### v40 — Pantalla de configuración
- `client/screen/ConfigScreen`: todas las opciones (lista generada a partir de `AptitudesConfig`, con buscador
  y desplazamiento), pestaña ⚙ en la pantalla K, `/aptitudes config` y Mod Menu (opcional, `modCompileOnly`
  11.0.3, entrypoint `modmenu`).
- Autoridad del servidor: `ConfigEditPayload` (C2S) → permiso 2 → `ConfigFieldRules.parse` → `validated` →
  guardar → `ConfigSyncPayload` (S2C) a todos. Prueba pura: `config/ConfigFieldRulesTest` (4 pruebas).
- `ClientServerConfig`: la configuración del servidor en el cliente; los tooltips de las runas la usan.
- Limitaciones: las opciones se muestran con su nombre técnico (descritas en `docs/CONFIGURATION.md`); traducir
  sus nombres queda para la v45.

### v41 — Eventos rotativos
- `event/WorldEventManager`: cada fecha de evento elige uno al azar (pesos configurables, sin repetir el
  anterior, reproducible con la semilla del mundo; `event/WorldEventRules` con 5 pruebas) y da el aviso de la
  tarde anterior para cualquier evento. El Eclipse solo empieza si la rotación lo eligió; su estado guardado no cambia.
- **Niebla de almas** (noche) y **Lluvia de brasas** (día), con estado propio (`WorldEventState`).
- Cliente: colores de cielo, niebla, nubes y viñeta por evento; partículas propias; el sol eclipsado solo en el Eclipse.
  `EclipsePayload` lleva el tipo de evento.
- Comando `/aptitudes event [status|start <evento>|stop]`; `/aptitudes eclipse` informa del próximo evento.

### v44 — Tutorial guiado (T4, fases 1 y 2 implementadas)
- `tutorial/TutorialRules`: seis pasos con claves estables, siguiente objetivo, observaciones fuera de orden,
  cobro único en orden y omisión irreversible. `TutorialData.CODEC` conserva observaciones, cobros y omisión.
- Attachment `aptitudes:tutorial` inmutable, con `copyOnDeath`. `TutorialManager` solo acepta eventos del
  servidor; revisa el grimorio y los cobros pendientes cada 20 ticks, sin conceder XP ni repartir al grupo.
- Ganchos en `SoulsManager.levelUp`, `RoleManager.setRole`, activas ordinarias tras éxito, `Combos` al llegar
  a cinco y `GuildCrafting` tras retirar el resultado de una receta válida y consumir los ingredientes.
- Primera entrada: reconoce nivel de alma > 0 y rol principal previos. Inventario lleno: conserva el cobro
  pendiente. Las acciones nuevas y los pagos excluyen creativo/espectador y jugadores muertos.
- Fase 2: HUD desde datos personales S2C, interruptor `showTutorial` en archivo y Mayús + O,
  comandos propios `status|skip` sin destinatarios externos, omisión irreversible y textos en ocho idiomas.
  Vista pura probada; presentación y ciclos completos con jugadores pendientes de verificar en partida.
  Pruebas en partida de muerte, reinicio, inventario lleno y Mayús + clic pendientes.

### T3 — Grimorio actualizado a v46
- Dos capítulos añadidos al final del índice: «Sendas y piedras angulares» y «Logros»; 22 en total.
  Explican exclusividad, siete escalones, bifurcación, las diez piedras con valores de `docs/BALANCE.md`
  y los 17 logros del catálogo. «Árbol de talentos» refleja nivel 50 y hasta 66 puntos por defecto.
- «Eventos del mundo» conserva la clave `eclipse` y describe v41.1–v41.2: solo no muertos en la Niebla,
  meteoritos pequeños/grandes/enormes y criaturas del Nether, armadura y Totalidad del Eclipse.
- Textos en inglés y las siete variantes de español. Índice de 9–12 px por fila según la altura;
  títulos medidos con la fuente vanilla y cuerpo ajustado/desplazable. Revisión visual en partida pendiente.

### T2 — Pruebas de guardado de contratos y grupos
- `contract/ContractDataCodecTest`: ida y vuelta JSON con el codec real; conserva ofertas, progreso,
  reputación, contadores y marcas diarias; valida límites al cargar y evita repetir cobros tras recargar.
- `party/PartyStateNbtTest`: escritura y carga NBT de varios grupos, líderes, nombres y opciones;
  tolerancia a campos ausentes, porcentajes acotados, máximo de cinco miembros y pertenencia única.
- Error reproducido por la prueba de ida y vuelta y corregido en `PartyState`: el nombre guardado del
  líder se omitía al cargar por figurar ya como miembro; se conserva sin admitir miembros duplicados.
- No sustituye las pruebas en partida de muerte (`copyOnDeath`), reconexión y reinicio del servidor.

### v46.2 — Iconos propios de las Sendas (Codex) integrados
- T1 implementada: fase 1, 180 PNG S1–S3 desde `paths(...)`, marco de esquinas y catálogo/`--check`/hoja de 480 iconos; los 300 anteriores conservan sus píxeles. Fase 2, `RolesScreen` dibuja S1–S3 con `NodeIconRenderer.draw` sin cambiar la distribución; comprobación visual en partida pendiente.
- 300 iconos generados (`tools/textures/gen_node_icons.py`, revisados: regenerados aquí, idénticos píxel a píxel;
  tabla de plantillas igual a `KeystoneRules`) y `client/screen/NodeIconRenderer` (respaldo al icono de objeto).
- (Hasta v66) `PathsScreen` dibujaba los escalones con `NodeIconRenderer.draw` (S1–S3 disponen de PNG desde T1 fase 1).

### v46.1 — Piedras angulares

- Iconos propios de Sendas, fases 1–3: generador y 300 PNG S4/S5x/S5y/S6/S7, con 10 glifos S7, diccionario de las 60 piedras angulares de §10, vista previa y `--check`; `client/screen/NodeIconRenderer` dibuja con respaldo y caché invalidada al recargar recursos; pendiente la integración en pantallas.
- `role/KeystoneRules` (puro) + `role/KeystoneRulesTest` (5 pruebas): tabla rol/senda → plantilla, Sobrecarga,
  Baluarte, esperas y valores acotados. `PathRules.Step.S7` (nivel 50, 1 rango); `PathRulesTest` ampliada.
- `RoleTree`: nodo S7 de tipo `PATH` con 1 rango (sin tipo nuevo para no romper los `switch` sobre
  `RoleNode.Kind`), al final de la lista; `keystone(id)` y exclusividad/requisito del S7.
- `ability/Keystones`: ganchos en muertes (Carnicería, Detonación, Contagio, Fortuna), daño recibido (Baluarte),
  daño de esbirros (Legión), `AbilityManager.execute` (Sobrecarga), `PathEffects` (Espectro y Tempestad),
  `Minions.spawn` (Legión) y un tick cada 10 (Santuario y HUD). Estados en memoria, como las runas.
- `KeystonePayload` + `client/hud/KeystoneHud`; iconos por plantilla en `NodeIcons.keystone`.
- 10 sonidos (`tools/audio/gen_sounds.py`, ahora acepta nombres para generar solo los nuevos), 19 campos
  `keystone*` y textos (`tools/lang/gen_path_lang.py`).
- Ajuste de diseño: Tempestad salta también en el 15 % de los golpes y Espectro da +5 % de esquiva, para que
  funcionen en las sendas sin crítico o sin esquiva. Cambiaformas B: «Metamorfosis Afortunada» (antes repetía el
  nombre de un nodo del Domador).

### v46.0 — Nivel 50 y Sendas exclusivas
- `role/PathRules` (puro) + `role/PathRulesTest` (7 pruebas): escalones, exclusividad, bifurcación (S6 acepta
  cualquiera de las dos ramas) y migración.
- `RoleTree`: escalones S4, S5x, S5y y S6 de las 60 sendas (`deeper(...)`), **añadidos al final** de la lista de
  nodos de cada rol (hay código que usa el índice: la mecánica es el 18); sin posición en la cuadrícula.
  `PathSpec` lleva el escalón y su multiplicador (S6 ×1,5, aplicado en `PathEffects`).
- `RoleManager.upgrade`: requisito con `RoleTree.prerequisiteMet`, `PATH_LOCKED` (otra senda) y
  `BRANCH_LOCKED` (otra rama). `ensureConsistent`: reembolso automático de las sendas sobrantes con aviso.
- Configuración: `maxRoleLevel` 50 y `configRevision` (`config/ConfigMigration` + `ConfigMigrationTest`): los
  archivos anteriores con 30 pasan a 50.
- Cliente (hasta v66): `screen/PathsScreen` (vista de sendas, 426×232, desplazable; en v67 pasa al árbol unificado) y botón «Sendas» en `RolesScreen`.
- Textos: `tools/lang/gen_path_lang.py` (240 nodos, 60 frases de senda, interfaz; lee los efectos de
  `RoleTree.java`).

### v41.2 — Eclipse y Lluvia de brasas más fuertes
- `event/StrongEventRules` (puro) + `event/StrongEventRulesTest` (5 pruebas): criaturas del Eclipse por fase,
  bonificación de la Totalidad, armadura por fase, tamaño de meteorito, potencia, caída, botín, restos y
  criaturas del Nether.
- `EclipseManager`: armadura (modificador `aptitudes:eclipse/armor` y piezas visibles sin soltar),
  resistencia al empuje en la Totalidad (`aptitudes:eclipse/knockback`), esqueletos wither.
- `WorldEventManager`: meteoritos con tamaño, magma temporal con `TemporaryBlocks` (nunca sustituye bloques),
  piglins y hoglins inmunes a la zombificación, tope por zona.
- 6 campos de configuración nuevos (`eclipseTotalityBonus`, `eclipseMobArmor`, `eclipseArmorChance`,
  `emberRainLargeChance`, `emberRainHugeChance`, `emberRainMobChance`).

### v41.1 — Corrección del HUD y Niebla de no muertos
- `HudConfigScreen`: distribución calculada por filas (título, escala entre − y +, 6 interruptores, ayuda y
  Restablecer/Hecho); antes las posiciones eran fijas desde el centro y se solapaban.
- Niebla de almas: `event/SoulFogRules` (puro) elige la criatura por clima del bioma (agua, cálido, frío,
  templado); solo zombis, esqueletos y sus variantes (sin fantasmas). `event/SoulFogRulesTest` (5 pruebas).

### v31 — Logros
- Pestaña de avances «Aptitudes» (18 avances: la raíz y 17 logros) en `data/aptitudes/advancement/aptitudes/`,
  generados por `tools/advancements/gen_advancements.py`. Criterio `minecraft:impossible` («done») que concede el
  servidor con `achievement/Achievements.grant`; la raíz usa `minecraft:tick` para que la pestaña aparezca al entrar.
- Catálogo puro `achievement/Achievement` (ids, padres, marcos, iconos y umbrales) y
  `achievement/AchievementCatalogTest` (3 pruebas: árbol, JSON y traducciones en los 8 idiomas).
- Ganchos: `SoulsManager.rest/levelUp`, `RoleManager.setRole/evolve`, `Combos` (remate), `RuneSocketing.socket`,
  `BossManager.onDeath` (rematador y grupo conectado), fin con éxito de `WorldEventManager`/`EclipseManager`,
  `PartyManager.accept` (los dos jugadores), `ContractManager.claim` y `ProgressManager` (nivel 50).
- Retroactivo: al entrar se revisan rol, evolución, nivel de alma, habilidades y contratos (`Achievements.checkState`).
- Los ids de los logros forman parte del progreso guardado: no se renombran ni se borran.

### v30 — Contratos del gremio (Codex, revisado y corregido)
- Bloque `aptitudes:contract_board`, pantalla (420×230), payloads `ContractActionPayload` (C2S) y
  `ContractViewPayload` (S2C), attachment `aptitudes:contracts` con `copyOnDeath`.
- `ContractRules` (puro): ofertas deterministas por jugador y día (la primera, de la dificultad máxima), tipos por
  dificultad (Jefe solo Legendario; Evento desde Difícil), objetivos alcanzables, rangos de reputación.
  `contract/ContractRulesTest` (7 pruebas).
- Correcciones de la revisión: un contrato aceptado guarda la oferta completa (no cambia al subir la reputación
  ni caduca al cambiar de día); cada oferta solo se acepta una vez al día (antes se podía aceptar y cobrar sin
  límite); las entregas no quitan objetos si no llegas a la cantidad; objetivos de Evento, Jefe y Forja
  alcanzables; la Caza solo cuenta criaturas objetivo; el Oficio no cuenta XP de comandos; textos traducibles y
  nombres de objetivo en la pantalla.

## V103: Chamán (elementos, evolución y mezclas)

- ✔ Fase 1 en código: 5 elementos base, cambios por nivel, mezcla al vuelo con 10 fusiones, ventaja y rueda. Falta la prueba en partida.
- ✔ Fase 2 en código: afinidad por uso, tres niveles, pasivas, utilidad, entorno y aspecto. Falta la prueba en partida.
- ✔ Fase 3 en código: Luz y Sombra a nivel 40 y 50, con sus pasivas y cuatro fusiones. Falta la prueba en partida.
- ✔ Fase 4 en código: Técnica elemental, Tótem, Forma y Guarda por elemento, Reacción con espera y tres supremas. Falta la prueba en partida.
- Pendiente: probar las cuatro fases y el icono definitivo de la Técnica. Diseño en `docs/V103_CHAMAN_ELEMENTOS.md`.
