# MEC-2 — Debilidades y resistencias a los elementos

**Estado:** programado. Sin probar en partida (guion en `docs/TESTING.md`, «MEC-2»).
**Decisiones del autor (2026-12-22):**
- **Alcance:** los cuatro mobs del mod y los cuatro jefes con carta propia.
- **Tabla:** dos debilidades (+25 %) y dos resistencias (−25 %) por criatura.
- **Opción:** `elementAffinities`, activada por defecto.
- **Visibilidad:** en la carta del bestiario, con las estadísticas (3 muertes en mobs, 1 en jefes).

## 0. Adaptación a V103 (sustituye a la tabla del apartado 1)

V103 dejó 5 elementos base, Luz, Sombra y 10 fusiones. La tabla en vigor es la de `mob/ElementAffinityRules`:

| Criatura | Débil (+25 %) | Resiste (−25 %) |
|---|---|---|
| Custodio | Rayo, Agua | Tierra, Fuego |
| Escorificador | Hielo (fusión), Agua | Fuego, Magma (fusión) |
| Osario Quebrado y Gran Osario | Luz, **Tierra** | Sombra, Hielo (fusión) |
| Errante Velado | Luz, Viento | Sombra, **Tierra** |
| Coloso Sin Rostro | Rayo, **Imán** (fusión) | Tierra, Madera (fusión) |
| Guardián Desmontado | **Tierra**, Rayo | Madera (fusión), Viento |
| Autómata Antiguo | Agua, Rayo | Fuego, Viento |

- **Sustitutos (en negrita, aprobados por el autor):** Sonido pasa a Tierra (el temblor quiebra los huesos y separa las piezas), Cristal a Imán y
  Vacío a Tierra (la roca atraviesa al espíritu).
- **Fusiones:** usan su propia afinidad; si la criatura no la tiene, la media de sus dos elementos.
- **Sin doble bonus:** contra estas criaturas no se aplica el ciclo de ventaja de V103 (+20 % / −15 %). El entorno (+10 %) sí.
- **Dónde se abre ahora el ámbito:** `ElementEffects.bolt` y `burst` sin fusión, `ElementFusions.hit` y `ElementalistKit.applyElement`.
- **Por vigilar:** Rayo es débil en cuatro de las ocho criaturas; Luz, elegible desde el nivel 40 (V103 fase 3), en tres.

## 1. Tabla original (antes de V103)

Regla pura en `mob/ElementAffinityRules` (JUnit: `mob/ElementAffinityRulesTest`). Los elementos que no salen son neutros.

| Criatura | Débil (+25 %) | Resiste (−25 %) | Por qué |
|---|---|---|---|
| Custodio | Rayo, Agua | Tierra, Fuego | Arenisca y cobre: el cobre conduce y el agua erosiona |
| Escorificador | Hielo, Agua | Fuego, Magma | Escoria y hierro de la Lluvia de brasas |
| Osario Quebrado | Luz, Sonido | Sombra, **Hielo** | Huesos unidos por almas; no tienen carne que congelar |
| Errante Velado | Luz, Viento | Sombra, Vacío | Espíritu de la Niebla: el viento lo disipa |
| Gran Osario | Luz, Sonido | Sombra, **Hielo** | Como el Osario |
| Coloso Sin Rostro | Rayo, Cristal | Tierra, Planta | Armadura animada por un eco |
| Guardián Desmontado | Sonido, Rayo | Planta, **Viento** | Piezas sueltas: la vibración las separa |
| Autómata Antiguo | Agua, Rayo | Fuego, **Viento** | Mecanismo: el agua lo oxida |

**Cambio sobre lo aprobado (en negrita):** la propuesta ponía el Veneno como resistencia del Osario, el Gran Osario, el
Guardián y el Autómata. Pero el Veneno está retirado (`ElementRules.RETIRED`): no se puede elegir, así que esa resistencia
no haría nada. Se sustituyó por Hielo o Viento, y la prueba exige que todo elemento de la tabla se pueda elegir.

## 2. Cómo se aplica

- **Ámbito del elemento:** `mob/ElementAffinity.during(elemento, …)` marca qué elemento está golpeando mientras una habilidad
  reparte su daño. `RolePassives.modifyOutgoingDamage` multiplica cada golpe hecho dentro del ámbito por la afinidad de la
  víctima, dentro del tope `maxDamageMultiplier` igual que los demás bonus. Fuera del ámbito (golpes normales, otros roles,
  flechas) no cambia nada.
- **Dónde se abre:**
  - `ElementEffects.bolt` y `burst`: el proyectil y el estallido del Elementalista («Chamán» en el juego), también desde sus firmas,
    definitivas y nodos. Usan el elemento ya evolucionado (Fuego → Magma).
  - `ElementFusions.apply`: cada fusión con sus dos elementos y la media de los dos multiplicadores. Una fusión de una
    debilidad y una resistencia queda neutra.
  - `ElementalistKit.applyElement`: el efecto por elemento de los nodos del Elementalista. El Colapso de elementos hace
    además un golpe sin elemento, que queda neutro.
- **Bestiario:** la carta añade «Débil a: …» y «Resiste: …» tras la línea de estadísticas. El bloque pasa de 3 a 4 líneas
  (`GuideCardLayout.STATS_LINES`) para que «Inmune al fuego» o «Vulnerable a Castigo» sigan cabiendo. Con la opción apagada
  no se muestran.

## 3. Límites y riesgos

- **Balance:** un Elementalista con Rayo hace un 25 % más contra el Custodio, el Coloso, el Guardián y el Autómata. Con Fuego
  hace un 25 % menos contra el Custodio, el Escorificador y el Autómata. Las demás criaturas (vanilla) no cambian.
- **Daño por estados:** el daño de un estado alterado que deja un elemento (quemadura, congelación, veneno) no pasa por el
  ámbito y no se ajusta. Solo cuenta el golpe directo.
- **Carta llena:** el Gran Osario tiene a la vez «Inmune al fuego» y «Vulnerable a Castigo»; con las dos afinidades solo cabe
  la primera de esas dos líneas.
