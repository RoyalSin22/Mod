# IA-2 — Comportamiento táctico de los mobs del marco

**Estado:** programado. Sin probar en partida (guion en `docs/TESTING.md`, «IA-2»).
**Decisiones del autor (2026-12-22):**
- **Alcance:** solo el Custodio y el Escorificador. Cualquier mob que entre después al marco de IA-1 hereda las tácticas si
  declara un perfil.
- **Tácticas:** rodear, flanquear y distancia preferida. **Sin retirada con poca vida.**
- **Opción:** `mobTactics`, activada por defecto.

## 1. Problema

Con IA-1, un mob que se quedaba sin turno (ya había 2 atacantes sobre el jugador) caminaba a un punto fijo a un paso del
jugador y se quedaba plantado. Los que sí tenían turno iban en línea recta, así que el segundo atacante solía quedar
justo detrás del primero. El Custodio se pegaba al jugador aunque tuviera listo el Sello, que es su ataque a distancia.

## 2. Tácticas

Reglas puras en `mob/ai/TacticsRules` (JUnit: `mob/ai/TacticsRulesTest`). Ángulos vistos desde el objetivo, con la
convención de Minecraft (0° = +Z).

| Táctica | Cuándo | Qué hace |
|---|---|---|
| **Rodear** | El turno del jugador está lleno (`AttackTokenRules`, 2 fichas) | Da vueltas a `distancia de ataque + 1,8` bloques, en pasos de 35° cada 10 ticks. Cambia de sentido cada 4 s, y cada mob empieza con un desfase y un sentido propios (de su UUID), así que dos mobs que esperan no giran juntos. Sigue mirando al jugador. |
| **Flanquear** | Otro mob ya tiene turno sobre el mismo jugador y este está a menos de 70° de él | Se acerca por el costado más cercano del otro, a 70° de él. Si ya está separado, sigue recto. |
| **Distancia preferida** | El perfil tiene un ataque a distancia y está fuera de espera | Si está más cerca que la franja, retrocede al centro de la franja (sin dejar de mirar al jugador); dentro de ella se queda quieto; más lejos se acerca. Si no ve al jugador, se acerca como siempre. |

Orden de decisión fuera del ataque:
1. Si el turno está lleno, rodea.
2. Si no, aplica la franja de distancia.
3. Si no, flanquea.
4. Si no, se acerca (IA-1).

Durante un ataque nada de esto actúa: el ataque se queda fijo como en IA-1.

## 3. Perfiles

| Mob | Rodea | Flanquea | Franja |
|---|---|---|---|
| Custodio | Sí | Sí | 4,5–7,5 bloques con el Sello listo (`CustodioRules.TACTICS`). Queda dentro del alcance del Sello (3–10) y fuera del Barrido (≤ 3,2), así que desde la franja solo puede lanzar el Sello. |
| Escorificador | Sí | Sí | — (no tiene ataque a distancia; `MobMoves.ESCORIFICADOR_TACTICS`) |

Un mob nuevo del marco declara el suyo con `TelegraphedMob.tactics()`. El valor por defecto es `Profile.NONE`: el
comportamiento de IA-1.

## 4. Código

- `mob/ai/TacticsRules`: perfil, ángulos, rodeo, flanqueo y franja (puro).
- `mob/ai/AttackTokenRules.holders`: quién tiene turno ahora sobre un objetivo, para saber desde dónde ataca el otro.
- `mob/ai/TelegraphedAttackGoal.reposition`: aplica las tácticas cada 8 ticks (cada 10 al rodear) cuando no hay ataque en
  curso. Con `mobTactics` desactivada o con un perfil vacío hace exactamente lo de IA-1.
- `config/AptitudesConfig.mobTactics` (booleana, `true` por defecto). Texto en los cinco idiomas y fila en
  `tools/lang/config_catalog.py`.

## 5. Límites y riesgos

- Rodear usa la navegación vanilla hacia puntos alrededor del jugador. En pasillos estrechos el punto puede no ser
  alcanzable; entonces el mob se queda donde puede, como antes.
- La franja del Custodio puede hacer que retroceda hacia lava o un precipicio: la navegación vanilla evita los bloques
  peligrosos, pero no es infalible. Si se ve en partida, se puede limitar el retroceso.
- Sin cambios de daño, vida ni esperas. El daño por segundo real puede subir algo, porque el Custodio usa más el Sello.
- Coste: una consulta de turnos y, al flanquear, una búsqueda de entidad por UUID cada 8 ticks por mob en combate.
