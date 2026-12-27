# QA-1 — Ronda de pruebas en partida (guion único)

**Para el autor.** Reúne en seis sesiones de juego todo lo que está en `main` **sin probar en partida** (2026-12-23, `main` en
`e3fc80b`). Cada sesión dice qué preparar, qué mirar y en qué sección de `docs/TESTING.md` están los pasos detallados. No repite
esos pasos: aquí está el orden y lo que hay que vigilar. Marca cada casilla al probarla y apunta los fallos en §8.

**Antes de empezar**
- Compila `main` (`.\gradlew.bat build --no-daemon`) y arranca con el mod recién compilado.
- Usa un **mundo nuevo** (Creativo para preparar y Supervivencia para probar) y una copia de tu mundo habitual para la sesión 6.
- Comandos de operador que se usan aquí: `/gamemode`, `/summon`, `/attribute`, `/time`, `/roles primary <rol>`,
  `/roles admin setlevel <jugador> <rol> <nivel>`, `/roles admin settier <jugador> <rol> 1` (Maestro),
  `/roles admin affinity <jugador> <elemento> <puntos>` (150 = nivel 2, 600 = nivel 3), `/aptitudes event start <eclipse|soul_fog|ember_rain>`,
  `/aptitudes place <custodian_temple|three_towers|tower|camp|bonfire_shrine>`, `/aptitudes locate <…>`, `/aptitudes telemetry me`
  y `/aptfx budget` (cliente).
- Si algo falla, guarda `logs/latest.log` y, si se puede, una captura (F2). Con eso Claude puede buscar la causa.

---

## Sesión 1 — Combate cuerpo a cuerpo contra mobs normales (≈ 30 min)

Preparación: Supervivencia, escudo, espada, `/roles primary berserker`. Zombis y esqueletos con `/summon minecraft:zombie`.

| ✓ | Qué | Qué mirar | Pasos |
|---|---|---|---|
| ☐ | Parada (C7 · S3, INT-2 fase A) | Escudo recién alzado: «¡Parada!», gesto, chispas doradas, aturdimiento de 2 s y 3 s de inmunidad; parada tardía; élite o campeón pierde postura | `TESTING.md` «C7 · S3 — Parada y contraataque» |
| ☐ | Golpe cargado (fase B) | Quieto 1 s con el arma: destello y golpe más fuerte; con un hacha y con una lanza; rompe el escudo de otro jugador si hay PvP | «INT-2 · Fase B» |
| ☐ | Encadenamiento (fase C) | El golpe de gracia cuenta 2 en el combo; con combo alto carga en la mitad; la parada da recurso; matices de Bersérker, Lancero, Monje y Mago | «INT-2 · Fase C» |
| ☐ | Feedback común (V96) | Señales de golpe pesado, crítico, bloqueo y curación sin saturar el sonido | «C7 · S3», paso 10 |
| ☐ | Muñeco de entrenamiento (ENT-1) | Lectura de daño por jugador; no muere con golpes enormes; `/kill` lo quita; los gólems no lo atacan; pegarle no cura ni carga recurso | «ENT-1» |

## Sesión 2 — Mobs del mod (≈ 40 min)

Preparación: `/summon aptitudes:custodio_cuatro_llaves`, `aptitudes:escorificador_hierro`, `aptitudes:osario_quebrado` y
`aptitudes:errante_velado`, de uno en uno y luego en grupo.

| ✓ | Qué | Qué mirar | Pasos |
|---|---|---|---|
| ☐ | Respuesta a la parada (INT-2 fase D) | Aviso dorado (se para) y círculo rojo (se esquiva); parar corta el ataque y deja al mob quieto 2 s; el sello del Custodio atraviesa el escudo | «INT-2 · Fase D» |
| ☐ | Tácticas (IA-2) | Rodean al esperar turno, flanquean y el Custodio mantiene distancia con el Sello listo | «IA-2» |
| ☐ | Postura y punto débil (MEC-1) | Barra de postura, rotura con 2 s de aturdimiento y golpe de gracia; punto débil | «MEC-1» |
| ☐ | Bestiario de puntos débiles | Las cartas del Grimorio explican el punto débil de cada mob | `CHANGELOG.md`, «MEC-1, el punto débil en el bestiario» |
| ☐ | Afinidades elementales (MEC-2) | Con el Chamán: debilidades +25 % y resistencias −25 % en las 8 criaturas; visible en el bestiario | «MEC-2» |
| ☐ | Gran Osario por fases (MOB-5) | `/summon aptitudes:gran_osario_quebrado`: núcleos y brazos por fase, máscara emisiva, fisuras en la fase III, clips de aparición, golpe y muerte | «MOB-5» |

## Sesión 3 — Roles: posturas, efectos y el Chamán (≈ 60 min)

Preparación: F5 en tercera persona; para cada rol, `/roles primary <rol>` y su arma (y `/roles admin settier @s <rol> 1` para la de Maestro).
Mejor con un segundo jugador.

| ✓ | Qué | Qué mirar | Pasos |
|---|---|---|---|
| ☐ | Posturas de los 20 roles (EST-1) | Postura visual de su plantilla y también con el arma de Maestro; mecánica con el arma del rol principal: ventaja, contrapartida y efecto fuera de combate (`/attribute`); nada queda tras salir o morir | «EST-1» y `docs/EST1_POSTURAS.md` §3 |
| ☐ | Ángulos de las posturas | Las 16 posturas nuevas tienen ángulos orientativos: anota cuáles se ven raras (brazo cruzado, arma atravesando el cuerpo) | Captura por rol |
| ☐ | Efectos de batalla de los 20 roles (INT-1, V92–V99) | Una habilidad, la firma y la definitiva de cada rol; el gesto del cuerpo encaja con el efecto; nada se dibuja dos veces | Fila «Efectos de batalla» de `AGENTS.md` |
| ☐ | Chamán V103 fases 1 y 2 | Elementos base, mezcla al vuelo, rueda (mantener G), afinidad por uso | «V103 fase 1» y «V103 fase 2» |
| ☐ | Chamán V103 fase 3: elegir Luz y Sombra | Bloqueadas antes del nivel 40; una al 40 y la otra al 50; entre esos niveles se cambian entre sí con un cambio, nunca por un base; las 7 tarjetas caben con la escala grande | «V103 fase 3», pasos 1, 2 y 7 |
| ☐ | Chamán V103 fase 3: fusiones | Llama sagrada contra un zombi, Agua bendita con un compañero herido, Fosa contra un vex y Susurro contra un zombi y contra un jefe (no huye). **Vigila** Susurro contra élites: que no huyan sin parar | «V103 fase 3», paso 3 |
| ☐ | Chamán V103 fase 3: pasivas y detección | Cura de Luz, daño por la espalda y de noche de Sombra, inmunidad a Ceguera, visión nocturna y detección reducida. **Vigila** la cura de Luz en grupo, sumada a la energía de la postura del Chamán | «V103 fase 3», pasos 4 a 6 |
| ☐ | Chamán V103 fase 4: Técnica y supremas | Las siete técnicas a nivel 3 (aviso y sin gasto por debajo) y las tres supremas con sus bases a nivel 2. **Vigila** Tormenta contra un jefe solo (40 de daño) y la cura de Dualidad con muchos enemigos | «V103 fase 4», pasos 1, 2 y 7 |
| ☐ | Chamán V103 fase 4: Tótem, Forma, Guarda y Reacción | Cada elemento hace lo suyo; la Forma se conserva al cambiar; no queda velocidad ni armadura al acabar. **Vigila** el daño con Reacción: ahora sí mejora los hechizos | «V103 fase 4», pasos 3 a 6 |
| ☐ | Retirada de las runas | Un arma con runas de un mundo antiguo devuelve un fragmento de alma por runa; no quedan runas en ningún sitio | «Retirada de las runas» |

## Sesión 4 — Rendimiento con muchos efectos (≈ 20 min)

Preparación: cuatro o cinco jugadores, o tú solo lanzando definitivas seguidas; F3 a la vista (FPS) y `/aptfx budget`.

| ✓ | Qué | Qué mirar | Pasos |
|---|---|---|---|
| ☐ | Presupuesto de partículas (OPT-3) | El gasto no pasa de unas 2400 por segundo; los efectos se ven más finos pero no a medias; prueba `fxParticleBudget` a 200 y a 0 | «OPT-3» |
| ☐ | Limpieza de memoria (OPT-1) | Entrar y salir varias veces sin que suba la memoria del servidor | «OPT-1» |
| ☐ | Presupuesto de invocaciones (V95) | Nigromante, Brujo y Domador a la vez: se retiran las invocaciones más antiguas al pasarse | Fila V95 de `AGENTS.md` |

Si los FPS caen, apunta en qué momento y con qué roles: es la base para OPT-2 (medición con spark).

## Sesión 5 — Estructuras y apariciones (≈ 60 min, STR-1)

Preparación: mundo nuevo y Espectador para recorrer. `/aptitudes place three_towers`, `custodian_temple`, `tower` y `camp`.

| ✓ | Qué | Qué mirar | Pasos |
|---|---|---|---|
| ☐ | Localizar sin congelar (INT-3) | `locate custodian_temple` y `three_towers` responden al momento; `locate camp` busca con progreso | «INT-3» |
| ☐ | Templo solo en biomas áridos (E2) | Templos nuevos solo en desierto o badlands | «E2» |
| ☐ | Templo del Custodio desértico (V89) | Recorrido completo: Autómata, oleadas, Ancla, Custodio, Relicario y cripta | «V89» y `docs/V89_REDISENO_TEMPLO.md` |
| ☐ | Tres Torres (V86, V88, V91) | Fachadas, dos Guardianes, Coloso, recompensa y logro | «V88», «V86 · fase 3» y «V91» |
| ☐ | Torre menor y campamentos (V90, V93) | Pisos, Centinela, alarma y recorridos del campamento | «V90» y «V93» |
| ☐ | Apariciones (GEN-2) | Escorificador en el Nether; Osario y Errante raros en la Superficie; el Errante se disuelve al alba; `modSpawnScale` | «GEN-2» |

## Sesión 6 — Mundo antiguo y eventos (≈ 30 min)

Preparación: **copia** de tu mundo de juego habitual.

| ✓ | Qué | Qué mirar | Pasos |
|---|---|---|---|
| ☐ | Carga sin errores | El mundo abre, los roles y el progreso siguen, no hay errores en `latest.log` | — |
| ☐ | Configuración por categorías (CFG-1 fase 1) | La pantalla de configuración muestra las 8 categorías y todas las opciones siguen ahí | Fila CFG-1 del plan maestro |
| ☐ | Perfiles de dificultad (CFG-1 fase 2) | Botón «Perfil…» (solo operador): la tabla se lee con la escala grande; pide confirmación; tras aplicar Casual o Souls cambian solo esas 10 opciones en la lista y el resto queda igual; Normal deja los valores por defecto; sin permiso, botón inactivo | `CONFIGURATION.md`, «Perfiles de dificultad» |
| ☐ | Eventos | `/aptitudes event start soul_fog`, `ember_rain` y `eclipse`: aparecen sus criaturas y sus jefes | «T1 — eventos por activación» |

---

## 7. Qué enviarle a Claude al terminar

1. Esta tabla con las casillas marcadas.
2. Por cada fallo: qué hiciste, qué esperabas, qué pasó, una captura si se ve, y `logs/latest.log`.
3. La salida de `/aptitudes telemetry me` tras la sesión 1 y la sesión 3 (sirve para QA-2, el balance con datos reales).
4. Los valores de `/aptfx budget` en el peor momento de la sesión 4.

## 8. Fallos encontrados

| Sesión | Qué | Gravedad (bloquea / molesta / detalle) | Notas |
|---|---|---|---|
| | | | |
