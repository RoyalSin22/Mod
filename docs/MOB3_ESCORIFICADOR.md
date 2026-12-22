# MOB-3 — Escala, colisión y sincronía del Escorificador de Hierro

**Estado:** integrado en `main` (PR #16). Probado en partida por el autor el 2026-12-19.
**Ficha:** `docs/PLAN_MAESTRO_PENDIENTES.md` (MOB-3, depende de IA-1).
**Rama:** `claude/mob3-escorificador`.

## 1. Diagnóstico (medido en los JSON del mod)

| Medida | Modelo (`escorificador_hierro.geo.json`) | Caja antes | Caja ahora |
|---|---|---|---|
| Alto | 2,69 bloques hasta la coronilla; 3,25 con la chimenea | 1,8 | **2,7** |
| Ancho | ±0,82 bloques el torso con las hombreras; ±1,38 con los puños | 1,0 | **1,4** |

Con la caja de 1,8 × 1,0, el pecho, el horno y la cabeza quedaban fuera de la colisión: no recibían golpes ni flechas,
y el mob parecía atravesar techos de dos bloques. La nueva caja sigue la convención del gólem de hierro vanilla (1,4 × 2,7):
la chimenea y los puños abiertos quedan fuera a propósito, para no estorbar en el combate cuerpo a cuerpo.

El tamaño visual no cambia: la escala del renderizador sigue en 1,0 y el diseño de 3,25 bloques se mantiene.

## 2. Sincronía de `slam`

- **Servidor (desde IA-1):** el daño cae en los ticks 10–11 (`MobMoves.ESCORIFICADOR_SLAM`).
- **Animación:** el brazo está en alto a 0,35 s (tick 7), baja a 0,5 s (tick 10) y la raíz llega a su punto más bajo en ese
  mismo instante.
- **Corregido:** el controlador de acciones tenía 2 ticks de transición. En GeckoLib 4 el clip disparado no empieza a contar
  hasta que termina la transición, así que el golpe visual llegaba 2 ticks (0,1 s) después del daño. Ahora la transición es
  0 (`TelegraphedMob.ACTION_TRANSITION_TICKS`). Los clips empiezan en la pose de reposo, así que no hay salto visible.
  El Custodio tenía el mismo retraso y recibe el mismo arreglo.
- Queda la latencia de red normal (el clip empieza cuando llega el paquete de GeckoLib, 1 o 2 ticks).

## 3. Efectos colaterales

- **Aparición natural en el Nether:** necesita 3 bloques de hueco en vez de 2, así que aparecerá algo menos en cuevas bajas.
- **Lluvia de brasas:** aparece en la superficie, al aire libre; no cambia.
- **Navegación:** ya no pasa por huecos de 2 bloques de alto. Coincide con lo que se ve.
- **Élites:** con +35 % de escala, la caja pasa a unos 1,9 × 3,6 bloques.
- **Combate:** el área del golpe (círculo de 1,6 bloques a 1,2 bloques delante) no cambia. Con el torso más ancho, un jugador
  pegado al frente queda a 1 bloque del centro, dentro del área.
- Los Escorificadores ya guardados en el mundo adoptan la caja nueva al cargarse. El id de registro no cambia.

## 4. Pruebas

`mob/EscorificadorResourcesTest` lee los JSON reales:
- la caja llega a la coronilla (±0,1 bloques), cubre al menos el 80 % del ancho del torso y no es más ancha que el modelo;
- en `slam`, la raíz llega abajo del todo en el tick de impacto del servidor;
- el brazo está en alto durante el aviso y ya ha bajado al impactar;
- el controlador de acciones no tiene transición.
