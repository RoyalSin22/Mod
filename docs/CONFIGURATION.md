# Configuración de Aptitudes

Archivos (se crean en el primer arranque):

| Archivo | Lado | Contenido |
|---|---|---|
| `config/aptitudes.json` | servidor (y un jugador) | Reglas de juego: XP, atributos, roles, élites… |
| `config/aptitudes-client.json` | cliente | HUD, efectos de pantalla, números de daño |

El servidor envía al cliente las reglas que necesita (curvas de XP, costes…), así que el cliente
siempre muestra lo que valida el servidor aunque su archivo local sea distinto.

## Pantalla de configuración y tooltips (v67)

En la pantalla de configuración, pasar el ratón por el nombre de una opción muestra su descripción y su valor por
defecto, y la búsqueda también encuentra opciones por su descripción. El texto de cada opción está en los archivos de
idioma como `config.aptitudes.field.<campo>`: **toda opción editable nueva necesita su descripción en `en_us.json` y
`es_es.json` y su fila en `tools/lang/config_catalog.py` (pt/fr/de)** (la prueba `ConfigTooltipRulesTest` falla si falta) y sin signos de porcentaje; las tablas de este documento
siguen siendo la referencia con límites y notas.

**Categorías (CFG-1):** el botón «Categoría» de la pantalla (abajo a la izquierda; Mayús + clic va hacia atrás) filtra por
Progresión, Combate, Roles, Eventos, Mundo, Jefes, Interfaz o Rendimiento, y se combina con la búsqueda. La tabla está en
`config/ConfigCategoryRules`: **toda opción nueva necesita también su categoría allí** (`ConfigCategoryRulesTest` falla si falta).

**Perfiles de dificultad (CFG-1 fase 2):** el botón «Perfil…» (abajo a la derecha, solo operadores) muestra el valor actual y el de
cada perfil y, tras confirmar, el servidor aplica de una vez esas 10 opciones (las valida como cualquier edición; todo o nada). El
resto de la configuración no cambia. Normal son los valores por defecto. Cifras aprobadas por el autor (2026-12-22):

| Opción | Casual | Normal | Souls |
|---|---:|---:|---:|
| `xpBase` | 14 | 20 | 26 |
| `roleXpBase` | 22 | 30 | 38 |
| `soulStainLossPercent` | 0 | 25 | 50 |
| `eliteChance` | 0,04 | 0,08 | 0,12 |
| `eclipseMobHealthMultiplier` | 1,2 | 1,5 | 2,0 |
| `eclipseMobDamageMultiplier` | 1,2 | 1,5 | 2,0 |
| `threatHealthPerRing` | 0,15 | 0,25 | 0,40 |
| `threatDamagePerRing` | 0,08 | 0,15 | 0,20 |
| `parryLateTicks` | 6 | 4 | 2 |
| `allowSelfRespec` | sí | no | no |

## Asalto del Eclipse (v47)

| Campo del servidor | Defecto | Límites | Descripción |
|---|---:|---:|---|
| `eclipsePenumbraWaveSize` | 4 | [0, 16] | Refuerzos solicitados por jugador en Penumbra; cero desactiva las oleadas de esta fase. |
| `eclipseTotalityWaveSize` | 8 | [0, 24] | Refuerzos por jugador en Totalidad; cero desactiva las oleadas de esta fase. |
| `eclipseZoneMobCap` | 24 | [0, 160] | Tope local adicional de criaturas del Eclipse en el área de 48 bloques de cada jugador. Se comparte entre jugadores próximos, con o sin grupo; cero impide nuevos refuerzos. |
| `eclipseWorldMobCap` | 128 | [0, 512] | Tope para apariciones nuevas contando criaturas del Eclipse cargadas en el Mundo Normal, incluidos Heraldos. Si está justo lleno, un Heraldo puede sustituir una unidad ordinaria sin botín; cero impide también Heraldos nuevos. |
| `eclipseMinElitesPerWave` | 1 | [0, 4] | Primeras unidades élite garantizadas por jugador y oleada, después de los campeones. Solo si `eclipseEliteChance > 0`, cabe la criatura y queda presupuesto. Cero conserva la tirada aleatoria. |
| `eclipseMinChampionsTotality` | 1 | [0, 2] | Campeones garantizados al comienzo de cada oleada de Totalidad, si `eclipseChampionChance > 0` y queda espacio/presupuesto. Cero conserva la tirada aleatoria. |
| `eclipseGuaranteedEliteArmor` | true | booleano | Élites/campeones de oleadas con cuerpo de zombi/esqueleto y equipo completo visible (malla/hierro por fase; campeones, diamante), irrompible y sin soltarlo. Con false se conservan tipos y probabilidad de equipo anteriores. |

Las opciones existentes no cambian de valor: intervalo 30 s, tope 12 por jugador, vida/daño ×1,5,
élite 0,5, campeón 0,1, armadura 4, probabilidad de piezas normales 0,35 y bonus de Totalidad 0,25.
Fuera de las unidades garantizadas se conservan las tiradas de grado. `eclipseArmorChance = 0` solo
desactiva equipo aleatorio; para desactivar también el equipo garantizado usa su interruptor.
Los enteros nuevos pasan por `validated(...)`: negativos inválidos recuperan el defecto y los demás
se acotan al rango indicado. Se pueden editar por la pantalla existente con validación del servidor.

No se fuerzan chunks. Al cargar o reiniciar se cuentan las criaturas existentes antes de generar otras;
si cargar criaturas guardadas supera un límite, se suspenden las nuevas apariciones, sin borrar las antiguas.
Las probabilidades, tamaños y presupuestos se vuelven a acotar en las reglas puras.

## Templos (v64)

V89 no añade campos: la región del Custodio sigue siendo 32×32 chunks; el nuevo plano de 112×112 solo se acepta en desierto/badlands, con desnivel ≤4, sin fluidos preexistentes y lejos de candidatos de pirámide. `cryptEnabled` conserva la cripta opcional, y `lifeVesselMax` conserva el límite de Vasos. Los templos ya generados conservan su distribución.

Los chunks nuevos intentan generar el **Templo del Custodio** (`aptitudes:custodian_temple`, 112×112 y tres niveles), con un candidato por región de 32×32 chunks, sujeto a los filtros de terreno y bioma descritos arriba. La frecuencia real aún no está medida. Los templos antiguos ya generados siguen funcionando. La cuadrícula está en `data/aptitudes/worldgen/placed_feature/`.

| Campo | Defecto | Dominio | Descripción |
|---|---:|---|---|
| `lifeVesselMax` | 5 | 0–20 | Vasos de vida que cuentan por jugador (+1 corazón cada uno). 0 desactiva su uso. Si se rebaja, los vasos ya usados se conservan pero solo cuentan hasta el nuevo tope. |
| `custodioHealthBonus` | 0 | 0–200 | MOB-1: vida extra del Custodio de las Cuatro Llaves, en porcentaje de su vida base (80). Se aplica al aparecer; los Custodios que ya existen no cambian. El guardián del templo suma después su bono por anillo. |
| `mobTactics` | true | — | IA-2: los mobs del marco de ataques avisados (Custodio y Escorificador) rodean al jugador mientras esperan turno, lo flanquean si otro ya lo ataca y el Custodio guarda 4,5–7,5 bloques cuando tiene listo el Sello. Desactivada, van derechos a por el jugador como en IA-1. Diseño en `docs/IA2_TACTICA.md`. |
| `mobPosture` | true | — | MEC-1: el Osario Quebrado, el Errante Velado, el Custodio y el Escorificador tienen postura. Cada golpe de un jugador quita tanta como el daño, el doble en su punto débil (que además hace +25 % de daño, dentro de `maxDamageMultiplier`). Al vaciarse quedan aturdidos 2 s, con el golpe de gracia de la parada, y 8 s inmunes. Los élites y campeones conservan su propia postura. Diseño en `docs/MEC1_POSTURA.md`. |
| `elementAffinities` | true | — | MEC-2: el Custodio, el Escorificador, el Osario, el Errante, el Gran Osario, el Coloso, el Guardián y el Autómata reciben +25 % de daño de sus elementos débiles y −25 % de los que resisten; contra ellos no se aplica el ciclo de ventaja de V103 (proyectil, estallido, fusiones y nodos del Elementalista; dentro de `maxDamageMultiplier`). La carta del bestiario lo muestra. Tabla en `docs/MEC2_AFINIDADES.md`. |
| `modSpawnScale` | 100 | 0–200 | GEN-2: escala, en porcentaje, la parte de los mobs del mod en las apariciones naturales (Escorificador en el Nether, Osario y Errante en la Superficie), la Niebla, la Lluvia de brasas y la Cripta. 0 los quita de esas fuentes y 200 los duplica. **Aviso (FIX-03):** con valores de 0 a 4 no salen el Osario ni el Errante en la Niebla (su 10 % redondea a 0), así que no se consiguen el Núcleo del Osario ni el Jirón del velo y no se pueden fabricar el Ancla del Velo ni la Llave del Velo; al cargar la configuración queda un aviso en el registro. No toca a los guardianes ni a las invocaciones de jefes. Las apariciones naturales se leen al arrancar, así que hay que reiniciar. Un valor negativo vuelve a 100. Tabla en `docs/GEN2_APARICIONES.md`. |

## Frascos (v60)

| Campo | Defecto | Dominio | Descripción |
|---|---:|---|---|
| `flaskUpgradeMaxRank` | 2 | 0–3 | Rango máximo que se puede comprar en la Hoguera. 0 desactiva compras. Los rangos ya guardados conservan su capacidad y recuperación. |

## HUD (cliente)

| Campo de `aptitudes-client.json` | Defecto | Dominio | Descripción |
|---|---:|---|---|
| `hudScale` | 1.0 | 0.5–2.0 | Escala solicitada en Mayús + O. La barra usa una escala menor cuando lo exige la ventana. Un valor no finito se sustituye por 1.0. |
| `hudOffsetX`, `hudOffsetY` | 0 | −4096–4096 | Desplazamiento en píxeles de interfaz. La posición efectiva se acota al área visible junto con las filas de mecánicas y piedras angulares. |
| `hudPreset` | `classic` | `classic` / `centered` / `compact` | Clásico conserva el anclaje de v50. Centrado coloca las habilidades sobre los avisos de la hotbar y del evento. Compacto las alinea a la derecha y usa el 75 % de la escala en las habilidades y barras Souls. Seleccionar un preset en el editor borra el desplazamiento manual y conserva la escala solicitada. Un valor desconocido o `null` recupera Clásico. |
| `hudMinimal` | false | true / false | Oculta avisos de XP y tutorial, contador de combos, mecánicas de rol y números de daño. Conserva las barras, habilidades, piedras angulares, avisos de amenaza, eventos, jefes y grupo. `null` recupera false. |
| `hudAnimations` | true | true / false | Transiciones de vida, maná, jefes y XP, entrada de avisos y pulso de nivel en la tarjeta de XP. Al desactivarlas, el HUD muestra los cambios de inmediato y sus indicadores de estado dejan de latir. `null` recupera true. Los efectos del mundo y del cielo tienen sus propios interruptores. |
| `guideBookmarks` | `[]` | hasta 24 ids `chapter:` / `item:` / `beast:` / `role:` | Marcadores del grimorio (v61). Se guardan al pulsar ☆; los ids no válidos o repetidos se descartan al cargar. |
| `impactFeedback` | true | true / false | V96: señales comunes de combate (golpe pesado, crítico, bloqueo con escudo y curación efectiva), en `config/aptitudes-client.json`. Se escalan con `fxIntensity` y un `null` explícito recupera true. |
| `fxParticleBudget` | 2400 | 0 o [200, 20000] | OPT-3: partículas por segundo que pueden dibujar los efectos de batalla del mod (0 = sin límite), en `config/aptitudes-client.json`. Margen de un segundo; por debajo de la mitad los efectos nuevos ponen menos partículas (hasta un 25 %) y, con el cubo vacío, las que no caben se descartan; los trozos de bloque cuestan 3. No afecta a las partículas de vanilla ni a las que manda el servidor. Un valor negativo recupera 2400. `/aptfx budget` muestra el gasto del último segundo. |
| `combatStances` | true | true / false | V98: posturas de combate (Bersérker, Lancero, Monje y Mago) mientras se sostiene su arma y hay combate; solo se ven en tercera persona y en otros jugadores. Requiere `playerAnimations`; en `config/aptitudes-client.json`. Un `null` explícito recupera true. |
| `castAnimations` | true | true / false | Remates 3D de las habilidades, desde Mayús + O → Animaciones 3D. Un `null` explícito recupera true en `ClientConfig.validated(...)`. |

## Tutorial (v44)

| Campo del cliente | Defecto | Dominio | Descripción |
|---|---|---|---|
| `showTutorial` | true | true / false | Recordatorio del tutorial en el HUD. Mayús + O → Tutorial. Si falta o es `null`, `ClientConfig.validated(...)` conserva true. Ocultarlo no altera progreso ni cobros. |

Las seis recompensas siguen siendo una esmeralda por paso y se guardan por jugador, sin opciones nuevas
del servidor. `hudVisible = false` y F1 también ocultan el recordatorio. `/aptitudes tutorial skip`
es distinto del interruptor: omite permanentemente el tutorial y cancela los cobros pendientes.
El objetivo de cinco golpes requiere las opciones existentes `combosEnabled = true` y
`comboFinisherHits >= 5`; un remate con umbral inferior reinicia el contador antes de cinco.
No se cambian los valores por defecto (combos activados y remate a cinco golpes).

## Maestría (v43, T6 fase 1)

| Campo del servidor | Defecto | Límites | Descripción |
|---|---:|---:|---|
| `masteryEnabled` | true | booleano | Activa ganancia y efectos de maestría; desactivarlo conserva el historial. |
| `masteryXpBase` | 1000 | [1, 1 000 000] | XP del primer punto, con curva acumulada propia. |
| `masteryXpStep` | 250 | [0, 1 000 000] | Aumento del coste por punto siguiente; 0 mantiene coste constante. |
| `masteryMaxBonus` | 0.10 | [0, 0.25] | Tope del bonus. Cada punto aporta 0,005; 0 anula efectos sin borrar ni detener la XP si sigue activada. |

Se aplican `validated(...)` y la validación general de negativos/NaN/infinitos. Se sincronizan los valores
reales al cliente. La XP acumulada no cambia al editar la curva; se recalculan puntos y bonus desde ella.
Límites internos: 10¹² XP por clave y 1000 puntos; nunca se supera el tope configurado de bonificación.
Las habilidades requieren `maxSkillLevel`; los roles, `max(50, maxRoleLevel)`. Aumentar el nivel máximo
conserva la maestría, pero suspende su efecto hasta volver a alcanzarlo.

## Amenaza (v43, T6 fase 2)

| Campo del servidor | Defecto | Límites | Descripción |
|---|---:|---:|---|
| `threatEnabled` | true | booleano | Activa escalado, botín y aviso. Desactivarlo retira vida añadida en hasta 20 ticks y pausa daño/botín; conserva instantáneas. |
| `threatRingSize` | 700 | [100, 1 000 000] | Anchura horizontal de cada anillo desde la aparición del mundo. La zona inicial tiene nivel 0. |
| `threatMaxRing` | 5 | [1, 5] | Máximo I–V; la distancia mayor conserva ese nivel. |
| `threatHealthPerRing` | 0.25 | [0, 0.4] | Vida base adicional por anillo; máximo interno +200 %. Se suma a otros modificadores de base, sin multiplicar élites. |
| `threatDamagePerRing` | 0.15 | [0, 0.2] | Daño adicional por anillo, golpes/proyectiles/explosiones; máximo ×2 y sujeto a `maxDamageMultiplier` cuando es positivo. |
| `threatLootPerRing` | 0.10 | [0, 0.2] | Probabilidad por anillo de una única tirada adicional de la tabla de botín; máximo 100 %, sin XP ni equipo extra. |
| `threatEliteChancePerRing` | 0.25 | [0, 1] | Incremento relativo por anillo de `eliteChance`: `base × (1 + anillo × valor)`, limitado a 100 %. |
| `threatTactics` | true | booleano | V83: tácticas de las criaturas con Amenaza (llamada de auxilio desde el anillo I, esquiva de proyectiles desde el II, furia al 35 % de vida desde el III y resistencia al retroceso del 8 % por anillo). Desactivarlo las retira en un segundo. |
| `threatDodgePerRing` | 0.06 | [0, 0.15] | V83: probabilidad por anillo (desde el II) de esquivar un proyectil de un jugador; tope interno 25 %. |

Negativos y no finitos vuelven al defecto antes de aplicar límites. Las siete opciones pasan por la
pantalla existente y la validación del servidor. Cada criatura nueva conserva anillo y multiplicadores
de aparición: cambiar parámetros o mover la aparición del mundo afecta a nuevas criaturas y al aviso,
sin volver a sortear élites ni curar las antiguas. Desactivar/reactivar no borra ni vuelve a pagar botín;
reactivar el atributo no cura. Cambiar de dimensión o nombrar una criatura ordinaria suspende su escalado.
El nombre generado por la conversión natural de élite conserva su instantánea. Los monstruos antiguos
ya comprobados y sin instantánea no reciben escalado retroactivo. El aviso usa `hudVisible` y F1;
se oculta en creativo/espectador, al morir o salir del Mundo Normal. No se añaden opciones del cliente.

## Trance, mancha y expediciones (v65)

Todos los valores por defecto son los que ya tenía el código: al actualizar, el comportamiento no cambia. Los valores
son provisionales hasta validarlos en partida. Los límites se aplican en `AptitudesConfig.validated`.

| Opción | Defecto | Validación | Descripción |
|---|---|---|---|
| `tranceGainCritical` | 5 | [0, 100] | Sintonía que da un golpe crítico a una criatura (sintonía de 100). |
| `tranceGainSkill` | 8 | [0, 100] | Sintonía que da usar una habilidad. |
| `tranceDurationSeconds` | 6.0 | [1, 60] | Duración del trance al llenarse la sintonía. |
| `tranceDamageMultiplier` | 1.1 | [1, 3] | Multiplicador de daño saliente durante el trance (1.1 = +10 %). |
| `soulStainLossPercent` | 25 | [0, 100] | Porcentaje de la mancha de XP que se pierde al volver a morir antes de recuperarla. |
| `expeditionZoneRadius` | 48 | [8, 128] | Radio de la zona de una expedición, en bloques. |
| `expeditionTimeLimitMinutes` | 15 | [1, 120] | Minutos antes de que caduque una expedición. |
| `expeditionRewardEmeralds` | 8 | [0, 64] | Esmeraldas de recompensa al completar una expedición (x2 con «botín abundante»). |
| `expeditionRewardSoulShards` | 2 | [0, 64] | Fragmentos de alma de recompensa al completar una expedición (x2 con «botín abundante»). |

Los números negativos o no finitos vuelven al valor por defecto, como en el resto de opciones (`validated`, paso 1).
El multiplicador de «jefe aturdido» (+20 %) y el efecto de los modificadores de expedición no son opciones: están
en el código y se documentan en `docs/BALANCE.md`.

## Progresión, habilidades y roles (campos base)

Opciones de la progresión por uso, los roles y la energía. Hasta v66 no estaban recogidas aquí. Todas pasan por
`validated(...)` (no negativo y finito) y por los máximos de «Validación al cargar», y se pueden editar desde la pantalla
de configuración con validación del servidor.

| Opción | Defecto | Rango | Descripción |
|---|---|---|---|
| `xpBase` | 20.0 | [1, ∞) | XP de habilidad para pasar del nivel L al L+1: `xpBase × (L+1)^xpExponent`. |
| `xpExponent` | 1.35 | [0, 4] | Exponente de la fórmula anterior. |
| `pointsPerSkillLevel` | 0 | [0, 100] | Puntos de atributo por nivel de habilidad. 0: los atributos solo se suben en la Hoguera. |
| `startingPoints` | 0 | [0, 10 000] | Puntos de atributo iniciales. |
| `treeRespecEnabled` | true | true / false | Permite reiniciar el árbol de un rol desde el botón «Reiniciar» de la pantalla del árbol, a cambio de niveles de experiencia. |
| `treeRespecLevelsBase` | 20 | 0–1000 | Niveles de experiencia fijos del reinicio del árbol (si hay puntos gastados). Por defecto el coste es de 20 niveles fijos (decisión del autor). |
| `treeRespecLevelsPerPoint` | 0.0 | 0–100 | Niveles de experiencia adicionales por cada punto gastado en el rol; el coste se redondea hacia arriba. Con 0 el coste no depende de los puntos. |
| `treeRespecLevelsMax` | 20 | 0–1000 | Tope del coste del reinicio del árbol, en niveles. Con 0 el reinicio es gratuito. |
| `allowSelfRespec` | false | booleano | false: solo un operador (nivel 2) puede reiniciar atributos o árboles con los comandos de reinicio. |
| `awardXpInCreative` | false | booleano | Concede XP de habilidad a jugadores en Creativo. |
| `awardXpForPlayerKills` | true | booleano | La XP de combate también cuenta contra jugadores. |
| `showXpInActionBar` | true | booleano | Muestra la XP ganada en la barra de acción. |
| `levelUpMessages` | true | booleano | Avisos al subir de nivel de habilidad. |
| `miningXpStone` / `miningXpOre` | 1 / 10 | [0, 100 000] | XP de Minería por bloque de piedra y por mena. |
| `excavationXpBlock` | 1 | [0, 100 000] | XP de Excavación por bloque. |
| `woodcuttingXpLog` | 4 | [0, 100 000] | XP de Tala por tronco. |
| `farmingXpCrop` | 5 | [0, 100 000] | XP de Agricultura por cultivo. |
| `agilityXpPer10Blocks` | 2 | [0, 100 000] | XP de Agilidad cada 10 bloques recorridos. |
| `combatXpPerMaxHealth` | 0.5 | [0, 1000] | XP de Combate por cada punto de vida máxima de la víctima. |
| `archeryXpPerMaxHealth` | 0.6 | [0, 1000] | XP de Tiro con arco por cada punto de vida máxima de la víctima. |
| `defenseXpPerDamage` | 1.0 | [0, 1000] | XP de Defensa por punto de daño recibido. |
| `breakSpeedPerLevel` | 0.02 | [0, ∞) | Velocidad de ruptura por nivel de habilidad de recolección. |
| `combatDamagePerLevel` / `archeryDamagePerLevel` | 0.01 / 0.015 | [0, 100] | Daño por nivel de Combate y de Tiro con arco. |
| `defenseToughnessPerLevel` / `defenseArmorPerLevel` / `defenseExplosionPerLevel` | 0.1 / 0.06 / 0.01 | [0, 100] | Dureza, armadura y resistencia al empuje de las explosiones por nivel de Defensa. |
| `agilitySpeedPerLevel` / `agilitySafeFallPerLevel` | 0.002 / 0.06 | [0, 100] | Velocidad y caída segura por nivel de Agilidad. |
| `miningArmorPerLevel` / `excavationKnockbackPerLevel` | 0.1 / 0.01 | [0, 100] | Armadura por nivel de Minería y resistencia al empuje por nivel de Excavación. |
| `woodcuttingHealthPerLevel` / `farmingLuckPerLevel` | 0.2 / 0.04 | [0, 100] | Vida por nivel de Tala y suerte por nivel de Agricultura. |
| `roleXpBase` / `roleXpExponent` | 30.0 / 1.4 | [1, ∞) / [0, 4] | XP de rol: `roleXpBase × (L+1)^roleXpExponent` para el nivel L al L+1. |
| `roleXpPerAbilityUse` / `roleXpPerAction` | 5 / 2 | [0, 100 000] | XP de rol por usar una habilidad y por otras acciones del rol. |
| `roleXpPerDamage` | 0.5 | [0, 1000] | XP de rol por punto de daño infligido. |
| `baseMaxEnergy` | 100.0 | [1, ∞) | Energía máxima base de las habilidades activas. |
| `baseEnergyRegenPerSecond` | 2.0 | [0, ∞) | Regeneración de energía base por segundo. |
| `levelCostMax` | 10 | [1, 10 000] | Coste máximo en niveles de XP de un nivel de alma (ver `levelCostBase/Divisor/Max`). |
| `soulsBloodstain` | true | booleano | Al morir, la XP queda en una mancha recuperable en el lugar de la muerte. |
| `morphExplosionsBreakBlocks` | true | booleano | Las explosiones de la forma Creeper del Cambiaformas rompen bloques. |
| `uniqueGriefing` | true | booleano | Las habilidades únicas con fuego pueden prender bloques. |
| `uniqueReleaseAfterDays` | 0 | [0, 3650] | Una habilidad única se libera si su dueño no se conecta en esos días (0 = nunca). |

## Validación al cargar

1. **General (nuevo):** cualquier número negativo, `NaN` o infinito vuelve a su valor por defecto y se
   escribe un aviso en el log: `[Aptitudes] Config 'campo' inválido (valor); se usa el valor por defecto X`.
2. **Límites específicos:** probabilidades ≤ 1 (`eliteChance`, `farmingExtraDropChancePerLevel`),
   afinidades ≤ 5, divisores ≥ 1 (`levelCostDivisor`, `soulLevelsPerPoint`, `rolePointsEveryLevels`),
   `attributeSoftCapSecond ≥ attributeSoftCapFirst`, niveles máximos 1-1000, etc.
3. `attributeScaling` desconocido → `LINEAR` con aviso. **Revisión 85:** un `SOFTCAP` guardado por un archivo anterior a esa revisión
   vuelve a `LINEAR` (el commit `8f12150` lo había dejado por defecto sin querer); quien lo quiera debe volver a ponerlo.
4. **Máximos (v66, auditoría):** los campos que solo tenían la validación general ahora también tienen un tope, muy
   por encima de su valor por defecto (los valores por defecto no cambian). Un valor mayor se reduce al tope sin aviso:
   XP por acción y de rol (enteros) ≤ 100 000; XP por vida máxima, por daño y de rol por daño ≤ 1000; bonificaciones
   por nivel de habilidad y por punto de atributo ≤ 100; `maxDamageMultiplier` ≤ 1000; `levelCostBase` y `levelCostMax`
   ≤ 10 000; `levelCostDivisor` ≤ 100 000; `soulLevelsPerPoint` ≤ 100; `uniqueReleaseAfterDays` ≤ 3650. Con esos
   máximos, comprar niveles de alma cuesta como mucho 10⁹ niveles de XP, que cabe en un entero.

## Opciones añadidas en este bloque

| Opción | Defecto | Descripción |
|---|---|---|
| `attributeScaling` | `"LINEAR"` | `LINEAR`, `SOFTCAP` o `SATURATION` (ver docs/BALANCE.md). |
| `attributeSoftCapFirst` | 40 | SOFTCAP: puntos al 100 % hasta aquí. |
| `attributeSoftCapSecond` | 60 | SOFTCAP: puntos al 50 % hasta aquí; después al 20 %. |
| `attributeSaturationPoints` | 50 | SATURATION: límite L de puntos efectivos. |
| `maxDamageMultiplier` | 6.0 | Tope del multiplicador de daño combinado del mod (0 = sin tope). Rango [0, 1000]. |
| `legendaryExclusive` | false | true: cada legendaria solo la puede tener un jugador del servidor y cada jugador solo una. |

## Opciones de Pesca y rendimiento decreciente (v15)

| Opción | Defecto | Validación | Descripción |
|---|---|---|---|
| `fishingXpCatch` | 12 | ≥ 0 | XP de Pesca por pez capturado (basura y tesoros no cuentan). |
| `fishingLuckPerLevel` | 0.02 | ≥ 0 | +suerte por nivel (+1 a nivel 50); mejora el botín de pesca vanilla. |
| `fishingDoubleCatchPerLevel` | 0.004 | [0, 1] | Probabilidad de captura doble por nivel (20 % a nivel 50). |
| `enchantingXpPerEnchant` | 25 | ≥ 0 | XP de Encantamiento por objeto encantado en la mesa (el yunque no cuenta). |
| `enchantingRefundChancePerLevel` | 0.01 | [0, 1] | Probabilidad por nivel de recuperar 1 nivel al encantar (50 % a nivel 50; 100 % con el hito 50). |
| `enchantingManaPerLevel` | 0.4 | [0, 10] | +maná máximo por nivel (+20 a nivel 50; +10 más con el hito 20). |
| `xpDiminishingEnabled` | true | — | Activa el rendimiento decreciente por fuente repetida. |
| `xpDiminishingWindowSeconds` | 60 | [1, 86 400] | Ventana deslizante. |
| `xpDiminishingThreshold` | 20 | [1, 100 000] | Eventos de la misma fuente con XP completa dentro de la ventana. |
| `xpDiminishingFloor` | 0.1 | [0, 1] | Fracción mínima de XP por evento. |

Fuentes afectadas: Combate y Tiro con arco (por tipo de criatura abatida), Defensa (por tipo de atacante),
Pesca y Encantamiento. Minería, Excavación, Tala, Agricultura y Agilidad no se ven afectadas: repetir la misma acción es
su forma normal de juego.

## Opciones de versiones anteriores (resumen)

| Opción | Defecto | Descripción |
|---|---|---|
| `eliteChance` | 0.08 | Probabilidad de élite (el 10 % de ellas, campeón). 0 desactiva. |
| `roleChangeRequiresRitual` | true | Sustituir un rol exige quemar una Ofrenda de renacimiento en una Hoguera. |
| `roleChangeCooldownMinutes` | 0 | Obsoleto (ya no se usa; desde MEM-1 no sale en la pantalla de configuración, el campo sigue para no romper los `aptitudes.json` existentes). |
| `maxPointsPerAttribute` | 99 | Puntos máximos por atributo. |
| `soulLevelsPerPoint` | 3 | Niveles de alma por punto de atributo. Rango [1, 100]. |
| `levelCostBase/Divisor/Max` | 1 / 6 / 10 | Coste en XP de cada nivel de alma: `min(Max, Base + nivel/Divisor)`. Rangos: Base [0, 10 000], Divisor [1, 100 000], Max [1, 10 000]. |
| `primaryAffinityBonus` / `secondaryAffinityBonus` | 0.5 / 0.25 | Bonificación de los atributos afines al rol. |
| `maxRoleLevel` / `rolePointsEveryLevels` | 50 / 3 | Nivel máximo de rol y frecuencia de puntos de árbol. v46: el valor por defecto pasa de 30 a 50; un archivo anterior con 30 se migra solo a 50 (un valor distinto, elegido a mano, se respeta). |
| `configRevision` | 46 | Interno: revisión del archivo para las migraciones (`config/ConfigMigration`). No aparece en la pantalla de configuración; no lo edites. |
| `secondaryRoleXpMultiplier` | 0.5 | XP del rol secundario respecto al principal. |
| `damageNumbers`, `levelUpTitles` | true | Efectos visuales enviados desde el servidor. |

### Habilidades nuevas por rol (v67)

| Campo | Defecto | Límites | Descripción |
|---|---|---|---|
| `extraSkillDamageScale` | 1.0 | [0, 3] | v67 (F2+): multiplica el daño de las habilidades nuevas N1–N10 (hacha, tajos, sangrado, onda, Ragnarök). 1 = las cifras de los textos. |

### Piedras angulares (v46.1)

| Campo | Defecto | Límites | Descripción |
|---|---|---|---|
| `keystoneCarnageHeal` | 0.10 | [0, 1] | Carnicería: fracción de la vida máxima curada al matar. |
| `keystoneCarnageHasteSeconds` | 5.0 | [0, 60] | Carnicería: segundos de Prisa II. |
| `keystoneBulwarkThreshold` | 0.30 | [0, 1] | Baluarte: umbral de vida. |
| `keystoneBulwarkAbsorption` | 8.0 | [0, 40] | Baluarte: puntos de absorción (4 por nivel de Absorción). |
| `keystoneBulwarkSeconds` | 6.0 | [0, 60] | Baluarte: duración. |
| `keystoneBulwarkCooldownSeconds` | 60.0 | [5, 600] | Baluarte: espera. |
| `keystoneOverloadEvery` | 4 | [2, 20] | Sobrecarga: cada cuántas habilidades llega la gratuita. |
| `keystoneDetonationDamage` | 4.0 | [0, 40] | Detonación: daño (radio 3). |
| `keystoneContagionTargets` | 2 | [0, 8] | Contagio: enemigos que reciben los efectos (radio 4). |
| `keystoneLegionLifesteal` | 0.10 | [0, 1] | Legión: fracción del daño de los esbirros que cura al dueño. |
| `keystoneSpecterSeconds` | 3.0 | [0.5, 30] | Espectro: ventana de crítico seguro tras esquivar. |
| `keystoneSpecterDodge` | 0.05 | [0, 0.5] | Espectro: esquiva propia. |
| `keystoneFortuneChance` | 0.25 | [0, 1] | Fortuna: probabilidad de una tirada de botín extra. |
| `keystoneFortuneEliteEmerald` | 0.10 | [0, 1] | Fortuna: probabilidad de esmeralda al matar élites. |
| `keystoneTempestDamage` | 3.0 | [0, 40] | Tempestad: daño de la chispa (radio 5). |
| `keystoneTempestCooldownSeconds` | 1.0 | [0.25, 60] | Tempestad: espera. |
| `keystoneTempestChance` | 0.15 | [0, 1] | Tempestad: probabilidad en golpes directos sin crítico. |
| `keystoneSanctuaryHeal` | 2.0 | [0, 20] | Santuario: vida curada (radio 8). |
| `keystoneSanctuaryIntervalSeconds` | 5.0 | [1, 60] | Santuario: cada cuántos segundos. |

Datos editables por datapack (sin recompilar): rareza de estructuras
(`data/aptitudes/worldgen/placed_feature/*.json`), botín (`data/aptitudes/loot_table/chests/*.json`)
y recetas (`data/aptitudes/recipe/*.json`).

## Árbol de evolución (v23)

| Opción | Defecto | Validación | Descripción |
|---|---|---|---|
| `masterBonusPoints` | 15 | [0, 100] | Puntos de árbol extra al evolucionar un rol a Maestro. v67: el valor por defecto pasa de 10 a 15; un archivo anterior con 10 se migra solo (un valor elegido a mano se respeta). |
| `ultimateBonusPoints` | 10 | [0, 100] | Puntos de árbol extra al evolucionar un rol a Definitivo. v67: pasa de 5 a 10, con la misma migración. |

## Valor de los atributos (v27)

| Opción | Defecto (v27) | Antes |
|---|---|---|
| `vigorHealthPerPoint` | 0.7 | 1.0 |
| `mindManaPerPoint` | 3.5 | 5.0 |
| `enduranceArmorPerPoint` | 0.35 | 0.5 |
| `strengthDamagePerPoint` | 0.175 | 0.25 |
| `dexterityAttackSpeedPerPoint` | 0.007 | 0.01 |
| `intelligenceSpellDamagePerPoint` | 0.014 | 0.02 |
| `faithCooldownPerPoint` | 0.007 | 0.01 |
| `luckPerPoint` | 0.14 | 0.2 |

**Importante:** el archivo `config/aptitudes.json` se crea la primera vez con los valores de ese momento y
no se actualiza solo. Para pasar a los valores nuevos, borra esas 8 líneas (o el archivo entero, perdiendo
los ajustes propios) y usa `/aptitudes admin reload` o reinicia.

## Combos (v28)

| Opción | Defecto | Validación | Descripción |
|---|---|---|---|
| `combosEnabled` | true | — | Activa el sistema de combos. |
| `comboWindowSeconds` | 2.5 | [0,25, 30] | Segundos máximos entre golpes para mantener el combo. |
| `comboDamagePerHit` | 0.03 | [0, 1] | Daño extra por golpe de combo. |
| `comboMaxBonus` | 0.15 | [0, 2] | Tope de la bonificación de combo (dentro del tope global `maxDamageMultiplier`). |
| `comboFinisherHits` | 5 | [2, 50] | Golpes para que el siguiente sea un remate. |
| `comboFinisherCooldownSeconds` | 4.0 | [0, 600] | Espera mínima entre remates. |

## Eclipse (v34)

| Campo | Defecto | Límites | Descripción |
|---|---|---|---|
| `eclipseEnabled` | true | — | Activa el evento del Eclipse. Si se desactiva durante un eclipse, termina sin recompensas. |
| `eclipseIntervalDays` | 10 | [1, 365] | Cada cuántos días de juego hay eclipse (días múltiplos del intervalo). |
| `eclipseFirstDay` | 10 | [1, 3650] | Primer día en el que puede haber eclipse. |
| `eclipseWaveIntervalSeconds` | 30 | [10, 300] | Segundos entre oleadas. |
| `eclipseMaxMobsPerPlayer` | 12 | [0, 40] | Tope de criaturas del eclipse vivas a 48 bloques de cada jugador. 0 = sin oleadas. |
| `eclipseMobHealthMultiplier` | 1.5 | [1, 5] | Vida de las criaturas del eclipse (antes del escalado de élite). |
| `eclipseMobDamageMultiplier` | 1.5 | [1, 5] | Daño cuerpo a cuerpo de las criaturas del eclipse. |
| `eclipseEliteChance` | 0.5 | [0, 1] | Probabilidad de élite. |
| `eclipseChampionChance` | 0.1 | [0, 1] | Probabilidad de campeón (se comprueba antes que la de élite). |
| `eclipseHeraldEnabled` | true | — | Aparición del Heraldo del Eclipse a mediodía. |
| `eclipseSurvivorRoleXp` | 300 | [0, 100 000] | XP del rol principal para quien no muere durante el eclipse. |
| `eclipseSurvivorCombatXp` | 200 | [0, 100 000] | XP de Combate para quien no muere durante el eclipse. |
| `eclipseTotalityBonus` | 0.25 | [0, 2] | v41.2: vida y daño extra en la Totalidad, multiplicando a los dos anteriores (0,25 → ×1,875). 0 = como antes. |
| `eclipseMobArmor` | 4.0 | [0, 20] | v41.2: puntos de armadura extra de cada criatura del eclipse. 0 = como antes. |
| `eclipseArmorChance` | 0.35 | [0, 1] | v41.2: probabilidad de cada pieza visible (pecho, piernas, botas) en zombis, esqueletos, esqueletos wither y vindicadores: malla, hierro en la Totalidad, diamante los campeones. No se sueltan. |

Opción del cliente (`config/aptitudes-client.json`, también en Mayús + O): `eclipseSkyEffects` (true) tiñe el
cielo, la niebla y las nubes y cambia la textura del sol. Desactívala si los efectos molestan; la viñeta y la
ceniza se siguen viendo.

## Pantalla de configuración (v40)

- Se abre con `/aptitudes config`, con la pestaña ⚙ de la pantalla K o desde **Mod Menu** (si está instalado).
- Lista **todas** las opciones de esta página, con buscador. Los valores son los del **servidor** (se sincronizan al
  entrar y tras cada cambio).
- **Solo un operador** (permiso 2) puede cambiarlos: ✔ o Intro envía el valor; el servidor lo interpreta, lo
  limita con las mismas reglas que al cargar el archivo, lo guarda en `config/aptitudes.json` y lo reenvía a
  todos. El mensaje de confirmación muestra el valor final (por si se limitó). Cada cambio queda en el registro.
- Un jugador sin permiso la ve en solo lectura. El botón «HUD y efectos» abre las opciones del cliente.
- `/aptitudes admin reload` también reenvía la configuración a los clientes.

## Eventos rotativos (v41, DEPRECATED en v67)

**v67**: El calendario rotativo desapareció. Los eventos ahora se activan **solo por jugadores**:
- **Eclipse**: sacrificio del Damnorath en la Hoguera (cooldown 3 días por mundo desde el fin)
- **Niebla de almas**: aceptar la oferta «Convocar la Niebla de almas» del tablón de contratos (cooldown 10 días desde el inicio)
- **Lluvia de brasas**: encender un portal al Nether en el Overworld (cooldown 5 días)

El calendario rotativo **ya no existe** (D-26): ningún evento se programa por fecha. `eclipseIntervalDays`,
`eclipseFirstDay` y `worldEventWeightEclipse` se conservan solo para no romper archivos antiguos y **no se usan**.
`worldEventWeightSoulFog` y `worldEventWeightEmberRain` son el **interruptor** de la Niebla por contrato y de la Lluvia por
portal: 0 desactiva el evento (y corta uno en curso) y cualquier valor mayor lo deja activo. La revisión 84 de la
configuración (`configRevision`) devuelve a 1 los 0 heredados del valor por defecto roto de la v83.

| Campo | Defecto | Límites | Descripción |
|---|---|---|---|
| `worldEventWeightEclipse` | 0 | [0, 100] | Sin uso: el Eclipse empieza con el Damnorath. |
| `worldEventWeightSoulFog` | 1 | [0, 100] | Interruptor de la Niebla de almas del tablón: 0 la desactiva (la oferta no se puede aceptar). |
| `worldEventWeightEmberRain` | 1 | [0, 100] | Interruptor de la Lluvia de brasas del portal: 0 la desactiva. |
| `emberRainLargeChance` | 0.25 | [0, 1] | v41.2: probabilidad de meteorito grande. |
| `emberRainHugeChance` | 0.05 | [0, 1] | v41.2: probabilidad de meteorito enorme (se comprueba antes que la de grande). Con ambas a 0, todos pequeños como antes. |
| `emberRainMobChance` | 0.5 | [0, 1] | v41.2: probabilidad de que un impacto traiga criaturas del Nether (la mitad en los pequeños); 0 = ninguna. |

La Niebla de almas usa `eclipseWaveIntervalSeconds` para sus oleadas y la mitad de `eclipseMaxMobsPerPlayer`
como tope por jugador.

### Eventos por activación (T1 de la cadena narrativa)

La **Niebla de almas** la inicia un jugador **aceptando la oferta «Convocar la Niebla de almas»** del tablón de contratos
(puede salir entre las 3 ofertas diarias de dificultad Normal o superior): al aceptarla empieza para todo el mundo y dura
`fogDurationTicks`; el contrato se completa al sobrevivirla. Si está en espera o hay otro evento, no se puede aceptar y se
avisa («los muertos se han ido, pero volverán»). El aldeano del gremio ya **no** la inicia: solo comercia. La **Lluvia de brasas** empieza cuando un jugador enciende un
portal al Nether en el Overworld (yesca y pedernal o carga de fuego sobre obsidiana). Las esperas se cuentan
desde que el evento **empieza** (provisional) y no las consumen los comandos `/aptitudes event`.

| Campo | Defecto | Límites | Descripción |
|---|---|---|---|
| `fogCooldownDays` | 10 | [1, 365] | Días de espera entre dos Nieblas de almas. |
| `fogDurationTicks` | 24000 | [1200, 240000] | Duración de la Niebla en ticks (24 000 = un día de Minecraft). Antes duraba 12 000 desde las 18:00. |
| `emberRainCooldownDays` | 5 | [1, 365] | Días de espera entre dos Lluvias de brasas provocadas por un portal. |
| `summonBudget` | 16 | [0, 64] | V95: presupuesto de invocaciones por jugador. Cada invocación cuesta puntos (esbirro 2, diablillo 1, lobo 3, golem y torreta 4) y la suma de todas las activas, de cualquier rol, no puede pasar de este valor: al pasarse se retiran las más antiguas. 0 = sin límite. |
| `eclipseSummonCooldownDays` | 3 | [0, 365] | C3: días de juego de espera por mundo, desde el fin del último Eclipse, para volver a convocarlo con el Astrolabio del Ocaso o el Damnorath. 0 quita la espera. No la consumen `/aptitudes eclipse start` ni `/aptitudes event start`. |
| `eclipseSummonWarningSeconds` | 60 | [0, 300] | DET-2 (F6): segundos de aviso antes de que empiece un Eclipse convocado con el Astrolabio del Ocaso o el sacrificio del Damnorath. Mensaje a todo el servidor y campana a quien está en el Overworld al convocar y a los 60, 30, 10 y 5–1 s; mientras dura no se puede convocar otro. La cuenta atrás se guarda con el mundo. 0 = empieza al instante, como antes. |
| `threeTowersEnabled` | true | — | V88: permite que se genere la fortaleza de 128×128 por chunks (región de 24×24 chunks: **más frecuente** que el Templo del Custodio, de 32×32). Solo afecta a chunks sin generar. No se añade ningún campo de configuración nuevo. |
| `custodianTempleAridOnly` | true | — | E2: el **Templo del Custodio** solo se genera en desierto y badlands (y sus variantes). En cada región de 32×32 chunks gana el primer chunk candidato (de 16) cuyo centro y esquinas de la huella de 112×112 sean bioma árido (por id de vanilla o por las etiquetas `c:is_desert`, `c:is_badlands` y `minecraft:is_badlands`, así que los biomas de otros mods cuentan); si no hay ninguno, la región queda sin templo (la sabana ya no es respaldo: V89 exige una huella entera de desierto o badlands, comprobada con las mismas etiquetas). El candidato 0 es el chunk designado de siempre, así que los mundos empezados no cambian donde ya había desierto. Mantiene como máximo un templo por región. `false` vuelve a la regla anterior (un chunk designado por región, en cualquier bioma). Solo afecta a chunks sin generar; `/aptitudes locate` solo consulta el índice de estructuras ya generadas. |
| `deathEchoesEnabled` | **false** | — | C7 · S6: al morir un jugador, un eco con su cabeza (brillante) repite sus últimos 5 s mientras haya otro jugador a menos de 24 bloques. **Desactivado por defecto** porque genera entidades y no está probado en partida. |
| `deathEchoLifetimeSeconds` | 120 | [10, 1800] | Segundos que dura un eco. |
| `deathEchoMaxActive` | 6 | [1, 50] | Ecos vivos a la vez en el servidor; al pasarse se retira el más antiguo. |
| `groundMessagesEnabled` | true | — | C7 · S5: permite dejar y valorar notas con frases **predefinidas** (`/aptitudes message <frase>`); nunca texto libre. |
| `groundMessagesPerPlayer` | 3 | [1, 20] | Notas que cada jugador puede tener colocadas a la vez. |
| `groundMessageLifetimeDays` | 7 | [1, 365] | Días que dura una nota. |
| `groundMessageCooldownSeconds` | 30 | [1, 3600] | Espera entre dos notas del mismo jugador. |
| `parryEnabled` | true | — | C7 · S3: bloquear el golpe cuerpo a cuerpo de una criatura justo al alzar el escudo (ventana de 4 ticks, la misma «guardia perfecta» de los jefes) aturde a una criatura normal o quita postura a un élite o campeón (25, como el parry a los jefes), y abre un golpe de gracia. Nunca afecta a jefes (del mod y de vanilla); contra jugadores, ver `parryPvp`. |
| `parryStunTicks` | 40 | [0, 200] | Ticks de aturdimiento de la criatura parada (Lentitud y Debilidad altas). 0 = no aturde. Tras el aturdimiento, la criatura es inmune a otro durante 3 s (`ParryRules.STUN_IMMUNITY_TICKS`, fijo); en ese tiempo la parada solo abre el golpe de gracia. |
| `parryFinisherTicks` | 60 | [10, 200] | Plazo para asestar el golpe de gracia tras la parada. |
| `parryFinisherMultiplier` | 1.5 | [1, 4] | Multiplicador del daño del siguiente golpe directo del jugador a esa criatura. Se gasta en un solo golpe. Desde INT-2 entra en el multiplicador combinado y lo limita `maxDamageMultiplier`. |
| `parryLateTicks` | 4 | [0, 10] | INT-2: ticks tras la ventana perfecta que aún cuentan como **parada tardía**: no aturde ni quita postura y abre un golpe de gracia con la mitad del extra (×1,5 → ×1,25). 0 = sin parada tardía. |
| `parryPvp` | true | — | INT-2: la parada también funciona contra jugadores cuando el daño entre ellos está permitido (fuego amigo del grupo, que decide su líder, o PvP del servidor). Contra un jugador el aturdimiento dura como mucho 1 s (`ParryRules.PVP_MAX_STUN_TICKS`) y no lleva Debilidad. |
| `chargedStrikeEnabled` | true | — | INT-2 (fase B): quieto o agachado con un arma cuerpo a cuerpo (espadas y hojas de evolución, hachas, mazas, vendas de monje), una lanza o un tridente, el siguiente golpe a plena carga es un **golpe cargado**: más daño, 15 de postura extra a élites y campeones y rompe 5 s el escudo de un jugador que bloquea (solo si el daño entre ellos está permitido). Moverse, soltar el arma o recibir daño descarga el golpe. Sin tecla ni paquete nuevo. |
| `chargedStrikeTicks` | 20 | [10, 100] | Ticks quieto que tarda en cargarse el golpe. |
| `chargedStrikeBonus` | 0.35 | [0, 1] | Daño extra del golpe cargado (0,35 = +35 %), dentro del tope combinado `maxDamageMultiplier`. |
| `combatChains` | true | — | INT-2 (fase C): encadenamiento. El golpe de gracia cuenta como 2 golpes de combo; con 3 o más de combo el golpe cargado tarda la mitad; una parada perfecta carga 10 de recurso del rol principal. Matiz de los roles con postura: Bersérker, el doble de Furia al parar; Lancero, el golpe cargado empuja; Monje, golpe de gracia abierto un 50 % más; Mago, carga un 25 % antes. Cifras en `logic/ChainRules`. |
| `stanceMechanics` | true | — | EST-1: mecánica de las posturas de combate. Con el arma base o de Maestro del rol principal en la mano: ventaja y contrapartida en combate y un efecto fuera de combate, por plantilla (cifras en `StanceRules`, diseño en `docs/EST1_POSTURAS.md`). Desactivada, las posturas quedan solo visuales. |
| `osarioBossEnabled` | true | — | V68: permite que el Gran Osario Quebrado se levante hacia el final de la Niebla. |
| `osarioBossFogPercent` | 75 | [10, 100] | V68: porcentaje de la duración de la Niebla a partir del cual aparece el jefe (una vez por sesión). |
| `osarioBossLingerTicks` | 6000 | [0, 72000] | V68: ticks que sigue vivo tras cerrarse la Niebla antes de disolverse sin botín ni XP. 6000 = 5 minutos. |
| `osarioBossMinDamagePercent` | 10 | [1, 100] | V68, COOP-1: aporte mínimo (porcentaje de la vida del jefe) para ganar la recompensa del Gran Osario y de las Tres Torres. Suman el daño propio, la curación efectiva a otros participantes y el daño del jefe recibido o bloqueado; el de las invocaciones solo si lo propio llega al 2 % (`ContributionRules.OWN_PERCENT`). |
| `enableSynergies` | true | — | v65 C5: interruptor general de las sinergias Y1–Y5. |
| `synergyBonusY1Radius` | 1.20 | [1.0, 2.0] | Y1: multiplicador de radio, alcance o impulso (según la activa) de las activas de movimiento, en sendas con velocidad o esquiva. |
| `synergyBonusY1Damage` | 1.15 | [1.0, 2.0] | Y1: multiplicador de daño de activas ofensivas con senda coincidente. |
| `synergyBonusY1Energy` | 0.90 | [0.5, 1.0] | Y1: multiplicador del coste de energía (menor es más barato). |
| `synergyBonusY2Xp` | 1.15 | [1.0, 2.0] | Y2: multiplicador de la bonificación de XP de grupo con piedra angular compartida (no de la XP total: una bonificación del 20 % pasa al 23 %). El indicador solo se enciende si añade XP; con importes pequeños el redondeo puede dejarlo en 0. |
| `synergyBonusY4Defense` | 1.10 | [1.0, 2.0] | Y4: sinergia armadura ↔ senda; el exceso sobre 1.0 se aplica como resistencia al empuje (1.10 = +0,10). |
| `synergyY5KeystoneCooldownSeconds` | 20 | [1, 120] | Y5: espera entre disparos de piedra angular por remate de combo. |
| `cryptEnabled` | true | — | V69: los Templos del Custodio nuevos pueden generarse con la Cripta de la Niebla (si el terreno lo permite). No afecta a templos ya generados. |
| `cryptIdleResetSeconds` | 30 | [5, 300] | V69: segundos sin jugadores vivos en la sala tras los que la oleada en curso se reinicia (la Llave del Velo no se vuelve a gastar). También rige la sala de pruebas del Piso 2 del templo hondo (V70). |
| `cryptWaveSizePercent` | 100 | [25, 300] | V69: porcentaje del tamaño de las oleadas de la Cripta (base 5/7/9, +2 por jugador adicional, ×(1 + 0,25 × anillo)). También escala las dos oleadas de la sala de pruebas del templo hondo (V70). |

## Grupos (v29)

| Campo | Defecto | Límites | Descripción |
|---|---:|---:|---|
| `partyMaxSize` | 5 | [2, 5] | Máximo de miembros por grupo, incluido el líder. |
| `partyMaxXpShare` | 0.5 | [0, 0.5] | Porcentaje máximo que el líder puede compartir. El menú y `/party share` lo ajustan en pasos de 5 puntos. |
| `partyXpBonusPerMember` | 0.05 | [0, 0.20] | Fracción de XP adicional por cada miembro conectado además del líder. |
| `partyXpBonusMax` | 0.20 | [0, 0.20] | Tope de bonificación de XP de grupo. |
| `partyShareRange` | 64 | [0, 1024] | COOP-1: bloques (y misma dimensión) a los que un miembro del grupo cuenta como presente para la XP compartida y su bonificación, los contratos de caza, campamento y jefe, el bestiario y las recompensas de jefe. 0 = sin límite. |

La interfaz de configuración del servidor permite editar estos campos; sus valores pasan por `validated(...)` igual
que los demás.

## Alquimia (v42)

| Campo | Defecto | Límites | Descripción |
|---|---:|---:|---|
| `alchemyHerbalistEnabled` | true | booleano | Activa ventajas y XP de destilado; no desregistra pociones ni recetas. |
| `alchemyHerbalistRadius` | 8 | [0, 16] | Radio de detección cercana. Con 0 solo ayuda el Herbolista que abrió el soporte, hasta 32 bloques. |
| `alchemyBrewingSpeedBonus` | 0.5 | [0, 1] | Fracción de velocidad adicional: 0.5 = 50 % más rápido; 0 conserva el tiempo vanilla. |
| `alchemyDurationBonus` | 0.5 | [0, 1] | Duración adicional respecto de la receta original, sin aumentar potencia ni instantáneos. Tope de duración ampliada: 24 000 ticks. |
| `alchemyRoleXpPerBrew` | 4 | [0, 20] | XP base por elaboración con efectos, no por frasco ni por recogida. 0 desactiva la XP. |
| `alchemyXpWindowSeconds` | 300 | [10, 3600] | Ventana personal de rendimiento decreciente, persistente al morir/reconectar/reiniciar. |
| `alchemyXpFullRewardBrews` | 3 | [1, 20] | Elaboraciones con XP completa por ventana; después baja hasta cero, sin suelo positivo. |

Las potencias y duraciones base de las cuatro pociones se conservan en `AlchemyRules` y `docs/BALANCE.md`.
Los valores no finitos o negativos vuelven al defecto y luego se acotan en `validated(...)`.
Estas opciones se sincronizan y editan con la pantalla existente, con validación del servidor.
