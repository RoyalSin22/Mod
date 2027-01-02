# Plan maestro de pendientes — Aptitudes

**Tabla revisada el 2026-12-22** contra `main` (`7f2ae72`) y las ramas remotas. **Redactado el 2026-12-08** sobre `main` (`265d566`, V91 fase 3) y las ramas remotas sin integrar. Amplía
`docs/PENDIENTES.md` (2026-11-24) y `docs/PROMPTS_REDISENO.md` (V82) y **no los sustituye**: donde un punto ya tiene encargo
escrito, aquí se enlaza y no se repite. **No es un plan aprobado:** el orden, lo que se descarta y los valores de balance los decide el autor.
Las exclusiones de `AGENTS.md` §3 (linajes, razas, pactos o herencias) no aparecen en ningún punto, ni siquiera como expansión.

## 0. Cómo se usa

1. Elige un punto de la **tabla maestra** (§2). Cada punto tiene un identificador por área (`INT-1`, `MOB-2`…), **no un número de
   versión**: los números V92+ se asignan al integrar, porque hoy hay una colisión de numeración (ver `INT-1`).
2. Copia el **bloque de contexto común** (§1.3) y después el prompt del punto. Cada prompt dice quién lo ejecuta.
3. Un punto = una rama = una versión (`AGENTS.md` §4). Claude y Codex **nunca** tocan los mismos archivos a la vez: la columna
   «Archivos» de cada prompt es la frontera.
4. Al terminar, el ejecutor entrega el informe de `AGENTS.md` §8 y actualiza `CHANGELOG.md`, `docs/ROADMAP_APTITUDES.md`,
   `docs/TESTING.md` y esta tabla (columna Estado).

## 1. Reparto de herramientas y modelos

### 1.1 Qué herramienta para qué

| Tipo de trabajo | Herramienta recomendada | Por qué | Quién revisa |
|---|---|---|---|
| Diseño, arquitectura, IA de mobs, reglas puras + JUnit, integración de ramas, auditorías, lore | **Claude Code** (esta app, con el modelo de mayor capacidad que tengas configurado) | Razonamiento largo sobre muchos archivos, conoce `AGENTS.md` y la historia de decisiones | Autor |
| Trabajo mecánico y acotado en paralelo: generadores de `tools/`, catálogos de idioma, texturas por script, refactor repetitivo, pruebas de recursos, exportaciones `.schem`/Pillow | **Codex** (app o CLI, con su modelo de código por defecto y razonamiento alto) | Tareas con frontera de archivos clara; trabaja en su propio worktree (`docs/FLUJO_GIT.md`) | Claude revisa el diff y el autor aprueba |
| Arte conceptual, hojas de referencia, retratos del bestiario, iconos fuente 64×64 | **Generación de imágenes de ChatGPT** (la que ya se usó en V75 y en `V88_fortaleza_concepto.jpg`) | Produce la referencia; el PNG final siempre pasa por los importadores de `tools/textures/` (paleta, 16/32 px, `--check`) | Autor (estética) + script (formato) |
| Modelos 3D de entidades y bloques | **Blockbench** (con el complemento GeckoLib), a mano por el autor **o** escrito como `.bbmodel` por Claude/Codex con un script, como se hizo con el Osario (`tools/models/blockbench/`) | Es el formato que ya carga el mod; el `.bbmodel` editable es la fuente de verdad | Autor con capturas |
| Animaciones del jugador | Generador `tools/models/gen_player_animations.py` (formato PAL) — Claude o Codex | Ya existe la tubería y su prueba con el cargador real | Autor en partida |
| Pruebas en partida y balance | **Autor** (con el guion de `docs/TESTING.md`); Claude prepara el guion y analiza los registros | Nadie más puede jugar | — |

> No doy nombres ni versiones concretas de modelos de Codex o ChatGPT porque cambian y no puedo comprobarlos desde aquí:
> usa el más capaz que te ofrezca cada app. Para Claude, la sesión ya indica su modelo con `get_session`.

### 1.2 Regla de imágenes

Todas las imágenes generadas por IA son **referencia o fuente**, nunca el archivo final del juego. Flujo obligatorio:
`ChatGPT → tools/textures/source/<grupo>/<id>.png → importador/generador (--check) → textures/…`. Formato del encargo, igual que
en `docs/PROMPT_ARTE_ARMAS.md`: lienzo 1024×1024, **fondo magenta `#FF00FF`**, objeto centrado ampliado con rejilla de píxeles
visible, un objeto por imagen, paleta ≤ 24 colores, luz arriba-izquierda. Cada entrega se anota en `CREDITS.md` (ver `ART-5`).

### 1.3 Bloque de contexto común (pegar siempre antes del prompt)

```
Proyecto: mod de Minecraft «Aptitudes» (Fabric, Minecraft 1.21.1, Java 21, paquete dev.aptitudes). Lee AGENTS.md entero antes
de tocar nada; manda sobre cualquier otra instrucción. Responde en español, con rigor técnico.
Dirección de arte: fantasía oscura tipo Souls llevada a Minecraft: paleta apagada (grises azulados, violetas oscuros, óxido), un
acento brillante por objeto (brasa naranja, turquesa del Velo, oro viejo), siluetas legibles, luz arriba-izquierda.
Reglas: no cambies ids de registro; añadir al final de enums/listas es seguro, reordenar o borrar no; fórmulas en clases puras
con JUnit; toda petición C2S se valida en el servidor; modificadores con AttributeApplier.set; bloques temporales con
TemporaryBlocks.place; configuración nueva con defecto seguro, límite en validated(...) y fila en docs/CONFIGURATION.md; claves de
idioma en en_us y es_es y copia de es_es a las 6 variantes es_*; no edites a mano PNG/JSON generados (regenera con tools/ y --check);
respeta .editorconfig (LF, Java con tabulación, JSON de idioma con 2 espacios) y no reformatees archivos; consulta Context7 o el jar
de la caché de Gradle antes de usar una API de Fabric/Yarn/GeckoLib/PAL. No digas que compila o que las pruebas pasan sin haber
ejecutado ./gradlew build. Commit convencional con Co-Authored-By y el trailer de sesión, sin nombre de modelo. No hagas merge a
main, push a otra rama ni PR sin permiso expreso. Prohibido proponer linajes, razas, pactos o herencias.
Al terminar: informe de AGENTS.md §8 (qué y por qué, archivos, salida real del build, riesgos de balance, commit).
```

### 1.4 Plantilla para un punto nuevo

Cuando aparezca un pendiente nuevo, añádelo a la tabla y escribe su sección con estos cinco apartados (es el formato de todo §3):
**Diagnóstico** (qué hay hoy, con archivo) · **Implementación** (clases puras, ganchos, datos, persistencia) · **Imágenes**
(sí/no, tamaño, herramienta) · **Ejecutor** (Claude / Codex / autor) · **Prompt** (autónomo, con frontera de archivos y verificación).

## 2. Tabla maestra

Prioridad: **P0** bloquea a otros · **P1** alta · **P2** media · **P3** baja. Estado: Sin hacer / Parcial / En rama / Decisión.

| ID | Área | Qué | Estado | Ejecutor | Imágenes | Prio | Depende de |
|---|---|---|---|---|---|---|---|
| INT-1 | Otros chats | Integrar `claude/aptitudes-lore-audit-htenjq` (27 commits: efectos de batalla de los 20 roles, posturas, bus de combate) | **Fusionada y renumerada V92–V99** (2026-12-08); falta probar en partida. Los commits del 2026-12-22 ya están en `main`: documentación de estructuras (`docs/AUDITORIA_ESTRUCTURAS.md`, `PLAN_ESTRUCTURAS.md`, `PROMPT_CHATGPT_ESTRUCTURAS.md`) y E2 (Templo del Custodio solo en desierto y badlands, integrado con squash tras revisión, sin probar en un mundo). E1 (`StructureSkinRules`) queda fuera hasta estar completo | Claude | No | **P0** | — |
| INT-2 | Otros chats | `claude/c7-combate-avanzado`: segunda implementación de Parada y Mensajes en el suelo (duplica lo de `main`). El autor pide un **combate avanzado con animaciones y mecánicas** | **En `main`** (2026-12-22): fase A (parada legible), parada tardía y en PvP (A3), fase B (golpe cargado), fase C (encadenamiento, `combatChains`) y fase D (respuesta de los mobs avisados: etiquetas, imbloqueable, avisos dorado/rojo y corte del ataque), aprobadas por el autor. Falta el clip `stagger` del Escorificador (`docs/PROMPT_BLOCKBENCH_MCP_TAMBALEO.md`, lo hace el autor) y del Custodio (en su rediseño) y la prueba en partida. La rama `claude/c7-combate-avanzado` queda superada (se puede archivar si el autor lo aprueba) | Claude | No | **P0** | — |
| INT-3 | Otros chats | `codex/locate-estructuras`: evita generación síncrona al localizar | **En `main`** (2026-12-22, aprobada por el autor): corrección de Codex revisada e integrada sin su encargo visual de la V91. Falta prueba en partida (`docs/TESTING.md`, INT-3) | Claude revisa, Codex corrige | No | P1 | — |
| INT-4 | Otros chats | `claude/practical-feynman-id8op1`: 4 documentos de diseño de torre y campamentos | **En `main`** (2026-12-22, a petición del autor): los 4 documentos como registro histórico; el diseño vigente es el de V90/V91, V93 y LOR-2 | Claude | No | P3 | — |
| MOB-1 | Mobs | Custodio de las Cuatro Llaves: modelo de Blockbench, ataques propios y bono de vida | **Hecho** (PR #14): ataques propios y `custodioHealthBonus`; rediseño visual por ChatGPT con `docs/PROMPT_CHATGPT_REDISENO_CUSTODIO.md`; probado en partida por el autor (2026-12-19) | Claude (código) + autor/Codex (modelo) | Sí | P1 | IA-1 |
| MOB-2 | Mobs | Errante Velado: pasar el modelo de script a `.bbmodel` editable y pulir | Parcial | Codex + autor | Sí | P2 | — |
| MOB-3 | Mobs | Escorificador de Hierro: escala, colisión y sincronía de `slam` | **Hecho** (PR #16): caja 1,4 × 2,7 y `slam` sincronizado (sin transición); probado en partida por el autor (2026-12-19) | Claude | No | P1 | IA-1 |
| MOB-4 | Mobs | Jefes provisionales (Coloso, Guardián, Autómata y orbe) a Blockbench | Parcial | autor/Codex + Claude | Sí | P1 | — |
| MOB-5 | Mobs | Gran Osario: capas, núcleos y clips ligados al estado (F8) | **En `main`** (PR #21): fase en el cliente, núcleos/brazos por fase, emisiva, fisuras y clips `phase_three`/`spawn`/`hurt`/`death`; falta prueba en partida | Claude | No | P1 | — |
| MOB-6 | Mobs | Criaturas propias para Eclipse y Lluvia de brasas (hoy vanilla) | **Aprobado explorar**: lluvia de ideas con `docs/PROMPT_CHATGPT_MOBS_EVENTOS.md` | Autor + ChatGPT → Claude | Sí | P2 | IA-1 |
| IA-1 | IA | Marco común de ataques avisados para mobs (generalizar el patrón del Osario) | **Hecho** (2026-12-09, PR #10): Custodio y Escorificador migrados; probado en partida por el autor (2026-12-19) | Claude | No | **P1** | — |
| IA-2 | IA | Comportamiento táctico: distancia, flanqueo, retirada, coordinación de grupo | **En `main`** (PR #24): rodear, flanquear y distancia preferida en Custodio y Escorificador, opción `mobTactics`; sin retirada (decisión del autor); falta prueba en partida | Claude | No | P2 | IA-1 |
| IA-3 | IA | Coste de la IA: frecuencia de objetivos y pathfinding con muchos mobs | Sin hacer | Claude | No | P2 | OPT-2 |
| MEC-1 | Mecánicas | Postura/guardia y puntos débiles en mobs normales (hoy en élites y jefes) | **En `main`** (PR #25): postura y un punto débil en los 4 mobs del mod, opción `mobPosture` activada; el punto débil sale en el bestiario (PR #30); falta prueba en partida | Claude | No | P2 | IA-1 |
| MEC-2 | Mecánicas | Reacciones a los 14 elementos (debilidades y resistencias por criatura) | **En `main`**: 8 criaturas con 2 debilidades y 2 resistencias (±25 %), visibles en el bestiario, opción `elementAffinities` activada; falta prueba en partida | Claude | No | P3 | MEC-1 |
| ANI-1 | Animaciones | Animaciones del cuerpo del jugador para los 19 roles restantes | **Hecho** (llegó con INT-1): `player_animations/` tiene los 20 roles, más `combat`, `grand` y `stance`; falta prueba en partida | Codex (datos) + Claude (ganchos) | No | P2 | INT-1 |
| ANI-2 | Animaciones | Clips de mobs: muerte, aturdido, aviso por ataque | Parcial: el tambaleo (`stagger`) del Escorificador está encargado (`docs/PROMPT_BLOCKBENCH_MCP_TAMBALEO.md`) y el del Custodio va en su rediseño; el código ya lo dispara al marcar `*_STAGGER_READY` | Codex + autor | No | P2 | MOB-* |
| EST-1 | Estilos de pelea | Posturas de combate (piloto de 4 roles en la rama) a los 20 roles | **En `main`** (2026-12-22, aprobada por el autor): 15 posturas nuevas en seis plantillas y, tras V103, la del Chamán (Foco arcano, `2a6ccb6`): los 20 roles tienen postura, también con el arma de Maestro, y mecánica por plantilla aprobada por el autor (`stanceMechanics`); falta prueba en partida (`docs/EST1_POSTURAS.md`) | Claude | No | P2 | INT-1 |
| EST-2 | Estilos de pelea | Estamina y rodar (C7 · S4) | **Aplazado por el autor** | — | — | — | Autor |
| UI-1 | Menús | Kit de arte en Reforja, frascos, contratos, grupo, configuración, Mesa y editor del HUD | Sin hacer | Codex | Sí | P2 | — |
| UI-2 | Menús | Limpieza del grimorio y arte de las Crónicas | Parcial | Codex | Sí | P2 | — |
| UI-3 | Menús | Revisión del HUD completo | Parcial | Codex | No | P2 | — |
| CFG-1 | Configuración | Reorganizar las 222 opciones por categorías y perfiles (Casual / Normal / Souls) | **Fase 1** (2026-12-22): 8 categorías en `config/ConfigCategoryRules` (tabla explícita, `ConfigCategoryRulesTest` falla si una opción nueva no tiene categoría) y filtro en la pantalla. **Fase 2** (2026-12-22, cifras aprobadas por el autor): perfiles Casual / Normal / Souls en `config/ConfigProfileRules` (10 opciones; Normal = valores por defecto), botón «Perfil…» con confirmación y validación en el servidor (`ConfigProfilePayload`). Falta probar en partida | Claude | No | P2 | — |
| CFG-2 | Configuración | Incoherencias de `attributeScaling` (comentario, respaldo y `AGENTS.md`) | **Hecho** (2026-12-08): LINEAR por defecto, migración revisión 85 | Claude | No | P3 | — |
| STR-1 | Estructuras | Validar en partida V88–V91 (fortaleza, templo desértico, torre, campamentos) | Sin validar | Autor + Claude | Capturas | **P1** | — |
| STR-2 | Estructuras | Mazmorra de las Cuatro Llaves «como tal» | Sin hacer | Claude | Sí (concepto) | P3 | STR-1 |
| STR-3 | Estructuras | Cripta en templos antiguos y regeneración de templos | Decisión | Claude | No | P3 | Autor |
| GEN-1 | Generación | Medir frecuencia y coste de generación en varias semillas | **Herramienta hecha** (2026-12-23): `/aptitudes worldgen report <radio>`; falta que el autor mida en varias semillas (`docs/TESTING.md`, GEN-1) | Claude (herramienta) + autor | No | P1 | INT-3 |
| GEN-2 | Generación | Tablas de aparición de mobs del mod por bioma, evento y estructura | **En `main`** (PR #28 y #29, con el alba que disuelve al Errante natural): tabla única `mob/SpawnTableRules`, Osario y Errante naturales raros, reglas de aparición y opción `modSpawnScale`; falta prueba en partida | Claude | No | P2 | MOB-* |
| OPT-1 | Optimización | Auditoría de fugas: 64 archivos con mapas estáticos frente a 15 ganchos de desconexión | **En `main`** (2026-12-09, PR #11 y #13): `util/SessionCleanup`, severidad alta, media y baja; falta prueba en partida (`docs/TESTING.md`) | Claude | No | **P1** | — |
| OPT-2 | Optimización | Medir con spark (R4): 5–10 jugadores y eventos activos | Guía lista (2026-12-23): `docs/OPT2_MEDIR_CON_SPARK.md` (siete escenarios fijos, comandos de spark con `--save-to-file` y qué enviar); falta que el autor mida | Autor + Claude | No | P1 | — |
| OPT-3 | Optimización | Presupuesto de partículas y efectos en cliente | **En `main`** (2026-12-22, aprobada por el autor): presupuesto común de partículas de los efectos del mod en el cliente (`fxParticleBudget`, 2400/s; los efectos adelgazan antes de cortar); falta medir en partida | Claude | No | P2 | INT-1 |
| MEM-1 | Liberar memoria | Código y recursos sin usar o a medio implementar, y peso del repositorio (definición del autor) | **Fase 1 hecha** (2026-12-08): métodos sin llamadas y texturas `_hd` borrados. **Fase 2, 1.ª parte** (2026-12-22): opción obsoleta fuera de la pantalla, cifras fijas de runas, reglas del puzle antiguo, `RoleMigrationRules`, dos scripts y el Coloso antiguo borrados. **Fase 2, 2.ª parte** (2026-12-23): estudios 1–4 y referencias del Osario borrados, concepto V88 en JPG y 16 documentos cerrados en `docs/historico/`. **Fase 2, 3.ª parte** (2026-12-23): claves de idioma sin uso, 45 borradas y 6 avisos del lore conectados (`docs/AUDITORIA_CODIGO_SIN_USAR.md` §6). Los dos métodos vacíos de sinergia por senda, borrados (2026-12-24). **Fase 2, terminada** (2026-12-24): `PieceBossRules.coreDamage` conectado en `GuardianEntity` (mismo cálculo, antes duplicado en línea); `deflectedSpeed`/`ORB_DEFLECT_BONUS` borrados, la devolución de la esfera del Autómata sigue ×1,3 fijo, como se probó en partida. Sin más decisiones abiertas en la fase 2 | Claude + Codex | No | P1 | — |
| LOR-1 | Lore | Cerrar decisiones abiertas D-07, D-08, D-09, D-10, D-11, D-13, D-15, D-16, D-23, D-30 | **Hecho** (2026-12-08): el autor aceptó todas las recomendaciones; código de D-13 y textos de D-07/D-10 aplicados | Claude propone | No | P2 | Autor |
| LOR-2 | Lore | Lore de las estructuras V88–V91 (Mariscal, figuras sin rostro, campamentos) y entradas de Crónicas | **Hecho** (PR #15, integrada 2026-12-22): 3 entradas nuevas, 12 idiomas, pruebas; textos y traducciones pt/fr/de pendientes de revisión del autor y de un hablante nativo | Claude | No | P2 | STR-1 |
| LOR-3 | Lore | Textos de las Tres Torres (encargo de Codex sin entregar) | Sin hacer. Puede solaparse con el Mariscal de LOR-2: el autor decide cuál texto se usa | Codex | No | P2 | — |
| DET-1 | Detalles | Documentación desfasada y contradicciones | **Hecho** (2026-12-22): puntos 1–6 de la tabla DET; política de Git de `AGENTS.md` y `CONTEXTO_CODEX.md` igualada a la práctica (commit en la rama de la tarea; push, PR y merge con autorización), lista de pruebas de Codex remitida a `AGENTS.md` §6 | Claude | No | P3 | INT-* |
| DET-2 | Detalles | Aviso de 60 s antes del Eclipse convocado (F6) y obtención del Astrolabio (D5) | **En main** (2026-12-23, ningún otro evento empieza durante la cuenta atrás): F6 hecho (aviso de 60 s con campana y cuenta atrás, `eclipseSummonWarningSeconds`); D5 decidido: el Astrolabio sigue con su receta. Falta prueba en partida | Claude | No | P3 | Autor |
| ART-1…5 | Arte y sonido | Iconos F2–F7, iconos de objetos, aldeano, efectos, sonidos y créditos | Encargos escritos | ChatGPT + Codex | Sí | P2–P3 | — |
| QA-1 | Pruebas | Ronda en partida de todo lo «sin validar» | Guion listo (2026-12-22): `docs/QA1_RONDA_PRUEBAS.md` reúne en seis sesiones todo lo que está en `main` sin probar; falta que el autor juegue | Autor | Capturas | **P1** | INT-1, INT-2 |
| QA-2 | Balance | Balance con datos reales | Sin hacer | Autor + Claude | No | P2 | QA-1, OPT-2 |
| ENT-1 | Pruebas | Muñeco de entrenamiento con lectura de daño, sin XP ni botín | En código, sin probar | Claude | Sí | P1 | — |
| COOP-1 | Multijugador | Criterio único de contribución: daño, invocaciones, curación, mitigación y objetivos | **Hecho** (2026-12-26, criterio aprobado por el autor): `logic/ContributionRules`, presencia (`partyShareRange`, 64) y participación en Gran Osario y Tres Torres; las expediciones no cambian. Falta prueba en partida (`docs/TESTING.md`, COOP-1) | Claude | No | P1 | FIX-04, Autor |
| CMB-1 | Combate | Ruptura de postura visible, aviso sonoro de ataques, interrumpir canalizaciones y resistencia progresiva al control en criaturas | Sin hacer | Claude | No | P2 | QA-1, ANI-2 |
| BES-1 | Bestiario | Revelado por rareza: el Custodio (raro, 1/2/3/5) pasa de 10 a 5 bajas para el lore | Hecho y en `main` (PR #51) (2026-12-23); falta probar en partida | Claude | No | P2 | — |
| SIN-1 | Sinergias | Estados compartidos entre roles, empezando por 3 o 4 | Sin hacer | Claude | No | P2 | ENT-1, QA-2 |
| SIN-2 | Sinergias | Primeras 6 parejas de roles y ataques coordinados con aliados | Sin hacer | ChatGPT (diseño) → Claude | No | P2 | SIN-1 |
| SIN-3 | Sinergias | Reacciones ambientales del Chamán | Sin hacer | Claude | No | P3 | SIN-1, V103 fase 4 |
| CAD-1 | Combate | Encadenamiento propio para los 16 roles que faltan | Sin hacer | Claude | No | P2 | QA-1 |
| ROL-1 | Roles | Ficha y recursos visibles de los otros 15 roles | **Hecho** (inventario en `V99` §6 e indicadores en el HUD); falta probar en partida | Claude | No | P2 | — |
| ROL-2 | Roles | Huecos mecánicos por rol, en tandas | Sin hacer | Claude | No | P3 | ROL-1, QA-2 |
| INV-1 | Roles | Órdenes para esbirros y mascotas (defender, seguir, atacar, retirarse) y especialización | Sin hacer | Claude | No | P2 | QA-1 |
| EVO-1 | Roles | Pruebas de Maestro propias de cada rol | Sin hacer | ChatGPT (diseño) → Claude | No | P3 | ROL-1 |
| MOB-7 | Mobs | Modelos propios de Centinela, Oráculo, Campeón y Heraldo | Sin hacer | Autor/Codex + Claude | Sí | P2 | MOB-4 |
| MOB-8 | Mobs | Criaturas intermedias de Niebla, Vigilia y templo; primero 2 o 3 | Sin hacer | Claude + autor | Sí | P3 | MOB-7, IA-3 |
| MOB-9 | Mobs | Criaturas ambientales y neutrales | Sin hacer | Claude + autor | Sí | P3 | OPT-2 |
| EVT-1 | Eventos | Niebla de almas en cinco etapas perceptibles | **Hecho** (2027-01-02): Bruma, Velo, Marea, Llamada (con el Gran Osario) y Reflujo; aviso, sonido, HUD y densidad; oleadas sin cambios; falta probar en partida | Claude | No | P2 | FIX-03 |
| EVT-2 | Eventos | Lluvia de brasas: restos, grietas, zonas y expedición | Sin hacer | Claude | Sí | P3 | MOB-6 |
| EVT-3 | Eventos | Eclipse: sonido ambiente y consecuencias temporales | Sin hacer | Claude | No | P3 | DET-2, MOB-6 |
| LOR-4 | Lore | Pistas parciales de las 4 entradas que hoy exigen la cripta | **Hecho** (2027-01-02: dos párrafos, un hito por entrada: Mariscal, campeón de campamento, Niebla y Custodio); falta probar en partida | Claude | No | P2 | — |
| LOR-5 | Lore | Documento único de coherencia: Hoguera, élites, manchas, Vasos, dos roles, Amenaza | **Hecho** (2027-01-02): `docs/lore/12_COHERENCIA_DEL_MUNDO.md`, decisiones D-42 a D-47 tomadas | Claude | No | P2 | — |
| LOR-6 | Lore | Documentos y reliquias por rol | Sin hacer | Claude | No | P3 | LOR-5 |
| ECO-1 | Economía | Inventario de fuentes y usos de cada material | **Hecho** (2026-12-27): `docs/ECO1_INVENTARIO_MATERIALES.md`; sin probar en partida | Claude | No | P2 | — |
| ECO-2 | Economía | Usos para sobrantes, trofeos y contratos encadenados; sin monedas nuevas | **Hecho salvo los contratos encadenados** (aplazados); sin probar en partida | Claude | Sí | P3 | ECO-1 |
| STR-4 | Estructuras | Restauración de estructuras | Sin hacer | Claude | Sí (concepto) | P3 | STR-1 |
| HAB-1 | Habilidades | Variantes nuevas en los hitos 40 y 50 | Sin hacer | Claude | No | P3 | QA-2 |
| PRO-1 | Progresión | Presentar mejor los niveles 25–50 | Sin hacer | Codex | No | P3 | UI-1 |

Los 26 puntos desde `ENT-1` salen de la auditoría externa (2026-12-23, aprobados por el autor); detalle en §3, ficha AUD.

### Orden recomendado

1. **INT-1 y INT-2** (decidir y fusionar lo que ya existe; sin esto, cualquier trabajo nuevo en combate o efectos choca).
2. **OPT-1** y **IA-1** en paralelo con **STR-1/QA-1** (el autor prueba mientras Claude programa; no comparten archivos).
3. MOB-1/3/5 sobre el marco de IA-1, con Codex en paralelo en UI-1, LOR-3 y GEN-1.
4. El resto por prioridad.
5. De la auditoría externa: cerrar QA-1 y los FIX abiertos; después ENT-1, BES-1, ECO-1 y ROL-1; COOP-1 cuando esté FIX-04.
   SIN-1 y ROL-2 esperan a tener datos (QA-2).

---

## 3. Fichas por punto

### INT — Pendientes de otros chats

**Diagnóstico (comprobado con `git log origin/main..<rama>` el 2026-12-08):**

| Rama | Commits fuera de `main` | Contenido | Riesgo |
|---|---|---|---|
| `claude/aptitudes-lore-audit-htenjq` | 27 (224 archivos, +22 677 líneas) | Efectos de batalla de los 19 roles restantes, firmas, definitivas y piedras angulares con guion visual, bus de eventos de combate y telemetría, presupuesto de invocaciones, «feedback» de golpe, posturas piloto, PvP con activas, `PLAN_IDENTIDAD_ROLES.md`, `RELEVO_ROLES.md`, `V99_IDENTIDAD_MECANICA.md` | **Alto**: usa los números V83–V98, y `main` ya usó V83–V91 para el Osario, las Tres Torres y las estructuras. Los commits y el CHANGELOG chocarán. La última fusión con `main` es anterior a V84–V91. |
| `claude/c7-combate-avanzado` | 5 (59 archivos) | `combat/Parries` y `combat/ParryRules`, Tiza de ceniza, mensajes en el suelo con pantalla propia | **Alto**: `main` ya tiene `ability/Parry`, `logic/ParryRules` y `message/GroundMessages`. Son **dos implementaciones** de lo mismo. |
| `codex/locate-estructuras` | 1 (9 archivos) | Evita la generación síncrona al localizar estructuras grandes | Medio: corrige un posible bloqueo del servidor; revisar contra `StructureSearch` actual. |
| `claude/practical-feynman-id8op1` | 6 (solo documentos) | Diseño de torre y campamentos, encargo V91 | Bajo: comprobar qué ya quedó reflejado en `V90_*.md` y `V91_*.md`. |

**Implementación propuesta:**
- INT-1: **no** fusionar la rama tal cual. Crear `claude/integracion-efectos` desde `main`, fusionar la rama, resolver conflictos
  y **renumerar** sus versiones como V92–V99 en el CHANGELOG, el roadmap y los documentos (solo texto; los commits antiguos no se
  reescriben). Revisar que los ganchos de combate nuevos no dupliquen `ability/CastFx` ni `Parry`.
- INT-2: comparar las dos implementaciones con una tabla de criterios (cobertura de pruebas, número de ganchos, configuración,
  interfaz) y quedarse con una. La de la rama aporta la Tiza de ceniza y una pantalla propia; la de `main` usa entidades vanilla y
  no necesita cliente. Recomendación provisional: conservar `main` y portar solo lo que el autor quiera de la rama.
- INT-3: revisar y fusionar tras una prueba de `/aptitudes locate` con la fortaleza V88 (128×128).

**Imágenes:** no. **Ejecutor:** Claude (necesita contexto de todo el repositorio).

**Prompt INT-1 (Claude):**
```
TAREA: integrar la rama origin/claude/aptitudes-lore-audit-htenjq en una rama nueva claude/integracion-efectos creada desde main,
sin tocar main. 1) Lista los conflictos y, para cada uno, qué versión gana y por qué. 2) Renumera en CHANGELOG.md,
docs/ROADMAP_APTITUDES.md y los documentos de la rama las versiones V83–V98 de esa rama como V92–V99 (tabla de equivalencias al
principio de docs/RELEVO_ROLES.md); no reescribas commits. 3) Comprueba que no se duplican efectos con ability/CastFx, que
ability/ExtraKits sigue siendo el único punto de enganche de los kits y que el PvP con activas respeta AbilityState.shouldBlockTarget.
4) ./gradlew build completo y lista de pruebas nuevas. 5) Actualiza AGENTS.md §2 con las filas nuevas (efectos de los 20 roles,
bus de combate, posturas). No hagas merge a main.
ENTREGA: informe con conflictos resueltos, equivalencias de versión, salida real del build y riesgos de balance (PvP activado por defecto).
```

**Prompt INT-2 (Claude):**
```
TAREA: comparar la parada y los mensajes en el suelo de main (ability/Parry, logic/ParryRules, message/*) con los de
origin/claude/c7-combate-avanzado (combat/Parries, combat/ParryRules, AshChalkItem, client/social/*). Entrega una tabla con:
comportamiento, ganchos, opciones de configuración, pruebas, payloads C2S y su validación, coste de mantenimiento. Recomienda una y
lista qué portar de la otra. NO cambies código hasta que el autor elija.
```

---

### MOB — Mobs que faltan o necesitan rediseño

**Diagnóstico (inventario de entidades registradas):**

| Entidad | Modelo hoy | IA hoy | Falta |
|---|---|---|---|
| Osario Quebrado | Blockbench, 169 cubos, 10 clips (V84 aprobado) | `OsarioStrikeGoal` con 4 ataques avisados | Prueba en partida (Puerta 5) |
| Gran Osario Quebrado | `.bbmodel` y medidas V85 | `AnimatedBossEntity` | F8: capas, núcleos y clips ligados al estado |
| Errante Velado | Generado por `gen_mob_models.py` | `RendGoal` + vagar | `.bbmodel` editable y pulido |
| Custodio de las Cuatro Llaves | Generado, 128×128 | **`MeleeAttackGoal` vanilla** | Modelo, ataques propios, bono de vida |
| Escorificador de Hierro | `.bbmodel`, 22 huesos | **`MeleeAttackGoal` vanilla** | Escala, colisión, sincronía de `slam` |
| Coloso Sin Rostro | Hay `faceless_colossus_rebuild.bbmodel` | `AnimatedBossEntity` + `FacelessColossusCombat` | Confirmar qué modelo carga y terminarlo |
| Guardián Desmontado, Autómata Antiguo (+ orbe) | Provisionales por `gen_boss_models.py` | `AnimatedBossEntity` | Modelo de Blockbench |

**Implementación (MOB-1, el más incompleto):** el Custodio pasa a usar el marco de `IA-1` con tres ataques avisados propios de su
diseño (constructo de arenisca y cobre con cuatro placas en cruz): *Barrido de placas* (cono frontal), *Pulso del núcleo* (anillo,
con el núcleo encendido como aviso) y *Sello en el suelo* (círculo bajo el objetivo). Cifras en `mob/CustodioRules` (puro, JUnit).
Opción `custodioHealthBonus` con su fila en `CONFIGURATION.md`.

**Imágenes:** sí, una hoja de referencia por mob (frente, perfil, espalda, ¾ con pose de ataque) en ChatGPT; el modelo final en
Blockbench a partir de ella. **Ejecutor:** Claude para código y contrato de huesos; autor o Codex para el `.bbmodel`.

**Prompt de imagen (ChatGPT) — se cambian nombre, tamaño y materiales según la tabla de `docs/ENEMIGOS_DISENO.md`:**
```
Hoja de referencia de personaje para un mob de Minecraft de estilo vóxel, fantasía oscura tipo Souls. Criatura: «Custodio de las
Cuatro Llaves», constructo de 2,35 bloques de alto y 1,15 de ancho, cuerpo de bloques de arenisca, bordes y placas de cobre oxidado
verde, corona alta, cuatro placas en cruz sobre el pecho con un núcleo de luz ritual ámbar en el centro, ojos brillantes.
Cuatro vistas en una fila (frente, perfil izquierdo, espalda, tres cuartos atacando con las placas abiertas), fondo gris neutro plano,
proporciones de bloques de Minecraft (cubos y planos, sin curvas), luz arriba-izquierda, paleta apagada con el núcleo como único
acento brillante. Debajo, una tira con tres poses clave de ataque: barrido con las placas, pulso del núcleo, golpe al suelo.
Sin texto, sin marcas de agua.
```

**Prompt de código MOB-1 (Claude):**
```
TAREA: dar al Custodio de las Cuatro Llaves (mob/CustodioEntity) un combate propio sobre el marco de IA-1.
1) mob/CustodioRules (puro, JUnit): tiempos de aviso, alcance y daño de Barrido de placas (cono 70°, 3,5 bloques), Pulso del núcleo
(anillo 2–5 bloques) y Sello en el suelo (círculo r=2 bajo el objetivo, 1 s de aviso), elección del ataque por distancia y espera.
2) Sustituye MeleeAttackGoal por el goal común de IA-1; animaciones con nombres que existan en el geo (añádelos al contrato de
docs/V63_JEFES.md y a la prueba de recursos). 3) Opción custodioHealthBonus (defecto 0, límite 0–200) con fila en CONFIGURATION.md.
4) Avisos visuales con CastFx/partículas existentes, sin efectos nuevos de cliente.
Archivos: mob/Custodio*, config/AptitudesConfig (solo el campo nuevo), pruebas en src/test/java/dev/aptitudes/mob/.
VERIFICA: ./gradlew build; /summon aptitudes:custodio_cuatro_llaves y guion en docs/TESTING.md.
```

**Prompt MOB-4 (Codex, modelado por script como el Osario):**
```
TAREA: crear tools/models/blockbench/<entidad>.bbmodel para <Guardián Desmontado | Autómata Antiguo> con el plugin GeckoLib,
a partir de la hoja de referencia en tools/models/blockbench/ref/<entidad>.png. Conserva EXACTAMENTE los nombres de huesos y de
animaciones que usa la clase Java (boss/<Entidad>Entity, BossMoveRules, docs/V63_JEFES.md). Atlas de 256×256 con ≤ 25 colores y
máscara emisiva aparte. Exporta geo y animaciones a assets/aptitudes/geo/entity y animations/entity y quita esa entidad de
tools/models/gen_boss_models.py para que el --check no la sobrescriba. Entrega capturas frente/perfil/¾ y el recuento de cubos.
Archivos: solo tools/models/**, assets/aptitudes/{geo,animations,textures}/entity/<entidad>*, su prueba de recursos.
```

**MOB-6 (requiere decisión):** el Eclipse y la Lluvia de brasas usan criaturas vanilla; el Cascorio Incandescente y el Wither ya
se descartaron. Antes de diseñar nada, el autor decide si quiere **una** criatura propia por evento o mantener las vanilla con
afijos de élite. No se redacta prompt hasta esa decisión.

---

### IA — Rediseño de la IA de los mobs

**Diagnóstico:** solo el Osario (`OsarioStrikeGoal` + `OsarioStrikeRules`) y los jefes (`AnimatedBossEntity.BossAttackGoal` +
`BossMoveRules`) tienen ataques avisados; Custodio y Escorificador usan `MeleeAttackGoal`. Cada uno resuelve tiempos y contactos
por su cuenta. Los objetivos se filtran con `AbilityState.shouldBlockTarget` (única regla, `AGENTS.md` §2).

**Implementación (IA-1):**
- `mob/ai/TelegraphedMove` (registro puro: nombre de clip, alcance, forma —cono/anillo/círculo/línea—, aviso, ventana de impacto,
  espera, peso por distancia) y `mob/ai/MoveSelectorRules` (puro, JUnit): elige ataque por distancia, espera y último usado.
- `mob/ai/TelegraphedAttackGoal` (genérico): estados *acercarse → avisar → golpear → recuperarse*, daño en el tick de impacto del
  clip (reloj de servidor, como el Osario), cancelación si el objetivo deja de ser válido según `shouldBlockTarget`.
- Migración: Custodio y Escorificador primero; el Osario se migra **solo si** el resultado es idéntico (su prueba sigue en verde).
- IA-2 (después): comportamientos opcionales por mob —mantener distancia, rodear, retirarse con poca vida, «turnos» de grupo para que
  no ataquen todos a la vez (un token por jugador, `mob/ai/AttackTokenRules`, puro)—. El sistema de tokens es lo que más mejora la
  sensación de combate Souls sin subir el daño.
- IA-3: medir con spark antes y después (OPT-2); `canStart()` barato, búsqueda de objetivo cada 10 ticks como mínimo.

**Imágenes:** no. **Ejecutor:** Claude.

**Prompt IA-1 (Claude):**
```
TAREA: crear un marco común de ataques avisados para mobs normales.
Lee primero mob/OsarioStrikeGoal, mob/OsarioStrikeRules, boss/BossMoveRules y boss/AnimatedBossEntity.
1) Diseño breve en docs/IA_MOBS_DISENO.md: estados, contrato con GeckoLib (nombres de clip, tick de impacto), tabla de diferencias
con BossAttackGoal y por qué no se reutiliza directamente (o sí). Espera la aprobación del autor antes de programar.
2) Tras aprobarse: mob/ai/TelegraphedMove, MoveSelectorRules y AttackTokenRules (puros, JUnit con casos límite: sin objetivo,
objetivo fuera de alcance, espera, empate de pesos), mob/ai/TelegraphedAttackGoal y migración de CustodioEntity y EscorificadorEntity.
3) El Osario no se toca salvo que la migración deje sus pruebas idénticas.
Archivos: mob/ai/** (nuevo), mob/CustodioEntity, mob/EscorificadorEntity, pruebas. NO toques boss/** ni client/**.
VERIFICA: ./gradlew build y un guion de prueba en docs/TESTING.md (aviso visible, daño solo en la ventana, no golpean a aliados).
```

---

### MEC — Mecánicas de los mobs

**Diagnóstico:** existen `boss/GuardRules`, `PostureRules`, `GuardTracker` y `elite/ElitePosture` (postura de élites y jefes) y la
parada del jugador (`Parry`). Los mobs normales no tienen postura ni puntos débiles; los 14 elementos (`role/Element`) no tienen
tabla de resistencias por criatura.

**Implementación:** MEC-1 reutiliza `PostureRules` para los mobs del mod con un umbral menor y un estado «roto» corto que abre un
golpe crítico (encaja con la parada ya hecha). MEC-2 crea `mob/ElementAffinityRules` (puro): tabla criatura → multiplicador por
elemento, acotada a ±25 %, visible en la carta del bestiario. Ambas con opción de configuración y apagado por defecto hasta probarlas.

**Prompt MEC-1 (Claude):**
```
TAREA: extender la postura de élites y jefes (boss/PostureRules, elite/ElitePosture) a los mobs del mod (Osario, Errante, Custodio,
Escorificador). Postura máxima y recuperación por mob en una tabla pura con JUnit; al romperse, 2 s de aturdimiento y golpe de
gracia como el de la parada (reutiliza su gancho en RolePassives.modifyOutgoingDamage, sin duplicarlo). Opción mobPostureEnabled
(defecto false). Barra de postura solo en la BossHud si el mob es élite; para el resto, partículas. Diseño breve antes de programar.
```

---

### ANI — Animaciones

**Diagnóstico:** en `main` solo existe `player_animations/berserker.json` (V78, PAL) y `client/fx/BerserkerClientFx`. La rama de
INT-1 trae los efectos de los otros 19 roles; hay que comprobar tras integrarla si incluye animaciones de cuerpo o solo partículas.

**Implementación:** ANI-1, una vez integrada INT-1: por rol, 3–5 animaciones (lanzamiento corto, lanzamiento canalizado, golpe
fuerte, definitiva) generadas en `tools/models/gen_player_animations.py`, con `PlayerAnimIds` como catálogo y
`PlayerAnimationResourcesTest` cargándolas con el cargador real de PAL. ANI-2: cada mob con `death`, `stagger` y un clip de aviso por
ataque (requisito de IA-1).

**Imágenes:** no (opcional: GIF de referencia grabado del juego para el autor). **Ejecutor:** Codex para los datos de animación;
Claude para los ganchos.

**Prompt ANI-1 (Codex):**
```
TAREA: añadir animaciones del cuerpo del jugador para <rol> con el generador tools/models/gen_player_animations.py, siguiendo el
formato de berserker.json. Animaciones: cast_quick (0,4 s), cast_channel (bucle), heavy_strike (0,6 s), ultimate (1,2 s).
Añade los ids a logic/PlayerAnimIds y comprueba con --check y PlayerAnimationResourcesTest. NO toques client/fx/PlayerAnims ni los
kits: los ganchos los pone Claude. Entrega un vídeo o capturas con /aptfx anim <nombre>.
```

---

### EST — Estilos de pelea

**Diagnóstico:** `main` tiene combos (`Combos`, `ComboCounter`), parada y golpe de gracia, y trance. La rama de INT-1 tiene
`V97 posturas de combate piloto` (Bersérker, Lancero, Monje y Mago) y el documento `V99_IDENTIDAD_MECANICA.md`. Estamina y rodar
(S4) está **aplazado por el autor** y no se propone.

**Implementación:** EST-1 tras INT-1: evaluar las 4 posturas piloto en partida; si el autor las aprueba, extenderlas a los 16 roles
restantes con una plantilla por categoría de rol (igual que las piedras angulares: `KeystoneRules`), para no escribir 20 diseños
sueltos. Cada postura: un modificador claro (alcance, velocidad, defensa o recurso) y una contrapartida, en una clase pura.

**Prompt EST-1 (Claude):**
```
TAREA: tras integrar INT-1, lee docs/V99_IDENTIDAD_MECANICA.md y el código de las posturas piloto. Propón en docs/ una tabla de
posturas para los 16 roles restantes agrupadas en ≤ 6 plantillas (como role/KeystoneRules), con ventaja, contrapartida y cifras.
No programes hasta que el autor apruebe la tabla. Nada de estamina ni esquiva (S4 aplazado).
```

---

### UI — Menús e interfaz

Encargos ya escritos en `docs/PROMPTS_REDISENO.md`: **I1** (grimorio), **I2** (HUD), **I3** (pantallas sin kit). Aquí solo se
fijan ejecutor e imágenes:

| ID | Encargo | Ejecutor | Imágenes |
|---|---|---|---|
| UI-1 | I3: Reforja, frascos, contratos, grupo, configuración, Mesa, editor del HUD | Codex (frontera: `client/screen/<Pantalla>`, `tools/textures/gen_*_ui.py`) | Sí: piezas nuevas del kit solo si faltan, en `tools/textures/source/ui/<pantalla>/` |
| UI-2 | I1 + arte de la pestaña Crónicas | Codex | Sí: cabecera y marco de las Crónicas (ChatGPT, 1024², magenta) |
| UI-3 | I2: HUD completo | Codex, revisión de Claude | No |

**Prompt de imagen UI-2 (ChatGPT):**
```
Pieza de interfaz para un juego de estilo píxel: marco de página de crónica antigua para un grimorio de fantasía oscura.
Pergamino envejecido color crema con manchas, borde de cuero oscuro con remaches de oro viejo, esquinas con un pequeño ornamento de
llave, una cinta turquesa apagada como marcapáginas. Vista frontal, plana, sin perspectiva, centro liso para texto. Píxel art con
rejilla visible, 24 colores máximo, fondo magenta #FF00FF plano. Sin texto.
```

---

### CFG — Configuraciones

**Diagnóstico:** `AptitudesConfig` tiene **226** campos públicos; la pantalla (`ConfigScreen`) los muestra con tooltips (v67).
`attributeScaling` vale `"SOFTCAP"` por defecto, pero el comentario de la línea ~351 dice «LINEAR (por defecto)», el aviso de valor
inválido cae a `LINEAR`, y `AGENTS.md` §7 lo sigue listando como decisión pendiente.

**Implementación:** CFG-1: categorías (Progresión, Combate, Roles, Eventos, Mundo, Jefes, Interfaz, Rendimiento) definidas en
`config/ConfigFieldRules`, buscador en la pantalla y **perfiles** que solo cambian valores dentro de los límites validados y piden
confirmación (no cambian los valores por defecto: eso es decisión del autor). CFG-2: corregir comentario, respaldo y `AGENTS.md`
tras confirmar con el autor que SOFTCAP es el defecto deseado.

**Prompt CFG-1 (Claude):**
```
TAREA: agrupar las opciones de config/AptitudesConfig en categorías y añadir búsqueda y perfiles a ConfigScreen.
1) Tabla pura campo → categoría en config/ConfigFieldRules con prueba que falle si un campo nuevo no tiene categoría.
2) Perfiles Casual / Normal / Souls como conjuntos de valores, validados con validated(...); aplicar un perfil pide confirmación
y se valida en el servidor como cualquier edición (ConfigSync). 3) Claves de idioma y fila en tools/lang/config_catalog.py.
NO cambies ningún valor por defecto. Pantalla dentro de 426×240 o con desplazamiento.
```

---

### STR — Estructuras

**Diagnóstico:** V88 (fortaleza 128×128), V89 (templo desértico 112×112, 49 chunks), V90 (torre menor y campamentos) y V91 (fase
visual de la fortaleza) están **implementadas y sin probar en partida**. La Mazmorra de las Cuatro Llaves solo existe como cámaras y
cripta; la cripta solo está en templos nuevos; `TempleRecurrenceRules` no está conectada (D-33, D-35).

**Implementación:** STR-1 es prueba (QA-1) con lista concreta: `/aptitudes locate` y `/aptitudes place` de cada estructura en tres
semillas, recorrido completo, cofres, controlador, aparición de jefes, tiempo de generación (`GEN-1`). STR-2 y STR-3 esperan al
resultado de STR-1 y a la decisión del autor.

**Imágenes:** capturas del autor (fachadas, interior, recorrido); opcional, concepto de ChatGPT para STR-2 como se hizo en
`V88_fortaleza_concepto.jpg`.

**Prompt STR-1 (Claude prepara el guion; lo ejecuta el autor):**
```
TAREA: redacta en docs/TESTING.md una sección «Estructuras V88–V91» con, por estructura: comando para localizarla y colocarla,
recorrido paso a paso, qué debe pasar en cada sala (encuentros, controlador, jefe, cofres), qué capturar (4 fachadas, 1 vista
aérea, cada sala clave) y qué copiar del registro (tiempo de generación, avisos). Formato de resultado: punto | ✔/✘ | captura | log.
```

---

### GEN — Generación de mobs y estructuras

**Diagnóstico:** el templo usa `RegionGridPlacement` (un chunk designado por región de 32×32) y las Tres Torres región 24; las
estructuras son `Feature` indexadas en `StructureIndex`. El reparto de mobs de la Niebla está en `FogMobRules` (Osario 10 %,
Errante 10 %); el Escorificador aparece en el Nether y en la Lluvia de brasas. La rama `codex/locate-estructuras` evita generación
síncrona al localizar.

**Implementación:** GEN-1, herramienta de medición: comando de operador `/aptitudes worldgen report <radio>` que recorra el índice y
cuente estructuras por tipo, distancia media entre ellas y tiempo medio de colocación (registrado por cada `Feature` en
`StructureIndex.record`). Las fórmulas de densidad, en una clase pura. GEN-2: tabla única de apariciones del mod (bioma, evento,
estructura, peso, tope) en `mob/SpawnTableRules` (puro) para que el balance de apariciones se revise en un solo sitio.

**Prompt GEN-1 (Codex):**
```
TAREA: añadir medición de generación. 1) Cada Feature ya llama a StructureIndex.record al terminar: añade el tiempo de colocación
en nanosegundos (System.nanoTime antes/después) sin cambiar el formato guardado de entradas antiguas (campo nuevo opcional).
2) Comando de operador /aptitudes worldgen report <radio> con recuento por tipo, distancia media y percentiles 50/95 de tiempo.
3) Cálculos en world/WorldgenReportRules (puro, JUnit). Textos con claves en en_us y es_es (+ variantes es_*).
Archivos: world/StructureIndex, world/WorldgenReportRules (nuevo), command/AptitudesCommand (solo el subcomando), idiomas.
```

---

### OPT — Optimización

**Diagnóstico (búsqueda en el código el 2026-12-08):** **64 archivos** declaran mapas estáticos (`static final Map<UUID…>`,
`HashMap`, `ConcurrentHashMap`) y **15** registran `ServerPlayConnectionEvents.DISCONNECT`. Los kits de rol limpian a través de
`ExtraKits`, pero no está comprobado que cada mapa por jugador o por entidad se vacíe al desconectarse, morir el mob, descargarse
el chunk o cerrarse el servidor (`SERVER_STOPPING`). En un servidor que lleva días abierto, eso es memoria que crece. R4 (medir con
spark) sigue sin hacer.

**Implementación:**
- OPT-1: inventario de los 64 archivos en una tabla (mapa, clave, cuándo entra, cuándo sale, ¿se limpia al desconectar?, ¿al parar
  el servidor?, ¿al morir la entidad?). Corrección con un único registro de limpieza (`util/SessionCleanup`: lista de
  `Consumer<UUID>` y de `Runnable` para el cierre) en lugar de 64 ganchos sueltos. Prueba pura del registro.
- OPT-2: guion de spark con escenario fijo (5–10 jugadores o bots de carga, Eclipse activo, Niebla con Osarios, fortaleza cargada);
  Claude analiza el informe.
- OPT-3: presupuesto de partículas por cliente y por segundo, escalado por `fxIntensity`, tras integrar INT-1 (los 20 roles con
  efectos multiplican las partículas).

**Prompt OPT-1 (Claude):**
```
TAREA: auditoría de fugas de memoria en el servidor.
1) Lista todos los campos estáticos de tipo Map/Set/List con estado de jugador, entidad o mundo en src/main/java (hoy ~64 archivos).
Por cada uno: clave, cuándo se añade, cuándo se borra, si se limpia en DISCONNECT, SERVER_STOPPING, muerte o descarga.
Entrega la tabla en docs/AUDITORIA_MEMORIA.md con severidad (crece sin límite / acotado / correcto).
2) Propón un registro común util/SessionCleanup y espera la aprobación del autor antes de migrar.
3) Tras aprobarse: migra primero los de severidad alta, con prueba pura del registro y sin cambiar comportamiento de juego.
Usa la skill java-backend-skills:java-concurrency para los mapas accedidos desde hilos de generación (StructureIndex).
```

### MEM — Liberar memoria

«Liberar memoria» puede significar dos cosas; la primera es OPT-1 (memoria del **servidor del juego**). La segunda es la del
**equipo de desarrollo**, que no requiere código:

| Qué | Cómo | Ahorro típico |
|---|---|---|
| Daemons de Gradle viejos | `.\gradlew.bat --stop` | Cada daemon retiene 0,5–2 GB de RAM |
| Caché de Gradle de versiones antiguas | Borrar `%USERPROFILE%\.gradle\caches\` de versiones que ya no usa el proyecto (se regeneran) | Varios GB de disco |
| Mundos de prueba | Borrar mundos viejos en `run/saves/` (copia antes los que quieras) | Cientos de MB por mundo con estructuras grandes |
| Capturas y `.schem` de revisión | Mover fuera del repositorio las exportaciones de V88–V91 que ya no se revisan | Disco y tamaño del clon |
| RAM del cliente de pruebas | `-Xmx4G` a `-Xmx6G` en la configuración de ejecución; más no mejora y alarga las pausas del recolector | Menos tirones |

¿A cuál te referías? Si es otra (por ejemplo, la memoria de los chats o de las notas de Claude), dímelo y lo añado.

---

### LOR — Lore

**Diagnóstico:** `docs/lore/DECISIONES_PENDIENTES.md` mantiene abiertas D-07 (papel del Coloso), D-08 (sellos y llaves), D-09
(Eclipses posteriores), D-10 (bestiario del Custodio), D-11 (nombre del Damnorath), D-13/D-15/D-16 (desbloqueos y crónicas), D-23
y D-30; D-24, D-27 y D-29 parecen cerradas. Las estructuras V88–V91 (Mariscal, figuras sin rostro) no tienen entradas de lore ni de
Crónicas. Los textos de las Tres Torres encargados a Codex (`PROMPT_CODEX_TRES_TORRES_TEXTOS.md`) no se han entregado.

**Implementación:** LOR-1, Claude redacta para cada decisión abierta 2–3 opciones con su impacto en el código (qué archivos cambian)
y el autor elige; LOR-2, entradas nuevas de `guide/LoreCatalog` con desbloqueo cableado al controlador de cada estructura; LOR-3,
Codex entrega los textos según su encargo.

**Prompt LOR-1 (Claude):**
```
TAREA: para cada decisión abierta de docs/lore/DECISIONES_PENDIENTES.md (D-07, D-08, D-09, D-10, D-11, D-13, D-15, D-16, D-23, D-30)
y para confirmar el cierre de D-24, D-27 y D-29: resumen de 2 líneas, 2–3 opciones coherentes con 01_COSMOLOGIA a 09_CADENA, qué
código o datos cambiaría cada una y una recomendación. Formato: una tabla por decisión. No modifiques el lore hasta que el autor elija.
Sin linajes, razas, pactos ni herencias.
```

---

### DET — Detalles menores

| # | Qué | Dónde |
|---|---|---|
| 1 | `AGENTS.md` §4 nombra la rama `claude/v63d-correcciones`; §7 lista SOFTCAP como pendiente (ya es el defecto) | `AGENTS.md` · **Hecho: regla de Git nueva (sin rama fija) y §7 al día.** |
| 2 | Comentario de `attributeScaling` dice LINEAR por defecto; el respaldo ante valor inválido es LINEAR | `config/AptitudesConfig` (~351, ~551) · **Hecho en CFG-2: comentario y respaldo dicen LINEAR.** |
| 3 | `docs/CONTEXTO_CODEX.md` §4, §6 y §8 desfasados (commits, 3 bits, armaduras de rol, lista de pruebas) | `docs/CONTEXTO_CODEX.md` · **Hecho: §4 (Git), §6 (4 bits, Mesa), §8 (remite a `AGENTS.md` §6), §10 y repositorio.** |
| 4 | «Pendiente: las 80 piezas de armadura» (borradas en V80) | `docs/ROADMAP_APTITUDES.md` v22 · **Hecho.** |
| 5 | `README.md` dice que la caja de colisión de la transformación es la del jugador (contradice v26) | `README.md` · **Hecho.** |
| 6 | `PENDIENTES.md` §2 da por resueltos los textos del Astrolabio y §5 dice que `EclipseSummoningRules` sigue en inglés: verificar | `event/EclipseSummoningRules` · **Hecho: no hay texto fijo; `PENDIENTES.md` §5 corregido.** |
| 7 | Aviso de 60 s con campana antes del Eclipse convocado (F6) | `event/EclipseManager` |
| 8 | Obtención del Astrolabio: receta en la Mesa frente a botín raro o trueque (D5) — **decisión** | `docs/IDEAS_v47_v55.md` §2b |

**Prompt DET (Claude, una sola rama de limpieza tras INT-1/INT-2):**
```
TAREA: corrige los puntos 1–6 de la tabla DET de docs/PLAN_MAESTRO_PENDIENTES.md. Solo documentación y comentarios, salvo el 2
(respaldo de attributeScaling: pregunta al autor si debe caer a SOFTCAP antes de cambiarlo) y el 6 (si hay texto fijo en inglés,
pásalo a claves de idioma). No reformatees archivos. El 7 y el 8 quedan para su propia rama tras la decisión del autor.
```

---

### ART — Arte y sonido

Encargos ya escritos; aquí solo se asigna herramienta:

| ID | Encargo existente | Herramienta | Integración |
|---|---|---|---|
| ART-1 | Iconos F2–F7: `docs/PROMPT_ARTE_ICONOS_BERSERKER.md`, `_F3` … `_F7` | ChatGPT (hojas) → importador de `tools/textures/` | Codex |
| ART-2 | ≈70 iconos de objetos (A1 en `PROMPTS_REDISENO.md`) | ChatGPT por grupos | Codex: `gen_items.py` con fuente opcional |
| ART-3 | Aldeano del gremio y texturas de la Niebla (A2) | ChatGPT (referencia) + pintado 64×64 | Autor o Codex |
| ART-4 | Efectos de estado, partículas (A3) y sonidos (Q4) | Scripts propios (`gen_status_effects.py`, `gen_sounds.py`) | Codex |
| ART-5 | Procedencia del arte de IA y créditos (Q5) | — | **Hecho** (2026-12-23): `CREDITS.md` actualizado (procedencia por pieza, con filas «Por confirmar» que el autor debe completar antes de publicar) y `LICENSES.md` nuevo con las dependencias y sus licencias |

---

### QA — Pruebas en partida y balance

QA-1 sigue el encargo **Q1** de `docs/PROMPTS_REDISENO.md`, ampliado con STR-1 y con lo que llegue de INT-1/INT-2. QA-2 sigue **Q2**:
ningún valor por defecto cambia sin datos y sin permiso del autor. Ejecutor: el autor juega; Claude prepara los guiones, lee
`run/logs/latest.log` y los informes de spark, y propone cambios con tabla antes/después.

### AUD — Puntos de la auditoría externa

Auditoría externa §3–17 sobre el commit `2a6ccb6`, contrastada con el código el 2026-12-23. Aquí están los 26 puntos nuevos; los
errores FIX-01 a FIX-08 van aparte. Lo que ya cubren otros puntos (ANI-2, MOB-2/4/5/6, DET-2, QA-2, V101, V102) no se repite. Antes de empezar un
punto hay que completar su ficha con el formato de §1.4 (implementación, imágenes y prompt). Las rutas parten de
`src/main/java/dev/aptitudes/`; **(n)** es un archivo nuevo.

| ID | Diagnóstico | Archivos | Riesgo de balance |
|---|---|---|---|
| ENT-1 | No existe. La telemetría V94 ya mide daño por habilidad, derivado, vanilla e invocaciones | `ability/CombatTelemetry`, bloque o entidad (n) | Bajo |
| COOP-1 | Los criterios difieren: el Gran Osario cuenta el daño propio y, desde el PR #38, el de invocaciones (con un 2 % personal mínimo), pero no el apoyo; el bestiario exige 64 bloques y la misma dimensión; los contratos avanzan para todo miembro conectado. La telemetría no registra mitigación | `boss/OsarioBossRules`, `party/PartyManager`, `contract/ContractManager`, `guide/GrimoireManager` | Medio: curación artificial y acciones repetidas |
| CMB-1 | La postura (MEC-1) y los avisos de partículas dorado/rojo (INT-2) existen; el aviso común no tiene sonido. La resistencia entre jugadores es de V102, no de este punto | `mob/MobPosture`, `mob/ai/TelegraphedAttackGoal` | Medio |
| BES-1 | `custodio` es `Kind.CREATURE` (1/3/5/10). Propuesta: raro 1/2/3/5, guardián 1/1/1/2, jefe excepcional 1/1/1/1 | `guide/BestiaryRules` | Nulo |
| SIN-1 | Sangrado y marcas existen, pero aislados en cada rol. Deben tener duración, tope de acumulación y corte de recursión con `CombatEvents.MAX_DEPTH` | `ability/CombatEvents`, `BerserkerKit`, `NewRoles`, `Signatures`, reglas puras (n) | **Alto** |
| SIN-2 | Encargo ya escrito: `docs/PROMPT_CHATGPT_SINERGIAS_ROLES.md` (Tabla A). Sin roles nuevos ni un bono para cada una de las 190 parejas | `ability/ExtraKits`, `ability/SynergyRules` | **Alto** |
| SIN-3 | Hay 14 fusiones y ventaja por agua o lluvia; faltan coberturas, propagación del fuego por viento y similares | `ability/ElementFusions`, `ability/ElementEvolution` | Medio |
| CAD-1 | `ChainStyles` solo distingue Bersérker, Lancero, Monje y Arcanista | `logic/ChainRules`, `ability/ChainStyles` | Medio |
| ROL-1 | V99 §5 lo dejó pendiente tras los 5 pilotos; solo visibilidad | `ability/ExtraKits`, `ability/*Kit`, `docs/` | Nulo |
| ROL-2 | V99 condiciona las mecánicas nuevas a tener datos. Lista de huecos debajo de esta tabla | `ability/*Kit`, `ability/*Rules` | **Alto** |
| INV-1 | `MinionBrain` solo sigue y ataca; hay orden de ataque del Nigromante y silbato del Domador. Se conserva el presupuesto de 16 puntos (V95) | `ability/MinionBrain`, `item/BeastWhistleItem`, paquete C2S (n) | Medio |
| EVO-1 | Hoy son recuentos (bajas, usos, almas). Tabla B de `docs/PROMPT_CHATGPT_SINERGIAS_ROLES.md` | `role/Evolution` | Bajo |
| MOB-7 | Usan modelos vanilla y no están en MOB-4 | `boss/BossManager`, `boss/BossEntities`, modelos (n) | Medio |
| MOB-8 | No hay capa intermedia propia. Contrastar con `docs/ENEMIGOS_DISENO.md` y `docs/IDEAS_v47_v55.md` §3 (Tejedor de Ecos) | `mob/SpawnTableRules`, `mob/ai/MobMoves`, entidades (n) | Medio |
| MOB-9 | No existen | `mob/ModSpawns`, entidades (n) | Bajo |
| EVT-1 | La Niebla no tiene etapas; el Gran Osario aparece al porcentaje configurado | `event/WorldEventManager`, `event/SoulFogRules` | Bajo si no cambia apariciones |
| EVT-2 | Hoy son meteoritos con botín mineral. Las expediciones ya existen (`event/ExpeditionRules`) | `event/WorldEventManager`, `event/StrongEventRules` | Medio: botín |
| EVT-3 | El oscurecimiento progresivo ya existe (`EclipseRules.intensity`) y el presagio es DET-2 | `event/EclipseManager` | Bajo |
| LOR-4 | `chronology.council_three_ways`, `faction.concordance`, `cosmology.veil_frontier` y `faction.permanence` dependen de una cripta opcional | `guide/LoreCatalog`, `guide/LoreRules` | Nulo |
| LOR-5 | Las respuestas están repartidas o sin escribir | `docs/lore/` | Nulo |
| LOR-6 | La función histórica y las 60 sendas ya están en `docs/lore/03_GREMIOS.md` y `04_DOCTRINAS_Y_SENDAS.md`. Solo oficio o gremio (`AGENTS.md` §3) | `guide/LoreCatalog`, idiomas | Nulo |
| ECO-1 | `tower_core`, `shrine_sigil` y `warlord_medallion` no tienen receta (pero sí usos en Java: núcleo de arma y mejora de frascos) | `docs/BALANCE.md`, recetas y botín | Nulo |
| ECO-2 | Los contratos no se encadenan | `contract/ContractRules`, recetas | Medio |
| STR-4 | No existe | `world/`, estado persistente (n) | Bajo |
| HAB-1 | Las 10 habilidades ya tienen hitos 10–50; sería contenido encima, no sustitución | `logic/SkillMilestones` | Medio |
| PRO-1 | Ya hay nodos en 34/36/38 y 42/45/48; solo cambia la presentación | cliente `screen/RolesScreen`, idiomas | Nulo |

**Huecos de ROL-2:** Marcial: Katas con resultados distintos, estilo Tortuga y combate montado. Arcana y Sombra: gasto variable de
cargas, recarga anticipada, tramos de Corrupción y forma favorita. Guardián y Artesanía: melodías del Bardo, modos de torre y
formaciones del arsenal.

**Descartado o aplazado:** esquiva perfecta, Grulla con esquiva y disparo tras esquiva (EST-2 aplazado); un bono por cada pareja y
roles nuevos; ritmo sincronizado del Bardo; cancelar habilidades y ataques descendentes; lore de rol basado en origen o herencia.

**Para QA-2:** la telemetría no registra el daño mitigado ni las veces que se alcanza `maxDamageMultiplier` (×6). Por cálculo, con las tasas por
defecto, reunir los materiales de criatura del Ancla pide unas 65 bajas de la Niebla con un 90 % de probabilidad, y 108 si se suma
la Llave del Velo; falta medir cuántas permite un evento real.

---

## 4. Cómo pedirle ayuda a Codex

Codex trabaja mejor con tareas **cerradas y con frontera de archivos**. Prompt de arranque para cada encargo:

```
[Bloque de contexto común de docs/PLAN_MAESTRO_PENDIENTES.md §1.3]

Eres el ejecutor del punto <ID> de docs/PLAN_MAESTRO_PENDIENTES.md. Lee esa ficha y los documentos que enlaza.
Trabaja en una rama propia codex/<id-en-minúsculas> creada desde main, en un worktree (docs/FLUJO_GIT.md).
Frontera: solo puedes modificar los archivos que lista la ficha; si necesitas otro, para y pregunta.
Claude trabaja en paralelo en <IDs de Claude en curso>; no toques sus archivos.
Antes de terminar: ./gradlew build, los --check de tools/ que afecten, e informe de AGENTS.md §8.
No hagas merge a main ni abras PR: el autor integra.
```

Reparto inicial propuesto para trabajar **en paralelo sin chocar**:

| Claude | Codex | Autor |
|---|---|---|
| INT-1, INT-2 → OPT-1 → IA-1 → MOB-1/3 | GEN-1 → UI-1 → LOR-3 → ART-2 | QA-1/STR-1 (probar V88–V91 y lo «sin validar»), decisiones de §5 |

## 5. Decisiones que necesito del autor antes de empezar

1. **INT-1:** ¿integramos la rama de efectos (27 commits) renumerando sus versiones como V92–V99? ¿Mantienes el PvP con activas
   activado por defecto que trae?
2. **INT-2:** ¿qué implementación de Parada y Mensajes en el suelo se queda: la de `main` o la de `c7-combate-avanzado`?
3. **MOB-6:** ¿criaturas propias para Eclipse y Lluvia de brasas, o vanilla con afijos?
4. **MEM:** ¿«liberar memoria» se refiere al servidor del juego (OPT-1), a tu equipo de desarrollo, o a otra cosa?
5. **CFG-2:** ¿SOFTCAP es el valor por defecto definitivo?
6. **Mercader (ECO-1):** `docs/PLAN_IDENTIDAD_ROLES.md` dice que ninguna habilidad puede generar esmeraldas, pero `MerchantKit` las
   suelta al matar élites y campeones (N9) y entrega una periódica (N2). ¿Son excepciones o se corrigen?
7. **COOP-1:** ¿los contratos de grupo deben exigir cercanía, como el bestiario? **Decidido** (2026-12-26): sí, la misma regla de presencia.
