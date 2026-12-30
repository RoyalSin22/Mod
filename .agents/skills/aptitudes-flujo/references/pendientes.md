# Pendientes conocidos

- v29 (grupos), v30 (contratos), v31 (logros) y v42–v45 (`docs/historico/PLAN_v40_v45.md`) ya están hechos.
- **Pendientes vigentes**: la tabla maestra de `docs/PLAN_MAESTRO_PENDIENTES.md` (un punto por id, `MOB-1`, `DET-1`…; el
  orden lo decide el autor). Claude y Codex no tocan a la vez los mismos archivos. Planes anteriores:
  `docs/PLAN_CODEX_2.md` (K1–K6) y `docs/PLAN_CLAUDE.md` (C1–C7); y antes,
  `docs/historico/PLAN_CODEX.md` (tareas T1–T8 en orden, una rama por tarea, con su
  prompt, la autorrevisión y cómo integrarlas en `main`).
- Iconos de las Sendas (Codex, fases 1–3) integrados en `main` y usados en la vista de sendas (v46.2). El
  generador `tools/textures/gen_node_icons.py` lleva una copia de la tabla de plantillas: si cambia
  `KeystoneRules`, actualízala y regenera los iconos.

- **Plan aprobado v40–v45** (configuración, eventos rotativos, alquimia, maestría y amenaza, tutorial,
  traducciones): `docs/historico/PLAN_v40_v45.md`. Excepción a «sin dependencias»: Mod Menu como `modCompileOnly` (v40).
- `attributeScaling`: **LINEAR por defecto** (decisión del autor, 2026-12-08; migración de configuración revisión 85). SOFTCAP y SATURATION siguen como opción.
- Revisión de mixins (v67): `docs/REVISION_MIXINS.md`.
- Pruebas en partida: v15–v19 y v29–v41 ✔ (autor, 2026-11-03); T4–T6 de `docs/historico/PLAN_CODEX.md` (no las tandas T1–T7 de la cadena narrativa) ✔ confirmadas por el autor el 2026-11-06. v41.1 corrige el solapamiento de `HudConfigScreen`.
- Limitaciones abiertas: tabla «Limitaciones conocidas» del `README.md` (el filtro Brain actúa cada 5 ticks).
