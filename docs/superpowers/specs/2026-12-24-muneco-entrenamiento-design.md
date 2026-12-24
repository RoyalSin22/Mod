# ENT-1: muñeco de entrenamiento

Diseño aprobado por el autor el 2026-12-24.

## Para qué
Un blanco fijo para medir el daño de cada rol de forma repetible (balance, QA-2). La lectura de «para qué» es una inferencia a partir del plan maestro.

## Qué hace
- Se fabrica en la Mesa del gremio, se coloca con clic y se recoge golpeándolo agachado con la mano vacía.
- No se mueve, no ataca ni muere. Las habilidades lo tratan como enemigo.
- Sobre la barra de acción: último golpe, daño total y DPS, por jugador. La cuenta se reinicia tras 5 s sin golpes.
- Sin XP, botín, avance de contratos ni carga de recursos de rol por golpearlo, en la medida en que el código lo permita.
- Sin armadura. Textura generada por script.

## Fuera de alcance
Medir daño recibido, configurar armadura o vida del muñeco, comparar sesiones (ya está `/aptitudes telemetry`).

## Enfoques considerados
| Enfoque | A favor | En contra |
|---|---|---|
| **Entidad propia (elegido)** | Recibe daño como una criatura y se marca como enemigo en un solo punto | Entidad, objeto, render y textura |
| Soporte de armaduras modificado | Modelo hecho | Combo y objetivos lo excluyen; las excepciones arriesgan los soportes normales |
| Zombi inmortal por comando | Muy rápido | Arde al sol, tiene armadura y altera la medición |

## Límites conocidos
- El combo sigue contando sobre el muñeco: cambia el daño, y medir sin él falsearía la lectura. Caduca en segundos.
- Lanzar una habilidad sigue gastando y contando como siempre; lo que se corta es lo que se gana **por golpear** al muñeco.
- Un Monje que pegue agachado y sin arma lo recoge en vez de medir.
