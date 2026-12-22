# V63 — Jefes animados (GeckoLib): diseño de los tres primeros

Estado: **base, Coloso Sin Rostro, Guardián Desmontado y Autómata Antiguo jugables**. El Coloso usa el modelo reconstruido.
Fase 3 implementada en v65 (provisional, ver §3 y §4). Pendiente: validación de combate en partida (esferas, devolución,
aturdimiento, piezas), modelos y animaciones definitivos (K5, Codex) y las estructuras con arena.

Criterio (§0 de `IDEAS_v47_v55.md`): inspiración de tono, nombres, formas y ataques **originales**.

## 1. Base común (`boss/AnimatedBossEntity`)

| Pieza | Detalle |
|---|---|
| Dependencia | GeckoLib **4.7.7** (última que admite Fabric Loader 0.16.x; las 4.8+ piden 0.17). Obligatoria en cliente y servidor. Repositorio `dl.cloudsmith.io/public/geckolib3/geckolib/maven/`, sin dependencias transitivas |
| Fases | `BossRules.phase(vida)`: 1 (> 66 %), 2 (≤ 66 %), 3 (≤ 33 %). Al entrar: animación `phase_two`, sonido, aviso a los jugadores de la barra y `onPhase` del jefe |
| Ataques | `BossMoveRules` (puro, JUnit): repertorio con fase mínima, distancias, aviso (`windup`), enfriamiento y peso; sorteo ponderado entre los posibles |
| Aviso | Durante el `windup` el jefe se detiene, mira al objetivo y emite partículas (`telegraph`); al acabar, `strike` |
| Animaciones | Controlador `move` (`idle`/`walk` según se mueva) y controlador `action` con animaciones disparadas por el servidor (`triggerAnim`) con el mismo nombre que el ataque |
| Barra | Barra de jefe vanilla (`ServerBossBar`) para quien lo ve; no recibe afijos de élite ni escalado de Amenaza (lleva nombre y la etiqueta `elite_checked`) |
| Persistencia | Fase en NBT (`aptitudes_phase`); no desaparece |
| Recursos | `geo/entity/<id>.geo.json`, `animations/entity/<id>.animation.json`, `textures/entity/<id>.png`; renderizador `client/render/BossRenderers` (`DefaultedEntityGeoModel`, el hueso `head` sigue la mirada) |

### Contrato para los modelos (K5)

- Huesos obligatorios: `root`, `body`, `head` (gira con la mirada), y los que use cada animación.
- Animaciones obligatorias: `idle` (bucle), `walk` (bucle), `phase_two` y una por ataque con el **mismo id**
  y una duración ≈ `windup` + 10 ticks; el golpe visual debe coincidir con el final del `windup`.
- Arte original hecho en Blockbench (plugin GeckoLib) o generado; los de prueba los genera
  `tools/models/gen_boss_models.py` (`--check`).

## 2. El Coloso Sin Rostro (`aptitudes:faceless_colossus`) — jugable

Guerrero gigante de armadura oscura sin rostro, con espadón. El cuerpo mide 3,4 bloques visuales y la caja de
colisión mide 1,6 × 3,4 bloques, con ojos a 3,14. El editable es `tools/models/blockbench/faceless_colossus_rebuild.bbmodel`.
Un solo rig y un solo mapa UV se usan para los dos atlas de 512 × 512 con sus máscaras de emisión.
El cliente elige la armadura agrietada en las fases de combate 2 y 3 según un dato sincronizado del servidor.
Durante las acciones, el casco respeta los fotogramas clave. El seguimiento de la mirada se aplica durante el movimiento libre.
Un controlador de GeckoLib mezcla locomoción y acciones. La IA espera a que termine el clip de ataque, con 2 ticks
de transición y un recobro de 12 ticks para el tajo o 14 para el golpe descendente y la embestida.
El aturdimiento prevalece sobre la transición de fase. El bono de velocidad de la armadura agrietada se aplica
también al restaurar un Coloso de fase avanzada.

La embestida mantiene 1,6 bloques por tick durante su ventana de ocho ticks. La física resuelve cada paso
y el contacto se comprueba sobre el recorrido entre dos posiciones. Se cancela antes de avanzar si termina
la ventana, se invalida el objetivo, muere el Coloso o se rompe su postura. El banco aislado de
`tools/testing/coloso/` comprueba estos casos en Minecraft y permite ejecutar dos clientes de desarrollo.
Los resultados de cierre están en `docs/TESTING.md`.

Los recursos de Blockbench son la fuente de verdad. `tools/models/gen_boss_models.py --check` comprueba
geometría y animaciones con la ruta de recursos indicada en `docs/TESTING.md`. Las herramientas de pintura
legada se usan únicamente sobre copias del atlas antiguo.

| Valor | Fase 1 | Fase 2–3 |
|---|---|---|
| Vida / armadura / daño | 320 / 12 / 10 | igual |
| Velocidad | 0,23 | +30 % (armadura agrietada) |
| Daño recibido | ×1 | ×1,25 |

| Ataque | Fase | Distancia | Aviso | Enfriamiento | Efecto |
|---|---|---|---|---|---|
| `sweep` (tajo) | 1+ | 0–4,5 | 18 t | 30 t | Arco fijo de 140° delante a la altura del espadón, daño ×1, empuje |
| `slam` (golpe descendente) | 1+ | 0–5,5 | 28 t (círculo de 5,5 bloques en el suelo) | 70 t | Onda a ras del suelo, daño ×1,2 y lanzamiento al recibir daño |
| `charge` (embestida) | 2+ | 5–18 | 16 t (humo) | 90 t | Impulso en la dirección anunciada, un golpe de ×0,9 por contacto durante hasta 8 ticks |

- Botín: 8–12 Fragmentos de alma, Corazón de campeón, 3 Esencias de élite (núcleo propio con la estructura).
- Arena: **Ruinas de batalla** (v65), círculo de 21 bloques con columnas rotas como cobertura. Se levanta al invocar el sello (las columnas duran 20 min) y se cierra con niebla al entrar; muro de niebla
  de las arenas v60 (`BossArenas`).
- Cómo se vence: castigar tras el `slam` (largo enfriamiento) y salir del arco del `sweep`; en fase 2, romper la
  línea de la embestida con columnas.

## 3. El Guardián Desmontado (`aptitudes:dismantled_guardian`) — jugable

Implementado en `boss/GuardianEntity` con `PieceBossRules`: tres piezas en orden (yelmo, escudo, guanteletes),
solo la activa absorbe daño, sin piezas el núcleo recibe ×1,5. Ataques: `volley` (tajo lineal de 12 bloques,
fase 1+), `ring` (anillo entre 3 y 6 bloques, centro seguro, fase 1+), `dive` (caída sobre el objetivo, radio 3,
fase 2+). Vida 260, armadura 8, daño 9. Botín: fragmentos de alma y esencia de élite.

Diseño original:

Armadura vacía cuyas piezas flotan. **Mecánica central**: tres piezas (yelmo, escudo, guanteletes) orbitan y
absorben el daño; hay que romperlas **en orden** (la que brilla) para dejar el núcleo expuesto.

| Fase | Comportamiento |
|---|---|
| 1 | Invulnerable salvo la pieza activa (brillo). Ataques: `volley` (las piezas salen disparadas en línea, aviso 20 t) y `ring` (giro de piezas, anillo de radio 4–6, centro seguro, aviso 24 t) |
| 2 | Con una pieza menos: orbitan más rápido; nuevo `dive` (el núcleo cae sobre el objetivo, círculo de 3, aviso 26 t) |
| 3 | Núcleo expuesto, ×1,5 daño recibido; repite `volley` y `dive` con menos enfriamiento |

- Vida 260 (núcleo); cada pieza 40. Arena: **Santuario profundo**, sala de 17×17 con techo alto.
- Botín: Fragmentos de alma, Esencia de élite y el núcleo propio.
- Implementación prevista: las piezas como entidades ligeras hijas (sin IA) o huesos con estado sincronizado.

## 4. El Autómata Antiguo (`aptitudes:ancient_automaton`) — jugable

Implementado en `boss/AutomatonEntity` y `boss/AutomatonOrbEntity` con `PieceBossRules`: las esferas vuelan rectas;
un jugador que las golpea las devuelve, y la esfera devuelta que alcanza al Autómata lo aturde 5 s (recibe ×2).
Ataques: `orb` (esfera, fase 1+), `stomp` (pisotón, radio 3,5, fase 1+), `beam` (rayo que se corta en bloques
sólidos, fase 2+). Vida 300, armadura 16, daño 7. Inmune al empuje.

Diseño original:

Constructo de piedra y bronce con un ojo que carga un rayo. **Mecánica central**: lanza esferas lentas que el
jugador puede **devolver golpeándolas**; si una devuelta lo alcanza queda **aturdido** 5 s y recibe ×2 de daño.

| Fase | Comportamiento |
|---|---|
| 1 | `orb` (esfera lenta devolvible, aviso 20 t) y `stomp` (pisotón, radio 3, aviso 18 t) |
| 2 | `beam` (rayo cargado en línea recta, aviso 30 t con línea de partículas; lo corta un bloque sólido) |
| 3 | Dos esferas seguidas y `beam` en barrido de 60° |

- Vida 300, armadura 16, inmune al empuje. Arena: **Templo mecánico**, nave rectangular con pilares que cortan
  el rayo. Botín: Fragmentos de alma, Esencia de élite y el núcleo propio.

## 4 bis. Custodio de las Cuatro Llaves (mob normal, MOB-1)

No es un jefe animado: usa el marco de IA-1 (`mob/ai`), pero sus clips siguen el mismo contrato de nombres exactos.
Claves (prefijo de `gen_mob_models.py`): `animation.custodio_cuatro_llaves.idle`, `walk`, `keys_turn` (30 t, contacto en
t 20), `core_pulse` (30 t, contacto en t 22) y `ground_seal` (35 t, contacto en t 24). Cifras en `mob/CustodioRules` y
diseño en `docs/MOB1_CUSTODIO.md`; la prueba `mob/ai/TelegraphedClipResourcesTest` vigila que existan y duren lo previsto.

## 5. Pendientes

1. Hecho en v65: fase 3 del Guardián (`volley` 30 t y `dive` 50 t de enfriamiento) y del Autómata (dos esferas en abanico de 8° en vez de seguidas, rayo en barrido de 60°). El aviso del rayo sigue dibujando una línea y el barrido no corta por bloques sólidos.
2. Validar en partida el combate de ambos (piezas en orden, esferas devueltas, aturdimiento, rayo cortado por bloques).
3. Modelos, texturas y animaciones definitivos de los tres (K5, Codex) respetando el contrato del §1.
4. Estructuras (Ruinas de batalla, Santuario profundo, Templo mecánico) con arena de niebla y núcleo propio.
