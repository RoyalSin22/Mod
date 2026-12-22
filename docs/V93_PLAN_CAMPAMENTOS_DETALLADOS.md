# V93 — Plan de pulido de campamentos (propuesta para el autor)

Prioridades 1 a 10 aplicadas al prototipo de `codex/campamento-detallado`. Las capturas y las
mediciones se obtuvieron en un mundo de prueba de Minecraft 1.21.1.
La [prioridad 8, escondites temáticos](estructuras/11_CAMPAMENTOS.md#prioridad-8--escondites-que-pertenecen-al-puesto)
integra el cofre oculto en la escena de cada tipo de campamento. La
[prioridad 9](estructuras/11_CAMPAMENTOS.md#prioridad-9--escenas-secundarias) completa
los puestos con detalles sobre el oficio y la historia de su grupo.

## Objetivo y límites

Conservar `camp`, `CAMP_CHAMPION`, las siete temáticas, los contratos, las tablas de botín,
la frecuencia de 1/200 chunks, el radio 14 y los recuentos de enemigos por anillo. Cambiar
la forma y la lectura visual del lugar. `CampLayout` es la fuente de generación; los archivos
`.schem` son exportaciones para revisar en WorldEdit y no sustituyen ese plano.

## Lista priorizada

1. **Silueta abierta.** Eliminar el cerco continuo de vallas. Usar solo tramos cortos de
   barricada, postes rotos y un muro de contención donde haya una causa física. La entrada
   y al menos dos rutas laterales deben verse sin mapa.
2. **Cuatro formas reconocibles.** Círculo: tiendas y fuego común. Fortín: vigía y defensa
   fragmentada. Camino: dos carros con carga y sendero central. Terraza: plataforma elevada,
   rampa y restos de contención. Ninguna forma debe parecer la misma planta con distinto color.
3. **Escenas por temática.** Cazadores: ahumadero, blanco y secadero. Brujos: pociones,
   caldero y velas. Bandidos: botín robado, jaula y parapetos. Mercaderes asaltados: carros
   dañados, toldo y mercancía dispersa. Desertores: camas de campaña, armería y zanja.
   Cultistas del Velo: altar, estandartes y velas. Buscadores de reliquias: excavación,
   andamios y mesa de mapas. Mantener solo botín vanilla y los objetos ya existentes.
4. **Materiales y escala.** Suelos de tienda de madera, postes de tronco local, cubierta de
   lana por tipo, caminos de grava y piedra local. Reservar el color fuerte para toldos y
   señales. Usar losas, escaleras y trampillas cuando el detalle sea visible a altura de
   jugador y el bloque tenga soporte físico.
5. **Luz y mobiliario.** Dos o tres puntos de luz con postes, bancos junto al centro,
   contenedores y utilería en grupos pequeños. Revisar de noche que se distingan capitán,
   rutas y cofre sin llenar el suelo de antorchas.
6. **Jugabilidad.** Proteger dos bloques libres en cada posición de enemigo, la rampa y la
   escalera de la vigía. Mantener accesibles el cofre visible y la baldosa del oculto; evitar
   que carros, tiendas y adornos tapen la alarma o las líneas de visión.
7. **Vistas y coste.** Exportar las 28 combinaciones como `.schem`, generar una hoja de cuatro
   formas y capturas a altura de jugador de día y de noche. Medir el coste de colocación y
   revisar que el terreno y los fluidos sigan rechazándose correctamente.

## Orden de trabajo y aceptación

Primero aprobar la silueta de las cuatro formas en una vista general. Luego aprobar una
escena de cada temática, revisar iluminación y recorrer todas las variantes en un mundo
creativo nuevo. Las pruebas puras deben verificar determinismo, radio, rutas, cofres y
espacio de los encuentros. Ejecutar `gradlew build` y `check_lang.py` al terminar; declarar
por separado lo probado en Minecraft. No hacer commit, push ni merge sin autorización.

## Prototipo actual

En esta rama ya se sustituyó el borde de vallas por tramos abiertos, se añadieron suelo de
tienda, senderos, postes con luz, bancos y dos escenas temáticas adicionales por tipo. Los
carros dejaron de ser masas de barriles y ahora tienen plataforma, ruedas y carga; el toldo
de mercader aparece en la variante correspondiente. Se corrigieron dos posiciones de
encuentro para conservar altura libre y suelo en las variantes de círculo y terraza. Las
28 combinaciones pasaron las pruebas puras; `gradlew build` y `check_lang.py` pasaron.
`exportCampSchems` generó 28 archivos de 29×12×29 en `build/camps/`. Las revisiones en Minecraft y los resultados
finales se detallan al final del documento.

## Prioridad 1 — silueta abierta

Los cuatro planos tienen una entrada sur y dos salidas laterales con tres bloques de paso,
camino de grava hasta el borde y jambas de tronco que señalan el hueco. El círculo y el
camino no tienen defensa perimetral; el fortín conserva tramos cortos junto a la vigía y la
terraza, dos restos de contención en el lado elevado. No se añadió un anillo de vallas.

`CampLayoutTest` comprueba en las 28 combinaciones la ruta a pie desde la entrada a cada
salida, el espacio libre de cabeza y las jambas. `exportCampSchems` genera también
`build/camps/camp_open_perimeter.png`, una vista cenital de las cuatro formas. Es un plano
para revisar accesos, no una captura de Minecraft. Los `.schem` del mismo directorio son
exportaciones del plano Java y deben revisarse a altura de jugador antes de dar por aprobado
el aspecto final.

Las ideas de plaza radial, terreno trabajado y puestos funcionales del autor alimentan las
prioridades 2–5. Los NPC, bloques funcionales, rarezas nuevas y generación Jigsaw implican
cambios de sistema que no forman parte de este pulido de silueta.

## Prioridad 2 — cuatro formas reconocibles

| Forma | Arquitectura | Recorrido |
|---|---|---|
| Círculo | Cuatro tiendas, bancos y plaza de piedra alrededor de la fogata. | El sendero rodea la tienda sur y se abre hacia la plaza. |
| Fortín | Patio de piedra, barracones de lona y vigía con esquinas de tronco, aspilleras y almenas. | Del patio se llega a la vigía por el noreste, entre tramos cortos de empalizada. |
| Camino | Vía de cinco bloques de ancho y dos carros aparcados en márgenes opuestos. | El eje este–oeste queda libre. El cofre visible se encuentra junto al carro sur. |
| Terraza | Patio bajo con fogata y mirador abierto sobre un segundo bancal. | Dos subidas laterales enlazan el terreno bajo, los descansos y el mirador. |

La hoja cenital de `exportCampSchems` muestra las cuatro plantas con cazadores como tema común
para poder comparar la geometría. Las 28 combinaciones se exportan como archivos `.schem`.

## Prioridad 3 — escenas temáticas

Cada escena ocupa 6×5 bloques cerca de la entrada. La planta de camino la sitúa al este para
dejar paso a los carros. Las otras tres la sitúan al oeste.

| Tipo | Escena |
|---|---|
| Cazadores | Secadero con viga y piel, ahumadero, mesa de flechas y dos dianas sobre fardos. |
| Brujos | Taller bajo lona con caldero, mesa de pociones y velas. |
| Bandidos | Jaula vacía con entrada, barras conectadas, montones de barriles y parapetos bajos. |
| Mercaderes asaltados | Puesto de lona rasgada con fardos y barriles dispersos. Un carro pierde parte de su cubierta. |
| Desertores | Fragua con alto horno, chimenea, yunque dañado, mesa de herrería, petates y una zanja corta. |
| Cultistas del Velo | Santuario con suelo de pizarra, altar, estandartes, velas y faroles de almas. |
| Buscadores de reliquias | Cata de un bloque de profundidad con un fósil en el fondo, escalera, viga y mesa de mapas. |

`CampScene` define las capas con bloques vanilla. El exportador genera también `camp_scenes.png`
a partir de los mismos planos. Las pruebas comprueban el acceso a las escenas y varios puntos
interiores en las 28 combinaciones, además del recorrido a los cofres y los encuentros.

## Prioridad 4 — materiales y escala

La semilla reparte firme compacto, grava y piedra dentro del sendero. En el borde, grupos
pequeños de tierra mezclan el camino con el suelo. Fuera del recorrido se conserva la
superficie natural donde tiene apoyo firme y está seca. Si falta apoyo, el generador coloca
relleno con material local. La terraza mantiene su plataforma y contención de piedra.

Las tiendas ganan dos bloques de altura en la cubierta. Los postes de las esquinas descansan
sobre piedra, las vigas enmarcan el vano y una losa superior empata el umbral con el terreno.
El paño principal usa un tono neutro con remiendos y el color de cada temática marca el frente
y los toldos. La madera local se usa también en bancos y carros.

El campamento distingue nueve perfiles de materiales. Por ejemplo, la taiga usa abeto y
podzol, el pantano mangle y piedra musgosa, el desierto acacia y arenisca y los badlands
terracota y arenisca roja. El exportador conserva los 28 archivos de llanura y genera nueve
muestras de la misma planta en `build/camps/materiales/` para comparar.

## Prioridad 5 — iluminación y mobiliario

Un farol cálido marca cada acceso. Los postes interiores se sitúan donde cambia el recorrido
o aparece un destino, como el giro junto a la tienda sur, la entrada de la vigía, los márgenes
de los carros o los dos niveles de la escalera. Las jambas y los postes conservan el paso libre.
Cada escena recibe una luz propia sobre un barril, colgada de una viga o sobre un pedestal.
Los faroles de almas quedan en el santuario de los cultistas.

Los bancos orientados hacia la fogata forman descansos junto al recorrido. En los puestos,
los cazadores reúnen el asiento y el barril con la mesa de flechas, los brujos agrupan bandejas
y velas con el caldero, y los bandidos ponen su banco entre los barriles y el parapeto. Los
mercaderes apilan bandejas y fardos bajo el toldo. Los desertores agrupan el banco del taller
con sus herramientas. Los cultistas dejan un eje abierto entre sus bancos y los buscadores
colocan un banco junto a la mesa de mapas sin tapar la bajada.

`camp_lights.png` señala las posiciones de luz en cuatro variantes de ejemplo. Las pruebas
de los 28 planos comprueban los pasos, los faroles de los accesos y los apoyos de los faroles de
pie y colgantes. Las vistas nocturnas a altura de jugador se registran en la prioridad 7.

## Prioridad 6 — jugabilidad

El primer centinela del círculo vigila desde el lado sur de la tienda. Las otras tres plantas
ya tienen un eje abierto entre su primer centinela y ese acceso. Las pruebas reservan hasta
cuatro bloques de altura para los esqueletos del Wither gigantes y una huella de 3×3 para
las arañas, incluida la posición del capitán.

El capitán o un centinela inicia la alarma cuando ve a un jugador de supervivencia o aventura.
El primer aviso suena como una campana. Un miembro que ya recibió el aviso puede retransmitirlo
a compañeros que se carguen más tarde. La selección usa el sitio exacto y los nuevos sitios
incluyen la altura del origen. Las etiquetas viejas siguen identificando a su grupo y los
contratos siguen leyendo la etiqueta del capitán.

Las pruebas de recorrido cubren los dos cofres, el hueco para abrir el visible y para retirar
la pista del oculto, la plataforma de la vigía y cada peldaño de la terraza. El banco de pruebas
de la alarma se ejecuta en un mundo de servidor aislado.

## Prioridad 7 — primera medición en Minecraft

El cliente de laboratorio guardó 16 PNG a altura de jugador. Se usó una temática por planta
(cazadores, brujos, mercaderes asaltados y cultistas), en llano y en pendiente. Cada pareja
conserva la cámara entre el mediodía y la medianoche. Los faroles y la fogata permiten seguir
la vía de los carros. En las capturas iniciales de la terraza se ve tierra en los laterales
de la escalera y el vano queda más oscuro que el acceso.

| Terreno | Colocaciones aceptadas | Mediana | Máximo |
|---|---:|---:|---:|
| Llano | 12 de 12 | 6,9 ms | 8,8 ms |
| Pendiente escalonada de 2 bloques | 12 de 12 | 7,5 ms | 12,4 ms |

La prueba de 3 bloques de desnivel y la prueba con agua en el origen se rechazaron, en
0,052 y 0,020 ms respectivamente. Se midieron tres colocaciones de cada planta por terreno
después de ocho colocaciones de calentamiento, con un i5-10400 y una GTX 1050 Ti.
El cronómetro cubre la llamada al generador con chunks preparados. La preparación en lote
retrasó un tick del servidor integrado unos 5,1 segundos. Esa preparación incluía crear todos
los sitios de prueba y pertenece a un tramo distinto de las mediciones de la tabla. Se dejan
fuera del cronómetro la carga de chunks vírgenes y la iluminación diferida.

Los originales están en `build/camp-qa/client/screenshots/` y las muestras en
`build/camp-qa/client/generation.csv`. Pasaron el build y el control de idiomas. Se regeneraron
los 28 esquemas.

### Remate de la terraza anterior

El pavimento de piedra del rellano cubre las caras que quedaban expuestas junto a la
escalera. El dintel del pabellón sostiene dos faroles cálidos sobre las jambas. El vano
conserva sus tres bloques de paso. La revisión focalizada conserva la cámara y los dos sitios
de la comparación anterior. Minecraft confirmó el remate de piedra y midió un nivel 13 de
luz de bloque en el centro del vano de día y de noche, tanto en llano como en pendiente.
Los cuatro PNG están en `build/camp-qa/terrace-entrance/screenshots/`.

### Nueva terraza con dos bancales

El patio de la fogata queda al oeste y sube un bloque sobre el terreno de acceso. El mirador
ocupa una planta achaflanada al noreste a tres bloques de altura. Cuatro postes sostienen
una cubierta baja de lona. El frente queda abierto hacia el campamento y los faroles cuelgan
de la viga. Hay bancos para la fogata en el patio y para mirar hacia el sur en el nivel alto.

Las dos subidas tienen peldaños orientados hacia su respectivo rellano. Las transiciones de
piedra sostienen los peldaños y marcan los bordes. El cofre visible queda en el patio bajo
y el capitán en el mirador. Las siete temáticas conservan su puesto en el sector sur.

La revisión focalizada guarda las vistas diurnas y nocturnas de llano y pendiente en
`build/camp-qa/terrace-redesign/screenshots/`. La comparación de coste de la prioridad 7
corresponde a la versión anterior de la terraza.

## Verificación de cierre en Minecraft 1.21.1

El ensayo final incluye las dos escaleras laterales, los alijos, las escenas secundarias
y la protección de árboles de borde. Se calentó el generador con ocho colocaciones.
Cada fila global comprende tres repeticiones por planta con los chunks ya preparados.

| Terreno | Colocaciones | Mediana | Máximo |
|---|---:|---:|---:|
| Llano | 12 de 12 | 9,29 ms | 15,20 ms |
| Pendiente de 2 bloques | 12 de 12 | 11,62 ms | 14,57 ms |
| Solo terraza en llano | 3 de 3 | 9,31 ms | 15,20 ms |
| Solo terraza en pendiente | 3 de 3 | 8,99 ms | 12,26 ms |

El cliente rechazó los tres sitios con agua, tres bloques de desnivel o un tronco en el
camino. Conservó una acacia de siete bloques de alto en el margen de un cuarto sitio.
La preparación en lote provocó un aviso de retraso de 7,85 segundos en el servidor integrado.
La tabla mide cada llamada al generador. Quedan fuera la preparación del terreno, la
iluminación diferida y la generación de chunks nuevos. Los datos originales están en
`build/camp-qa/client/generation.csv`.

En la [auditoría de campamentos](estructuras/11_CAMPAMENTOS.md) se detallan los seis
sitios naturales y las comprobaciones de recarga y contratos en dos mundos. La muestra
293 se obtuvo antes del ajuste final de árboles. Se repitió la semilla 75 tras el ajuste.
En la sabana se confirmó la continuidad del tronco de la acacia junto a las tiendas
en las capturas y en los datos del mundo guardado.

La compilación final y el control de idiomas pasaron. Se ejecutaron 1.044 pruebas JUnit
y un GameTest de alarma. Se contrastó cada capa de los 28 planos con los bloques de su
esquema y se comprobaron las posiciones de ambos cofres y los puntos de aparición.
