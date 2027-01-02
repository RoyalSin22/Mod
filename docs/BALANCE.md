# Balance de Aptitudes — fórmulas, límites y decisiones

Documento de referencia de las fórmulas de progresión. Cada cambio indica fórmula anterior, nueva,
justificación, valores de ejemplo e impacto, como pide la política del proyecto.

## Muñeco de entrenamiento (ENT-1)

Herramienta de medida, sin cambios de cifras de balance: vida 1024 repuesta tras cada golpe, armadura 0. DPS = daño de la racha /
(segundos desde el primer golpe + 1); la racha se cierra tras 5 s sin golpes. Al leerlo, ten en cuenta que:

- Un golpe mayor que 1024 se lee como 1024.
- Siempre tiene la vida al máximo: las bonificaciones de ejecución o de blanco herido se miden como contra un blanco intacto.
- El combo y los contadores que cambian el daño siguen corriendo; el Eco de puño, el barrido de Kata y la Luz sagrada no saltan
  al golpearlo, así que su daño de área no entra en la medida.
- Lo que daña según un porcentaje de la vida del blanco sale inflado por sus 1024 puntos: la firma del Bersérker le quita la mitad
  de su vida (512 antes de defensas) y Heraldo de la Muerte, el 50 % de la máxima (512).
- Las invocaciones, el dron y la torre Tesla lo atacan solo si no tienen un enemigo real.
- No tiene armadura: el daño real contra criaturas con armadura será menor. Sin probar en partida.

## Torre menor y campamentos (V90)

Las tiradas siguen siendo 1/240 chunks para `tower` y 1/200 para `camp`; no cambian vida, daño ni
recompensas del Centinela y del Campeón. Antes, la torre generaba un Centinela, dos generadores y cofres
en cuatro pisos; ahora añade sótano y quinto piso, manteniendo los dos generadores en P2 y P3. Por
anillo 0–I / II–III / IV–V, aparecen respectivamente 1 / 1 / 2 élites por piso; el patio tiene 2 / 3 / 4
guardias y un campeón adicional desde II. El botín nuevo de exploración usa las tablas `tower_*`
existentes. El mayor tamaño y el rechazo de fluidos y desniveles pueden bajar la frecuencia efectiva.

Antes el campamento tenía 1 capitán y 1–2 guardias en tres temáticas. Ahora tiene 1 capitán más
4 / 6 / 8 miembros en los mismos tramos de anillo; 0 / 1 / 2 de ellos son élites visibles. Los
contratos de limpieza exigen un capitán del tipo correspondiente y usan la fórmula común de recompensa
del gremio, sin nuevos valores de configuración ni objetos de poder. Falta medir frecuencia y dificultad
real en partida antes de ajustar cualquier cifra por defecto.

### Revisión de campamentos (V93)

Cada puesto tiene un cofre visible y uno oculto. Los dos usan la misma tabla del tipo de
campamento. En cazadores, brujos y bandidos el grupo de la Plantilla de ascensión hace cero
o una tirada, con una única entrada. El peso de esa entrada se divide por el peso total del
grupo y siempre da uno. La probabilidad es del 50 % por cofre y del 75 % de obtener al menos
una entre los dos si las tiradas son independientes. Las otras cuatro tablas carecen de ese
grupo. Las nuevas pistas pueden hacer más fácil encontrar el segundo cofre.

El filtro hace una tirada de 1/200 por chunk. Los controles de terreno pueden descartar esa
tirada. La prueba natural selecciona candidatos y sirve para validar la colocación. Medir la
densidad exige contar también todos los chunks sin campamento de una zona predeterminada.

## Templo desértico (V89)

No cambian la vida ni daño del Autómata y Custodio, las dos oleadas, el Vaso de vida ni las cuatro llaves. Antes el recorrido principal ocupaba 31×31 bloques y tres niveles; ahora ocupa 112×112 y una espiral de tres niveles. La región sigue siendo 32×32 chunks, pero el sitio requiere desierto/badlands, desnivel ≤4 y subsuelo seco, de modo que la frecuencia real baja; falta medirla en semillas reales. Se añaden dos campeones husk opcionales, sin poder nuevo, y cofres modestos/ocultos. El botín principal conserva sus tablas y condición de derrota del Custodio.

## Osario Quebrado (V84)

El golpe inmediato de base 5 se sustituye por cuatro ataques con aviso. Conserva 24 de vida, velocidad 0,27
y seguimiento 24. Los multiplicadores sobre el daño vigente dan **4,5 / 6,5 / 8 / 5** sin afijos para
zarpazo, barrido, impacto y embestida. El Osario común espera 200 ticks tras un impacto antes de repetirlo.
El élite y el campeón esperan 120. El enfriamiento global de 20 ticks se cuenta al terminar la acción.
Los sectores y el disco permiten esquivar durante el aviso. La embestida fija la dirección al arrancar y se
detiene con el primer contacto. [Tiempos, volúmenes y escalado](V84_OSARIO_FASE5.md#combate).

## Coloso Sin Rostro

El tajo conserva un alcance de 4,5 bloques y el golpe descendente conserva un radio de 5,5. La caja del objetivo
debe cruzar la banda vertical del ataque y la trayectoria hasta él debe estar libre de bloques. La embestida
mantiene una velocidad horizontal de 1,6 bloques por tick durante ocho ticks y aplica el daño al objetivo
si hay contacto durante el desplazamiento. Antes solo fijaba la velocidad inicial y la fricción agotaba el
avance antes de llegar a un objetivo situado a siete bloques. La corrección aumenta el recorrido efectivo
en terreno libre. El movimiento sigue resolviendo gravedad y colisiones de Minecraft, y termina al chocar,
golpear o perder al objetivo.
La recuperación global tras el impacto es de 12 ticks para el tajo y 14 para el golpe descendente y la embestida.
Vida, daño base y enfriamientos por ataque conservan sus cifras.

## Puntos de árbol (v67)

Fórmula (`RoleRules.earnedPoints`): **1 + nivel × 3 / `rolePointsEveryLevels`** (con 3, un punto por nivel), más los
puntos de evolución. Decisión del autor (opción b): suben solo las bonificaciones de evolución, para hacer sitio a las 10
habilidades nuevas por rol sin dar puntos para comprarlo todo.

| A nivel 50 | Antes | v67 |
|---|---|---|
| Por nivel | 51 | 51 |
| Maestro (`masterBonusPoints`) | +10 | +15 |
| Definitivo (`ultimateBonusPoints`) | +5 | +10 |
| **Total** | **66** | **76** |

Las habilidades nuevas suman 22 rangos por rol: con 10 puntos más hay que elegir.

## Vasos de vida (v64)

- Antes: la vida máxima solo crecía con Vigor, Tala y bonificaciones de rol. Ahora: +2 de vida (1 corazón)
  por Vaso de vida usado, con tope `lifeVesselMax` = 5 (+10 de vida como máximo).
- Justificación: recompensa de exploración que no depende de subir niveles; el tope evita acumulación.
  Cada templo da un vaso por jugador y hacen falta cinco templos distintos para el máximo.
- Fórmula: `bonus = 2 × min(vasos usados, tope)` (`temple/VesselRules`, JUnit).

## Tutorial guiado (v44)

- Recompensa nueva fija: **1 esmeralda por cada uno de los 6 pasos**, máximo **6 por jugador**.
  No hay XP adicional, objetos de evolución, bonificación de grupo ni escalado con nivel/configuración.
- Cada paso y su cobro se guardan por clave. Repetir, morir o reconectar no habilita otro pago.
  Si no cabe la esmeralda, el cobro espera; los pasos hechos antes de tiempo se recuerdan y se pagan en orden.
- La primera carga reconoce grimorio en inventario, nivel de alma positivo y rol principal guardados.
  Puede conceder hasta tres esmeraldas a un jugador anterior; los otros objetivos requieren acciones nuevas.
- Las acciones nuevas y los pagos solo cuentan para jugadores vivos fuera de creativo/espectador.
  La compra de nivel se valida en la Hoguera: no se observan comandos que añadan XP, aunque la procedencia
  histórica de la XP vanilla que paga una compra no puede distinguirse.
- No cambia ninguna fórmula ni valor por defecto existente. Para alcanzar cinco golpes se necesita
  `combosEnabled = true` y `comboFinisherHits >= 5`.
- Consultar `/aptitudes tutorial [status]` no cobra premios. `skip` conserva lo observado/cobrado,
  marca la omisión de forma irreversible y cancela las recompensas pendientes; no consume objetos ni XP.
  Se permite omitir también en creativo/espectador, pero nunca se paga por hacerlo.
- Ocultar el HUD es solo una preferencia local reversible. No omite el tutorial ni detiene sus ganchos.
  El HUD desaparece al terminar y cobrar todo, o al omitir; con todos los objetivos completos e inventario
  lleno muestra las recompensas pendientes. Se oculta en creativo, espectador, durante pantallas y al morir.

## Vuelo del Cambiaformas (v58)

La activa del murciélago aplica diez impulsos separados por cuatro ticks. Cada impulso toma la
dirección actual de la mirada, con velocidad horizontal máxima de 0,38 bloques por tick y
velocidad vertical entre −0,15 y 0,32. Se conserva la caída lenta de 200 ticks de la activa.

## Maestría (v43, T6 fase 1)

Antes se descartaba toda XP al máximo. Ahora solo la XP nueva elegible suma maestría, incluida la parte
sobrante de la acción que alcanza el máximo. Nunca se convierte la XP histórica de archivos antiguos,
comandos o cambios de curva: al cruzar el máximo, el crédito no puede superar la concesión natural nueva.
La XP normal restante se vacía al llegar al máximo como antes, sin acreditarla dos veces.

Coste del punto n (n empieza en 1): `base + step × (n−1)`. XP total para n puntos:
`base × n + step × n × (n−1) / 2`. Inicialmente 1000, 1250, 1500…; 20 puntos requieren 67 500 XP.
Se guarda la XP total por clave y se derivan los puntos, sin cobros ni conversiones al leer el guardado.
Cálculos en long, búsqueda binaria hasta 1000 puntos, XP saturada a 10¹² y bonus
`min(masteryMaxBonus, puntos × 0,005)` (por defecto 0,10).

El bonus multiplica la bonificación por nivel existente, no el valor base total ni los hitos:

| Habilidad | Pasivas que amplifica |
|---|---|
| Minería | Velocidad de rotura y armadura |
| Excavación | Velocidad de rotura y resistencia al empuje |
| Tala | Velocidad de rotura y vida máxima |
| Agricultura | Velocidad con azada, probabilidad de cosecha extra y suerte |
| Combate | Bonificación de daño cuerpo a cuerpo |
| Tiro con arco | Bonificación de daño base de flechas; la marca existente impide repetirla al cargar |
| Defensa | Armadura, dureza y resistencia al empuje por explosión |
| Agilidad | Velocidad de movimiento y caída segura |
| Pesca | Suerte y probabilidad de captura doble |
| Encantamiento | Maná máximo por nivel y probabilidad de reembolso; conserva el reembolso garantizado a 50 |

Ejemplo: Minería 50, `breakSpeedPerLevel=0,02`, 20 puntos: velocidad de `1+50×0,02=2`
a `1+50×0,02×1,10=2,10`. Las probabilidades conservan el límite de 1 y el daño conserva su circuito
y tope global existentes. Los modificadores usan los identificadores de siempre mediante `AttributeApplier.set`.

Roles al máximo (mínimo 50): eficiencia energética `1+bonus`. En la ejecución normal, característica
y definitiva se gasta `coste/(1+bonus)`, conservando fracciones. Con 20 puntos, 20 → 18,1818… de energía.
No aumenta rango, daño, curación, invocaciones ni reduce esperas. Las legendarias y objetos con su
propio consumo no cambian. El coste de sangre restante se calcula después del descuento de energía.

Comandos forzados no acreditan maestría. Creativo, espectador y jugadores muertos tampoco, incluso con
`awardXpInCreative`; una fuente creativa del grupo tampoco produce maestría para sus aliados. El reparto
legítimo existente sí cuenta para cada receptor una vez y mantiene sus fracciones/multiplicadores.
No hay una segunda distribución al convertirlo en maestría. Sin grupo, el atacante al máximo también gana.

El campo opcional `mastery` del attachment de progreso (`copyOnDeath`) conserva claves `skill/...`
y `role/...` al morir, reconectar y reiniciar. Cambiar de rol o reasignar atributos no lo borra.
`/roles admin reset` borra solo las maestrías de rol; `/aptitudes admin reset` borra todo el progreso,
incluida la maestría. Bajar niveles o desactivar la opción conserva el historial; el efecto espera al máximo.
Los hitos, puntos de árbol y nivel de alma no se incrementan con la maestría.

## Amenaza (v43, T6 fase 2)

Antes la distancia no modificaba estadísticas ni recompensas. El anillo nuevo usa solo X/Z:
`min(threatMaxRing, floor(hypot(x − apariciónX, z − apariciónZ) / threatRingSize))`.
Por defecto: 0 antes de 1000 bloques; I a 1000, II a 2000, III a 3000, IV a 4000 y V desde 5000.
Las coordenadas no finitas producen 0; no se cuadran/restan coordenadas en enteros que puedan desbordar.

| Anillo | Vida base × | Daño × | Probabilidad de tirada extra | Probabilidad natural de élite |
|---|---:|---:|---:|---:|
| 0 | 1 | 1 | 0 % | 5 % |
| I | 1,15 | 1,10 | 10 % | 6,25 % |
| II | 1,30 | 1,20 | 20 % | 7,50 % |
| III | 1,45 | 1,30 | 30 % | 8,75 % |
| IV | 1,60 | 1,40 | 40 % | 10 % |
| V | 1,75 | 1,50 | 50 % | 11,25 % |

- Vida: `1 + anillo × threatHealthPerRing`, tope ×3, mediante `AttributeApplier.set` e id
  `aptitudes:threat/health`. Es `ADD_MULTIPLIED_BASE`: se suma al incremento base de élite, sin multiplicarlo.
  Zombi base 20 → 35 en V; élite sin otros modificadores de vida: 40 → 55. Solo la primera aplicación
  conserva la fracción de vida; recargar, reactivar y comprobar exclusiones nunca cura.
- Daño: `1 + anillo × threatDamagePerRing`, tope ×2; se limita además al tope global positivo vigente.
  Se aplica una sola vez desde el gancho existente de daño de `Elites`, tanto a cuerpo a cuerpo como a
  proyectiles, magia o explosiones con atacante identificado. No se añade otro atributo de ataque.
  Solo modifica atacantes hostiles elegibles; no amplifica PvP ni ataques de esbirros aliados.
- Botín: probabilidad `anillo × threatLootPerRing`, máximo 1, de una tirada extra de la tabla real de la
  criatura, con contexto de daño, jugador, fortuna y Saqueo. Incluye tablas personalizadas: se capturan
  antes de que vanilla las vacíe al morir. Botín esperado ×`(1 + probabilidad)`, no garantiza objetos si
  esa tabla sale vacía. No vuelve a ejecutar recompensas de contratos/logros/élites, ni equipo ni XP.
  Solo una baja atribuida a un jugador fuera de creativo/espectador y con `doMobLoot=true` puede pagar.
  El attachment marca el cobro antes de generar objetos, también para tiradas fallidas/no elegibles.
  No hay consumo de inventario; en grupo existe una sola tirada por criatura, con drops físicos normales.
- Élite: `min(1, eliteChance × (1 + anillo × threatEliteChancePerRing))`, conservando el 10 % de esa
  probabilidad para campeón y el marcador persistente anterior de tirada comprobada. No añade una

  segunda tirada. En 0, desactivado o excluido conserva la probabilidad anterior.

### V83 — dificultad más alta y tácticas por anillo
Decisión del autor tras jugar («demasiado fácil»). Valores por defecto nuevos: anillos de 700 bloques (antes 1000), vida +25 % por anillo
(antes 15 %), daño +15 % (antes 10 %) y `eliteChance` 0,08 (antes 0,05); los archivos con los valores antiguos se migran una vez
(`configRevision` 83) y los valores elegidos a mano se respetan. Con `threatTactics` activo, las criaturas elegibles de Amenaza (Overworld,
hostiles, sin jefes, invocaciones ni eventos) hacen lo siguiente (reglas puras en `logic/ThreatTactics`):

| Táctica | Anillo | Efecto |
|---|---|---|
| Llamada de auxilio | I+ | Al ser herida por un jugador avisa a hasta 6 hostiles sin objetivo en 8 + 2×anillo bloques (espera de 3 s) |
| Esquiva | II+ | `(anillo − 1) × threatDodgePerRing` de esquivar un proyectil de jugador (tope 25 %); humo y sonido |
| Furia | III+ | Una vez, al bajar del 35 % de vida: Velocidad y Fuerza 5–9 s (nivel II en el anillo V) |
| Retroceso | I+ | +8 % de resistencia al retroceso por anillo (tope 40 %) |

Solo aparecen escaladas criaturas hostiles nuevas del Mundo Normal. Se excluyen Wither, Dragón,
Warden, Guardián anciano, jefes propios, invocaciones/esbirros, Eclipse/eventos y nombres previos.
Las criaturas convertidas por la tirada natural de élite mantienen la instantánea bajo su nombre generado.
Nombrar posteriormente una criatura ordinaria suspende vida/daño/botín. Las antiguas ya comprobadas sin
instantánea conservan sus estadísticas. El attachment de criatura `aptitudes:threat` guarda anillo,
vida, daño, probabilidad de botín y cobro; no usa `copyOnDeath` ni transfiere recompensas a jugadores.
La descarga/reconexión/reinicio no repite escalado ni tirada. Los cambios de curva afectan a apariciones
nuevas; desactivar retira la vida añadida en hasta 20 ticks (puede recortar vida actual al nuevo máximo),
desactiva daño/botín y conserva datos. Reactivar no cura. El HUD personal informa cada cambio de anillo
en un máximo de 20 ticks durante cuatro segundos; no modifica estadísticas ni recompensa al cruzar.

## 1. Atributos (Souls): escalado de puntos

**v27 — valores por punto −30 %** (decisión del autor: los atributos altos estaban demasiado fuertes):

| Atributo | Antes | Ahora |
|---|---|---|
| Vigor (vida) | 1,0 | 0,7 |
| Mente (maná) | 5 | 3,5 |
| Aguante (armadura) | 0,5 | 0,35 |
| Fuerza (daño) | 0,25 | 0,175 |
| Destreza (vel. ataque) | 1 % | 0,7 % |
| Inteligencia (daño de hechizos) | 2 % | 1,4 % |
| Fe (espera) | −1 % | −0,7 % |
| Suerte | 0,2 | 0,14 |

`attributeScaling` sigue en LINEAR por defecto (SOFTCAP queda como opción). Un `config/aptitudes.json` ya
existente conserva los valores antiguos: hay que borrar esas líneas (o el archivo) para recibir los nuevos.


### Estado actual medido (configuración por defecto, escalado LINEAR)

| Atributo | Por punto | 20 pt | 40 pt | 60 pt | 99 pt | 99 pt con afinidad ×1,5 |
|---|---|---|---|---|---|---|
| Vigor (vida) | 1 | 20 | 40 | 60 | 99 | 148,5 |
| Mente (maná) | 5 | 100 | 200 | 300 | 495 | 742,5 |
| Aguante (armadura) | 0,5 | 10 | 20 | 30 | 49,5 | 74,2 |
| Fuerza (daño) | 0,25 | 5 | 10 | 15 | 24,8 | 37,1 |
| Destreza (vel. ataque %) | 1 % | 20 | 40 | 60 | 99 | 148,5 |
| Inteligencia (daño mágico %) | 2 % | 40 | 80 | 120 | 198 | 297 |
| Fe (−enfriamiento %) | 1 % | 20 | 40 | 60 | 99* | 148,5* |
| Suerte | 0,2 | 4 | 8 | 12 | 19,8 | 29,7 |

\* La reducción de enfriamientos tiene un **tope global del 60 %** (todas las fuentes juntas).

Coste: 1 punto cada 3 niveles de alma; cada nivel cuesta `min(10, 1 + nivel/6)` niveles de XP.
99 puntos en un atributo ≈ 297 niveles de alma ≈ **2.700 niveles de XP vanilla** (alcanzable con
granjas de XP en un servidor de larga duración).

**Problemas detectados**
- Fuerza: +25 de daño plano (+37 con afinidad) rompe cualquier encuentro.
- Aguante: el atributo de armadura de Minecraft tiene un tope de 30. Por encima de ~40 puntos
  (más la armadura equipada) los puntos **no hacen nada**, aunque la pantalla siga sumando.
- Destreza +150 % e Inteligencia +300 % al máximo.

### Opción `attributeScaling` (nueva, implementada)

| Modo | Fórmula de puntos efectivos e(p) | Efecto |
|---|---|---|
| `LINEAR` (**por defecto**) | `e(p) = p` | Comportamiento original, sin cambios. |
| `SOFTCAP` | `p` hasta S1; `S1 + 0,5·(p−S1)` hasta S2; luego `+0,2` por punto | Idéntico hasta S1 = 40: no altera el juego temprano ni medio. |
| `SATURATION` | `L·(1 − e^(−p/L))`, L = 50 | Misma pendiente inicial; nunca supera L. Reduce también el juego medio (−15 % a 20 pt). |

Valor final = `e(p) × valorPorPunto × afinidad`.

| Puntos | LINEAR | SOFTCAP | SATURATION |
|---|---|---|---|
| 10 | 10,0 | 10,0 | 9,1 |
| 20 | 20,0 | 20,0 | 16,5 |
| 40 | 40,0 | 40,0 | 27,5 |
| 60 | 60,0 | 50,0 | 34,9 |
| 80 | 80,0 | 54,0 | 39,9 |
| 99 | 99,0 | 57,8 | 43,1 |

Ejemplo Fuerza (0,25/pt) a 99 puntos: LINEAR 24,8 · SOFTCAP 14,4 · SATURATION 10,8.

**Recomendación:** `SOFTCAP`. No cambia nada hasta 40 puntos por atributo (la inmensa mayoría de la
partida) y frena el apilamiento extremo. `SATURATION` es más agresivo y penaliza también a jugadores
medios. Se mantiene `LINEAR` por defecto hasta que lo pruebes en el servidor (regla: no cambiar el
balance general sin validación). Para activarlo: `"attributeScaling": "SOFTCAP"` en `config/aptitudes.json`.

## 2. Tope del multiplicador de daño (nuevo)

- **Antes:** sin tope. Las fuentes del mod se multiplican entre sí: rol (aditivo), set de armadura +
  arma de rol, mecánica de rol, Marca de muerte (×3), crítico de Senda (×1,5).
- **Medido:** un remate de Asesino bien equipado llegaba a **×29,5** (≈530 de daño con espada de
  netherita): mata de un golpe al Wither (300) o al Warden (500).
- **Ahora:** `resultado = min(resultado, daño_base × maxDamageMultiplier)` con `maxDamageMultiplier = 6`
  (0 lo desactiva). Se aplica a la suma de las fuentes del mod en `RolePassives.modifyOutgoingDamage`.
- **Impacto:** solo afecta a apilamientos extremos. Marca de muerte (×3) + set (×1,6) = ×4,8 → sin cambio.

## 3. Otros límites revisados

| Mecánica | Valor | Decisión |
|---|---|---|
| Reducción de enfriamientos (todas las fuentes) | tope 60 % | Correcto, sin cambios (incluye set de armadura y Amuleto arcano). |
| Reducción de daño de Sendas | tope 40 % | Correcto. |
| Desviar proyectiles (Monje) | 15 %·rango; con evolución el rango llega a 5 → **75 %** | **Cambiado:** tope 50 % (solo afecta a Monjes Definitivos). |
| Esquiva Monje (7 %·rango) + Esquiva de Senda | hasta ~35 % + 15 % | Alto pero aceptable; se vigila. |
| Probabilidades de reactivas (10 %·rango) | máx. 50 % con evolución | Aceptable. |

## 4. Habilidades por uso

- XP para subir: `xpBase · (nivel+1)^xpExponent` (20 · n^1,35), nivel máximo 50.
- Las fuentes de XP son acciones reales (picar, talar, matar, recibir daño, esprintar…).
- **Rendimiento decreciente por fuente repetida (v15, implementado).** Por jugador y fuente
  (`combat/<criatura>`, `archery/<criatura>`, `defense/<atacante>`, `fishing`) se cuentan los eventos de
  la ventana (60 s). Multiplicador: `m = 1` si `n ≤ U`; si no, `m = max(suelo, U / n)`, con U = 20 y
  suelo = 0,1. Ejemplos: 20 eventos/min → 100 %; 40 → 50 %; 200 → 10 %. En una granja de 200 muertes
  por minuto se obtiene aproximadamente un 33 % de la XP (medido en `XpDiminishingTest`). El juego normal
  (menos de 20 muertes del mismo tipo por minuto) no cambia. Memoria acotada: 1024 eventos por fuente y
  limpieza al desconectar.
- **Encantamiento (v21).** XP por objeto encantado (25), pasivas de reembolso de nivel y maná máximo, hitos
  10–50 (lapislázuli, +10 de maná, botellas de experiencia, −10 % de espera, reembolso garantizado). El
  −10 % entra en el tope global de reducción de esperas (60 %). Por defecto las habilidades no dan puntos
  de atributo (`pointsPerSkillLevel = 0`), así que la 10.ª habilidad no cambia los puntos; solo si un servidor
  activa esa opción subirían en `maxSkillLevel × pointsPerSkillLevel`.
- **Pesca (v15).** XP por pez (12), pasivas de suerte y captura doble, hitos 10–50. Lee la estadística
  vanilla `FISH_CAUGHT` una vez por segundo (sin mixins). Por defecto no cambia los puntos de atributo
  (`pointsPerSkillLevel = 0`); solo si un servidor activa esa opción subirían en
  `maxSkillLevel × pointsPerSkillLevel`.

## 4b. Combos (v28)

+3 % de daño por golpe de combo hasta +15 %, sumado al multiplicador del golpe directo y por tanto sujeto al
tope global ×6. Remate: 6 + golpes del combo de daño (de 11 en adelante), ×1,5 en la ejecución bajo el 40 % de
vida, ×0,6 a los objetivos secundarios. Espera de 4 s entre remates. No cuenta contra jugadores.

## 5. Árbol de roles

**v23 — filas de evolución.** Pasivas: valor de senda ×1,5 por rango en Maestro (2 rangos ⇒ el de una senda
completa) y ×3 en Definitivo (1 rango), sin el extra por evolución de `activeRank` (usan `learnedRank`). Los
topes globales siguen vigentes (reducción de daño ≤ 40 %, multiplicador de daño ≤ 6). Activas: daño base 6
(Maestro) / 10 (Definitivo) + 1,5 por rango efectivo (incluye Maestría y evolución, tope 6); coste 35/50 de
maná (+10 en invocaciones); espera 16/30 s (×2 en auras, escudos y curas; ×3 en invocaciones), afectadas por
Presteza, Eficiencia y el tope del 60 %. Puntos: +10 con Maestro y +5 con Definitivo.


- Puntos: `1 + nivel·3 / rolePointsEveryLevels` → 31 a nivel 30, frente a 69 rangos posibles en
  23 nodos (+1 legendario): obliga a elegir.
- Sendas: 3 por rol; **v46: exclusivas** (una por rol, validado en el servidor). Antes se podían seguir 2.

**v46 — nivel 50 y sendas más profundas** (`role/PathRules`, diseño en `docs/V46_DISENO_SENDAS.md`):

| Aspecto | Valor |
|---|---|
| Nivel máximo de rol | 50 (antes 30). La curva de XP no cambia: llegar al 30 cuesta lo mismo; del 30 al 50 hacen falta ≈ 107 400 XP más (≈ 2,4 veces todo lo anterior) |
| Puntos | La misma fórmula: 51 en el nivel 50 + 10 (Maestro) + 5 (Definitivo) = **66** |
| Escalones de cada senda | S1 10, S2 14, S3 20 (los de antes), S4 26, bifurcación S5x/S5y 32 (una sola), S6 40; 3 rangos cada uno, +5 niveles por rango (el 3.º de S6 llega al 50) |
| Valores | S4, S5x y S5y: el valor por rango de su `PathEffect`; **S6 = efecto de S4 ×1,5** |
| Coste de una build completa | 43 (nodos base) + 18 (S1–S6 de una senda) + 15 (filas de evolución) = 76 rangos para 66 puntos |
| Migración | Quien tenía 2 sendas conserva la de más rangos (empate: A, luego B) y recupera los puntos de la otra, con aviso en el chat |

**v46.1 — piedras angulares** (`role/KeystoneRules`, `ability/Keystones`; valores por defecto, configurables):

| Plantilla | Efecto | Sendas |
|---|---|---|
| Carnicería | Al matar: +10 % de la vida máxima y Prisa II 5 s | 8 |
| Baluarte | Con < 30 % de vida: Absorción II (8) y Resistencia I 6 s; espera 60 s | 8 |
| Tempestad | Críticos y 15 % de los golpes directos: chispa de 3 a otro enemigo a 5 bloques; espera 1 s | 8 |
| Sobrecarga | Cada 4.ª habilidad sin maná y con la mitad de espera | 6 |
| Espectro | +5 % de esquiva; tras esquivar, crítico seguro en 3 s | 6 |
| Detonación | Al matar: 4 de daño mágico a 3 bloques (sin cadenas, sin bloques, sin aliados) | 6 |
| Contagio | Al matar: veneno, lentitud, marchitamiento y fuego pasan a 2 enemigos a 4 bloques | 6 |
| Santuario | Cada 5 s: +2 de vida a ti y a los aliados a 8 bloques | 6 |
| Fortuna | 25 % de tirada de botín extra al matar; 10 % de esmeralda en élites | 4 |
| Legión | +1 esbirro máximo; los esbirros curan al dueño un 10 % de su daño | 2 (Nigromante, Domador) |

Notas: Tempestad y Espectro se ajustaron para que funcionen en sendas sin crítico o sin esquiva (chispa
también en el 15 % de los golpes; esquiva propia del +5 %). Fortuna aumenta el botín de las granjas de criaturas
(+25 % de media); si molesta en un servidor, baja `keystoneFortuneChance`. Con rol principal y secundario en el
nivel 50 se pueden tener dos piedras angulares a la vez.

En el remate de combo (Y5, una vez cada 20 s) salta la del rol principal o, si no hace nada, la del secundario: ver las cifras en
`docs/FIX02_REMATE_ANGULAR.md`. La Detonación es la más fuerte contra grupos (4 de daño por enemigo a 3 bloques).

Efecto de balance: con una sola senda, la suma de efectos de senda de un jugador al nivel 30 baja (antes 2
sendas × 9 rangos = 18; ahora 1 senda, 9 rangos hasta S3); a partir del 26 la profundidad lo compensa y en el 50
la senda completa da 18 rangos, con S6 al ×1,5. La piedra angular (S7) llega en la v46.1.
- Rol secundario: gana XP al 50 % (`secondaryRoleXpMultiplier`) y sus activas ocupan las teclas N/M.

# Runas (retiradas)

El sistema de runas (v32 y v35) se quitó del mod por decisión del autor. Un arma pierde como mucho dos de estos efectos: +1 de
daño, +10 % de velocidad de ataque (o −2 ticks en focos), +15 % contra élites y jefes, 3 s de fuego, curación, lentitud,
descarga o absorción. Las fusiones del Chamán pierden el ×1,20 de la sinergia Y3. No se compensó con otros números: si el
daño queda corto, se ajusta con datos de `/aptitudes telemetry`. Las runas guardadas valen un Fragmento de alma cada una.

# Jefes propios (v33 y v56)

El aviso del golpe final dura 20 ticks y fija la zona en el suelo. La cobertura sólida y una
diferencia de altura mayor de 2 bloques protegen del impacto.

| Jefe | Zona | Daño | Cadencia |
|---|---|---|---|
| Centinela de la Torre | Círculo de radio 4,5 bloques | 5 puntos | 60 ticks |
| Oráculo del Santuario | Anillo entre 2 y 6 bloques del centro | 4 puntos y lentitud al acertar | 80 ticks |
| Campeón del Campamento | Cono de 90° y 6 bloques de alcance hacia el objetivo elegible más cercano al avisar | 4,5 puntos | 60 ticks |

Los tres jefes guardan sus fases en las etiquetas de entidad y usan el escalado y la barra de campeón.

# Gran Osario Quebrado (V68)

Jefe animado de la Niebla de almas (diseño en `docs/V68_JEFE_OSARIO.md`). Vida 340, armadura 8, daño base 8, velocidad
0,20 y resistencia al empuje 0,6. Cifras estimadas a partir del Coloso (320 de vida, 12 de armadura) y del Autómata (300, 16);
pendientes de ajuste tras la prueba en partida.

| Ataque | Fase | Distancia | Aviso | Espera | Efecto |
|---|---|---|---|---|---|
| Zarpazo de huesos | 1+ | 0–4,5 | 16 t | 30 t | Arco de 120°, daño ×1, desviable con parry |
| Anillo de niebla | 1+ | 0–6 | 28 t | 70 t | Círculo de radio 5,5, daño ×1,1 y Lentitud I 40 t |
| Latigazo de almas | 1+ | 4–14 | 24 t | 80 t | Haz de 14 bloques y 1,2 de ancho, daño ×0,9; cura 1,5 por ciento de su vida por jugador alcanzado (tope 3 por ciento) |
| Lamento | 2+ | 0–32 | 34 t | 400 t | Invoca 2 Errantes (máximo 4 vivos); solo con menos de 2 vivos |
| Cosecha de almas | 3+ | 0–8 | 40 t | 220 t | Onda de radio 8, daño ×1,4; absorbe Errantes en 12 bloques y cura 2 por ciento por cada uno (tope 6 por ciento) |

**Pacto de almas:** con Errantes invocados vivos recibe un 35 por ciento menos de daño. Esos Errantes no dan Jirón ni XP. Aparece al 75 por ciento de la
Niebla (una vez por sesión) y se disuelve a los 5 minutos de cerrarse, sin botín. Cada jugador con al menos el 10 por ciento
de su vida en daño (el de sus invocaciones suma si él hizo al menos el 2 %) recibe 1 Cráneo del Gran Osario (material narrativo, sin efecto en armas) y de 6 a 10 fragmentos de alma.

Cada jefe deja un núcleo distinto. Aplicar un núcleo en la Mesa del gremio añade +0,5 de daño a un arma de evolución. Cada arma acepta una vez cada uno de los tres núcleos, hasta +1,5 total; no cambia la potencia de armas que no sean evolutivas.

# Cripta de la Niebla (V69)

Etapa opcional bajo la cámara del Custodio (diseño en `docs/V69_CRIPTA_DE_LA_NIEBLA.md`). Se abre con una **Llave del Velo**
(1 Cráneo del Gran Osario + 3 Jirón de Velo Espectral + 4 fragmentos de alma, Mesa del gremio; se consume al abrir). Cifras estimadas,
pendientes de ajuste tras la prueba en partida.

| Fase | Tamaño base | Mezcla | Notas |
|---|---|---|---|
| Oleada 1 / 2 / 3 | 5 / 7 / 9 | 30 % Errante, 25 % Osario, 45 % zombi o esqueleto | +2 por jugador adicional (hasta 6 contados), ×(1 + 0,25 × anillo), ×`cryptWaveSizePercent`; tope 40 por oleada y 12 vivas a la vez |
| Clímax | 1 campeón + 2 Errantes | Osario Quebrado campeón | +25 % de vida por anillo de Amenaza |

Sin jugadores vivos en la sala durante `cryptIdleResetSeconds` la oleada se reinicia. Las criaturas de la Cripta no sueltan
botín propio, ni Jirón ni Núcleo, y los Errantes no dan XP: la recompensa es el cofre final (5–7 tiradas: bloque de diamante,
manzana dorada encantada, restos de netherita, bloque de esmeralda, fragmentos de alma, Corazón de campeón, Cupón de armería,
Emblema de maestría y frascos de XP). Sin Embrión del Umbral, sin Cráneo y sin llaves: es botín y lore, no poder nuevo.

# Sala de pruebas del Templo hondo (V70)

Piso 2: dos oleadas de zombis y esqueletos sin botín, de **4 y 6** criaturas (+2 por jugador adicional, ×(1 + 0,25 × anillo),
×`cryptWaveSizePercent`; tope 12 vivas). Se mantienen siempre por debajo de las de la Cripta (5 / 7 / 9), que es el final
opcional con llave: el orden de dificultad previsto es Autómata (jefe) < sala de pruebas < Custodio < Cripta. Cifras sin validar en partida;
si resultan triviales, subir primero `cryptWaveSizePercent` (afecta a ambas) antes de tocar las bases.

# Reforja y Templado (v48)

| Operación | Trofeo | Fragmentos de alma |
|---|---|---:|
| Aplicar o cambiar un afijo en la Mesa del gremio | 1 Esencia de élite | 8 |
| Templado I en la Hoguera | 1 Corazón de campeón | 12 |
| Templado II en la Hoguera | 2 Corazones de campeón | 16 |

**Reserva** reduce el coste de activas equipadas en 2/4/6 % tras Maestría, según el rango 0/I/II.
Requiere sostener el arma del rol de la activa en la mano principal. El coste previo de 1 o más
tiene un mínimo de 1. Los costes inferiores a 1 conservan su valor.

**Impulso** incrementa la carga de recurso del golpe de hoja o disparo de foco en 5/10/15 %.
Ante un impacto válido contra un enemigo, la ganancia de 3 pasa a 3,15/3,30/3,45 antes del
tope del recurso. Los dos afijos son excluyentes y cambiar de afijo conserva el rango.

# Eclipse (v34)

| Elemento | Valor por defecto | Notas |
|---|---|---|
| Frecuencia | Cada 10 días, desde el día 10 | De 6:00 a 18:00 (10 min reales) |
| Oleada (v47) | 4 criaturas (Penumbra) / 8 (Totalidad) por jugador cada 30 s | Solicitudes acotadas por espacio y presupuesto; Retirada sin refuerzos |
| Persecución (v52) | 48 bloques y 6 s de memoria | Revisión una vez por segundo por criatura, repartida entre ticks. Conserva la presa visible y prueba hasta cuatro candidatos nuevos por revisión. El objetivo debe seguir vivo, elegible y en alcance |
| Población (v47) | 12 por jugador próximo, 24 por zona y 128 cargadas en el Mundo Normal | Área de 48 bloques; presupuesto compartido con o sin grupo y orden rotativo. Cargar criaturas previas por encima del límite bloquea nuevas apariciones |
| Criaturas | Vida y daño ×1,5 | Antes del escalado de élite (×2/×4 de vida) |
| Élites / campeones | 50 % / 10 % fuera de las garantías | Una élite por oleada y, en Totalidad, un campeón primero, si sus probabilidades son positivas y hay presupuesto/espacio. Las unidades restantes mantienen la tirada anterior |
| Equipo visible (v47) | Completo en élites: malla en Penumbra, hierro en Totalidad; campeones de diamante | Usa zombis/esqueletos. Irrompible y no se suelta; las unidades normales conservan 35 % por pieza. Interruptor de configuración para volver al equipo aleatorio |
| Heraldo | Campeón esqueleto wither con armadura de netherita | Vida ×(1 + 0,5 por jugador extra), máx. ×4; fases y golpe de área de la v33 |
| Fragmentos | Élite 1, campeón 3, Heraldo 8, normal 10 % → 1 | — |
| Núcleo del eclipse | +0,5 de daño en un arma de evolución | Cuenta para el tope de 3 núcleos por arma |
| Superviviente | 300 XP de rol principal y 200 de Combate | Solo si no mueres durante el evento |

El asalto aumenta la frecuencia efectiva de bajas élite/campeón y, por tanto, sus recompensas normales;
no aumenta la recompensa individual ni los multiplicadores base. Los límites y mínimos son configurables.
El Heraldo cuenta en el tope global y, si está justo lleno, sustituye una unidad ordinaria sin soltar botín;
no sustituye otros Heraldos. Si no hay espacio seguro o todos los huecos están ocupados por Heraldos,
no se fuerza una aparición. El límite no borra criaturas guardadas al volver a cargar sus chunks.

«Morir es fácil» por diseño (decisión del autor). Para suavizarlo en un servidor: bajar
`eclipseMobDamageMultiplier`, `eclipseEliteChance` o `eclipseMaxMobsPerPlayer`.

**v41.2 — criaturas más fuertes** (`event/StrongEventRules`, configurable):

| Fase | Criaturas (pesos) | Vida y daño | Armadura |
|---|---|---|---|
| Penumbra | zombi 25, esqueleto 25, araña 15, creeper 15, vindicador 10, bruja 10 (las de siempre) | ×1,5 (sin cambio) | +4 puntos; piezas de malla (35 % c/u) |
| Totalidad | zombi 20, esqueleto 15, araña 10, creeper 10, vindicador 20, bruja 10, **esqueleto wither 15** | ×1,5 × 1,25 = ×1,875 | +4 puntos; piezas de hierro (35 % c/u); +25 % resistencia al empuje |
| Campeones | — | escalado de campeón | piezas de diamante |

Efecto de balance: en la Totalidad las criaturas resisten ≈ +25 % más y la armadura (+4, ≈ 14 % menos daño
recibido sin contar las piezas) alarga los combates. Para volver a la v41: `eclipseTotalityBonus = 0`,
`eclipseMobArmor = 0`, `eclipseArmorChance = 0`; desde v47, también `eclipseGuaranteedEliteArmor = false`.

# Eventos rotativos (v41)

| Evento | Horario | Amenaza | Recompensa |
|---|---|---|---|
| Eclipse | 6:00–18:00 | Ver «Eclipse (v34)» | Fragmentos y Núcleo del Eclipse; XP de superviviente |
| Niebla de almas | 18:00–6:00 | Oleadas de 2 por jugador cada 30 s (solo no muertos a pie según el clima del bioma: templado 40 % zombi, 20 % zombi aldeano, 40 % esqueleto; agua 50 % ahogado, 20 % esqueleto pantanoso, 15 % zombi, 15 % esqueleto; cálido 50 % momia; frío 50 % errante — `event/SoulFogRules`); 15 % élites; tope = mitad del del Eclipse | 1 Fragmento de alma por criatura (25 %: 2) |
| Lluvia de brasas | 6:00–18:00 | Meteoritos cerca de cada jugador (≈ uno cada 25 s), sin romper bloques. v41.2: pequeño 70 % (potencia 1,5, aviso 2 s), grande 25 % (potencia 3, aviso 3 s, magma temporal radio 1) y enorme 5 % (potencia 4,5, aviso 4 s, magma radio 2); los grandes caen a 14–32 bloques del jugador. Criaturas del Nether con probabilidad 50 % (25 % en los pequeños): 1/2/3 según tamaño — pequeño: cubo de magma 70 %, blaze 30 %; grande: magma 35 %, blaze 35 %, piglin bruto 15 %, hoglin 15 %; enorme: blaze 30 %, esqueleto wither 25 %, piglin bruto 25 %, hoglin 20 % (25 % élites). Tope por zona = mitad del del Eclipse | Por tirada: hierro (50 %), cobre (30 %), oro (15 %) o diamante (5 %); 1 / 3 / 6 tiradas según tamaño; en los enormes, 8 % de chatarra de netherita por tirada |

Mismo calendario que antes (cada 10 días): la frecuencia total de eventos no cambia, pero el Eclipse pasa a ser
uno de cada tres eventos de media.

**Errante Velado (v65).** Recibe el 10 % de las tiradas de aparición de Niebla de almas. Conserva 26 de vida,
6 de daño base y el afijo Gigante (+35 % de escala cuando corresponda). El Rasgado cubre un sector horizontal de
120° y 1,75 bloques de radio a escala base, independiente de la caja corporal. El barrido solo se resuelve al
tick 10 y aplica Debilidad I durante 40 ticks si inflige daño a un objetivo que sobrevive. Una muerte válida
atribuida a un jugador durante la sesión activa permite una tirada del 85 % para un Jirón. La retirada por cierre
del evento se reparte entre 1 y 6 segundos y no genera experiencia ni botín.
La preparación se cancela si cambia el objetivo antes de emitir el aviso del tick 6; después conserva la dirección.
El aviso añade once partículas al contorno de 120° y radio 1,75, escalado para Gigante. La reacción al daño
pausa la navegación durante sus nueve ticks y permite conservar el retroceso físico.
El Errante pertenece a `minecraft:undead`: Heraldo de la Muerte bloquea su selección de objetivo.
Hereda además Castigo, inversión de curación/daño instantáneos, inmunidad a veneno/regeneración,
respiración bajo el agua y la selección de aliados del Wither mediante las etiquetas vanilla.

# Grupos (v29)

- Máximo de cinco integrantes, contando al líder. La invitación caduca tras 1200 ticks (60 s).
- En muertes que dan XP de Combate o Tiro con arco, el líder fija la fracción compartida del 0 al 50 % en pasos
  de cinco. El atacante conserva el 100 % del importe ya reducido por rendimiento decreciente; cada otro integrante
  conectado recibe además la fracción elegida. Esa XP adicional no vuelve a entrar en el reparto.
- La bonificación adicional usa el número de integrantes conectados: `min(tope, (miembros − 1) × 0,05)`, con
  máximo por defecto de 20 %. Se aplica a la XP de combate (Combate y Tiro con arco) y de rol de cada miembro
  conectado, incluido quien obtuvo la baja. No afecta a otras habilidades ni fuentes de XP.
- La XP de rol de combate se calcula después del multiplicador del rol principal/secundario y de especialización.
  Los demás miembros reciben la misma fracción para ese rol aunque no lo tengan activo. Se respeta su modo de
  juego y el tope de nivel del rol.
- El fuego amigo está desactivado inicialmente. El líder puede habilitarlo; el servidor bloquea ataques directos,
  proyectiles y habilidades entre integrantes mediante la regla de aliados de `Targeting`.
- El apoyo con objetivos de jugadores cercanos conserva su radio y limita los objetivos al grupo cuando el lanzador
  pertenece a uno. Sin grupo, mantiene los objetivos anteriores.
- El Heraldo del Eclipse usa el tamaño del grupo persistente para escalar su vida y aparece una sola vez por grupo.
  Los grupos que no existen siguen agrupándose por cercanía de 64 bloques.

Efecto de balance a vigilar: compartir XP de rol permite que integrantes avancen el rol del atacante aunque no lo
tengan activo; es el comportamiento deliberado de la XP compartida. El rendimiento decreciente se calcula antes
del reparto para que las bajas repetidas no eludan el límite.

# Alquimia (v42)

| Poción | Efecto inicial | Duración bebible |
|---|---|---|
| Maná | +4 de energía por segundo, como máximo la energía máxima actual de `AbilityManager` | 10 s |
| Frenesí | +15 % de la velocidad de ataque base, con un único identificador de atributo | 60 s |
| Velo del eclipse | Daño ×0,80 si el atacante es una criatura marcada `aptitudes.eclipse` o `aptitudes.world_event`, incluidos sus proyectiles | 90 s |
| Vigor del bosque | Regeneración I (1 de vida cada 50 ticks), Saturación I instantánea (+1 de alimento y +2 de saturación, con los topes vanilla) | 30 s de regeneración |

Los tres efectos propios tienen potencia fija incluso si un comando les da un amplificador mayor.
Maná usa el reloj de la entidad: renovar la duración no fuerza un pulso de recuperación. No concede XP.
Frenesí solo cambia velocidad de ataque; no modifica daño ni el tope global `maxDamageMultiplier`.
El Velo no protege de jugadores, criaturas sin marca, caídas ni meteoritos sin atacante criatura.
Las reducciones existentes siguen aplicándose; el Velo por sí solo nunca da inmunidad.
Regeneración y Saturación conservan sus reglas vanilla, incluidos sus límites de vida y hambre.

Una dosis nueva usa la combinación de efectos vanilla (duración/potencia mayor, sin sumar modificadores).
Leche, caducidad y muerte retiran los efectos; duración y atributos se guardan por el mecanismo vanilla
al desconectar o reiniciar. No hay un attachment nuevo ni `copyOnDeath` para las pociones.
Las versiones arrojadizas, persistentes y flechas conservan la reducción de duración y aplicación de área
vanilla; pueden beneficiar a otras entidades, incluidos aliados o criaturas ajenas al grupo.

Se extrae 1 pétalo por saquito, consumiéndolo en la Mesa del gremio desde v49. Se conservan los
ingredientes y el uso medicinal del saquito. No se registran variantes prolongadas ni de potencia II.
Herbolista principal o secundario: velocidad ×1,5 (unos 13,35 s en lugar de 20 s) y duración ×1,5.
La ayuda cercana requiere 8 bloques; quien abrió realmente el soporte tiene prioridad hasta 32 bloques.
En ambos casos debe seguir conectado, vivo, en ese mundo y con el rol activo. No cuenta en creativo ni
espectador, incluso con `awardXpInCreative`. El propietario se guarda en el soporte, pero no evita que
otro Herbolista lo use y asuma la prioridad al abrirlo. Si no está disponible se elige al más cercano.
Dos Herbolistas no suman bonificaciones ni duplican la XP. No hay reparto de esta XP al grupo.

La duración se calcula desde los efectos de la receta original (no desde una duración ya ampliada),
con máximo 24 000 ticks; el amplificador no cambia y los instantáneos no se repiten. Se conserva el
identificador de poción para poder seguir destilando. Los efectos ampliados usan componentes vanilla
y se combinan por duración máxima, no por suma. El tooltip los presenta una sola vez. La elaboración
siguiente crea una poción nueva desde el registro vanilla y no arrastra la ampliación anterior.

XP: una concesión al terminar una operación real que produzca pociones con efectos, tanto de Aptitudes
como vanilla. Nada por abrir, recoger, introducir una poción ya hecha ni elaborar pociones sin efectos.
Por defecto, para el evento n en cinco minutos: `floor(4 × min(1, 3/n))`; desde el evento 13 da cero,
con un máximo de 25 XP base por ventana (antes del multiplicador de rol secundario/especialización).
La ventana empieza en la primera elaboración y se guarda en `alchemy_xp` con `copyOnDeath`.
Cambiar de soporte/rol, morir, reconectar o reiniciar no la borra; los comandos de XP no la alimentan.
Se conserva el consumo y cancelación vanilla. Un chunk descargado no se acelera ni fuerza su carga.

# Contratos del gremio (v30)

| Tipo | Objetivo por dificultad (s = 1 Fácil … 5 Legendario) | Desde |
|---|---|---|
| Caza (zombi, esqueleto, creeper, araña, enderman) | 6 + 4·s (+0–2) | Fácil |
| Entrega (hierro, trigo, zanahoria, bacalao, salmón, patata) | 16·s objetos, de golpe | Fácil |
| Pesca | 3 + 2·s (+0–2) | Fácil |
| Oficio (XP de una habilidad) | 150·s | Fácil |
| Encantamiento | 1 + s | Normal |
| Forja (equipo no apilable fabricado en la Mesa del gremio, salvo el grimorio) | 1 (2 en Élite y Legendario) | Normal |
| Evento (sobrevivir) | 1 | Difícil |
| Jefe | 1 | Legendario |

Recompensas: 2 + 2·s esmeraldas (+6 los de Jefe), 15 + 10·s XP de rol, +10 + 10·s reputación; Élite y
Legendario dan además Fragmentos de alma (1 + s/2), y a veces un vale de armería (Élite, 1/3) o un emblema de
maestría (Legendario, 1/4). Activos: 2 (3 desde Veterano, 300 de reputación).

### ECO-2: entrega de sobrantes, ficha de expedición y Damnorath (aprobado por el autor, sin probar en partida)

| Sistema | Valor |
|---|---|
| Entrega de sobrante (Difícil, Élite y Legendario) | 1 de: núcleo de torre, santuario, campamento o eclipse, Emblema de maestría, Plantilla de ascensión, Vale de armería, Cráneo del Gran Osario |
| Pago | 10 esmeraldas y 6 fragmentos de alma fijos, sin bonus de rango, vale ni emblema; XP de rol 15 + 10·s y reputación 10 + 10·s |
| Ficha de expedición | 1 brújula + 2 fragmentos de alma + 2 papeles, en la Mesa del gremio |
| Damnorath | 1 garantizado por cofre de diamante del Custodio (reserva propia) |

Al salir de la reserva ponderada del cofre, el resto de sus premios suben ligeramente (peso total 47 → 46).

## v65 — Trance, mancha, expediciones, afijos, fase 3 de jefes y Escorificador

Valores provisionales. Cada uno puede cambiarse con la opción indicada en `docs/CONFIGURATION.md`; los que no tienen
opción están en el código.

| Sistema | Valor | Motivo | Estado |
|---|---|---|---|
| Trance | sintonía 100; +5 crítico, +8 habilidad; 6 s; +10 % daño | Ritmo más lento: la versión anterior resultó demasiado fácil (decisión del autor) | Provisional, validar |
| Crítico (trance) | caer sin tocar el suelo y sin correr | Aproximación de la condición de crítico de Minecraft | Provisional |
| Mancha de XP | pierde 25 %; el resto se suma a la nueva mancha | Cambio de balance aprobado en el plan (F3) | Aprobado, validar |
| Expedición | 4 módulos; zona 48 bloques; 15 min; 8 esmeraldas y 2 fragmentos | Desafío de 10–20 min del plan (F5) | Provisional |
| Expedición (metas) | combate 10, puzle 5, élite 1, evento 1, jefe 1 | Una acción por módulo dentro de la zona | Provisional |
| Modificadores | 2 por expedición: niebla (lentitud I), lluvia de brasas (fuego 2 s), oleada élite (Fuerza I a élites de la zona), hambre (Hambre I), jefe aturdido (+20 % a jefes de la zona), botín abundante (x2) | El catálogo del plan no definía efectos; «cura reducida» pasa a «hambre» porque es aplicable | Provisional, validar |
| Afijo Espinoso | devuelve 15 % del daño recibido | Afijo nuevo de élite | Provisional |
| Afijo Abrasador | prende fuego al jugador 3 s al golpear | Afijo nuevo de élite | Provisional |
| Afijos de élite | 11 en vez de 9 | Con más afijos, cada uno aparece con menos frecuencia | Revisar equilibrio |
| Guardián, fase 3 | `volley` 30 t y `dive` 50 t de enfriamiento (antes 50 y 80) | Ataques más rápidos en la fase final | Provisional |
| Escorificador de Hierro | 40 de vida, 8 de daño, velocidad 0,21; aparece en el Nether (peso 6, grupos de 1–2) y en la Lluvia de brasas (peso 10 de 100; los piglins zombis bajan de 25 a 15) | Decisión del autor: vuelve a entrar en el Nether y en la Lluvia de brasas | Provisional, validar |
| Tablón por niveles | esmeraldas + reputación de nivel × (2 + dificultad); fragmentos y vales más probables en Oficial y Veterano | Recompensa que crece con el nivel (pedido del autor) | Provisional, validar |
| Encargos nuevos | Caza en el Nether 4 + 4×dificultad; criaturas nuevas 1 + dificultad; expedición 1 (solo Élite y Legendario) | Encargos que usan los sistemas nuevos de v65 | Provisional, validar |
| Autómata, fase 3 | `orb` dos esferas en abanico de 8°; `beam` cono de 60° | La especificación pedía dos esferas seguidas y barrido de 60°; sin cola de disparos se usa abanico | Provisional |

## Arenas de jefe (v60)

El muro ocupa hasta tres bloques de altura en el perímetro de las tres estructuras nuevas.
En la torre cubre también la salida de la escalera tras dejar paso al jugador. Se activa si
el jefe sigue en su sala y hay un jugador vivo en Supervivencia o Aventura dentro.
Si un hueco está ocupado por un jugador o por el jefe, o contiene un bloque que no cierra
la entrada, se aplaza el cierre. El Heraldo conserva su encuentro exterior.

## Mejora de frascos (v60)

Cada mejora añade una carga y conserva los usos ya gastados. Estus mantiene Regeneración I durante
3 s. Éter calcula la recuperación sobre el maná máximo del usuario y se detiene al llenarlo.

| Rango | Cargas | Estus, puntos de vida | Éter, maná máximo | Coste para subir |
|---:|---:|---:|---:|---|
| 0 | 5 | 8 | 40 % | — |
| I | 6 | 10 | 50 % | 1 núcleo de jefe y 8 Fragmentos de alma |
| II | 7 | 12 | 60 % | 1 núcleo de jefe y 16 Fragmentos de alma |
| III | 8 | 14 | 70 % | 1 núcleo de jefe y 24 Fragmentos de alma |

El límite de compra por defecto es II. Descansar en la Hoguera rellena la capacidad del objeto.

## v67 (F2) — Habilidades nuevas del Bersérker

Valores con `extraSkillDamageScale` = 1. «Rango» es el rango efectivo (con evolución, Maestría y recurso puede pasar
del máximo del árbol; las fórmulas siguen la misma recta). Referencia de poder: por debajo de Terremoto (10 + 1,5 por
rango) y de la definitiva.

| Nodo | Coste | Cifras |
|---|---|---|
| N1 Cicatrices | — | Golpe > 15 % de la vida máxima → 1 cicatriz 20 s; −3 % de daño por cicatriz; máx. 2 + rango |
| N2 Sangre hirviente | — | Bajo el 50 % de vida: fuego 1 + rango s |
| N3 Hacha arrojadiza | 25 maná, 14 s | 3,5 + 1,5·rango (16 bloques, atraviesa); sangrado 1/s durante 4 s |
| N4 Cadena de sangre | 30 maná, 18 s | 12 bloques; siguiente golpe en 3 s: +25 % + 25 %·rango |
| N5 Rugido intimidante | — | Atacante a ≤ 4 bloques: Debilidad I/II 3 s; una vez cada 5 s por enemigo |
| N6 Tajos desgarradores | 45 maná, 30 s | 3 tajos (2 + 0,5·rango); sangrado (1 + 0,5·rango)/s por carga, 5 s, máx. 3 cargas |
| N7 Juramento de sangre | — | Furia: −10 % de la vida actual, ×1,5 de duración, robo de vida 15 % mientras dura |
| N8 Avatar de la guerra | 60 maná, 45 s | (6 + 4·rango) s: +20 % de tamaño, +30 % de daño, inmune a empuje y Lentitud; después Debilidad I 5 s |
| N9 Eco de batalla | — | Tras Torbellino o Tajo sísmico, siguiente golpe en 3 s: onda frontal de 4 bloques, 2 + 2·rango |
| N10 Ragnarök | 80 maná, 90 s | Salto de hasta 16 bloques; fisura de 10 bloques: 14 de daño y suelo ardiendo 4 s |

Riesgos que vigilar en partida: el sangrado acumulado de Tajos (6/s con 3 cargas en rango 2) y Avatar junto a Furia y
el Juramento (multiplicadores que se suman, limitados por `maxDamageMultiplier`).

## v67 (F7) — Habilidades nuevas de Bardo, Brujo abisal y Domador

Valores con `extraSkillDamageScale` = 1 (cifras y costes en `docs/V67_F7_DISENO.md`). La escala solo multiplica el daño
directo de las activas y de los efectos que hacen daño; no cambia curaciones, esperas ni porcentajes.

**Riesgos que vigilar en partida:**

| Rol | Riesgo | Freno actual |
|---|---|---|
| Bardo | Armonía de grupo reduce el daño de todo el grupo (−3 / 6 / 9 %) | Solo dentro de 8 bloques y con el bardo presente; no se suma entre bardos |
| Bardo | Estribillo pegadizo encadena habilidades baratas | Solo una vez tras cada canción; el descuento no se rearma con la propia habilidad descontada |
| Bardo | Marcha de victoria + Contrapunto + Gran final apilan Fuerza y daño | Esperas de 45–90 s; `maxDamageMultiplier` |
| Brujo | Desesperación hace gratis los hechizos a poca vida | 5 s, una vez cada 90 s |
| Brujo | Forma demoníaca + Ansia de alma + Sed de maldiciones apilan daño mágico | `maxDamageMultiplier`; Forma dura 8–10 s |
| Brujo | Cosecha oscura encadena explosiones | Una explosión por muerte; no se encadena con sus propias muertes |
| Domador | Furia animal y Llamada del rey vuelven muy fuertes a las mascotas | Esperas de 45–90 s; dependen de tener mascotas cerca |
| Domador | Convocar a la manada teletransporta mascotas a tu lado | Solo las tuyas, vivas y a 32 bloques |

## v67 (F6) — Habilidades nuevas de Cambiaformas, Mago pistolero, Invocador de armas y Cazador

Valores con `extraSkillDamageScale` = 1 (cifras y costes en `docs/V67_F6_DISENO.md`). La escala solo multiplica el daño
directo de las activas y de los efectos que hacen daño; no cambia curaciones, esperas ni porcentajes.

**Riesgos que vigilar en partida:**

| Rol | Riesgo | Freno actual |
|---|---|---|
| Cambiaformas | Furia de la bestia + Presa fácil + Instinto apilan daño | `maxDamageMultiplier`; Furia dura 8–10 s; Presa fácil se gasta con el primer golpe |
| Cambiaformas | Cambio relámpago permite cambiar de forma sin coste de transformación | Espera de 20 s |
| Pistolero | Ejecución mata a los enemigos bajo el 25 % de vida | No afecta a jefes; espera de 90 s |
| Pistolero | Doble pistola + Pulso de tirador + Manos firmes apilan daño a distancia | `maxDamageMultiplier`; Doble pistola dura 8–10 s |
| Invocador | Juicio de acero con muchas espadas (5 + las flotantes) | 6 de daño por espada; espera de 90 s |
| Invocador | Armería viva + Eco de acero casi no gastan espadas | 8–10 s; Eco de acero solo actúa sobre el 30–50 % de los golpes |
| Cazador | Vista de halcón + Marca + La cacería apilan daño contra una presa | `maxDamageMultiplier`; la vista dura 8–10 s |
| Cazador | Trampero experto duplica la duración de las trampas | Solo duran 30 s base |

## v67 (F5) — Habilidades nuevas de Druida, Mercader táctico, Monje y Chamán

Valores con `extraSkillDamageScale` = 1 (cifras y costes en `docs/V67_F5_DISENO.md`). La escala solo multiplica el daño
directo de las activas y de los efectos que hacen daño; no cambia curaciones, esperas ni porcentajes.

**Riesgos que vigilar en partida:**

| Rol | Riesgo | Freno actual |
|---|---|---|
| Druida | Rebrote + Letargo + Roble firme + Forma de huargo lo hacen muy duro | Esperas de 25–90 s; Letargo solo una vez cada 90 s y no salva golpes mortales |
| Druida | Despertar del bosque cura al grupo e inmoviliza | 6 s, espera de 90 s |
| Mercader | Monedero + Dividendos generan esmeraldas casi sin gasto | Dividendos topa en 64 y exige un mínimo; Monedero solo actúa si hay esmeraldas |
| Mercader | Crédito permite lanzar sin esmeraldas | Cuesta 5–10 de maná por esmeralda que falta |
| Mercader | Inversión devuelve el 30 % del maná gastado | 10–14 s y espera de 45 s |
| Monje | Manos vacías + Combinación + Postura del tigre apilan daño | `maxDamageMultiplier`; Postura dura 8–10 s |
| Monje | Cuerpo sereno acelera el ataque sin recibir daño | Se pierde al recibir un golpe |
| Chamán | Cambio de marea + Armonía + Forma elemental acumulan daño | `maxDamageMultiplier`; Armonía exige 3 elementos en 10 s |
| Chamán | Fusión estable + Reacción en cadena mejoran el Estallido | Solo cuando el Estallido activa una fusión |

## v67 (F4) — Habilidades nuevas de Lancero, Espadachín, Paladín y Nigromante

Valores con `extraSkillDamageScale` = 1 (cifras y costes en `docs/V67_F4_DISENO.md`). La escala solo multiplica el daño
directo de las activas y de los efectos que hacen daño; no cambia curaciones, esperas ni porcentajes.

**Riesgos que vigilar en partida:**

| Rol | Riesgo | Freno actual |
|---|---|---|
| Espadachín | Voluntad de acero evita una muerte | Una vez cada 120 s por jugador; solo 1 de vida y Resistencia IV 3 s |
| Espadachín | Estado de flujo recorta esperas con cada golpe | Solo las activas del Espadachín, 0,5 s por golpe y 8–10 s de duración |
| Espadachín | Filo penetrante + Racha + Duelo + Desenvainado apilan daño | `maxDamageMultiplier`; Filo penetrante topa en +30 % |
| Lancero | Primer contacto + Lanza ancestral + Mantener la distancia + Punta clavada | `maxDamageMultiplier`; Lanza ancestral solo dura 8–10 s |
| Paladín | Vínculo de escudo + Fe contra la oscuridad reducen mucho el daño del grupo | −10 % (no se acumula entre paladines); Fe solo vs. no-muertos |
| Paladín | Ira justa convierte el daño recibido en daño | Se consume al golpear; tope +30 / 50 % |
| Nigromante | Vínculo de huesos + Escudo de hueso + Resurgir | Resurgir una vez cada 60 s; el vínculo pasa solo el 15–25 % |
| Nigromante | Frenesí necrótico: esbirros con Fuerza II y Velocidad II | 10–14 s y espera de 45 s |

## v67 (F3) — Habilidades nuevas de Mago, Asesino, Herbolista e Ingeniero

Valores con `extraSkillDamageScale` = 1 (las cifras y los costes de cada habilidad están en `docs/V67_F3_DISENO.md`).
La escala solo multiplica el **daño directo** de las activas y de los efectos que hacen daño (rayo, granizo, mina,
dron, Tesla, langostas, Calor residual, semilla); no cambia curaciones, esperas ni porcentajes.

**Riesgos que vigilar en partida:**

| Rol | Riesgo | Freno actual |
|---|---|---|
| Mago | Concatenación + Forma de arcano puro encadenan habilidades casi gratis | Mitad de coste (no gratis); el maná cae al 20 % al acabar; Concatenación necesita 3 activas distintas |
| Mago | Plenitud arcana + Forma de arcano puro: +32 % de daño mágico a rango 3 | `maxDamageMultiplier` |
| Asesino | Velo de muerte + Noche eterna + Sombra persistente apilan multiplicadores | `maxDamageMultiplier` |
| Herbolista | Curación de grupo muy fuerte (Primavera +30 %, Floración colosal 60 % de vida) | Esperas de 45–90 s; depende de jugar en grupo |
| Ingeniero | Minas, dron y Tesla dañan sin que el jugador apunte | Daño bajo (2–10); límite de 3 minas |
| Todos | Eslabón y Cadena de montaje recortan esperas | Solo un porcentaje de lo que queda / 1–2 s por activa |
# Materiales de la Niebla de almas (T2 de la cadena narrativa; valores provisionales)

Sin playtest: los números salen del diseño del autor («probabilidad normal», Errante frecuente y Osario raro) y deben
validarse en partida. El Osario aparece menos que el Errante, así que su núcleo cuesta menos unidades.

| Elemento | Valor | Notas |
|---|---|---|
| Jirón de Velo Espectral | 85 % al matar un Errante Velado (jugador) | Sin cambios (`loot_table/entities/errante_velado.json`) |
| Núcleo del Osario | 85 % al matar un Osario Quebrado (jugador) | Mismo valor «normal». Solo si nació en la Niebla (`OsarioEntity.dropLoot`); un huevo de aparición no lo suelta |
| Ancla del Velo (Mesa del gremio, sin forma) | 3 Jirón + 2 Núcleo + 3 Fragmentos de alma + 1 diamante | 9 ingredientes, caben justos en la cuadrícula 3×3. Se consume al abrir la puerta del Custodio (T3) |

Ajustes posibles si el ritmo no es el deseado: la probabilidad se edita en la loot table (datapack) y las
cantidades en `data/aptitudes/recipe/ancla_del_velo.json`; no hay campos de configuración para esto.

# Cámaras del Templo del Custodio (T4 de la cadena narrativa; valores provisionales)

Sin playtest. El contenido lo eligió el redactor por delegación del autor y crece con el metal. Cada cofre se puede abrir una
vez por templo (cofre normal): en grupo se reparte lo que haya. La cámara de diamante da además 1 Damnorath garantizado (ECO-2).

| Cámara | Tiradas | Contenido (peso) |
|---|---|---|
| Cobre | 3–5 | bloque de cobre 1–2 (8), bloque de carbón 1–2 (6), lingote de hierro 4–8 (10), zanahoria dorada 4–8 (8), fragmento de alma 2–4 (8), frasco de experiencia 3–6 (6) |
| Hierro | 3–5 | bloque de hierro 1–2 (8), de lapislázuli 1–2 (6), de redstone 1–2 (6), manzana dorada 1–2 (5), fragmento de alma 3–5 (8), esencia de élite 1–2 (6), diamante 1–2 (4) |
| Oro | 3–5 | bloque de oro 1–2 (8), de esmeralda 1–2 (6), manzana dorada 2–3 (8), diamante 2–4 (6), fragmento de alma 4–6 (8), corazón de campeón 1 (3), esencia de élite 2–3 (6) |
| Diamante | 4–6 | bloque de diamante 1–2 (8), **manzana dorada encantada 1 (4)**, **fragmento de netherita 1–2 (4)**, bloque de esmeralda 1–3 (6), fragmento de alma 5–8 (8), corazón de campeón 1–2 (5), vale de armería 1 (3), emblema de maestría 1 (2), frasco de experiencia 8–16 (6) |

Riesgo: las manzanas encantadas y la netherita solo salen en la cámara de diamante, pero con varios templos por mundo y sin
regeneración conectada (D-33) el total es finito. Las tablas son datapack: se ajustan sin tocar código.

# Frecuencia del Templo del Custodio (T3; valor provisional)

| Elemento | Valor | Notas |
|---|---|---|
| `rarity_filter` del templo nuevo | 1 de cada 120 chunks | Antes 1 de cada 400 (templo antiguo). Decisión del autor (D-33, opción «subir la frecuencia») para tener más Damnoraths por mundo mientras la regeneración no esté conectada. Se ajusta en `data/aptitudes/worldgen/placed_feature/custodian_temple.json` |
| Terreno apto | desnivel ≤ 4 en 31×31 | Descarta parte de los intentos: en la práctica aparecen menos de los que da la cifra |

Pendiente de playtest: si aparecen demasiados o muy pocos, basta con cambiar `chance`. Un mundo de pruebas con `/locate` no
sirve (es un feature, no una estructura): hay que explorar o usar `/place feature aptitudes:custodian_temple`.

## V88 — Fortaleza de las Tres Torres

La región de 24×24 chunks no cambia; la fortaleza nueva ocupa 64 chunks exactos y solo se acepta en terreno seco con desnivel
de hasta 12 bloques en sus columnas ocupadas. Esto puede reducir mucho la frecuencia **efectiva** frente a V86; hay que medirla
en partida antes de cambiar la región o el tope. Las dos torres de vigilancia conservan el anillo de Amenaza efectivo, los
Guardianes y sus estados persistentes. El Mariscal conserva al Coloso y hasta cinco cofres personales con Plantilla de
ascensión garantizada, accesibles tras vencerlo. Los cofres distribuidos usan `three_towers_supplies` (2–4 tiradas de pan,
hierro, libros, experiencia o fragmentos de alma); no conceden equipo de evolución ni poder nuevo. El monasterio activa un
campeón opcional con las reglas habituales de élites. El botín y la dificultad requieren revisión en partida.

## V103 fase 4: Técnica, Tótem, Forma y supremas (cifras aprobadas, sin medir en partida)

| Fuente | Cifra | Freno |
|---|---|---|
| Técnica | De 10 a 18 de daño en área; Tormenta, 40 repartidos | 50 de maná, 40 s, elemento a nivel 3, `extraSkillDamageScale` |
| Tótem de Agua | 1 de salud por segundo a 6 bloques, 8 s | No ataca |
| Forma de Agua | Cura 1 al golpear y 1 cada 2 s, 8–10 s | Espera compartida: como mucho 1 por segundo |
| Forma de Tierra | Resistencia II | −15 % de velocidad; 8–10 s |
| Forma de Sombra | 15 % de esquivar criaturas | 8–10 s; se suma a otras esquivas |
| Guarda | Hasta −60 %, o −30 % en los golpes corrientes | Solo contra lo del elemento activo |
| Reacción | +30 / 45 / 60 % mágico, 5 s | Espera de 12 s (antes podía ser permanente) |
| Desintegración / Diluvio / Dualidad | 24; 24 + 32 en rayos; 18 + 10 | Espera y coste de la definitiva; elementos a nivel 2; Dualidad cura como mucho 4 por aliado y pulso |

- **Por vigilar:** Reacción, que ahora sí mejora los hechizos del Chamán (antes no, por un fallo); Tormenta contra un jefe solo; y la curación de Dualidad, ya
  con tope de 4 por aliado y pulso (antes, unos 15 por segundo en solitario contra 10 enemigos).
- El Colapso de elementos no usa el recurso del rol, y el Eco de Agua no cura durante la Forma de Agua.

## V103 fase 3: Luz y Sombra (cifras del diseño o propuestas al programar, sin medir en partida)

| Fuente | Cifra | Freno |
|---|---|---|
| Luz, nivel 2 | 1 de salud por lanzamiento a ti y a los aliados a 6 bloques | Solo con Luz activa; cuesta el maná del lanzamiento |
| Sombra, nivel 2 | +10 % por la espalda, con cualquier golpe | Solo con Sombra activa; dentro de `maxDamageMultiplier` |
| Sombra, nivel 3 | Te detectan al 60 % de la distancia normal | Solo al buscar objetivo: quien ya te persigue no te olvida |
| Llama sagrada | ×2 a no muertos | El mismo ×2 que Luz sola; añade el fuego |
| Agua bendita | 2 + r de curación y limpieza | Una vez por lanzamiento |
| Fosa | Lentitud IV y tirón al suelo, 4 pulsos en 3 bloques | Sin daño por pulso |
| Susurro | Huida de 2 s | Los jefes no huyen; gasta la carga de la mezcla |

- **Por vigilar:** Susurro repetido contra un élite, y Luz como fuente de curación del grupo.

## V103 fase 2: afinidad del Chamán (cifras aprobadas con el diseño, sin medir en partida)

| Fuente | Cifra | Freno |
|---|---|---|
| Fuego, nivel 2 | +10 % contra objetivos ardiendo, con cualquier golpe | Solo con Fuego activo; dentro de `maxDamageMultiplier` |
| Rayo, nivel 2 | 15 % de repetir la mitad del daño en otro enemigo | El salto es daño derivado: no encadena |
| Agua, nivel 2 | 1 de salud | Espera de 4 s |
| Tierra, nivel 2 | +2 de armadura | Solo en suelo natural |
| Viento, nivel 2 y 3 | +10 % de velocidad | Las dos no se suman |
| Entorno | +10 % | Se multiplica con la ventaja: hasta ×1,32 |

- El nivel no aumenta el daño base: solo da la pasiva, la utilidad y el aspecto.
- 600 puntos son al menos 600 lanzamientos con un elemento. Si resulta lento, los umbrales están en `role/AffinityRules`.

## V103 fase 1: Chamán (cifras aprobadas con el diseño, sin medir en partida)

| Regla | Valor | Dónde |
|---|---|---|
| Ventana de la mezcla | 4 s, +1 s por rango de Cambio de marea | `role/MixRules` |
| Ventaja elemental | ×1,20 contra el débil, ×0,85 contra el fuerte; una fusión usa la media de sus bases | `role/ElementTable` |
| Multiplicadores, zonas y saltos de las fusiones | ver `README.md` | `ability/FusionRules` |
| Charco de Magma / rayos de Tempestad | 1 + 0,5·r / 2 + 0,5·r por pulso, 3 pulsos (uno por segundo) | `ability/FusionRules` |
| Curación de Madera | 2 + r, una vez por lanzamiento | `ability/FusionRules` |
| Espera de Fusión estable | 15 s | `ability/FusionRules` |

- Cada objetivo recibe **un solo golpe** por lanzamiento: el daño extra de las fusiones antiguas caía en el mismo tick que el Estallido y la
  invulnerabilidad breve de Minecraft lo anulaba casi siempre.
- La mezcla no gasta más maná. Compara el Chamán con `/aptitudes telemetry` antes de cambiar cifras.
- Al lanzar sin fusión, el rol pierde los elementos con más daño directo (Magma, Cristal +30 %).
