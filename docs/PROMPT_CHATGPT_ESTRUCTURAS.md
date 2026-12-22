# Prompts para ChatGPT: rediseño de estructuras de Aptitudes

Cómo usarlo: (1) pega **§0 completo** como primer mensaje en una conversación nueva y espera la confirmación; (2) pega después **un solo prompt** (A, B, C…)
por mensaje; (3) trae la respuesta a Claude, que la revisa con la checklist de `PLAN_ESTRUCTURAS.md` §5 antes de que la apruebes. ChatGPT **no tiene
acceso al repositorio**: todo lo que necesita está en este archivo. Plan y reparto de trabajo: [`PLAN_ESTRUCTURAS.md`](PLAN_ESTRUCTURAS.md).

---

## §0 · Mensaje de contexto (pegar primero)

### 0.1 Contexto

```
Eres diseñador de niveles y de ambientación para «Aptitudes», un mod de Minecraft (Fabric, 1.21.1) con progresión de roles, jefes y eventos. Vas a REDISEÑAR
estructuras que se generan en el mundo. Responde siempre en español, con rigor y orden. No escribas código Java ni JSON del mod: entrega diseño, planos y textos.

TONO: fantasía oscura, ruinas antiguas, memoria y pérdida; sobrio, nunca humorístico.

LORE (resumen que debes respetar):
- La «Primera Era» terminó con el «Primer Eclipse», un hecho histórico. No lo confundas con el Eclipse que el jugador invoca hoy.
- El «Velo» separa planos de existencia. Los «Ecos» son residuos de Esencia que persisten tras la muerte; explican la Niebla de almas y a los muertos que se levantan.
- Hay instituciones antiguas (gremios, la Orden de los Cuatro Sellos, la Concordia de los Gremios, Testigos del Umbral). Son INSTITUCIONES, nunca familias.
- «Vigilia de las Tres Almenas»: orden militar que guardaba un paso hacia una grieta del Velo con tres torres. Su líder era el «Mariscal» (un cargo, sin nombre propio). Al caer el Primer Eclipse su alma se infundió en su armadura: hoy es el Coloso «Sin Rostro». Sus caballeros son los Guardianes «Desmontados». Las atalayas, refugios y campamentos del entorno fueron sus puestos avanzados.
- Cadena de juego: el aldeano del gremio inicia la Niebla de almas → se fabrica el Ancla del Velo → el Templo del Custodio (subterráneo, en desierto) → el Damnorath → el Eclipse.
- Estructuras que ya existen: Campamento (cazadores, brujos, bandidos), Santuario de Hoguera, Torre en ruinas, Las Tres Torres Señoriales (3 torres, jefes Guardián y Coloso), Templo del Custodio (3 pisos + cripta, arenisca y cobre).

PROHIBIDO ABSOLUTO (no negociable): linajes, razas, pactos, herencias raciales o de linaje, progresión basada en ascendencia, ni mecánicas que lo sugieran indirectamente.
Tampoco: «casa», «estirpe», «dinastía», «herederos»; ni copiar construcciones, nombres o símbolos de obras protegidas (nada de Juego de Tronos, Berserk, etc.).
Las esmeraldas son economía real del juego: NINGUNA estructura debe ser fuente de esmeraldas (el botín que propongas no las incluye).
```

### 0.2 Reglas técnicas del medio (obligatorias en cada entrega)

```
- Bloques: SOLO bloques vanilla de Minecraft 1.21.1, con su id (p. ej. minecraft:mossy_stone_bricks). Nada de mods.
- Una estructura ocupa como máximo un cuadrado de 31×31 bloques en planta (radio 15 desde el centro, que es el «origen»). Indica la altura y las cotas relativas al suelo de la superficie (y = 0) y negativas bajo tierra.
- Las estructuras NO crean enemigos al generarse: tú sólo indicas dónde y cuáles; el mod los activa después. Dibuja los puntos de aparición.
- Solo criaturas ya existentes (ver lista). Si crees imprescindible una nueva, descríbela aparte, marcada «OPCIONAL, NO IMPLEMENTAR SIN APROBACIÓN».
- Iluminación: evita que el nivel de luz permita aparición accidental de mobs vanilla fuera de las salas de combate previstas.
- El jugador debe poder recorrerlo de verdad: toda sala con acceso (puertas, escaleras de bloque, escaleras de mano) y sin tramos que exijan romper bloques, salvo puertas «selladas» que indiques.
- Terreno: asume que se nivela el patio y el cimiento; no dependas de un terreno concreto, salvo que lo declares.
- Texto de lore: español, frases cortas, sin spoilers de jefes en carteles de entrada. Máximo 3 frases por diario/cartel.

CRIATURAS EXISTENTES que puedes usar:
 Vanilla: zombie, skeleton, spider, cave_spider, husk, stray, drowned, pillager, vindicator, witch, evoker, vex, wither_skeleton, silverfish, bat, wolf, iron_golem.
 Del mod: errante_velado (muerto errante de la Niebla), osario_quebrado (muerto de hueso y tierra), escorificador_hierro (Nether/Lluvia de brasas; no usarlo en estas estructuras),
 ancient_automaton (subjefe del templo), custodio_cuatro_llaves (jefe del templo), dismantled_guardian (subjefe de las torres), faceless_colossus (jefe de las torres),
 gran_osario_quebrado (jefe de la Niebla; no usarlo en estructuras).
 Niveles de dificultad del mod: el «anillo de Amenaza» va de 0 a V según la distancia al punto de aparición; el botín y la vida de las criaturas escalan con él.
```

### 0.3 Plantilla de entrega (cada respuesta debe seguirla, con estos encabezados)

```
# <Nombre> · Entrega de diseño
1. FICHA: id propuesto (snake_case), bioma(s), frecuencia relativa (más/igual/menos común que campamento, santuario, torre, Tres Torres, Custodio), una frase de «qué pregunta plantea al jugador», duración estimada de visita.
2. MEDIDAS: planta (≤31×31), cotas de suelo y techo por nivel (y=0 superficie), altura máxima.
3. PLANOS ASCII POR NIVEL: una cuadrícula por nivel con leyenda (una letra por tipo de bloque o elemento; indica el norte arriba y el origen en el centro). Marca puertas selladas, escaleras (dirección), cofres, puntos de aparición (S), antorchas/luces (L) y secretos (?).
4. TABLA DE SALAS: nombre, nivel, dimensiones (x·y·z), posición del centro relativa al origen, función, conexión (de/a), iluminación, enemigos, decoración clave.
5. FLUJO: el recorrido del jugador paso a paso (tensión → calma → clímax → recompensa) y qué puertas se abren con qué condición.
6. PALETA: bloques por zona (suelo, muro, techo, acento, ruina, vegetación). Si hay pieles por bioma: una tabla paralela por piel con el MISMO plano y solo los bloques cambiados.
7. ILUMINACIÓN: qué luz hay en cada zona, color (cálida/fría), por qué (guía, amenaza, descanso) y los bloques usados.
8. ENEMIGOS: por sala, con ids de la lista; número base para 1 jugador y cómo escalaría con 2–4.
9. BOTÍN (temas, no cifras): qué tipo de objetos hay en cada cofre y por qué (sin esmeraldas).
10. DECORACIÓN Y NARRATIVA AMBIENTAL: detalles que cuentan algo sin texto (cadáveres, marcas, objetos), y los textos cortos (diarios, carteles) con una clave propuesta `structure.aptitudes.<id>.<nombre>`.
11. LORE: 1 párrafo (≤80 palabras) para el grimorio, coherente con el resumen; sin linajes ni pactos.
12. SECRETOS: 1 secreto por estructura grande (cómo se encuentra y qué recompensa narrativa da).
13. RIESGOS Y PENDIENTES DE DECISIÓN: lo que dudas o necesitas que el autor decida (lista numerada).
14. VERIFICACIÓN: confirma que cabe en 31×31, que todo bloque es de 1.21.1 y que no hay linajes/pactos/esmeraldas. Si algo no cumple, dilo.

NO inventes datos del mod. Si te falta información, haz hasta 3 preguntas concretas ANTES de diseñar.
```

Confirmación esperada de ChatGPT tras §0: un resumen de 5 líneas con las reglas y «lista para recibir el primer encargo».

---

## Prompt A · Campamento (E1, corregido sobre V90) — capa narrativa y objetivo

Corrección (2026-12-22): la auditoría se hizo sobre una base anterior a V90. El campamento **ya está rediseñado** (plano `dungeon/CampLayout`, radio 14, cuatro formas, siete tipos, materiales por bioma). Este encargo ya no pide pieles ni planos: pide la **capa narrativa** y un objetivo.

```
ENCARGO A: añade la capa NARRATIVA y un OBJETIVO al CAMPAMENTO de Aptitudes, sin cambiar su plano.

DATOS ACTUALES (ya implementados; no los rediseñes):
- Planta hasta 29×29 (radio 14). La semilla elige una de cuatro FORMAS: círculo de tiendas, fortín de empalizada con puesto de vigía accesible, línea de camino con carros y barricadas, terraza con rampa.
- Siete TIPOS de ocupantes, cada uno con tela, utilería, enemigos y botín propios: cazadores, brujos, bandidos, mercaderes asaltados, desertores, cultistas del Velo y buscadores de reliquias.
- Materiales por bioma ya hechos: llanura, abedul, taiga, nieve, sabana, jungla, pantano, desierto y badlands (cambian madera, piedra y suelo).
- Grupo de 4, 6 u 8 miembros más un capitán según el anillo de Amenaza; centinelas que dan la alarma; un cofre oculto bajo una baldosa de lana amarilla; hoguera de campamento como luz principal.
- Lore que ya existe en el grimorio, «Los campamentos de camino» (NO lo contradigas ni lo repitas): tras la caída de la Primera Era, quienes sobrevivieron al «Olvido» se reunieron en campamentos junto a las rutas; había cazadores, desertores, mercaderes que perdieron su caravana y buscadores de reliquias; algunos buscaban refugio y otros se aprovechaban del miedo que dejó el Eclipse; entre ellos se instalaban los cultistas del Velo, que hablaban de voces al otro lado de la niebla («pocos les creían, y menos los seguían»); cada campamento tenía un jefe, y quien lo derrotaba encontraba las provisiones que los demás habían dejado atrás y a veces algo más.
  Lo que NO existe todavía: ningún vínculo con la Vigilia de las Tres Almenas ni textos dentro del campamento. Esa es tu tarea. Los brujos y los bandidos no aparecen en ese texto: tendrás que situarlos tú sin contradecirlo. Término propio del mundo: «el Olvido».

TAREA:
1. Alinéalo con la Vigilia de las Tres Almenas: son «los que llegaron después del Primer Eclipse». Para CADA uno de los 7 tipos: un diario o cartel de 3 frases máximo (clave propuesta `structure.aptitudes.camp.<tipo>.<nombre>`) y un detalle visual que lo relacione con una atalaya de la Vigilia (estandarte roto, escudo con tres almenas, un mapa del paso…). Indica DÓNDE va dentro del plano (zona, no coordenadas).
2. Propón UN «objetivo» por tipo que convierta el combate en tarea (p. ej. el cofre del capitán se abre con una llave que lleva él mismo), sin esmeraldas y sin objetos de poder nuevos.
3. Propón 1 detalle memorable por cada bioma de la lista que NO exista aún en el campamento, o confirma que no hace falta.
4. Indica qué decoración narrativa es puramente visual y cuál necesita lógica del mod (para que Claude la implemente después).
Entrega según la plantilla §0.3; en MEDIDAS y PLANOS di «sin cambios» salvo que propongas una pieza concreta nueva; los textos van en el punto 10.
```

## Prompt B · Santuario de Hoguera (E1) — 5 pieles por bioma

```
ENCARGO B: rediseña el SANTUARIO DE HOGUERA con cinco pieles por bioma.

DATOS ACTUALES:
- Círculo de radio 4 con suelo en ruinas (adoquín, ladrillo musgoso, ladrillo cincelado en el centro), 4 columnas rotas de altura aleatoria, una vela, un cofre con
  Fragmentos de alma, frascos y a veces una Ofrenda de renacimiento, la Hoguera del mod (bloque de descanso y guardado) en el centro, hoy ya encendida al generarse (la tarea 6 pide cambiarlo), y un jefe: el «Oráculo» (un evocador).
- Es un punto de descanso: la Hoguera es una luz principal.

TAREA:
1. Propón una planta algo mayor (hasta 15×15) con: círculo exterior de ruinas, altar central, pórtico, y una pequeña CRIPTA bajo el altar con la ofrenda (la Hoguera puede
   quedar fuera). Indica si la cripta es opcional por semilla.
2. Cinco pieles: TEMPLADA, DESIERTO, NIEVE, PANTANO y MESA. Mismo plano; cambia material, vegetación, agua y estatuas.
3. Lore: santuarios de la Primera Era donde los gremios «fijaban la Esencia»; algunos fueron reutilizados por la Vigilia como capilla de las atalayas. El Oráculo es un residuo que
   ya no recuerda por qué custodia. 1 párrafo + 2 inscripciones cortas.
4. Estatuas: figuras anónimas sin rostro (coherente con el Coloso «Sin Rostro»). Describe 3 posturas.
5. Iluminación: la Hoguera es la luz; el resto se apaga en radio 6 durante la Niebla. Indica qué luces apagarían.
6. Detalle de tutorial: la Hoguera NO está encendida al generarse; el primer uso la enciende (propón cómo se narra con un cartel).
Entrega según la plantilla §0.3.
```

## Prompt C · Templo del Custodio (E2) — acentos para desierto y badlands

```
ENCARGO C: el TEMPLO DEL CUSTODIO se generará SOLO en desierto y badlands. Revisa su ambientación para ese contexto, sin cambiar su planta ni su flujo.

DATOS ACTUALES (no cambiar):
- 31×31. Superficie: foso abierto con rampa, braseros y columnas rotas; el resto está bajo tierra.
- Piso 1 Atrio (Autómata Antiguo dormido), Piso 2 Sala de pruebas (2 oleadas de guardianes), Piso 3 Cámara del Custodio con la Puerta del Custodio (sólo cede al Ancla del Velo),
  las cuatro cámaras de recompensa (cobre, hierro, oro, diamante) y el Relicario; debajo, una Cripta de la Niebla opcional (cuarto nivel).
- Paleta: arenisca, cobre, luz ritual. Iluminación actual: braseros y linternas.
TAREA (solo diseño de apoyo):
1. Propón detalles que justifiquen el desierto: dunas que cubren la rampa, arena acumulada en las salas, hundimientos, esqueletos de expedicionarios, tiendas abandonadas, odres.
2. Diferencia sutil entre DESIERTO (arenisca clara, cobre verde) y BADLANDS (arenisca roja, terracota, cobre oxidado): qué cambia, sin tocar la planta.
3. Frescos del Piso 1: 6 viñetas que narren la cadena Niebla → Ancla del Velo → Custodio → Damnorath, con el color de cada metal. Texto de cada una (≤12 palabras).
4. Antesala de las cuatro cámaras: hornacinas selladas por color; qué muestra al jugador qué llave le falta.
5. 1 sala secreta por piso (3 en total) con una página de lore y un cofre pequeño (sin esmeraldas).
6. Iluminación descendente: cálido → ámbar → azul → verde de la cripta. Indica bloques.
No cambies dimensiones, jefes ni flujo. Entrega según la plantilla §0.3 (las secciones 3 y 4 pueden resumirse a «sin cambios» donde corresponda).
```

## Prompt D · Torre en ruinas v2 (E3, corregido sobre V90) — lore de la Vigilia

Corrección (2026-12-22): la auditoría se hizo sobre una base anterior a V90. La torre **ya está rediseñada** (plano `dungeon/TowerCompoundLayout`, 21×21). Este encargo pide la **ambientación de la Vigilia** y el **estado de ruina narrativo**, no un plano nuevo.

```
ENCARGO D: alinea la TORRE EN RUINAS de Aptitudes con la Vigilia de las Tres Almenas y dale narrativa ambiental, sin cambiar su plano.

DATOS ACTUALES (ya implementados; no los rediseñes):
- Recinto de 21×21 (radio 10): patio con muralla quebrada, torre de 9×9 al oeste (cuadrada con contrafuertes o redonda, por semilla), caseta de guardia con cofre, pozo, establo, sótano, cinco pisos de 5 de alto y azotea con almenas. Entrada por el sur; la puerta de la torre mira al este.
- Sótano: celdas con barrotes, cofre ordinario y un cofre oculto bajo una baldosa de lana azul.
- Pisos: P0 sala de guardia; P1 armería; P2 dormitorio (generador zombi/esqueleto); P3 taller y estudio con galería (generador araña/esqueleto); P4 mirador con galería. Azotea: el «Centinela» (esqueleto wither de tres fases).
- Estado de daño 0–2 por semilla (intacta, gastada, muy dañada): abre huecos altos en murallas y muros sin quitar escalera, puerta ni suelo.
- Enemigos: élites con armadura visible por piso (más y mejores según el anillo de Amenaza); campeón adicional en el patio desde el anillo II.
- Materiales por anillo y bioma ya hechos. Botín: tablas `tower_floor`, `tower_upper` y `tower_top`; no se tocan.
- Lore que ya existe en el grimorio (NO lo contradigas ni lo repitas; esas dos entradas hablan de las Tres Torres Señoriales, no de esta torre):
  · «El Mariscal de las Tres Almenas»: la Vigilia nació para custodiar una frontera que pocos comprendían; su jefe era el Mariscal (solo se conserva el cargo, no el nombre); al caer el Primer Eclipse ordenó cerrar las puertas de la torre y nadie volvió a salir; su alma quedó unida al metal de su armadura y en la sala del trono queda «el eco de una orden que nadie se atrevió a retirar».
  · «Los Vasallos Sin Rostro»: armaduras con algo dentro que no pudo marcharse; los escribas los llamaban vasallos y seguían cumpliendo la orden del Mariscal; al desmontarse caen primero el yelmo, luego el escudo y después los guanteletes.
  Lo que NO existe todavía: ningún texto sobre esta torre menor (la atalaya) ni sobre su relación con las Tres Torres. Esa es tu tarea: una atalaya avanzada de la Vigilia cuyo destino sea coherente con «nadie volvió a salir» (p. ej. su guarnición quedó aislada o cumplió la orden hasta el final), sin dar un nombre al Mariscal ni explicar de más la sala del trono.

TAREA:
1. Reinterpreta cada nivel como parte de la Vigilia: patio y caseta (puesto de control), sótano (calabozo y bodega), P0 a P4 y azotea (faro de señales apagado). Para cada uno, 2 detalles narrativos (objetos, marcas, cadáveres, estandartes con tres almenas) y dónde van dentro del plano existente.
2. Textos (clave propuesta `structure.aptitudes.tower.<nombre>`, máximo 3 frases cada uno, sin spoilers del Centinela): un diario en P3 de un cadáver, un cartel en el portón, una inscripción en la azotea y una nota escondida junto al cofre oculto del sótano.
3. Cómo cambia la narrativa según el daño 0–2 (qué se ve en una torre intacta frente a una muy dañada: marcas de asalto, partes quemadas, ausencia de objetos).
4. Una señal de fuego en el P4 que se enciende sola durante el Eclipse (solo ambiental): propón cómo y con qué bloques vanilla.
5. Una cuerda exterior para descenso rápido desde la azotea: indica el lugar y si interfiere con el plano.
6. Indica qué es puramente decorativo (bloques) y qué necesitaría lógica del mod (para que Claude lo implemente después).
7. Pieles por bioma: NO obligatorias; si sugieres alguna, márcala opcional.
Entrega según la plantilla §0.3; en MEDIDAS y PLANOS di «sin cambios» salvo piezas nuevas concretas; los textos van en el punto 10.
```

## Prompt E · Narrativa ambiental y secretos (E4, corregido sobre V88 y V89) — Custodio y Tres Torres

Corrección (2026-12-22): el prompt original partía de plantas de 31×31 que ya no existen. **Las Tres Torres son hoy una fortaleza de 128×128 (V88)** y **el Templo del Custodio un templo desértico de 112×112 (V89)**. Ambas superan el límite de 31×31 del §0.2: **para este encargo ese límite NO se aplica** porque no se diseñan plantas nuevas, solo narrativa y secretos dentro de las salas existentes. Al pegarlo, avisa a ChatGPT de ello (el prompt ya lo dice).

```
ENCARGO E: diseña la NARRATIVA AMBIENTAL y las SALAS SECRETAS del TEMPLO DEL CUSTODIO (desértico) y de LAS TRES TORRES SEÑORIALES (fortaleza), SIN cambiar sus plantas, jefes, puertas ni flujo.
Excepción a §0.2: aquí el límite de 31×31 NO aplica, porque no se rediseñan las plantas; usa las salas y cotas que te doy. Una sala secreta nueva debe caber dentro del volumen existente (en un muro, un hueco entre salas o un nicho de 2×2 a 4×4).

DATOS: TEMPLO DEL CUSTODIO (desierto y badlands; huella 112×112, x y z de −48 a 63, entrada por z≈62; cotas respecto a la superficie y=0)
- Superficie: pozos de luz, obeliscos, arco roto y escalera hundida; una salida posterior CERRADA hasta vencer al Custodio.
- Nivel 1 (suelo y −10): atrio del Autómata (subjefe), barracones, catacumbas, capilla, sala de espejos, talleres, cisterna central con puentes y miradores de vidrio.
- Nivel 2 (suelo y −22): nave de sombras, forja y almacén, sala de pruebas (dos oleadas), cisterna con agua somera.
- Nivel 3 (suelo y −34): santuario del Custodio, Puerta que consume el Ancla del Velo, cuatro cámaras con puerta de cobre, hierro, oro y diamante (cada una con su llave), Relicario tras el jefe.
- Cripta opcional (suelo y −42): trampilla con Llave del Velo, tres oleadas, Osario campeón y cofre.
- Estatuas sin rostro. Enemigos: Autómata Antiguo y Custodio de las Cuatro Llaves, husks y élites opcionales; el mod genera las criaturas después.
- Lore que ya existe en el grimorio, «El Último Mandato» (NO lo contradigas ni lo repitas): el santuario no se construyó para dar recompensas a quien probara su fuerza, sino para impedir que se volviera a usar el conocimiento más peligroso de la Primera Era; se aseguraron los mecanismos de acceso; un Autómata recibió la orden de guardar los corredores; el Custodio se quedó junto a las cámaras interiores con las cuatro llaves; ninguna máquina debía interpretar las intenciones de los visitantes, solo obedecer; los últimos guardianes humanos desaparecieron, pero sus órdenes siguieron cumpliéndose.

DATOS: LAS TRES TORRES SEÑORIALES (superficie; huella 128×128, x y z de −64 a 63, entrada sur por z=62)
- Barbacana (entrada), muralla exterior rota con tres brechas y adarve, patio con caminos y puentes de madera.
- Monasterio (nave arruinada y altar), estudio (biblioteca), dormitorios (literas), ala de alquimia (soporte de pociones, mesa de encantamiento).
- Vigilancia oeste y vigilancia este: torres de tres plantas con un Guardián Desmontado en la superior; se pueden abrir en cualquier orden.
- Torre del Mariscal: entrada sur sellada hasta vencer a los dos Guardianes; cuatro pisos y la sala del Coloso Sin Rostro (jefe final); tras él, una cámara del tesoro.
- Lore que ya existe en el grimorio, «El Mariscal de las Tres Almenas» y «Los Vasallos Sin Rostro» (NO los contradigas ni repitas): la Vigilia custodiaba una frontera que pocos comprendían; su jefe era el Mariscal (solo se conserva el cargo, no el nombre); al caer el Primer Eclipse ordenó cerrar las puertas de la torre y nadie volvió a salir; su alma quedó unida al metal de su armadura y en la sala del trono queda «el eco de una orden que nadie se atrevió a retirar»; los vasallos son armaduras con algo dentro que no pudo marcharse y siguen cumpliendo su orden; al desmontarse caen primero el yelmo, luego el escudo y después los guanteletes.

TAREA:
1. Para CADA estructura, narrativa ambiental por zona (usa los nombres de arriba): 2 detalles visuales por zona (objetos, marcas, estatuas, restos) que cuenten algo sin texto. Cada detalle debe decir en qué sala va y con qué bloques vanilla.
2. Para CADA estructura, 6 textos cortos (diarios, carteles, inscripciones; máximo 3 frases cada uno; sin spoilers de jefes), cada uno con clave propuesta `structure.aptitudes.<temple|three_towers>.<nombre>`, la sala donde va y el SOPORTE (cartel, libro en atril, inscripción en un bloque, mapa en un marco). Los textos de las Tres Torres y los del Templo deben ser coherentes con el lore ya existente y entre sí: el Mariscal sigue sin nombre y no se habla de linajes ni pactos.
3. 3 salas secretas por estructura, con su ACCESO (patrón de bloques, palanca oculta, muro falso, trampilla bajo una alfombra), su volumen (máximo 4×4×3), dónde cabe y su recompensa NARRATIVA (una página de lore o un cofre pequeño; sin esmeraldas, sin objetos de poder, sin armas de evolución).
4. Luces: los colores propios que sugieras para cada zona (por ejemplo, vigilancia oeste cálida, este fría, Mariscal púrpura/rojiza) y una luz-faro que se enciende al vencer a cada Guardián. Indica bloques.
5. 4 enemigos por estructura con un detalle narrativo (p. ej. armaduras que giran la cabeza al pasar). Solo ids existentes de la lista del §0.2.
6. Para cada elemento indica si es PURAMENTE DECORATIVO (bloques, marcos, carteles) o NECESITA LÓGICA NUEVA del mod (p. ej. una palanca oculta que abre un muro, una luz que se enciende al vencer a un jefe), para que Claude lo implemente después.
Entrega según la plantilla §0.3; en MEDIDAS y PLANOS di «sin cambios» salvo las salas secretas nuevas (su volumen y su sitio); los textos van en el punto 10 y los secretos en el 12.
```

## Prompts F · Estructuras nuevas del Overworld (E5–E8)

Cada uno sigue la plantilla §0.3 completa. Pega el **bloque común F** antes de cada prompt F1–F7.

**Bloque común F**
```
ENCARGO F: diseña desde cero una ESTRUCTURA NUEVA para el Overworld. Debe encajar con la familia de estructuras del mod: una pregunta de juego propia, silueta reconocible a 60 bloques,
entrada que cuenta algo, recorrido con ritmo y un detalle memorable. Alineada con la Vigilia o con la Niebla, sin linajes ni pactos. Máximo 31×31. Define su frecuencia relativa, su bioma
y 2–3 variantes de piel como máximo si aplica.
```

**F1 · Mina del Eco (E5)** — subterránea (cuevas, profundidad media), común.
```
Mina abandonada con vagonetas y raíles. Pregunta de juego: «¿Cabe uno más?» (exploración y luz). Un Eco (muerto errante) persigue los ruidos. Usa errante_velado, silverfish y cave_spider.
Piensa en 3 ramales, una sala de cabrestante, un derrumbe con atajo y un tesoro del capataz. Iluminación cuidadosa: ramales casi a oscuras con luz de decisión. Sin esmeraldas.
```
**F2 · Aldea del Velo (E6)** — superficie, evento de Niebla, rara.
```
Una aldea abandonada que SOLO aparece mientras dura la Niebla de almas (24 000 ticks) y se disuelve al terminar. Describe 6–9 edificios (casa, taller, capilla, pozo, granero, cementerio), el centro del pueblo y una
escena narrativa (un banquete congelado). Enemigos: errante_velado y osario_quebrado. Propón cómo se «materializa» (por fases, con partículas) sin crear entidades al generar. Recompensa: material de la Niebla ya existente.
```
**F3 · Observatorio del Ocaso (E7)** — colinas/montañas, rara.
```
Torre con cúpula e instrumento que «predice» el Eclipse. Puzle de alineación (sin palancas aleatorias; observación del entorno). Conecta con el Astrolabio del Ocaso (un objeto existente que invoca el Eclipse). Salas: sótano, taller, biblioteca, cúpula. Iluminación: techo abierto con luz natural y de estrellas (cristal tintado).
```
**F4 · Biblioteca hundida (E7)** — océano/pantano, rara.
```
Edificio parcialmente sumergido con libros de lore y criaturas de agua (drowned). Salas secas e inundadas, burbujas, entradas de aire, una esclusa. Iluminación submarina (linternas marinas, coral). Un archivo de textos de la Primera Era (6 páginas cortas).
```
**F5 · Cámara de espejos (E8)** — subterránea, muy rara.
```
Puzle de luz y sombras. La dificultad escala con el anillo de Amenaza (describe qué cambia en 3 niveles: anillos 0–1, II–III, IV–V). Solo bloques vanilla (vidrio, cristal, glowstone, linternas, observadores como sensores). Sin redstone obligatoria que rompa en multijugador; indica el mecanismo con bloques sencillos.
```
**F6 · Puente del Mariscal (E8)** — barrancos y ríos grandes, media.
```
Puente fortificado con peaje de enemigos; atajo hacia las Tres Torres. Torres de vigilancia en ambos extremos, un portón central y un «cobrador» (vindicator o wither_skeleton). Narrativa de la Vigilia. Enemigos por tramo y botín de viaje.
```
**F7 · Santuario del Viento (E8)** — cimas, rara.
```
Arena abierta en una cima con corrientes de aire, caída libre y plataformas. Pregunta: «¿Hasta dónde llego?». Hazlo seguro (agua o nieve en polvo al fondo, no caída letal inevitable). Enemigos: bat, vex. Lore: un faro que guiaba a los vigías de la Vigilia. Iluminación natural de altura.
```

---

## §2 · Qué debe devolver ChatGPT y qué hace Claude con ello

| Paso | Quién | Resultado |
|---|---|---|
| 1 | ChatGPT | Entrega con los 14 puntos de §0.3 |
| 2 | Claude | Revisión con `PLAN_ESTRUCTURAS.md` §5; devuelve lista de correcciones |
| 3 | Autor | Aprueba o corrige |
| 4 | Claude/Codex | Implementación como tarea nueva en rama propia, con layout puro y pruebas |

Los prompts **no** autorizan cambiar ids de registro existentes ni valores de balance por defecto.
