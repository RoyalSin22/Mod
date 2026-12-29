---
name: aptitudes-interfaz
description: Usa cuando crees, cambies o depures pantallas (Screen, HandledScreen, GUI), HUD u overlays, el grimorio, el árbol de roles, tooltips, teclas, pestañas o botones; o cuando algo se solape, se corte, no quepa a 426x240 o con escala de interfaz grande, salga estirado, borroso o sin textura.
---

# Interfaz (pantallas, HUD, grimorio, tooltips)

## Principio

**El cliente solo dibuja datos sincronizados; la geometría es una clase pura probada con JUnit; toda pantalla cabe en 426×240
o se desplaza.** Inventario de lo que ya existe: `.agents/skills/aptitudes-interfaz/references/sistemas.md`.
¿Los kits «fantasía oscura» deben seguir la regla vanilla? El autor no lo ha dicho (skill `aptitudes-estilo-vanilla`).

## Patrones reales

| Necesidad | Modelo a copiar |
|---|---|
| Geometría fija con piezas de arte | `src/main/java/dev/aptitudes/logic/KScreenLayout.java` |
| Lienzo con zoom y desplazamiento | `src/main/java/dev/aptitudes/logic/UnifiedTreeLayout.java` y `screen/RolesScreen` |
| Ventana que se desplaza si no cabe | `pageScroll`, `maxPageScroll()` y `mouseScrolled` en `screen/AptitudesScreen` |
| Paneles, colores y texto recortado | `screen/UiStyle` (`window`, `panel`, `fit`, `label`) |
| Kit de texturas 9-slice | `screen/KUi`, `screen/RolesUi`, `screen/TreeUi`, `screen/GuideUi` |
| Posición y escala del HUD | `src/main/java/dev/aptitudes/logic/AbilityHudLayout.java` |
| HUD sencillo | `src/client/java/dev/aptitudes/client/hud/ThreatHud.java` |
| Pantalla con inventario | `ForgeScreen`, registrada con `HandledScreens.register` |

(`screen/…` cuelga de `src/client/java/dev/aptitudes/client/`.)

- **Píxel lógico 2×2** en los kits: las piezas se dibujan a tamaño real y los tramos centrales se **repiten**, nunca se estiran
  (`KScreenLayout.tiles`).
- **Respaldo obligatorio:** cada kit tiene `available()` (o equivalente); si faltan texturas, la pantalla usa el dibujo con rellenos.
- `shouldPause()` devuelve `false` en las pantallas del juego (`AptitudesScreen`, `PartyScreen`).
- Traducciones más largas que el español existen: usa `UiStyle.fit`/`label` en toda etiqueta de ancho limitado.

## Receta: pantalla nueva

1. Geometría en una clase de `logic/` sin Minecraft, con su prueba (incluye el caso 426×240).
2. `Screen` en `client/screen/`; si no cabe, desplazamiento como en `AptitudesScreen`, recalculando los botones.
3. Apertura en `src/client/java/dev/aptitudes/client/AptitudesClient.java`: `KeyBindingHelper.registerKeyBinding`
   (categoría `CATEGORY`), o desde un objeto/paquete S2C, o `HandledScreens.register`.
4. Datos: payload S2C y peticiones C2S validadas en servidor (skill `aptitudes-datos-red`).
5. Textos `screen.aptitudes.*` y `key.aptitudes.*` (skill `aptitudes-textos`).
6. Arte: PNG fuente en `tools/textures/source/ui/` + generador (skill `aptitudes-arte-audio`) + respaldo.

## Receta: elemento de HUD

1. `public static void render(DrawContext, RenderTickCounter)` en `client/hud/`.
2. Salida temprana: sin jugador, `options.hudHidden`, sin datos o desactivado en `ClientConfig`.
3. Registro con `HudRenderCallback.EVENT.register` en `AptitudesClient`; limpia el estado al desconectar (`clear()`).
4. Coloca según `getScaledWindowWidth/Height`, sin pisar la barra rápida, `AbilityHud`, `BossHud` ni `PartyHud`.
5. Opción nueva en `ClientConfig`: valor por defecto y normalización al cargar (un `Boolean` nulo conserva el defecto).

## Scripts

Desde la raíz; `G=src/main/resources/assets/aptitudes/textures/gui`. Sin `--check` escriben.

```bash
python3 tools/textures/gen_k_ui.py      $G --check   # pantalla K
python3 tools/textures/gen_roles_ui.py  $G --check   # roles
python3 tools/textures/gen_tree_ui.py   $G --check   # árbol
python3 tools/textures/gen_guide_ui.py  $G --check   # grimorio
python3 tools/textures/gen_hud_sprites.py $G --check # casillas y maná
python3 tools/textures/gen_role_icons.py $G --check
python3 tools/textures/gen_node_icons.py $G/node --check
python3 tools/textures/gen_tree_atlas.py $G/tree --check
```

Ninguno está en `.github/workflows/build.yml`: ejecútalos a mano. A 2026-12-29 todos pasan salvo `gen_tree_atlas.py`
(«Atlas ausente o desactualizado»): no lo regeneres de paso sin revisar la diferencia.

## Errores comunes

| Error | Correcto |
|---|---|
| Posiciones calculadas solo para tu escala | prueba 426×240 en la clase pura |
| Estirar una pieza con `drawTexture` | repetir tramos (9-slice) |
| Editar un PNG de `textures/gui/` | editar el arte fuente o el generador |
| Botones que no siguen el desplazamiento | `clearAndInit()` al cambiar `pageScroll` |
| Añadir una tarjeta a la pantalla K | son 10 (5×2) en 430×262; no caben más |
| Copiar recetas en textos del grimorio | el grimorio las lee del juego |
| Calcular reglas en el cliente | sincronizarlas desde el servidor |

## Lista de cierre

- [ ] Geometría pura con prueba JUnit y `./gradlew build` ejecutado.
- [ ] Cabe o se desplaza a 426×240; etiquetas recortadas.
- [ ] Respaldo si faltan texturas; `--check` de los generadores tocados.
- [ ] Textos en todos los idiomas.
- [ ] Fila añadida en `references/sistemas.md` si es un sistema nuevo.
- [ ] Revisión visual: hecha, o dicho «sin probar en partida».
