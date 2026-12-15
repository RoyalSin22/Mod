# Campamentos de Aptitudes — auditoría y pulido V93

La rama `codex/campamento-detallado` contiene las prioridades 1 a 10 y la terraza de dos bancales.
Este documento registra la auditoría, el diseño y las pruebas de ambientación del prototipo.

La [auditoría histórica de 4dc16d1](https://github.com/RoyalSin22/Mod/blob/4dc16d1/docs/AUDITORIA_ESTRUCTURAS.md#L101)
describe un campamento de 11×11, tres tipos y propuestas de llave, diario y perro vigía. La
referencia del diseño vigente es [V90](../V90_REDISENO_TORRE_CAMPAMENTOS.md), con el
[prototipo V93](../V93_PLAN_CAMPAMENTOS_DETALLADOS.md) y el código de la rama para las decisiones
posteriores.

## Estado de partida antes de la prioridad 8

| Área | Estado comprobado | Trabajo pendiente |
|---|---|---|
| Exterior, silueta y proporciones | Radio 14 y cuatro plantas dentro de 29×29. El círculo tiene plaza, el fortín tiene vigía, el camino tiene carros y la terraza tiene patio y mirador. Tres pasos por planta. | Revisar variantes en biomas naturales y desde la aproximación, además de las cámaras ya capturadas dentro del campamento. |
| Distribución, habitaciones y función | Cada tipo tiene un puesto de 6×5 con equipo, suministros o mobiliario. Las formas determinan las tiendas y los desniveles. Solo el fortín tiene una vigía elevada y la terraza ubica al capitán en su mirador. | Dar un uso secundario reconocible a las tiendas y ubicar una zona de mando donde tenga sentido. |
| Materiales, decoración y bioma | Nueve perfiles de madera, firme, lona y apoyo. Las siete escenas comparten una huella y se distinguen por objetos, alturas y materiales. | Contrastar las paletas al generar en biomas reales. Las nueve muestras del exportador sirven para comparar bloques. |
| Iluminación y sonido | Faroles en accesos, giros y puestos. El santuario cultista tiene faroles de almas. La alarma usa una campana y el fuego conserva su sonido vanilla. | Revisar de noche las temáticas restantes. La medida de luz 13 corresponde al frente del mirador en la prueba focalizada. |
| Narrativa ambiental | La lona dañada y la carga dispersa indican un asalto. Los demás puestos muestran su oficio. El barracón y la armería de desertores sugieren procedencia militar. | Faltan pistas que expliquen qué pasó en cada lugar. El vínculo directo de los desertores con la Vigilia es una propuesta narrativa, por encima de la ambientación visual actual. |
| Enemigos y capitán | Capitán `CAMP_CHAMPION` más 4, 6 u 8 enemigos según el anillo. El puesto tiene centinelas, guardias, durmientes y un patrullero con IA normal. El GameTest comprobó el inicio y relevo de la alarma, la separación de sitios y el modo creativo. | Probar supervivencia y recarga en mundos reales. Faltan una rutina patrullada y horarios propios si se decide incorporarlos. |
| Secretos, botín y progresión | Un cofre visible y otro enterrado. Ambos usan la tabla de su temática. El oculto está siempre en `(8,-1,5)` y lo cubre lana amarilla en `(8,0,5)`. El contrato progresa con la baja del capitán de su tipo. | Dar al escondite una pista y una ubicación relacionadas con el puesto. La probabilidad de la Plantilla de ascensión merece revisión de balance aparte. |
| Procedimiento y rejugabilidad | La semilla combina cuatro plantas y siete tipos. También varía el desgaste de senderos y algunos remiendos. La escena y el escondite de cada combinación son fijos. | Considerar cambios pequeños de inventario visual y desgaste después del escondite. Cada variante debe respetar rutas y soportes. |
| Terreno, rendimiento e integración | `CampFeature` comprueba desnivel, altura y fluidos y registra el sitio en el índice. La frecuencia de 1/200 es la tirada del filtro. El terreno todavía puede descartar la colocación. | Medir aparición natural en varias semillas y repetir la comparación de coste con la nueva terraza. La prueba anterior aisló la colocación con chunks cargados y usó la terraza antigua. |
| Compatibilidad y multijugador | Se conservan la Feature `camp`, los siete objetivos, el campeón y las etiquetas antiguas de los grupos. La alarma y el progreso de contratos se gestionan en servidor. | Validar carga y descarga de un campamento real, dos jugadores y contratos del tipo correcto e incorrecto. La prueba de alarma y las vistas del laboratorio son comprobaciones distintas. |

La implementación se puede consultar en el [plano](../../src/main/java/dev/aptitudes/dungeon/CampLayout.java),
[escenas](../../src/main/java/dev/aptitudes/dungeon/CampScene.java),
[colocación](../../src/main/java/dev/aptitudes/world/CampFeature.java),
[alarma](../../src/main/java/dev/aptitudes/world/CampEncounters.java),
[contratos](../../src/main/java/dev/aptitudes/contract/ContractManager.java#L165),
[frecuencia](../../src/main/resources/data/aptitudes/worldgen/placed_feature/camp.json) y
[pruebas](../../src/test/java/dev/aptitudes/dungeon/CampLayoutTest.java).

### Hallazgos que cambian el siguiente paso

- **P3, pista repetida.** Los siete tipos señalan el mismo lugar con lana amarilla. La escena
  temática no interviene en el descubrimiento. El caso más evidente está en la terraza,
  donde la lana se ve como una marca independiente en el exterior.
- **Balance por evaluar.** Cazadores, brujos y bandidos tienen un grupo que tira 0 o 1 veces y
  cuya única entrada es la Plantilla de ascensión. Eso equivale al 50 % por cofre con la tabla
  estándar. El peso relativo de 2 o 4 carece de efecto dentro de un grupo con una sola entrada.
  Dos cofres se acercan a un 75 % de probabilidad de al menos una plantilla bajo el modelo de
  tiradas independientes. Mercaderes, desertores, cultistas y buscadores carecen de ese grupo.
  [Cazadores](../../src/main/resources/data/aptitudes/loot_table/chests/camp_hunter.json) ·
  [Brujos](../../src/main/resources/data/aptitudes/loot_table/chests/camp_warlock.json) ·
  [Bandidos](../../src/main/resources/data/aptitudes/loot_table/chests/camp_bandit.json).
- **P4, límite de la muestra.** Los `.schem` exportan la geometría para revisar en WorldEdit.
  Su lista de entidades de bloque está vacía. Abrir un cofre pegado desde el esquema no sirve
  para contrastar el botín de generación real. [Exportador](../../tools/camp/java/dev/aptitudes/tools/CampExport.java#L195).

## Prioridad 8 — escondites que pertenecen al puesto

El objetivo es que un jugador nuevo pueda seguir una pista del puesto y descubrir un
alijo sin golpear bloques al azar. Se conserva un único cofre escondido por campamento y la
misma tabla de botín. El descubrimiento es opcional y usa el paso libre de la escena.

| Alternativa | Calidad visual y exploración | Coherencia narrativa | Coste y compatibilidad |
|---|---|---|---|
| A. Cambiar el material de la cubierta en el sitio actual | El color deja de repetirse. El lugar se aprende en la primera visita a cualquier tipo. | Baja. La pista sigue separada del puesto. | Bajo. Ocupa los mismos dos bloques y afecta solo a campamentos nuevos. |
| B. Integrar el mismo alijo en cada puesto | Cada temática tiene un detalle que reconocer. Las cuatro formas colocan el puesto en lados distintos. | Alta. El escondite parece parte del trabajo o de las pertenencias del grupo. | Bajo. Se trasladan el cofre y su cubierta. La prueba de las 28 combinaciones cubre colisiones y accesos. |
| C. Añadir documentos, objetivos y alijos por etapas | Permite búsquedas más largas y revisitas. | Alta si el relato y los textos se aprueban primero. | Mayor. Depende de textos, persistencia, contratos y revisión de recompensas. |

**Recomendación B.** Resuelve el fallo visible de la marca amarilla e introduce narrativa
con una intervención de escala pequeña. La implementación debe reponer el suelo donde
estaba el alijo antiguo, reutilizar el cofre existente y añadir una sola cubierta retirable.
Las decisiones de balance y los documentos interactivos corresponden a otras fases.

### Posiciones y pistas

Los valores `u,v` son relativos a la esquina noroeste del puesto. En Círculo, Fortín y
Terraza se suman a `(-9,5)`. En Camino se suman a `(4,6)`. El puesto permanece en la planta
baja. El bloque de pista está en la cota 0 y el cofre en la -1. El acceso principal del
puesto se conserva en `(2,4)`.

| Tema | Candidato `u,v` | Coordenada central de la pista en Camino / otras formas | Cubierta y pista visual |
|---|---|---|---|
| Cazadores | 4,0 | (8,6) / (-5,5) | Fardo apartado en el remate del secadero, distinguible de los fardos que sostienen las dianas. |
| Brujos | 5,3 | (9,9) / (-4,8) | Tabla atravesada junto al lado de salida del taller. Las bandejas y la mesa de pociones identifican una reserva de ingredientes. |
| Bandidos | 5,3 | (9,9) / (-4,8) | Piedra reparada en el extremo del parapeto, junto al banco del vigilante y los barriles. |
| Mercaderes asaltados | 4,3 | (8,9) / (-5,8) | Fardo dispuesto junto al final del rastro de mercancía, tapando la reserva que quedó tras el asalto. |
| Desertores | 3,3 | (7,9) / (-6,8) | Tabla a contraveta entre el banco y los petates, como un escondite de raciones. |
| Cultistas del Velo | 2,2 | (6,8) / (-7,7) | Pizarra tallada entre el altar y el par de velas. La geometría del suelo señala la pieza. |
| Buscadores de reliquias | 4,4 | (8,10) / (-5,9) | Bloque compacto de tierra removida junto al banco de mapas, separado del borde abierto de la excavación. |

```text
Norte del puesto
u  0 1 2 3 4 5
v0 . . . . C .
v1 . . . . . .
v2 . . V . . .
v3 . . . D M X
v4 . . E . R .
Sur del puesto

E = entrada que se reserva en las siete escenas
C = cazadores · V = cultistas · D = desertores · M = mercaderes
X = brujos o bandidos, con distinta cubierta · R = buscadores
Cada tipo coloca un solo candidato. El plano superpone las siete ubicaciones.
```

**Implementación.** `CampScene` define un candidato por tema y `CampLayout` sitúa el cofre
existente y su cubierta a partir del puesto. `CampMaterials` comparte el bloque y la
orientación de la cubierta entre el juego y el exportador. El suelo en la coordenada anterior
vuelve a seguir las reglas normales del plano. Los cofres existentes conservan sus datos.

`CampLayoutTest` comprueba las 28 combinaciones con las semillas 0, 75 y 293. Verifica
en cada caso un solo escondite, su cubierta y un recorrido hasta una casilla vecina.

### Validación

1. Unificar la coordenada del alijo, su cubierta y sus marcadores en el plano puro. Dejar de
   repetir coordenadas absolutas para el cofre y la pista en la traducción a bloques.
2. Mantener los dos cofres y sus tablas por temática. Usar una cubierta estable, retirable en
   un paso. Evitar arena, grava suelta y geometría que cubra la tapa con un segundo bloque.
3. Probar cada combinación con varias semillas. Verificar ruta hasta una casilla vecina,
   pista legible, espacio para retirar la cubierta y tapa libre después de retirarla. Comprobar
   también que el puesto, el capitán, la alarma y los pasos conservan sus posiciones útiles.
4. Probar generación con la Feature de Minecraft y revisar las siete pistas a altura de jugador,
   de día y de noche. Comparar el botín a través de los cofres generados. Los esquemas se usan
   para revisar geometría, y el cofre del mundo de prueba para validar la interacción.

El cliente de Minecraft comprobó los siete tipos. La cubierta bloqueó la apertura, retirar
el bloque permitió abrir el inventario y cada cofre generó botín de la tabla correspondiente.
La luz de bloque junto a las pistas fue de 8 a 13. El laboratorio guardó 14 capturas en
`build/camp-qa/stashes/screenshots/`. Se regeneraron los 28 esquemas.

## Prioridad 9 — escenas secundarias

Cada detalle tiene un uso reconocible y cabe dentro del puesto de 6×5. El mobiliario sale de
`CampScene` y se traduce a estados vanilla tanto en Minecraft como al exportar.

| Tema | Escena secundaria |
|---|---|
| Cazadores | Una mesa de preparación y leña junto al ahumadero. |
| Brujos | Una estantería tallada orientada al interior y una seta en maceta sobre el barril de ingredientes. |
| Bandidos | Mesa de reparto y cajón abierto entre la jaula y las pilas de suministros. |
| Mercaderes asaltados | Fogata apagada junto a la carga, con un rastro de grava y una bandeja abandonada cerca de la salida. |
| Desertores | Mesa de mapas junto a los petates y un barril de campaña al pie de las camas. |
| Cultistas del Velo | Dos vasijas delimitan el acceso al altar, sobre una franja de pizarra. |
| Buscadores de reliquias | Un fragmento de hueso se muestra en una base de piedra junto al banco de clasificación. |

El plano conserva la entrada del puesto y la posición de los dos cofres. La frecuencia,
las tablas de botín y los encuentros siguen siendo los de V93.

## Prioridad 10 — generación natural y persistencia

La comprobación en terreno nuevo reveló un problema de orden. Al poblar el terreno,
Minecraft puede guardar los datos de una entidad nada más añadirla al chunk. Si las etiquetas
se asignan después, el contrato pierde el tipo del capitán y la alarma pierde a los centinelas.
[CampFeature.generate](../../src/main/java/dev/aptitudes/world/CampFeature.java#L160)
prepara ahora el tipo, el sitio, el oficio y el equipo dentro de las llamadas de
[StructureBuilder](../../src/main/java/dev/aptitudes/world/StructureBuilder.java#L117).
El capitán conserva además la marca de la arena. El cambio afecta a nuevas generaciones.
Se admiten los sitios antiguos con dos coordenadas. No se inventan etiquetas ausentes
en criaturas de mundos previos.

```mermaid
flowchart LR
    A[Camino al campamento] --> B{Acceso}
    B --> C[Centinelas del sur]
    B --> D[Pasos laterales]
    C --> E{Contacto visual}
    D --> F[Puesto y pista del alijo]
    D --> E
    E -->|Sí| G[Alarma del mismo sitio]
    G --> H[Se despiertan los refuerzos]
    H --> I[Capitán]
    I --> J[Contrato del tipo correspondiente]
    F --> K[Retirar la cubierta y abrir el cofre]
```

En la sabana de la semilla 75, la altura de terreno consultada por el generador no
reflejaba una acacia. El despeje eliminaba la base del árbol en el margen noroeste
y dejaba el tronco suspendido a cinco bloques de altura. Ahora el generador revisa
los troncos antes de escribir, conserva la columna completa en márgenes libres y
rechaza los sitios con un árbol en una zona necesaria para la estructura. El filtro
puede reducir las colocaciones efectivas donde ya haya vegetación. Se conserva la
tirada de frecuencia. La comparación se hace con mundos nuevos en el mismo origen.

### Muestras del generador de Minecraft 1.21.1

| Semilla | Bioma | Origen X, Y, Z | Planta y tema |
|---:|---|---|---|
| 75 | Llanura | 8434, 71, 11907 | Terraza de bandidos |
| 75 | Desierto | 4376, 69, −11213 | Terraza de brujos |
| 75 | Sabana | 8592, 67, −12041 | Círculo de brujos |
| 293 | Llanura | 11237, 73, 5995 | Camino de cazadores |
| 293 | Desierto | 9773, 72, 11700 | Terraza de bandidos |
| 293 | Sabana | −2211, 72, −9359 | Círculo de cazadores |

El [laboratorio](../../tools/testing/camp/client/dev/aptitudes/world/CampNaturalQa.java#L75)
preselecciona candidatos por semilla y relieve. Minecraft realiza la generación normal.
Se comprueban el índice, el material del poste, la cubierta, los dos cofres con su tabla
y los nueve ocupantes. Se mantiene cargada la zona durante la inspección y se libera
antes de comprobar la descarga. Los datos no estiman frecuencia ni TPS.

En cada llanura, un cliente en supervivencia y una segunda conexión de prueba en memoria
activaron la alarma. Al abandonar el sitio desaparecieron del servidor los nueve UUID
y se descargó el chunk de origen. Al volver coincidieron los nueve UUID y el grupo seguía
alertado. La baja del capitán completó el contrato de su tipo para los dos integrantes
del grupo. El contrato alternativo de cada uno siguió a cero.
[Prueba de grupo](../../tools/testing/camp/client/dev/aptitudes/world/CampNaturalQa.java#L230).

### Archivos de revisión

- `gradlew.bat exportCampSchems` escribe 28 esquemas de 29×12×29 en `build/camps/`.
  Las nueve muestras de materiales se guardan aparte. En `planos/` hay un Markdown por
  combinación con las doce capas, las cuatro fachadas, un corte por el capitán, la leyenda
  y las coordenadas de encuentro y botín. Las capas representan la paleta del esquema.
- `build/camp-qa/natural-<semilla>/` contiene el CSV de sitios y las capturas de acceso
  e interior a altura de jugador. En la planta circular la cámara entra desde el este
  para que la tienda del sur deje ver la plaza.
- Las condiciones y los comandos para repetir las pruebas están en
  [TESTING](../TESTING.md#v93--alarma-y-recorridos-de-campamentos).

### Límites y decisiones de diseño

La frecuencia sigue en una tirada por cada 200 chunks. Se mantienen la dificultad por anillo,
el campeón y la misma tabla para los dos cofres de cada puesto. La [revisión de balance](../BALANCE.md#revisión-de-campamentos-v93)
identifica el riesgo de encontrar con más facilidad la Plantilla de ascensión en el alijo.
Conviene medir cuántos jugadores lo descubren antes de cambiar los premios.

La muestra natural cubre tres biomas y tres plantas. El fortín se verificó en terreno preparado.
Quedan fuera de estas mediciones un servidor con dos clientes humanos, una actualización de
un mundo antiguo, el reinicio completo del servidor, la lluvia y la Niebla. Para una prueba
manual, repetir la visita tras parar y abrir el mundo, comprobar que los cofres saqueados
siguen vacíos, que el capitán derrotado no vuelve y que los contratos mantienen su progreso.
Hacerlo también en una copia de un mundo anterior y contrastar el acceso de los dos jugadores
al mismo tiempo con lluvia y durante la Niebla.

### Narrativa propuesta para otra versión

| Puesto | Texto de muestra | Qué aporta y qué falta comprobar |
|---|---|---|
| Mercaderes | «Las cajas ligeras salieron primero». | Refuerza el rastro de huida sin identificar a los atacantes. Funciona junto al carro roto. |
| Desertores | «El relevo llegó tarde. Tres petates quedaron junto a la fragua». | Sugiere una retirada. Hay que contrastar la cronología de la Vigilia y el número de petates antes de incluirlo. |
| Buscadores | «El hueso sigue bajo la viga. Guardé el último calco junto a la mesa». | Da un motivo para mirar la mesa de clasificación, aunque puede crear la expectativa de encontrar un objeto nuevo. |

El primer texto se entiende con los elementos que ya hay en el puesto. Los tres quedan como
borradores. Documentos interactivos, horarios y prisioneros requieren una decisión aparte.
