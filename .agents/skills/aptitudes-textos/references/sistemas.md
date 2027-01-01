# Sistemas que ya existen: textos

No los reimplementes ni los dupliques. Las rutas abreviadas cuelgan de `src/main/java/dev/aptitudes/` (servidor y común)
o de `src/client/java/dev/aptitudes/client/` (cliente). Un sistema nuevo del área añade aquí su fila.

| Sistema | Dónde |
|---|---|
| Textos de los 200 nodos evolucionados (generados) | `tools/lang/gen_evolved_lang.py` (no los edites a mano en los JSON) |
| Traducciones iniciales (v45, T8 fases 1–3): pt_br/fr_fr/de_de, las 3512 claves traducidas por idioma, mismo orden y marcadores que en_us; revisión visual y nativa pendiente | `tools/lang/ui_catalog.py`, `guide_catalog.py`, `node_catalog.py`; `gen_interface_lang.py`, `gen_guide_lang.py`, `gen_nodes_lang.py` y generadores originales `gen_evolved_lang.py`/`gen_path_lang.py`, todos con `--check`; `generator_cli.py` conserva formato y variantes; `check_lang.py` y 35 pruebas Python en CI verifican claves, marcadores, números, cobertura y regeneración |
| Descripciones de habilidades en estilo llano (v67): qué hace, hablándole al jugador, y al final «Rango 1 / 2 / 3: …»; sin coletillas | Nodos base: `tools/lang/base_desc.py` (fuente única en los 5 idiomas; `--apply` escribe en/es y variantes, `node_catalog` toma pt/fr/de; `--check` en CI). Sendas y piedras angulares: `gen_path_lang.py` (`SENTENCE`, `RANKS`). Maestro/Definitivo: `gen_evolved_lang.py`. No edites estas descripciones a mano en los JSON |
