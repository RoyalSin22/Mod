# Créditos y procedencia del arte

Aptitudes se publica bajo licencia **MIT** (ver `LICENSE`); las licencias de las dependencias están en
[`LICENSES.md`](LICENSES.md). Este documento dice de dónde sale cada parte visual, de audio y de texto, para que cualquiera
pueda comprobarlo. **Cada entrega de arte nueva se anota aquí** (el encargo, la fuente y el script que la convierte).

Leyenda de procedencia:

- **IA (ChatGPT)**: imagen generada con ChatGPT a partir de un encargo escrito en `docs/`; el mod usa la imagen recortada y
  normalizada por script, nunca a mano.
- **Programa**: dibujado o sintetizado por un script propio del repositorio (plantillas de píxeles, primitivas, síntesis).
- **Blockbench**: modelo hecho en Blockbench con el complemento de GeckoLib; el `.bbmodel` es la fuente.
- **Por confirmar**: el repositorio no dice quién lo hizo ni con qué; el autor debe completarlo antes de publicar.

## Arte

| Parte | Procedencia | Fuente y encargo |
|---|---|---|
| 20 armas Maestro (iconos) | IA (ChatGPT) | `tools/textures/source/weapons/`, `docs/PROMPT_ARTE_ARMAS.md`; `tools/textures/import_weapon_art.py` |
| Iconos de los nodos nuevos N1–N10 de los 20 roles | IA (ChatGPT) | `tools/textures/source/nodes/`, `docs/PROMPT_ARTE_ICONOS_BERSERKER.md` y `PROMPT_ARTE_ICONOS_F3.md` a `F7.md` |
| Kit de la pantalla K | IA (ChatGPT) | `tools/textures/source/ui/k/`, `docs/PROMPT_ARTE_PANTALLA_K.md`; `gen_k_ui.py` |
| Fichas de categoría de la pantalla de roles | IA (ChatGPT) | `tools/textures/source/ui/roles/`, `docs/PROMPT_ARTE_FICHAS_CATEGORIA.md`; `gen_roles_ui.py` |
| Resto del kit de interfaz (árbol «Berserker», grimorio, botones, cabeceras, paneles, conectores), casillas y esferas del HUD, iconos de rol | Por confirmar | `tools/textures/source/ui/`, `source/hud/`, `source/roles/`; `gen_tree_ui.py`, `gen_guide_ui.py`, `gen_hud_sprites.py`, `gen_role_icons.py` |
| Arte de la Hoguera y de la Mesa del gremio | Por confirmar | `tools/textures/source/block/`; `gen_workstations.py` |
| Iconos de sendas, atlas del árbol, sellos de rol | Programa (a partir del arte anterior) | `gen_node_icons.py`, `gen_tree_atlas.py`, `gen_role_glyphs.py` |
| 12 armas de plantilla, accesorios, llaves, frascos, materiales, trofeos y fichas | Programa | `tools/textures/gen_items.py`, `evolved_weapons.py` |
| Armas 3D en la mano | Programa | `tools/models/gen_weapon_models.py` |
| Armadura Ascendida (iconos y capas) | Programa | `tools/textures/gen_ascended_armor.py` |
| Bloques del templo, Tablón, Relicario, rejas, niebla de las arenas, sol del Eclipse, iconos de efectos | Programa | `gen_temple_blocks.py`, `gen_arena_fog.py`, `gen_eclipse.py`, `gen_status_effects.py` |
| Osario Quebrado (V84) y Gran Osario Quebrado (V85) | Blockbench | `tools/models/blockbench/osario_quebrado.bbmodel`, `gran_osario_quebrado.bbmodel`; estudios en `blockbench/studies/` |
| Custodio de las Cuatro Llaves | Diseño visual encargado a ChatGPT; modelo por confirmar | `docs/PROMPT_CHATGPT_REDISENO_CUSTODIO.md`, `tools/models/blockbench/ref/custodio_v2/` |
| Escorificador de Hierro, Errante Velado, Coloso Sin Rostro | Blockbench (procedencia del modelo por confirmar) | `tools/models/blockbench/*.bbmodel` |
| Guardián Desmontado, Autómata Antiguo y su orbe | Programa (modelos provisionales) | `tools/models/gen_boss_models.py` |
| Animaciones del cuerpo del jugador | Programa | `tools/models/gen_player_animations.py` |
| Texturas de Minecraft reutilizadas | Mojang, por referencia (no se copian) | ver `LICENSES.md` |

Las imágenes de referencia de `tools/models/blockbench/ref/` sirven solo para modelar y no se incluyen en el JAR.

## Audio

Todos los sonidos propios se **sintetizan por programa**, sin muestras de terceros: `tools/audio/gen_sounds.py`. No edites los
`.ogg` a mano.

## Textos

- Español e inglés: escritos para el mod (por el autor y con ayuda de Claude).
- Portugués de Brasil, francés y alemán: **traducción inicial asistida por IA, pendiente de revisión por hablantes nativos**
  (`tools/lang/`).
- Descripciones de los nodos evolucionados y de las sendas: generadas por script a partir de textos propios
  (`tools/lang/gen_evolved_lang.py`, `gen_path_lang.py`).

## Código

El código lo escribe el autor con ayuda de asistentes de IA (Claude y Codex); los commits de Claude lo indican con
`Co-Authored-By`. Todo está bajo la licencia MIT del mod.

## Notas para publicar

- El arte generado con IA no incluye datos personales ni marcas de terceros. Si alguna imagen se parece a una obra protegida,
  repórtalo y se sustituye.
- Antes de publicar en Modrinth o CurseForge, revisa sus condiciones sobre contenido generado con IA y decláralo en la
  descripción del proyecto.
- Antes de publicar, completa las filas «Por confirmar» de la tabla de arte.
