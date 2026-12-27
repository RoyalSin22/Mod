# V103 — Chamán: elementos, evolución y mezclas (diseño aprobado; las cuatro fases en código)

Rol `ELEMENTALIST` (el Chamán). El autor aprobó el diseño completo el 2026-12-22, incluidas las cifras marcadas **[propuesta]** y los nombres
«Furia elemental» y «Marejada». Las **cuatro fases están en código** (sin probar en partida); el detalle de la fase 4 (§11) lo aprobó
el 2026-12-23. Las cifras viven en clases
puras con JUnit.

## 1. Idea

El Chamán lleva pocos elementos base y los **mezcla al vuelo**: lanza uno, cambia de elemento y el siguiente lanzamiento sale
como la fusión de los dos. Cada elemento evoluciona **con el uso** en tres niveles, en una sola línea sin ramas. El Éter no es
un elemento: es la energía (maná y Frasco de Éter).

## 2. Elementos base

| Elemento | Nivel 1 | Nivel 2 | Nivel 3 | Disponible |
|---|---|---|---|---|
| Fuego | Ascuas | Llamarada | Supernova | Desde el inicio |
| Agua | Marea | Maremoto | Océano | Desde el inicio |
| Viento | Vendaval | Tornado | Huracán | Desde el inicio |
| Rayo | Relámpago | Trueno | Tormenta | Desde el inicio |
| Tierra | Temblor | Terremoto | Gea | Desde el inicio |
| Luz | Alba | Resplandor | Sol | Nivel 40 (se elige Luz o Sombra); la otra a nivel 50 |
| Sombra | Penumbra | Eclipse | Vacío | Igual que Luz |

En pantalla, el nivel 2 de Sombra se escribe «Eclipse (Sombra)» para no confundirlo con el evento.

**Casillas:** 1 al empezar, 2 a nivel 10 y 3 a nivel 20. Luz y Sombra usan casillas propias. Cambiar un elemento ya colocado gasta un
**cambio**; se gana uno cada 5 niveles del rol. Al quitar un elemento se conserva su afinidad.

## 3. Evolución por uso

| Nivel | Afinidad **[propuesta]** | Qué da |
|---|---|---|
| 1 | 0 | Efecto base |
| 2 | 150 | Pasiva de combate |
| 3 | 600 | Técnica propia y utilidad completa fuera de combate |

- Cada lanzamiento que **daña a una criatura hostil** (o cura a un aliado herido) da 1 punto; una fusión da 0,5 a cada base.
- Rendimiento decreciente por objetivo repetido, con el mismo criterio que `logic/XpDiminishing`, para evitar granjas.
- Al subir de nivel cambian el nombre, el color, la densidad de partículas y el sonido.

| Elemento | Pasiva de combate (nivel 2) **[propuesta]** | Fuera de combate (nivel 3) **[propuesta]** |
|---|---|---|
| Fuego | Los golpes a objetivos ardiendo hacen +10 % | 20 % de fundir la mena al minarla; inmune al daño de bloques calientes |
| Agua | Curas 1 de salud al golpear mojado (espera 4 s) | Respiración bajo el agua; regeneración lenta bajo la lluvia |
| Viento | +10 % de velocidad 3 s tras lanzar | +10 % de velocidad fuera de combate; caída lenta al agacharte |
| Rayo | 15 % de saltar a otro enemigo a 4 bloques | Llamar a la lluvia una vez por día de juego |
| Tierra | +2 de armadura al pisar suelo natural | Minar piedra más rápido; los cultivos cercanos crecen algo antes |
| Luz | Los lanzamientos curan 1 a aliados a 6 bloques | Inmune a ceguera y oscuridad |
| Sombra | +10 % de daño por la espalda | Visión nocturna; las criaturas te detectan a menos distancia |

La caída lenta de Viento **no** anula el daño por completo, para no pisar la legendaria «Señor de los Cielos».

## 4. Mezcla al vuelo

1. Lanzas con el elemento A: queda «cargado» durante **4 s [propuesta]** (el Proyectil tiene 3 s de espera; con 3 s justos la ventana
   se cerraría antes de poder usarlo). «Cambio de marea» la alarga 1 s por rango.
2. Cambias a B.
3. El siguiente Proyectil, Estallido, Ráfaga o Lanza sale como la fusión A+B, y la carga se consume.

No importa el orden. Si la pareja no tiene fusión, sale el elemento B normal. El nivel de la fusión es el **menor** de sus dos bases.

| Pareja | Fusión | Efecto **[propuesta]** |
|---|---|---|
| Fuego + Tierra | Magma (Volcán a nivel 3) | Charco de lava breve: daño por tiempo |
| Fuego + Agua | Caldera | Nube de vapor: ceguera y daño leve |
| Fuego + Viento | Incendio | El fuego se propaga a 3 enemigos cercanos |
| Fuego + Rayo | Plasma | Daño alto a un objetivo, atraviesa armadura en parte |
| Agua + Viento | Hielo | Congela: lentitud fuerte |
| Agua + Tierra | Madera | Raíces que inmovilizan y te curan |
| Agua + Rayo | Descarga | Salta entre objetivos, más si están mojados |
| Viento + Tierra | Avalancha | Empuje frontal y derribo |
| Viento + Rayo | Tempestad | Zona breve con rayos |
| Tierra + Rayo | Imán | Atrae a los enemigos hacia un punto |
| Luz + Fuego | Llama sagrada | Quema con daño extra a no muertos |
| Luz + Agua | Agua bendita | Cura en área y limpia efectos negativos |
| Sombra + Tierra | Fosa | Hunde y ralentiza |
| Sombra + Viento | Susurro | Miedo breve e invisibilidad corta para ti |

**Supremas** (las lanza la definitiva; eliges una; bases a nivel 2 o más): Desintegración (Tierra + Fuego + Viento), Diluvio celeste (Agua +
Rayo + Viento) y Dualidad (Luz + Sombra). Sin ninguna disponible, la definitiva actúa como ahora.

## 5. Ventajas y entorno

Ciclo: Fuego > Viento > Rayo > Tierra > Agua > Fuego. **+20 %** contra el débil y **−15 %** contra el fuerte. Solo se aplica a criaturas con un
elemento asignado por etiqueta de datos (`data/aptitudes/tags/entity_type/element_*`) **[propuesta]**: blaze → Fuego, ahogado → Agua,
breeze → Viento, etc. El resto es neutro.

Entorno **+10 % [propuesta]**: Agua bajo la lluvia, Fuego en el Nether, Sombra de noche, Tierra bajo tierra.

## 6. Árbol: qué cambia

| Decisión | Nodos |
|---|---|
| Se mantienen | Proyectil, Estallido, Ráfaga, Aura, Lanza, Muro, Afinidad, Dominio, Muerte resonante, Eco, Armonía, Elementos desatados |
| Cambian | **Tótem** y **Forma elemental** (una versión por elemento); **Reacción** (con espera, para que no esté siempre activa); **Cambio de marea** (alarga la mezcla); **Reacción en cadena** y **Fusión estable** (con cualquier fusión; la segunda con espera propia); **Guarda** (protege según el elemento activo) |
| Nuevo | Una sola activa, **Técnica elemental**, que cambia con el elemento activo a nivel 3 (el límite es de 16 activas por rol y ya hay unas 13) |
| Cambian de nombre | «Tormenta» (Maestro) y «Tempestad I–III» (Senda), que chocan con los nombres nuevos. **Falta elegir los nombres** |
| Se retiran | Cristal, Sonido y Veneno como elementos, y el paso Fuego → Magma por rango |

El último punto corrige un fallo visto al leer el código: con Afinidad a rango 3, el Fuego se vuelve Magma antes de buscar fusiones y pierde
las tres suyas.

**Rueda de elementos:** mantener G abre la rueda; un toque corto sigue pasando al siguiente.

## 7. Mundos existentes

Los elementos se guardan por nombre (`RoleData`, lista `elements`), así que se pueden convertir al cargar.

| Guardado | Pasa a **[propuesta]** |
|---|---|
| fire, water, wind, lightning, earth | Igual |
| magma | Fuego |
| ice | Agua |
| plant | Tierra |
| light, shadow | Igual si el nivel del rol lo permite; si no, elección libre |
| void | Sombra (misma condición) |
| poison, crystal, sound | Elección libre |

Si dos se convierten en el mismo, el repetido da una elección libre. Los nodos no cambian de id y no se pierden puntos. `active_element` es un índice
dentro de esa lista: se recalcula después de convertir.

## 8. Arquitectura

| Pieza | Función |
|---|---|
| `role/ElementTable` (pura) | Datos: niveles, nombres, ciclo de ventaja, parejas y supremas |
| `role/AffinityRules` (pura) | Puntos, umbrales y rendimiento decreciente |
| `role/ElementSlotsRules` (pura) | Casillas, cambios ganados y conversión de mundos antiguos |
| `ability/ElementMix` | Carga de mezcla por jugador, en memoria, limpiada con `SessionCleanup` |
| `ability/ElementEffects`, `ElementFusions` | Efectos; las fusiones dejan de depender solo del Estallido |
| Attachment nuevo `aptitudes:element_affinity` (`copyOnDeath`) | Afinidad por nombre de elemento y cambios gastados. Aparte de `RoleData`, cuyo códec tiene ya 14 de los 16 campos posibles |
| Cliente | Rueda de elementos, indicador de mezcla y nivel en el HUD |

## 9. Fases

| Fase | Contenido | Se puede jugar |
|---|---|---|
| 1 ✔ | Tabla, casillas, conversión, mezcla al vuelo, 10 fusiones físicas, ventajas, rueda | Sí |
| 2 ✔ | Afinidad, tres niveles, pasivas, utilidad, entorno, aspecto por nivel | Sí |
| 3 ✔ | Luz y Sombra con sus cuatro fusiones | Sí |
| 4 ✔ | Técnica elemental, Tótem y Forma por elemento, reacciones, supremas | Sí |

### Decisiones tomadas al programar la fase 1

- **Cambio de marea** conserva su bonificación de daño y además alarga la ventana.
- **Fusión estable:** espera propia de 15 s.
- **Fusiones y ventaja:** media de las dos bases.
- **Criaturas por elemento:** Fuego (blaze, cubo de magma, ghast, Escorificador), Agua (ahogado, guardianes), Viento (breeze, fantasma, vex), Rayo
  (creeper, bruja), Tierra (lepisma, araña de cueva, zombi momificado, devastador, Warden).
- **Reiniciar el árbol** sigue liberando los elementos, como antes; no devuelve los cambios gastados.
- **Luz y Sombra** se conservan sin fusiones hasta la fase 3.

### Decisiones tomadas al programar la fase 2

- **Pasiva de combate:** solo la del elemento activo, para no sumar tres a la vez. **Utilidad:** la de cualquier elemento colocado.
- **Afinidad:** un punto por lanzamiento, no por golpe, aunque el daño llegue ticks después. El Estallido de Agua solo da afinidad si cura a
  otro jugador herido, y el de Viento no da ninguna, porque no hace daño. No cuentan el daño derivado, las invocaciones ni los jugadores.
- **Objetivo repetido:** 10 lanzamientos completos por criatura; después `10 / lanzamientos`, con suelo del 10 %.
- **«Golpear mojado»:** vale si lo estás tú o si lo está el enemigo.
- **Fundir la mena:** solo hierro, cobre y oro en bruto. Con Toque de seda no cambia nada; las menas de otros mods tampoco.
- **Caída de Viento:** agachado bajas más despacio y recibes la mitad del daño por caída, sin anularlo.
- **Lluvia:** agachado con el Orbe elemental, Rayo activo y a nivel 3; dura 5 minutos. Solo en el mundo normal, si no llueve ya y con
  `doWeatherCycle` activado. **Afecta a todo el servidor.**
- **Tierra, minar más rápido:** funciona con un pico en la mano, sea cual sea el bloque.
- **Entorno:** el diseño no fija ninguno para Viento ni Rayo.
- **Criaturas con tabla propia (MEC-2):** en ellas no se aplica el ciclo de ventaja, para no sumar dos bonus (`docs/MEC2_AFINIDADES.md`).
- **Luz y Sombra:** sin afinidad, niveles ni pasivas nuevas hasta la fase 3.

### Decisiones tomadas al programar la fase 3

- **Casillas:** Luz y Sombra solo se cambian entre sí; un cambio nunca mezcla los dos grupos.
- **Pasiva de Luz:** también te cura a ti; si no, no serviría jugando solo.
- **Detección de Sombra:** al 60 % de la distancia normal **[propuesta]**. Va en un mixin sobre el factor de distancia de Minecraft y no en
  `AbilityState.shouldBlockTarget`, porque esa regla también decide a quién alcanzan los golpes de los jefes. No afecta a las criaturas con IA de tipo
  Brain que no usen ese factor ni a la persecución del Eclipse, que tiene búsqueda propia.
- **Utilidad y Afinidad:** la inmunidad de Luz y la visión nocturna de Sombra ya las daban los nodos Afinidad y Dominio; a nivel 3 funcionan sin ellos. Lo
  nuevo de verdad es la detección. Si Luz se queda corta, habría que darle otra utilidad.
- **Agua bendita:** apuntada a un aliado o a un animal no hace daño. El Proyectil sigue necesitando un objetivo.
- **Susurro:** la criatura huye y no ataca a **ningún** jugador durante 2 s. Los jefes no se asustan.
- **Entorno:** el diseño no fija ninguno para Luz.

### Decisiones tomadas al programar la fase 4

- **Reacción elemental, fallo corregido:** su bonificación mágica no llegaba a los hechizos del propio Chamán, porque su daño cuenta como golpe directo. Ahora
  sí llega. Con la espera de 12 s, el efecto real frente a antes hay que medirlo en partida.
- **Tormenta:** cada rayo cae sobre el enemigo que menos ha recibido y, a igualdad, el más cercano. Contra uno solo caen los ocho (40 de daño).
- **Océano:** tú estás en el origen de la ola y también te curas.
- **Tótem de Tierra y de Sombra:** siguen disparando con el daño del rango, además de su efecto nuevo; solo Agua deja de atacar.
- **Forma de Rayo:** el salto no se encadena consigo mismo.
- **Guarda de Luz:** Minecraft aplica el veneno como daño mágico sin atacante; se reconoce porque el jugador está envenenado.
- **Supremas:** no usan `extraSkillDamageScale`, igual que las demás definitivas. Desintegración hace daño del elemento activo; Diluvio, de Agua y Rayo;
  Dualidad alterna Luz y Sombra. El rayo de Diluvio cae medio segundo después de la lluvia, para que la invulnerabilidad breve de Minecraft no lo anule.
- **Dualidad:** cura la mitad de la vida que quita de verdad, con un tope de 4 por aliado y pulso (aprobado por el autor; antes no lo tenía).
- **Efectos:** la Técnica usa partículas propias y el guion común de «explosión» de V97; el icono es provisional (un objeto del juego).

## 10. Riesgos

- **Balance:** la mezcla añade daño sin gastar más maná. Medir con `/aptitudes telemetry` antes de tocar cifras.
- **Conversión:** es el punto delicado; necesita pruebas JUnit con cada elemento antiguo y una copia de un mundo real.
- **PvP:** los efectos siguen siendo solo contra criaturas, como ahora.
- **Textos:** muchos nombres nuevos en 11 idiomas; siempre por los catálogos de `tools/lang`.

## 11. Fase 4: detalle (aprobado el 2026-12-23, en código)

Las secciones 4 y 6 fijan qué piezas hay, pero no qué hace cada una por elemento. El daño de Técnica,
Tótem y Forma pasa por `extraSkillDamageScale`, la ventaja elemental y las afinidades de MEC-2, como el resto del rol.

### Por elemento

| Elemento | Técnica (activa nueva) | Tótem (8 s, un pulso por segundo) | Forma (8 / 10 s) | Guarda (elemento activo; rango 1 / 2 / 3) |
|---|---|---|---|---|
| Fuego | **Supernova:** tras 1 s, explosión a 7 bloques: 18 de daño y 6 s ardiendo | Dispara al más cercano y lo prende (como ahora) | Inmune al fuego; quien te golpea arde 3 s | −20 / 40 / 60 % de fuego |
| Agua | **Océano:** ola frontal de 10 bloques: 10 de daño, arrastra y cura 6 a los aliados que toca | No ataca: cura 1 a los aliados a 6 bloques | Recuperas 1 de salud cada 2 s | −20 / 40 / 60 % de congelación y de magia |
| Viento | **Huracán:** 4 s a tu alrededor: 3 de daño por segundo y atrae a los enemigos | Empuja a los enemigos a 4 bloques; 1 de daño | +20 % de velocidad y salto mejorado | −10 / 20 / 30 % de proyectiles |
| Rayo | **Tormenta:** 8 rayos en 4 s, 5 de daño cada uno, repartidos entre los cercanos | Alcanza a 2 enemigos con el 60 % del daño | 25 % de que un golpe salte a otro enemigo (3 de daño) | −20 / 40 / 60 % de rayo y de explosiones |
| Tierra | **Gea:** 8 bloques: 10 de daño, inmoviliza 2 s y da Absorción II a los aliados durante 8 s | Ralentiza a los enemigos; +2 de armadura a los aliados cercanos | Resistencia II, pero −15 % de velocidad | −10 / 20 / 30 % de golpes cuerpo a cuerpo |
| Luz | **Sol:** 6 s: 3 de daño por segundo a 8 bloques (doble a no muertos) y cura 1 por segundo a los aliados | Dispara al más cercano; doble a no muertos y los marca | Tus golpes curan 1 a los aliados a 6 bloques (una vez por segundo) | −20 / 40 / 60 % de Wither y de veneno |
| Sombra | **Vacío:** zona de 5 s donde miras: 3 de daño por segundo, Ceguera y Lentitud II | Aplica Debilidad I y Ceguera breve al más cercano | 15 % de esquivar golpes de criaturas | −10 / 20 / 30 % por la espalda |

### Reglas

- **Técnica elemental:** nodo nuevo `elementalist_n11`, en Veterano: nivel 40, un rango, 50 de maná, 40 s de espera. Exige el elemento activo a nivel 3; si
  no, avisa y no gasta nada. No se mezcla ni gasta la carga. Sería la activa 14 de las 16 posibles y va al final de la lista, para no mover las
  ranuras guardadas.
- **Forma:** se queda con el elemento que tenías al lanzarla, aunque cambies después. Así se puede mezclar durante la Forma. Tus golpes
  siguen aplicando el efecto del elemento; la Resistencia I común pasa a ser solo de Tierra (Resistencia II). Con Agua, los golpes
  apagan al objetivo pero curan 1 como mucho una vez por segundo, espera que comparte con la cura de cada 2 s. El Eco de Agua, en esa
  Forma, apaga sin curar.
- **Fin de la Forma:** también termina si dejas de tener el rol de Chamán activo, y se retiran los efectos que dio.
- **Fuego con Afinidad elemental:** la Guarda de Fuego y la resistencia al fuego de la Forma no aportan nada si has aprendido Afinidad
  elemental, porque ya te da Resistencia al fuego permanente. Se deja así (decisión del autor).
- **Recurso del rol:** la Técnica, el Colapso y las supremas no usan el rango extra, así que no lo gastan. La Convergencia sí.
- **Vacío:** si apuntas a una criatura hostil a 16 bloques o menos, la zona se centra a sus pies; si no, donde termina la mirada.
- **Reacción elemental:** misma bonificación (+30 / 45 / 60 % mágico durante 5 s), con **12 s de espera** desde que se activa (se conserva al
  desconectar). Hoy basta cambiar de elemento
  cada 5 s para tenerla siempre.

### Supremas (sustituyen a la definitiva)

El elemento **activo** decide cuál sale, sin menú nuevo. Hacen falta todas sus bases colocadas y a nivel 2 o más; si no, sale la Convergencia de ahora.

| Suprema | Con qué activo sale | Efecto |
|---|---|---|
| Desintegración (Tierra + Fuego + Viento) | Cualquiera de los tres | Rayo de 24 bloques: 24 de daño a todos los que atraviesa |
| Diluvio celeste (Agua + Rayo + Viento) | Cualquiera de los tres | 8 s, 10 bloques a tu alrededor: 3 de daño por segundo y Lentitud; un rayo de 4 por segundo a un enemigo; cura 1 por segundo a los aliados |
| Dualidad (Luz + Sombra) | Luz o Sombra | 6 s: 3 de daño por segundo a 10 bloques; la mitad se reparte como curación entre los aliados. Acaba con un estallido de 10 |

Con tres casillas base solo cabe una de las dos primeras, así que nunca hay duda.

### Efectos de balance

- **Bajan:** Reacción (deja de ser permanente), Forma sin Tierra (pierde Resistencia I) y Guarda (protege de una cosa, no de tres).
- **Suben:** la definitiva con suprema y el tope del rol, que gana una activa más.
- El Tótem de Agua deja de hacer daño: cambia ataque por curación.
