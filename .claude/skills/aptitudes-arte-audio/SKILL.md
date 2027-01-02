---
name: aptitudes-arte-audio
description: Usa cuando vayas a crear, regenerar, importar o corregir texturas (PNG), iconos, modelos JSON, geo de GeckoLib, animaciones del jugador o de criaturas, armas 3D o sonidos (.ogg, sounds.json), o cuando falle en CI un --check de tools/ o una textura salga magenta/negra o desactualizada.
---

# Arte y audio generados

## Principio

**Casi todo recurso sale de un script de `tools/`: se edita la fuente (script, plantilla o PNG fuente) y se regenera.
Nunca se edita a mano la salida.** El estilo lo fija `aptitudes-estilo-vanilla`; el inventario de lo existente,
`.agents/skills/aptitudes-arte-audio/references/sistemas.md`.

Antes de tocar un archivo de `src/main/resources/assets/aptitudes/`, busca quién lo escribe: `grep -rn "<nombre>" tools/`.

## Qué genera qué

`A=src/main/resources/assets/aptitudes`, `T=$A/textures`, desde la raíz del repositorio. Requiere Pillow
(sonidos: numpy y ffmpeg con libvorbis).

| Recurso | Orden |
|---|---|
| Objetos e icono de armas | `python3 tools/textures/gen_items.py $T/item [--preview hoja.png]` (sin `--check`) |
| Armas 3D en mano | `python3 tools/models/gen_weapon_models.py $A/models/item [--check]` |
| Arte externo de armas | `python3 tools/textures/import_weapon_art.py <png…>` (`--check`, `--preview`) |
| Sonidos | `python3 tools/audio/gen_sounds.py $A [nombre…]` (sin `--check`) |
| Animaciones del jugador | `python3 tools/models/gen_player_animations.py $A [--check]` |
| Jefes / mobs de prueba | `python3 tools/models/gen_boss_models.py $A [--check]`, `tools/models/gen_mob_models.py` |
| Armadura | `python3 tools/textures/gen_ascended_armor.py $T [--check]` |
| Bloques | `gen_temple_blocks.py`, `gen_workstations.py`, `gen_arena_fog.py` de `tools/textures/`, sobre `$T/block` |
| Hoguera (modelo) | `python3 tools/models/gen_bonfire_model.py $A/models/block [--check]` |
| Interfaz e iconos | ver `aptitudes-interfaz` |

## Lo que comprueba el CI (`.github/workflows/build.yml`)

```bash
python3 tools/models/gen_player_animations.py src/main/resources/assets/aptitudes --check
python3 -m unittest discover -s tools/textures -p 'test_*.py'
python3 tools/textures/import_weapon_art.py --check
python3 tools/models/gen_weapon_models.py src/main/resources/assets/aptitudes/models/item --check
python3 tools/models/gen_bonfire_model.py src/main/resources/assets/aptitudes/models/block --check
python3 tools/textures/gen_ascended_armor.py src/main/resources/assets/aptitudes/textures --check
python3 tools/textures/gen_tree_atlas.py src/main/resources/assets/aptitudes/textures/gui/tree --check
python3 tools/textures/gen_status_effects.py src/main/resources/assets/aptitudes/textures/mob_effect --check
python3 tools/textures/gen_arena_fog.py src/main/resources/assets/aptitudes/textures/block --check
```

Los demás `--check` no están en el CI: ejecútalos si tocas su generador. Comparan los PNG por píxeles
(`tools/textures/png_check.py`) en el CI; los que aún comparan bytes pueden fallar según quién escribió el PNG.

## Receta: objeto nuevo

1. Plantilla de 16×16 en `T` (o reutiliza una) y entrada en `ITEMS` de `tools/textures/gen_items.py`:
   `'id': ('plantilla', {'A': '#a8b0b8', 'W': '#5a3a22'})`. Mayúscula = material sombreado, minúscula = brillo, `.` = vacío.
2. Genera con `--preview`; `git status` debe mostrar solo lo tuyo.
3. Modelo en `models/item/`, nombre en los idiomas, y registro del objeto.
4. ¿Arma con modelo 3D? Añádela a `ROLE_WEAPONS` de `tools/models/gen_weapon_models.py` y regenera.

## Receta: arte externo de arma

PNG con el nombre del rol → `import_weapon_art.py` → `gen_items.py` → `gen_weapon_models.py`. Las fuentes quedan en
`tools/textures/source/weapons/`; el icono se reduce a `GUI_SIZE` (16; resolución pendiente de decisión del autor).
Encargo: `docs/PROMPT_ARTE_ARMAS.md`.

## Receta: sonido nuevo

1. Función `def nombre(rng)` en `tools/audio/gen_sounds.py` y entrada en `SOUNDS`.
2. Genera **solo ese**: `python3 tools/audio/gen_sounds.py $A nombre`.
3. Entrada en `assets/aptitudes/sounds.json` con `subtitle`, clave `subtitles.aptitudes.*` en los idiomas, y
   `register("nombre")` en `src/main/java/dev/aptitudes/sound/ModSounds.java`.

## Modelos y animaciones de criaturas

- GeckoLib: `geo/entity/`, `animations/entity/`, `textures/entity/`; editables en `tools/models/blockbench/`.
  Los nombres de hueso y clip son contrato con el código (skill `aptitudes-criaturas`).
- Jugador (PAL): el `IMPACT_TICKS` del generador debe coincidir con `logic/PlayerAnimIds`; lo vigila una prueba.
- Entregas externas: `tools/models/check_custodio_delivery.py` y `tools/models/check_stagger_clip.py`.

## Errores comunes

| Error | Correcto |
|---|---|
| Retocar un PNG o `.ogg` de salida | cambiar el generador; el siguiente pase lo pisa |
| Editar un `*_3d.json` de plantilla | cambiar la plantilla y regenerar |
| Regenerar todos los sonidos | pasar los nombres nuevos |
| Sonido estéreo | mono, para que se atenúe con la distancia |
| Azar sin semilla | semilla fija: la salida debe ser reproducible |
| Importar arte y no regenerar | `gen_items.py` y luego `gen_weapon_models.py` |

## Lista de cierre

- [ ] Salida regenerada desde la fuente; `git status` sin cambios ajenos.
- [ ] `--check` del CI y de los generadores tocados, ejecutados de verdad.
- [ ] Criterios de `aptitudes-estilo-vanilla` medidos.
- [ ] `./gradlew build`; visto u oído en partida, o dicho «sin probar en partida».
- [ ] Fila en `references/sistemas.md` si hay generador o sistema nuevo.
