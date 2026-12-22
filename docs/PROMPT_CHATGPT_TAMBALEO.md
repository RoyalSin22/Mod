# Encargo para ChatGPT: clip de tambaleo («stagger») del Escorificador y del Custodio (INT-2, fase D)

**Decisión del autor (2026-12-22):** el clip de tambaleo lo hace ChatGPT. Claude prepara el encargo, el contrato y la
validación, y después lo integra en el mod.

**Para qué sirve.** Desde la fase D de INT-2, cuando el jugador para un ataque marcado como parable (aviso dorado), el mob
corta el ataque y se queda aturdido 2 s (`parryStunTicks` = 40). El código ya lo deja quieto. Falta la animación que lo
muestra: se dispara en el controlador `action` de GeckoLib, el mismo que usan los ataques, y corta el clip del ataque.

Mientras no llegue el clip, `MobMoves.ESCORIFICADOR_STAGGER_READY` y `CustodioRules.STAGGER_READY` valen `false` y el
mob no lo intenta reproducir. Al integrarlo, Claude pone el valor a `true`, y `StrikeTagsTest` comprueba entonces que el clip
existe y dura lo que debe.

> **Alternativa con Blockbench:** si tienes el MCP de Blockbench, usa `docs/PROMPT_BLOCKBENCH_MCP_TAMBALEO.md`. Trabaja sobre
> el proyecto `.bbmodel` del Escorificador y es el camino recomendado para él.

## Contrato (lo fija el código)

| Qué | Valor |
|---|---|
| Clave del clip | Escorificador: `stagger` (sin prefijo). Custodio: `animation.custodio_cuatro_llaves.stagger` |
| Duración | **2,00 s** (40 ticks), `animation_length: 2.0` |
| Bucle | No |
| Formato | Animaciones de GeckoLib 4.7.7, `format_version` `1.8.0` |
| Canales | Solo `rotation`, `position` y `scale`, en grados y píxeles |
| Huesos | Solo los que ya existen en el geo del mod (lista abajo). No se toca el geo |
| Final | Todos los canales terminan en la pose de reposo (rotación 0, posición 0, escala 1) a los 2,0 s |
| `root` | No se desplaza más de 4 px: la caja de colisión no se mueve |
| Resto del archivo | **Escorificador: los clips `idle`, `walk` y `slam` no cambian ni un número** (están hechos a mano en Blockbench) |

**Huesos del Escorificador** (`geometry.escorificador_hierro`): `root`, `body`, `head`, `chest`, `grille`, `chimney`,
`arm_left`, `shoulder_left`, `forearm_left`, `hand_left`, `arm_right`, `shoulder_right`, `forearm_right`, `hand_right`,
`leg_left`, `shin_left`, `knee_left`, `foot_left`, `leg_right`, `shin_right`, `knee_right`, `foot_right`.

**Custodio:** su modelo se está rehaciendo con ChatGPT (`docs/PROMPT_CHATGPT_REDISENO_CUSTODIO.md`). El tambaleo ya está
incluido en ese encargo y `tools/models/check_custodio_delivery.py` lo valida. Si el rediseño ya está entregado, usa el
prompt de abajo con su archivo y sus huesos.

## Cómo usarlo

1. Abre una conversación nueva de ChatGPT y adjunta estos dos archivos del repositorio:
   - `src/main/resources/assets/aptitudes/geo/entity/escorificador_hierro.geo.json`
   - `src/main/resources/assets/aptitudes/animations/entity/escorificador_hierro.animation.json`
2. Pega el prompt de abajo.
3. Guarda el archivo que te devuelva en `tools/models/blockbench/ref/stagger/escorificador_hierro.animation.json` y valídalo:
   ```
   python3 tools/models/check_stagger_clip.py escorificador tools/models/blockbench/ref/stagger/escorificador_hierro.animation.json
   ```
   Si da errores, pégaselos a ChatGPT y pide que los corrija sin tocar el resto. Los avisos se revisan con Claude.
4. Pásale el archivo a Claude. Claude lo integra, pone `ESCORIFICADOR_STAGGER_READY = true`, compila y deja los pasos para
   probarlo en partida.

## Prompt (Escorificador)

```
Te adjunto el modelo (geo.json) y las animaciones (animation.json) de un mob de Minecraft 1.21.1 hecho con GeckoLib 4.7.7:
el «Escorificador de Hierro», un autómata de hierro y escoria de unos 2,7 bloques de alto, pesado y lento, con una chimenea
en la espalda y una rejilla en el pecho.

Usa la herramienta de Python. Carga el animation.json, AÑADE un clip nuevo y devuélveme el archivo completo. No cambies
nada de lo que ya hay: los clips "idle", "walk" y "slam" tienen que quedar idénticos, número a número, y el geo no se toca.

Clip nuevo: clave "stagger" (sin prefijo), "animation_length": 2.0, sin "loop". Es el tambaleo de cuando un jugador le
para el golpe con el escudo: queda aturdido 2 segundos.
- 0,00–0,30 s: retroceso. El cuerpo se echa hacia atrás (rotación X de body unos -18°), la cabeza se va atrás, los brazos
  se abren y caen como si el golpe le hubiera rebotado y el pie derecho da medio paso atrás (rodilla y tobillo).
  Puede mover "root" hasta 3 px hacia atrás (+Z), nunca más de 4 px.
- 0,30–1,60 s: aturdido. Tronco algo hundido, oscilación lenta de lado a lado (body Z ±6°, head Z ±10° con desfase),
  brazos colgando con un pequeño balanceo y la rejilla del pecho temblando (grille, ±2°). Que se lea desde 15 bloques.
- 1,60–2,00 s: se recompone y vuelve EXACTAMENTE a la pose de reposo: en 2.0 s todas las rotaciones a [0,0,0], todas las
  posiciones a [0,0,0] y las escalas a [1,1,1].
Reglas: solo canales rotation, position y scale; rotaciones en grados y posiciones en píxeles; solo huesos que existan en
el geo; sin expresiones Molang (solo números); fotogramas con "lerp_mode" "catmullrom" o lineales. Mantén
"format_version": "1.8.0".

Antes de darme el archivo, comprueba con Python que: (1) idle, walk y slam son idénticos a los originales; (2) stagger dura
2.0 s y no es bucle; (3) todos los huesos que mueve existen en el geo; (4) el último fotograma de cada canal es la pose de
reposo; (5) root no se desplaza más de 4 px. Enséñame el resultado de esa comprobación y dame el archivo para descargar.
```
