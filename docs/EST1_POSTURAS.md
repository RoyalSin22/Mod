# EST-1 — Posturas de combate para los 20 roles (propuesta para el autor)

**Estado (2026-12-22): propuesta, sin programar.** El plan maestro (§3, EST-1) pide no programar hasta que el autor apruebe la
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

## 3. ¿Solo visual o con modificador de juego?

El prompt del plan sugería darle a cada postura una ventaja y una contrapartida. **Recomiendo no hacerlo todavía:**

| Criterio | Solo visual (recomendado) | Con modificador |
|---|---|---|
| Coherencia con V98 y V99 | Igual que los pilotos. V99 fija «nada de mecánicas nuevas sin datos de partida ni telemetría» | Rompe esa regla sin datos |
| Riesgo de balance | Ninguno | 20 modificadores nuevos que se suman a la parada, al golpe cargado, a las cadenas (C) y a la postura de los mobs (MEC-1), sin medir |
| Coste | Cliente y generador | Además, servidor: detectar «en combate con el arma» y aplicar el modificador con `AttributeApplier.set` |
| Reversibilidad | Total | Cambia el balance de los 20 roles |

Si más adelante quieres el modificador, propongo hacerlo **por plantilla y no por rol** (seis reglas en una clase pura), con cifras de
±5 % como máximo y detrás de una opción del servidor desactivada por defecto. Solo después de medir con `/aptitudes telemetry`.

## 4. Casos especiales

- **Chamán (Elementalista):** otra sesión lo está rediseñando (V103, rama `claude/happy-meitner-7drapx`: elementos base, mezcla y
  rueda), y esa misma rama retira las runas. Propongo dejar su postura para cuando V103 llegue a `main`, por si cambia su arma o su
  forma de lanzar. Hasta entonces se queda sin postura, como hoy.
- **Mago pistolero y Bardo:** sus armas no son de cuerpo a cuerpo. La postura sale igual (las del Mago también salen), pero conviene
  comprobar en partida que no tape la animación de disparo o de tocar.

## 5. Decisiones del autor

| # | Pregunta | Recomendación |
|---|---|---|
| E1 | ¿Las posturas son solo visuales (como el piloto) o llevan modificador de juego? | Solo visuales |
| E2 | ¿Te valen las seis plantillas y el reparto de la tabla del §2? | Sí, ajustando ángulos en partida |
| E3 | ¿El arma de evolución (Maestro) también saca la postura de su rol? | Sí |
| E4 | ¿El Chamán espera a V103? | Sí |
| E5 | ¿Programo ya o prefieres probar antes en partida las cuatro posturas piloto? | Programar ya: son solo visuales y se pueden desactivar (`combatStances`) |
