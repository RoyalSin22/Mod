# MEC-1 — Postura y puntos débiles de los mobs del mod

**Estado:** programado. Sin probar en partida (guion en `docs/TESTING.md`, «MEC-1»).
**Decisiones del autor (2026-12-22):**
- **Alcance:** los cuatro mobs del mod (Osario Quebrado, Errante Velado, Custodio y Escorificador). Los mobs vanilla no
  cambian.
- **Puntos débiles:** uno por mob.
- **Opción:** `mobPosture`, **activada** por defecto. La ficha proponía desactivada; el autor eligió activada.

## 1. Problema

La postura (`boss/PostureRules`) solo la tenían los jefes y los élites y campeones (`elite/ElitePosture`). Los mobs del
mod se mataban a golpes sin más: ni había forma de abrirlos ni importaba dónde se les pegara.

## 2. Reglas

Lógica pura en `mob/MobPostureRules` (JUnit: `mob/MobPostureRulesTest`).

- **Qué quita postura:** cada golpe de un jugador (cuerpo a cuerpo o proyectil) quita postura igual al daño hecho, por el
  multiplicador de etiquetas de siempre (`AttackTags.playerHit`: golpe cargado, cuerpo a cuerpo…).
- **Al vaciarse:**
  - 2 s de aturdimiento, más corto que los 5 s de jefes y élites;
  - golpe de gracia para quien la rompió, el mismo que tras una parada perfecta (`Parry.openPostureBreak`);
  - 8 s de inmunidad para que no se encadene.
- **Recuperación:** 3 puntos por segundo, salvo mientras está aturdido.
- **Punto débil:** quita el doble de postura y hace un 25 % más de daño. El daño extra entra en
  `RolePassives.modifyOutgoingDamage`, dentro del tope `maxDamageMultiplier`. Al acertar saltan chispas
  (`ENCHANTED_HIT`) con el sonido de crítico.

| Mob | Vida | Postura | Punto débil | Zona en la caja |
|---|---:|---:|---|---|
| Custodio | 80 | 48 | Núcleo del pecho, **de frente** (≤ 60°) | 0,38–0,62 de la altura |
| Escorificador | 40 | 30 | Chimenea y parte alta de la espalda, **por detrás** (≥ 120°) | 0,55–1 |
| Osario Quebrado | 24 | 16 | Núcleo del tórax, **de frente** (≤ 70°) | 0,58–0,80 |
| Errante Velado | 26 | 16 | Cabeza, **desde cualquier lado** | 0,74–1 |

Las alturas salen de los modelos, y la prueba comprueba contra cada `.geo.json` que la zona cae sobre su hueso.

**Escorificador:** la rejilla del horno está en el pecho, de frente; a la espalda lleva la chimenea. El punto débil va
atrás, en la chimenea, para que obligue a rodearlo y no se parezca al del Custodio, que está de frente.

**Punto golpeado:**
- Cuerpo a cuerpo: donde la mirada del jugador corta la caja de colisión. Si no la corta, como en el barrido de espada a
  los lados, no cuenta como débil.
- Proyectil: su posición al impactar, llevada a la caja.

## 3. Integración

- `mob/MobPosture` (servidor): `AFTER_DAMAGE` de Fabric, estado en memoria y limpieza con `SessionCleanup`.
- **Al romperse:**
  - el Custodio y el Escorificador usan el tambaleo de su marco (`TelegraphedAttackGoal.stagger`, INT-2 fase D), que
    corta el ataque en curso;
  - el Osario y el Errante pausan la IA, como los élites. Se reanuda solo si la pausó `MobPosture` y el Errante no se está
    retirando con la Niebla (que también pausa su IA).
- **Élites y campeones** de estos mobs siguen con `ElitePosture`, así que la postura no se cuenta dos veces. El daño extra
  del punto débil sí les vale.
- `boss/PostureRules.drain` gana una sobrecarga con aturdimiento e inmunidad propios. La de jefes y élites no cambia.
- `Parry.openPostureBreak` anota el aturdimiento en el libro de la parada: mientras dura, los golpes cuerpo a cuerpo del
  mob no llegan y una parada no lo vuelve a aturdir. Si la parada está desactivada (`parryEnabled`), no hay golpe de
  gracia.

## 4. Límites y riesgos

- **Balance:** con un arma normal, el Custodio cae en postura tras unos 48 de daño, o 24 en su núcleo. Pegarle al punto
  débil hace +25 % de daño. Todo es más fácil de lo que era.
- **Estado en memoria:** la postura no se guarda al recargar el mundo, igual que la de los élites.
- **Visibilidad:** no hay barra de postura para estos mobs. Solo se ven las chispas al acertar el punto débil y las
  partículas y el golpe metálico al romperse. La carta del bestiario dice dónde está el punto débil (zona y lado, sin
  cifras) en la primera línea de Consejos, que se revela a las 5 muertes (`MobPostureRules.byEntityId` y `weakPointKey`).
