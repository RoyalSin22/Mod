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

## Prompt A · Campamento (E1) — 5 pieles por bioma

```
ENCARGO A: rediseña el CAMPAMENTO de Aptitudes con cinco pieles por bioma.

DATOS ACTUALES:
- Planta de 11×11 (radio 5 en círculo), suelo de tierra apisonada y camino. Dos tiendas en A de 5 de largo (lana por colores), una hoguera de campamento central,
  2 cofres y 1 barril o fardos, 1 campeón (pillager / bruja / vindicador) + 1–2 criaturas de guardia.
- Tres variantes actuales de OCUPANTES: cazadores (lana verde y marrón, fardos de heno, diana), brujos (lana negra y morada, hoguera de almas, obsidiana llorosa,
  soporte de pociones) y bandidos (lana roja y gris, barriles).
- Frecuencia: la más común del mod.

PIELES DE BIOMA (mismo plano, otra piel): TEMPLADA (llanura/bosque), DESIERTO, NIEVE, PANTANO y MESA (badlands).
TAREA:
1. Mantén 11×11 y la distribución de las tres ocupaciones; mezcla y combina: 3 ocupaciones × 5 pieles = 15 combinaciones, pero define solo cómo cambian materiales, vegetación y accesorios.
2. Alinéalo con la Vigilia: son «los que llegaron después del Primer Eclipse» y no volvieron. Cada campamento tiene un diario de 3 frases y un detalle que lo relacione con una atalaya de la Vigilia (estandarte roto, escudo con tres almenas…).
3. Propón 2 detalles memorables por piel (p. ej. nieve: tienda cubierta, antorchas de hielo; desierto: toldos de arena, odres; pantano: pasarela de madera; mesa: terracota y cactus).
4. Propón UN «objetivo» que convierta el combate en tarea (p. ej. el cofre cerrado con una llave que lleva el campeón), sin esmeraldas.
5. Iluminación: una hoguera como luz principal y una luz secundaria; que de noche se vea de lejos.
Entrega según la plantilla §0.3, con la tabla de pieles en el punto 6 y los textos en el punto 10.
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

## Prompt D · Torre en ruinas v2 (E3) — lore de la Vigilia

```
ENCARGO D: rediseña la TORRE EN RUINAS y alinéala con la Vigilia de las Tres Almenas.

DATOS ACTUALES:
- Torre octogonal de 7×7, 4 pisos de 5 de alto, escalera de mano en una esquina. Cofre por piso (botín creciente), 2 generadores de monstruos (zombi/esqueleto y araña/esqueleto),
  telarañas, azotea entre almenas con el mejor cofre y un jefe, el «Centinela» (esqueleto wither, 3 fases). Frecuencia media-baja.
- Botín actual: armas y objetos de rol directamente; hay que repensarlo para no competir con los de las Tres Torres y el Custodio.
TAREA:
1. Rediseña los 4 pisos como puestos de la Vigilia: P1 recibidor y almacén; P2 barracones; P3 biblioteca con diario; P4 observatorio y señal de fuego. Azotea: faro apagado y Centinela.
2. Estado de ruina en 3 niveles por semilla (intacta, dañada, colapsada): cómo cambia el recorrido (muro caído = atajo, escalera rota = otro camino).
3. Dos accesos: puerta principal y una brecha lateral escalable.
4. Narrativa: un cadáver con diario en el P3, estandartes con tres almenas, una palanca de señal de fuego que se enciende sola durante el Eclipse (solo ambiental).
5. Enemigos por piso (ids permitidos) y el número para 1 jugador y para 2–4.
6. Botín temático: P1 provisiones, P2 armas/armaduras de combate básico, P3 libros, P4 mapa/brújula, azotea: lo mejor (sin esmeraldas y sin armas de evolución).
7. Una cuerda exterior para descenso rápido desde la azotea.
8. Pieles por bioma: NO obligatorias para la torre; si sugieres alguna, márcala opcional.
Entrega según la plantilla §0.3.
```

## Prompt E · Narrativa ambiental y secretos (E4) — Custodio y Tres Torres

```
ENCARGO E: diseña la narrativa ambiental y las salas secretas del TEMPLO DEL CUSTODIO y de LAS TRES TORRES SEÑORIALES, sin cambiar sus plantas, jefes ni flujo.

DATOS:
- Tres Torres: triángulo de tres torres de 31×31 total; dos torres vasallas (11×11, 3 plantas de combate + sala del Guardián Desmontado) y la Torre del Señor (13×13, 4 plantas + sala del Coloso Sin Rostro);
  puerta del Señor sellada hasta vencer a los dos Guardianes; patio central; empuñaduras gigantes (guarda y pomo de espada) rematan cada torre.
- Custodio: ver Prompt C.
TAREA:
1. Torres: patio con estatuas de espadachines y una fuente seca con una pista del orden; P1 armería, P2 sala de entrenamiento con maniquíes, P3 comedor congelado en el tiempo; sala del Guardián con la armadura vacía en pedestal; Torre del Señor con retratos de «mariscales anteriores» (cargos, no linajes) y trono vacío.
2. Cada torre tiene un color de luz propio (oeste cálido, este frío, Señor púrpura/rojizo) y una antorcha-faro que se enciende al vencer a su Guardián. Indica bloques.
3. 3 salas secretas (Custodio) y 3 (Torres) con su acceso (patrón, palanca oculta, muro falso) y su recompensa narrativa (página de lore o cofre pequeño; sin esmeraldas).
4. 12 textos cortos (diarios, carteles, inscripciones), repartidos, con claves.
5. 4 enemigos por estructura con un detalle narrativo (p. ej. armaduras que giran la cabeza). Solo ids existentes.
Entrega según la plantilla §0.3.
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
