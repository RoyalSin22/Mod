# Prompt para ChatGPT — Lluvia de ideas de criaturas del Eclipse y de la Lluvia de brasas

Encargo del autor (2026-12-08): crear criaturas propias para los dos eventos que hoy usan sobre todo criaturas vanilla.
El autor ya tiene ideas propias: este prompt sirve para **darles forma** con ChatGPT, no para sustituirlas.
Las ideas que salgan son una **propuesta**: no entran en el juego hasta que el autor las elija y Claude escriba el diseño técnico.

## Cómo usarlo

1. Copia el **prompt 1** en una conversación nueva de ChatGPT. Al final, pega tus ideas (aunque sean una frase cada una).
2. ChatGPT responde con fichas. Elige las que te gusten y pídele el **prompt 2** (hoja de referencia visual) para cada una.
3. Trae aquí las fichas elegidas y las imágenes. Claude las comprueba contra el código y el lore, y redacta el diseño técnico.
   El modelo 3D se hace después en Blockbench, como el Osario.

## Lo que ya se descartó (no lo vuelvas a proponer)

- **Cascorio Incandescente** (Lluvia de brasas): descartado. **Wither** en la Lluvia de brasas: descartado.
- **El Engranaje del Templo**: descartado. **Marcas de campeón sólidas**: descartadas (van con partículas).
- Cualquier idea de **linajes, razas, pactos o herencias** (regla fija del proyecto).

---

## Prompt 1 — Lluvia de ideas guiada (pegar en ChatGPT)

```
Actúa como diseñador de criaturas para un mod de Minecraft de fantasía oscura (estilo Dark Souls / Elden Ring llevado a
bloques). Necesito ayuda para dar forma a criaturas nuevas para DOS eventos del mundo. Responde en español.

== CONTEXTO DEL MUNDO (no lo cambies) ==
- La Conciencia Ancestral: entidad confinada en una región del Velo desde la Gran Separación. Origen desconocido a propósito;
  no es un dios ni «el mal» por definición.
- El Velo: estructura que separa los planos (Overworld, Nether…). Hay perturbaciones que no dependen de la Conciencia.
- La Esencia: energía natural de los seres vivos; los Ecos son residuos de Esencia tras la muerte (hipótesis, no almas).
- Dirección de arte: paleta apagada (grises azulados, violetas oscuros, óxido) y UN acento brillante por criatura
  (brasa naranja, turquesa del Velo, oro viejo). Siluetas legibles a 15 bloques. Todo se construye con cubos (modelo
  de Blockbench animado con GeckoLib), sin curvas.

== EVENTO A: EL ECLIPSE ==
- Se invoca (sacrificio del Damnorath o Astrolabio del Ocaso); dura un tiempo limitado y hay 3 días de espera entre Eclipses.
- Repite de forma temporal la conexión que causó el Primer Eclipse histórico: el Velo se debilita y algo «mira» a través.
- Mecánica actual: oleadas en penumbra y totalidad (4 y 8 criaturas), élites y campeones garantizados, criaturas que
  persiguen al jugador hasta el último punto donde lo vieron (ven a 48 bloques, recuerdan 6 s). Jefe: el Heraldo del Eclipse.
- Hoy casi todas sus criaturas son de Minecraft (zombis, esqueletos…) reforzadas.

== EVENTO B: LA LLUVIA DE BRASAS ==
- Se activa al encender un portal al Nether; dura un tiempo y tiene espera de 5 días.
- Caen meteoritos; criaturas del Nether irrumpen en el Overworld. No depende de la Conciencia.
- Criatura propia que YA EXISTE: el Escorificador de Hierro (golem de escoria de 3,25 bloques con un horno en el torso y
  chimenea; golpe al suelo). Las nuevas deben acompañarlo, no repetirlo.

== CRIATURAS QUE YA EXISTEN EN EL MOD (no las repitas) ==
Osario Quebrado (no muerto de hueso, tierra y raíces, brazo que arrastra, núcleo verde), Errante Velado (no muerto de tela
carbonizada, garra), Custodio de las Cuatro Llaves (constructo de arenisca y cobre), Gran Osario Quebrado (jefe),
Coloso Sin Rostro, Guardián Desmontado, Autómata Antiguo (jefes), Escorificador de Hierro, Heraldo del Eclipse.

== PROHIBIDO ==
Linajes, razas, pactos o herencias, aunque sea de forma indirecta. Nada de Wither ni del «Cascorio Incandescente».
Ninguna criatura que rompa bloques del terreno.

== LO QUE TE PIDO ==
Primero hazme hasta 5 preguntas cortas sobre mis ideas si algo no está claro. Después, para cada evento propón
3 criaturas (mezclando MIS ideas, que van abajo, con las tuyas), con esta ficha EXACTA para cada una:

1. Nombre (español) y una línea de concepto.
2. Papel en el combate: (presión cuerpo a cuerpo / a distancia / control / apoyo de otros mobs / élite rara). Solo uno.
3. Tamaño en bloques (alto × ancho) y silueta en 2 frases (qué la hace reconocible de lejos).
4. Materiales y paleta (3–4 colores) y su único acento brillante.
5. Comportamiento (IA): cómo se acerca, cuándo ataca, cuándo se retira; cómo encaja con la persecución del Eclipse o con
   la caída de meteoritos.
6. Dos o tres ataques, CADA UNO con: aviso visible (qué se ve u oye antes), forma del área (cono, anillo, círculo, línea o
   proyectil), y la ventana para esquivarlo o pararlo con el escudo. Nada de ataques sin aviso.
7. Debilidad o contrajuego claro (por ejemplo, romper su postura, atacar su espalda, apagar su fuente de calor).
8. Animaciones que necesita (idle, walk, aviso y golpe por ataque, muerte; máximo 8).
9. Botín (1–2 materiales nuevos con un uso propuesto) y una frase de lore para el bestiario.
10. Cómo aparece: peso en el evento (de 100), máximo a la vez, y si puede ser élite.
11. Dificultad de modelado (baja/media/alta) y por qué.

Termina con una tabla comparativa de las 6 criaturas (papel, tamaño, dificultad de modelado, originalidad, riesgo de que se
parezca a un mob de otro juego) y recomiéndame cuáles hacer primero.

== MIS IDEAS ==
[Pega aquí tus ideas: una línea por criatura, para el Eclipse o para la Lluvia de brasas.]
```

---

## Prompt 2 — Hoja de referencia visual (una por criatura elegida)

Sustituye lo que va entre `<…>` con los datos de la ficha elegida.

```
Hoja de referencia de personaje para un mob de Minecraft de estilo vóxel, fantasía oscura tipo Souls.
Criatura: «<nombre>», <alto> bloques de alto y <ancho> de ancho. <silueta en 2 frases>. Materiales: <materiales>.
Paleta apagada (<colores>) con un único acento brillante: <acento>.
Composición: cuatro vistas en una fila (frente, perfil izquierdo, espalda, tres cuartos en pose de ataque), fondo gris
neutro plano, proporciones de bloques de Minecraft (cubos y planos, sin curvas ni texturas fotográficas), luz desde arriba
a la izquierda. Debajo, una tira con las poses clave de cada ataque: <ataque 1>, <ataque 2>, <ataque 3>.
Sin texto, sin marcas de agua, sin personajes de otros juegos.
```

Guarda cada imagen como `tools/models/blockbench/ref/<id_de_la_criatura>.png`. Es solo referencia: el modelo se construye
en Blockbench con los nombres de huesos y animaciones que exige el código (ver `docs/V63_JEFES.md`).

---

## Qué hará Claude con el resultado

Para cada criatura que elijas: comprobar que no choca con el lore ni con lo descartado, y escribir su diseño técnico con:
- cifras en una clase pura con pruebas JUnit;
- ataques avisados sobre el marco común `IA-1` de `docs/PLAN_MAESTRO_PENDIENTES.md`;
- aparición en `EclipseAssaultRules` o `EmberMobRules`, opciones de configuración y entrada del bestiario.

El trabajo se reparte así: el `.bbmodel` lo haces tú o Codex, y el código, Claude.
