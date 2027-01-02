# ENT-1: muñeco de entrenamiento

Diseño aprobado por el autor el 2026-12-24.

## Para qué
Un blanco fijo para medir el daño de cada rol de forma repetible (balance, QA-2). La lectura de «para qué» es una inferencia a partir del plan maestro.

## Qué hace
- Se fabrica en la Mesa del gremio, se coloca con clic y se recoge golpeándolo agachado con la mano vacía.
- No se mueve, no ataca ni muere. Las habilidades lo tratan como enemigo.
- Sobre la barra de acción: último golpe, daño total y DPS, por jugador. La cuenta se reinicia tras 5 s sin golpes.
- Sin XP, botín, avance de contratos ni carga de recursos de rol por golpearlo, en la medida en que el código lo permita.
- Armadura 0 por defecto. Desde el 2027-01-01 (decisión del autor), clic derecho con la mano vacía la alterna entre 0, 10 y 20.
- Textura generada por script.

## Fuera de alcance
Medir daño recibido, configurar la vida del muñeco, comparar sesiones (ya está `/aptitudes telemetry`).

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
- Los contadores que **cambian el daño** siguen corriendo sobre el muñeco, como el combo: Frenesí, Ritmo letal, La caza, combo del Monje, Cilindro arcano, racha y Cambio de filos del Invocador, entre otros. Algunos pueden pasar al siguiente blanco (Cilindro y Cambio de filos no caducan). Las cargas que un golpe **gasta** también se gastan.
- Los golpes añadidos que salen del muñeco hacia otras criaturas (hendiduras, ondas, arcos de rayo, Tempestad, Detonación, Contagio) se mantienen.
- Excepción: algunos efectos de área que se disparan **por golpear** (Eco de puño del Monje, el barrido de Kata del Espadachín y la
  Luz sagrada del Paladín) se cortan si el blanco golpeado es el muñeco: esos golpes no avanzan su contador, así que su salpicadura
  sobre otras criaturas no se mide con el muñeco.
- Las invocaciones, las mascotas, el dron y la torre Tesla pueden atacarlo, siempre como último recurso: un enemigo real tiene
  preferencia, y las invocaciones y mascotas lo sueltan si su dueño se aleja más de 16 bloques.
- No tiene gravedad: si se rompe el bloque de debajo, se queda flotando.
- Se corta lo que depende de golpearlo. Las curas y efectos que una habilidad da **por lanzarse**, acierte a lo que acierte (p. ej., Sacrificio, Gran final o Consagración), se mantienen.
- Del remate de combo solo saltan las piedras angulares de daño (Tempestad, Detonación y Contagio).
- Pegarle cuenta como «en combate» para las posturas y aparece en `/aptitudes telemetry`.
- Siempre tiene la vida al máximo: las bonificaciones según la vida del blanco (ejecución, herido) se miden como contra un blanco intacto.
