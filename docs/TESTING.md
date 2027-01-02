# Pruebas de Aptitudes

> **Ronda de pruebas en partida (QA-1):** el orden recomendado para probar todo lo pendiente está en [`QA1_RONDA_PRUEBAS.md`](QA1_RONDA_PRUEBAS.md).

## Ejecutar las pruebas en local: usar `--no-daemon`

Con el demonio de Gradle activo, el ejecutor de JUnit puede fallar con
`java.lang.NoSuchMethodError: ... TestDescriptor.getAncestors()`. La causa es que el worker de pruebas carga el
`junit-platform-engine` 1.8.2 que trae la propia distribución de Gradle 8.14.3 en lugar del 1.10.2 del proyecto. No es un error del mod ni de `build.gradle`, y se reproduce también en `origin/main`.

Solución: ejecutar Gradle sin demonio.

```
./gradlew test --no-daemon          # Linux / macOS
.\gradlew.bat test --no-daemon      # Windows
./gradlew build --no-daemon         # lo mismo que hace el CI (build.yml)
```

Si el error ya aparece con el demonio, para el demonio con `./gradlew --stop` y vuelve a ejecutar. Comprobación del 2026-12-16 en esta máquina: `./gradlew test --no-daemon` terminó con **BUILD SUCCESSFUL**, 186 clases y 1120 pruebas, sin fallos.

## V91 — Revisión visual de Tres Torres

`FortressPaletteTest` comprueba estados deterministas por anillo y bioma, propiedades de escaleras
y camas y que solo el controlador nuevo requiere un bloque propio. `FortressLayoutTest` comprueba
los caminos por planta y escaleras, la llegada al tesoro, posiciones de cofres y apariciones,
determinismo con otro orden de consultas y el presupuesto de 9772 columnas, 197 111 celdas y
11 725 celdas en el chunk más denso. `exportFortressSchem` genera ese volumen y
`tools/fortress/preview.py` valida el NBT Sponge v3 contra cada vóxel antes de dibujar las plantas
y la isométrica. Importar el esquema en WorldEdit, comprobar las cuatro fachadas y recorrerlo a
altura de jugador sigue pendiente. [Procedimiento y revisión](V91_FORTALEZA_REVISION.md).

Verificación de la Fase 2, 2026-11-27: `.\gradlew.bat --offline build --console=plain` terminó con
**BUILD SUCCESSFUL**; `python tools/lang/check_lang.py`,
`gen_fortress_lang.py --check` y `gen_interface_lang.py --check` pasaron. El exportador y el visor
regeneraron y validaron `build/fortress.schem`. El build se repitió después de corregir la
accesibilidad de los cuatro cofres ocultos y terminó con **BUILD SUCCESSFUL** (1033 pruebas Java,
ningún fallo). No se ha probado en partida.

Verificación de la Fase 3, 2026-11-27: `.\gradlew.bat --offline build --console=plain` terminó con
**BUILD SUCCESSFUL**; `python tools/lang/check_lang.py` pasó. La prueba de caminos sigue pasando
con la arcada y las dos figuras nuevas. El exportador contó 197 111 celdas: 108 911 de despeje
y 88 200 de material. La nueva comprobación en `ThreeTowersFeature` omite la escritura de una
celda de despeje cuando el mundo ya contiene aire; aún no se ha medido MSPT ni probado en partida.

Pulido posterior: `FortressLayoutTest` comprueba que el alero se genera fuera del muro sin añadir
cimiento, que las torres conservan sus rutas y que el pavimento tiene parches variados.
`FortressPaletteTest` comprueba el degradado vertical. El exportador mide 10 246 columnas,
200 274 celdas y 11 726 en el chunk más denso. El visor compara el `.schem` con los vóxeles antes
de dibujar también las cuatro elevaciones. La comprobación en partida sigue pendiente.
Verificación del 2026-11-27: `.\gradlew.bat --offline build --console=plain` terminó con
**BUILD SUCCESSFUL**; `python tools/lang/check_lang.py` y `git diff --check` pasaron.

## V93 — Alarma y recorridos de campamentos

`CampLayoutTest` recorre las 28 variantes y comprueba accesos, cofres, vigía, terraza y espacio
de aparición para los encuentros. El GameTest de la alarma usa entidades reales en el servidor
y un jugador conectado en memoria. Comprueba la visión inicial, el modo creativo, la
separación entre sitios y el aviso a un guardia que llega tarde.

```powershell
.\gradlew.bat -I tools/testing/camp/runtime.init.gradle --offline runCampQa
```

El informe se escribe en `build/camp-qa/server/gametest.xml`.

La revisión visual usa un mundo plano nuevo con tramos de tierra a la misma altura o en
dos escalones. Ejecuta la `Feature` registrada y guarda pares de capturas con la cámara fija
a altura de jugador. El CSV distingue calentamiento, muestras y casos de rechazo. Los
chunks están cargados cuando empieza el cronómetro de cada colocación. El laboratorio
también coloca una acacia después de calcular la altura del terreno para reproducir el
orden de decoración entre vecinos. Comprueba la conservación de sus siete troncos en el
margen y el rechazo previo a la escritura cuando la acacia ocupa el camino.

```powershell
.\gradlew.bat -I tools/testing/camp/runtime.init.gradle -PcampVisualQa --offline runCampVisualQa
```

Los resultados quedan en `build/camp-qa/client/screenshots/` y `build/camp-qa/client/generation.csv`.

Para repetir solo las vistas de la nueva terraza, usa `-PcampVisualQa=terrace`. La prueba
comprueba la orientación de las dos subidas en Minecraft y mide la luz de bloque en el
mirador. Los resultados se guardan en `build/camp-qa/terrace-redesign/`.

Para comprobar los siete escondites, usa `-PcampVisualQa=stashes`. El cliente de laboratorio
genera un campamento por tema, compara las tablas de los dos cofres y verifica que retirar
la cubierta permite abrir el inventario y generar botín. Las capturas de cada cubierta se
guardan en `build/camp-qa/stashes/screenshots/`.

Con `-PcampVisualQa=scenes`, el laboratorio comprueba los escondites y verifica los bloques
característicos de las escenas secundarias, incluida la fogata apagada y la orientación de la
estantería. Guarda las vistas de día y de noche en `build/camp-qa/scenes/screenshots/`.

El modo natural crea un mundo normal dentro de `build/camp-qa/natural-<semilla>/`. Usa el
índice de decoración de Minecraft y una estimación de altura para seleccionar candidatos.
La generación del mundo coloca las estructuras. Se comprueban el índice de Aptitudes, el
material de la entrada y de la pista, las tablas de ambos cofres, el capitán y el tamaño del
grupo en llanura, desierto y sabana. También se comprueban los oficios, la persistencia y
el equipo de los centinelas según el anillo. La cámara toma vistas desde el acceso y desde el
interior de cada planta. Las semillas de referencia son 75 y 293.

```powershell
.\gradlew.bat -I tools/testing/camp/runtime.init.gradle -PcampVisualQa=natural -PcampWorldSeed=75 --offline runCampVisualQa
```

En la primera ubicación, el cliente y un jugador simulado en el servidor activan la alarma.
El laboratorio espera a que se descarguen el chunk y las entidades, vuelve a cargar la zona y
compara los identificadores y las etiquetas de alerta. Al derrotar al capitán, verifica que
ambos miembros del grupo completen el contrato correcto y mantengan a cero el de otro tipo.
Consulta `natural.csv`, `screenshots/` y el registro de la ejecución para ver los resultados.

La tarea `gradlew.bat exportCampSchems` escribe los esquemas y los planos de lectura por
capas en `build/camps/`. El plano usa la misma paleta que el esquema. En el juego el bioma,
el terreno y el anillo influyen en los materiales. La geometría se puede contrastar en
WorldEdit. El comportamiento del botín y de los encuentros se comprueba en Minecraft.

## V90 — Torre menor y campamentos

`TowerCompoundLayoutTest` recorre las dos formas de torre con tres grados de daño y verifica entrada, sótano,
cofres de los cinco pisos, cofre oculto, caseta y Centinela. `CampLayoutTest` recorre las 28 combinaciones de
forma y temática; comprueba capitán, cofres, pista del cofre oculto y puesto de vigía. `ContractRulesTest`
verifica que `CAMP_CLEAR` se añadió al final, que hay siete objetivos y que solo avanza el tipo correcto.
La lista manual está en [`V90_REDISENO_TORRE_CAMPAMENTOS.md`](V90_REDISENO_TORRE_CAMPAMENTOS.md).

Verificación del 2026-11-26: `gradlew.bat build` terminó con **BUILD SUCCESSFUL** (1028 pruebas Java
ejecutadas); `python tools/lang/check_lang.py`, `gen_interface_lang.py --check` y
`gen_guide_lang.py --check` pasaron. Los cuatro JSON de botín nuevos se parsearon. No se hizo
prueba en partida.

## V89 — Templo del Custodio desértico

JUnit `DesertTempleLayoutTest` comprueba cotas, puertas, espacio de aparición, botín de las cámaras y que la espiral solo llega al santuario después de abrir las dos rejas; `StructureLocateRulesTest` comprueba los 49 chunks por región y `TempleFlowRulesTest` los layouts añadidos 5 y 6. Se actualizó la expectativa de `DeepTempleLayoutTest` que antes trataba 5 como layout desconocido: ahora 5 y 6 son válidos, 7 sigue siendo desconocido. `./gradlew build` y `python tools/lang/check_lang.py` son las puertas de validación. Pruebas manuales pendientes: biomas, pirámides, rendimiento de generación, carga de chunks en distinto orden, recorrido completo, guardado/carga, cripta y salida. Detalle en [`V89_REDISENO_TEMPLO.md`](V89_REDISENO_TEMPLO.md).

Verificación del 2026-11-26: `gradlew.bat build --no-daemon` terminó con **BUILD SUCCESSFUL**; `python tools/lang/check_lang.py` pasó (4499 claves por idioma adicional, orden y marcadores correctos). El wrapper reutilizó las tareas de una compilación completa ejecutada inmediatamente antes; no se hizo prueba en partida.

## V84 — Osario Quebrado, Fases 0–6

Referencia en `20bc230`: `.\gradlew.bat build --offline --console=plain` terminó con **BUILD SUCCESSFUL**;
915 pruebas Java (151 clases), sin fallos ni omisiones. Las 59 pruebas de idiomas y los `--check` de idiomas
también pasan. `gen_mob_models.py --check` **devuelve 1** por diferencias binarias en los PNG de Osario y Custodio;
comparados en RGBA, ambos tienen **0 píxeles distintos**. No se regeneraron los recursos.

`python tools/models/archive_osario_v84.py` verifica 34 archivos previos y 13 del placeholder, sin sobrescribir
contenido distinto. Las sondas de Blockbench confirman el error de signo X para el torso y la equivalencia
lateral incorrecta del encargo. Informe, capturas, medidas y resultados en
[`V84_OSARIO_QUEBRADO.md`](V84_OSARIO_QUEBRADO.md).

En Fase 1 se comprobaron el editable GeckoLib nuevo y su exportación de diagnóstico: 30 huesos, 74 cubos,
dimensiones múltiplos de 0,5 u, altura 29,783 u, hombros 12 u, suelas y base funeraria en y = 0. Las 44 cajas
fraccionarias exportan seis caras UV no degeneradas, con coordenadas enteras al convertir a 2 px/u.
Reabrir el geo conserva la caja global del editable. Las pruebas estáticas de mandíbula y pulgar se restauraron;
no se crearon clips ni texturas. El validador no detecta partes separadas; los contactos entre articulaciones,
anclajes y piezas incrustadas están documentados en [`V84_OSARIO_FASE1.md`](V84_OSARIO_FASE1.md).
No se volvió a ejecutar Gradle en Fase 1: sus cambios están fuera de los recursos y código del juego.
La Fase 1 fue aprobada. En Fase 2 se verificaron 169 cubos, 30 huesos con los mismos pivotes y rotaciones,
dimensiones positivas múltiplos de 0,5 u, altura 29,783 u, hombros 12 u y los tres apoyos en y = 0.
Las 120 cajas fraccionarias exportan 720 caras UV no degeneradas, dentro de 128² y sin islas compartidas.
Comparadas las 169 cajas globales del editable con el geo reabierto: error máximo **0,00000646 u**.
La medición usa la geometría de cada cubo, excluyendo contornos invisibles del editor con cachés antiguas.
El núcleo a escala 1, 1,12 y 1,35 no penetra la estructura a tolerancia 0,01 u; prueba estática restaurada,
sin clips. El detector de partes separadas devuelve 0; los contactos intencionales se detallan en
[`V84_OSARIO_FASE2.md`](V84_OSARIO_FASE2.md) y sus JSON de evidencia. La Fase 1 aprobada conserva su SHA-256.
No se ejecutó Gradle en Fase 2; tampoco cambió código o recursos activos del juego.

La Fase 2 fue aprobada al autorizar la Fase 3. Se ejecutó
`python tools/models/blockbench/studies/osario_v84/fase3/check_assets.py`: sin fallos. (Script retirado en MEM-1; en el historial, `7134b6c`.)
La geometría, el rig y los hashes anteriores se conservan. Se verificaron atlas físico 256² / lógico 128²,
1014 caras a 2 px/u, márgenes de 1 px y cero solapes o píxeles transparentes dentro de caras. La composición
de cinco capas coincide con la base embebida y el PNG. Usa exactamente 25 colores, seis píxeles `#C9FFF0`,
162 píxeles de ectoplasma y máscara independiente de 84 píxeles (26 alfa 255, 58 alfa 160), solo en el núcleo.
La ampliación ×8 es NEAREST exacta; no se encuentran patrones de cara idénticos en la muestra de caras
con ancho y alto ≥ 4 px y área ≥ 24 px. El musgo ocupa aproximadamente el 1,063 % de la superficie expuesta muestreada de la masa.

Las capturas detectaron una limitación de la geometría aprobada: manubrio, esternón y mandíbula ocultan
gran parte del núcleo. Muestreo por rayos: 15,7 % frontal / 29,7 % en tres cuartos; son estimaciones de superficie,
no porcentajes exactos de pantalla. La propuesta virtual mejora esos valores a 42,5 % / 49,9 %, sin modificar
el modelo. Su pulso virtual a 1 / 1,12 / 1,35 no penetra la estructura más de 0,01 u. Se descartó adelantar
el núcleo por producir penetraciones durante el pulso. No se da por aprobado el criterio artístico de legibilidad. Evidencias y límites en
[`V84_OSARIO_FASE3.md`](V84_OSARIO_FASE3.md). La vista emisiva es una previsualización del editor;
la capa real y la retirada de píxeles de la base por GeckoLib se comprobarán durante la integración.
No se ejecutó Gradle en Fase 3 ni se cambiaron recursos activos del juego.
La Puerta 3 se cerró tras aplicar el ajuste autorizado. Pasó `check_assets.py --adjusted`. El núcleo tiene
holgura a escala 1,35, el esternón mantiene contacto con dos costillas y las 1014 caras conservan 2 px/u.

En Fase 4 pasó `python tools/models/blockbench/studies/osario_v84/fase4/check_clips.py`. (Retirado en MEM-1; en el historial, `7134b6c`.) Se comprobaron
10 clips y 10 042 claves en el editable, 2042 poses medidas en Blockbench, cierre de los tres bucles,
la huella final de 1,378 × 1,370 bloques y una Y mínima de −0,00601 u. Gradle no se ejecutó para la
autoría en el editor. La Puerta 4 fue aprobada. [Capturas y resultados de Fase 4](V84_OSARIO_FASE4.md).

En Fase 5, `gradlew.bat build --offline --console=plain` dio **BUILD SUCCESSFUL** con 924 pruebas JUnit
en 153 clases. Los cargadores reales de GeckoLib construyen 30 huesos, 169 cubos y los diez clips.
`OsarioStrikeRulesTest` cubre ventanas y deduplicación, sectores, discos, cápsula, pesos y fichas.
`OsarioResourcesTest` cubre los cargadores, UV, máscara, audio y subtítulos. También pasaron las 59
pruebas de idiomas, los siete generadores de traducción y `gen_mob_models.py --check`. La Puerta 5 fue aprobada.
[Informe de integración](V84_OSARIO_FASE5.md).

La Fase 6 usa un mod de laboratorio aislado mediante `tools/testing/osario_v84/runtime.init.gradle`.
Los GameTests ejecutan combate en Minecraft. Las series de FPS y MSPT comparan Osario V84, el Errante
y el placeholder previo. La [validación en Minecraft](V84_OSARIO_FASE6.md) recoge las pruebas, sus
límites y los criterios pendientes.

## V77 — Localizar estructuras

`/aptitudes locate custodian_temple` (o `temple`, `tower`, `bonfire_shrine`, `camp`) da las coordenadas de la más cercana ya generada; pulsa las
coordenadas para teletransportarte. `/aptitudes place custodian_temple` genera una en un sitio llano cerca de ti. Las estructuras
generadas antes de la V77 no están indexadas: los templos del Custodio «hondos» solo existen en terreno nuevo (chunks generados con la
V70 o posterior); en un mundo ya explorado usa `place` o viaja a terreno sin explorar. Rareza natural: desde la V77 el templo del Custodio se coloca
en una cuadrícula de regiones de 32×32 chunks (un chunk designado por región, determinista con la semilla); si ese chunk cae en
agua o en terreno con más de 4 bloques de desnivel, esa región se queda sin templo. **Desde INT-3**, `locate custodian_temple` y `locate three_towers` solo consultan el índice de
estructuras ya generadas y no fuerzan chunks (antes, un solo chunk de una estructura de 49 o 64 chunks podía congelar el servidor
varios segundos); en terreno sin explorar responden «Aún no hay … registrado» y sugieren `place`. `tower`, `bonfire_shrine` y
`camp` conservan la búsqueda activa región a región, que muestra el progreso.

### INT-3 — Localizar sin generación síncrona (verificación manual, pendiente)

`StructureLocateRulesTest` y `ThreeTowersResourcesTest` comprueban que el templo y la fortaleza no entran en la búsqueda activa.
En partida, con `/debug start` o el F3 a la vista:
1. Mundo nuevo, sin explorar: `/aptitudes locate custodian_temple` y `/aptitudes locate three_towers` responden **al momento** con
   «Aún no hay … registrado», sin bajón de MSPT ni chunks nuevos alrededor.
2. Tras `/aptitudes place three_towers` (o explorando hasta generar una), `locate three_towers` da sus coordenadas y se pueden pulsar.
3. `/aptitudes locate camp` sigue buscando en anillos con mensajes de progreso, sin congelar el servidor.

### GEN-1 — Informe de generación (verificación manual, pendiente)

Pruebas automáticas: `WorldgenReportRulesTest` y `StructureIndexNbtTest`. En partida, como operador:
1. **Mundo nuevo:** explora y ejecuta `/aptitudes worldgen report 5000`. Sale una línea por tipo de estructura, y los tipos sin
   ninguna dicen «ninguna».
2. **Tiempos:** tras `/aptitudes place camp`, el campamento cuenta con una medida más y tiempos mayores que 0.
3. **Guardado:** sal del mundo y vuelve a entrar: el informe da las mismas cifras.
4. **Mundo anterior a GEN-1:** las estructuras ya indexadas cuentan, pero sus tiempos salen con un guion.
5. **Medición:** repite con el mismo radio y la misma zona explorada en al menos 3 semillas y apunta las cifras.

Cómo leer las cifras: solo cuenta lo ya generado, así que explora todo el radio antes de comparar. El tiempo incluye la validación del
sitio, pero no los intentos rechazados, y es tiempo de reloj: varía con la carga del equipo. Una estructura grande a medio generar da
un tiempo más bajo que el real. `place` también suma muestras: para medir la generación natural, no lo uses en ese mundo.

## V76 — Arte de las armas de evolución

Automáticas: `python3 -m unittest discover -s tools/textures -p 'test_*.py'` (importador y validación) y
`python3 tools/models/gen_weapon_models.py src/main/resources/assets/aptitudes/models/item --check`. En partida (pendiente): 1) `/give @s
aptitudes:<rol>_weapon_master` para los 20 roles; 2) el icono del inventario y de la barra (32×32 reducido) se lee bien; 3) en la mano
(primera y tercera persona), en el suelo y en un marco el modelo 3D tiene volumen, la orientación correcta y no hay huecos ni caras
invertidas; 4) rendimiento con varias armas a la vista (los modelos tienen entre 235 y 430 piezas).

## V71 — Crónicas del Grimorio

Automáticas: `LoreFlowTest` (cada hook del juego revela entradas nuevas, un hook repetido no cambia el estado, el payload de
sincronización va y vuelve completo y rechaza tamaños absurdos), `LoreCatalogTest` (ids únicos, cada desbloqueo del juego revela entradas, tres visibles al inicio, textos en los
6 idiomas). En partida (pendiente): 1) abrir el Grimorio y ver «Crónicas» con 3/18; 2) iniciar la Niebla con el aldeano y
comprobar que aparecen «La Huella de los Caídos» y su crónica; 3) sobrevivir a dos Eclipses para revelar «El juramento sin cumplir»; lo mismo con la Lluvia de brasas, la caída del Custodio, la
cámara de diamante, el Eclipse (inicio y final) y la Cripta; 4) comprobar el desplazamiento de textos largos y el botón Volver.
5) **Avisos (MEM-1):** al convocar la Niebla o la Lluvia, al caer el Custodio, al completar la cámara de diamante, al sacrificar el
Damnorath y al terminar el Eclipse sale una línea morada en cursiva en el chat (una sola vez por jugador); al entrar con un
mundo antiguo no sale ninguna. Prueba automática: `guide/LoreNoticeRulesTest`.

## V70 — Templo del Custodio hondo

Automáticas: `DeepTempleLayoutTest` (subterráneo, sin puzle, sellos, alcanzabilidad por pisos con cada paso cerrado o abierto,
cripta como cuarto nivel y layouts antiguos sin cambios), `TempleFlowRulesTest` y `CryptLayoutTest` actualizadas.

Verificado en servidor dedicado (mundo plano, sin jugador): `/place feature aptitudes:custodian_temple` genera layout 4 con el sello
en el atrio, el patio, la rampa, el arco, el atrio, la sala de pruebas, la cámara del Custodio y la trampilla de la cripta en su
sitio, y las dos piedras selladas; sin excepciones tras guardar. No se cubren sin jugador el Autómata, las oleadas ni el clímax.

En partida (pendiente): 1) bajar por la rampa y entrar en el atrio; 2) vencer al Autómata y comprobar que se abre la escalera este;
3) superar las dos oleadas del Piso 2 (morir dentro reinicia la oleada); 4) bajar al Piso 3, abrir la Puerta con el Ancla y vencer
al Custodio; 5) abrir la cripta con la Llave del Velo; 6) probar con 2+ jugadores y revisar el aspecto (luz, techos, rampa).

## V69 — Llave del Velo y Cripta de la Niebla

Automáticas: `CryptRulesTest` (estados, trampilla, tamaño de oleada, mezcla y reinicio), `CryptLayoutTest` (plano sin regresión
del layout 1, casco, alcanzabilidad), `CryptResourcesTest` (receta, botín, texturas e idiomas), `CryptConfigValidationTest`
y `CryptLoreRulesTest`.

Verificado en servidor dedicado (mundo plano de 80 capas, sin jugador): `/place feature aptitudes:custodian_temple` genera el
templo con cripta (trampilla, sala de aire, escalera y puntos del clímax y del cofre en su sitio); tras `save-all` y reinicio la
trampilla sigue ahí y no hay excepciones. En terreno normal el feature falla si la pendiente es excesiva (comportamiento previo).
No se cubren sin jugador las oleadas ni el clímax.

En partida (pendiente): 1) fabricar la llave en la Mesa del gremio; 2) vencer al Custodio en un templo **nuevo** y comprobar la
trampilla en su cámara (sin llave: aviso; con llave: se abre y se consume); 3) bajar por la escalera, superar las tres oleadas y
el clímax; 4) morir dentro y comprobar que la oleada se reinicia sin gastar otra llave; 5) abrir el cofre y revisar el lore en
el grimorio; 6) probar con 2+ jugadores y con anillos altos. Los templos anteriores a V69 no tienen cripta.

## V68 — Gran Osario Quebrado y su trofeo

Automáticas: `OsarioBossRulesTest` (aparición, disolución, reparto, escudo y curas), `GreatOssuaryResourcesTest` (modelo,
animaciones, texturas y textos en los idiomas) y `BestiaryRulesTest` (14 entradas).

Verificado en servidor dedicado sin jugador: el mod arranca con el jefe registrado, `/summon aptitudes:gran_osario_quebrado`
lo crea, aguanta 1200 ticks sin excepciones, se disuelve solo cuando su sesión de Niebla es desconocida y han pasado
`osarioBossLingerTicks`, y su muerte sin daño de jugadores no reparte nada ni falla.

También verificado: los jefes sin sesión sobreviven al guardado y la recarga del mundo, un jefe con una sesión de Niebla
desconocida se disuelve en cuanto el reloj supera `osarioBossLingerTicks` y `kill` ejecuta la muerte (reparto y retirada de
acompañantes) sin errores. Para consultar entidades desde la consola hay que cargar antes el chunk
(`execute in minecraft:overworld run forceload add 0 0 32 32`); sin eso `execute if entity` dice «Test failed» aunque estén.

No verificado sin jugador: el gancho de aparición de `WorldEventManager`, los ataques con objetivo real, el reparto del
trofeo a jugadores conectados y todo lo que dibuja el cliente.

Pendiente en partida (autor), porque exige un jugador y el cliente:

1. **Aparición:** con `fogDurationTicks` en 1200 (mínimo) y `/aptitudes event start soul_fog`, a los 900 ticks (75 por
   ciento) aparece el jefe a 24–36 bloques de un jugador con aviso global y barra de jefe. Una sola vez por sesión. Con
   `osarioBossEnabled` en `false` no aparece.
2. **Combate:** los cinco ataques se ven y se esquivan con su aviso (zarpazo, anillo, latigazo, lamento desde la fase 2 y
   cosecha desde la fase 3). El lamento invoca 2 Errantes (máximo 4) y con ellos vivos el jefe recibe mucho menos daño.
3. **Reparto:** al derrotarlo, cada jugador con al menos el 10 por ciento de su vida en daño recibe 1 Cráneo del Gran
   Osario y de 6 a 10 fragmentos; quien casi no peleó no recibe nada. El trofeo no se puede aplicar a armas.
   **Invocaciones:** con al menos 6,8 de daño propio (2 por ciento de 340), el de los esbirros, el gólem o los lobos suma entero para
   llegar a 34; sin ese mínimo propio no hay trofeo aunque las invocaciones hagan todo el daño.
4. **Fin de Niebla:** si la Niebla cierra con el jefe vivo, sigue 5 minutos (6000 ticks) y se disuelve sin botín ni XP. Los
   Errantes invocados desaparecen con él y no sueltan Jirón.
5. **Bestiario y logro:** la entrada «Gran Osario Quebrado» (14.ª) se desbloquea con la primera muerte; «Cronista» pide 14.
6. **Aspecto:** el modelo es provisional; revisar escala (1,6 × 3,2), animaciones por ataque y legibilidad del aviso.

## Prueba de arranque del servidor (sin cliente ni jugador)

Comprueba que el mod carga en un Minecraft real: registros, recetas, avances, tablas de botín, mundo y las criaturas del
mod. No cubre cliente, GUI, combate ni sistemas por jugador (logros, bestiario, HUD): eso sigue siendo prueba en partida.

```bash
mkdir -p run && echo "eula=true" > run/eula.txt   # run/ está en .gitignore
( sleep 80
  for e in osario_quebrado errante_velado custodio_cuatro_llaves escorificador_hierro faceless_colossus dismantled_guardian ancient_automaton; do
    echo "execute in minecraft:overworld run summon aptitudes:$e 8 80 8"; sleep 1; done
  echo "tick sprint 1200"; sleep 40; echo stop ) | ./gradlew runServer --offline --console=plain
```

Esperado: `Done (…s)!`, «Loaded N recipes», «Loaded N advancements», siete «Summoned new …» y ningún `Exception` ni
`ERROR` propio. Son normales en desarrollo y se ignoran: «No data fixer registered for …» (entidades del mod),
`server.properties` ausente y los fallos de Yggdrasil por falta de red. Verificado el 2026-11-16 sobre `main` (v67): 1426
recetas, 1421 avances, arranque en ~9 s y las siete criaturas sin errores tras 1200 ticks.

## v67 — Tooltips de la pantalla de configuración

Automática: `ConfigTooltipRulesTest` (cada opción editable tiene descripción en es/en, sin porcentajes ni textos
huérfanos; búsqueda por nombre o descripción).

Validación en partida (pendiente):

1. Abre la pantalla de configuración (Mod Menu o el botón de ajustes): al pasar el ratón por el nombre de una opción
   aparece un cuadro con el nombre, la descripción y «Por defecto: …»; el cuadro no se sale de la pantalla y el texto se
   ajusta a su ancho.
2. Pasar el ratón por el campo de valor o por los botones **no** muestra el cuadro.
3. Busca por una palabra de la descripción (p. ej., «eclipse» o «mana») y comprueba que salen las opciones relacionadas.
4. Cambia el idioma a es, en, pt, fr y de y comprueba que las descripciones salen traducidas y caben en el cuadro.
5. Desplaza la lista con la rueda y comprueba que el cuadro corresponde a la fila bajo el ratón.

## v67 (G1–G4) — Grimorio y bestiario de pergamino

Automáticas: `BestiaryRulesTest`, `BestiaryRevealRulesTest` (revelado por muertes) y `GuideCardLayoutTest` (maqueta de la
carta).

Validación en partida (pendiente):

1. **Bestiario vacío:** abre el grimorio (K o el libro) → pestaña Bestiario: aparecen solo 13 casillas del mod, todas
   con «?» al principio; ninguna criatura de Minecraft.
2. **Revelado:** mata un Osario quebrado (`/summon aptitudes:osario_quebrado`): la página se abre con nombre, modelo y
   región; estadísticas, consejos, botín y lore dicen «N muertes más para revelarlo». Tras 3, 5 y 10 muertes se
   desbloquean por orden. Un jefe animado enseña todo menos el lore en la primera muerte.
3. **Custodio:** derrota al guardián de un templo sellado: aparece su página (botín: llave del templo).
4. **Carta:** el modelo gira, el nombre cabe en la cinta, el botín abre la ficha de los objetos del mod, y el texto no se
   sale con escalas de interfaz 1, 2, 3 y automática (ventana pequeña incluida).
5. **Pergamino:** todas las páginas (capítulos, recetas, sendas, buscador, marcadores, progreso) conservan el texto
   legible sobre el nuevo fondo y marco.
6. **Idiomas:** cambia a es, en, pt, fr y de y comprueba nombres, consejos, lore y pistas.
7. **Migración:** un mundo con muertes de Minecraft guardadas carga sin errores y las ignora.
7b. **Logro «Cronista»:** automática `BestiaryAchievementTest`. En partida: en la pestaña de avances «Aptitudes» aparece
   «Cronista» bloqueado; descubre las 13 criaturas (con `/summon`; el Custodio al derrotar a un guardián de templo) y, al
   desbloquear la última, se concede. Un jugador con el bestiario ya completo lo recibe al entrar al mundo. El capítulo
   «Logros» del grimorio dice 20 logros y menciona templos y bestiario.
8. **Arte del G5 (marco y piezas):** con las texturas de `textures/gui/guide_ui/`, comprueba en escalas 1, 2, 3 y
   automática:
   - La ventana muestra el marco con el ojo arriba y el libro abajo, sin deformarse al cambiar de tamaño.
   - El título (arriba a la izquierda) y las pestañas (arriba a la derecha, a 4 px del borde) no se montan sobre el marco
     de unos 6 px de forma que dificulte leerlos o pulsarlos; la lista de la izquierda queda pegada al marco sin pisarlo.
   - El retrato deja 7 px de marco y el modelo de la criatura no lo atraviesa (probar con un jefe grande).
   - La cinta del nombre muestra calavera y dragón en los extremos y un tramo central sin banderines duplicados, también con
     nombres largos.
   - Los dos filetes con rombo no pisan la última línea de estadísticas ni el título «Consejos».
   - La esquina dorada junto a «Muertes / Región» no tapa el texto.
   - Quita temporalmente la carpeta `guide_ui` del paquete de recursos: el libro vuelve al dibujo con rellenos y no falla.

## v67 (F7) — Habilidades nuevas de Bardo, Brujo abisal y Domador

Automáticas: `BardRulesTest`, `WarlockRulesTest`, `TamerRulesTest` (cifras de cada rol) y `RoleExtrasTest` (datos de los
veinte roles con habilidades nuevas).

Validación en partida (pendiente), con `/roles admin` para subir de nivel y evolucionar:

1. **Árbol (J):** en los tres roles, N1 y N2 cuelgan de la pasiva B; N3 y N4, de Presteza; Veterano y Ascenso muestran
   sus 3 nodos. Aprende cada uno y equipa las activas nuevas (13 por rol): salir y entrar conserva el equipamiento.
2. **Bardo (con un segundo jugador):** Armonía de grupo (menos daño para ti y el aliado cerca); Estribillo pegadizo (la
   habilidad tras una canción cuesta menos, solo una vez); Nota cortante; Arrullo; Coro (maná por aliado cercano);
   Estruendo; Pulso del compás (cura al matar); Marcha de victoria; Contrapunto (3 canciones distintas en 10 s); Gran
   final.
3. **Brujo abisal:** Sed de maldiciones (más daño a enemigos con veneno o lentitud); Sacrificio de sangre (necesita
   Corrupción); Mal de ojo (daño a los 3 s); Cadenas de sombra; Ansia de alma; Nube de pestilencia; Desesperación (por
   debajo del 30 % de vida, hechizos gratis 5 s); Forma demoníaca; Cosecha oscura; Fosa abisal.
4. **Domador (con 2–3 mascotas domadas):** Pelaje denso (absorción en las mascotas); Frenesí de caza; Convocar a la
   manada (teletransporta); Zarpazos coordinados; Cuidado veterano; Manto protector; Olfato de la manada; Furia animal;
   Vínculo de sangre; Llamada del rey. Comprueba que las mascotas de otro jugador no se ven afectadas.
5. **Rendimiento y seguridad:** con varios jugadores no sube el tick del servidor; al desconectarse, el estado de los
   roles se libera; al respecer, las pasivas dejan de actuar.
6. `extraSkillDamageScale = 0.5`: el daño de las habilidades nuevas baja a la mitad.

## v67 (F6) — Habilidades nuevas de Cambiaformas, Mago pistolero, Invocador de armas y Cazador

Automáticas: `ShapeshifterRulesTest`, `GunslingerRulesTest`, `WeaponSummonerRulesTest`, `HunterRulesTest` (cifras de cada
rol) y `RoleExtrasTest` (datos de los diecisiete roles con habilidades nuevas).

Validación en partida (pendiente), con `/roles admin` para subir de nivel y evolucionar:

1. **Árbol (J):** en los cuatro roles, N1 y N2 cuelgan de la pasiva B; N3 y N4, de Presteza; Veterano y Ascenso muestran
   sus 3 nodos. Aprende cada uno y equipa las activas nuevas (13 por rol): salir y entrar conserva el equipamiento.
2. **Cambiaformas (con 2 formas desbloqueadas):** Metabolismo y Sangre fría (solo transformado); Mordisco salvaje;
   Cambio relámpago (pasa a la siguiente forma y vuelve a humano tras la última); Piel de repuesto (absorción al volver
   a humano); Zarpazo múltiple; Presa fácil (+40 % al primer golpe tras transformarte); Furia de la bestia (velocidad
   de ataque, se quita al acabar); Tercer cambio (el siguiente Poder de la forma cuesta menos); Estampida primigenia.
3. **Mago pistolero:** Manos firmes (a 15 bloques o más); Cabeza fría (maná al azar); Bala aturdidora; Granada de
   pólvora (explota a los 2 s); Presión; Disparo a través; Sin remordimientos (la 6.ª bala recorta esperas); Doble
   pistola; Pulso de tirador; Ejecución (mata bajo el 25 % de vida, no a jefes).
4. **Invocador de armas:** Espadas afiladas (también en Andanada, Lluvia y Prisión); Equilibrio (3 o más espadas);
   Espada boomerang (ida y vuelta); Muro de espadas; Hoja de repuesto (invoca espadas al bajar del 30 %); Danza de
   acero; Filo perfecto (cada 10.º golpe); Armería viva (+2 espadas y ritmo doble); Eco de acero; Juicio de acero.
5. **Cazador:** Mira certera (a 12 bloques o más); Presa herida; Red de caza; Flecha explosiva; Trampero experto (las
   trampas duran más); Disparo en abanico; Cazador paciente (agachado y quieto 3 s); Vista de halcón (las presas
   marcadas brillan); Botín de caza (experiencia al matar presas marcadas); Cacería final (marca a 10 enemigos).
6. **Rendimiento y seguridad:** al desconectarse durante la Furia de la bestia, la velocidad de ataque vuelve a la
   normalidad; al respecer, las pasivas dejan de actuar; con varios jugadores no sube el tick del servidor.
7. `extraSkillDamageScale = 0.5`: el daño de las habilidades nuevas baja a la mitad.

## v67 (F5) — Habilidades nuevas de Druida, Mercader táctico, Monje y Chamán

Automáticas: `DruidRulesTest`, `MerchantRulesTest`, `MonkRulesTest`, `ElementalistRulesTest` (cifras de cada rol) y
`RoleExtrasTest` (datos de los trece roles con habilidades nuevas).

Validación en partida (pendiente), con `/roles admin` para subir de nivel y evolucionar:

1. **Árbol (J):** en los cuatro roles, N1 y N2 cuelgan de la pasiva B; N3 y N4, de Presteza; Veterano y Ascenso muestran
   sus 3 nodos. Aprende cada uno y equipa las activas nuevas (13 por rol): salir y entrar conserva el equipamiento.
2. **Druida:** Hierba alta (menos daño sobre hierba o tierra, no sobre piedra); Zarpas desgarradoras (daño cada
   segundo 3 s); Látigo de lianas (arrastra al enemigo); Rebrote; Letargo (cura al bajar del 30 %, no con golpes
   mortales); Rugido del oso; Roble firme (sin empuje); Forma de huargo; Flujo estacional (20 s sin daño); Despertar
   del bosque (necesita **un segundo jugador** para la curación a aliados).
3. **Mercader:** Monedero (a veces no gasta la esmeralda); Dividendos (cada 60 s con el mínimo); Moneda rebotona (salta
   hasta 3 enemigos); Subasta (más daño y esmeraldas al matar); Crédito (sin esmeraldas, las activas gastan maná);
   Caravana; Libro mayor (cada esmeralda gastada carga el siguiente golpe); Inversión; Cacería de recompensas (élites y
   campeones); Gran liquidación (gasta hasta 10 esmeraldas).
4. **Monje:** Manos vacías; Combinación (3.er golpe); Patada giratoria; Onda de chi; Cuerpo sereno (5 s sin golpes);
   Palma explosiva (explota a los 3 s); Punto de presión (golpes críticos al caer); Postura del tigre (resta armadura,
   se restablece al acabar); Eco de puño (cada 4.º golpe); Palma del vacío (carga 1 s inmóvil).
5. **Chamán (con 2–3 elementos dominados):** Cambio de marea (cambiar de elemento con la tecla correspondiente);
   Eco del elemento; Lanza, Muro y Tótem elementales con distintos elementos activos; Reacción en cadena y Fusión
   estable (solo si el Estallido activa una fusión); Forma elemental; Armonía (3 elementos distintos en 10 s);
   Elementos desatados.
6. **Rendimiento y seguridad:** al desconectarse durante la Postura del tigre, los enemigos recuperan su armadura; el
   Roble firme y el Cuerpo sereno se quitan al respecer; con varios jugadores no sube el tick del servidor.
7. `extraSkillDamageScale = 0.5`: el daño de las habilidades nuevas baja a la mitad.

## v67 (F4) — Habilidades nuevas de Lancero, Espadachín, Paladín y Nigromante

Automáticas: `LancerRulesTest`, `SwordsmanRulesTest`, `PaladinRulesTest`, `NecromancerRulesTest` (cifras de cada rol) y
`RoleExtrasTest` (datos de los nueve roles con habilidades nuevas).

Validación en partida (pendiente), con `/roles admin` para subir de nivel y evolucionar:

1. **Árbol (J):** en los cuatro roles, N1 y N2 cuelgan de la pasiva B; N3 y N4, de Presteza; Veterano y Ascenso muestran
   sus 3 nodos. Aprende cada uno y equipa las activas nuevas (13 por rol): salir y entrar conserva el equipamiento.
2. **Lancero:** Mantener la distancia (pega más a 3 bloques o más); Punta clavada (enemigos alcanzados por una activa
   quedan marcados 5 s); Jabalina (atraviesa y ralentiza); Muro de picas; Ensartar y Lanza ancestral (el golpe atraviesa
   al de detrás); Abanico de picas; Primer contacto (+30 % al primer golpe a cada enemigo); Doble estocada;
   Ráfaga de jabalinas (hasta 8 enemigos).
3. **Espadachín:** Duelo (exactamente un enemigo a 6 bloques); Filo penetrante (más daño a enemigos con armadura);
   Tajo ascendente; Molinete (desvía flechas); Racha de victorias; Salto de espadachín; Voluntad de acero (un golpe
   mortal te deja con 1 de vida, una vez cada 120 s); Estado de flujo (velocidad de ataque y esperas más cortas);
   Desenvainado (3 s sin atacar); Corte final (carga 1,2 s).
4. **Paladín:** Fe contra la oscuridad (menos daño de zombis y esqueletos); Triunfo compartido y Oración (necesitan un
   **segundo jugador**); Rayo de luz (cura al aliado o daña al enemigo, el doble a no-muertos); Golpe de escudo
   (aturde); Muro de luz (detiene flechas); Vínculo de escudo; Estandarte sagrado; Ira justa; Columna de luz.
5. **Nigromante:** Orden de ataque (los esbirros acuden al objetivo); Banquete (cura y maná cuando un esbirro mata);
   Mano de huesos; Sacrificio (falla sin esbirros); Aura putrefacta; Tierra maldita; Resurgir (un esbirro sobrevive una
   vez por minuto); Frenesí necrótico; Vínculo de huesos (el esbirro más cercano recibe parte del daño); Tormenta de
   almas.
6. **Rendimiento y seguridad:** con varios esbirros y jugadores no sube el tick del servidor; al desconectarse con Lanza
   ancestral activa, el alcance extra desaparece; los esbirros no se quedan sin objetivo tras Orden de ataque.
7. `extraSkillDamageScale = 0.5`: el daño de las habilidades nuevas baja a la mitad.

## v67 (F3) — Habilidades nuevas de Mago, Asesino, Herbolista e Ingeniero

Automáticas: `MageRulesTest`, `AssassinRulesTest`, `HerbalistRulesTest`, `EngineerRulesTest` (cifras de cada rol),
`CooldownBookReduceTest` y `RoleExtrasTest` (datos de los cinco roles con habilidades nuevas).

Validación en partida (pendiente), con `/roles admin` para subir de nivel y evolucionar:

1. **Árbol (J):** en cada rol, N1 y N2 cuelgan de la pasiva B; N3 y N4, de Presteza; Veterano y Ascenso muestran sus 3
   nodos. Aprende cada uno y equipa las activas nuevas (13 por rol): salir y entrar conserva el equipamiento.
2. **Mago:** Plenitud (con el maná al 80 % tus hechizos pegan más); Escarcha latente (los hechizos ralentizan); Rayo
   encadenado (salta hasta 3–5 enemigos); Escudo especular (el siguiente golpe de una criatura se anula y vuelve);
   Concatenación (tras 3 activas distintas en 8 s, la siguiente no gasta maná; en rango 2 tarda la mitad en recargarse);
   Tormenta de granizo; Reserva de emergencia (maná por debajo del 10 % → +40 %, una vez por minuto); Forma de arcano
   puro (mitad de coste y, al acabar, el maná cae al 20 %); Maná cristalizado (cada 100 de maná gastado, el siguiente
   hechizo explota); Nova estelar (carga 1,5 s y devuelve maná).
3. **Asesino:** Punto débil (más daño contra enemigos con veneno o lentitud); Eslabón (matar recorta la espera de la
   última activa y el HUD se actualiza); Humo cegador; Corte relámpago; Sombra persistente (al acabar la invisibilidad,
   el siguiente golpe pega más); Cadena de sombras; Veneno concentrado (Veneno II y más duración); Velo de muerte;
   Cosecha silenciosa; Noche eterna (ceguera y los monstruos no atacan).
4. **Herbolista:** Primavera (Bálsamo y Lluvia curan más); Polinización (aliados curados con Velocidad I y absorción);
   Semilla explosiva; Raíz curativa; Corteza viva (Regeneración al bajar del 35 % de vida); Plaga de langostas;
   Antídoto universal (tras limpiar un efecto, 5 s de inmunidad); Floración colosal; Raíz profunda (quieto 2 s:
   menos daño y espinas); Lluvia de semillas vivas. Necesita **un segundo jugador** para probar la curación a aliados.
5. **Ingeniero:** Aislante (explosiones, fuego y rayos duelen menos); Reciclaje (matar con mina, dron, Tesla o granada
   devuelve maná); Mina de proximidad (máximo 3, no rompe bloques); Dron de apoyo; Calor residual (explosión al acabar
   Sobrecarga); Domo protector (detiene flechas de esqueletos y reduce el daño dentro); Modo ahorro (−20 % de coste y
   +30 % de duración, también en la torreta); Exotraje (armadura, absorción y salto, sin empuje; al desconectarse
   durante el exotraje, el atributo desaparece); Cadena de montaje (recorta esperas); Torre Tesla.
6. **Rendimiento:** con varios jugadores usando minas, domos y Tesla, el tick del servidor no sube de forma apreciable.
7. `extraSkillDamageScale = 0.5`: el daño de las habilidades nuevas baja a la mitad.

## v67 (F2) — Habilidades nuevas del Bersérker

Automáticas: `BerserkerRulesTest` (cifras), `RoleExtrasTest` (datos, casillas libres, niveles por rango),
`LoadoutCodecV4Test` (equipamiento de 4 bits sin romper el formato de la v23) y `UnifiedTreeLayoutTest` (filas de
Veterano y Ascenso).

Validación en partida (pendiente), con un Bersérker y `/roles admin` para subir de nivel:

1. **Árbol (J):** Cicatrices y Sangre hirviente cuelgan de Sed de sangre; Hacha y Cadena, de Presteza; las líneas no
   cruzan nodos. Aparecen las secciones Veterano (niveles 34–38) y Ascenso (exige Maestro), con sus notas.
2. **Equipamiento:** equipa Hacha, Cadena, Tajos, Avatar y Ragnarök en las ranuras 1 y 2; sal y vuelve a entrar: se
   conservan. Un personaje con activas equipadas de antes de la actualización mantiene las suyas.
3. **Cicatrices:** recibe golpes fuertes (más del 15 % de la vida): salen gotas de sangre y los siguientes duelen menos.
4. **Sangre hirviente:** por debajo de la mitad de vida, tus golpes prenden fuego.
5. **Hacha:** atraviesa a varios enemigos en línea, los desangra 4 s y la estela vuelve hacia ti.
6. **Cadena:** arrastra al enemigo; el siguiente golpe en 3 s hace daño extra (partículas de sangre). Un jefe con
   resistencia total al empuje no se mueve, pero el golpe extra sí cuenta.
7. **Rugido:** un enemigo que te golpea de cerca queda con Debilidad (no más de una vez cada 5 s).
8. **Tajos:** tres tajos frontales; el sangrado sube hasta 3 cargas.
9. **Juramento:** al usar Furia pierdes un 10 % de vida, Furia dura más y tus golpes te curan.
10. **Avatar:** creces, no te empujan ni te ralentizan; al acabar, Debilidad I. Si te desconectas durante Avatar,
    al volver tienes el tamaño normal.
11. **Eco:** tras Torbellino (o Tajo sísmico), el siguiente golpe lanza una onda que daña a los enemigos de delante.
12. **Ragnarök:** saltas al punto que miras sin daño de caída; al aterrizar se abre la fisura, lanza a los enemigos
    y el suelo arde 4 s (no se prende fuego a bloques).
13. `extraSkillDamageScale = 0.5` en `config/aptitudes.json`: el daño de todas estas habilidades baja a la mitad.

## v66 — Auditoría, retiradas y arte de la nueva dirección

Pruebas automáticas nuevas:

- `network/RequestLimiterTest`: el limitador de frecuencia por jugador y acción acepta, rechaza y reinicia la ventana
  correctamente, trata cada acción y cada jugador por separado, tolera que el reloj retroceda y olvida al desconectar.
- `config/ConfigUpperBoundsTest`: los valores extremos de la configuración se acotan, el peor caso de compra de niveles de alma
  cabe en un entero y los valores por defecto no cambian con los máximos.
- Comprobaciones de recursos (con `--check`): `tools/textures/gen_role_icons.py`, `gen_hud_sprites.py`, `gen_boss_models.py`,
  `gen_mob_models.py`, `gen_node_icons.py` y `tools/lang/*`. `gen_tree_atlas.py --check` falla en `main` desde antes de v66
  (compara bytes de PNG y varía con la versión de Pillow); no lo causa ninguno de estos cambios.

- `logic/UnifiedTreeLayoutTest` (v67): secciones en orden y sin solaparse; Veterano y Ascenso no ocupan sitio sin
  nodos; nodos de senda dentro del lienzo y sin solaparse; conectores sobre los centros, con los engarces ocultos;
  filas centradas; barra de maestría dentro de su bloque. En partida (J):
  - el árbol completo se recorre con la rueda y Ctrl + rueda hace zoom;
  - las pestañas llevan a cada sección y se resaltan al desplazarse;
  - el minimapa salta a cada sección;
  - aprender la primera senda o una rama pide confirmación;
  - una senda descartada se ve apagada;
  - «Reiniciar» cobra 20 niveles y devuelve los puntos.
- Fichas de categoría (J): las cinco se distinguen por el emblema; al pasar el ratón cambian a `hover`; la activa
  lleva marco de oro y fondo de su color; el tooltip sigue dando el nombre. Probar a escala de interfaz 2, 3 y 4 (a 3
  puede verse alguna irregularidad leve por la doble densidad).
- Correcciones v66 tras la prueba en partida (sin pruebas nuevas; la barra de jefes conserva `BossHudLayoutTest`). En
  partida:
  - **HUD:** no hay barra de vida arriba a la izquierda. Sobre la barra de hambre aparecen el aguante y los recursos de
    rol, sin tapar las burbujas de aire al bucear.
  - **Esfera de maná:** de 14×14, con el maná actual dentro.
  - **Barra de jefes:** con el marco del kit y la barra roja de brasa.
  - **Fichas de detalle:** en el árbol y en J, el texto no pisa el marco de piedra.
  - **Pantalla K:** sin textos cortados ni encima de los marcos; los hitos alineados en las diez tarjetas.
  - **Talentos, Maestro y Definitivo:** fondo de piedra y marcos del kit. Arrastrar y hacer zoom no dibujan nada
    fuera del marco.
  - **Configuración del HUD (Mayús + O):** los interruptores cambian de pieza al pulsarlos.
- Pantalla de roles (J), kit «fantasía oscura v2» (sin pruebas nuevas: reutiliza `KScreenLayout.tiles`). En partida:
  los botones cambian a pulsado y desactivado; las pestañas muestran activa, hover y normal; la fila del rol
  seleccionado lleva el realce dorado sin tapar el icono; las cinco fichas de categoría se distinguen por color y su
  tooltip da el nombre; el filete de la ficha del rol tiene el rombo centrado; con anchos de 344 a 760 px nada se
  deforma ni se sale.
- `logic/KScreenLayoutTest`: la geometría de la pantalla K (10 tarjetas en 5 × 2 sin solaparse ni tapar la ayuda,
  barra e icono dentro de la tarjeta, columnas de Atributos sin solaparse, pestañas alineadas a la derecha) y el reparto
  de las piezas de 3 partes (cubre el ancho exacto, conserva los extremos y repite el centro). En partida, con K: las
  pestañas cambian de estado al pasar el ratón; las tarjetas muestran el icono en su casilla, los hitos y la barra; una
  habilidad al máximo usa el marco dorado y la que acaba de subir parpadea 2,5 s; en Atributos, las flechas ‹ › ajustan
  y la fila seleccionada no tapa el nombre; en la Hoguera aparecen el panel con brasas y el emblema. Sin el paquete de
  recursos (o renombrando `textures/gui/k_ui/`), la pantalla vuelve al dibujo anterior.
- `logic/TreeScreenLayoutTest` (conectores): las líneas de los conectores caen sobre los dos píxeles centrales de cada
  nodo, el tallo de la bifurcación sobre S4 y sus patas sobre S5x y S5y, los engarces quedan tras los nodos y la
  bifurcación no invade la columna vecina. En partida: al aprender cada escalón se enciende su tramo; al elegir S5x o
  S5y se enciende solo esa mitad de la bifurcación (y de la unión al aprender S6); a escala 3 en 1080p la ventana cabe
  sin barra de desplazamiento.
- `logic/TreeScreenLayoutTest` (kit «Berserker»): además, el estiramiento anclado de los paneles (cubre el tamaño
  exacto, conserva las dos mitades, rellena desde antes del centro sin copiar grietas ni marco, y en 344 px de alto las
  juntas de los ladrillos siguen en fase) y la barra de maestría bajo los botones en todos los anchos. En partida: con
  ventana ancha (520) y estrecha (418), el panel de piedra no muestra grietas repetidas ni costuras; la maestría marca
  las casillas llenas; los botones Equipar, Reiniciar y Cerrar dejan ver su icono a la izquierda del texto.
- `logic/TreeScreenLayoutTest`: la geometría de la pantalla del árbol cabe en la ventana con anchos de 426 a 1000 px, ningún
  elemento se solapa, las dos opciones de la bifurcación son simétricas, y el desplazamiento y el centrado son correctos.
- `role/RespecRulesTest`: el coste del reinicio del árbol (por defecto 20 niveles fijos; base + por punto, redondeo hacia arriba,
  tope, valores no finitos o desbordados) y la comprobación (desactivado, no disponible, nada que reiniciar, niveles insuficientes, creativo gratis).
  En partida: con puntos gastados, «Reiniciar» muestra el coste, pide confirmación, cobra 20 niveles y devuelve los puntos; sin
  niveles suficientes queda desactivado con el aviso en rojo.
- `tools/textures/gen_tree_ui.py --check`: las 50 piezas del árbol coinciden con el arte fuente.

Validación en partida (pendiente):

0. **Pantalla del árbol.** En J, elige un rol y pulsa «Sendas»: aparecen las tres sendas en columnas con S1–S7, la cabecera con
   el icono, el nivel, los puntos y la barra de experiencia, la barra de maestría, la habilidad definitiva y la ficha de detalle.
   Comprueba con escala de interfaz 2, 3 y 4 (en la 4 la pantalla se desplaza con la rueda). Haz clic en un nodo: se selecciona
   y la ficha cambia; con el cursor encima sale el detalle completo. Aprende un nodo disponible: pide confirmar la senda la
   primera vez y la rama en S5; las otras dos sendas quedan oscurecidas. Un nodo activo ya aprendido muestra «Ran. 1» y «Ran. 2».
   (v67: esta vista se integró en el árbol unificado de J; la opción `newTreeScreen` ya no existe.)

1. **Iconos de rol.** Abre J, Sendas y el grimorio: cada uno de los 20 roles muestra su icono nuevo (16×16, legible). Las
   insignias de firma y definitiva, y los tooltips de objetos, siguen con el sello anterior.
2. **Marcos de casilla.** En la barra de habilidades, cada casilla usa el marco de la categoría de su rol: lista (color),
   en espera (gris con humo), sin energía (azul), seleccionada durante el efecto de lanzamiento (borde dorado) y la
   definitiva con su marco propio. Las casillas vacías conservan el dibujo anterior. Comprueba con escala de interfaz 2, 3 y 4.
3. **Esfera de maná.** Con barras Souls activadas y desactivadas: la esfera aparece junto a la hotbar (a la izquierda), se
   llena de forma continua al regenerar y vaciarse, y el texto «Maná a/b» queda a su izquierda. La vida y el hambre de
   Minecraft (modo clásico) o las barras de vida y aguante (modo Souls) no cambian. No debe solaparse con la mano secundaria.
4. **Retirada del datapack de talentos.** Abre un mundo guardado antes de v66: carga sin errores, J no muestra el botón
   «Talentos del pack» y los puntos gastados en ramas de datapack vuelven a estar disponibles. Un datapack de talentos
   antiguo en la carpeta `datapacks` no produce errores ni efectos.
5. **Retirada del Coloso de Hierro.** `/summon aptitudes:iron_colossus` ya no existe y el huevo de aparición no aparece en la
   pestaña de objetos. Un mundo con esa entidad cargada carga sin errores (se descarta).
6. **Limitadores.** Pulsa muy rápido la tecla de accesorios: la pantalla se abre una vez. Invita al mismo jugador varias veces
   seguidas: solo se acepta una invitación cada segundo. Las pantallas de estadísticas y contratos siguen respondiendo con
   normalidad al uso humano.
7. **Máximos de configuración.** Pon `levelCostMax` o `miningXpStone` a un valor enorme en `aptitudes.json` y arranca: el
   valor se reduce a su tope (10 000 y 100 000) y el juego funciona. Los valores por defecto no cambian.

## v65 — Pruebas nuevas

- `ability/TranceRulesTest`: ganancia con tope, sintonía llena y ventana del trance (con duración configurable).
- `event/ExpeditionProgressRulesTest`: metas por módulo, radio de la zona, caducidad y ganancia de fragmentos del grupo (sin restar al gastar).
- `event/ExpeditionRulesTest` (existente): composición y modificadores de la semilla.
- `souls/SoulStainRulesTest` (existente, con el porcentaje configurable).
- `elite/GlyphRulesTest` (ampliado): los afijos Espinoso y Abrasador tienen forma propia y distinta.
- `event/EmberMobRulesTest` (actualizado): los pesos incluyen al Escorificador de Hierro y el piglin zombi baja a 15.
- `world/BossArenaLayoutTest` (ampliado): las ruinas del Coloso cubren su sitio de invocación; el límite de celdas del muro sube a 200.
- `config/V65ConfigValidationTest`: valores por defecto (sin cambio de comportamiento) y límites de las opciones nuevas.
- `contract/ContractTierRewardsTest`: recompensas por nivel de reputación (esmeraldas, fragmentos y vales).
- `contract/TrophyContractRulesTest`: tipo al final del enum, dificultades, pago fijo, objetivos y guardado (ECO-2).
- `world/EconomyEcoTwoResourcesTest`: receta de la ficha y Damnorath garantizado en el cofre (ECO-2).
- `contract/ContractAdvanceRulesTest`: un suceso sin objetivo (Nether, criaturas nuevas, expedición) hace avanzar las ofertas sin objetivo (objetivo −1); con objetivo 0 nunca avanzarían (regresión del tablón por niveles).

Todo lo anterior se ejecuta con `./gradlew build`. Las pruebas de servidor (`Expeditions`, `Trance`, fases de
los jefes) no existen: dependen de Minecraft y se validan en partida.

### Escorificador de Hierro · Pruebas en partida pendientes

1. Invocar con `/summon aptitudes:escorificador_hierro`, usar el huevo y revisar la ficha del bestiario. Comprobar
   la aparición natural en el Nether y en la Lluvia de brasas.
2. Revisar la carga de geometría y textura, la altura visual de 3,25 bloques, la boca de la chimenea y la
   lectura de ojos, horno y puños desde varios ángulos.
3. Revisar `idle`, `walk`, la entrada y salida de `slam`, el apoyo de los pies y el paso de los puños junto al
   suelo. Comparar el tick de daño con el contacto visual del puño, también cuando el daño se rechaza.
4. Probar selección y alcance con la caja de 1,4 × 2,7 bloques (MOB-3), escalones, terreno irregular, obstáculos y pasos
   bajos. Repetir con varias entidades en cliente y servidor separados.

## v63d — Correcciones: aldeano del gremio, modelos y esferas

1. Aldeano del gremio: en un mundo con operador, `/summon minecraft:villager` junto a dos
   `aptitudes:guild_desk`. Tras unos 90 segundos, `/data get entity @e[type=villager,sort=nearest,limit=1] VillagerData`
   debe dar `profession: "aptitudes:guildmaster"`. Verificado por Claude en el cliente de desarrollo.
   (Control: un atril de vanilla da bibliotecario en ~90 s con el mismo método.)
2. Modelos: los tres jefes se ven con más piezas que antes. Verificado por Claude en el cliente de desarrollo
   (Coloso con espadón y armadura, Guardián y Autómata con sus barras).
3. Esferas del Autómata: la esfera ahora se dibuja como bola de fuego. Verificado por Claude solo de forma
   parcial: sus golpes restan vida al jugador (22 → 13), pero no se consiguió un encuadre con la esfera a la vista.
   Compruébalo tú: el Autómata lanza esferas visibles, y una esfera que golpeas vuelve hacia él y lo aturde.

## v63c — Guardián Desmontado y Autómata Antiguo

Automáticas: `boss/PieceBossRulesTest` y `guide/BestiaryRulesTest` (nueve jefes en el bestiario).

1. `/summon aptitudes:dismantled_guardian` y `/summon aptitudes:ancient_automaton`: ambos se ven con su barra
   y sus nombres en el idioma del juego.
2. Guardián: golpea solo la pieza activa (yelmo primero). Al romperla sale el aviso «… rota!» y pasa a estar
   activa la siguiente. Con las tres caídas aparece «El núcleo queda expuesto!» y el núcleo recibe más daño.
   Reinicia el mundo con una pieza rota: se conserva.
3. Autómata: una esfera que lo alcanza sin ser devuelta le hace daño normal. Golpea la esfera para devolverla;
   si vuelve y le da, aparece «¡Aturdido!» y recibe el doble de daño durante 5 s. Fase 2: el rayo se corta
   contra bloques sólidos y no lo empujan los golpes.
4. Venciendo a cualquiera de los dos, la página aparece en el bestiario con botín.

Verificado por Claude en el cliente de desarrollo: invocación, nombres y barras (ver capturas). El combate
(piezas, esferas, aturdimiento y rayo) aún no se ha probado en partida.

## v63a — Jefes animados con GeckoLib (C4)

Automáticas: `boss/BossMoveRulesTest`. Recursos: `python3 tools/models/gen_boss_models.py src/main/resources/assets/aptitudes --check`.
Para el Coloso, `boss/FacelessColossusCombatTest` comprueba la altura contra el modelo, las duraciones contra los clips
y las bandas verticales de los golpes.
Atlas y emisión del Coloso: `python3 tools/textures/gen_faceless_glowmask.py src/main/resources/assets/aptitudes/textures/entity --check`.

1. Arranca con GeckoLib 4.7.7 (sin ella el juego indica la dependencia que falta).
2. `/summon aptitudes:faceless_colossus` o su huevo: se ve el modelo, camina con animación y muestra la barra.
3. En supervivencia: avisa antes de cada golpe (barrido, círculo de críticos, humo) y el golpe llega al
   acabar el aviso. Sal del arco o del círculo para esquivar. Al alcanzar 2/3 de vida, comprueba la
   animación de transición, la armadura agrietada, la emisión y la embestida.
4. Comprueba que el atlas agrietado permanece al recuperar vida, en fase 3, después de recargar el mundo
   y al volver a seguir a un Coloso que ya cambió de fase. (Ya no hay reinvocación: los sellos se retiraron.)
5. Verifica el giro de cabeza al caminar, la pose del casco durante acciones, el aturdimiento, el botín
   y la página «El Coloso Sin Rostro» del bestiario.
6. Activa F3+B y comprueba la caja en reposo y en un paso de 2 × 3,5 bloques. Rodea al Coloso durante el aviso
   y comprueba que no gira para seguirte hasta el impacto. Prueba un muro y un piso elevado entre ambos.
7. En fase 2, provoca la embestida desde 5–18 bloques. Comprueba un único golpe si hay contacto, que esquivarla
   lateralmente evita el golpe y que una pared la detiene. Comprueba que completa el recobro y que el stun
   puede interrumpir el ataque aunque cambie de fase en el mismo momento.

Verificado por Claude en el cliente de desarrollo: puntos 1–3 (render, barra y golpes recibidos).

### Coloso Sin Rostro · Cierre técnico de 2026-11-22

Ejecutadas doce pruebas en un servidor GameTest real de Minecraft 1.21.1 con GeckoLib 4.7.7.
El informe `build/coloso-qa/server/gametest.xml` registra cero fallos. Cubren el tajo en el tick 18,
el golpe descendente en el tick 28, la dirección y recuperación, embestida con un único impacto,
paredes, esquiva lateral, cambio de fase durante el aturdimiento, cancelación frente a objetivos
creativos, NBT de fase y velocidad, selección de la corona, un pasillo de 2 × 3,5 bloques y adquisición
y persecución con la entidad registrada. El banco restringe el repertorio en los escenarios de ataques
para comprobar cada golpe por separado. La prueba de adquisición usa la entidad registrada completa.

Dos clientes reales conectados por LAN coincidieron en 15 pares de estado de animación y armadura.
Cada cliente comprobó los ocho estados exigidos por el laboratorio. El observador capturó además el retorno
a `walk` tras la embestida.
Se comprobaron los siete clips, ambos atlas, la capa emisiva y la caja 1,6 × 3,4. Las capturas de ambas
vistas, incluidas las capturas de impacto, están en `build/coloso-qa/{host,peer}/screenshots/` y los registros en
`build/coloso-client-{host,peer}-verified.log`. El cliente de pruebas usa una GTX 1050 Ti a 960 × 540.

Se reabrió desde disco el mundo guardado por `host`. La entidad conservó fase 2 y armadura agrietada,
con registro `COLOSO DISK RELOAD PASS` en `build/coloso-client-reload.log`.

La integración de la rama antigua `codex/coloso-auditoria-main` conserva la caja 1,6 × 3,4 y el controlador
único ya integrados en `main`, con los clips y el editable vigentes. Sus propuestas anteriores de otra
anchura, dos controladores y una embestida más larga quedan resueltas por la implementación comprobada.
La corrección pendiente se aplica al mantenimiento del impulso durante la ventana actual de ocho ticks.

Reproducción desde un worktree aislado con Java 21. Cada comando de cliente se ejecuta en su terminal.
Arranca `host`, espera `COLOSO LAN READY` en su registro y arranca `peer`. Ambos cierran al terminar.
La reapertura `reload` utiliza el mundo guardado por `host`.

```powershell
.\gradlew.bat -I tools/testing/coloso/runtime.init.gradle runColosoQa --offline --no-daemon --console=plain
.\gradlew.bat -I tools/testing/coloso/runtime.init.gradle -PcolosoQaClient=host runColosoClientQa --offline --no-daemon --console=plain
.\gradlew.bat -I tools/testing/coloso/runtime.init.gradle -PcolosoQaClient=peer runColosoClientQa -x compileJava -x compileClientJava -x compileColosoQaJava -x compileColosoClientQaJava --offline --no-daemon --console=plain
.\gradlew.bat -I tools/testing/coloso/runtime.init.gradle -PcolosoQaClient=reload runColosoClientQa --offline --no-daemon --console=plain
```

El mod de pruebas se añade solo a la invocación con `-I`. Sus mundos y salidas se guardan bajo `build/coloso-qa/`.
El puerto 25592 pertenece a la sesión LAN del laboratorio. Las comprobaciones de recursos se repiten con
`gen_boss_models.py` y `gen_faceless_glowmask.py`, ambos con `--check`.

Los arranques también muestran avisos previos de modelos de `sunset_astrolabe` y `resonador_del_umbral`,
y del avance `summon_eclipse`. El diagnóstico del Coloso conserva estos mensajes en los registros de Minecraft.

## v64 — Templos sellados y Vasos de vida (K6)

Automáticas: `temple/TempleRulesTest` y `temple/VesselRulesTest`. Texturas:
`python3 tools/textures/gen_temple_blocks.py src/main/resources/assets/aptitudes/textures/block --check`.

1. V87: ya no hay Sello, puzle ni Llave del templo. Coloca un Templo del Custodio con `/aptitudes place custodian_temple`
   y baja hasta el Piso 3 (ver el guion de la V70). El controlador es un bloque oculto de aspecto de pizarra: no tiene interacción.
2. Antes de vencer al Custodio, clic derecho en el Relicario: «El Relicario está cerrado. Se abrirá cuando caiga el guardián del templo.»
3. Las puertas entre fases son Rejas de la Vigilia (barrotes de hierro negro, irrompibles); se abren al vencer al Autómata y la sala de pruebas.
4. Vence al Custodio: el Relicario se abre solo al hacer clic derecho (sin llave), da el logro «Sin sello» y un Vaso de vida; un segundo
   intento dice que ya lo tomaste; otro jugador recibe el suyo. El Custodio suelta las cuatro llaves de cámara, pero ninguna llave del templo.
5. Usa el vaso en supervivencia: vida máxima +2 (20 → 22) y logro «Corazón colmado». Muere, desconéctate
   y vuelve: se conserva. Una copia del mismo vaso (creativo) se rechaza. Con 5 vasos, el sexto no se usa.
6. Cambia `lifeVesselMax` a 2 y a 0: la vida extra se ajusta y 0 impide usar vasos.

Verificado por Claude en el cliente de desarrollo: puntos 1, 2, 4 y 5 (salvo muerte, copia y tope).

## v62 — Armas 3D y objetos (K4)

Automáticas: `logic/ItemStatRulesTest`. Generadores con `--check`:
`python3 tools/models/gen_weapon_models.py src/main/resources/assets/aptitudes/models/item --check` y
`python3 tools/textures/gen_role_glyphs.py src/main/resources/assets/aptitudes --check`.

1. Toma un arma de evolución y otra de rol (p. ej. `/give @s aptitudes:berserker_weapon_master` y
   `aptitudes:holy_hammer`). En la barra y el inventario se ven planas; en la mano (primera y tercera
   persona), en el suelo y en un marco tienen volumen y la misma orientación que el icono.
2. Tooltip: sello del rol junto a «Arma de rol» u «Objeto de rol»; daño por segundo en las armas cuerpo
   a cuerpo (mandoble del Bersérker: 10; martillo sagrado: 7,2); cifras de daño, alcance y recarga en
   bastón, pistola, tomo, revólver, sello y talismán; línea de rareza con su color.
3. Con un paquete de recursos que borre un `*_3d.json`, esa arma vuelve a verse plana sin errores.
4. Compara los iconos con la versión anterior: mismos dibujos con destellos y veta.

Verificado por Claude en el cliente de desarrollo (xvfb): carga sin avisos de modelos, iconos 2D en la
barra, martillo con volumen en primera persona y tooltips del punto 2.

## v61 — Grimorio (K3)

Automáticas: `guide/BestiaryRulesTest` (catálogo, desbloqueos, topes y saneado) y `guide/GuideRulesTest`
(buscador sin tildes, marcadores, porcentajes y progreso de sendas). Desde la v81 el grimorio no lleva ilustraciones de cabecera.

1. Abre el grimorio en un mundo nuevo: pestañas Bestiario, Progreso, Buscar y Marcadores a la derecha
   del título, más Tutorial si hay un paso pendiente (lleva al capítulo recomendado y lo indica en amarillo).
2. Mata un zombi: aviso «Bestiario: nueva página» y sonido. En Bestiario, su icono deja de ser «?»; la
   página muestra el modelo (sigue al ratón), Vida 20 · Armadura 2 · Daño 3, «Vulnerable a Castigo», el
   consejo y el botín. Las páginas cerradas no se abren ni aparecen en el buscador.
3. Mata una élite y un campeón: se abren Élite y Campeón además de la criatura. Vence a un jefe propio:
   se abren su página y la de la criatura base, pero no las de élite. En grupo, un compañero a menos de
   64 bloques recibe las mismas páginas; uno lejano o en otra dimensión, no.
4. Muere, desconéctate y reinicia: el bestiario se conserva. Con `/advancement grant` sobre un logro de
   Aptitudes, reabre el grimorio: Progreso actualiza el recuento (petición limitada a una por segundo).
5. Buscar: «hoguera», «HOGUERA» y «éter»/«eter» dan resultados; capítulos, objetos, criaturas
   descubiertas y roles llevan a su página y «Volver» regresa a la búsqueda.
6. Pulsa ☆ en un capítulo, objeto, criatura y rol; aparecen en Marcadores (tope 24) y se quitan con ×.
   Edita `guideBookmarks` con un id inválido: se descarta al cargar.
7. En el capítulo Sendas, pulsa un rol: tres filas S1–S7 con iconos, rangos propios en dorado y la
   piedra angular con borde morado; el tooltip muestra nombre, escalón, nivel y descripción.
8. Con el grimorio en el inventario, pasa el ratón por un objeto de Aptitudes: el tooltip indica «U: ver
   en el grimorio». U abre su ficha y Esc vuelve al inventario. Sin grimorio, con algo en el cursor o
   escribiendo en el buscador del modo creativo o en un yunque, U no hace nada. En un cofre, el cofre se
   cierra antes de abrir la ficha.
9. Repite en alemán a 426×240: pestañas, cabeceras y filas caben sin solaparse.

## v60 — Arenas con niebla (K2, fase 2)

1. Genera una Torre, un Santuario y un Campamento en terreno nuevo. En Supervivencia,
   entra en la sala de cada jefe. En la torre sal por completo del hueco de la escalera.
   Comprueba que la niebla cierre los pasos y que suene el tema solo para quien entra.
2. Con dos jugadores, deja a uno atravesando el perímetro mientras el otro entra.
   El cierre debe esperar. Una vez cerrado, si uno sale y otro queda dentro, la niebla
   se mantiene. Prueba creativo y espectador como únicos visitantes.
3. Antes de entrar, pon un bloque sólido en un hueco y una antorcha o agua en otro.
   La niebla no debe borrar ninguno. Retira el obstáculo no sólido y comprueba que cierre.
   Durante el encuentro prueba romper la niebla y moverla con un pistón.
4. Vence al jefe, vuelve a probar tras morir o salir de la sala y reinicia el servidor
   con el muro cerrado. Comprueba que solo se retira la niebla, que el tema se corta
   al salir y que los jefes de estructuras antiguas y el Heraldo siguen sin muro.

## v60 — Mejora de frascos (K2, fase 1)

1. En Supervivencia, descansa en una Hoguera y abre **Frascos**. Coloca un Estus, un núcleo
   de jefe y 8 Fragmentos de alma. Comprueba la vista previa y confirma. Debe quedar el mismo
   objeto con rango I, seis cargas máximas y curación de 10, a cambio de esos materiales.
2. Repite con Éter y dos rangos. Prueba núcleos de diferentes jefes. Bebe hasta agotar el frasco:
   consume una carga por uso, el objeto vacío sigue en el inventario y descansar lo rellena.
   Mejora un frasco usado y verifica que gane una carga sin borrar los usos gastados.
3. Deja materiales de sobra y confirma dos veces con la misma oferta. Solo debe cobrarse una vez.
   Cambia un ingrediente antes de confirmar, intenta usar un material incorrecto, aléjate,
   rompe la Hoguera o cambia de modo con la pantalla abierta. No deben gastarse materiales.
4. Comprueba el tope por defecto y cambia `flaskUpgradeMaxRank` a 0 y 3. Revisa que reducir el
   tope no reduzca mejoras adquiridas. Prueba cerrar con ingredientes dentro, morir,
   desconectar, reiniciar y entregar el frasco a otro jugador. El rango y las cargas deben
   seguir al objeto y la operación no debe modificar XP ni inventarios de otros jugadores.
5. Repite con dos jugadores en la misma Hoguera y con la interfaz en alemán a 426×240.
   Cada jugador debe ver sus propias ranuras y la vista previa debe distinguir vida y maná.

## v59 — Barra de jefes (K1, fase 1)

1. Entra a menos de 32 bloques de un jefe de Aptitudes. Verifica que el panel inferior centrado
   muestre su nombre y porcentaje de vida. Baja su vida a dos tercios y luego a un tercio.
   Comprueba que cambie de fase y que la barra de este jefe aparezca una sola vez.
2. Acércate a dos jefes y a un campeón común. Los tres deben compartir panel, sin fase para el
   campeón común. Con más de cuatro, verifica el recuento adicional y que se muestren los más cercanos.
   Comprueba que un jefe tenga prioridad sobre campeones comunes aunque esté más lejos.
   Repite cerca de un jefe de Minecraft y comprueba que conserve su propia barra superior.
3. Con dos clientes, deja a uno cerca del jefe y al otro fuera de 48 bloques o en otra dimensión.
   El panel solo debe aparecer para quien se acerque. Aléjate más de 48 bloques, cambia de dimensión,
   muere o desconéctate. Comprueba que el panel se limpie y se recupere al volver al encuentro.
4. Alterna F1 y prueba en creativo y espectador. Reduce la ventana, desplaza la barra de habilidades
   con Mayús + O y activa un Eclipse. Comprueba que el panel se ajuste y que los avisos se puedan leer.
   Repite en alemán y verifica los textos, incluidos los porcentajes.

## v59 — Disposición e indicadores (K1, fase 2)

1. Entra con un archivo de cliente anterior a v59 y comprueba que se mantengan escala, desplazamiento
   y anclaje clásico. Abre Mayús + O y elige Clásico, Centrado y Compacto. Comprueba los tres con
   el HUD de habilidades visible, arrastra la vista previa, cambia la escala y pulsa Hecho.
2. Sal y vuelve a abrir el juego. Verifica los ajustes y que Restablecer recupere Clásico, escala
   100 % y desplazamientos cero. Repite con un id desconocido y valores `null` en las opciones
   nuevas. Comprueba los botones a 426×240 y en alemán. Abre K y verifica sus 10 tarjetas.
3. Activa Modo minimalista y gana XP, inicia un combo y prueba el tutorial. Comprueba que los
   avisos secundarios desaparezcan mientras se ven habilidades, jefes, eventos y miembros del
   grupo. Desactívalo y verifica que se restauren las preferencias individuales.
4. Cambia la vida y el maná, daña a un jefe, cruza un anillo de Amenaza y sube una habilidad.
   Verifica el llenado progresivo, el aviso que aparece y se desvanece y el pulso de nivel.
   Repite con Animaciones del HUD desactivadas. Comprueba F1, muerte y reconexión.

## v58 — Cambiaformas

1. Con Cambiaformas, activa la forma de murciélago y cambia a tercera persona con F5. Revisa que
   se vea el modelo y bata las alas al moverse. Comprueba la forma desde otro cliente.
2. Usa el poder de la forma mirando en diagonal hacia arriba, gira en el aire y comprueba que
   cambie el rumbo. Prueba contra una pared y al volver a humano durante el vuelo. Repite al
   morir o cambiar de dimensión y comprueba que se cancelen los impulsos.
3. Prueba la gallina al caer y el slime al saltar. Verifica que las demás formas sigan la
   posición, la rotación y la animación de caminar del jugador.

## v57 — Espaciado del atlas y Sendas

1. En J, selecciona Espadachín y abre Sendas C. Verifica que Contraataque y Vitalidad Marcial
   ocupen filas separadas y que sus rangos se lean a la derecha.
2. Selecciona cada fila pulsando su nombre. Comprueba que la ficha envuelva requisitos y descripción.
   Pasa el cursor por un nombre largo para leerlo entero. Repite en alemán y a escala 4.
3. Vuelve a Talentos y comprueba que los nodos y sus enlaces se distingan del fondo al arrastrar,
   ampliar y seleccionar. Reduce la ventana hasta 426×240 y revisa el desplazamiento.

## v56 — Encuentros en estructuras

1. Crea un mundo nuevo. Genera una Torre, un Santuario y un Campamento. Comprueba que el servidor
   siga avanzando mientras abres un cofre y colocas o rompes bloques. Cada estructura debe cargar su
   jefe con el nombre correcto y una barra. Guarda y reabre el mundo para comprobar que persiste.
2. En Supervivencia, baja al jefe a un tercio de vida. El Centinela dibuja un círculo, el Oráculo un
   anillo y el Campeón un cono. Cada golpe debe sonar un segundo después del aviso. Prueba quedarse
   dentro, salir, ponerse detrás de una pared y subir a otro piso. Repite en creativo y espectador.
3. Con el Oráculo, entra al centro del anillo antes del impacto y comprueba que salgas ileso.
   Repite en la banda marcada y verifica el daño y la lentitud. Con el Campeón, muévete a un lado
   durante el aviso y comprueba que el golpe mantenga la orientación original.
4. Durante el aviso, derrota al jefe o aléjate hasta descargarlo. El golpe pendiente debe cancelarse.
   Comprueba que el núcleo se obtenga una sola vez y que el jefe derrotado no reaparezca al recargar.
5. Con dos jugadores, sitúate dentro de la marca y pide al otro que salga. Solo debe recibir el golpe
   el jugador dentro de la marca. En un Eclipse, verifica el ataque y la barra del Heraldo.

## v54 — Animaciones de lanzamiento

1. Lanza una activa con un rol de cada categoría. Observa en F5 el tajo de Marcial, los cristales
   de Arcana, las esquirlas de Sombras, las placas de Guardianes y el engranaje de Oficio. Camina
   durante el lanzamiento y prueba detrás de una pared con otro jugador cerca.
2. Lanza una característica, una definitiva y una legendaria. Compara el tamaño y la duración con
   una activa. Intenta lanzar en enfriamiento, sin energía o en modo espectador y comprueba que
   el remate solo acompañe a un lanzamiento válido.
3. Con dos clientes, repite cerca, a más de 40 bloques y en otra dimensión. Muere, cambia de mundo
   o reconecta durante una animación y comprueba que desaparezca.
4. En Mayús + O, a 426×240, apaga Animaciones 3D y guarda. Prueba un nuevo lanzamiento, el sello
   rúnico y el sonido. Reactiva el ajuste y comprueba que se conserve al reiniciar el cliente.

## v53 — Atlas de talentos

1. Abre J con Domador, Espadachín y Bardo. Revisa que la cabecera cambie de sello, nivel, puntos y
   acento. Selecciona otros roles y comprueba que se mantenga la pestaña con los nodos del nuevo rol.
2. Revisa Talentos con nodos aprendidos, disponibles y bloqueados. Selecciona una activa y comprueba
   rango, nivel, requisito y coste. Aprende un rango y equípalo en ambas ranuras por separado.
   Cambia a un rol que no tengas activo y comprueba que sus nodos solo se puedan consultar.
3. Abre Maestro y Definitivo antes y después de evolucionar. Comprueba los cinco talentos y el
   arma de cada vista. Reclama un arma válida y verifica que repetir la petición no vuelva a otorgarla.
4. Abre Sendas, compara A/B/C y consulta S1 antes de aprender su requisito en Talentos. Sigue hasta
   S7 y elige cada alternativa de S5 en personajes distintos. Comprueba que cualquiera habilite el
   requisito de S6 y que cerrar Sendas vuelva al atlas.
5. Prueba a 426×240 efectivos y en una ventana ancha, en español y alemán. En el tamaño menor usa
   RePág/AvPág o la rueda fuera del árbol para llegar a la ficha. En ambos tamaños comprueba zoom,
   arrastre, C, foco con Tab y la ayuda del nodo. Abre también Elementos y Formas desde sus roles.

### Fase 2 — Identidad de los 20 roles

1. Recorre los 20 roles desde las cinco categorías. Compara la cabecera, el fondo grabado y la
   ficha en Talentos, Maestro y Definitivo. En Sendas, verifica que se reconozca el mismo rol y
   que A, B y C tengan nombres en la ayuda del cursor.
2. Con Tab y Mayús + Tab, recorre las pestañas. Comprueba que el borde de foco se distinga de la
   marca superior de la pestaña abierta. Repite en una ventana ancha y con 426×240 efectivos.
3. Comprueba que el grabado permita leer etiquetas, conexiones, rangos y candados. Recarga recursos
   con F3 + T. Si un paquete aporta un índice anterior, verifica que la vista siga mostrando los iconos.
4. Ejecuta el generador con `--check`. Debe comprobar 590 entradas del atlas, incluidas 20 marcas de agua.

## v52 — Persecución del Eclipse

1. En el Mundo Normal, dificultad normal y supervivencia, inicia `/aptitudes eclipse start`.
   En campo abierto, deja que una criatura de la oleada te vea. Dobla una esquina y cambia
   de dirección detrás de un muro. Debe intentar llegar al último punto visible.
2. Quédate oculto más de seis segundos, aléjate más de 48 bloques, vuelve a mostrarte y cambia de
   dimensión. Comprueba la caducidad de la búsqueda y la adquisición de un objetivo visible.
   Repite al morir, entrar en creativo/espectador, desconectar y reconectar.
3. Prueba con dos jugadores, primero juntos y luego separados. Oculta a uno y deja visible al
   otro. Repite con Soborno, camuflaje e invisibilidad, con un objetivo no jugador y cerca del borde de chunks
   cargados. Comprueba que los mobs ajenos al Eclipse conservan su IA y que el asedio no activa
   ninguna nueva acción sobre el terreno.
4. Reinicia durante el evento y prueba `/aptitudes eclipse stop`. La criatura cargada debe
   adquirir objetivos de nuevo según su entorno al reiniciar. Al terminar se disuelve por la
   ruta existente. Repite con el Heraldo en Totalidad.

`EclipsePursuitRulesTest` comprueba intervalos, alcance, llegada, caducidad y relojes extremos.
La navegación y la visibilidad se comprueban en partida.

## v51 — Mesa y Tablón del gremio

1. Abre la Mesa a escala de interfaz 4. Revisa la separación de la cuadrícula, resultado e inventario.
   Prueba arrastrar, Mayús + clic y recoger un lote de dos objetos. Con v48, abre Reforja desde el botón
   y comprueba que cabe debajo del resultado.
2. Abre el Tablón con tres ofertas y con el máximo de contratos activos. Incluye un contrato de entrega
   y una oferta legendaria con una recompensa larga. Verifica los rótulos, barras y botones en español
   y alemán. Al pasar sobre el objetivo, comprueba que se lean todas las recompensas.
3. Acepta, entrega, abandona y cobra en un mundo de prueba. Verifica que cada botón corresponda a su
   ficha y que los límites y cobros del servidor sigan aplicándose. Cierra y vuelve a abrir el Tablón.
4. Abre J. Pasivas, Sendas y Activas deben compartir el fondo. La cabecera de Sendas debe indicar
   que se elige una. Revisa que los nodos, conexiones, controles y su foco funcionen al hacer zoom.

## v50 — HUD e iconos del árbol

1. Abre J con varios roles. Recorre nodos base, legendarios y las filas Maestro y Definitivo.
   Comprueba sellos, marcas y estados bloqueados. Los iconos S1–S7 se conservan en las dos vistas.
2. Equipa dos activas de cada rol y prueba características, definitivas y legendarias.
   Compara los iconos del árbol con la barra. Agota maná, lanza una activa y espera su recarga.
   Comprueba candados, cuenta atrás, coste de referencia y destellos.
3. Activa una piedra angular y una mecánica simultáneamente. Comprueba las dos filas en
   1080p a escala de interfaz 4, en ventana estrecha y con escala HUD 50/100/200 %.
   Desde Mayús + O, arrastra a las cuatro esquinas, recarga recursos con F3 + T y reconecta.
   Comprueba que O, F1, espectador y Restablecer se comporten correctamente.
4. Ejecuta `.\gradlew.bat build` y `python -X utf8 tools/textures/gen_tree_atlas.py src/main/resources/assets/aptitudes/textures/gui/tree --check`.
   `AbilityHudLayoutTest` cubre tamaños, escala y desplazamientos fuera de rango.

## v48 — Reforja y Templado

- Ejecuta `.\gradlew.bat build` con Java 21. `ForgeRulesTest` cubre los costes, cambios de afijo,
  límites de rango y las dos fórmulas. `ForgeWeaponsNbtTest` comprueba NBT antiguo, malformado y con
  datos ajenos al taller. Ejecuta `python -X utf8 tools/lang/check_lang.py` para las traducciones.
- En supervivencia o aventura, intenta abrir Reforja con la cuadrícula ocupada y con un objeto en
  el cursor. Vacía ambos, inserta una hoja o foco de tu evolución activa y selecciona Reserva.
  Confirma con una Esencia y ocho Fragmentos. Debe quedar la misma arma con Reserva 0, incluido
  su nombre, desgaste, encantamientos, runas y núcleos. El mismo afijo ya no admite confirmación.
- Descansa en una Hoguera. Templa el arma a I y II y compara los costes con la vista previa.
  Prueba con un arma sin afijo, un rol inactivo y una evolución sin desbloquear. En rango II cambia
  a Impulso desde la Mesa y comprueba que conserva II. Repite con cantidades insuficientes.
- Con dos clientes en la misma Mesa, cambia la selección, sustituye el arma, retira materiales y
  reenvía la revisión anterior. Pulsa Confirmar varias veces. Solo debe cobrarse la operación
  vigente una vez y cada jugador debe recuperar únicamente el contenido de su sesión.
- Rompe el bloque con el taller abierto, aléjate, cambia de dimensión o a creativo/espectador,
  muere y prueba a confirmar. Comprueba la devolución o caída de los objetos al cerrar con el
  inventario lleno, desconectar y detener el servidor con `stop`. Tras reconectar, el arma ya
  confirmada debe conservar su afijo y rango. Un arma de reemplazo reclamada empieza sin afijo.
- Compara la energía con Reserva tras Maestría y Sobrecarga. Prueba el arma en mano secundaria y
  el disparo propio del foco. Mide la carga de Impulso en golpes letales y no letales, impactos
  rechazados, jugadores y criaturas aliadas. Revisa que el taller no conceda XP ni progrese contratos.
- A escala 4, comprueba las ranuras, los contadores, el foco del teclado, los textos emergentes y
  el botón de la Mesa en los once idiomas. Repite la fabricación 3×3, los atajos de runas y núcleos,
  el descanso y la Ofrenda de renacimiento.

## v47 — Asalto del Eclipse (fase 1)

```powershell
.\gradlew.bat build
python -X utf8 -m unittest discover -s tools/lang -p 'test_*_lang.py'
python -X utf8 tools/lang/check_lang.py
python -X utf8 tools/lang/gen_interface_lang.py --check
python -X utf8 tools/lang/gen_guide_lang.py --check
python -X utf8 tools/lang/gen_nodes_lang.py --check
python -X utf8 tools/lang/gen_evolved_lang.py --check
python -X utf8 tools/lang/gen_path_lang.py --check
```

Regresión automática: `event/EclipseAssaultRulesTest` (9 pruebas) comprueba participación de supervivencia,
oleadas por fase, presupuesto compartido y mundial, cero/negativos/extremos sin desbordamiento, composición
garantizada, desactivación por probabilidad cero, NaN/infinito y tipos que muestran armadura. Los pesos
originales siguen comprobados por `StrongEventRulesTest`. `config/EclipseAssaultConfigTest` (3 pruebas)
comprueba nuevos defectos, límites y ceros, y lectura de una configuración antigua sin las claves nuevas.
Las 35 pruebas Python y los cinco `--check` comprueban los once idiomas y sus catálogos; solo cambia
`guide.aptitudes.eclipse.body`, con el mismo orden, formato y marcadores. Español y sus seis variantes
deben ser idénticos. No hay claves nuevas, dependencias, mixins ni IDs de registro modificados.

Ejecutado por el agente: build final `BUILD SUCCESSFUL in 28s`, con 229 pruebas JUnit sin fallos,
errores ni omitidas. Las 35 pruebas Python, el comprobador de idiomas y los cinco `--check` pasan.
Un primer build detectó un error de sintaxis en el bloque del Heraldo; corregido antes de esta validación.
JAR: `build/libs/aptitudes-1.4.0.jar`; la versión pública se conserva. No se ejecutaron pruebas en partida.

Autorrevisión del código:

- `end` comprueba `state.active` antes de finalizar; repetir la llamada no vuelve a pagar XP, contratos
  ni logros. El estado se desactiva antes de pagar. Los muertos durante el evento siguen en el conjunto
  persistente `fallen`, identificado por UUID; morir, reconectar o reiniciar no lo limpia.
- Los nuevos refuerzos y el pago excluyen muertos, creativo y espectador. Esta fase no concede XP
  mediante comandos nuevos ni cambia la ruta administrativa de XP. Los comandos de evento existentes
  conservan sus permisos; iniciar por comando sigue simulando un evento con sus recompensas habituales.
- No hay consumo de objetos ni nuevas reclamaciones. La armadura equipada no se suelta; las recompensas
  normales de élites/campeones siguen siendo las existentes. Disolver una criatura para hacer hueco al
  Heraldo no causa una muerte ni concede XP/botín.
- Las garantías cuentan apariciones exitosas; un fallo de posición no registra una criatura como viva.
  Los modificadores usan IDs estables con quitar/añadir. Las peticiones de configuración siguen la
  validación y el control de permisos del servidor; el cliente no decide oleadas, objetivos ni atributos.
- Recuento restaurado después de cargar chunks iniciales del servidor, sin reaplicar atributos. Los
  límites frenan apariciones nuevas y no borran criaturas guardadas por recargar o bajar la configuración.
  Una migración antigua puede quedar temporalmente por encima del tope hasta eliminar criaturas.
- El presupuesto local depende de jugadores próximos y no de su grupo; miembros lejanos no suman
  refuerzos locales ni absorben el Heraldo de otra región. `setTarget` conserva el filtro común de roles.
- El premio de supervivencia conserva su condición anterior de estar en el Mundo Normal al finalizar;
  esta fase no introduce un mínimo de tiempo de participación ni rehace la economía de los contratos.

Pruebas manuales pendientes (cliente y servidor dedicado; guardar copia del mundo de prueba):

1. En superficie abierta, supervivencia, iniciar `/aptitudes eclipse start` como operador. Verificar
   4 criaturas por oleada de Penumbra y 8 en Totalidad, cada 30 s después de la primera espera. Retirada
   sin refuerzos. Verificar élites y campeones con equipo completo y cuerpos visibles de zombi/esqueleto.
2. Comprobar malla/hierro según fase, diamante en campeones y sus modificadores/barra. Matar unidades:
   no sueltan el equipo puesto; sí pueden dar su botín habitual, una sola vez. Medir dificultad con equipo
   inicial, Maestro y Definitivo, y el rendimiento económico de campeones garantizados.
3. Dejar vivas las criaturas: un jugador no debe recibir refuerzos por encima de 12 locales. Con dos
   jugadores próximos, con y sin grupo, comprobar el límite 24. Con jugadores dispersos y topes pequeños,
   comprobar el límite mundial y el orden rotativo, incluyendo Heraldos en el recuento.
4. Al mediodía, dos compañeros de grupo en regiones distintas reciben encuentros separados; próximos,
   comparten un Heraldo con vida escalada. Probar el tope mundial lleno: sustituye como máximo una
   unidad ordinaria por Heraldo, sin su botín. No reemplaza otro Heraldo. Sin suelo/altura segura no
   aparece sobre el jugador; no se reintenta el encuentro más tarde durante ese Eclipse.
5. Poner probabilidades de élite/campeón a cero: no aparecen esas garantías. Poner mínimos a cero:
   vuelve la tirada original. Poner tamaños/límites a cero y activar/desactivar armadura garantizada;
   probar valores enormes, negativos y NaN en probabilidades mediante archivo y pantalla de operador.
6. Creativo, espectador, pacífico, jugador muerto y otra dimensión no generan refuerzos. Probar Soborno
   y camuflaje: el objetivo inicial debe seguir respetando el filtro del rol.
7. Morir y reaparecer, reconectar y reiniciar a mitad del evento. Las criaturas cargadas cuentan antes
   de nuevas oleadas y se retiran al finalizar. Quien murió no cobra supervivencia; detener dos veces
   no paga, finalizar una vez no permite un segundo pago al detener o reconectar.
8. Descargar y recargar chunks con enemigos y bajar límites durante el evento: suspende refuerzos sin
   curar, duplicar ni reaplicar modificadores. Cambiar al Nether y volver tampoco duplica el Heraldo.
9. En los once idiomas, leer el capítulo de eventos completo y desplazar hasta su final. Comprobar
   cantidades, acentos, porcentajes y ausencia de claves visibles. La revisión visual no la sustituye JUnit.

## v49 — Mesa del gremio y Hoguera

1. En un mundo nuevo, fabrica una Mesa del gremio en una mesa de trabajo. Comprueba que la receta
   de Hoguera requiere la Mesa del gremio y que el Grimorio se fabrica allí en cualquier orden.
   Verifica que las dos recetas queden sin resultado en la mesa de trabajo. La Mesa del gremio
   tampoco debe dar resultados de recetas vanilla.
2. Fabrica una armadura de rol, una runa y una receta trasladada. Usa el grimorio para confirmar
   la estación y la disposición de ingredientes. Prueba un patrón con forma desplazado o reflejado
   y uno sin forma en varias posiciones de la cuadrícula.
3. Prueba clic, tecla numérica, doble clic, Mayús + clic y Q. Con inventario lleno y espacio para
   solo uno de los dos objetos, Mayús + clic en una receta de dos unidades debe conservar los
   ingredientes. Al liberar espacio, cada lote de dos debe gastar un solo juego de ingredientes.
   Con un datapack de prueba, comprueba que el cubo vacío vuelve a la cuadrícula o al inventario.
4. Abre la Mesa con dos jugadores. Rompe el bloque, aléjate, desconecta o muere con ingredientes
   dentro. Solo se deben devolver o soltar los ingredientes de cada sesión. Verifica que el
   tutorial avanza con fabricación válida y que los contratos de forja cuentan armaduras y runas,
   una vez por lote y solo para quien fabrica en supervivencia o aventura.
5. Coloca ambos bloques, recarga recursos y vuelve a entrar al mundo. Revisa modelos en inventario
   y colocados, llama animada, interacción con la Hoguera, Ofrenda, puesto del aldeano y atajos
   de runas y núcleos. Revisa el panel 3×3 y la cabecera al descansar a escala de interfaz 4.
   Tras integrar v48, prueba también los botones de Reforja y Templado.

`GuildRecipeResourcesTest` comprueba los tipos de receta sin iniciar Minecraft. El generador
`tools/textures/gen_workstations.py` admite `--check` sobre `src/main/resources/assets/aptitudes/textures/block`.

## v45 — Traducciones T8, fase 3 (nodos y sendas)

```powershell
python -X utf8 tools/lang/gen_interface_lang.py
python -X utf8 tools/lang/gen_guide_lang.py
python -X utf8 tools/lang/gen_nodes_lang.py
python -X utf8 tools/lang/gen_evolved_lang.py
python -X utf8 tools/lang/gen_path_lang.py
python -X utf8 tools/lang/gen_interface_lang.py --check
python -X utf8 tools/lang/gen_guide_lang.py --check
python -X utf8 tools/lang/gen_nodes_lang.py --check
python -X utf8 tools/lang/gen_evolved_lang.py --check
python -X utf8 tools/lang/gen_path_lang.py --check
python -X utf8 tools/lang/check_lang.py
python -X utf8 -m unittest discover -s tools/lang -p 'test_*_lang.py'
.\gradlew.bat build
```

- Las 2080 claves de esta fase se reparten en 600 de nodos base, 400 de evolución y 1080 de sendas.
  `node_catalog.py` mantiene las frases base completas, sin traducción automática por fragmentos ni
  respaldo en inglés. Las otras dos familias proceden de sus generadores originales ampliados.
- `gen_nodes_lang.py` exige cobertura exacta y conserva las fases anteriores. Los generadores de
  evolución y sendas admiten `--check` y `--locales pt_br fr_fr de_de`; por defecto incluyen inglés,
  español y los tres idiomas nuevos. `generator_cli.py` mantiene orden, LF y 2 espacios, y copia
  español a sus variantes. No duplica el párrafo antiguo de evolución al regenerar el grimorio actual.
- Las 12 pruebas nuevas verifican cobertura, ausencia de descripciones en inglés, números de cada
  descripción, conservación de otras fases, idempotencia, claves nuevas sin traducir, textos vacíos,
  porcentajes rotos, duplicados, nombres faltantes, bifurcaciones, S6 ×1.5, plantillas S7 y caracteres
  invisibles accidentales. La regeneración de inglés y español se compara byte a byte, incluidas variantes.
- Resultado local del 2026-11-06: `BUILD SUCCESSFUL in 42s`, 217 pruebas JUnit sin fallos, errores ni
  omitidas; 35 pruebas Python aprobadas. Los tres idiomas tienen las 3512 claves de `en_us` en el mismo
  orden y con los mismos marcadores, incluidos argumentos repetidos, índices y porcentajes escapados.
- Autorrevisión: solo cambian recursos de idioma en el mod; recompensas, consumo, XP, modos de juego,
  muerte, reconexión, reinicio, grupos, aliados y límites del servidor conservan su lógica. No se añaden
  configuraciones ni se altera el balance. Los ocho idiomas anteriores permanecen idénticos a la base.
  Comparación del JAR final con T8 fase 1: mismos archivos, 362 clases idénticas byte a byte y solo
  tres recursos distintos (`pt_br.json`, `fr_fr.json`, `de_de.json`).

Pruebas en partida y revisión con hablantes nativos pendientes (traducción inicial):

1. En cada idioma, abrir J y recorrer los veinte roles: nodos base, estadísticas, mecánica, reactivas,
   activas y legendario. Revisar números, porcentajes y tecla H; las claves internas no deben verse.
2. Evolucionar un personaje de prueba y revisar los diez nodos de Maestro/Definitivo por rol: nombres,
   efectos, requisitos y tooltips. Comprobar que cada fila conserva sus valores anteriores.
3. Abrir Sendas para cada rol y las tres pestañas. Revisar S1–S7, ambas opciones de S5, el aumento de S6
   y las diez plantillas de piedra angular. Comparar los valores con la configuración y `docs/BALANCE.md`.
4. Usar escala 4 y resolución 426×240: comprobar recorte de nombres en listados y lectura de detalles.
   Se conserva la distribución y el ajuste de texto existentes; esta fase no atribuye una prueba visual al agente.
5. Regenerar con los comandos anteriores y ejecutar los cinco `--check`: no debe cambiar ningún archivo.
   Los nombres compartidos entre idiomas (p. ej., Kensei, Shuriken o nombres musicales) son intencionados;
   ninguna descripción de nodo/senda conserva el inglés como texto provisional.

## v45 — Traducciones T8, fase 2 (grimorio)

Registro de la fase 2; la fase 3 anterior completa sus nodos pendientes.

```powershell
python -X utf8 tools/lang/gen_guide_lang.py
python -X utf8 tools/lang/gen_guide_lang.py --check
python -X utf8 tools/lang/gen_interface_lang.py --check
python -X utf8 tools/lang/check_lang.py
python -X utf8 -m unittest discover -s tools/lang -p 'test_*_lang.py'
.\gradlew.bat build
```

- `guide_catalog.py` traduce las 46 claves de los 23 capítulos a `pt_br`, `fr_fr` y `de_de`.
  `gen_guide_lang.py` exige cobertura completa y conserva interfaz, objetos y nodos de otras fases.
  El párrafo de filas evolucionadas procede de `GUIDE` en `gen_evolved_lang.py`, conservando Unicode.
- Las ocho pruebas nuevas comprueban cuerpos traducidos, nuevas claves sin traducción, claves de más,
  cuerpo vacío, marcadores alterados, conservación de las demás fases y del orden, regeneración
  idempotente y presencia única del párrafo generado. CI ejecuta las 23 pruebas Python y ambos `--check`.
- Resultado ejecutado el 2026-11-06: `BUILD SUCCESSFUL in 13s`, 217 pruebas JUnit con cero fallos,
  errores u omitidas; 23 pruebas Python aprobadas. Los tres JSON tienen exactamente las 3512 claves,
  el orden y los marcadores del inglés; 1432 claves traducidas por idioma en las fases 1–2.
  Las 2080 claves de nodos/sendas conservan el inglés hasta la fase 3.
- Frente a fase 1, solo cambian valores del grimorio: 46 en portugués/alemán y 45 en francés, donde
  el título «Structures» coincide con el inglés. Interfaz, objetos y nodos se conservan; los ocho idiomas
  anteriores son idénticos byte a byte. No se añaden claves ni se reformatean archivos completos.
- Comparación del JAR con la fase 1: mismos archivos y 362 clases idénticas byte a byte; solo cambian
  `assets/aptitudes/lang/{pt_br,fr_fr,de_de}.json`. La autorrevisión no identifica cambios de recompensas,
  consumo, XP, creativo/espectador, muerte, reconexión, reinicio, grupos, aliados o límites del servidor:
  la lógica de juego y la persistencia conservan exactamente su código anterior.

Ancho comprobado estáticamente con los glifos de la fuente predeterminada de Minecraft 1.21.1:

| Idioma | Cabecera más ancha, con margen conservador para negrita | Palabra más ancha del cuerpo |
|---|---|---|
| `pt_br` | 176 px | 92 px |
| `fr_fr` | 166 px | 90 px |
| `de_de` | 163 px | 119 px |

Se usa el panel mínimo de 380 px: 192 px reservados para cabecera e ilustración y 224 px para el
cuerpo. Todas las cabeceras caben; las líneas se parten dentro de esos 224 px, sin palabras demasiado
largas. `GuideScreen` ya desplaza el cuerpo y las recetas de alquimia; no se cambia su distribución.
El índice conserva su recorte existente a 107 px (uno/tres/tres títulos largos respectivamente).
En 426×240 hay más ancho disponible que en esta medición. No es una prueba visual en partida.

Pruebas manuales pendientes (traducción inicial que conviene revisar con hablantes nativos):

1. En cada idioma nuevo, abrir los 23 capítulos a escala de interfaz 4 y en 426×240. Revisar cabeceras,
   índice, acentos y porcentajes; recorrer hasta la última línea con rueda y teclado. No deben verse claves.
2. Revisar los siete escalones, la bifurcación y las diez piedras angulares; contrastar los valores con
   `docs/BALANCE.md`. Leer también logros, contratos y los tres eventos completos.
3. En Alquimia, llegar al final y comprobar las recetas sincronizadas y los tooltips de las pociones;
   pulsar los pétalos para su extracción. En los otros capítulos, abrir las fichas y volver con Retroceso.
   Los textos nuevos remiten a las recetas del juego y no mantienen listas propias de ingredientes.
4. Regenerar interfaz y grimorio, ejecutar ambos `--check` y el comprobador global: no debe cambiar nada.
   Revisar la calidad de los tres idiomas con hablantes nativos antes de presentarlos como completos.

## v45 — Traducciones T8, fase 1

Registro de la fase 1; la fase 2 anterior sustituye su estado provisional del grimorio.

```powershell
python tools/lang/gen_interface_lang.py
python tools/lang/gen_interface_lang.py --check
python tools/lang/check_lang.py
python -m unittest discover -s tools/lang -p test_check_lang.py
.\gradlew.bat build
```

- Los tres JSON tienen las 3512 claves de `en_us`, en el mismo orden, con 2 espacios y LF.
  Se traducen 1386 claves de interfaz/objetos; `guide.aptitudes.*` (46) y
  `node.aptitudes.*` / `path.aptitudes.*` (2080) conservan provisionalmente el inglés.
- El catálogo `ui_catalog.py` cubre cada clave de la fase 1, salvo los rótulos generados: se mantienen
  en `UI` de `gen_evolved_lang.py` y `gen_path_lang.py`. La traducción completa de sus nodos se hará en
  la fase 3. El generador de interfaz conserva las traducciones de fases posteriores al regenerar.
- El comprobador rechaza JSON duplicado, claves ausentes/sobrantes, distinto orden, valores no textuales,
  pérdida de argumentos, cambios de índice, conversión, anchura o precisión y porcentajes perdidos.
  Conserva `%%` y `%` literal. Permite reordenar argumentos numerados, pero conserva la secuencia de
  los no numerados. Las pruebas mutan cada caso y verifican la regeneración sin borrar fases posteriores.
- GitHub Actions ejecuta pruebas del comprobador, validación y `--check` antes del build.
  Los ocho idiomas anteriores, IDs, balance y código de juego permanecen intactos.

Ejecutado en esta fase: build `BUILD SUCCESSFUL in 1m 14s`, 217 pruebas JUnit sin fallos, errores ni
omitidas; 15 pruebas Python aprobadas; comprobador y `--check` correctos. El JAR contiene exactamente
los tres JSON nuevos adicionales y conserva byte a byte las clases y recursos del JAR de T7.
Medición estática con glifos vanilla: el paso más ancho del tutorial ocupa 189/205/194 px en
pt_br/fr_fr/de_de (210 disponibles), y el aviso de Amenaza 115/101/120 px (143 disponibles en 426×240).
Estas medidas no sustituyen la prueba visual ni la revisión con hablantes nativos.

Prueba visual pendiente (traducción inicial que conviene revisar con hablantes nativos):

1. Elegir Português (Brasil), Français y Deutsch; abrir K/J/U/P, accesorios, configuración, Mayús + O,
   Hoguera, inventario, Mesa del gremio, tablón y avances. No deben aparecer claves crudas.
2. Comprobar botones y valores a escala de interfaz 4 y en 426×240: textos largos se recortan o parten
   según el comportamiento existente; tooltips de objetos, runas y efectos conservan todos los argumentos.
3. Dos jugadores con idiomas distintos: invitaciones, contratos, recompensas y tutorial son personales;
   no hay cambios de estado por cambiar idioma. Morir, reconectar y reiniciar conserva el progreso previo.
4. Mostrar avisos de eventos, combos, piedras angulares, maestría y amenaza. Revisar argumentos repetidos,
   números, porcentajes y caracteres acentuados. No modificar reglas ni generar XP para probar textos.
5. El grimorio y los nodos/sendas aún se muestran en inglés: es una fase pendiente, no una clave perdida.
   Regenerar y repetir `--check`: no altera idiomas previos ni claves de etapas ya traducidas.

## Validación de la candidata 1.4.0 (T7, 2026-11-06)

El autor confirmó en esta fecha sus pruebas en partida de **T4–T6** (tutorial, alquimia, maestría y
amenaza). Esta confirmación complementa la de v15–v19 y v29–v41 del 2026-11-03. Los guiones siguientes
se conservan para regresión; no se atribuye al agente la ejecución en partida de cada caso ni se marcan
como ejecutados los guiones de T1–T3 que no han recibido una confirmación específica.

Ejecutado por el agente: `.\gradlew.bat build` → `BUILD SUCCESSFUL in 1m 10s`, con 217 pruebas,
cero fallos, errores u omitidas. Verificado `fabric.mod.json` dentro de `aptitudes-1.4.0.jar` y comparado
con el JAR de T6: mismos archivos, clases y recursos; solo cambia la versión de ese metadato.

1. Ejecutar `.\gradlew.bat build` desde `codex/publicar-1.4.0` y comprobar las pruebas y la generación de
   `build/libs/aptitudes-1.4.0.jar`. El archivo `aptitudes-1.4.0-sources.jar` no se instala en el juego.
2. Abrir el JAR como ZIP y revisar `fabric.mod.json`: `id=aptitudes`, `version=1.4.0`, Minecraft 1.21.1,
   Java 21, Fabric Loader y Fabric API; presencia de entradas de cliente/servidor, idiomas y recursos.
3. En la base T7, «Sin publicar» estaba vacío antes de `[1.4.0] — 2026-11-06`; las novedades posteriores
   de T8 se anotan en esa sección. Comprobar la fecha, la descripción pública de lo integrado en `main`
   y las limitaciones conocidas del README.
4. Al instalar la candidata, usar el JAR normal en cliente y servidor con Fabric API para 1.21.1.
   Para futuras regresiones, repetir los casos de esta guía sobre una copia del mundo. Registrar por
   separado quién ejecutó cada comprobación; T7 solo cambia versión y documentación, sin reglas nuevas.

## Pruebas automatizadas (nuevas)

v43 — maestría, T6 fase 1:

```powershell
.\gradlew.bat test --tests dev.aptitudes.logic.MasteryRulesTest --tests dev.aptitudes.data.MasteryProgressCodecTest --tests dev.aptitudes.config.MasteryConfigValidationTest
.\gradlew.bat build
```

- `MasteryRulesTest`: curva creciente/constante, umbrales exactos, concesiones pequeñas frente a una grande,
  lecturas sin duplicación, saturación en long, bonus con topes y no finitos, exceso elegible y coste fraccional.
- `MasteryProgressCodecTest`: codec real con JsonOps, claves separadas de habilidades/roles, guardado y carga,
  negativos, valores enormes, claves inválidas, máximo de entradas y aislamiento entre jugadores.
- `MasteryConfigValidationTest`: cuatro valores por defecto y sus límites, NaN, negativos y desactivación.
  Son clases puras. El codec completo de `PlayerProgress` carga enums con registros de Minecraft y requiere
  partida; no se afirma haber probado su migración con JUnit simple.

Guion de regresión en servidor dedicado y dos clientes (copia de un mundo anterior):

1. Cargar datos sin campo `mastery`: conserva niveles, XP, atributos, alma y roles, con maestría a cero.
   Para acelerar las pruebas se pueden usar los campos nuevos `masteryXpBase=1`, `masteryXpStep=0`;
   restaurar 1000/250 al terminar. No cambiar otros valores de balance.
2. `/aptitudes admin setlevel @s mining 49` y `/aptitudes admin addxp @s mining 2147483647`:
   llega al máximo sin maestría. Repetir al máximo y usar `/xp` no genera puntos. Una nueva acción
   legítima sí convierte solo su XP. Probar también el cruce natural del máximo con exceso de XP.
3. Entrenar las diez habilidades al máximo, una por una: verificar efectos descritos en `BALANCE.md`.
   En Minería, Excavación y Tala la predicción cliente debe coincidir con la rotura del servidor, sin
   bloques que reaparezcan. Agricultura/Pesca nunca superan 100 % de probabilidad; Encantamiento conserva
   el reembolso anterior. No se amplifican hitos ni se añaden niveles, puntos de atributo o árbol.
4. `/roles admin setlevel @s mage 50` y `/roles admin addxp @s mage 2147483647`: cero maestría de esa XP.
   Usar una activa con éxito genera XP nueva; sin objetivo, en espera o sin energía, no. Con +10 % de
   eficiencia, comprobar gasto real 20/1,10, incluyendo fracciones, definitiva y característica. Las
   legendarias y objetos con consumo independiente conservan su coste; el rango y la espera no cambian.
5. Solo y en grupo: el atacante al máximo recibe su XP una vez y los integrantes su parte existente,
   cada uno en su maestría propia. No se vuelve a repartir al convertirla. Dos jugadores con distintos
   roles/niveles: no copian ni borran el progreso ajeno. El fuego amigo conserva el filtro anterior.
6. En creativo/espectador no se gana maestría, incluso con `awardXpInCreative=true`. Con una baja en
   creativo y un aliado superviviente, tampoco se convierte la parte compartida en maestría. Repetir
   acciones, volver a supervivencia y esperar las lecturas de estadísticas de Pesca/Encantamiento/Agilidad.
7. Morir, reconectar, reiniciar y recargar chunks: XP/puntos intactos, sin reconvertir el mismo saldo.
   Una flecha existente no recibe de nuevo el multiplicador al recargar. Reasignar atributos o cambiar
   de rol conserva la maestría. Los resets administrativos borran el historial indicado en `BALANCE.md`.
8. Editar las cuatro opciones por archivo/pantalla: límites, NaN y valores enormes seguros. Desactivar
   deja pasivas/costes en su valor previo y conserva el saldo; reactivar no añade XP. Elevar el máximo
   pausa el bonus hasta alcanzarlo. Un cliente sin permisos no puede modificar estas reglas.
9. K: 430×262, diez tarjetas 5×2, M y número en dorado sin solapar nombre/hitos; tooltips de puntos,
   bonus y XP. Resumen principal/secundario en la cabecera. Comprobar español/inglés y seis variantes,
   escala de interfaz 4 y desplazamiento de la ventana en 426×240. No debe aparecer ninguna clave cruda.
   Comprobación estática con glifos vanilla: M1000 ocupa 30 px y la cabecera de roles 95 px en ambos
   idiomas; nombre, cinco hitos y marca disponen de reservas separadas. La inspección en partida corresponde al autor.
10. Probar varias capas de daño (arma, Combate, rol, combo) y confirmar que el tope global existente se
    sigue aplicando. La maestría no introduce multiplicadores después de ese tope.

v43 — Amenaza, T6 fase 2:

```powershell
.\gradlew.bat test --tests dev.aptitudes.logic.ThreatRulesTest --tests dev.aptitudes.data.ThreatDataCodecTest --tests dev.aptitudes.config.ThreatConfigValidationTest
.\gradlew.bat build
```

- `ThreatRulesTest`: umbrales exactos, X/Z/diagonales, aparición desplazada, coordenadas negativas,
  distancias enormes/no finitas, límites, exclusiones, probabilidades, tope de daño y cobro único elegible.
- `ThreatDataCodecTest`: ida/vuelta JsonOps, instantánea y cobro conservados, datos vacíos/incompletos,
  negativos, enormes y no finitos acotados. La llamada repetida a `claim()` mantiene el estado cobrado.
- `ThreatConfigValidationTest`: siete opciones con sus valores por defecto y límites, desactivación,
  cero, negativos y NaN/infinitos; `eliteChance=0.05` sigue intacto.
- No se cargan entidades ni registros con JUnit simple. La integración de atributos, botín, red y HUD
  requiere Minecraft; la confirmación de partida es del autor, no una ejecución en partida del agente.

Guion de regresión en una copia de mundo, servidor dedicado y dos clientes:

1. Fijar `/setworldspawn 0 64 0`; en supervivencia ir a X/Z 999/0, 1000/0, 2000/0, 3000/0, 4000/0,
   5000/0 y 9000/0: aviso zona tranquila/I/II/III/IV/V/V. Comprobar -1000/0, 0/-1000 y diagonal
   600/600 (zona tranquila). Cambiar Y no altera el nivel; desplazar la aparición traslada los umbrales.
   El aviso aparece en hasta 20 ticks, dura cuatro segundos y no se repite mientras se permanece en el anillo.
2. Crear zombis nuevos sin nombre en cada anillo y consultar `/attribute <uuid> minecraft:generic.max_health get`:
   20/23/26/29/32/35 sin élite ni otros efectos. Vida inicial completa y un solo id `aptitudes:threat/health`.
   Un monstruo antiguo con `aptitudes.elite_checked` y sin attachment no cambia al recargar el chunk.
3. Herir una criatura, descargar y cargar el chunk, reconectar y reiniciar: misma vida actual y máxima,
   anillo y multiplicadores. Transportarla cerca de la aparición no recalcula ni vuelve a sortear élite.
   Al desactivar `threatEnabled` desaparece el aumento de vida en hasta 20 ticks y se anulan daño/botín;
   al reactivar no se cura ni se repite recompensa. Los parámetros nuevos solo afectan a nuevas apariciones.
4. Probar golpes de zombi, flechas de esqueleto, magia con atacante y explosiones de creeper:
   daño ×1,5 en V antes de defensas, una sola vez, sin superar el `maxDamageMultiplier` positivo.
   No cambia el daño de un jugador contra otro ni el de esbirros/invocaciones aliados. Restituir la
   configuración tras las pruebas del tope. Dos clientes en anillos distintos reciben sus propios avisos.
5. Nombres previos (`CustomName`), Wither/Dragón/Warden/Guardián anciano, jefes de estructuras, esbirros
   y criaturas del Eclipse/Niebla/Lluvia: no reciben atributo, daño ni botín de Amenaza. Nether y End no
   escalan. Nombrar un monstruo ordinario ya escalado retira su atributo en hasta 20 ticks, sin curarlo.
   Un élite generado naturalmente conserva el anillo pese a su nombre generado; sin otros modificadores
   de vida, el élite de V tiene 55 de vida, no 70. No se acumulan escalados de eventos.
6. Para comprobar botín sin azar, usar temporalmente `threatLootPerRing=0.2` y criaturas nuevas en V:
   una sola tirada adicional por baja de jugador en supervivencia, tabla real/contexto de Saqueo y fortuna.
   Repetir con tabla personalizada o vacía: se respeta, sin caer en la tabla predeterminada al morir.
   No duplica equipo, XP vanilla/de rol, recompensas de élite, contratos ni logros. Guardar/cargar no
   habilita otra tirada. En grupo los objetos físicos aparecen una vez y la XP conserva el reparto previo.
7. Bajas en creativo, espectador, por entorno/comandos o con `doMobLoot=false`: cero botín adicional.
   Volver a supervivencia no habilita otro cobro. Muerte impedida por otro sistema no paga; la siguiente
   muerte real solo puede pagar una vez. No consume objetos ni XP de jugadores.
8. Probar la única tirada natural de élite: base 5 %, V 11,25 % (campeones: 10 % de esa probabilidad).
   Recargar chunks/reiniciar no repite la tirada. Con Amenaza desactivada o anillo 0, base anterior intacta.
9. Pantalla/archivo de configuración: límites de los siete campos, negativos, no finitos y enormes;
   cliente sin permisos rechazado. `threatMaxRing=2` no produce III–V, tamaño mínimo 100.
10. HUD en ocho idiomas, F1, `hudVisible=false`, muerte, creativo/espectador, cambio de dimensión,
    desconexión y nuevo servidor: no quedan avisos de otra sesión. Entrada al Mundo Normal avisa el
    anillo actual. Probar 426×240 y escala 4 con tutorial, cinco miembros, combo y Eclipse activos;
    el aviso ocupa una línea a la derecha, por encima del Eclipse, y se recorta si falta ancho. Se aparta
    del tutorial si su escala lo desplaza. Verificación estática de glifos vanilla: máximo 89 px en inglés
    y 121 px en español, frente a 143 px disponibles en 426×240. Los rótulos cortos mantienen caja mínima
    de 60 px y no deben desaparecer. Esta medición no sustituye la inspección visual en partida.

v44 — tutorial, T4 fases 1 y 2:

```powershell
.\gradlew.bat test --tests dev.aptitudes.tutorial.TutorialRulesTest --tests dev.aptitudes.tutorial.TutorialDataCodecTest
.\gradlew.bat test --tests dev.aptitudes.tutorial.TutorialViewTest
.\gradlew.bat build
```

- `TutorialRulesTest`: orden de seis claves estables, acciones adelantadas, cobros únicos, recompensas
  pendientes, progreso previo, omisión irreversible, listas corruptas, aislamiento entre jugadores y
  umbral de cinco golpes (incluidos enteros extremos).
- `TutorialDataCodecTest`: codec real con `JsonOps`, campos ausentes, ida y vuelta de observaciones y cobros,
  claves desconocidas/duplicadas, omisión persistente y ausencia de un segundo pago después de recargar.
  Las pruebas son puras y no arrancan registros de Minecraft.

Guion de regresión manual (supervivencia, dos jugadores y copia de un mundo anterior):

1. Entrar con un jugador nuevo y obtener el grimorio (también vale el de bienvenida): una esmeralda.
   Cambiar el libro de ranura, usarlo y reconectar no debe repetirla. El servidor revisa inventarios cada 20 ticks.
2. Comprar un nivel de alma en una Hoguera: segunda esmeralda. Petición inválida, XP insuficiente,
   descansar sin subir o asignar solo puntos libres no completan este paso. `/xp` por sí solo tampoco;
   el tutorial reconoce la compra real, no puede conocer el origen de la XP vanilla usada para pagarla.
3. Elegir rol principal, aprender/equipar una activa y usarla con éxito: una esmeralda por cada paso.
   Un rol secundario sin principal, repetir la misma elección, una ranura inválida, falta de maná,
   enfriamiento o habilidad sin efecto no deben inventar progreso. Característica y definitiva no son este paso.
4. Encadenar cinco golpes válidos a criaturas: una esmeralda al quinto, no al remate siguiente.
   Golpes bloqueados, proyectiles, jugadores e invocaciones no deben contar como combo nuevo. Repetir no paga.
5. Fabricar una receta de la Mesa del gremio y retirar el resultado (clic normal y Mayús + clic): última
   esmeralda. Solo previsualizar el resultado o mover ingredientes no completa el paso. Repetir la fabricación
   no vuelve a pagar; confirmar que los ingredientes y el resultado siguen funcionando como antes.
6. Hacer pasos fuera de orden: se recuerdan pero el pago espera a completar los anteriores. Llenar el
   inventario sin huecos ni espacio para esmeraldas, completar un paso y reiniciar: liberar un hueco debe
   entregar la recompensa pendiente una vez. Morir con pasos hechos/cobrados no debe borrar el historial.
7. En un mundo anterior, entrar con rol principal y nivel de alma > 0: se reconocen sin repetirlos, incluso
   si falta el grimorio (su recompensa y las siguientes esperan a recuperarlo). La migración solo ocurre
   al crear el attachment. También puede leer estados antiguos al entrar en creativo/espectador: no hay
   información histórica de su origen; ningún objeto se entrega hasta volver vivo a un modo elegible.
8. Tras inicializar el tutorial, realizar acciones nuevas en creativo/espectador: no avanzan ni pagan.
   Volver a supervivencia no transforma esos eventos en premios. El grimorio sí se detecta por posesión real.
   Comprobar que el segundo jugador y el grupo no reciben el progreso ni las esmeraldas del autor.

La fase 2 añade HUD y comandos sobre el mismo estado. `TutorialViewTest` prueba lecturas sin cobros,
acciones adelantadas, vista de premios pendientes, límites de índices y omisión con el codec real.
El paso de combo depende de `combosEnabled` y `comboFinisherHits >= 5`;
no se cambian esos valores. Las pruebas puras no verifican la inserción real en inventarios, los ganchos
de Fabric ni el guardado/copias reales de jugadores: esas comprobaciones requieren la partida anterior.

Fase 2 — guion de regresión manual (cliente y servidor dedicado, ocho idiomas):

Comprobación estática con fuente bitmap vanilla: los textos del recordatorio ocupan como máximo
171 px en español y 170 px en inglés (210 disponibles). El contenido de Mayús + O mide 224 px de alto
y cabe en 426×240. No sustituye la inspección visual en partida.

1. Entrar con dos jugadores: cada HUD muestra su propio objetivo. Completar un paso y comprobar
   la actualización inmediata; sin cambios de estado no se reenvían paquetes cada segundo.
   Reconectar, cambiar de servidor y morir/reaparecer: no queda el estado del otro jugador/servidor.
2. Mayús + O → Tutorial desactiva y reactiva solo el aviso. Reiniciar cliente conserva la elección;
   con `showTutorial` ausente o `null`, queda activado. F1 y ocultar todo el HUD también lo ocultan.
   En creativo/espectador, pantallas abiertas o muerto no aparece; vuelve al regresar a supervivencia.
3. Ejecutar `/aptitudes tutorial` y `status` repetidamente: informa pasos, cobros y siguiente objetivo,
   sin insertar esmeraldas, consumir objetos ni modificar XP. La consola no actúa por un jugador;
   argumentos ajenos o un objetivo de otro jugador son rechazados por Brigadier.
4. Inventario lleno y pasos observados sin cobrar: `status` informa premios pendientes. Completar todos
   los objetivos muestra el aviso de espacio en el HUD; liberar un hueco entrega una sola vez y lo oculta.
5. Con premios pendientes, ejecutar `skip` y repetirlo: omisión permanente, sin cobros y conservando
   recompensas anteriores. Liberar huecos, hacer acciones, morir, reconectar y reiniciar no reactivan nada.
   Repetir en creativo/espectador. El otro jugador y los integrantes del grupo no se alteran.
6. Escala de interfaz 4 y 426×240: los siete interruptores, escala, ayuda y botones de Mayús + O caben;
   la previsualización de la barra se dibuja detrás de los botones. El recordatorio queda a la derecha,
   bajo los efectos de estado; revisar con grupos, eventos, barras Souls y sus dos modos, sin solapamientos.
   Los seis objetivos y el aviso de espacio deben leerse completos, sin claves visibles.

T3 — textos y encaje del grimorio:

- Verificar JSON válido y sin claves duplicadas en `en_us` y `es_es`; cada capítulo registrado en
  `GuideScreen.CHAPTERS` necesita `.title` y `.body`. Las seis variantes regionales deben ser idénticas
  byte a byte a `es_es`. T3 modifica siete claves por idioma y no reformatea los archivos completos.
- Medición estática con los glifos bitmap de la fuente vanilla de Minecraft 1.21.1: a W=380,
  página de 234 px, cuerpo de 224 px y cabecera con 196 px libres antes de la ilustración. El título
  «Sendas y piedras angulares» ocupa 169 px en negrita; «Paths and keystones», 124 px. Los cuerpos
  usan `textRenderer.wrapLines` y el desplazamiento existente para acceder al texto completo.
- Comprobar alturas H=236..300: `24 + 22 × rowH <= H - 8`; en la ventana mínima, 22 filas de 9 px.
  Los iconos del índice se ajustan a la fila. Ejecutar `.\gradlew.bat build`.

Prueba manual de T3 pendiente (español e inglés):

1. Abrir el grimorio a 426×240 y en 1080p con escala de interfaz 4. Seleccionar con ratón y flechas los
   capítulos finales «Sendas y piedras angulares» y «Logros»; todo el índice debe quedar dentro de la ventana.
2. Revisar la cabecera larga y recorrer con la rueda ambos cuerpos hasta el final. Comprobar las diez
   plantillas, S7 al 50, las dos alternativas S5 y los porcentajes con un único signo `%`, sin claves visibles.
3. Abrir «Eventos del mundo»: Niebla solo con no muertos, meteoritos grandes y enormes, criaturas del Nether,
   armadura por fase y campeones del Eclipse. Revisar también «Árbol de talentos» (nivel 50, 66 puntos).
4. Volver al Recetario y abrir una ficha: las recetas deben seguir leyéndose del juego y conservar su navegación.
   Contrastar «Logros» con la pestaña de avances «Aptitudes» y «Sendas» con la vista del rol seleccionado.

T2 — persistencia de contratos y grupos (sin iniciar un cliente ni un servidor):

```powershell
.\gradlew.bat test --tests dev.aptitudes.contract.ContractDataCodecTest --tests dev.aptitudes.party.PartyStateNbtTest
.\gradlew.bat build
```

- `ContractDataCodecTest` usa `ContractData.CODEC` con `JsonOps` y texto JSON intermedio. Comprueba
  ofertas completas, progreso parcial/completo, reputación, contador de completados y marcas de ofertas
  aceptadas. Tras recargar, una oferta cobrada no se acepta ni se cobra otra vez en el mismo día; el
  cambio de día conserva los contratos activos. Cubre JSON vacío, progreso ausente, índices extremos,
  negativos, duplicados y listas mayores que los límites, sin imponer límites nuevos al constructor.
- `PartyStateNbtTest` escribe y carga `NbtCompound` con varios grupos y compara líderes, miembros,
  nombres (incluidos caracteres acentuados), fuego amigo y reparto. Cubre NBT vacío/incompleto, tipos
  incorrectos, UUID ausentes, porcentajes extremos, miembros repetidos y máximo de cinco integrantes.
  Regresión: el líder preinsertado por el constructor debe recuperar su nombre guardado, y las entradas
  repetidas no deben reemplazar el primer nombre ni duplicar la pertenencia.
  Invoca el lector privado mediante reflexión para evitar añadir una API principal solo para las pruebas;
  el `WrapperLookup` es nulo porque estos campos no consultan registros.

Comprobación manual complementaria pendiente: con dos jugadores, aceptar y avanzar contratos distintos,
cobrar uno y formar un grupo con nombres y opciones reconocibles. Reconectar y reiniciar el servidor:
deben conservarse el progreso y el grupo, incluida la presentación del líder desconectado; la oferta ya
cobrada no debe poder aceptarse de nuevo ese día. Morir con un contrato activo debe conservarlo mediante
`copyOnDeath`. Estas pruebas unitarias no ejercitan inventarios, concesión real de XP/recompensas ni
el ciclo de vida de jugadores en creativo/espectador o de los attachments de Fabric.

Iconos de Sendas (incluida T1 fase 1, S1–S3; Python 3 + Pillow, sin dependencias Java nuevas):

```sh
python3 tools/textures/gen_node_icons.py src/main/resources/assets/aptitudes/textures/gui/node --preview build/previews/node-icons-s1-s7.png
python3 tools/textures/gen_node_icons.py src/main/resources/assets/aptitudes/textures/gui/node --check
```

En Windows puede usarse `python` si el alias `python3` no está disponible. `--check` es de solo lectura:
exige los 480 PNG RGBA de 16×16 y falla ante archivos faltantes, ilegibles o con tamaño/modo incorrecto.
El generador exige los 20 roles en `paths(...)` y `deeper(...)`, sin duplicados ni efectos desconocidos.
Comprobar que hay 180 ids `<rol>_<a|b|c><1|2|3>` nuevos y que sus efectos proceden de `paths(...)`,
no de `deeper(...)` (por ejemplo, `berserker_b1` es Espinas y `berserker_b4` es Reducción de daño).
La hoja ×4 tiene 20 filas y 24 columnas: ocho iconos por senda, en orden S1/S2/S3/S4/S5x/S5y/S6/S7.
Revisar los colores A/B/C, el marco de solo esquinas de S1–S3, las muescas opuestas de S5x/S5y y el marco doble dorado de S6
(mismo glifo que S4, con destello adicional). Para S7, exige un diccionario completo de 60 pares rol/senda
y glifos/colores para las 10 plantillas. Cotejar sus asignaciones con la columna «Piedra angular» de
`docs/V46_DISENO_SENDAS.md` §10 (antes de los dos puntos). Revisar el emblema morado, borde dorado y
franja A/B/C; Espectro usa una capa translúcida. El árbol unificado (v67) dibuja todos los escalones con el renderizador;
la cuadrícula de `RolesScreen` lo usa para S1–S3 desde T1 fase 2.

Para revisar T1 fase 1 antes del commit, comparar con Pillow los 300 PNG de `HEAD` (extraídos con
`git archive --format=zip HEAD src/main/resources/assets/aptitudes/textures/gui/node`) con los regenerados:
las dimensiones, modo RGBA y todos los bytes de píxeles (`Image.tobytes()`) deben coincidir. Confirmar
también que `--check` no cambia archivos y que detecta en una carpeta temporal un PNG faltante, corrupto,
RGB o de tamaño incorrecto. La hoja va en `build/previews/` y no se incluye en Git.

`client/screen/NodeIconRenderer` se verifica al compilar el cliente con `gradlew build`: usa la firma
Yarn 1.21.1 de `drawTexture` con tamaño de textura 16×16. S7 es un `RoleNode`; `drawKeystone` lo busca
mediante `RoleTree.get(PathRules.nodeId(..., S7))` y delega en `draw`, incluido el respaldo `NodeIcons.of`.
Comprobar en partida el PNG, un nodo sin PNG (icono de objeto), el respaldo
de S7 (objeto de su plantilla) y la recarga F3+T/cambio de paquete (la caché debe vaciarse). Estas pruebas
visuales siguen pendientes; no se prueban registros de Minecraft con JUnit simple.

T1 fase 2 — comprobación manual pendiente en `RolesScreen` (tecla J):

1. Recorrer los 20 roles y comprobar los nueve nodos S1–S3 de A/B/C: PNG de 16×16 en la misma casilla
   de 24×24, con desplazamiento interior de 4 px. El resto de nodos conserva sus iconos de objeto.
2. Revisar nodos aprendidos, disponibles y bloqueados: marcos, oscurecimiento, color de senda, rangos,
   selección y tooltip deben conservarse. Probar zoom, arrastre y desplazamiento a escala de interfaz 4.
3. En una copia de desarrollo, mover temporalmente un PNG S1–S3 fuera de los recursos del cliente,
   recargar con F3+T y comprobar el respaldo al objeto. Devolver el PNG, recargar y comprobar que reaparece.
4. Abrir «Sendas» y volver al árbol; repetir al reconectar para comprobar la presentación.

Pruebas unitarias de las fórmulas en Java puro, en `src/test/java`. Gradle usa **JUnit Platform** con dos
motores: Jupiter (JUnit 5) y Vintage (JUnit 4), así que se pueden escribir pruebas nuevas con JUnit 5 sin
reescribir las existentes (JUnit 4):

| Clase | Qué comprueba |
|---|---|
| `souls/SoulsMathTest` | Niveles de alma por punto, coste de nivel (creciente y con tope), validación de peticiones de subida de nivel, **regresión del desbordamiento de enteros** (`{MAX, MAX, 50}`) |
| `logic/AttributeScalingTest` | LINEAR = original; SOFTCAP idéntico hasta 40; SATURATION con pendiente inicial ≈ 1 y asíntota; monotonía y nunca por encima del lineal; umbrales inválidos |
| `role/RoleRulesTest` | Puntos de árbol (31 a nivel 30), crecimiento de XP, intervalo 0 sin división por cero, niveles enormes sin desbordamiento |
| `data/ProgressRulesTest` | Curva de XP de habilidades positiva y creciente; configuración extrema limitada al rango de `int` |
| `config/AptitudesConfigValidationTest` | Valores por defecto intactos; negativos, NaN e infinitos vuelven al defecto; límites (probabilidades ≤ 1, divisores y ventanas ≥ 1, nivel máximo ≤ 1000); `attributeScaling` inválido → LINEAR y umbrales ordenados |
| `logic/PlacedBlockLogTest` | Bloque colocado se consume una vez; mundos independientes; tope que olvida el más antiguo; tope inválido ≥ 1 |
| `ability/CooldownBookTest` | Cuenta atrás y caducidad; sobrevive a guardar/cargar; `tryStart`; valores corruptos no bloquean para siempre; tope de entradas |
| `world/TemporaryBlockScheduleTest` | Caducidad por tiempo de juego (también tras reinicio); quitar/consultar; tope por mundo |
| `morph/MorphSizeRulesTest` | Mob pequeño conserva su tamaño; mob enorme acotado; mínimos con valores diminutos o inválidos |
| `logic/ComboCounterTest` | Cadena dentro de la ventana y caducidad; remate con umbral y espera; bonificación con tope; contador acotado |
| `role/LoadoutCodecTest` | Formato antiguo de 2 bits leído igual; formato nuevo con 8 activas; índices fuera de rango |
| `role/EvolutionPointsTest` | Puntos extra por evolución (+10/+5), constructor antiguo sin extra, negativos ignorados, sin desbordamiento |
| `logic/XpDiminishingTest` | Multiplicador (completo hasta el umbral, decrece hasta el suelo), redondeo, ventana deslizante por jugador y fuente, granja frente a juego normal, memoria acotada |
| `party/PartyRulesTest` | Cuota de XP en pasos válidos, aritmética acotada, bonificación por integrantes conectados y valores corruptos |
| `config/PartyConfigValidationTest` | Valores predeterminados y límites seguros de los cuatro campos de grupo |
| `contract/ContractRulesTest` | Ofertas fijas por jugador y día, oferta destacada, límites por reputación y evolución, tipos por dificultad, objetivos alcanzables y entregas completas |
| `achievement/AchievementCatalogTest` | Árbol de logros (ids únicos, padres declarados), JSON de avances coherentes con el enum y sin sobrantes, traducciones en los 8 idiomas |
| `event/SoulFogRulesTest` | Pesos que suman 100 por clima, clima por agua y temperatura, distribución exacta de las tiradas, variantes por clima y tiradas fuera de rango |
| `event/StrongEventRulesTest` | Pesos del Eclipse por fase y del Nether por tamaño (suman 100 y siguen las tiradas), bonificación y armadura acotadas, material por fase, tamaños crecientes en potencia/caída/botín/restos, criaturas por tamaño y probabilidad |
| `role/PathRulesTest` | Ids de los escalones, niveles aprobados y multiplicador de S6, exclusividad de sendas, bifurcación (una rama; S6 acepta cualquiera), migración (conserva la de más rangos; empate A) y rangos corruptos |
| `role/KeystoneRulesTest` | Tabla de piedras angulares (3 distintas por rol, Legión solo con esbirros), Sobrecarga cada 4.ª, Baluarte (umbral y espera), esperas acotadas y progreso, valores acotados |
| `config/ConfigMigrationTest` | El nivel máximo antiguo (30) pasa a 50 una sola vez; los valores elegidos a mano se respetan |

Ejecución: `.\gradlew.bat test` (también se ejecutan en `.\gradlew.bat build`).

### Prueba en partida (autor, 2026-11-03)

`main` en `6c709f9` compilado y probado en partida por el autor: **v15–v19 y v29–v41 ✔ según lo esperado**
(guías `docs/PLAYTEST_v15-v19.md` y `docs/historico/PLAYTEST_v29-v41.md`). Defecto encontrado: la pantalla de ajustes
del HUD solapa el texto de escala con el primer botón y la ayuda con Restablecer/Hecho.

### Resultado real en este bloque

En el entorno de desarrollo (sin acceso a los repositorios de Minecraft/Fabric) se compilaron las
clases probadas y las pruebas con el JDK 21 y JUnit 4.13.2 local, y se ejecutaron con `JUnitCore`:

```
JUnit version 4.13.2
OK (17 tests)
```

La primera ejecución dio 2 fallos que eran **errores de las propias pruebas** (expectativas mal
calculadas), no del código; se corrigieron y se documentan en el informe del bloque.

**No verificado aquí:** `gradlew build`/`test` completos (requiere descargar Minecraft y Fabric).
`RoleRules`/`ProgressRules` se compilaron localmente con un *stub* mínimo de `AptitudesConfig`
(fuera del repositorio); en Gradle se usa la clase real.

## Comprobaciones estáticas usadas en cada cambio

- `javac` de todo el código (sin las librerías de Minecraft): detecta errores de sintaxis y de tipos
  que no dependen de Minecraft. **No** detecta errores de API de Minecraft ni `switch` incompletos.
- Script de imports: busca clases usadas sin importar.
- Validación JSON de todos los recursos y comprobación de que toda clave de traducción usada en Java
  existe en `es_es` y `en_us`, y de que no hay `%` inválidos.

## Pruebas manuales recomendadas (no automatizables aquí)

Protocolo detallado, con comandos y resultados esperados para la v15–v19: [PLAYTEST_v15-v19.md](PLAYTEST_v15-v19.md).

1. Servidor dedicado + 2 clientes: subir de nivel en la Hoguera, desconectar y reconectar → atributos
   iguales y sin modificadores duplicados (`/attribute @s minecraft:generic.max_health get`).
2. Morir y reaparecer: roles, árbol, accesorios y almas se conservan.
3. `legendaryExclusive = true`: dos jugadores intentan aprender la misma legendaria → solo uno.
4. `attributeScaling = SOFTCAP`: con más de 40 puntos, la pantalla y el efecto real crecen más despacio.
5. Romper bloques con niveles altos de Minería: sin bloques fantasma.
6. Pesca: pescar peces sube Pesca (toast de XP); la basura no. `/aptitudes admin` para subir a 50 y
   comprobar Gracia del delfín al nadar, Poder del conducto en el agua y tesoros.
7. Rendimiento decreciente: matar más de 20 mobs del mismo tipo en un minuto → el toast de XP baja;
   cambiar de tipo de mob → XP completa.
8. Pantalla K: las 10 tarjetas (5×2) caben sin salirse del panel (escalas de GUI 2, 3 y automática).
9. `legendaryExclusive = true` con 2 jugadores: A aprende la legendaria de su rol → en el árbol de B
   (mismo rol) el botón Mejorar queda inactivo y la ficha dice «La tiene A». A pierde el nodo (reinicio
   del árbol) → B puede aprenderla sin reabrir el juego.
10. Colocar un tronco y romperlo → sin toast de XP de Tala; talar un árbol natural → XP normal.
    Plantar un brote, dejar que crezca y talarlo → XP normal (el tronco de la base no cuenta como colocado).
    FIX-08, con Herbolista y Druida en Base: colocar y romper la misma flor 30 veces → la prueba de Maestro suma como mucho 1
    y la XP baja; romper flores naturales y cosechar trigo maduro → suma siempre.
    Druida: plantar un brote no suma a la prueba; al crecer el árbol suma 1 en ~1 s (un roble oscuro 2×2 suma 1). Arrancar el
    brote y poner un tronco a mano no suma. Plantar, salir del mundo, volver y hacerlo crecer → suma. Un árbol talado antes de
    1 s tras crecer puede no contar.
11. Colocar redstone sobre un bloque donde no se puede (p. ej., en el aire con clic en agua) → sin XP de
    Ingeniero; colocarla bien → XP. Colocar y romper la misma pieza 40 veces en un minuto → la XP baja.
12. Lanzar la definitiva, salir y volver a entrar → la espera sigue (HUD incluido). Repetir cerrando el
    servidor: la espera continúa donde estaba.
13. Levantar el Muro elemental y cerrar el servidor antes de 10 s → al volver, el muro desaparece en los
    segundos que le quedaban. Picar un bloque del muro → no suelta nada ni da XP.
16. Árbol v23: un rol base muestra al final del árbol las filas «Maestro» y «Definitivo» bloqueadas (velo,
    candado, ficha «Bloqueado…»). `/roles admin settier J <rol> 1` → la fila Maestro brilla y se puede aprender
    (2 rangos, puntos +10). Equipa una activa nueva (índice 5-8) y úsala; sal y entra: sigue equipada.
    `/roles admin settier J <rol> 0` → los nodos evolucionados vuelven a 0.
17. Mundo guardado antes de la v23 con activas equipadas en V/B → siguen siendo las mismas tras actualizar.
18. Animaciones v24: lanza una activa de cada categoría (Bersérker, Mago, Asesino, Paladín, Ingeniero) →
    gesto del brazo, sello que gira bajo los pies y remate propio con sonido; otro jugador cerca también lo ve.
    En el HUD la ranura destella y el icono rebota. En el árbol, aprender un rango hace latir el nodo.
19. Colisión v26: transfórmate en murciélago o pollo → cabes por un hueco de 1 bloque de alto y la cámara
    baja; F3+B muestra una caja pequeña. Transfórmate en un mob grande → caja de 1,2 de ancho como máximo.
    Otro jugador ve la caja correcta. `logs/latest.log` no debe tener el aviso «La colisión de las
    transformaciones no se aplicó».
20. Mesa del gremio v27: en la mesa de trabajo, el patrón de una pieza de armadura de rol no da nada.
    Clic derecho en la Mesa del gremio → cuadrícula 3×3; el mismo patrón da la pieza; mayús+clic fabrica
    varias; al cerrar, los ingredientes vuelven al inventario. Un aldeano sigue tomándola como bloque de
    trabajo. En el grimorio, la receta dice «Mesa del gremio».
21. Atributos v27 (con un `config/aptitudes.json` nuevo): 10 puntos en Vigor dan +7 de vida (antes +10).
22. Combos v28: golpea zombis seguidos → «×2…×5» junto a la mira y más daño; el 6.º golpe hace el remate de tu
    categoría y aparece «¡REMATE!». Espera 3 s → el contador desaparece. Recibe un golpe fuerte → se rompe.
    Contra otro jugador no cuenta. Con el Asesino, el recurso Combo sube el doble.
14. Escala de interfaz 4 (o ventana pequeña): abrir la pantalla de roles (J) → aparece una barra a la
    derecha; rueda fuera del árbol o RePág/AvPág hasta ver «Hecho»; el zoom del árbol no cambia.
15. En el Nether, sobornar a un piglin (Soborno) → deja de atacar en menos de medio segundo. Con el
    camuflaje del Cambiaformas, los piglins brutos y hoglins no te persiguen.

# v32 — runas de armas (OBSOLETA: sistema retirado)

1. Fabrica las cuatro runas en la Mesa del gremio; verifica que no se fabriquen en mesa de trabajo.
2. Sostén un arma de rol y una runa en manos opuestas, usa la Mesa del gremio y confirma consumo y mensaje de ranura.
3. Engarza una segunda runa diferente; una tercera y un duplicado deben rechazarse. Cierra/abre el mundo y verifica persistencia.
4. Prueba Fuego, Robo de vida, Aceleración y Fuerza; comprueba magnitudes y enfriamiento indicados en `docs/BALANCE.md`.
5. Confirma que una espada vanilla no admite runas.

# v33 — jefes propios (verificación manual)

1. En una torre nueva, llega a la azotea y derrota al Centinela; revisa barra, nombre y su núcleo.
2. En un santuario de Hoguera nuevo, lucha con el Oráculo. En cada tipo de campamento nuevo, aparece el Campeón con la variante correspondiente.
3. Reduce la vida de un jefe por debajo de 2/3 y 1/3: cada fase debe activarse una sola vez, incluso tras salir y volver a cargar el chunk.
4. En fase final, observa el aviso/partículas antes del golpe de área; el Oráculo aplica lentitud. Comprueba alcance y tiempos de 3–4 s.
5. En la Mesa del gremio, aplica cada núcleo una vez a una hoja o foco de evolución: consume el material y sube +0,5 daño. Duplicados y núcleos adicionales se rechazan; bonificación máxima +1,5.
6. Reinicia el mundo y confirma que no reaparecen jefes ya vencidos y que el progreso/núcleos de armas persiste.

# v34 — el Eclipse (verificación manual)

1. `/aptitudes eclipse` muestra los días hasta el próximo. `/aptitudes eclipse start` (operador): mensaje,
   sonido, el cielo enrojece poco a poco y aparece la barra «Eclipse · Penumbra».
2. A los ~2,5 min (Totalidad): sol con anillo carmesí, ceniza, relámpagos sin daño y oleadas cada 30 s. Las
   criaturas llevan casco oscuro y no arden. No más de 12 vivas alrededor de cada jugador.
3. A mitad del evento aparece el Heraldo del Eclipse con barra de jefe. Con dos jugadores juntos, un solo
   Heraldo con más vida; separados (>64 bloques), uno cada uno. Suelta el Núcleo del eclipse y fragmentos.
4. Fabrica la Runa del Eclipse en la Mesa del gremio y engárzala: más daño contra élites (no contra criaturas normales).
5. Muere durante el evento: al terminar no recibes la recompensa de superviviente; otro jugador que no murió sí.
6. `/aptitudes eclipse stop`: las criaturas del eclipse se disuelven, el cielo vuelve a la normalidad, sin recompensas.
7. Eclipse natural: con `/time set` ponte en el día 9 al atardecer (18:00): aviso con campana. Al amanecer del
   día 10 empieza solo. Reinicia el servidor a mitad: el evento continúa y las criaturas cargadas siguen.
8. En el Nether durante un eclipse: sin cielo rojo ni HUD; al volver, el estado se restablece.
9. Mayús + O → «Cielo del Eclipse» desactivado: cielo normal, pero viñeta y ceniza visibles.
10. Dificultad Pacífica: hay cielo y avisos, pero no aparecen criaturas ni Heraldo.

# v35 — Runas+ (OBSOLETA: sistema retirado)

1. Fabrica Escarcha, Trueno y Guardia en la Mesa del gremio; no se fabrican en la mesa de trabajo.
2. Escarcha: el objetivo queda con Lentitud II 3 s y salen copos de nieve.
3. Trueno: contra un grupo de zombis, a veces salta una chispa a 2 cercanos (3 de daño). Nunca a otro jugador,
   a tu lobo ni a tus esbirros. No se encadena sin fin.
4. Guardia: corazones dorados al golpear, hasta 6 de absorción; una manzana de oro no se reduce.
5. Robo de vida: el arma ya no «parpadea» en la mano al curar.
6. Quitar runa: Mayús + clic derecho en la Mesa del gremio con el arma y la otra mano vacía. Sin esmeraldas →
   aviso; con 4 → se quita la última, sonido de afilador y mensaje. Con Fuerza o Aceleración, el daño o la
   velocidad del tooltip vuelven al valor sin runa. El foco no dispara al hacerlo.
7. Sin agacharse, la Mesa sigue abriendo la fabricación y engarzando runas como antes.
8. Cambia `runeThunderChance` a 1.0 y `/aptitudes admin reload`: la descarga sale en cada golpe (con su espera).

# v36 — anti-granjas persistente (verificación manual)

1. Coloca piedra, rómpela: sin XP de Minería (como antes).
2. Coloca piedra, guarda y sal del mundo, vuelve a entrar y rómpela: **sigue sin dar XP** (antes sí daba).
3. Reinicia el servidor dedicado y repite: tampoco da XP.
4. Con dos partidas distintas en el mismo cliente: un bloque colocado en la primera no afecta a la misma
   posición en la segunda.

# v37 — sonidos propios (verificación manual)

1. Activa los subtítulos (Opciones → Accesibilidad). `/aptitudes eclipse start`: suena «El sol se apaga»;
   en la totalidad, «Totalidad del Eclipse»; a mediodía, «Llega el Heraldo».
2. Atardecer del día anterior a un eclipse: «Campana lejana del Eclipse».
3. Remate de combo: el golpe común suena junto al sonido de la categoría.
4. Engarzar una runa: campanilla. Quitarla (Mayús + clic en la Mesa): raspado y chasquido.
5. Con el volumen de «Criaturas hostiles» a 0 no se oyen los sonidos del Eclipse (categoría Hostil).

# v39 — interfaz con escala grande (verificación manual)

1. Opciones → Gráficos → Escala de interfaz **4** con ventana 1920×1080, y **3** con ventana 1280×720.
2. Pantalla K (tecla K): si no cabe, aparece una barra dorada a la derecha; la rueda del ratón mueve la
   ventana y los botones Confirmar/Reiniciar siguen funcionando en su sitio. Con escala 2 no hay barra.
3. Pantalla de roles, grimorio, Mesa del gremio y ajustes del HUD (Mayús + O): nada se sale ni se solapa.
4. Durante un Eclipse, engarza una runa: el aviso de la barra de acción ya no queda tapado por la barra del Eclipse.

# v40 — pantalla de configuración (verificación manual)

1. Mundo de un jugador (con trucos): `/aptitudes config` → «Servidor · puedes editar». Busca `eclipse`.
2. Cambia `eclipseIntervalDays` a 5 (✔): mensaje «Configuración: eclipseIntervalDays = 5»; `config/aptitudes.json`
   lo guarda; `/aptitudes eclipse` cuenta con el nuevo intervalo.
3. Escribe 9999 en `eclipseMaxMobsPerPlayer`: se aplica 40 (el tope). Escribe «abc» en un número: aviso en rojo.
4. Botón de un booleano (`combosEnabled`): cambia Sí/No al momento.
5. Servidor con un jugador no operador: la pantalla está en solo lectura y los botones desactivados.
6. Cambia `runeThunderChance` a 0.5: el tooltip de un arma con Trueno muestra «50 %».
7. Pestaña ⚙ en la pantalla K abre la configuración; «Hecho» vuelve a la pantalla K.
8. Con Mod Menu instalado: Mods → Aptitudes → Configurar abre la misma pantalla. Sin Mod Menu, el juego arranca igual.

# v41 — eventos rotativos (verificación manual)

1. `/aptitudes event`: «Próximo evento: X, dentro de N días».
2. `/aptitudes event start soul_fog`: cielo gris azulado, almas y ceniza blanca, barra «Niebla de almas»;
   oleadas pequeñas de no muertos a pie (zombis, esqueletos y sus variantes; sin fantasmas) que sueltan Fragmentos de alma. `/aptitudes event stop`: se disuelven.
3. `/aptitudes event start ember_rain`: cielo anaranjado; cada ~25 s una estela de fuego cae cerca y explota
   sin romper bloques, dejando lingotes. Recibir el impacto hace daño.
4. `/aptitudes event start eclipse`: igual que antes (sol con anillo rojo).
5. Con un evento en curso, `start` de otro → «Ya hay un evento en curso».
6. Pon `worldEventWeightEmberRain = 0` en la configuración (v40): `/aptitudes event` nunca anuncia la Lluvia de brasas.
7. Calendario natural: ve al día 9 al atardecer (`/time set`): la campana anuncia el evento elegido y al día
   siguiente empieza ese (la Niebla a las 18:00).
8. Mundo con Eclipses anteriores (v34–v40): carga sin errores y el calendario continúa.

# v65 — Errante Velado (verificación)

El autor confirmó realizadas las pruebas previas en partida y la aparición del Errante durante Niebla de almas.
Esta aceptación general se registra sin añadir métricas ni atribuirle capturas o mediciones no entregadas.

El pulido posterior añade regresiones en `tools/testing/errante/`, con el jugador local reutilizado del
laboratorio del Osario. Se ejecutan con Java 21 mediante
`gradlew.bat -I tools/testing/errante/runtime.init.gradle runErranteQa --offline --console=plain`.
El informe del servidor queda en `build/errante-qa/gametest.xml`. El mod de laboratorio se carga solo
al usar ese script y queda fuera del JAR de producción.
Los escenarios comprueban cambio de objetivo antes del aviso, en el tick 6 y después del aviso,
pausa de navegación durante hurt con y sin objetivo, recuperación de la persecución y Heraldo de la Muerte.
La prueba del límite del aviso desactiva temporalmente la IA para fijar el orden de asignación en ese tick.
Los demás escenarios de combate dejan que el servidor avance el reloj y la IA.
JUnit comprueba que el contorno cian pertenece al sector real en distintas orientaciones y a escala 1 y 1,35.
La compilación final con Java 21 (`gradlew.bat build --offline --console=plain`) terminó correctamente,
con 927 pruebas JUnit en 153 clases, cero fallos, errores u omisiones. Los seis GameTests quedaron aprobados.
Se comprobó que el JAR contiene la etiqueta de no muertos y excluye las clases del laboratorio.
La prueba de navegación deja actuar dos ticks
a la física antes de solicitar una ruta, para que Minecraft registre el apoyo del ejemplar recién activado.
La evaluación visual del contorno nuevo en cliente queda pendiente. El banco de servidor tampoco
reproduce audio en dos clientes; la confirmación del autor cierra las pruebas previas.
Durante el arranque se registró el error ya existente del avance
`aptitudes:aptitudes_achievements/summon_eclipse` (`No key id` en su predicado de objeto).
El servidor ejecutó las seis regresiones; ese recurso queda fuera del alcance de este ajuste.

- `SpectralRendRulesTest`: comprueba alcance, altura, sector, reloj y deduplicación de impactos.
- `FogErranteRulesTest`: comprueba pertenencia a la sesión, retirada y persistencia del estado del evento.
- La validación en Minecraft 1.21.1 cubrió el ataque hasta tres blancos, las cancelaciones por muerte y por
  cierre de Niebla, los límites de oleadas y retirada, y la recuperación de la sesión tras reiniciar un
  servidor integrado. También se comprobó la limpieza al recargar un chunk descargado.
- El cliente registró los siete sonidos y recibió el de preparación a 2 y 12 bloques. A 24 bloques quedó
  fuera del radio. Ese registro local cubre un cliente; la confirmación general del autor no aporta
  un registro específico de comparación auditiva entre dos clientes.
- En un mundo de desarrollo, invoca `aptitudes:errante_velado` y pasa a supervivencia. Comprueba desde varios
  ángulos los cinco jirones, la elevación antes del barrido, las cinco motas, los sonidos y el colapso.
- Con dos jugadores en el sector, comprueba un impacto por objetivo y Debilidad I. Repite detrás de un bloque,
  fuera del sector y con un jugador creativo. Contrasta el alcance del afijo Gigante.
- Arranca `/aptitudes event start soul_fog`. Distingue los Errantes de la oleada de uno invocado con
  `/summon`. Detén el evento y comprueba retirada escalonada sin XP ni botín; el invocado debe permanecer.
  Repite descargando un chunk o reiniciando el servidor; una sesión nueva no debe recuperar criaturas antiguas.
- Con la Niebla activa y `doMobLoot` habilitado, mata varios Errantes de la oleada. Comprueba que una muerte
  válida puede dejar un Jirón, con un máximo de uno. Repite con `doMobLoot=false`, `/kill` y un invocado.

# v29 — grupos (verificación manual)

1. Con dos clientes, pulsa `P`, invita desde la lista y comprueba que el segundo recibe botones clicables Aceptar y
   Rechazar. Rechaza una invitación; repite y acepta. Confirma que caduca tras 60 s.
2. Forma un grupo de cinco; una sexta invitación debe rechazarse. Comprueba el líder marcado, salir y expulsar.
   Reinicia el servidor y verifica que el grupo y sus opciones siguen guardados.
3. Con el líder a 25 % y luego 50 % de XP compartida, mata criaturas cuerpo a cuerpo y con arco. Los miembros
   conectados en otras dimensiones reciben XP de Combate/Tiro con arco y del rol de combate; el atacante conserva
   su XP. Comprueba que `xpDiminishing` se aplica antes del reparto y que la XP recibida no se reparte otra vez.
4. En un grupo de cinco conectados, comprueba el máximo de +20 %; desconecta integrantes y confirma que el extra
   disminuye en pasos de 5 %. Cambia los campos `party*` desde la configuración del servidor y comprueba los límites.
5. Con fuego amigo desactivado, golpea a un compañero con ataque, arco, habilidad y runa. No debe recibir daño;
   activa `/party pvp` y repite. Prueba también las invocaciones del grupo.
6. Lanza curas y auras con y sin grupo: con grupo no deben afectar a jugadores ajenos; sin grupo deben conservar
   el comportamiento anterior. Verifica el HUD en la misma dimensión, en otra dimensión y tras desconectar.
7. En Eclipse, confirma un Heraldo por grupo y escalado de vida hasta cinco integrantes; sin grupo, los jugadores
   a menos de 64 bloques siguen compartiendo un Heraldo. En Niebla de almas comprueba oleadas y tope según grupo.

# v46.1 — Piedras angulares (verificación manual)

Preparación: `/roles admin setlevel J <rol> 50`, aprende la senda hasta S6 y la piedra angular S7 en la vista de
sendas. Activa los subtítulos para oír cada sonido.

1. Encima de la barra de habilidades aparece el icono de la plantilla (borde morado).
2. Carnicería: al matar, corazones y Prisa II. Detonación: al matar junto a un grupo, los cercanos reciben daño;
   no se encadena sin fin y no daña a compañeros de grupo ni rompe bloques.
3. Baluarte: baja del 30 % de vida → absorción y Resistencia; el icono se oscurece 60 s.
4. Sobrecarga: la 4.ª habilidad no gasta maná y su espera es la mitad; el icono late en dorado antes de ella.
5. Contagio (Herbolista B): envenena a un zombi y mátalo junto a otros: los cercanos quedan envenenados.
6. Legión (Nigromante A): 5 esbirros a la vez; al golpear, curan al jugador.
7. Espectro: tras una esquiva (nube), el icono late; el siguiente golpe es crítico.
8. Fortuna: matar criaturas suelta más botín de media; las élites a veces sueltan esmeralda.
9. Tempestad: chispas a enemigos cercanos al hacer críticos (y a veces sin crítico).
10. Santuario: en grupo, cada 5 s te curas tú y los compañeros cercanos.
11. `/aptitudes config`: cambia un campo `keystone*` (p. ej., `keystoneOverloadEvery = 2`) y comprueba el efecto.

# v46.0 — Nivel 50 y Sendas exclusivas (verificación manual)

1. Arranque con un `config/aptitudes.json` antiguo (con `"maxRoleLevel": 30` y sin `configRevision`): al cargar
   pasa a 50 y aparece `"configRevision": 46`. Con `"maxRoleLevel": 40` se queda en 40.
2. Mundo anterior con un rol que tenga dos sendas empezadas: al entrar, mensaje dorado «Sendas exclusivas: en
   … conservas la senda … y recuperas N puntos»; la senda con más rangos sigue aprendida y los puntos vuelven.
3. Pantalla de roles (J): botón «Sendas» abajo. En la vista: pestañas A/B/C, raíl de niveles (dorado los
   alcanzados), escalones S1–S6 con la bifurcación lado a lado y la piedra angular con candado.
4. Sin senda elegida: al aprender S1 de A aparece la confirmación; al aceptar, B y C se ven bloqueadas (velo y
   candado) en la vista y en el árbol. Intentarlo por comando (`/roles learn <rol>_b1`) da «Ya sigues otra senda».
5. `/roles admin setlevel J <rol> 50`: aprende S4; en la bifurcación elige S5x (confirmación); S5y queda
   bloqueada («Ya elegiste la otra rama»). S6 se puede aprender con S5x **o** S5y.
6. Tooltip de S6: valor ×1,5 del de S4 (p. ej., Bersérker A: robo de vida +3 % por rango). Comprueba en combate
   que el efecto suma (más curación al golpear).
7. Reasignar el árbol (`/roles respec <rol>` si está permitido) libera la senda y la rama.
8. Escala de interfaz 3 y 4: la vista de sendas cabe o se desplaza con la rueda; nada se solapa.

# v41.2 — Eclipse y Lluvia de brasas más fuertes (verificación manual)

1. `/aptitudes event start eclipse` en supervivencia. En la Penumbra: zombis y esqueletos con algunas piezas de
   malla (y el casco oscuro); ninguna se suelta al matarlos.
2. `/time set 3000` durante el evento (Totalidad): piezas de hierro, esqueletos wither en las oleadas y criaturas
   que aguantan más golpes y apenas retroceden. Un campeón con piezas de diamante.
3. `/aptitudes event start ember_rain`: la mayoría de meteoritos son como antes; algunos tienen estela más gruesa,
   bramido de aviso y una explosión mayor que no rompe bloques. Alrededor quedan bloques de magma que
   desaparecen a los 30 s sin dejar agujeros. Más lingotes en el suelo.
4. Tras los impactos aparecen cubos de magma y blazes; en los grandes, piglins brutos y hoglins que **no** se
   convierten en zombis pasados 15 s; en los enormes, esqueletos wither. `/aptitudes event stop`: se disuelven.
5. `/aptitudes config`: `eclipseMobArmor = 0`, `eclipseArmorChance = 0`, `eclipseTotalityBonus = 0`,
   `emberRainLargeChance = 0`, `emberRainHugeChance = 0` y `emberRainMobChance = 0` → comportamiento de la v41.1.

# v41.1 — HUD y Niebla de no muertos (verificación manual)

1. Mayús + O con escala de interfaz 2, 3 y 4: el título, «Escala: N %» (entre − y +), los 6 botones, la ayuda y
   Restablecer/Hecho no se solapan.
2. `/aptitudes event start soul_fog` en una llanura: zombis, zombis aldeanos y esqueletos; ningún fantasma.
3. Repite junto a un río o en la playa (ahogados y esqueletos pantanosos), en un desierto (momias) y en una
   llanura nevada (errantes).

# v31 — logros (verificación manual)

Prueba automática: `achievement/AchievementCatalogTest` (enum, JSON y traducciones coherentes).

1. Entra en un mundo nuevo y abre los avances (L): aparece la pestaña «Aptitudes» con el grimorio de icono y los
   17 logros bloqueados (en gris los que dependen de otro).
2. Descansa en una Hoguera, elige un rol, haz un remate de combo y engarza una runa: un aviso por cada uno, y su
   mensaje en el chat.
3. `/aptitudes event start soul_fog` y espera al final: «A través de la bruma». Si lo detienes con `stop`, no cuenta.
4. Forma un grupo: el logro lo reciben quien invita y quien acepta.
5. Mundo anterior a la v31 con un rol en Maestro y un contrato cobrado: al entrar se conceden «Vocación», «Maestro
   del oficio» y «Firmado y sellado» sin hacer nada más.
6. Con un datapack que borre un avance de la pestaña, el juego no falla (el logro simplemente no se concede).

# v42 — Alquimia, fase 1

Automático: `AlchemyRulesTest` comprueba energía al límite, dosis repetidas, máximos que bajan,
valores enormes, negativos y no finitos; el Velo necesita protección y atacante de evento y nunca
aumenta un golpe ni lo vuelve negativo. Los registros, recetas y entidades requieren Minecraft.
Comprobado el arranque de inicialización dedicado con `runServer --args="--initSettings --nogui"`:
el mod registra su contenido y termina correctamente; esto no abre un mundo ni prueba el destilado.
Iconos: `python tools/textures/gen_status_effects.py src/main/resources/assets/aptitudes/textures/mob_effect --check`.
Para regenerarlos añade `--preview hoja.png` y omite `--check`. Los pétalos se generan con `gen_items.py`.

Guion de regresión en partida (servidor dedicado y dos clientes; repetir con escala de interfaz 4):

Para comprobar las duraciones base, prueba sin Herbolistas o desactiva `alchemyHerbalistEnabled`.

1. Fabrica un saquito con su receta anterior. Colócalo solo en la cuadrícula: 1 pétalo, consumo de
   1 saquito; sin recoger el resultado no se consume. Prueba clic normal, Mayús y libro de recetas.
   El saquito restante conserva su curación y retirada de veneno. El pétalo muestra icono y nombre.
2. Con combustible y pociones raras, destila pétalo → Maná, Esencia de élite → Frenesí y Fragmento
   del eclipse → Velo. Maná + otro pétalo → Vigor del bosque. Comprueba 1 y 3 frascos, tolvas,
   retirada/cambio del ingrediente o frasco durante el proceso y reinicio a mitad del destilado.
   Una operación completa consume un ingrediente; una operación cancelada no da ni cobra el resultado.
3. Gasta energía con una activa; bebe Maná: +4 por segundo además de la regeneración habitual.
   Repite dosis justo antes de un pulso y al máximo: nunca supera la energía máxima ni da XP.
   Repite con amplificador 255 por comando: sigue siendo +4 por segundo. En espectador o muerto
   no recupera por este efecto; en creativo puede recuperar energía pero no gana XP.
4. Mide `/attribute @s minecraft:generic.attack_speed get`, bebe Frenesí repetidamente y aplica
   `/effect give @s aptitudes:frenzy 60 255`: solo +15 % de la base, sin daño extra por golpe.
   La leche y la caducidad retiran exactamente ese modificador. Reconecta y reinicia con el efecto
   activo: conserva el tiempo guardado y una sola bonificación. Muere: el efecto no vuelve al reaparecer.
5. Con Velo, compara golpes idénticos de criaturas con/sin `aptitudes.eclipse` y
   `aptitudes.world_event`; usa `/tag` en criaturas de prueba y flechas de un esqueleto marcado.
   Solo las marcadas reducen el daño por el factor 0,80 (armadura y otras reducciones siguen vigentes).
   Tener las dos marcas o amplificador 255 no aumenta la protección. Un jugador con esas etiquetas
   no cuenta como criatura; caídas y meteoritos sin criatura atacante tampoco. Prueba con los tres
   eventos reales, incluyendo el Heraldo, no muertos de la Niebla y criaturas de la Lluvia de brasas.
6. Vigor: curación gradual, alimento/saturación con máximos vanilla. Con vida y hambre completas,
   repetir dosis no rebasa los topes. Nunca se toca la XP vanilla ni la XP de rol, tampoco por comandos.
7. Convierte las cuatro pociones con pólvora y aliento de dragón y fabrica flechas; comprueba
   nombres, iconos y duración reducida vanilla. Con dos jugadores y en grupo, las áreas beneficiosas
   pueden afectar a ambos; no hay reparto de XP, recompensas ni multiplicación por miembros.
8. Repite nombres y tooltip en `en_us` y las siete variantes de español; sin claves visibles,
   iconos ausentes ni texto solapado. Las ventajas y el capítulo se verifican a continuación.

## v42 — fase 2 (guion de regresión manual)

Automático: `BrewingRulesTest` (duración, instantáneos, velocidad, desbordamiento y XP hasta cero),
`AlchemyXpPersistenceTest` (codec real con JsonOps, límites y ventana tras guardar/cargar) y
`AlchemyConfigValidationTest` (siete valores por defecto, límites y no finitos). El build valida además
el único campo de `aptitudes.accesswidener` contra Yarn 1.21.1. No se añaden dependencias ni mixins.
Comprobación estática con los glifos bitmap vanilla: ambos textos de «Alquimia» se parten en 24 líneas
de hasta 224 px en la ventana mínima (380×236); cabecera de menos de 50 px, índice de 23 filas dentro
del borde y contenido desplazable. Esta medición no sustituye la inspección en el cliente real.

1. Mide una operación sin Herbolista (20 s) y con Herbolista principal/secundario dentro de 8 bloques
   (aproximadamente 13,35 s). Abre el soporte, ciérralo y aléjate a 20 bloques: conserva la ayuda; a más
   de 32 bloques, desconectado, muerto, en otro mundo, creativo/espectador o sin rol activo, deja de ayudar.
2. Comprueba tres frascos frente a uno: una sola concesión de XP por operación. Dos Herbolistas, incluso
   en grupo: un beneficiario y una bonificación; tiene prioridad quien abrió, luego el más cercano.
   Reabrir, clic rápido, recoger mediante tolva o volver a introducir el resultado nunca vuelve a cobrar.
3. Poción rara + pétalo con ayuda: Maná de 15 s. Frenesí 90 s, Velo 135 s y Vigor 45 s de regeneración;
   Saturación no aumenta. Pasa luego Maná a Vigor, a arrojadiza y a persistente: solo +50 % desde la
   nueva receta, sin acumulación de porcentajes ni potencia. Tooltip: una duración y un modificador,
   tanto en el inventario como en el grimorio. Repite con pociones vanilla y varios ingredientes.
4. Retira/cambia ingrediente o frascos durante el proceso; cancela antes del último tick, usa tolvas
   y prueba varios soportes a la vez: nunca XP sin consumir el ingrediente de una receta real.
   Configura el bono de velocidad a 0 y 1 para verificar ambos extremos y su finalización única.
5. Completa más de 12 operaciones con efectos en cinco minutos: 4/4/4/3/2/2/1…/0 XP base, según
   multiplicadores de rol. Cambia de soporte, reconecta y reinicia entre operaciones: el contador sigue.
   Muere y reaparece: tampoco se borra. Las pociones sin efectos y `/experience` no dan esta XP.
6. Guarda/carga un chunk a mitad de destilado y después de terminar; comprueba frascos, duración y
   ausencia de cobro repetido. No fuerza chunks descargados. La prioridad del soporte se conserva.
   Con dos Herbolistas abriendo alternadamente, solo la apertura nueva cambia la prioridad.
7. Edita las siete opciones por archivo y pantalla del servidor: límites documentados, NaN/infinitos
   rechazados. Con ventajas desactivadas queda el destilado vanilla. Un cliente sin permisos no cambia nada.
8. Grimorio con escala 4 y ventana útil 426×240: 23 capítulos dentro del índice, «Alquimia» con cuerpo
   desplazable y recetas del registro (iconos/tooltip con entradas y salidas reales). Pulsa los pétalos:
   abre su extracción desde la receta sincronizada. Repite en inglés y siete variantes de español.

# T4 — llaves y cámaras (verificación manual)

1. Con un templo del Custodio (ver T3), vence al Custodio: suelta **cuatro llaves** (cobre, hierro, oro, diamante) además de la
   llave del Relicario, con el aviso «El Custodio cae y deja cuatro llaves».
2. Las **cuatro puertas de cámara** están en la cámara del Custodio: cobre al oeste, diamante al este y hierro y oro en el muro
   norte (a izquierda y derecha). Cada una solo cede a la llave de su metal: con otra, aviso de metal; con una llave de otro
   templo, aviso de templo; con la mano vacía, aviso de que necesita una llave.
3. Antes de vencer al Custodio las puertas avisan de que él guarda las llaves.
4. Al abrir una puerta la llave se consume y la cámara se abre con su cofre. El botín crece de cobre a diamante.
5. El Relicario con el Vaso de vida sigue funcionando con la llave del templo.
6. Los templos antiguos no tienen cámaras: el Custodio solo suelta la llave del Relicario.
7. Guarda y recarga el mundo con una cámara abierta: sigue abierta y las demás cerradas.

# T3 — Templo del Custodio (verificación manual)

Desde T3d los chunks **nuevos** generan este templo solos (los ya generados conservan el antiguo). Para verlo sin explorar, en un mundo de pruebas y sobre terreno llano:

1. `/place feature aptitudes:custodian_temple` (en cualquier punto; si el terreno no es apto no coloca nada: prueba en
   una llanura). Debe aparecer un templo de 31×31 con la entrada al sur.
2. **Atrio** (sur): columnas y la entrada de 3×3; un arco en el tabique lleva a la **sala del puzle** (norte).
3. **Sala del puzle:** palancas y luces en el muro norte, el Sello y una **trampilla de piedra sellada** en el suelo; con
   anillo II o más, placas con velas. Resuelve el puzle: la trampilla desaparece y se ve la **escalera** hacia abajo.
4. **Subsuelo:** la escalera baja a una **antesala** cerrada por la **Puerta del Custodio**. Sin Ancla del Velo: aviso.
   Antes de resolver el puzle hay que vencer al **Autómata Antiguo** del atrio: despierta al entrar (aviso en pantalla),
   mientras vive las palancas no responden y el Sello dice que vigila el atrio. `/give @s aptitudes:ancla_del_velo` y úsala sobre la puerta:
   se consume, la puerta cede y aparece el Custodio.
5. **Cámara del Custodio:** Relicario y dos cofres. Al vencerlo suelta la llave del Relicario (como el templo antiguo).
6. Comprueba que no hay cuevas, agua ni lava abiertas en el subsuelo y que ningún bloque queda fuera de los 31×31.
7. Un templo antiguo ya generado sigue funcionando igual que antes.

# T2 — materiales de la Niebla (verificación manual)

1. Inicia la Niebla (T1) y mata un Errante Velado: suelta Jirón de Velo Espectral con frecuencia alta.
2. Mata un Osario Quebrado de la Niebla: suelta Núcleo del Osario (≈ 85 %). Un Osario de huevo de aparición **no** lo suelta.
3. Fuera de la Niebla no aparecen Errantes ni Osarios, así que no hay forma de conseguir ninguno de los dos materiales.
4. En la Mesa del gremio coloca 3 Jirones + 2 Núcleos + 3 Fragmentos de alma + 1 diamante en cualquier orden: sale el
   Ancla del Velo. Con una cantidad menos, no. En una mesa de crafteo normal no se puede fabricar.
5. El grimorio, capítulo de recetas: la receta del Ancla aparece con sus iconos y el tooltip del Ancla se lee bien.
6. Bestiario: el Errante y el Osario muestran sus materiales en el botín.
7. Textos en inglés y en las variantes de español; las texturas se ven nítidas en el inventario y en la mano.

# T1 — eventos por activación (verificación manual)

1. (Cambiado) El aldeano del gremio **ya no** inicia la Niebla: con Mayús + clic derecho solo se abre el comercio.
2. Abre el tablón de contratos hasta que una de las 3 ofertas del día sea «Convocar la Niebla de almas» (con rol en Normal o más;
   cambia de día con `/time add 24000` o usa otra cuenta). Acéptala: aparece «Contrato aceptado» y arranca la Niebla para todos los
   jugadores. Dura 24 000 ticks y termina con «La niebla se disipa»; al sobrevivirla el contrato queda listo para cobrar.
3. Con la Niebla en curso, intenta aceptar otra oferta de Niebla: «No puedo hablar de eso ahora…» y **no** se acepta ni se reinicia.
4. Tras terminar, intenta aceptarla otra vez: «Los muertos se han ido, pero volverán». Tras 10 días (`/time add 240000`): se puede.
5. Apaga y enciende el servidor con la Niebla en espera: la espera se conserva (`last_fog_start` en `aptitudes_world_events`).
6. Con `worldEventWeightSoulFog = 0`: la oferta sale pero no se acepta y avisa de que está desactivada.
7. Construye un marco de obsidiana en el Overworld y enciéndelo con yesca: empieza la Lluvia de brasas. Enciéndelo
   otra vez o abre otro portal antes de 5 días: no empieza. Un portal ya abierto que vuelves a encender no cuenta.
8. Enciende un marco en el Nether o en el End, o con lava o una flecha incendiaria: no cuenta. Spamear el encendido no genera
   más de 16 comprobaciones (sin efecto visible).
9. `/aptitudes event start soul_fog` y `ember_rain` siguen funcionando y **no** consumen la espera.
10. El calendario ya no elige Niebla ni Lluvia: solo avisa y programa el Eclipse.

# v30 — contratos del gremio (verificación manual)

1. Fabrica un Tablón (3 papel arriba, 3 tablones en medio y 1 tablón abajo en el centro) y úsalo: 3 ofertas con
   objetivo y recompensa legibles; cerrar y abrir no las cambia.
2. Acepta una de Caza y mata a la criatura indicada: progreso en la barra; al completarla, aviso «¡Contrato
   completado!». Cóbrala: esmeraldas, XP de rol y reputación. Esa oferta ya no se puede volver a aceptar hoy.
3. Entrega sin llevar suficiente: aviso y **no** se quita nada. Con la cantidad completa: se entrega.
4. Pasa al día siguiente (`/time add 24000`): ofertas nuevas; el contrato que tenías en curso sigue igual.
5. En grupo: la Caza de un miembro avanza el contrato del otro (conectado).
6. Con el rol en Maestro: aparecen ofertas Élite; en Definitivo, Legendarias (Jefe o Evento).
7. `/aptitudes event start soul_fog` y espera al final (o detenlo con `stop`: no cuenta); un contrato de Evento
   de Niebla avanza al terminar el evento con éxito.

# ECO-2 — sobrantes, ficha y Damnorath (verificación manual, pendiente)

1. Mesa del gremio: brújula + 2 fragmentos de alma + 2 papeles dan 1 Ficha de expedición; úsala e inicia una expedición.
2. `/loot give @s loot aptitudes:chests/custodian_diamond` varias veces: cada vez sale exactamente 1 Damnorath.
3. Con ofertas Difíciles o superiores, cambia de día hasta ver «Entrega de sobrante»: paga 10 esmeraldas y 6 fragmentos, sin vale
   ni emblema, y la tarjeta muestra el objeto pedido.
4. Pulsa «Entregar» sin el objeto: aviso y no se quita nada. Con 2 unidades: se quita solo 1 y se puede cobrar.
5. Sal y vuelve a entrar con el contrato activo: conserva objetivo, progreso y pago.
6. En 426×240 y en español, comprueba que la tarjeta y el tooltip se leen (p. ej. con el Cráneo del Gran Osario).

# v80 — Armadura Ascendida (verificación manual)

1. `/give @s aptitudes:ascended_template` y `/give @s aptitudes:champion_heart 4`; coloca una pieza de netherita en la mesa de
   herrería con la plantilla y el corazón: sale la pieza Ascendida (conserva encantamientos). Repite con las 4 piezas.
2. Equipa solo 3 piezas: no hay bonus ni aviso. Equipa las 4 con un rol principal: aviso «Armadura Ascendida: <aspecto>»,
   partículas del color del rol y los efectos del rol (p. ej. Bersérker: +10 % de daño; Mago: −25 % de maná).
3. Con el set completo y sin rol principal: solo el bonus común (−10 % de coste y esperas, +10 % de daño de habilidades).
4. Cambia de rol principal (Hoguera): el aspecto cambia al siguiente segundo; con el rol antiguo ya no hay efecto.
5. Usa un Vale de armería: recibes una Plantilla de ascensión. El aldeano del gremio (nivel 3) lo vende por 32 esmeraldas y 4
   fragmentos de alma.
6. Abre los cofres de una torre, un campamento y el Custodio: aparecen plantillas, nunca piezas de rol antiguas (sin errores de
   «unknown item» en el registro del servidor).
7. Mata un campeón varias veces: ~10 % suelta una plantilla.
8. Grimorio → «Armadura Ascendida»: muestra las 4 piezas, la plantilla y el corazón con sus recetas reales.

# v81 — correcciones de la prueba en partida (verificación manual)

1. Mata o acércate a un campeón: la barra aparece **arriba y centrada**, sin tapar la barra de habilidades; con varios, crece hacia abajo
   sin pasar de la mitad de la pantalla.
2. Bloque de estado sobre el hambre: ya no hay barra verde; sobre las barras de recurso de rol aparece su nombre (p. ej. Furia).
3. Grimorio (K/tecla del libro): índice solo de texto, cabecera con título y subtítulo sin ilustración, pestañas sin cajas.
4. Hoguera: piedras irregulares alrededor, troncos, espada con espiral y llama animada; se ve bien desde todos los lados.
5. `/give @s aptitudes:berserker_weapon_master`: en la mano, el suelo y un marco se ve plano y limpio (sin bultos ni bordes).

# T5 — Espera del Damnorath y migración de eventos (verificación manual, pendiente)

1. `/give @s aptitudes:resonador_del_umbral 3`. Clic derecho sobre una Hoguera en el Mundo Normal: empieza el Eclipse y se
   consume **un** Damnorath.
2. Con el Eclipse en curso, usa otro: no se consume y la barra de acción dice que ya hay otro evento del mundo en curso.
3. Termina el Eclipse (`/aptitudes eclipse stop` o espera el final) y usa Damnorath enseguida: no se consume y avisa con los días de
   juego que faltan (≈3). `/time add` no cambia la espera (usa el reloj del mundo).
4. Cambia `eclipseSummonCooldownDays` a 0 en la pantalla de configuración: se puede usar de inmediato. Con `eclipseEnabled = false`: avisa y no se consume.
5. Reinicia el servidor tras un Eclipse: la espera se conserva (se guarda en `aptitudes_eclipse`).
6. Configuración antigua: pon `"worldEventWeightSoulFog": 0, "worldEventWeightEmberRain": 0, "configRevision": 83` en `config/aptitudes.json`
   y arranca: ambos pasan a 1. Con `configRevision` 84 y un 0 a mano, se respeta (la Niebla por aldeano no responde).
7. Sin Damnorath ni comando, deja pasar varios días de juego: el Eclipse **no** sale por calendario aunque el `config` tenga
   `worldEventWeightEclipse` mayor que 0.

# C2 — Cachés de rendimiento (verificación manual, pendiente)

1. Con un rol con senda aprendida (p. ej. +crítico), compruébalo en el árbol y golpea: el efecto sigue ahí. Gasta un punto en otro nodo de
   la senda: el efecto cambia **sin reiniciar** (la caché se invalida con `RoleData.version()`).
2. Cambia de rol principal con la Hoguera, haz Reiniciar del árbol y muere y reaparece: ningún efecto de senda ni piedra angular queda
   «pegado» del estado anterior.
3. Con spark (`/spark profiler start --thread *`) en un servidor con 5–10 jugadores peleando, compara el tiempo en `PathEffects.all` y
   `Keystones.active` con la versión anterior (R4, aún sin medir).

# C7 · S3 — Parada y contraataque (verificación manual, pendiente)

1. Con un escudo, alza el escudo **justo** cuando un zombi va a golpearte: aviso «¡Parada!», partículas y sonido agudo; el zombi queda
   inmóvil unos 2 s (Lentitud y Debilidad). Si lo alzas con antelación (más de 4 ticks antes del golpe) no hay parada.
2. Golpéalo cuerpo a cuerpo en el plazo (3 s): aviso «¡Golpe de gracia!» y el daño es ×1,5. Un segundo golpe ya no multiplica.
3. Espera más de 3 s tras la parada: el golpe es normal. Cambia a un arco: la flecha no gasta el golpe de gracia.
4. Un esqueleto o una flecha (a distancia) bloqueados con el escudo **no** abren parada.
5. El Wither, el Dragón, el Warden y los jefes del mod no se aturden ni abren golpe de gracia.
   Un élite o un campeón parado **no** queda inmóvil: pierde postura (25 de 60) y abre golpe de gracia; la tercera parada seguida (o una
   parada tras varios golpes) rompe su postura y lo deja quieto unos segundos, como al romperla a golpes (INT-2).
   Golpe de gracia y tope (INT-2): con muchos bonos apilados (combo alto, set, Marca de muerte) el golpe de gracia no supera
   `maxDamageMultiplier` × daño base.
6. Otro jugador con escudo golpeado por ti: sin parada (sin PvP).
7. Inmunidad (INT-2): para al mismo zombi dos veces seguidas. La segunda parada, mientras sigue inmóvil o en los 3 s siguientes, anula el golpe y da
   «¡Parada!», pero **no** lo vuelve a inmovilizar; pasados esos 3 s, una nueva parada sí lo aturde. Repite con dos jugadores turnándose: el zombi
   no queda bloqueado de forma permanente.
8. Fase A (INT-2): en tercera persona (F5), al parar el brazo del escudo barre hacia fuera y salen chispas doradas hacia el zombi con un sonido
   metálico agudo; contra un élite o campeón las chispas son rojizas con brasas. El golpe de gracia hace una estocada de remate, un tajo dorado y un
   sonido grave. Con `playerAnimations` desactivado no hay gesto; con `impactFeedback` desactivado no hay partículas (el sonido sigue).
9. Fase A: mientras el zombi está aturdido (unos 2 s) no te hace daño aunque te alcance; al acabar el aturdimiento vuelve a golpear.
   Un esqueleto aturdido a corta distancia sigue pudiendo disparar flechas ya tensadas.
10. Comprueba que el sonido de bloqueo común (V96) y el de parada no saturan al sonar juntos.
11. Parada tardía: alza el escudo un poco antes de lo ideal (unos 5–8 ticks antes del golpe). Aviso gris «¡Parada tardía!», chispas plateadas
    pequeñas, el zombi **no** queda inmóvil y el siguiente golpe hace ×1,25. Con `parryLateTicks = 0` ese bloqueo es un bloqueo normal.
12. PvP: dos jugadores en el mismo grupo con fuego amigo desactivado no pueden pararse (el golpe ni llega). El líder activa el fuego amigo: al parar
    el golpe del otro, este queda frenado 1 s, sin poder golpear cuerpo a cuerpo, y el golpe de gracia multiplica. Con `parryPvp = false`, nada.
13. `parryEnabled = false`: nada de lo anterior ocurre.

# INT-2 · Fase B — Golpe cargado (verificación manual, pendiente)

1. Con una espada, quédate quieto 1 s: destello ámbar en la mano y un tintineo que solo oyes tú. Golpea con el ataque recargado: aviso «¡Golpe cargado!»,
   gesto pesado (F5), onda de polvo, chispas y sacudida; el daño es ×1,35 (dentro del tope `maxDamageMultiplier`).
2. Muévete o recibe daño antes de golpear: la carga se pierde (sin aviso al golpear). Agachado y andando, la carga no se pierde.
3. Golpea sin esperar a que se recargue el ataque (clics rápidos): no es golpe cargado aunque estuvieras cargado; la carga sigue hasta el primer golpe pleno.
4. Repite con un hacha, una lanza, un tridente, una maza, las vendas del monje y un arma de evolución cuerpo a cuerpo: todas cargan. Un foco de evolución,
   un arco o la mano vacía no cargan.
5. Contra un élite: el golpe cargado le quita más postura (dos o tres seguidos la rompen).
6. PvP: un jugador bloquea con escudo y le das un golpe cargado con el fuego amigo del grupo activado: su escudo queda en espera 5 s y el golpe entra. Con
   el fuego amigo desactivado no pasa nada (ni se rompe el escudo).
7. `chargedStrikeEnabled = false`: nada de lo anterior ocurre.

# INT-2 · Fase C — Encadenamiento (verificación manual, pendiente)

1. Para a un zombi y remátalo con el golpe de gracia: el contador de combo sube 2 (no 1). Con el combo cerca del umbral, el golpe de gracia puede disparar
   el remate de combo.
2. Con 3 o más de combo, quédate quieto: el destello de golpe cargado llega en ~0,5 s en vez de 1 s. Si el combo caduca, vuelve a tardar 1 s.
3. Parada perfecta con cada rol: el recurso del rol principal sube (Bersérker, el doble). La parada tardía no da recurso.
4. Lancero: el golpe cargado empuja al objetivo. Monje: el golpe de gracia sigue abierto ~4,5 s (60 → 90 ticks). Mago: el golpe se carga en ~0,75 s.
5. `combatChains = false`: el golpe de gracia cuenta 1, la carga siempre tarda `chargedStrikeTicks` y la parada no da recurso. Comprueba que `/aptitudes` sigue sin errores en el registro tras 10 minutos de combate.

# OPT-3 — Presupuesto de partículas de los efectos (verificación manual, pendiente)

1. Con F3 a la vista (FPS) y cuatro o cinco jugadores (o con `/aptfx anim` y habilidades seguidas), lanza definitivas y efectos grandes a la vez.
   `/aptfx budget` muestra las partículas gastadas y descartadas en el último segundo; con 2400 el gasto no pasa de unas 2400 por segundo.
2. Un efecto solo (una definitiva) se ve completo: con el cubo lleno no se descarta nada.
3. Pon `fxParticleBudget` a 200 en `config/aptitudes-client.json` y repite: los efectos se ven más finos, pero no a medias (sin trozos que
   faltan de golpe), y el FPS no cae. Con 0 no hay límite. Con −1 el valor vuelve a 2400 al cargar.
4. Las partículas de vanilla (antorchas, lluvia, explosiones) y las que manda el servidor siguen igual con cualquier valor.

# EST-1 — Posturas de combate de los 20 roles (verificación manual, pendiente)

Con dos jugadores (o F5 en tercera persona), cada rol con su arma base y luego con la de Maestro:
1. Visual: junto a un zombi o tras golpear, el jugador adopta la postura de su plantilla y vuelve a la normal 3 s después; al correr, nadar o
   usar un objeto desaparece. El Chamán, con su orbe, adopta la de Foco arcano (desde V103). `combatStances = false` en el cliente las quita.
2. Mecánica (F3 no muestra los atributos: usa `/attribute @s minecraft:generic.movement_speed get` y similares):
   - Asesino con su daga junto a un hostil: velocidad de ataque ×1,08 y armadura −2; lejos de combate, agachado anda un 20 % más rápido.
   - Lancero o Espadachín: alcance contra criaturas +0,5 (`player.entity_interaction_range`) y velocidad −5 % en combate; fuera, caer 5 bloques
     no hace daño (+2 de caída segura).
   - Bersérker, Paladín o Ingeniero: empuje +0,2 y armadura +1, velocidad −6 %; fuera, minado +10 %.
   - Mago o Nigromante: la energía se llena un 10 % más rápido en combate y un 25 % fuera; armadura −2 en combate.
   - Mago pistolero: velocidad +5 % y armadura −2 en combate; energía +10 % fuera.
   - Herbolista o Bardo: las curaciones curan un 10 % más y el golpe cuerpo a cuerpo hace un 5 % menos en combate; fuera, suerte +1.
3. Con el arma de **otro** rol (no el principal) solo sale la postura visual, sin mecánica. Al soltar el arma o cambiar de rol principal, los
   atributos vuelven a su valor (`/attribute … modifier` no lista ningún `aptitudes:stance/*`).
4. Sal del mundo en plena postura y vuelve a entrar: no queda ningún modificador `aptitudes:stance/*` de la sesión anterior. Muere en postura
   y reaparece: igual.
5. `stanceMechanics = false`: nada de lo anterior cambia los atributos; las posturas siguen viéndose.

# DET-2 — Aviso antes del Eclipse convocado (verificación manual, pendiente)

1. Con permiso de operador, clic derecho con el Astrolabio del Ocaso en una Hoguera encendida, en el Overworld: mensaje en el chat para
   todos («… ha convocado el Eclipse. Empieza en 60 segundos»), campana, y avisos a los 30, 10 y 5–1 s. A los 60 s empieza el Eclipse.
2. Durante la cuenta atrás, otro Astrolabio o un Damnorath se rechaza con «Ya hay otro evento del mundo en curso» y no se gasta.
3. Sal del mundo a mitad de la cuenta atrás y vuelve a entrar: sigue por donde iba y el Eclipse empieza a su hora.
4. `eclipseSummonWarningSeconds = 0`: empieza al instante, como antes. Con el sacrificio del Damnorath la cuenta atrás es la misma y, al
   empezar, se anota su crónica.
5. Durante la cuenta atrás, el contrato de la Niebla de almas, encender un portal al Nether y `/aptitudes event start soul_fog` no
   inician ningún evento.

# INT-2 · Fase D — Respuesta de los mobs avisados (verificación manual, pendiente)

Invoca un Custodio de las Cuatro Llaves y un Escorificador de Hierro (`/summon aptitudes:custodio_cuatro_llaves`,
`/summon aptitudes:escorificador_hierro`), en Supervivencia y con escudo.

1. Avisos: el barrido de placas del Custodio y el golpe aplastante del Escorificador sueltan chispas **doradas** alrededor del mob durante el aviso.
   El sello en el suelo del Custodio pinta el círculo de **rojo** con alguna llama. El pulso del núcleo no lleva color extra.
2. Para el barrido o el golpe aplastante con el escudo recién alzado: «¡Parada!», el ataque se corta (el clip se interrumpe si ya hay `stagger`;
   si no, el mob sigue la animación pero no hace daño), chispas de crítico sobre el mob y se queda **quieto 2 s** sin girar ni andar. El golpe
   de gracia funciona. Ese ataque tarda su espera completa en repetirse.
3. Pulso del núcleo: el escudo lo bloquea, pero **no** hay parada (ni mensaje ni aturdimiento).
4. Sello en el suelo: con el escudo alzado, el daño **atraviesa el escudo**. Saliendo del círculo rojo antes del golpe no hace daño.
   Si te mata, el mensaje es «… aplastó a … a través de su escudo».
5. Élite o campeón del marco: la parada quita postura y no aturde (como en la fase A).
6. Con `parryEnabled = false` nada de lo anterior cambia el combate salvo los avisos de color y el sello imbloqueable.
7. Cuando ChatGPT entregue `stagger` (`docs/PROMPT_CHATGPT_TAMBALEO.md`) y se marque `*_STAGGER_READY = true`: al parar, el mob se echa atrás,
   se tambalea y vuelve a reposo en 2 s; al acabar retoma sus ataques con normalidad.

# C7 · S5 — Mensajes en el suelo (verificación manual, pendiente)

1. `/aptitudes message list` muestra las 12 frases en tu idioma. `/aptitudes message danger` deja una nota con el texto «Peligro adelante
   [+0]» **siempre de cara al lector** (gira con la cámara); suena un campanilleo.
2. Con otro jugador: clic derecho sobre la nota → «Valorado: +1» y el texto pasa a `[+1]`. Otro clic suyo: «Ya has valorado…». Tú sobre la tuya:
   «No puedes valorar tu propio mensaje».
3. Cuarta nota seguida: rechaza por el límite (3). Segunda nota en menos de 30 s: avisa de la espera. Una frase inventada: «Frase desconocida».
4. `/aptitudes message remove` junto a tu nota la retira (texto y zona de clic). Un operador puede retirar las ajenas.
5. Reinicia el servidor: las notas y sus valoraciones siguen (`aptitudes_ground_messages`). Con la nota lejos y el chunk descargado, no hay errores.
6. Fuerza la caducidad con `groundMessageLifetimeDays = 1` y `/time add 48000`… la nota desaparece en menos de 10 s (revisión cada 200 ticks).
7. Borra `world/data/aptitudes_ground_messages.dat` con el servidor parado y arranca: las notas viejas desaparecen al cargar su chunk (se retiran por no
   constar en el estado), sin errores.
8. `groundMessagesEnabled = false`: el comando avisa de que está desactivado. Con el mod en un cliente sin la traducción, el texto se ve como la clave.

# C7 · S6 — Ecos de muerte (verificación manual, pendiente; desactivados por defecto)

1. Activa `deathEchoesEnabled` en la configuración. Con dos jugadores: el primero corre unos segundos, salta y muere (p. ej. `/kill`).
2. En el sitio de la muerte aparece una **cabeza con su skin, brillante**. Si el segundo jugador está a menos de 24 bloques, la cabeza **repite el recorrido**
   de los últimos 5 s (a saltos de unos 10 pasos por segundo), se detiene 2 s y vuelve a empezar. Si se aleja, deja de moverse.
3. A los 120 s (o `deathEchoLifetimeSeconds`) desaparece. Con 7 muertes seguidas y `deathEchoMaxActive = 6`, la más antigua se retira.
4. Un jugador que murió sin haberse movido (menos de 1 s de recorrido) no deja eco. En espectador no se anota nada.
5. Reinicia el servidor con un eco vivo: al cargar el chunk, el eco guardado se retira (no queda ninguna cabeza fantasma). Sin errores en el registro.
6. Desactiva la opción con un eco vivo: todos desaparecen en un tick. Con la opción apagada (por defecto) no se crea ninguna entidad al morir.
7. Rendimiento: con 10 jugadores el coste es una copia de 4 números cada 2 ticks por jugador; con los ecos lejos de todos, cero.

# V88 — Fortaleza de las Tres Torres (verificación manual pendiente)

El diseño nuevo y los riesgos de partida están en `docs/V88_REDISENO_ESTRUCTURAS.md`. `FortressLayoutTest` comprueba el
recorrido horizontal entre barbacana, alas y vigilancias; ascenso a las tres salas de jefe; cierre de la Torre del Mariscal; volumen libre del Coloso;
tesoro bloqueado; cofres y puntos de combate; límites de 128×128 y reparto de 64 chunks; presupuesto de columnas y bloques.
Falta verificar en un mundo real el tiempo de generación, la continuidad entre chunks, los desniveles, las escaleras,
la carga del controlador lejano, el combate cerrado del Coloso y el botín tras reiniciar.

# V86 · fase 2 — Las Tres Torres Señoriales (diseño antiguo; solo mundos ya generados)

1. En un mundo nuevo con operador: `/aptitudes place three_towers`. Debe aparecer, a 24–96 bloques, un patio con **tres torres de piedra musgosa**: dos
   de 11×11 (techo en y+26) y una de 13×13 (techo en y+34) al norte, cada una con parapeto almenado y una **empuñadura de espada** de pizarra encima.
   Sin errores en el registro del servidor (`aptitudes:three_towers` registrada y sus JSON cargados).
2. Entra por la puerta sur de una torre vasalla (3×3, abierta): hay 3 plantas de combate unidas por escaleras rectas que alternan muro norte y sur,
   y una sala superior de 9×9 con 7 de alto. Comprueba que se puede subir caminando hasta arriba sin saltar y que las antorchas de almas siguen en los muros.
3. La Torre del Señor tiene la puerta sur **sellada** (piedra sellada 3×3, irrompible). Dentro: 4 plantas de combate y una sala de 11×11 con 9 de alto.
   En el centro del patio está el bloque controlador (**Piedra de la Vigilia**), irrompible.
4. (Actualizado en la fase 3) Hay criaturas y jefes: ver la sección de la fase 3 más abajo.
5. `/aptitudes locate three_towers` tras generar una (o explorar): devuelve las coordenadas. En un mundo con semilla fija, mide cuántas hay en un radio de
   2000 bloques y compáralas con las del Templo del Custodio: deberían ser unas **1,8 veces más** (región 24 frente a 32).
6. En terreno con pendiente fuerte, océano o lago: no debe generarse (`suitable`), ni dejar columnas flotando; revisa los bordes del patio y el cimiento.
7. `threeTowersEnabled = false`: `place` falla y no se genera en chunks nuevos.
8. Prueba en un mundo con y sin árboles altos cerca: el patio debe quedar despejado hasta 8 bloques de altura.

# V86 · fase 3 — jefes, puerta, recompensa y logro de las Tres Torres (verificación manual, pendiente)

Con operador, supervivencia y dificultad Normal o superior (en Pacífico no aparece nada). `/aptitudes place three_towers` y entra por el sur.

1. **Oleadas:** al pisar cada planta de combate de una torre aparecen 4 puntos de criaturas élite con **armadura completa visible** (hierro con el anillo
   mínimo, diamante en el IV, netherita en el V), una sola vez por planta. Salir y volver a entrar **no** repite la oleada. Reinicia el servidor: tampoco se repite.
2. **Guardianes:** al entrar en la sala superior de una torre vasalla aparece su **Guardián Desmontado** (aviso «Un caballero hueco se alza…»). Mientras no entres, no existe.
   Al vencer al primero: «Ha caído un guardián. Quedan 1.». Si sales a media pelea y vuelves a entrar, el Guardián sigue ahí (no se duplica).
3. **Puerta del Señor:** con un solo Guardián caído la puerta sur de la Torre del Señor **sigue sellada**. Al caer el segundo se abre (sonido y aviso).
4. **Coloso:** entra en la sala alta de la Torre del Señor: despierta el Coloso Sin Rostro (aviso y trueno). Comprueba que **cabe** (sala 11×11×9), que sus ataques
   de área no atraviesan los muros y que el combate es jugable en un espacio cerrado (hasta ahora solo se probó al aire libre).
5. **Recompensa:** al vencerlo aparecen cofres en la pared norte de la sala, **uno por jugador cercano** (hasta 5), cada uno con **una Plantilla de ascensión**
   más Corazones de campeón, Fragmentos de alma y diamantes. Todos los jugadores a menos de 64 bloques reciben el logro «Fin de la Vigilia».
6. **Una sola vez:** tras vencer al Coloso, salir y entrar no hace aparecer nada más. Reinicia el servidor: la puerta sigue abierta y no hay reaparición.
7. **Dificultad:** compara la vida de un Guardián en una estructura cerca del spawn (anillo bajo → anillo efectivo III) y otra lejos (IV/V): debe subir.
8. **Controlador:** la Piedra de la Vigilia del patio no se rompe en supervivencia. Con un jefe despierto, `/kill` del jefe cuenta como derrota (es lo esperado).
9. Revisa el registro del servidor: sin excepciones al despertar jefes ni al colocar los cofres.

# OPT-1 — limpieza de memoria del servidor (verificación manual, pendiente)

Automático: `SessionCleanupTest` (orden, fallos aislados, nombres duplicados, mapas por jugador y por criatura, listas de sesión, esperas que sobreviven
a la desconexión y poda sin cambiar respuestas). En partida:

1. **Esperas tras cambiar de mundo (un jugador):** juega en un mundo hasta activar el Amuleto del fénix o la Segunda oportunidad (Defensa 50), sal al
   menú y abre otro mundo. Debe poder volver a salvarte sin esperar (antes podía quedar bloqueado horas).
2. **Reconectar no reinicia la espera:** en un servidor, activa el Amuleto del fénix, desconéctate y vuelve antes de 10 min: sigue en espera.
3. **Marcas:** marca una criatura con el Asesino (firma) o el Cazador y mátala o aléjate hasta descargarla; no debe haber errores en el registro.
4. **Tareas diferidas:** lanza una habilidad con varias fases y sal al menú en mitad de ella; al abrir otro mundo no debe ocurrir nada de la habilidad.
5. **Índice de estructuras:** genera terreno nuevo, sal al menú en menos de 1 s y vuelve a entrar al mismo mundo: `/aptitudes locate` debe seguir encontrando
   lo generado antes de salir; en otro mundo no deben aparecer estructuras del anterior.
6. **Telemetría:** `/aptitudes telemetry` tras combatir conserva los datos de jugadores desconectados; al reiniciar el servidor sale vacía.
7. Revisa el registro: no debe aparecer «Fallo al limpiar».

# IA-1 — Ataques avisados de Custodio y Escorificador (verificación manual, pendiente)

Diseño en `docs/IA_MOBS_DISENO.md`. Pruebas automáticas: `mob/ai/MoveSelectorRulesTest`, `AttackTokenRulesTest`, `TelegraphedMoveTest`
y `TelegraphedClipResourcesTest`. En supervivencia, dificultad Normal, con `/summon aptitudes:escorificador_hierro` y
`/summon aptitudes:custodio_cuatro_llaves`.

1. **Animaciones del Custodio:** antes de IA-1 no se movía (claves sin prefijo). Ahora debe respirar en reposo y andar al perseguirte.
2. **Aviso visible:** el Escorificador se para, levanta los brazos y suelta llamas y un chasquido de horno ~0,2 s después de empezar; el golpe cae a 0,5 s.
   El Custodio abre los brazos con partículas de cera y el sonido de una bombilla de cobre; cierra a 1 s.
3. **Daño solo en la ventana:** quédate delante y aléjate 3 bloques en cuanto veas el aviso: no recibes daño. Quédate quieto: recibes un único golpe
   (8 de daño en Normal), aunque el área siga activa un tick más.
4. **Área y frente:** el golpe del Escorificador cae delante (círculo de 1,6 bloques a 1,2 bloques); ponerte detrás o a un lado durante el aviso lo esquiva.
   El cono del Custodio (70°, 3,5 bloques) alcanza a dos jugadores juntos delante de él.
5. **Cancelación:** durante los primeros 0,4 s (Escorificador) o 0,8 s (Custodio) pasa a creativo (objetivo no válido): el ataque
   se corta y vuelve a intentarlo poco después; no hay daño.
6. **No golpean a aliados:** pon dos Escorificadores y un zombi pegados al jugador: los golpes de área no dañan al otro Escorificador ni al zombi.
   Una invocación de jugador que ataque al Escorificador sí puede recibir el golpe.
7. **Turnos de grupo:** con tres Escorificadores sobre el mismo jugador, como mucho dos están en aviso o golpe a la vez; el tercero espera a unos 3 bloques.
8. **Paredes:** el golpe no atraviesa un muro de un bloque entre el mob y el jugador.
9. **Limpieza:** mata a un mob a mitad del aviso y descarga el chunk: los demás siguen atacando con normalidad (la ficha caduca o se libera).
10. Revisa el registro del servidor: sin excepciones de GeckoLib por animaciones inexistentes.

# MOB-1 — Combate propio del Custodio (verificación manual, pendiente)

Diseño en `docs/MOB1_CUSTODIO.md`. Pruebas automáticas: `mob/CustodioRulesTest`, `config/CustodioConfigValidationTest` y
`mob/ai/TelegraphedClipResourcesTest`. En supervivencia, dificultad Normal, con `/summon aptitudes:custodio_cuatro_llaves`
en terreno llano y abierto.

1. **Barrido de placas (cerca):** pégate a menos de 3 bloques delante. Abre los brazos con virutas de cobre y cierra a 1 s.
   Ponerte detrás o a un lado durante el aviso lo esquiva; dos jugadores juntos delante reciben el golpe los dos.
2. **Pulso del núcleo (media distancia):** quédate a 3–4 bloques. El pecho se enciende en ámbar y los bordes del anillo (2 y
   5 bloques) se marcan en el suelo. Acercarte a menos de 2 bloques o alejarte a más de 5 lo esquiva; dentro del anillo
   recibes daño, empuje y algo de elevación.
3. **Sello en el suelo (lejos):** quédate a 6–8 bloques a la vista. Aparece un círculo ámbar de 2 bloques bajo tus pies durante
   1 s. Salir de él lo esquiva; quedarte dentro te lanza hacia arriba.
4. **Esperas:** tras un pulso no repite otro en ~5 s, ni un sello en ~8 s; entre dos ataques cualesquiera pasa al menos 1 s.
5. **Fuera de alcance:** a más de 10 bloques o sin línea de visión, se acerca sin atacar.
6. **Animaciones:** los tres clips se ven en el Custodio, sin quedarse congelado ni saltar a la pose de reposo a mitad.
7. **Vida extra:** con `custodioHealthBonus` a 50, un Custodio nuevo tiene 120 de vida (80 + 50 %). Uno que ya existía no cambia.
   Con 0 vuelve a 80. Un guardián de templo suma además su bono por anillo.
8. **Paredes y aliados:** el sello y el pulso no atraviesan un muro de un bloque y no dañan a otros mobs cercanos.
9. Revisa el registro del servidor: sin excepciones de GeckoLib por animaciones inexistentes.

# MOB-3 — Caja y sincronía del Escorificador (verificación manual, pendiente)

Diseño en `docs/MOB3_ESCORIFICADOR.md`. Prueba automática: `mob/EscorificadorResourcesTest`. Con `/summon
aptitudes:escorificador_hierro` y F3 + B para ver las cajas de colisión.

1. **Caja:** la caja blanca llega a la coronilla (no a la chimenea) y abarca el torso. Antes acababa a la altura del pecho.
2. **Golpes:** pégale en el pecho y en la cabeza con espada y con flechas: todos cuentan. Antes atravesaban el modelo.
3. **Sincronía:** colócate delante y observa el `slam`. El puño toca el suelo en el mismo instante en que recibes el daño,
   sin el pequeño retraso de antes. Repite el aviso del Custodio (`keys_turn`): el cierre de los brazos coincide con el daño.
4. **Techos:** bajo un techo de 2 bloques no puede pasar; con 3 bloques sí. Ya no atraviesa visualmente el techo.
5. **Nether:** sigue apareciendo de forma natural (menos en cuevas bajas). En la Lluvia de brasas aparece igual que antes.
6. **Élite:** un Escorificador élite (más grande) tiene una caja proporcional y no se queda atascado al aparecer.

# Retirada de las runas (verificación manual, pendiente)

Prueba automática: `item/LegacyRuneRulesTest` y `ability/SynergyMaskTest`. Usa una **copia** de un mundo anterior que tenga runas
sueltas en el inventario y en un cofre, y un arma con Fuerza y otra runa engarzadas.

1. **Runas sueltas:** al cargar, cada runa del inventario y del cofre es un Fragmento de alma, con la misma cantidad.
2. **Arma engarzada:** a los 5 s como máximo recibes 2 fragmentos y un aviso en el chat. El tooltip vuelve al daño y la velocidad
   normales, ya no muestra ranuras, y conserva nombre, desgaste, encantamientos, núcleos y reforja. Sal y entra: no se repite.
3. **Arma en un cofre:** se limpia al sacarla a tu inventario.
4. **Mesa del gremio:** con un arma en la mano se abre la fabricación; no hay recetas de runas ni en el grimorio ni en la Mesa.
5. **Contrato de forja:** avanza al fabricar un arma, un accesorio o una herramienta en la Mesa; no avanza con el grimorio
   ni con materiales.
6. **Logros:** «Azote de lo salvaje» (jefe) cuelga de la raíz y no hay hueco en la pestaña.
7. **Sinergias:** `/aptitudes synergy` muestra cuatro (Y1, Y2, Y4 e Y5) y «Sinergista» se consigue con ellas.
8. **Registro:** sin errores por ids `aptitudes:rune_*`. El libro de recetas puede avisar una vez de recetas desconocidas.

# V103 fase 4: Técnica, Tótem, Forma y supremas (verificación manual, pendiente)

Pruebas automáticas: `ability/ElementArtsRulesTest`, `role/SupremeTest`, `role/RoleExtrasTest` y `role/MixRulesTest`. Para subir un elemento:
`/roles admin affinity <jugador> <elemento> 600` (nivel 3) o `150` (nivel 2).

1. **Técnica:** aprende el nodo en Veterano (nivel 40) y equípalo. Con el elemento a nivel 2 avisa y no gasta maná ni espera. A nivel 3, prueba las siete. Con
   un elemento cargado, la Técnica no gasta la carga.
2. **Ranuras guardadas:** en un mundo anterior, las activas equipadas del Chamán son las mismas.
3. **Tótem:** Agua cura y no ataca; Viento empuja; Rayo alcanza a dos; Tierra ralentiza y da +2 de armadura, que se va al alejarte; Sombra debilita y ciega.
4. **Forma:** lánzala con Tierra y cambia de elemento: siguen Resistencia II y la lentitud. Al acabar, o al morir, la velocidad vuelve a lo normal
   (`/attribute @s minecraft:generic.movement_speed get`). Con Rayo, un golpe salta como mucho una vez.
5. **Guarda:** sin **Afinidad elemental** aprendida (con ella ya tienes Resistencia al fuego permanente y no se nota), con Fuego activo la lava daña menos y las flechas igual; con Viento, al revés. Con Luz, prueba Veneno y Wither.
6. **Reacción:** cambia de elemento: el HUD cuenta 5 s y después la espera hasta completar 12. Un Proyectil durante la ventana hace más daño.
7. **Supremas:** con las bases a nivel 2, la definitiva sale como suprema y su nombre aparece sobre la barra; con una base a nivel 1 sale Convergencia.
8. **Pantallas:** los cuatro nodos de Veterano y el capítulo Chamán del grimorio se leen sin cortes.

## Correcciones de la fase 4 (pendiente, sin probar en partida)

1. **Huracán:** con Viento a nivel 3, lanza la Técnica rodeado de zombis a unos 5 bloques: se acercan en cada pulso, no salen
   despedidos. Repite con la Forma de Viento activa. Los que estén pegados a ti (menos de 1,5 bloques) no se desplazan en horizontal.
2. **Recurso del rol al 50 % o más:** lanza la Técnica y una suprema: la barra no baja y no sale el aviso de habilidad potenciada.
3. **Definitiva sin suprema** (una base a nivel 1): sale la Convergencia, gasta 50 del recurso y avisa como antes.
4. **Forma de Agua:** con poca salud, golpea a varios enemigos seguidos (también en llamas): se apagan y recuperas como mucho 1 por
   segundo. Sin golpear, sigues recuperando 1 cada 2 s. Fuera de la Forma, los hechizos de Agua curan como antes.

## Correcciones: Dualidad, Vacío, Reacción, Colapso, Eco y Forma (pendiente, sin probar en partida)

1. **Dualidad:** con las bases a nivel 2 y en solitario, lánzala contra unos 10 zombis con poca salud: recuperas como mucho 4 (2 corazones) por
   segundo.
2. **Vacío:** apunta a un zombi a unos 8 bloques y lanza la Técnica: la zona aparece a sus pies. Apunta a un aliado, a un esbirro tuyo o al aire:
   la zona aparece donde termina la mirada.
3. **Reacción:** cambia de elemento, desconéctate y vuelve a entrar antes de 12 s: el HUD sigue contando la espera y un nuevo cambio no abre la
   ventana.
4. **Colapso:** con el recurso del rol al 50 % o más, lánzalo: la barra no baja y no sale el aviso de habilidad potenciada.
5. **Eco con Agua:** en la Forma de Agua y con poca salud, golpea hasta que salte el Eco: apaga y hace partículas, pero no curas más de 1 por
   segundo. Fuera de la Forma, el Eco cura como antes.
6. **Cambio de rol:** lanza la Forma (prueba Fuego, Viento, Tierra y Sombra) y cambia de rol antes de que acabe: desaparecen sus efectos, la
   lentitud y la esquiva. Repite con una poción de Resistencia al fuego activa: la poción se conserva.

# V103 fase 3: Luz y Sombra (verificación manual, pendiente)

Pruebas automáticas: `role/ElementTableTest`, `role/ElementSlotsRulesTest`, `ability/FusionRulesTest` y `mixin/DetectionTargetTest`.

1. **Elegir:** antes del nivel 40, Luz y Sombra salen en J → Elementos con «Nivel 40 del rol» y el clic avisa. Al 40 eliges una; el clic en la otra
   pide confirmación y gasta un cambio. Al 50 caben las dos. Con una casilla base llena, no se ofrece cambiar Luz por Fuego.
2. **Pantalla:** las 7 tarjetas y la línea de ayuda se ven sin solaparse con escala de interfaz grande.
3. **Fusiones:** Luz + Fuego contra un zombi y contra una araña; Luz + Agua con Veneno encima y apuntando a un compañero (no le daña); Sombra + Tierra
   contra un fantasma o un vex; Sombra + Viento contra un zombi (huye) y contra un jefe (no huye). Luz + Tierra no mezcla: sale Tierra.
4. **Pasivas (nivel 2, activo):** herido, lanza con Luz y recuperas 1; golpea por detrás con Sombra (+10 %).
5. **Utilidad (nivel 3, aunque no esté activo):** Ceguera se quita al instante con Luz. Con Sombra ves en una cueva y un zombi te detecta más tarde
   (de unos 35 bloques a unos 21); si ya te persigue, no te olvida.
6. **Noche:** el Proyectil de Sombra hace un 10 % más que de día.
7. **Mundo anterior:** quien tenía Luz o Sombra a nivel 40 o más las conserva.

# V103 fase 2: afinidad del Chamán (verificación manual, pendiente)

Pruebas automáticas: `role/AffinityRulesTest` y `role/ElementProgressTest`. Para no lanzar 600 veces:
`/roles admin affinity <jugador> <elemento> <puntos>`.

1. **Ganar afinidad:** lanza Proyectil a un zombi varias veces: J → Elementos sube (la pantalla se actualiza cada 5 puntos). Sin objetivo no sube.
   Con una fusión sube la mitad en cada base.
2. **Subir de nivel:** fija 149 y golpea: sale «¡Fuego evoluciona a Llamarada!». Repite con 599.
3. **Persistencia:** muere, sal y entra, y cambia el elemento por otro y de vuelta: los puntos siguen ahí.
4. **Aspecto:** compara Proyectil y Estallido a nivel 1, 2 y 3: cambian color, partículas y sonido. Magma con Fuego y Tierra a nivel 3 se llama Volcán.
5. **Pasivas (nivel 2, elemento activo):** Fuego contra un enemigo ardiendo; Agua golpeando mojado; Viento acelera 3 s tras lanzar; Rayo salta a
   veces a otro enemigo; Tierra da 2 de armadura sobre hierba o piedra y la quita sobre tablones. Al cambiar de elemento desaparecen.
6. **Utilidad (nivel 3, aunque no esté activo):** pisa magma con Fuego (sin la resistencia de Afinidad, con otro elemento activo) y mina hierro; bucea y
   espera bajo la lluvia con Agua; corre y cae agachado con Viento; mina y espera junto a cultivos con Tierra.
7. **Lluvia:** Rayo activo a nivel 3, agáchate y usa el Orbe elemental: llueve. Repítelo el mismo día: avisa y no hace nada. Sin agacharte cambia de
   elemento, como siempre.
8. **Entorno:** compara el daño del Proyectil de Agua con lluvia y sin ella (+10 %).

# V103 fase 1: elementos y mezclas del Chamán (verificación manual, pendiente)

Pruebas automáticas: `role/ElementTableTest`, `role/ElementSlotsRulesTest`, `role/MixRulesTest`, `ability/FusionRulesTest` y
`logic/ElementWheelRulesTest`.

1. **Mundo anterior (copia):** entra con un Chamán que tuviera Magma, Hielo o Planta: pasan a Fuego, Agua o Tierra. Con Veneno, Cristal o
   Sonido queda una casilla libre. No se pierde ningún nodo del árbol. Sal y entra: no cambia nada más.
2. **Elegir y cambiar:** en J → Elementos salen los 5 base y, desde la fase 3, Luz y Sombra. Con las casillas llenas, el clic en otro pide
   confirmación, sustituye al activo y resta un cambio. Muere y reaparece: los cambios gastados se conservan.
3. **Mezcla:** Proyectil de Fuego, `G` hasta Tierra y Proyectil: sale Magma, con su nombre sobre la barra. El HUD enseña antes «Fuego» y,
   al cambiar, «Magma». Pasados 4 s no hay fusión. Un Proyectil sin objetivo no gasta la carga.
4. **Las diez fusiones:** comprueba cada pareja con Proyectil, Estallido, Ráfaga y Lanza contra varios enemigos. En la Ráfaga, el charco, los rayos y
   la curación ocurren una sola vez.
5. **Rueda:** mantén `G` mientras corres: se abre sin frenarte, señala un elemento y suelta. En el centro aparece la fusión. Un toque corto
   pasa al siguiente. Prueba también con la tecla asignada a un botón del ratón.
6. **Ventaja:** Agua contra un blaze hace un 20 % más; Viento, un 15 % menos. Un zombi es neutro.
7. **Nodos:** Reacción en cadena devuelve maná con cualquier fusión; Fusión estable no se repite antes de 15 s.
8. **Pasivas:** quien tenía Magma, Vacío o Cristal pierde su dureza, gravedad o resistencia al empuje al entrar.

# MOB-5 — Gran Osario según su fase (verificación manual, pendiente)

Diseño en `docs/MOB5_GRAN_OSARIO.md`. Prueba automática: `boss/GreatOssuaryVisualRulesTest`. Con
`/summon aptitudes:gran_osario_quebrado` (de noche o en una cueva para ver el brillo).

1. **Entrada:** al invocarlo sale de la tierra (la mano antes que el cráneo) y se queda quieto unos 3 s sin atacar.
2. **Fase I:** solo brilla el cristal del pecho; los engastes izquierdo y derecho se ven apagados y no hay brazos extra.
3. **Fase II** (bájale de 66 %, por ejemplo con `/damage`): el cristal izquierdo se enciende con un destello.
4. **Fase III** (por debajo de 33 %): se enciende el derecho, brotan los dos brazos de las masas y aparecen las fisuras verdes.
   Antes repetía la animación de la fase II.
5. **Golpes:** cada golpe sacude el torso, también en mitad de un ataque, sin cortarlo.
6. **Muerte:** se derrumba con su animación y no gira de lado.
7. **Recarga:** sal y vuelve a entrar al mundo con un jefe en fase III: sigue en fase III, con brazos y fisuras, y no repite
   la entrada.
8. **Invisibilidad:** con Invisibilidad, las fisuras desaparecen con el jefe.

# IA-2 — Tácticas del Custodio y del Escorificador (verificación manual, pendiente)

Diseño en `docs/IA2_TACTICA.md`. Prueba automática: `mob/ai/TacticsRulesTest`. En superviviente, en un llano.

1. **Rodear:** invoca 4 Escorificadores (`/summon aptitudes:escorificador_hierro`). Dos te atacan; los otros dos te dan
   vueltas a unos 4 bloques, cada uno en su sentido, y cambian de sentido de vez en cuando. Antes se quedaban quietos a un paso.
2. **Relevo:** mata a uno de los que atacan: uno de los que rodean entra a atacar.
3. **Flanqueo:** con 2 Escorificadores delante, el segundo se coloca a tu costado y no detrás del primero.
4. **Distancia del Custodio:** acércate a un Custodio con el Sello listo: retrocede mirándote hasta unos 6 bloques y lanza
   el Sello. Con el Sello en espera, se te acerca para el Barrido o el Pulso.
5. **Opción:** con `mobTactics` en `false` (pantalla de configuración), vuelven a quedarse plantados a un paso y van en línea recta.
6. **Terreno:** en un pasillo de 2 bloques de ancho no se atascan contra las paredes al intentar rodear.

# MEC-1 — Postura y puntos débiles (verificación manual, pendiente)

Diseño en `docs/MEC1_POSTURA.md`. Prueba automática: `mob/MobPostureRulesTest`. En superviviente, con espada de hierro.

1. **Custodio de frente:** golpéale en el núcleo del pecho (apunta a la mitad del torso) y comprueba que saltan chispas.
   En pocos golpes se tambalea 2 s y tu siguiente golpe es un golpe de gracia (mensaje y efecto de la parada).
2. **Custodio por detrás:** a la misma altura pero por la espalda no hay chispas y tarda más en romperse.
3. **Escorificador:** las chispas solo salen al darle en la chimenea o la parte alta de la espalda. Al romperse corta el
   golpe aplastante que estuviera preparando.
4. **Osario y Errante:** núcleo del Osario de frente y cabeza del Errante desde cualquier lado. Al romperse se quedan
   quietos 2 s y luego siguen. Un Errante que se retira con la Niebla no vuelve a moverse.
5. **Flechas:** una flecha al punto débil también da chispas.
6. **Inmunidad:** justo después del aturdimiento no se puede volver a romper durante 8 s.
7. **Élite:** un Custodio élite sigue con su postura de élite (5 s) y no se aturde dos veces.
8. **Opción:** con `mobPosture` en `false` no hay chispas ni aturdimiento.
9. **Bestiario:** tras 5 muertes de Escorificador, la primera línea de Consejos dice «Punto débil: chimenea, por la espalda»,
   en dorado, y el consejo sigue debajo. Lo mismo en Custodio, Osario y Errante; el Gran Osario no la tiene. Con
   `mobPosture` en `false` la línea desaparece. Prueba automática: `mob/WeakPointBestiaryTest`.

# E2 — Templo del Custodio solo en biomas áridos (verificación manual, pendiente)

Con operador, en mundos nuevos (la regla solo afecta a chunks sin generar).

1. En 3 semillas distintas: explora (o vuela con la vista alejada) y usa `/aptitudes locate custodian_temple`, que solo ve los templos ya generados. Todo templo hallado debe estar en desierto o badlands (o variantes de mods). Anota cuántos aparecen en un radio de 3000 bloques y compáralo con la opción desactivada (punto 4): debe ser similar o algo menor.
2. Región sin ningún bioma árido (por ejemplo, la zona de un océano o taiga extensa): no debe haber templo en esa región. Es lo esperado.
3. Un mismo desierto grande: solo un templo por región de 32×32 chunks (≈512 bloques de lado), nunca dos pegados.
4. `custodianTempleAridOnly = false` en un mundo nuevo: vuelve la regla antigua (cualquier bioma, un chunk fijo por región).
5. Mundo superplano o de bioma único: con la opción activada se usa la regla antigua (no se queda sin templos).
6. Con un mod de biomas (Terralith u otro): sus desiertos y badlands, etiquetados como `c:is_desert` o `c:is_badlands`, también reciben templo.
7. `/aptitudes place custodian_temple` sigue funcionando en cualquier bioma (es una orden de operador).
8. Terreno inadecuado (pendiente, agua): si el sitio del chunk ganador no es apto (V89 comprueba la huella entera) la región se queda sin templo (limitación conocida, no hay segundo intento).

# MEC-2 — Debilidades y resistencias a los elementos (verificación manual, pendiente)

Diseño en `docs/MEC2_AFINIDADES.md`. Prueba automática: `mob/ElementAffinityRulesTest`. Con un Elementalista (en el juego se llama «Chamán») que
domine Rayo, Fuego y Agua.

1. **Debilidad:** contra un Custodio, el proyectil de Rayo quita visiblemente más vida que el de Fuego (≈ +25 % frente a ≈ −25 %).
2. **Resistencia:** contra un Escorificador, el Fuego apenas rinde y el Agua o el Hielo rinden más.
3. **Fusión:** una fusión de una debilidad y una resistencia hace el daño de siempre.
4. **Neutro:** contra un zombi, los tres elementos hacen el daño de siempre.
5. **Bestiario:** tras 3 muertes de Custodio, su carta muestra «Débil a: Rayo, Agua» y «Resiste: Tierra, Fuego». En un jefe,
   desde la primera muerte. Comprueba que la línea «Inmune al fuego» sigue visible.
6. **Opción:** con `elementAffinities` en `false`, el daño vuelve a ser igual y las líneas desaparecen de la carta.

# GEN-2 — Tabla única de apariciones (verificación manual, pendiente)

Diseño en `docs/GEN2_APARICIONES.md`. Prueba automática: `mob/SpawnTableRulesTest`. En un mundo nuevo, en superviviente.

1. **Osario natural:** pasa unas noches en la Superficie, en llano y en bosque. De vez en cuando sale algún Osario (más raro
   que una bruja). Al matarlo da experiencia pero no suelta el Núcleo del Osario.
2. **Errante natural:** de noche, en un bosque oscuro o un pantano, aparece algún Errante. No suelta Jirón del velo.
3. **De día:** ninguno de los dos aparece con luz (a cielo abierto y de día).
4. **Nether:** el Escorificador sigue apareciendo en el Nether, siempre sobre el suelo.
5. **Eventos iguales:** la Niebla, la Lluvia de brasas y la Cripta se ven como antes (con `modSpawnScale` en 100).
6. **Escala:** con `modSpawnScale` en 0 y tras reiniciar, no hay Osarios ni Errantes naturales, ni Osarios, Errantes o
   Escorificadores en los eventos y la Cripta. El Custodio del templo, el Osario campeón de la Cripta y los Errantes del
   Gran Osario siguen apareciendo.
7. **Escala alta:** con 200 se ven claramente más en la Niebla y en la Lluvia, y los eventos no superan sus topes.
8. **Alba:** espera al amanecer cerca de un Errante natural. A cielo abierto se queda quieto y se disuelve en almas en pocos
   segundos, sin soltar nada. Bajo los árboles del bosque oscuro sigue moviéndose de día. Uno de la Niebla no se disuelve por el
   alba, solo cuando acaba la Niebla.

# FIX-02 — Piedra angular en el remate de combo (verificación manual, pendiente)

Prueba automática: `role/ComboKeystoneRulesTest`. Hace falta un jugador con el S7 aprendido; el remate es el golpe siguiente a cinco
seguidos.

1. **Un solo enemigo:** con Tempestad (p. ej., Lancero senda A), remata a un único enemigo. Salta la chispa y recibe su daño.
2. **Rol principal:** con Tempestad en el principal y Baluarte en el secundario salta la chispa, no el escudo. Al revés, el escudo.
3. **Secundario:** con Legión en el principal, sin esbirros, y Tempestad en el secundario salta la chispa.
4. **Sin efecto, sin espera:** con solo Santuario y la vida llena, remata: no aparece el aviso de sinergia. Pierde vida y remata otra
   vez antes de 20 s: ahora sí cura y avisa.
5. **Espera:** tras un remate con efecto, el siguiente antes de 20 s no dispara nada.
6. **Carnicería:** el remate cura un 10 % y da Prisa II aunque el enemigo no muera.
7. **Sobrecarga:** el indicador del HUD avanza un paso. Si la próxima habilidad ya es gratuita, no cambia ni gasta la espera.
8. **Detonación:** en un grupo, el rematado y los que estén a 3 bloques reciben daño. Las muertes no provocan otra explosión.
9. **Contagio:** remata a un enemigo envenenado o ardiendo junto a otros dos: se contagian, como mucho 5 s.
10. **Legión:** con esbirros heridos cerca, se curan, y tú también si te falta vida. Sin esbirros no salta.
11. **Fortuna:** el rematado muestra partículas verdes; matarlo en 5 s da botín extra la mitad de las veces. Un jefe no se marca.

## FIX-06: sinergia de movimiento (sin probar)

**Preparación** (mundo superplano de pruebas, con trucos; `enableSynergies` activado, valor por defecto 1,20):

```
/difficulty easy
/gamerule doDaylightCycle false
/time set night
/gamerule doMobSpawning false
```

Para cada rol: `/roles admin reset @s`, `/roles admin clearcooldown @s`, `/roles primary <rol>`, `/roles admin setlevel @s <rol> 50` y
`/roles learn <nodo>` (un rango). Equipa la activa en el árbol (J). Mide primero **sin** el nodo de la columna «Nodo que activa» y
repite **después** de aprenderlo, en la misma posición.

| Activa (rango 1) | Aprender antes | Nodo que activa la sinergia | Prueba | Sin → con |
|---|---|---|---|---|
| Parpadeo (`mage`) | `fireball`, `blink`, `mage_c1` | `mage_c2` | Mirar en horizontal, lanzar y restar las coordenadas de F3 | ≈7,4 → ≈9,0 bloques (alcance nominal 8 → 9,6; se resta un margen de 0,6) |
| Paso sombrío (`assassin`) | `vanish`, `shadow_step` | `assassin_b1` | `/summon husk ~ ~ ~18 {NoAI:1b}` mirando al sur (`/tp @s ~ ~ ~ 0 0`) | no se lanza → llega (alcance 16 → 19,2) |
| Garfio (`engineer`) | `grapple`, `engineer_c1` | `engineer_c2` | Muro a 22 bloques de los ojos | no engancha → engancha (20 → 24) |
| Abalanzarse (`shapeshifter`) | `pounce` | `shapeshifter_b1` | Husk sin IA a 15,5 bloques | no se lanza → llega (14 → 16,8) |
| Propulsores (`engineer`) | `thrusters`, `engineer_c1` | `engineer_c2` | Distancia horizontal en llano | recorre más; la altura no cambia |
| Embestida (`lancer`) | `lunge`, `lancer_a1` | `lancer_a2` | Distancia horizontal en llano | recorre más y golpea en un trayecto mayor |
| Patada voladora (`monk`) | `flying_kick` | `monk_b1` | Distancia horizontal en llano | recorre más |
| Salto de espadachín (`swordsman`) | `swordsman_n6` (desde J) | `swordsman_a1` | Objetivo en el límite del alcance | el golpe sigue llegando |

Además: el tooltip del árbol (J) debe decir «radio» (Salto demoledor, Salto del dragón y embestidas evolucionadas), «impulso»
(Propulsores, Embestida, Patada voladora) o «alcance» (el resto).

## FIX-04: curaciones por tipo (sin probar)

**Preparación** (`stanceMechanics` activado, valor por defecto):

```
/gamerule naturalRegeneration false
/roles admin reset @s
/roles primary herbalist
/roles admin setlevel @s herbalist 50
/roles learn balm        (tres veces: rango 3)
/give @s aptitudes:herbalist_weapon_master
/give @s aptitudes:estus_flask
```

La postura de Apoyo exige el arma del rol principal en la mano principal y estar en combate (un enemigo a 10 bloques o menos basta:
`/summon husk ~5 ~ ~ {NoAI:1b}`). Espera un par de segundos tras cambiar de arma o invocar. Antes de cada caso:
`/damage @s 14` y `/aptitudes telemetry reset`. Lee el resultado con `/aptitudes telemetry me`.

| Caso | Acción | Esperado |
|---|---|---|
| A. Apoyo sin postura | Bálsamo sin el arma en la mano | «curación de apoyo» ≈ 8 |
| B. Apoyo con postura | Bálsamo con el arma y el husk cerca | «curación de apoyo» ≈ 9 (8,8), con partículas y sonido |
| C. Objeto | Arma en la mano principal, Estus en la **secundaria** y beber | «objetos» ≈ 8, sin +10 % ni señal; «curación de apoyo» 0 |
| D. Regeneración | Tras B o C, esperar 5 s | La regeneración suma en «regeneración», no en «apoyo» |

El Estus debe ir en la mano secundaria: en la principal se pierde la postura y el caso C no probaría nada. El Sifón de almas solo
podría recibir el bono con un rol de Apoyo principal y Nigromante secundario; debe sumar en «robo» y sin +10 %.



1. A mata una criatura con B a menos de 64 bloques: B recibe XP compartida, avance de contrato y entrada del bestiario.
2. Lo mismo con B a más de 64 bloques o en el Nether: B no recibe nada. Con `partyShareRange = 0` vuelve a recibir XP y contratos.
3. Gran Osario: B solo cura a A (habilidad de apoyo) o solo bloquea golpes con el escudo hasta sumar el 10 % de su vida: B recibe cráneo.
4. Gran Osario: B se queda mirando dentro del alcance sin curar ni recibir golpes: no recibe nada.
5. Tres Torres: con A peleando y B mirando, aparece un solo cofre y solo A recibe el logro; los dos ven el aviso.
6. Sal del mundo a mitad del combate y vuelve: el aporte se conserva.

## ENT-1: muñeco de entrenamiento (sin probar)

Prueba automática: `logic/DummyMeterRulesTest` (lectura) y `world/GuildRecipeResourcesTest` (receta).

1. **Golpe mayor que su vida:** acumula supremas o sube el daño hasta superar su vida (1024). No muere ni suelta nada, y la lectura
   marca como mucho 1024.
2. **Eliminación:** `/kill @e[type=aptitudes:training_dummy]` lo quita, y también el vacío (en el End).
3. **Dos jugadores a la vez:** cada uno ve en su barra de acción solo su propia cuenta; tras 5 s sin golpear empieza de cero.
4. **Mobs:** con gólems de hierro naturales y monstruos comunes cerca, no lo atacan. No está garantizado para todos: el Wither o
   el Warden pueden hacerlo.
5. **Robo de vida y recursos:** con la vida incompleta y un rol que cure o cargue recurso al golpear, pégale: no cura ni carga nada,
   y no da XP ni avance de contratos. El combo sí sigue contando.
6. **Recogida:** agachado y con la mano vacía suelta el objeto; una habilidad de área lanzada agachado no lo recoge.
7. **Sin gravedad:** rompe el bloque de debajo; se queda flotando.
8. **Invocaciones y mascotas:** junto al muñeco, prueba esbirros, diablillos, torreta, lobos y una mascota domada (pégale para que
   ataque). Sin enemigos cerca, le pegan y la lectura sale a su dueño. Invoca o acerca un monstruo y pégate con él: en menos de un
   segundo dejan el muñeco y te defienden. Aléjate más de 16 bloques: lo sueltan y los que te siguen vuelven contigo.
9. **Efectos:** con Espejo no puedes copiar su forma, y el efecto de Infestación no se le aplica.
10. **Armadura:** clic derecho con la mano vacía alterna 10, 20 y 0 y lo anuncia. El mismo golpe marca menos con 10 y aún menos con
    20. Sal y vuelve a entrar: conserva el valor. Con un objeto en la mano principal no cambia.

## Resultados en partida (autor, 2026-12-26)

Un solo jugador, mundo nuevo superplano. El autor informó los resultados por tanda; no se adjuntaron registros ni capturas, y no se
anotó el commit exacto del JAR usado. «Pasa» vale solo para lo descrito en cada caso. Esta sección actualiza las marcas «sin probar»
de los apartados anteriores únicamente en esos casos.

| Caso | Bloque | Qué se comprobó | Resultado |
|---|---|---|---|
| 1–5 | Maestro del Druida (PR 53) | Sin crecer +0; árbol +1; roble oscuro 2×2 +1; tronco puesto a mano +0; salir y volver conserva y suma | Pasa |
| 1–3 | FIX-07 | La sinergia Y4 aparece, desaparece y vuelve con la Armadura Ascendida | Pasa |
| 4–6 | FIX-08 (Herbolista) | La misma amapola en bucle no suma; flores naturales y trigo maduro suman | Pasa |
| 7–9 | FIX-06 | Parpadeo con y sin esquiva de senda, y su tooltip | Pasa |
| 10–13 | FIX-02 | Carnicería en el remate, espera de 20 s y prioridad del rol principal | Pasa |
| 14 | FIX-04 | El Estus cuenta como objeto, no como curación de apoyo | Pasa |
| 15 | FIX-01 | El golpe letal cuenta para el trofeo del Gran Osario | Pasa |
| 16 | FIX-03 | Aviso de `modSpawnScale` en el texto de la opción | Pasa |
| 17–21 | BES-1 | Carta bloqueada sin muertes y revelado por rareza (excepcional, común, raro, guardián) | Pasa |

Los casos 15 y 17 necesitan dificultad distinta de pacífica: el Gran Osario es hostil y en pacífico desaparece.

**Sin probar:**

- Maestro del Druida: árbol de un dueño desconectado.
- FIX-01: umbral exacto y daño de las invocaciones.
- FIX-02: paso a la piedra del rol secundario y plantillas Sobrecarga, Detonación, Contagio, Legión y Fortuna.
- FIX-03: aviso en el registro al cargar la configuración.
- FIX-04: bono de la postura de Apoyo al curar a un aliado y Drenaje de almas.
- FIX-05: completo (necesita dos jugadores).
- FIX-06: Paso sombrío, Garfio, Propulsores, Estocada, Patada voladora, Abalanzarse y Salto de espadachín.
- FIX-08: brotes replantados y XP de rol por brotes.

## ROL-1: recursos de nodos en el HUD (sin probar)

Con `/roles primary <rol>`, `/roles admin setlevel @s <rol> 50` y el nodo aprendido desde J. Lista por rol en
`docs/V99_IDENTIDAD_MECANICA.md` §6.

1. **Contadores:** Libro mayor (gasta esmeraldas), Filo perfecto, Combinación y Eco del Monje, Racha (dos muertes
   seguidas), Concatenación (3 activas distintas en 8 s) y Contrapunto (3 canciones distintas en 10 s). Suben y se vacían
   cuando se gasta o caduca el efecto, sin esperar un segundo.
2. **Bonos armados:** Desenvainado, Flujo estacional, Cuerpo sereno y Pulso aparecen tras la espera de su nodo; Cazador
   paciente y Raíz profunda al quedarse quieto.
3. **Tiempos:** Sombra persistente, Lanza ancestral, Forma de huargo o Armería viva: los segundos bajan de uno en uno y
   desaparecen al acabar (nunca `0s`).
4. **Salvavidas:** Voluntad de acero o Letargo: rombo lleno; tras saltar, vacío hasta que recarga.
5. **Tope:** un Mago con Concatenación, Maná cristalizado, Escudo especular, Forma pura y Reserva muestra tres además
   del recurso base.
6. **Dos roles (p. ej., Monje y Bardo):** la segunda fila sale encima, sin tapar piedra angular ni sinergia, también a
   426×240 y en el editor del HUD. En minimalista o con la mecánica oculta no se ve.
7. **Preset «Centrado» con poca altura** (p. ej. 1080p a escala 4): limitación conocida, la segunda fila puede rozar la
   mira; anota si molesta.


## LOR-4: pistas parciales en las Crónicas (sin probar)

1. Con un jugador sin lore: las 4 entradas de la cripta aparecen como «Bloqueada».
2. Vence al Custodio y abre Crónicas: solo «Los Investigadores de la Permanencia» muestra el título en gris; al abrirla,
   dos párrafos y «Registro incompleto». El contador de leídas no la suma.
3. Lo mismo con cada hito: caída del Mariscal (Tres Torres) → «El Concilio de las Tres Vías»; campeón de campamento →
   «La Concordia de los Gremios»; convocar la Niebla de almas → «La Frontera Invisible». Cada hito abre solo su entrada.
4. Superar la cripta: texto completo de las 4 y cuentan como leídas.
5. Repetir a 426×240: el aviso final se ve (desplazando si hace falta).

## Expediciones: puzle de recolección (verificación manual, pendiente)

1. En el módulo de recolección, suelta fragmentos de alma y vuelve a recogerlos: el progreso no cambia.
2. Consigue fragmentos nuevos: el progreso sube uno por cada fragmento por encima del máximo que llevabas.

## ECO-1: tiradas extra de botín y grimorio (sin probar)

1. Lejos del spawn (anillo de Amenaza ≥ 1) y fuera de la Niebla, matar varios Errantes y Osarios naturales: nunca deben soltar
   Jirón del velo espectral ni Núcleo del Osario.
2. Lo mismo con la piedra angular Fortuna equipada. Los élites pueden seguir dando la esmeralda extra.
3. Durante la Niebla, las criaturas del evento siguen soltando Jirón y Núcleo como antes.
4. Grimorio: capítulos Botín, Recetas, Aldeano de gremio y Armadura Ascendida en español e inglés, también a 426×240.

## Grimorio: capítulo Élites (sin probar)

1. Abrir el capítulo Élites en español e inglés, también a 426×240: dice 8 % y el botín de campeones no nombra armadura.

# EVT-1 — Etapas de la Niebla de almas (verificación manual, pendiente)

Automático: `SoulFogStageRulesTest` (límites, Llamada ligada al Osario, avisos una sola vez, intensidad). En partida, con
`fogDurationTicks = 1200` (un minuto; la Niebla forzada avanza con el reloj del mundo, no con `/time add`) y
`/aptitudes event start soul_fog`:

1. Al empezar: aviso de inicio de siempre; el HUD dice «Niebla de almas · Bruma» y la niebla es tenue.
2. Al 15 %, 40 %, 75 % (Gran Osario) y 90 %: un aviso por etapa (Velo, Marea, Llamada, Reflujo) con su sonido, y el nombre
   cambia en el HUD. La Llamada coincide con la aparición del Gran Osario.
3. La niebla se ve más densa en la Llamada y se aclara en el Reflujo.
4. Reinicia el servidor a mitad de una etapa: no se repite su aviso.
5. Con `osarioBossFogPercent = 50`, la Llamada empieza al 50 %.
6. Las oleadas siguen al mismo ritmo en todas las etapas.

