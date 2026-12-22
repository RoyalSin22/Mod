# Auditoría de estructuras y lluvia de ideas (2026-12-13)

Estado: **PROPUESTA para decidir con el autor.** Nada de este documento está implementado. La parte 1 es un
inventario verificado leyendo el código y los JSON; las partes 3–5 son ideas (no decisiones). Respeta las
exclusiones de `AGENTS.md` §3: ninguna idea usa linajes, razas, pactos ni herencias. «Orden», «gremio» y «cargo»
son instituciones, no ascendencia.

## 0. Decisiones del autor (2026-12-15)

| # | Pregunta | Respuesta | Cómo la leo (a confirmar) |
|---|---|---|---|
| 1 | ¿Alinear torre, santuario y campamento con la Vigilia? | **Sí** | Las tres estructuras antiguas pasan a ser parte del lore de la Vigilia de las Tres Almenas (puestos, refugios y campamentos de su entorno). Sin tocar `BossKind` ni ids de registro |
| 2 | ¿Variantes por bioma? | **Sí, para campamentos y santuario de Hoguera; el Templo del Custodio solo en el desierto** | Campamento y santuario: misma planta, otra «piel» por bioma. Custodio: **no tiene variantes; solo se genera en biomas de desierto** (ver riesgo R1) |
| 3 | ¿Rareza del Custodio? | **Debe seguir siendo una estructura rara** | No se baja la región de 32×32. Se mantiene (y la restricción de desierto la hará aún más rara) |
| 4 | ¿Cuántas estructuras nuevas? | **«Con esas estructuras estamos bien»** | Se acepta la lista de §5 (N1–N8) como el alcance máximo; se implementan una a una, no todas a la vez |

### Riesgos que se derivan de estas decisiones

- **R1 · Custodio solo en desierto + región de 32×32.** Hoy la rejilla designa **un chunk por región** sin mirar el
  bioma. Si ese chunk no es desierto, el templo no sale. En un mundo con poco desierto podría no existir ningún
  Templo del Custodio, y **sin él no hay Damnorath ni Vasos de vida** (la cadena de progresión se rompe). Hay
  que decidir una de estas soluciones antes de implementarlo:
  | Opción | Cómo | Efecto |
  |---|---|---|
  | A | La rejilla elige, dentro de cada región, **un chunk de desierto** (búsqueda en la región) y no genera nada si no hay desierto | Rareza controlada; regiones sin desierto quedan vacías |
  | B | Igual que A, pero con **respaldo**: si el mundo no tiene desierto cerca del punto de aparición, se permite en badlands o en el bioma más árido disponible | Evita mundos sin Damnorath |
  | C | Solo filtrar por bioma sin tocar la rejilla | La más sencilla, pero la más impredecible: puede no salir en todo el mundo |
  Recomendación: **B**, y comprobar con `/aptitudes locate custodian_temple` en varias semillas.
- **R2 · Mundos ya generados.** Los templos que ya existen en otros biomas siguen donde están; solo los chunks nuevos
  obedecen la nueva regla.
- **R3 · «Desierto» es ambiguo.** ¿Solo `minecraft:desert`, o también badlands/mesa y variantes? Ver pregunta 1 abajo.
- **R4 · Variantes por bioma = más recursos y pruebas.** Cada variante añade paleta, textos opcionales y pruebas
  de plano; se limita a 4–5 pieles por estructura (ver §3.5 y fase 1).

### Plan por fases (propuesta; una versión por fase, sin implementar)

| Fase | Contenido | Tipo |
|---|---|---|
| E1 | Variantes por bioma de campamento y santuario (4–5 pieles) + paleta e iluminación comunes | Código + recursos |
| E2 | Templo del Custodio solo en desierto (opción A/B de R1) + prueba de generación por semilla | Código + `RegionGridPlacement` |
| E3 | Torre en ruinas v2 y alineación del lore con la Vigilia (campamentos, santuario, torre): textos, diarios, bestiario | Código + lore |
| E4 | Narrativa ambiental y salas secretas en Custodio y Torres | Código + lore |
| E5… | Estructuras nuevas N1–N8, **una por versión**, empezando por N1 y N6 | Código + recursos + lore |

Nada se implementa hasta que apruebes este plan y resuelvas las preguntas de abajo.

## 1. Inventario real

| Estructura | Id / clase | Tamaño | Frecuencia | Contenido hoy | Estado |
|---|---|---|---|---|---|
| Torre en ruinas | `tower` / `TowerFeature` | 7×7 octogonal, 4 pisos de 5 | 1 de 240 por chunk | Un cofre por piso (`tower_floor`, `tower_upper`), 2 generadores (zombi/esqueleto y araña/esqueleto), telarañas, azotea con cofre `tower_top` y el **Centinela** (jefe de 3 fases, esqueleto wither) | Funciona; ya existía antes del lore |
| Santuario de Hoguera | `bonfire_shrine` | Círculo de radio 4 | 1 de 150 | Hoguera encendida, 4 columnas rotas, vela, cofre, **Oráculo** (jefe, evocador) | Funciona |
| Campamento | `camp` | 11×11 | 1 de 200 | 3 variantes: cazadores, brujos, bandidos; 2 tiendas, hoguera, 2 cofres, un campeón y 1–2 mobs | Funciona |
| Templo sellado antiguo | `temple` / `TempleFeature` | 15×15, 1 nivel | **Ya no se coloca** (se retiró del registro de biomas); sigue vivo en mundos viejos | Puzle de palancas y placas por anillo de Amenaza, guardián, llave del Relicario | Heredado |
| **Templo del Custodio** | `custodian_temple` | 31×31, 3 pisos + cripta | Región 32×32 (1 por 1024 chunks) | Foso con rampa, Piso 1 Autómata, Piso 2 pruebas (2 oleadas), Piso 3 Puerta + Custodio + 4 cámaras (cobre, hierro, oro, diamante) + Relicario, Cripta de la Niebla opcional | Implementado; sin probar en partida |
| **Las Tres Torres Señoriales** | `three_towers` | 31×31, 3 torres hasta y 44 | Región 24×24 | 2 torres vasallas (Guardián Desmontado cada una), Torre del Señor (Coloso Sin Rostro), recompensa: Plantilla de ascensión + logro | Implementado; sin probar en partida |

Frecuencia relativa aproximada (de más común a más rara): campamento, santuario, torre en ruinas, Tres Torres,
Custodio. Todas se añaden a **cualquier bioma del Overworld** (`foundInOverworld`) en `SURFACE_STRUCTURES`.

## 2. Hallazgos de la auditoría

| # | Hallazgo | Gravedad | Dónde |
|---|---|---|---|
| H1 | **Ninguna estructura mira el bioma.** Un campamento de cazadores aparece igual en el desierto que en la taiga, y el templo en un océano costero igual que en montaña. | Media (inmersión) | `ModWorldGen` |
| H2 | **Paleta única.** Casi todo usa `bricks()` (ladrillos de piedra/musgosos) y madera de abeto. No hay identidad visual por estructura. | Media | `StructureBuilder`, Features |
| H3 | **Torre en ruinas, santuario y campamento son de la v14.** Son planos fijos (sin variantes, sin rotación, sin estado de ruina por edad) y su loot da armas de rol directas, así que compiten con la progresión de las Tres Torres y del Custodio. | Media (balance) | `tower_floor.json` |
| H4 | **La torre en ruinas tiene un jefe real** (Centinela) pero su lore no está escrito: no hay entrada de bestiario ni crónica propia. Lo mismo el Oráculo y los campeones de campamento. | Media (lore) | `BossKind` |
| H5 | **No hay estructuras bajo tierra salvo el Custodio.** Cuevas, minas y profundidades no tienen nada del mod. | Oportunidad | — |
| H6 | **No hay estructuras de Nether ni de End.** La Lluvia de brasas trae criaturas del Nether al Overworld, pero el Nether no tiene lugar propio. | Oportunidad | — |
| H7 | **Iluminación funcional, no atmosférica.** Linternas sueltas y braseros; sin diseño de luz (puntos fríos y cálidos, pozos de oscuridad, luz que guía). | Baja | Layouts |
| H8 | **Rareza del Custodio:** 1 por 1024 chunks, unas 8 veces más raro que lo pretendido en D-35; ya señalado en `V86_DUNGEON_COLOSO.md` §8. La cadena de Damnorath depende de él. | Alta (progresión) | `placed_feature/custodian_temple.json` |
| H9 | **Todas las estructuras «especiales» son de combate lineal** (entrar, vencer, cofre). No hay exploración con secretos, puzles distintos, sigilo ni narrativa ambiental (se quitó el puzle en V70). | Alta (variedad) | Custodio, Torres |
| H10 | **Sin multijugador pensado en el diseño de salas:** las oleadas escalan en número pero las salas son del mismo tamaño para 1 que para 5 jugadores. | Baja | `TempleSealBlockEntity` |
| H11 | **Modo de fallo:** si `suitable` falla, la estructura simplemente no sale; no hay plan B (nivelar, plataforma, pilares sobre agua). Esto reduce más la frecuencia real. | Media | `StructureBuilder.suitable` |
| H12 | **Posible choque de datos:** la torre en ruinas y los jefes de santuario/campamento usan `BossKind` con `BossManager`, que el Custodio y las Torres no. Dos sistemas de jefe conviven. | Baja (deuda) | `boss/` |
| H13 | **Todo sin probar en partida** (Custodio, Torres, cripta): el tamaño de salas, la visibilidad y el ritmo son estimaciones. | — | — |

## 3. Principios de diseño comunes (propuesta)

Ideas que se aplican a **todas** las estructuras, para que formen una familia y no seis piezas sueltas.

### 3.1 Cada estructura = una pregunta de juego distinta

| Estructura | Pregunta que plantea | Habilidad que pide |
|---|---|---|
| Campamento | «¿Ataco o rodeo?» | Lectura del terreno, combate pequeño |
| Santuario | «¿Descanso aquí?» | Gestión de recursos y riesgo |
| Torre en ruinas | «¿Hasta dónde subo?» | Verticalidad, saqueo con riesgo creciente |
| Tres Torres | «¿En qué orden las abro?» | Combate de jefes, preparación |
| Custodio | «¿Qué hay debajo?» | Resistencia, descenso, recursos |
| Nueva: mina / cueva | «¿Cabe uno más?» | Exploración, sigilo, luz |
| Nueva: observatorio / puzle | «¿Qué quiere decir esto?» | Observación |

### 3.2 Capas de lectura (cada estructura debe tener las cuatro)

1. **Silueta lejana** (se reconoce a 60 bloques): chimenea, espada, aguja, humo.
2. **Entrada que cuenta algo** (una sola frase visual: cadáveres, banderas rotas, un portón forzado).
3. **Recorrido con ritmo**: sala de tensión → sala de calma → clímax → recompensa.
4. **Detalle para el que mira**: carteles con las 12 frases de los Mensajes en el suelo, libros con texto del lore, huellas de saqueo.

### 3.3 Iluminación (una regla por zona)

| Zona | Luz | Bloques sugeridos |
|---|---|---|
| Entrada | Cálida y escasa, invita a entrar | Linterna, antorcha, vela |
| Pasillos | Franjas alternadas luz/oscuridad | Linterna de almas cada 6 bloques |
| Sala de combate | Alta y pareja (justicia: ver al enemigo) | Lámparas de redstone apagadas y encendidas al empezar |
| Sala del jefe | Una sola fuente dramática | Brasero central, rayo de luz por un hueco del techo |
| Cámara de recompensa | Luz dorada que cambia con la llave | Luces de mar, glowstone tras cristal |
| Peligro oculto | Luz fría **más tenue** | Linterna de almas, `sculk` sin sensores |

Regla práctica: **nunca** un spawn de mob vanilla accidental (nivel de luz ≥ 8 en salas con generador) para que
el combate sea siempre intencional y no se mezcle con el spawn natural.

### 3.4 Paletas por estructura (propuesta)

| Estructura | Paleta | Acentos |
|---|---|---|
| Torre en ruinas | Piedra musgosa, abeto, hierro | Telarañas, barrotes, hiedra |
| Santuario de Hoguera | Piedra pulida, cuarzo, flores | Velas, luz cálida |
| Campamento | Lana, madera, paja | Humo, tendederos, barriles |
| Tres Torres | Ladrillo de piedra, pizarra profunda, bronce | Banderas con las tres almenas, armaduras vacías |
| Custodio | Arenisca, cobre (oxidado a distintos niveles según el piso), oro | Runas, luz ritual |
| Cripta de la Niebla | Hueso, sculk, soul sand | Linternas de almas |

### 3.5 Variantes y estados (propuesta)

- **Variantes por bioma** (cierra H1): mismas salas, otra «piel» (desierto: arenisca; nieve: piedra y abeto nevado;
  pantano: raíces y agua; mesa: terracota).
- **Estado de ruina**: 3 niveles (intacta / dañada / colapsada) elegidos por semilla; el loot es el mismo pero
  cambia el recorrido (un muro caído abre un atajo, una escalera rota exige otro camino).
- **Rotación 4 direcciones** y espejo (hoy los planos son fijos).
- **Terreno hostil**: si no cabe, **plataforma o terraplén automático** en lugar de abortar (H11).

## 4. Lluvia de ideas por estructura

Formato: *qué es → salas → usos → lore → enemigos → decoración e iluminación → detalle memorable*.

### 4.1 Campamento

- **Salas:** perímetro con 2–3 tiendas, un «almacén» (carro o barril), un puesto de vigilancia elevado.
- **Usos:** recurso temprano (comida, flechas, armas básicas); fuente de **pistas** (mapa a una torre o templo
  cercano); prueba de combate pequeño antes de las mazmorras.
- **Variantes más allá de las 3 actuales:** *Mercaderes naufragados* (cofre con esmeraldas… **sin** generar economía:
  solo objetos), *Peregrinos del Velo* (ocupan una hoguera de almas, bajo Niebla se vuelven hostiles), *Ingenieros
  en ruinas* (trampas de redstone, torreta rota), *Cuadrilla de buscadores de reliquias* (excavación).
- **Lore:** son «los que llegaron antes» y no volvieron; cada campamento deja un **diario** de 3 frases con la fecha
  del Eclipse en que cayeron.
- **Enemigos:** el campeón actual + 1–2 de la banda; **perro/lobo** atado como alarma; vigía con arco en la torreta.
- **Decoración:** tendedero, sacos, tablón de «se busca», huellas hacia fuera, mapa clavado con una cruz.
- **Iluminación:** una hoguera y **una sola** luz secundaria (linterna del puesto); de noche se ve de lejos.
- **Detalle memorable:** el cofre del campamento está **cerrado con una llave** que lleva el campeón (decisión
  simple que convierte el combate en objetivo).

### 4.2 Santuario de Hoguera

- **Salas:** círculo exterior (ruinas), altar central, una **cripta pequeña** debajo con la ofrenda.
- **Usos:** punto de descanso y guardado; **mejora de frascos** cercana; lugar de **ofrenda** (aquí se entregan
  Damnorath o Anclas del Velo en lugar de solo en la Hoguera portátil).
- **Lore:** santuarios de la Primera Era donde los gremios fijaban la Esencia; cada santuario tiene un nombre y una
  estrofa en el grimorio; el Oráculo es un residuo que no recuerda por qué custodia.
- **Enemigos:** el Oráculo (ya existe); bajo Niebla, errantes que rodean el santuario; al caer la noche, **guardias
  espectrales** que lo protegen del jugador (si su Amenaza es alta).
- **Decoración:** estatuas rotas de figuras anónimas (sin rostro, coherente con el Coloso), círculos de velas,
  agua de pozo con luz sumergida.
- **Iluminación:** la Hoguera es **la** luz; el resto se apaga en un radio de 6 si hay Niebla.
- **Detalle memorable:** la hoguera **no** se enciende sola: el jugador la enciende al primer uso (anima el
  tutorial de la Hoguera).

### 4.3 Torre en ruinas (rediseño sugerido)

- **Salas por piso (actual → propuesto):** P1 recibidor y almacén; P2 barracones (generador); P3 biblioteca
  (generador de arañas + libros con lore); P4 observatorio con cofre superior; azotea con el Centinela.
- **Usos:** cofre de **botín mediano** y primer **Centinela**; introducción al combate vertical; punto de
  observación (mapa del entorno: la torre revela estructuras cercanas con un objeto «Catalejo»).
- **Lore:** atalayas de la **Vigilia de las Tres Almenas** (vincula con las Tres Torres): puestos avanzados que
  señalaban con fuego la llegada del Eclipse. Su fuego se apagó el día del Primer Eclipse.
- **Enemigos:** el Centinela como jefe de azotea; en pisos intermedios, **armaduras animadas** (zombis con
  armadura) y, de noche, **murciélagos del Velo**.
- **Decoración:** estandartes rotos, un **cadáver con diario** en el piso 3, tapices apolillados, palanca de la
  señal de fuego en la azotea (no hace nada… hasta el Eclipse: se enciende sola, pista de lore).
- **Iluminación:** escalera con ventanas que dan luz diurna; luz de linterna en rellanos; la azotea con un
  **faro apagado** (brasero sin encender).
- **Detalle memorable:** una **cuerda** cae por el exterior para bajar rápido desde la azotea (alternativa al
  descenso de 20 bloques).

### 4.4 Las Tres Torres Señoriales (V86, ya en código)

- **Mejoras de diseño a revisar tras probarlas:**
  - **Patio central** con *estatuas de espadachines* a los que no se puede dañar (decoración) y una **fuente
    seca** donde el controlador oculta una pista sobre el orden.
  - **Interior de cada vasalla:** P1 corredor de armeros, P2 sala de entrenamiento con maniquíes (golpearlos da
    una pista), P3 comedor con el banquete congelado en el tiempo (decoración narrativa), sala del Guardián con
    la armadura vacía en pedestal.
  - **Torre del Señor:** vestíbulo con retratos de los **mariscales anteriores** (cargos, no linaje), sala del
    trono con silla vacía, balcón con vista a las otras dos torres.
- **Lore:** la Vigilia custodiaba el paso hacia una grieta del Velo; la armadura infundida del Mariscal es lo que
  queda de su alma. No hay villano que «traiga el Eclipse»: es consecuencia.
- **Enemigos:** caballeros corrompidos (variantes de esqueleto y zombi con yelmo), **Guardián Desmontado**
  (subjefe), **Coloso Sin Rostro** (final). Idea: un **tercer tipo de mob** exclusivo de la estructura (*Escudero
  Hueco*, armadura sin nada dentro que se reensambla una vez).
- **Decoración:** banderas con tres almenas, armaduras en soportes (que cobran vida al pasar), barandillas de
  hierro, vitrales (cristal tintado).
- **Iluminación:** cada torre con un **color de luz propio** (oeste cálido, este frío, Señor púrpura/rojo) para
  que el jugador se oriente por color.
- **Detalle memorable:** al vencer a cada Guardián se **enciende** una antorcha-faro en lo alto de su torre,
  visible desde lejos: el progreso se ve en la silueta.

### 4.5 Templo del Custodio (V70, ya en código)

- **Mejoras de salas (sin tocar el flujo):**
  - **Foso/rampa:** cadáveres de expedicionarios, una tienda abandonada y un cartel («los que bajan no suben»).
  - **Piso 1 – Atrio:** frescos que cuentan la cadena Niebla → Ancla → Custodio en 6 viñetas (con el color de
    cada metal).
  - **Piso 2 – Sala de pruebas:** dividir en dos alas simétricas (izquierda: ataque, derecha: defensa) con
    gradas; si hay varios jugadores, cada uno pelea en su ala hasta el cierre.
  - **Piso 3 – Antesala:** *sala de las cuatro cámaras* con cuatro hornacinas selladas por color (cobre
    oxidado → verde, hierro → gris, oro → amarillo, diamante → cian); se ve qué llave falta.
  - **Cámara del Custodio:** arena circular con fosos de lava apagados que se encienden en la fase final.
  - **Relicario:** sala pequeña con luz cenital; es la recompensa narrativa del Vaso de vida.
- **Usos:** la **fuente de Damnorath** y de Vasos de vida; progresión principal de medio-final de juego.
- **Lore:** los **cuatro metales** son las cuatro llaves de los antiguos gremios; el Custodio no es villano sino
  cerradura: su puerta custodia un mecanismo hecho para el Velo. El Autómata es el aprendiz que lo ayudó.
- **Enemigos:** Autómata (Piso 1), guardianes de arena (Piso 2), Custodio (Piso 3), Osario campeón (cripta).
  Idea: **Escribas de piedra** (mob estático que «narra» con partículas y debilita si no se interrumpe).
- **Decoración:** runas de color por piso, sarcófagos vacíos, urnas con ofrendas, relieves de pasillos, estatuas
  de guardianes que giran la cabeza hacia el jugador.
- **Iluminación:** cada piso baja un tono (cálido → ámbar → azul → verde de la cripta). Pasillos con **rejillas
  de luz** (columnas de luz que se mueven con botones ocultos).
- **Detalle memorable:** **salas secretas** (una por piso) con un cofre pequeño y una página de lore: se abren
  con un patrón de mensajes en el suelo.

### 4.6 Cripta de la Niebla (V69, bajo el Custodio)

- **Salas:** pozo con escalera, sala circular de oleadas, nicho del cofre final con el Osario campeón.
- **Usos:** reto opcional para quien trae la **Llave del Velo**; recompensa única sin poder nuevo.
- **Lore:** donde los muertos de la Niebla quedan **archivados**; cada nicho de la pared guarda un nombre
  inscrito (ecos del grimorio).
- **Enemigos:** oleadas de muertos (zombis, esqueletos, errantes) y el campeón.
- **Decoración:** nichos con huesos, cadenas, cuerdas con campanillas (suenan al pasar).
- **Iluminación:** casi total oscuridad; **linternas de almas** solo en puntos de decisión.
- **Detalle memorable:** las campanillas avisan de una oleada antes de verla (accesibilidad sonora).

## 5. Estructuras nuevas propuestas

Todas sin linajes ni pactos; son espacios y objetos, no sistemas de ascendencia.

| # | Nombre | Dónde | Idea central | Dificultad / rareza | Conexión con lo existente |
|---|---|---|---|---|---|
| N1 | **Mina del Eco** | Subterránea (cuevas, profundidad media) | Mina abandonada con vagonetas y raíles; sigilo/luz; el Eco de un minero persigue sonidos | Media / común | Lluvia de brasas, Maestría de Minería |
| N2 | **Observatorio del Ocaso** | Colinas / montañas | Torre con cúpula y un instrumento que «predice» el Eclipse; puzle de alineación | Media / rara | Astrolabio del Ocaso, calendario narrativo |
| N3 | **Biblioteca hundida** | Océano / pantano | Edificio parcialmente sumergido con libros de lore y criaturas de agua | Media / rara | Grimorio, crónicas |
| N4 | **Foso del Herrero** | Nether (futuro) | Forja gigante con yunque de obsidiana; el Escorificador es su guardián | Alta / rara | Escorificador de Hierro, Lluvia de brasas, Reforja |
| N5 | **Cámara de espejos** | Subterránea | Puzle de luz y sombras; la Amenaza modifica el diseño | Media / muy rara | Anillo de Amenaza |
| N6 | **Aldea abandonada del Velo** | Superficie, solo bajo la Niebla | Aldea que **sólo aparece mientras dura la Niebla** (los edificios se materializan y se disuelven) | Media / evento | Niebla de almas, aldeano del gremio |
| N7 | **Puente del Mariscal** | Barrancos / ríos grandes | Puente fortificado con peaje de enemigos; atajo hacia las Tres Torres | Baja / media | Tres Torres, Vigilia |
| N8 | **Santuario del Viento** | Cimas | Arena abierta con corrientes de aire, caída libre y jefe aéreo (futuro) | Alta / rara | Agilidad, planeo |

Ideas de **mazmorras de gremio** (instituciones, no linajes): *Archivo del Gremio de Cartógrafos* (puzle de mapas),
*Taller de los Calderos* (alquimia y trampas de vapor), *Cantera de la Concordia* (minería con enemigos de piedra).

## 6. Enemigos por estructura (matriz)

| Estructura | Base | Élite | Jefe | Mobs nuevos propuestos |
|---|---|---|---|---|
| Campamento | Pillager, vindicador, bruja | Campeón de campamento | — | Perro de caza, Vigía |
| Santuario | Errantes bajo Niebla | — | Oráculo | Guardia espectral |
| Torre en ruinas | Zombi, esqueleto, araña | — | Centinela | Murciélago del Velo, Armadura animada |
| Tres Torres | Esqueleto y zombi con yelmo | Caballero corrompido | Guardián / Coloso | Escudero Hueco |
| Custodio | Zombi, esqueleto | Autómata | Custodio | Escriba de piedra |
| Cripta | Zombi, esqueleto, Errante | Osario campeón | — | Nicho vivo (mimic de pared) |

Regla de diseño: los enemigos **nuevos** deben ser **pocos y memorables** (máximo 1 por estructura), con lectura
clara (silueta + sonido) y hit-box simple, para no repetir la carga de los modelos GeckoLib del Osario.

## 7. Prioridad sugerida (para decidir)

1. **Medir y ajustar rareza** del Custodio (H8) y probar Tres Torres y Custodio en partida (H13).
2. **Variantes por bioma + paleta + iluminación** (H1, H2, H7): trabajo transversal de bajo riesgo.
3. **Torre en ruinas v2** (H3, H4): alinear con la Vigilia y añadir lore.
4. **Salas secretas y narrativa ambiental** en Custodio y Torres (H9).
5. **Estructuras nuevas** (§5): empezar por N1 (Mina del Eco) y N6 (Aldea del Velo, evento).
6. **Estructuras de Nether** (H6) en una versión posterior.

## 8. Preguntas del primer repaso (contestadas en §0; quedan nuevas al final)

1. ¿Quieres **alinear las estructuras antiguas** (torre, santuario, campamento) con el lore de la Vigilia, o
   mantenerlas independientes?
2. ¿Aceptas **variantes por bioma** como alcance, aunque aumente el volumen de bloques y pruebas?
3. ¿La **rareza del Custodio** (1 por 1024 chunks) es deliberada o conviene bajarla a una región de 11–16?
4. ¿Cuántas **estructuras nuevas** caben en la hoja de ruta (1, 3 o 6)? ¿Alguna es obligatoria (p. ej. Nether)?
5. ¿Los **mobs nuevos** (§6) están permitidos o se prefiere reutilizar los existentes con nuevos nombres y skins?
6. ¿Las narrativas ambientales (diarios, frescos, carteles) se escriben en el grimorio como **Crónicas** o como
   **objetos físicos** en las estructuras?

## 9. Verificación y límites de esta auditoría

- Leídos: `world/*Feature.java`, `ModWorldGen`, `StructureBuilder`, `placed_feature/*.json`, loot de torres y
  campamentos, `docs/V70`, `V69`, `V86`, `ENEMIGOS_DISENO.md`, `lore/07`, `lore/09`.
- **No ejecuté** el juego ni generé un mundo: cualquier afirmación sobre cómo se ve o juega una estructura es de
  lectura de código, no de partida.
- Las frecuencias se calcularon de `rarity_filter` y `region_size`; el número real depende del bioma y de
  `StructureBuilder.suitable`.
- Que el templo antiguo «ya no se coloca» sale del bucle de `ModWorldGen`, que no lo incluye; no lo comprobé en un mundo.
- H12 (dos sistemas de jefe) es una lectura rápida de `BossKind`/`BossManager` frente a `temple/` y `dungeon/`: conviene confirmarla antes de actuar.

## 10. Preguntas nuevas tras las decisiones del 2026-12-15

1. **Desierto:** ¿solo `desert`, o también `badlands` y sus variantes (mesa, bosque de mesa erosionada)?
2. **Respaldo del Custodio (R1):** ¿aceptas la opción B (bioma árido alternativo si el mundo no tiene desierto) o
   prefieres A pura, aun con el riesgo de mundos sin Damnorath?
3. **Alcance de «esas estructuras»:** ¿las ocho (N1–N8, incluida la del Nether N4 y la de cimas N8) o solo las de
   superficie y subsuelo del Overworld (N1, N2, N3, N5, N6, N7)?
4. **Variantes de campamento y santuario:** ¿qué biomas quieres cubrir? Propuesta: llanura/bosque, desierto,
   nieve, pantano y mesa.

## 11. Respuestas del autor a las preguntas nuevas (2026-12-15)

| # | Pregunta | Respuesta |
|---|---|---|
| 1 | ¿«Desierto» incluye badlands? | **Sí**, badlands y sus variantes (mesa, bosque de mesa, mesa erosionada) |
| 2 | ¿Respaldo de bioma árido para el Custodio? | **Sí, aceptado** (opción B de R1) |
| 3 | ¿Qué estructuras nuevas? | **Solo las del Overworld** (N1, N2, N3, N5, N6, N7, N8). La del Nether (N4) se pensará después |
| 4 | ¿Variantes de campamento y santuario? | **Sí:** llanura/bosque, desierto, nieve, pantano y mesa |
| 5 | ¿Quién rediseña? | **ChatGPT se encarga del rediseño** de las estructuras. Claude solo escribe el plan y los prompts; el código lo harán Claude/Codex después, sobre lo que entregue ChatGPT |

El plan y los prompts están en [`PLAN_ESTRUCTURAS.md`](PLAN_ESTRUCTURAS.md) y [`PROMPT_CHATGPT_ESTRUCTURAS.md`](PROMPT_CHATGPT_ESTRUCTURAS.md).
