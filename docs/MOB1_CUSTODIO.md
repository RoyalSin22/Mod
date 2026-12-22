# MOB-1 — Combate propio del Custodio de las Cuatro Llaves

**Estado:** programado sobre el marco de IA-1 (`docs/IA_MOBS_DISENO.md`), integrado en `main` (PR #14). Probado en partida por el autor el 2026-12-19.
**Ficha:** `docs/PLAN_MAESTRO_PENDIENTES.md`, sección «MOB — Mobs que faltan o necesitan rediseño».
**Rama:** `claude/mob1-custodio`.

## 1. Qué cambia

El Custodio deja de tener un único golpe provisional y pasa a tener tres ataques avisados propios, elegidos por distancia
y espera con `MoveSelectorRules`. Cifras en `mob/CustodioRules` (puro, `CustodioRulesTest`).

| Ataque | Forma | Cuándo lo elige | Tiempos (ticks) | Daño ×, empuje, elevación | Espera |
|---|---|---|---|---|---|
| **Barrido de placas** (`plate_sweep`) | Cono frontal de 70°, 3,5 bloques | 0–3,2 bloques, ideal 2, objetivo a ≤30° del frente | aviso 8 · golpe 20–21 · cancelable antes de 16 · fin 30 | 1,0 · 0,5 · 0 | 30 |
| **Pulso del núcleo** (`core_pulse`) | Anillo de 2 a 5 bloques alrededor | 2–5 bloques, ideal 3,5, en cualquier dirección | aviso 6 · golpe 22–23 · cancelable antes de 18 · fin 30 | 0,8 · 0,9 · 0,25 | 100 |
| **Sello en el suelo** (`ground_seal`) | Círculo de 2 bloques bajo el objetivo, fijado al empezar | 3–10 bloques, ideal 6, ≤60° del frente | aviso 4 · golpe 24–25 (**1 s de aviso**) · cancelable antes de 20 · fin 35 | 1,2 · 0,3 · 0,4 | 160 |

Lectura para el jugador:

- **Pegado al Custodio** solo hay barrido. El pulso no alcanza dentro de su anillo interior: es la zona segura.
- **A media distancia** el pulso castiga quedarse quieto. Cuesta dos turnos de grupo, así que no coincide con otro atacante.
- **Lejos** cae el sello. La marca ámbar se ve en el suelo durante todo el segundo de aviso; salir de ella lo esquiva.

## 2. Cambios en el marco de IA-1

- `TelegraphedMove.Shape.MARK` (añadido al final del enum) y `Area.mark(radio, minY, maxY)`: un círculo cuyo origen es el
  punto bajo el objetivo al empezar el ataque, no el mob.
- `TelegraphedAttackGoal` guarda ese punto (`anchor`). El área, la búsqueda de víctimas, la línea de visión y el empuje se
  miden desde él.
- `TelegraphedMob.telegraphHold(...)`: un aviso que se repite cada tick entre `warning` e `impact`. Así la marca y los bordes
  del anillo se ven durante toda la carga, no solo un instante.

## 3. Contrato de animaciones (GeckoLib)

Las claves llevan el prefijo que escribe `tools/models/gen_mob_models.py`. Los clips nuevos se generan allí y no se
editan a mano en el JSON.

| Clip | Duración | Pose de aviso | Contacto |
|---|---|---|---|
| `animation.custodio_cuatro_llaves.keys_turn` | 1,5 s (30 t) | Placas abiertas a 0,7 s | Cierre a 1,0 s (t 20) |
| `animation.custodio_cuatro_llaves.core_pulse` | 1,5 s (30 t) | Se encoge desde 0,3 s | Estalla a 1,1 s (t 22) |
| `animation.custodio_cuatro_llaves.ground_seal` | 1,75 s (35 t) | Brazos arriba a 0,9 s | Golpe al suelo a 1,2 s (t 24) |

`TelegraphedClipResourcesTest` comprueba que existen, que no son bucles y que su duración coincide con la del ataque.

## 4. Avisos

Solo partículas y sonidos de vanilla, sin efectos nuevos de cliente:

- **Barrido:** virutas de cobre (`WAX_ON`) delante y el chasquido de una bombilla de cobre.
- **Pulso:** polvo ámbar en el pecho, chispas mientras carga y los bordes del anillo marcados en el suelo. Al estallar, una
  onda de nubes y el golpe de un gólem de hierro.
- **Sello:** círculo ámbar y runas de encantamiento en el suelo durante el segundo de aviso. Al caer, críticos en el borde,
  nubes y el golpe de un yunque.

## 5. Vida extra (`custodioHealthBonus`)

- Porcentaje de la vida base (80), de 0 a 200. **Por defecto 0, sin cambio de balance.**
- Se aplica al aparecer el Custodio (`initialize`), con `AttributeApplier.set` y el id estable `aptitudes:custodio_health_bonus`.
- El guardián del templo suma después su propio bono por anillo (`Temples.spawnGuardian`).
- Cambiarla no afecta a los Custodios que ya existen.

## 6. Rediseño visual (pendiente, ChatGPT)

El modelo, las animaciones y la textura actuales son provisionales (9 cubos y 4 colores, generados con `gen_mob_models.py`).
El autor decidió que el rediseño visual lo haga ChatGPT. El encargo y el contrato técnico están en
`docs/PROMPT_CHATGPT_REDISENO_CUSTODIO.md`; la entrega va a `tools/models/blockbench/ref/custodio_v2/`. El validador
`tools/models/check_custodio_delivery.py` comprueba nombres de clip, duraciones, huesos, tamaño y textura antes de integrarla.
Los tiempos de §3 son fijos: el combate depende de ellos.

## 7. Balance

El daño base no cambia (8 por golpe). Respecto a IA-1, el Custodio ya no se queda sin respuesta lejos: el sello le da un
ataque a distancia. Combinando los tres ataques, su presión sube algo, pero cada golpe se puede esquivar. Medirlo en
partida antes de tocar cifras.
