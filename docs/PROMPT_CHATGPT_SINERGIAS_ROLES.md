# Encargo para ChatGPT: sinergias entre roles y pruebas de maestría (Aptitudes)

Eres diseñador de mecánicas del mod de Minecraft **Aptitudes** (Fabric, Minecraft 1.21.1). Tu trabajo es **proponer**:
no se implementa nada sin la aprobación del autor, y después lo programa Claude. Responde en **español**.

## 1. Los 20 roles (datos del repositorio, no los cambies)

Usa **siempre el nombre que ve el jugador** (columna 1). El id interno solo sirve para que Claude lo localice.

| Nombre en el juego | Id interno | Categoría | Identidad actual (texto del juego, resumido) | Prueba de evolución actual |
|---|---|---|---|---|
| Bersérker | `BERSERKER` | Marcial | Hacha; más letal cuanto más herido está | 150 bajas con su arma |
| Lancero | `LANCER` | Marcial | Alcance y cargas con lanza o tridente | 150 bajas con su arma |
| Duelista | `SWORDSMAN` | Marcial | Espada: filo, paradas y contraataques | 150 bajas con su arma |
| Monje | `MONK` | Marcial | Artes marciales sin armas, puños de hierro, meditación | 150 bajas con su arma |
| Arcanista | `MAGE` | Arcana | Runas, espacio y tiempo, escudos y proyectiles arcanos; fuego, rayo y escarcha | 300 usos de habilidades |
| Nigromante | `NECROMANCER` | Arcana | Esbirros que crecen con su nivel, drenaje; al evolucionar, artes de sangre (paga con vida) | 250 almas |
| Chamán | `ELEMENTALIST` | Arcana | Elementos activos que cambian sus habilidades (tecla G) | 300 usos de habilidades |
| Mago pistolero | `GUNSLINGER` | Arcana | Revólver arcano, disparos encadenados, balas explosivas | 150 bajas con su arma |
| Asesino | `ASSASSIN` | Sombra | Sigilo, invisibilidad y golpes por la espalda con daga | 150 bajas con su arma |
| Cambiaformas | `SHAPESHIFTER` | Sombra | Se transforma en criaturas derrotadas y usa sus poderes | 250 usos de habilidades |
| Cazador | `HUNTER` | Sombra | Marca presas, trampas, lluvias de flechas, halcón | 150 bajas con su arma |
| Brujo abisal | `WARLOCK` | Sombra | Maldiciones, rayos del abismo y diablillos, alimentados con su propia vida | 300 usos de habilidades |
| Boticario | `HERBALIST` | Guardianes | Curación, regeneración y venenos; cosecha y hierbas | 500 acciones de rol |
| Paladín | `PALADIN` | Guardianes | Castiga no muertos, protege aliados, martillo y escudo | 150 bajas de no muertos |
| Druida | `DRUID` | Guardianes | Crecimiento, raíces y forma de oso | 300 acciones de rol |
| Bardo | `BARD` | Guardianes | Canciones de apoyo en área y notas que aturden | 300 acciones de rol |
| Ingeniero | `ENGINEER` | Oficios | Torretas, blindaje, baterías, propulsores, pistola de plasma | 200 usos de habilidades |
| Mercader táctico | `MERCHANT` | Oficios | Comercio: descuentos, ganancias extra y sobornos | 200 acciones de rol |
| Invocador de armas | `WEAPON_SUMMONER` | Oficios | Espadas espectrales que orbitan y se disparan | 300 usos de habilidades |
| Domador | `TAMER` | Oficios | Potencia a sus mascotas domesticadas y lucha con ellas | 300 acciones de rol |

## 2. Lo que YA existe (no lo dupliques; amplíalo)

- **Rol principal y secundario**: el secundario gana XP con un multiplicador propio. Si los dos son de la **misma categoría**,
  hay un bono de XP por especialización. Hay 190 parejas posibles.
- **Sinergias existentes** (cinco familias): senda ↔ activas (radio, daño y coste), resonancia de grupo, elementos ↔ runas
  (llama, escarcha, trueno), armadura ↔ senda y combos ↔ piedras angulares. También hay **10 fusiones elementales**.
- **Sendas** S1–S7 por rol, con bifurcación en S5 y una **piedra angular** en S7. Evoluciones **Maestro** y **Definitivo**.
- **Maestría**: la XP que sobra al máximo da bonos pequeños (tope inicial +10 %).
- **Combos** con contador y remates. **Parada y contraataque** con escudo: guardia perfecta → aturdimiento y golpe ×1,5.
- **Presupuesto de invocaciones** compartido entre todos los roles: esbirro o esqueleto 2, diablillo 1, lobo 3, gólem 4.
- **Telemetría de combate**: ya mide daño, curación efectiva, sobrecuración y daño de mascotas atribuido al dueño.

## 3. Restricciones (no negociables)

1. **Prohibido**: linajes, razas, **pactos**, herencias o progresión por ascendencia, ni siquiera de forma indirecta o con
   otro nombre. Pagar habilidades con vida ya existe (Brujo abisal, Nigromante evolucionado) y se puede usar, pero **sin
   tema de pacto** en nombres ni textos.
2. **Sin estamina ni esquiva o rodar**: el autor lo aplazó. Ninguna propuesta puede depender de esquivar.
3. **Sin roles nuevos** y sin renombrar los existentes.
4. Toda sinergia debe ser **viable jugando solo** (es entre el rol principal y el secundario del mismo jugador). Las ideas
   cooperativas entre jugadores van en una tabla aparte.
5. Cifras moderadas: bonos del orden de +5 % a +15 %, con espera o condición. Indica siempre la contrapartida.
6. Fantasía oscura adaptada a Minecraft. Nada que destruya construcciones de los jugadores.
7. Diferencia siempre «idea», «propuesta para aprobar» y «depende de un sistema que no existe».

## 4. Entregables

**Tabla A: 10 sinergias de pareja (principal + secundario)**, con al menos una por categoría y al menos 3 parejas de
categorías distintas. Columnas: pareja · nombre de la sinergia · disparador · efecto · cifra propuesta · contrapartida o
espera · **sistema existente que amplía** (de la sección 2) · cómo se lucha contra ella (si afecta a jugadores).
Después, marca las **6 que harías primero** y explica por qué.

**Tabla B: pruebas de maestría por rol (los 20)**. Hoy la mayoría son «150 bajas con el arma» o «N usos». Propón una prueba
que demuestre que el jugador domina la mecánica del rol. Columnas: rol · prueba actual · prueba propuesta · objetivo
numérico · alternativa en solitario si la propuesta necesita grupo · qué hace falta medir (si la telemetría actual no lo
mide, dilo).

**Tabla C (opcional): 5 combinaciones cooperativas entre jugadores**, con los nombres reales de los roles.

**Lista final**: dudas para el autor y cualquier propuesta que hayas descartado por chocar con la sección 3.

No inventes mecánicas como si existieran: si algo no está en las secciones 1 y 2, preséntalo como nuevo.
