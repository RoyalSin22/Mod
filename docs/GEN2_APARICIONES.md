# GEN-2 — Tabla única de apariciones de los mobs del mod

**Estado:** programado. Sin probar en partida (guion en `docs/TESTING.md`, «GEN-2»).
**Decisión del autor (2026-12-22):** una mezcla de unificar y añadir apariciones, «lo mejor para el mod», pensando en un
survival entre amigos o un modpack con hasta 8 jugadores por gremio. Las cifras y la opción las decidió Claude con ese
criterio.

## 1. Problema

Las cifras de aparición estaban repartidas en cinco sitios (`NewMobs`, `FogMobRules`/`OsarioRules`, `EmberMobRules`,
`CryptRules` y los propios encuentros). Además:
- el Osario, el Errante y el Custodio no aparecían nunca de forma natural;
- ningún mob del mod tenía regla de aparición registrada, así que el Escorificador natural del Nether podía salir en sitios
  raros (en el aire o sobre lava).

## 2. Tabla

Fuente única: `mob/SpawnTableRules` (puro, JUnit: `mob/SpawnTableRulesTest`). Todas las fuentes leen de ahí.

| Fuente | Criatura | Cifra | Dónde se aplica |
|---|---|---|---|
| Natural, Nether (todos los biomas) | Escorificador | peso 6, grupos de 1–2 | `mob/ModSpawns` |
| **Natural, Superficie (todos los biomas con monstruos)** | **Osario Quebrado** | **peso 3, grupos de 1–2** | `mob/ModSpawns` |
| **Natural, bosque oscuro, pantano y manglar** | **Errante Velado** | **peso 4, de uno en uno** | `mob/ModSpawns` |
| Niebla de almas | Osario / Errante | 10 % / 10 % (el resto, no muertos vanilla) | `FogMobRules` |
| Lluvia de brasas | Escorificador | peso 10 frente a 90 de mobs del Nether vanilla | `EmberMobRules` |
| Cripta de la Niebla | Errante / Osario | 30 % / 25 % (el resto, vanilla) | `CryptRules` |
| Guardián del templo | Custodio | uno por templo | `temple/Temples` (fuera de la escala) |
| Clímax de la Cripta | Osario campeón | uno | `temple/CryptWaves` (fuera de la escala) |
| Invocaciones del Gran Osario | Errante | máximo 4 vivos | `boss/GreatOssuaryEntity` (fuera de la escala) |

En negrita, lo nuevo. Como referencia, en un bioma de la Superficie el zombi tiene peso 95, el esqueleto 100 y la bruja 5:
el Osario y el Errante naturales son más raros que una bruja.

**Por qué así:**
- El Osario («restos que vuelven a levantarse») y el Errante («residuo errante de la Edad del Velo») encajan en la Superficie
  fuera de la Niebla, y el bestiario sigue diciendo «Superficie».
- El Errante solo sale donde el bosque es más cerrado.
- El Custodio sigue siendo solo el guardián del templo.
- No se pueden granjear los materiales de la Niebla: el Osario solo suelta su botín si nació en el evento (etiqueta del
  evento) y el Errante solo si pertenece a la sesión de Niebla activa. Uno aparecido de forma natural da solo experiencia.
- Así los contratos de «criaturas nuevas» y el bestiario se pueden avanzar sin esperar a la Niebla, sin vaciar el evento.

**Reglas de aparición** (`FabricEntityType.Builder.createMob(...).spawnRestriction`, sin cambiar ningún id de registro):
- Osario y Errante: en el suelo y en la oscuridad (`HostileEntity::canSpawnInDark`), como los monstruos vanilla.
- Escorificador: en el suelo e ignorando la luz (`canSpawnIgnoreLightLevel`), como los mobs del Nether.

## 3. Opción `modSpawnScale`

Entero de 0 a 200, por defecto 100 (las cifras de la tabla). Escala la parte de los mobs del mod en las apariciones
naturales, la Niebla, la Lluvia y la Cripta. 0 los quita de esas fuentes y 200 los duplica.
- **De 0 a 4 (FIX-03):** el 10 % del Osario y del Errante en la Niebla redondea a 0 y no se consiguen los materiales del Ancla
  del Velo. Lo avisan el tooltip de la opción y el registro al cargar la configuración.
- **Niebla y Cripta:** si los dos porcentajes escalados pasan de 100, se reparten en proporción, así que el resto vanilla
  nunca es negativo.
- **Lluvia de brasas:** se escala solo el peso del Escorificador; la tirada usa el nuevo total.
- **Apariciones naturales:** se registran al arrancar, así que cambiar la escala pide reiniciar el servidor.
- **Fuera de la escala:** los guardianes y las invocaciones de jefes. Son parte de su encuentro y su dificultad ya escala con
  el grupo.
- **Grupos de hasta 8:** los topes de los eventos ya crecen con el tamaño del grupo (Niebla: tope base × jugadores; Lluvia: 4
  por jugador). La escala sirve para afinar el reparto sin tocar esos topes. Por ejemplo: 150 en un modpack con muchas
  criaturas que diluyen a las del mod, y 50 si el grupo encuentra los eventos demasiado cargados.

Con la escala al 100 %, cada fuente elige exactamente lo mismo que antes, tirada a tirada; la prueba lo comprueba para
todas las tiradas de −5 a 104.

## 4. Límites y riesgos

- **Balance:** más Osarios y Errantes en la Superficie, de noche. Son raros, pero en un mundo nuevo se verán antes de la
  primera Niebla. Si molesta, `modSpawnScale` lo baja, y a 0 quedan como antes salvo el Escorificador natural.
- **Errante al alba (hecho tras GEN-2):** un Errante natural se disuelve cuando es de día y está bajo el cielo abierto, como
  dice su lore. Usa la misma retirada que al cerrarse la Niebla, sin botín ni experiencia, y un desfase de 1 a 6 s por Errante.
  Bajo el dosel del bosque oscuro, en cuevas o en la Cripta no le da el sol y sigue. Los de la Niebla tienen su propia retirada
  y los del Gran Osario los retira su jefe (`FogErranteRules.dissolvesAtDawn`, prueba `ErranteDawnRulesTest`).
- **Escorificador:** al tener por fin regla de aparición, sale solo en el suelo. Puede verse algo menos que antes en el
  Nether, porque ya no aparece en el aire.
