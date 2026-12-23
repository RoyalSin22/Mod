# Licencias de terceros

El código y los recursos propios de Aptitudes están bajo la licencia **MIT** (ver `LICENSE`). Esta página reúne las licencias
de lo que no es del mod. La procedencia del arte, del audio y de los textos está en [`CREDITS.md`](CREDITS.md).

## Qué se distribuye con el mod

El JAR del mod **no lleva dentro ninguna biblioteca de terceros**: `build.gradle` no usa `include` y las dependencias se
declaran con `modImplementation`, `modCompileOnly` o `testImplementation`. Quien juega instala aparte las que son obligatorias.

## Dependencias

| Componente | Versión | Papel | ¿Hace falta para jugar? | Licencia |
|---|---|---|---|---|
| Minecraft (Mojang) | 1.21.1 | Juego base; el mod no incluye sus recursos | Sí | [EULA de Minecraft](https://www.minecraft.net/eula) |
| Fabric Loader | 0.16.14 | Carga del mod | Sí | Apache-2.0 |
| Fabric API | 0.116.6+1.21.1 | API de Fabric | Sí | Apache-2.0 |
| Yarn | 1.21.1+build.3 | Nombres del código de Minecraft (solo al compilar) | No | CC0-1.0 |
| GeckoLib | 4.7.7 | Jefes y criaturas animados | Sí | MIT |
| Player Animation Library | 1.1.6+mc.1.21.1 | Animaciones del cuerpo del jugador | Sí | MIT |
| Mod Menu | 11.0.3 | Acceso a la configuración (opcional; solo se compila contra él) | No | MIT |
| JUnit 5 y JUnit 4, mochafloats, javassist | — | Solo pruebas automáticas; no se distribuyen | No | Las de cada proyecto |

Las licencias de GeckoLib, Player Animation Library, Mod Menu y Fabric API son las que declara cada proyecto en Modrinth
(consultado el 2026-12-23). Antes de publicar una versión, comprueba que no han cambiado.

## Recursos de Minecraft

Algunos bloques del mod usan texturas de Minecraft (hierro, roble oscuro, ladrillos de piedra…) **por referencia**: el modelo
apunta a la textura de vanilla, que pone el propio juego. No se copian ni se redistribuyen.
