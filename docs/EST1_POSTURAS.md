# EST-1 — Posturas de combate para los 20 roles (propuesta para el autor)

**Estado (2026-12-22): implementada, sin probar en partida** (cifras del §3 aprobadas: «Valen así»). Antes: propuesta, sin programar. Respuestas del autor: E1 posturas visuales **y** con mecánica; E2 plantillas
aprobadas; E3 el arma de Maestro también saca la postura; E4 el Chamán espera a V103. Falta aprobar las cifras del §3. El plan maestro (§3, EST-1) pide no programar hasta que el autor apruebe la
tabla. Nada de estamina ni esquiva: EST-2 sigue aplazado.

## 1. Qué hay hoy (V98, piloto)

- Cuatro posturas: Bersérker, Lancero, Monje y Mago (`logic/StanceRules`, `client/fx/StanceClient`, `player_animations/stance.json`,
  generado por `tools/models/gen_player_animations.py`, `build_stance`).
- **Son solo visuales y solo del cliente:** salen mientras el jugador lleva el arma del rol en la mano principal y está en combate
  (acaba de golpear, acaba de recibir daño o tiene un hostil a 10 bloques). Se mantienen 3 s. Nunca se muestran corriendo, nadando,
  planeando, montado, durmiendo, trepando, usando un objeto ni muerto. Capa PAL de prioridad 1100, por debajo de los gestos de
  habilidad (1500). Solo se ven en tercera persona y en los demás jugadores. Opción de cliente `combatStances`.
- Se decide por **el arma, no por el rol**, así que no hace falta sincronizar nada.
- Hueco: el **arma de evolución** (Maestro, `<rol>_weapon_master`) no saca postura; solo la base.
- **Sin probar en partida**, como las fases de INT-2.

## 2. Propuesta: seis plantillas para los 16 roles restantes

Igual que las piedras angulares (`KeystoneRules`): una plantilla de pose por familia de arma y unos pocos parámetros por rol (ángulos de
brazos, inclinación, altura del cuerpo y amplitud de la respiración). Así no hay 16 diseños sueltos y cada rol se distingue de todos modos.
Los cuatro pilotos se quedan como están.

| Plantilla | Idea de la pose | Roles (arma) | Matiz por rol |
|---|---|---|---|
| **A · Hoja ligera** | Agachado, peso adelante, hoja baja e invertida y la mano libre abierta para equilibrar | Asesino (daga), Cazador (cuchillo de caza), Cambiaformas (máscara mimética) | Asesino: el más bajo, casi en cuclillas. Cazador: torso de lado y cabeza alerta. Cambiaformas: espalda encorvada, manos como garras y la máscara junto a la cara |
| **B · Guardia de hoja** | De lado, mano en la empuñadura junto a la cadera, lista para desenvainar | Espadachín (katana) | Hoja casi envainada (iaido) y peso en la pierna de atrás |
| **C · Arma pesada** | Pies abiertos, arma apoyada en el hombro o cruzada delante del pecho | Paladín (martillo sagrado), Ingeniero (llave inglesa) | Paladín: martillo cruzado delante, cuerpo erguido y solemne. Ingeniero: llave al hombro y algo más relajado |
| **D · Foco arcano** | Objeto sostenido delante, a la altura del pecho, y la otra mano canalizando. Variante del Mago | Nigromante (tomo), Druida (báculo de roble), Brujo (talismán), Invocador de armas (sello), Chamán (orbe) | Nigromante: tomo abierto y cabeza baja. Druida: báculo vertical y postura enraizada. Brujo: talismán colgando de la mano y hombros caídos. Invocador: sello alzado sobre la cabeza. Chamán: ver §4 |
| **E · Tirador** | Arma baja apuntando al suelo delante, la otra mano en la cadera o sujetando la muñeca | Mago pistolero (revólver arcano) | Cuerpo de tres cuartos y cabeza ladeada |
| **F · Apoyo** | Postura abierta y estable, el objeto junto al pecho y la mano libre a punto | Herbolista (bolsa), Mercader táctico (sello del gremio), Bardo (laúd), Domador (silbato) | Herbolista: bolsa a la cadera y mano dentro. Mercader: sello en alto, como mostrándolo. Bardo: laúd en brazos, listo para tocar. Domador: silbato cerca de la boca y peso atrás |

En total son 4 pilotos y 16 roles nuevos con 6 plantillas, y los 20 quedan cubiertos.

**Animación.** Cada plantilla es una función del generador (`build_stance`) con los mismos huesos que hoy (`right_arm`, `left_arm`,
`torso`, `head` y `body`) y la respiración en bucle de 2 s que ya usan los pilotos. Las cifras por rol son ángulos que habrá que
ajustar viéndolas en partida. `PlayerAnimationResourcesTest` sigue cargando el archivo con el cargador real de PAL.

**Código.** `StanceRules.Stance` gana los 16 valores al final. Es un enum solo del cliente y no se guarda, así que no rompe mundos.
`StanceClient.stanceOf` pasa a decidir por rol: el arma base y el arma de evolución de ese rol (`Role.weapon()` y
`RoleWeapons.get(role, Evolution.MASTER)`), en lugar de cuatro comparaciones fijas. Una prueba pura comprueba que cada rol tiene
postura y que las 20 animaciones existen.

## 3. Mecánica de las posturas (decisión E1 del autor: visuales **y** con mecánica)

El autor quiere que cada postura tenga **ventaja, contrapartida y un efecto fuera de combate**. Propuesta, pendiente de que apruebe
las cifras:

**Cuándo se aplica (servidor).** El servidor repite las reglas del cliente cada 5 ticks: lleva en la mano principal el arma base o
la de Maestro de su **rol principal** (así no se cambia de arma para pescar ventajas de otro rol) y no está en ninguno de los estados
bloqueados.
- **En postura:** está en combate (golpeó, recibió daño o tiene un hostil a 10 bloques; se mantiene 3 s). Se aplican la ventaja y la
  contrapartida.
- **Fuera de combate:** lleva el arma pero no está en combate. Se aplica solo el efecto de fuera de combate.
- Sin el arma en la mano, nada.

Los efectos de atributo van con `AttributeApplier.set` (un id estable por plantilla, que se quita al salir). La curación se aplica en
`CombatEvents.heal` y la energía en `AbilityManager.regenPerSecond`. El daño queda dentro del tope `maxDamageMultiplier`. Todas las
cifras van en una clase pura (`logic/StanceRules`, con JUnit). Los cuatro pilotos entran en la plantilla que les corresponde, para que
los 20 roles jueguen con las mismas reglas.

| Plantilla | Roles | En postura: ventaja | En postura: contrapartida | Fuera de combate |
|---|---|---|---|---|
| A · Hoja ligera | Asesino, Cazador, Cambiaformas, **Monje** | +8 % velocidad de ataque | −2 de armadura | +20 % velocidad agachado (sigilo) |
| B · Guardia de hoja | Espadachín, **Lancero** | +0,5 bloques de alcance contra criaturas | −5 % velocidad de movimiento | +2 bloques de caída sin daño |
| C · Arma pesada | Paladín, Ingeniero, **Bersérker** | +20 % resistencia al empuje y +1 de armadura | −6 % velocidad de movimiento | +10 % velocidad de minado |
| D · Foco arcano | Nigromante, Druida, Brujo, Invocador, **Mago**, Chamán (añadido tras V103) | +10 % regeneración de energía | −2 de armadura | +25 % regeneración de energía |
| E · Tirador | Mago pistolero | +5 % velocidad de movimiento | −2 de armadura | +10 % regeneración de energía |
| F · Apoyo | Herbolista, Mercader táctico, Bardo, Domador | +10 % a las curaciones que haces | −5 % daño cuerpo a cuerpo | +1 de suerte (mejor botín de los cofres y la pesca) |

**Opción del servidor:** `stanceMechanics` (activada; desactivada, las posturas quedan solo visuales). Va con su fila en
`docs/CONFIGURATION.md`, su texto en la configuración y su validación.

**Riesgos.** La velocidad de ataque de A se suma a la de las cadenas de INT-2; el alcance de B ayuda a la parada y al golpe cargado del
Lancero; la armadura negativa de A, D y E castiga quedarse quieto. Las cifras son pequeñas a propósito: se ajustan después con
`/aptitudes telemetry`. Nada usa estamina ni esquiva (EST-2 sigue aplazado).

## 4. Casos especiales

- **Chamán (Elementalista):** otra sesión lo está rediseñando (V103, rama `claude/happy-meitner-7drapx`: elementos base, mezcla y
  rueda), y esa misma rama retira las runas. **Hecho (2026-12-22):** V103 llegó a `main` sin cambiar su arma (orbe elemental) y el Chamán ya
  tiene postura de Foco arcano (`stance_elementalist`, orbe a la altura del pecho entre las dos manos) con la mecánica de esa plantilla.
  Antes: propongo dejar su postura para cuando V103 llegue a `main`, por si cambia su arma o su
  forma de lanzar. Hasta entonces se queda sin postura, como hoy.
- **Mago pistolero y Bardo:** sus armas no son de cuerpo a cuerpo. La postura sale igual (las del Mago también salen), pero conviene
  comprobar en partida que no tape la animación de disparo o de tocar.

## 5. Decisiones del autor

| # | Pregunta | Respuesta |
|---|---|---|
| E1 | ¿Solo visuales o con mecánica? | **Visuales y con mecánica nueva:** ventaja, contrapartida y efecto fuera de combate |
| E2 | ¿Seis plantillas y reparto del §2? | **Sí** |
| E3 | ¿El arma de Maestro también saca la postura? | **Sí** |
| E4 | ¿El Chamán espera a V103? | **Sí** |
| E6 | ¿Valen las cifras y las condiciones del §3 (rol principal, pilotos incluidos, `stanceMechanics` activada)? | **Sí** («Valen así») |

## 6. Implementación

- `logic/StanceRules` (puro): 19 posturas con su plantilla, `forRole`, `phase` y la tabla de efectos (`effects`, `amount`, `multiplier`). Pruebas en `StanceRulesTest`.
- `ability/StanceMechanics` (servidor): cada 5 ticks, arma del rol principal (base o Maestro, `RoleWeapons.roleOf`) y combate (golpear o recibir daño, u hostil a 10 bloques; 3 s). Los atributos se tocan solo al cambiar de postura o de fase, con ids `aptitudes:stance/<stat>`. Al entrar o reaparecer se limpian los modificadores guardados. Energía en `AbilityManager.regenPerSecond`, curación en `CombatEvents.heal` (FIX-04: solo el tipo `SUPPORT` de `logic/HealRules`: apoyo por una acción, no el periódico, el robo de vida, los frascos ni la regeneración) y daño cuerpo a cuerpo en `RolePassives` (dentro del tope).
- Cliente: `StanceClient` decide la postura visual por el rol del arma (base o Maestro); 15 animaciones nuevas en `stance.json` (generador `build_stance`).
- Opción `stanceMechanics` (activada); `StanceConfigValidationTest`.
