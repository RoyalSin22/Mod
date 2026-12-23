# OPT-2 — Medir el rendimiento con spark (guía para el autor)

**Objetivo.** Saber, con datos y no a ojo, qué parte del mod cuesta más en el servidor cuando hay jugadores, eventos y mobs del mod
a la vez. Es lo que piden OPT-2 (R4 de `docs/IDEAS_v47_v55.md`) y, después, IA-3 (coste de la IA de los mobs): **sin estas medidas no
se optimiza nada**, para no cambiar código a ciegas.

**Qué es spark.** Un perfilador de rendimiento para Minecraft (spark.lucko.me). Es un mod aparte: **no** es dependencia de Aptitudes y
no se añade al proyecto. Solo se instala para medir.

## 1. Preparación

1. Descarga spark para **Fabric 1.21.1** desde su página oficial (spark.lucko.me o Modrinth) y ponlo en la carpeta `mods` del
   **servidor** (o de tu instancia si mides en un mundo de un jugador) junto a Aptitudes y sus dependencias.
2. Compila `main` y usa ese jar de Aptitudes.
3. Usa un **mundo nuevo** para la medición (para que sea repetible) y otro con una copia de tu mundo habitual si quieres compararlo.
4. Cierra otros programas pesados: el perfilador mide la máquina entera.

## 2. Escenarios (siempre los mismos, en este orden)

Cada escenario dura **3 minutos** de medición. Antes de medir, espera 1 minuto a que se estabilice (generación de chunks, carga).

| # | Escenario | Cómo montarlo |
|---|---|---|
| E0 | **Línea base**: mundo con Aptitudes, sin eventos | 1 jugador quieto en la Superficie |
| E1 | Combate normal | 1–2 jugadores peleando con roles y habilidades contra mobs vanilla |
| E2 | Mobs del mod | `/summon` de 4 Custodios, 4 Escorificadores, 6 Osarios y 6 Errantes cerca (`aptitudes:custodio_cuatro_llaves`, `aptitudes:escorificador_hierro`, `aptitudes:osario_quebrado`, `aptitudes:errante_velado`) y pelear con ellos |
| E3 | Niebla de almas | `/aptitudes event start soul_fog` y jugar dentro, con el Gran Osario si llega a aparecer |
| E4 | Eclipse | `/aptitudes event start eclipse` y aguantar las oleadas |
| E5 | Estructura grande cargada | `/aptitudes place three_towers` y recorrerla, con sus jefes |
| E6 | Peor caso | Lo máximo que soporte tu máquina: Eclipse + varios jugadores (5–10 si se puede) + habilidades seguidas |

Con un solo jugador también sirve: E0–E5 ya muestran lo que cuesta cada parte. Con 5–10 jugadores (amigos, o bots de carga si los
usas) se ve si algo crece con el número de jugadores.

## 3. Qué ejecutar en cada escenario

Todo como operador, en el chat del servidor o en su consola:

1. Al empezar el escenario: `/spark tps` (TPS y MSPT de partida).
2. Medición de 3 minutos, guardada en un archivo:
   ```
   /spark profiler start --timeout 180 --save-to-file --comment "E2 mobs del mod"
   ```
   Al acabar, spark escribe un archivo `profile-<fecha>.sparkprofile` y dice en el chat dónde lo ha guardado. Con `--save-to-file` no se
   sube nada a internet.
3. Si hay **tirones** (el juego se congela un momento), mide solo los ticks lentos:
   ```
   /spark tickmonitor
   /spark profiler start --timeout 180 --only-ticks-over 100 --save-to-file --comment "E6 tirones"
   ```
   `tickmonitor` avisa en el chat de los ticks lentos; usa como umbral un valor algo menor que lo que marque (entre 50 y 100 ms suele
   bastar).
4. Al acabar: `/spark health --memory` (resumen de TPS, CPU y memoria) y, solo en E6, `/spark heapsummary --save-to-file` (archivo `heapsummary-<fecha>.sparkheap`).

**Privacidad.** Sin `--save-to-file`, spark sube el perfil a su servidor y te da un enlace que puede abrir cualquiera que lo tenga.
Puedes usarlo para verlo tú en el visor web, pero para pasármelo prefiero el archivo. Los perfiles incluyen nombres de jugadores, de
mods y de hilos: si mides con amigos, avísales.

## 4. Qué enviarle a Claude

Por cada escenario:
- el archivo `.sparkprofile` (y el `.sparkheap` de E6);
- la salida de `/spark tps` al empezar y la de `/spark health --memory` al acabar (copiada del chat o de `logs/latest.log`);
- cuántos jugadores había, qué roles y qué estabas haciendo;
- si hubo tirones, en qué momento.

Si `logs/latest.log` tiene errores de Aptitudes durante la medición, mándalo también.

## 5. Qué haré con los datos

1. Buscar en el árbol de llamadas los métodos de `dev.aptitudes` que más tiempo de tick consumen, por escenario.
2. Compararlos con la línea base E0 para separar el coste del mod del de vanilla.
3. Proponer arreglos **solo** donde el coste sea real, con la cifra de antes. IA-3 (búsqueda de objetivos y rutas de los mobs del mod)
   empieza aquí.
4. Repetir el mismo escenario después del arreglo para comprobar la mejora.

Referencia de umbrales (spark): 20 TPS y 50 ms por tick o menos es fluido; por encima de 50 ms por tick el servidor va con retraso.
