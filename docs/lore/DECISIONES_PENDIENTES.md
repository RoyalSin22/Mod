# Decisiones: tomadas y abiertas

## Tomadas por el autor

| Id | Decisión | Dónde se aplica |
|---|---|---|
| D-01 | El Eclipse puede repetirse cada 10 días, pero solo si se sacrifica un objeto en la Hoguera. Precisión: el «Primer Eclipse» es el **histórico**; el jugador, al cumplir ciertos objetivos, lo invoca cada vez que tenga el material | 02, 06, C-01 |
| D-03 | El artefacto original (inspirado en la función del Behelit) se documenta ahora, con nombre propio, sin implementar | 07 |
| D-04 | Idiomas: español e inglés primero; el resto más adelante | Fase 2 |
| D-05 | El material del Osario Quebrado se verá después; varios objetos del mod se rediseñarán | 07 |
| D-06 | Los nombres con exclusión quedan a criterio del redactor: se aplicaron renombres (C-05) | 03, 05 |
| D-14 | Colección I: A-01 a A-06 aceptadas. A-01 con matiz: el desbloqueo de LORE-013 es «inicio del Eclipse (primera vez que el jugador lo invoca)». A-02: LORE-014 se desbloquea al finalizar el Eclipse. A-03: «Vigilantes de los Sellos». A-04, A-05 y A-06 como se propusieron | tools/lang/lore_catalog.py |
| D-17 | Colección II: A-07 a A-10 aplicadas como se propusieron | tools/lang/lore_catalog.py |
| D-20 | Cadena de progresión aprobada (ver `09_CADENA_DE_PROGRESION.md`): aldeano del gremio inicia la Niebla (global, 1 día, cada 10 días); drops distintos por criatura; objeto de acceso crafteado; templo nuevo con Autómata interno; Custodio con 4 llaves (cobre, hierro, oro, diamante) en una tirada; Behelit en la cámara de diamante, se consume y se usa uno cada 3 días; Lluvia de brasas al encender un portal | 09 |
| D-21 | Nombre «Embrión del Umbral» aceptado como provisional (D-11 sigue abierta para cambiarlo) | 07 |
| D-22 | LORE-010, 012 y 013 se dejan como están (punto 16) | `lore_catalog.py` |
| D-25 | Aclaraciones de la cadena: el objeto de acceso se usa solo en la puerta del Custodio y se consume; el Behelit se espera 3 días por mundo desde el fin del Eclipse; la Niebla puede iniciarse en cualquier momento y dura un día de Minecraft; la Lluvia de brasas tiene espera; los sellos se retirarán con migración, sin eliminarlos ahora; el aldeano dice «los muertos se han ido, pero volverán» | 09 |
| D-26 | Los 3 sellos de invocación se retirarán con migración; la Lluvia de brasas tiene espera de 5 días; el calendario rotativo desaparece por completo; la Niebla empieza al hablar con el aldeano | 09 |
| D-31 | T2: el autor delegó los nombres y la receta. Elegidos por el redactor: **Núcleo del Osario** (`nucleo_osario`), **Ancla del Velo** (`ancla_del_velo`), receta sin forma 3 Jirón + 2 Núcleo + 3 Fragmentos de alma + 1 diamante y probabilidad del 85 % para ambos drops. Los ids son permanentes una vez publicados. **El autor aprobó los nombres y delegó en el redactor las cifras del botín** (2026-11-14) | 09, BALANCE |
| D-19 | Fase 2a autorizada; camino 1 del CI (respaldo en inglés en pt/fr/de, generado por script) | tools/lang/gen_lore_lang.py |
| D-32 | T3: el autor delegó las decisiones del templo; el redactor propone el diseño de `11_DISENO_T3_TEMPLO.md` (Feature de 31×31 en dos niveles, Autómata dormido en el atrio, Puerta del Custodio con el Ancla, templos antiguos intactos). Falta autorizar T3 | 11 |
| D-33 | **Suministro de Behelit:** la regeneración de templos (`TempleRecurrenceRules`) no está conectada al juego, así que cada mundo tiene un número finito de templos. El autor quiere poder tener varios Behelit y usar uno cada 3 días. Opciones: (a) conectar la regeneración (cambio de mecánica), (b) subir la frecuencia de templos, (c) recompensa repetible por jugador. Recomendación: (a) | 11, 10 |
| D-34 | **T4:** el contenido de las cuatro cámaras lo eligió el redactor por delegación (ver `docs/BALANCE.md`). El Relicario con el Vaso de vida se **mantiene** en la cámara del Custodio con su llave de siempre; los dos cofres antiguos se sustituyen por las cámaras. Los cofres son normales (en grupo se reparte el botín). El Behelit entra en la tabla de diamante en T5 | 09, BALANCE |
| D-35 | **D-33 resuelta por el autor:** se **sube la frecuencia** del templo (opción 2), de 1 de cada 400 a 1 de cada 120 chunks. La regeneración de templos (`TempleRecurrenceRules`) sigue sin conectarse; si tras el playtest los Behelits no bastan, se reabre | 11, BALANCE |
| D-36 | **La Niebla de almas se convoca desde el tablón de contratos** (autor, 2026-11-24): oferta diaria especial «Convocar la Niebla de almas» (Normal o superior), que al aceptarla inicia el evento y se completa al sobrevivirlo. El aldeano del gremio deja de iniciarla. Sustituye a D-30 en lo del aldeano | 09, CONFIGURATION |
| D-37 | **Sellos de invocación: no vuelven** (autor, 2026-11-24). El Coloso Sin Rostro será el **jefe final** de un dungeon/templo nuevo y el Guardián Desmontado su **subjefe**; aparecen dormidos al generarse la estructura y **una sola vez por estructura** (sin reaparición). Estructura propia, distinta del Templo del Custodio. Cierra la discusión de T6 sobre los sellos | 10, PENDIENTES |
| D-38 | **«Las Tres Torres Señoriales»** (autor, 2026-11-24): el dungeon del Coloso (final) y el Guardián (subjefe) son tres torres de superficie, más raras que el Templo del Custodio y de alta dificultad. Lore: al caer el Primer Eclipse, el líder de la casa corrompió su alma y esta se infundió en su armadura; sus vasallos, igual. Recompensa: un logro y una Plantilla de ascensión. «Casa», «Señor» y «vasallos» son solo ambientación (exclusión de `AGENTS.md` §3). Diseño: `V86_DUNGEON_COLOSO.md`; encargo: `PROMPT_DUNGEON_TRES_TORRES.md` | V86 |
| D-39 | **Nombre de la orden de las Tres Torres Señoriales: «Vigilia de las Tres Almenas»** (autor, 2026-11-24), elegido entre diez opciones. Es una **orden** (institución), no una casa; su líder es el **Mariscal**, sin nombre propio. Sin referencias a Juego de Tronos ni a linajes (`AGENTS.md` §3). Reparto: Claude el código, Codex los textos (`PROMPT_CODEX_TRES_TORRES_TEXTOS.md`) | V86 |
| D-40 | **Nombre del artefacto de la Hoguera: «Damnorath» («Embrión de la ruina»)** (autor, 2026-11-24). Resuelve D-11 y sustituye a «Resonador del Umbral» (D-21) y al término interno «Behelit». Solo cambian los nombres visibles y los internos de clase; **no** cambian el id de registro `resonador_del_umbral` ni el id de lore `behelit_lore_unlocked` (guardados en mundos). El epíteto no es el diseño: el objeto sigue siendo un aro hueco con un anillo de luz abierto, sin forma de huevo ni de embrión (`PROMPT_ARTE_ARTEFACTOS_ECLIPSE.md`) | 07, V86 |
| D-41 | **Decisiones de lore cerradas por el autor (2026-12-08)**, a partir de las opciones de LOR-1 (`docs/PLAN_MAESTRO_PENDIENTES.md`). Detalle en las filas D-07 a D-30 de abajo | LOR-1 |
| D-07 | **Coloso Sin Rostro:** es la armadura del Mariscal (D-38, D-39), movida por un Eco atado al metal; no es la Conciencia actuando, que respeta la «influencia temporal» de 01 §1.6. Aplicado al texto del bestiario (`bestiary.aptitudes.faceless_colossus.lore`) | 01, bestiario |
| D-08 | **Cuatro Sellos y cuatro llaves:** la relación se **insinúa sin afirmarla**; ningún texto la confirma | 03, 09 |
| D-09 | **Eclipses posteriores:** «pulsan» la Fractura **sin ensancharla**; no hay contador acumulativo por mundo | 02, 06 |
| D-10 | **Custodio en el bestiario:** ya existía (v67 G1). Su consejo y su lore dejan de nombrar el «sello» retirado en V87 y hablan de las cámaras del templo | bestiario |
| D-11 | Cerrada por D-40 (Damnorath) | 07 |
| D-13 | **Desbloqueos de eventos:** los recibe quien está en el Overworld cuando ocurre. Corrección: la entrada del sacrificio («La llama consumió la reliquia») solo se desbloquea con el sacrificio real del Damnorath, no con el Astrolabio, el comando ni el calendario (`LoreRules.unlocksOnEclipseStart`, `EclipseManager.startBySummon`). Ampliación (autor, 2026-12-22): el comando `/aptitudes eclipse start` también anota la crónica, sin el sacrificio. Ampliación (autor, 2026-12-09): la crónica del Eclipse se anota también con el Astrolabio (`LORE_ECLIPSE_WITNESSED`, con migración al entrar) | V71, código |
| D-15 | Cerrada: las crónicas viven en la pestaña «Crónicas» del Grimorio (V71) | V71 |
| D-16 | **«Primer encuentro» / «primera participación»:** estar en el Overworld cuando empieza el evento (como funciona hoy) | V71 |
| D-23 | **Espera de la Niebla:** se cuenta desde que **empieza** (`lastFogStart`); deja de ser provisional | 09 |
| D-24 | Cerrada: el arte del Grimorio ya está integrado (v67 G5) | v67 |
| D-27 | Cerrada: las tandas T1–T7b están implementadas | 10 |
| D-29 | Decisión ya tomada (T0/T1 autorizadas; el caballero coronado de la imagen no es un mob) | 10 |
| D-30 | Sustituida: lo del aldeano por D-36 (tablón de contratos) y la espera por D-23 | 09 |
| D-42 | **La Hoguera** es el lugar de descanso de los gremios: en reposo lo practicado se asienta (autor, 2027-01-02) | 12 |
| D-43 | **Élites y campeones** son criaturas que han desarrollado su Esencia (o lo que queda de ella, como hipótesis, en los muertos) (autor, 2027-01-02) | 12 |
| D-44 | **La mancha de experiencia** es lo aprendido y no asentado, ligado al lugar de la caída; no es un alma (autor, 2027-01-02) | 12 |
| D-45 | **Los Vasos de vida** son instrumentos de la Primera Era guardados en los relicarios (autor, 2027-01-02) | 12 |
| D-46 | **El segundo rol** es una costumbre que queda de la Concordia; se domina más despacio porque la dedicación se reparte (autor, 2027-01-02) | 12 |
| D-47 | **La Amenaza:** lejos de donde hubo quien las contuviera, las criaturas han tenido más tiempo para fortalecerse (autor, 2027-01-02) | 12 |

## Abiertas (propuestas del redactor, a confirmar)

Ninguna (2027-01-02; D-35 se reabre si, tras probar en partida, los Damnorath no bastan).

## No decididas y no inventadas

Años, duraciones, causa de la Gran Separación, origen de la Conciencia, receta del objeto especial, material del
Osario, id del artefacto.
