# ROL-1: recursos visibles de los otros 15 roles

Fecha: 2026-12-28 · Estado: **pendiente de aprobación del autor** · Continúa `docs/V99_IDENTIDAD_MECANICA.md`.

## 1. Intención

Los 15 roles que no fueron piloto ya muestran su recurso base en el HUD, pero los de sus nodos N1–N10
(rachas, cargas, golpes preparados, formas y ventanas temporales) no se ven. El jugador debe saber qué tiene
activo y cuánto le queda.

**Objetivos:** mostrar esos estados mientras valgan algo, con el icono de su nodo, y los segundos restantes de
las formas y ventanas.

**No objetivos:** cambios de balance; pantalla nueva; rediseño del HUD; marcas e inmunidades por objetivo
(Punta clavada, Primer contacto, Subasta, Antídoto universal); efectos sobre aliados o esbirros que el kit no
guarda (Frenesí necrótico, Furia animal); bonificaciones que solo dependen de llevar un rato sin atacar o sin
recibir daño (Desenvainado, Cuerpo sereno, Flujo estacional, Pulso de tirador), porque fuera de combate estarían
siempre encendidas; los temporizadores ocultos de los cinco pilotos.

## 2. Enfoques considerados

| Enfoque | A favor | En contra |
|---|---|---|
| A. Solo contadores | Menos texto | Las formas temporales siguen invisibles |
| **B. Contadores y segundos (elegido por el autor)** | Se ve todo lo que caduca | Más elementos en la barra |
| C. Rediseñar el HUD | Más espacio | Mucho más trabajo y riesgo |

## 3. Cómo se dibuja

Se reutilizan `MechanicPayload` y `renderMechanics`; el formato de red no cambia.

| Tipo | Aspecto | Significado |
|---|---|---|
| Listo | icono + 1 rombo lleno | efecto preparado para el próximo uso; desaparece al gastarse |
| Contador | icono + rombos (o `n/m` si no caben) | acumulado actual; desaparece a 0 |
| Tiempo | icono + `8s` | segundos que quedan de la forma o ventana |
| Salvavidas | icono + rombo lleno o vacío | pasiva con recarga: lleno = disponible, vacío = recargando |

El salvavidas no muestra segundos para no confundirlos con una duración. Única clave de idioma nueva:
`mech.aptitudes.seconds` = `%ss` (en los archivos de los cinco idiomas y sus copias regionales).

Orden en la barra: primero los recursos base de los dos roles y después los de nodos, para que un nodo nunca
desplace a un recurso base.

**Salto de fila (propuesta).** La barra mide 170 px y hoy lo que no cabe se descarta sin aviso. La fila pasa a
continuar **hacia arriba** (15 px por fila), y los indicadores de piedra angular y sinergia suben lo mismo.
Alternativa descartada: una sola fila, que con dos roles ocultaría casi todos los recursos de nodos.

## 4. Lista exacta por rol

Todas exigen rango > 0 en el nodo.

| Rol | Nodo | Tipo | Valor |
|---|---|---|---|
| Mago | N5 Concatenación | listo | la próxima activa sale gratis |
| Mago | N9 Maná cristalizado | contador | cargas de 3 |
| Mago | N4 Escudo especular | tiempo | escudo armado |
| Mago | N8 Forma de arcano puro | tiempo | forma activa |
| Mago | N7 Reserva de emergencia | salvavidas | |
| Asesino | N5 Sombra persistente | tiempo | ventana del golpe potenciado |
| Asesino | N8 Velo de muerte | tiempo | |
| Asesino | N10 Noche eterna | tiempo | |
| Herbolista | N9 Raíz profunda | listo | quieto el tiempo necesario |
| Herbolista | N5 Corteza viva | salvavidas | |
| Lancero | N8 Lanza ancestral | tiempo | |
| Espadachín | N5 Racha de victorias | contador | de 5, solo dentro de la ventana |
| Espadachín | N8 Estado de flujo | tiempo | |
| Espadachín | N7 Voluntad de acero | salvavidas | |
| Nigromante | N7 Resurgir | salvavidas | |
| Druida | N8 Forma de huargo | tiempo | |
| Druida | N5 Letargo | salvavidas | |
| Mercader táctico | N7 Libro mayor | contador | de 5 |
| Mercader táctico | N8 Inversión | tiempo | |
| Monje | N2 Combinación | contador | golpes de 3, solo dentro de la ventana |
| Monje | N9 Eco de puño | contador | golpes de 4 |
| Monje | N8 Postura del tigre | tiempo | |
| Mago pistolero | N8 Doble pistola | tiempo | |
| Invocador de armas | N7 Filo perfecto | contador | golpes de 10 |
| Invocador de armas | N8 Armería viva | tiempo | |
| Invocador de armas | N5 Hoja de repuesto | salvavidas | |
| Cazador | N7 Cazador paciente | listo | |
| Cazador | N8 Vista de halcón | tiempo | |
| Bardo | N2 Estribillo pegadizo | listo | descuento armado |
| Bardo | N9 Contrapunto | contador → tiempo | canciones distintas de 3; activo, segundos |
| Brujo abisal | N5 Ansia de alma | tiempo | |
| Brujo abisal | N7 Desesperación | tiempo → salvavidas | activa, segundos; después, rombo de recarga |
| Brujo abisal | N8 Forma demoníaca | tiempo | |
| Domador | — | — | sus nodos no guardan ningún estado que mostrar |

**Tope:** 3 recursos de nodo por rol, para no superar las 8 entradas que admite el paquete (una 9.ª
desconectaría al cliente). Prioridad: listo > contador > tiempo > salvavidas. Solo el Mago puede pasar de 3.

## 5. Estructura

- `logic/HudResourceRules` (puro, JUnit): tipos, segundos restantes (redondeo hacia arriba), selección de los
  3 por prioridad (estable en empates) y reparto de anchos en filas.
- Cada `<Rol>Kit` afectado gana un `hud(...)` que solo **lee** su estado (no lo crea), registrado en `ExtraKits.hud`.
- `RoleMechanics.sync`: recursos base primero, nodos después.
- `AbilityHud`: salto de fila; `KeystoneHud` y `SynergyHud` desplazados; el editor del HUD cuenta la altura extra.
- El HUD se refresca cada segundo y, además, en el tick siguiente a golpear, recibir daño, matar o lanzar.

## 6. Pruebas y límites

- JUnit de `HudResourceRules`: redondeo, prioridad, tope, empates y salto de fila.
- `check_lang.py` y las pruebas de generadores.
- La parte con Minecraft solo la compila el CI; el aspecto **queda sin probar en partida** (pendiente del autor,
  con `docs/TESTING.md`).

## 7. A criterio de quien lo implemente

Nombres internos, reparto de tareas y si `hud(...)` devuelve lista o la rellena.
