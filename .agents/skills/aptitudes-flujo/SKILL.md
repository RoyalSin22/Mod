---
name: aptitudes-flujo
description: Usa cuando vayas a empezar o cerrar una tarea, tomar un punto del plan maestro, crear una rama, hacer commit, push, PR o merge, editar CHANGELOG, compilar, ejecutar pruebas, resolver un 429 de Maven, delegar en agentes o escribir el informe final.
---

# Flujo de trabajo

**Principio:** hay otras sesiones trabajando a la vez. Comprueba antes de empezar, no integres ni publiques sin permiso y no digas
que algo funciona sin haberlo ejecutado.

Referencias: `.agents/skills/aptitudes-flujo/references/pendientes.md`,
`.agents/skills/aptitudes-flujo/references/pruebas.md`, `.agents/skills/aptitudes-flujo/references/herramientas.md` y
`.agents/skills/aptitudes-flujo/references/historial.md`. Git con Codex y worktrees: `docs/FLUJO_GIT.md`.

## Git (resumen; manda `AGENTS.md` §4)

- Commit en la rama propia (`claude/<tema>` o `codex/<tema>`): permitido, tras compilar y probar. Nunca en `main`.
- `git push` de la rama de tarea y PR en borrador: autorización permanente. Merge a `main`, publicar, borrar de forma
  irreversible, credenciales nuevas y cambios de balance: **solo con autorización específica del autor**.
- Sin `reset`, `clean`, `checkout` ni `restore` para descartar. Si falla commit o push, no improvises: copia el error.
- Trailers de atribución según §4, sin nombre ni versión de modelo. Una versión por tarea y por rama.

## Antes de tomar un punto del plan maestro

1. Lee la fila en `docs/PLAN_MAESTRO_PENDIENTES.md` (estado, ejecutor, dependencias).
2. Busca trabajo en curso con su id: `git fetch origin`, `git branch -r`, `git log --all --oneline --grep=<ID>` y la
   lista de PR abiertas (herramientas de GitHub, o `gh pr list` si está autenticado).
3. Si hay rama o PR con ese punto, no lo dupliques: avisa al autor.
4. Claude y Codex no tocan a la vez los mismos archivos: revisa las rutas reservadas de las PR abiertas.
5. Reserva la tarea: PR en borrador con el primer commit real, título que empieza por el ID y ficha según
   `.github/pull_request_template.md`. Reglas completas en `AGENTS.md` §4.

## CHANGELOG

La entrada propia se añade al **final** de la sección «[Sin publicar]» de `CHANGELOG.md` (justo antes de la primera
versión publicada), no bajo la cabecera: varias ramas insertan arriba y chocan. Forma real:

```markdown
### Mantenimiento (guías para agentes: Claude Code y Codex)
- Qué cambió, en frases cortas, y «Sin probar en partida» si es así.
```

Actualiza también lo que aplique: `README.md`, `docs/ROADMAP_APTITUDES.md`, `docs/BALANCE.md`,
`docs/CONFIGURATION.md`, `docs/TESTING.md` y la columna Estado del plan maestro.

## Compilar y probar

```bash
./gradlew build            # Windows: .\gradlew.bat build
```

El CI (`.github/workflows/build.yml`) además busca marcadores de conflicto y ejecuta:

```bash
python3 -m unittest discover -s tools/lang -p 'test_*_lang.py'
python3 tools/lang/check_lang.py
for s in gen_interface_lang gen_guide_lang gen_nodes_lang gen_evolved_lang gen_path_lang base_desc gen_lore_lang; do python3 tools/lang/$s.py --check; done
python3 tools/models/gen_player_animations.py src/main/resources/assets/aptitudes --check
python3 -m pip install --quiet pillow
python3 -m unittest discover -s tools/textures -p 'test_*.py'
python3 tools/textures/import_weapon_art.py --check
python3 tools/models/gen_weapon_models.py src/main/resources/assets/aptitudes/models/item --check
python3 tools/models/gen_bonfire_model.py src/main/resources/assets/aptitudes/models/block --check
python3 tools/textures/gen_ascended_armor.py src/main/resources/assets/aptitudes/textures --check
python3 tools/textures/gen_tree_atlas.py src/main/resources/assets/aptitudes/textures/gui/tree --check
python3 tools/textures/gen_status_effects.py src/main/resources/assets/aptitudes/textures/mob_effect --check
python3 tools/textures/gen_arena_fog.py src/main/resources/assets/aptitudes/textures/block --check
python3 -m unittest discover -s tools/agents -p 'test_*.py'
python3 tools/agents/agent_docs.py --check
```

Si editaste una skill: `python3 tools/agents/agent_docs.py --sync` (edita solo en `.agents/skills/`).

**Maven Central responde 429:** crea un init-script **fuera del repositorio** y úsalo sin commitearlo:

```groovy
def mirror = 'https://maven-central.storage-download.googleapis.com/maven2/'
beforeSettings { s -> s.pluginManagement.repositories { maven { url = mirror } } }
allprojects {
	buildscript.repositories { maven { url = mirror } }
	repositories { maven { url = mirror } }
}
```

`./gradlew build --init-script <ruta-temporal>/mirror.gradle`

## Delegación

- **Claude Code:** la sesión principal divide, diseña, revisa el diff, compila y hace el commit; Sonnet programa; Haiku
  lee y resume sin editar. Lista cerrada de archivos por agente, sin commits de agentes. Detalle en `AGENTS.md` §8.
- **Codex:** lo hace todo él; no hay reparto de modelos.

## Informe final

Qué cambiaste y por qué, archivos, resultado **real** de `gradlew build`, riesgos o efectos de balance y commit (hash y
mensaje). Di qué no ejecutaste y qué falta probar en partida.

## Errores comunes

- Dar por bueno el informe de un agente sin compilar.
- Commitear el init-script, `build/` o cambios de otra tarea.
- Reformatear un archivo y provocar conflictos.
- Fiarte de la versión local en un clon superficial: la versión sale del número de commits.
- Sobrescribir una prueba existente o crear otra con el mismo nombre y paquete.

## Lista de cierre

- [ ] Ninguna otra rama ni PR cubría el punto.
- [ ] Build y comprobaciones de Python ejecutados, con su resultado.
- [ ] CHANGELOG al final de «Sin publicar» y documentación afectada al día.
- [ ] Commit subido a la rama propia y PR en borrador con la ficha al día; nada fusionado ni publicado sin permiso.
- [ ] Informe con lo pendiente y lo no verificado.
