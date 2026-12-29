---
name: aptitudes-textos
description: Usa cuando vayas a añadir, cambiar o borrar textos, claves de idioma, traducciones, descripciones de habilidades, nodos, grimorio, lore, tooltips de configuración o mensajes en lang/*.json, o cuando falle check_lang.py o un generador con --check.
---

# Textos e idiomas de Aptitudes

**Principio:** muchas claves de los JSON son salida de un generador. Antes de escribir un texto, averigua quién es su
dueño; si editas la salida, el siguiente `--check` del CI falla.

Lo que ya existe: `.agents/skills/aptitudes-textos/references/sistemas.md`.

## Idiomas y orden

Los archivos están en `src/main/resources/assets/aptitudes/lang/`: `en_us.json` es la referencia, `es_es.json` se copia
byte a byte a las seis variantes (`es_mx`, `es_ar`, `es_cl`, `es_ec`, `es_uy`, `es_ve`), y `pt_br`, `fr_fr`, `de_de`
deben tener las mismas claves, en el mismo orden y con los mismos marcadores (`tools/lang/check_lang.py`).

Las claves `lore.aptitudes.*` van **al final** de cada archivo (`gen_lore_lang.py` las mueve allí). Inserta una clave
nueva junto a sus hermanas, nunca detrás del bloque de lore.

## Quién es dueño de cada clave

| Clave | Fuente que se edita | Se aplica con |
|---|---|---|
| Interfaz, objetos, mensajes (el resto) | en_us y es_es a mano; pt/fr/de en `tools/lang/ui_catalog.py` | `gen_interface_lang.py` |
| `config.aptitudes.field.*` | en_us y es_es a mano; pt/fr/de en `tools/lang/config_catalog.py` | `gen_interface_lang.py` |
| `guide.aptitudes.*` | en_us y es_es a mano; pt/fr/de en `tools/lang/guide_catalog.py` | `gen_guide_lang.py` |
| Nombres de nodos base | en_us y es_es a mano; pt/fr/de en `tools/lang/node_catalog.py` | `gen_nodes_lang.py` |
| Descripciones de nodos base | `tools/lang/base_desc.py` (los 5 idiomas) | `base_desc.py --apply`, luego `gen_nodes_lang.py` |
| Sendas y piedras angulares | `tools/lang/gen_path_lang.py` | el mismo script |
| Nodos Maestro y Definitivo | `tools/lang/gen_evolved_lang.py` | el mismo script |
| `lore.aptitudes.*` | `tools/lang/lore_catalog.py` (es, en) y `lore_i18n_pt.py`, `_fr`, `_de` | `gen_lore_lang.py` |
| Aviso del Mariscal (V91) | `tools/lang/gen_fortress_lang.py` | el mismo script |

## Ejemplo real: fila de catálogo

```python
# tools/lang/ui_catalog.py — clave¦pt¦fr¦de, con prefijo común
add('', """
screen.aptitudes.level¦Nv. %s¦Niv. %s¦Stufe %s
""")
```

## Receta

1. Busca la clave o una hermana en `en_us.json` y localiza su dueño en la tabla.
2. Añade en `en_us.json` y `es_es.json` (salvo lo que un generador escribe solo), sin reformatear: 2 espacios, LF.
3. Copia el español a las variantes:
   `for v in mx ar cl ec uy ve; do cp src/main/resources/assets/aptitudes/lang/es_es.json src/main/resources/assets/aptitudes/lang/es_$v.json; done`
4. Añade la fila pt/fr/de en el catálogo. No dejes inglés como respaldo (solo el lore lo admite).
5. Genera (sin `--check`) los scripts afectados, en este orden: `gen_evolved_lang.py`, `gen_path_lang.py`,
   `base_desc.py --apply`, `gen_interface_lang.py`, `gen_guide_lang.py`, `gen_nodes_lang.py`, `gen_lore_lang.py`.
6. Revisa `git diff --stat`: unas pocas líneas por archivo, no miles.

## Comprobación (igual que `.github/workflows/build.yml`)

```bash
python3 -m unittest discover -s tools/lang -p 'test_*_lang.py'
python3 tools/lang/check_lang.py
python3 tools/lang/gen_interface_lang.py --check
python3 tools/lang/gen_guide_lang.py --check
python3 tools/lang/gen_nodes_lang.py --check
python3 tools/lang/gen_evolved_lang.py --check
python3 tools/lang/gen_path_lang.py --check
python3 tools/lang/base_desc.py --check
python3 tools/lang/gen_lore_lang.py --check
```

Si tocaste el aviso del Mariscal: `python3 tools/lang/gen_fortress_lang.py --check` (no está en el CI). Para buscar claves
sin uso (solo informa): `python3 tools/lang/find_unused_keys.py`.

## Estilo

- Descripciones de habilidades: qué hace, hablándole al jugador, y al final «Rango 1 / 2 / 3: …»; sin coletillas.
- En español, coma decimal y espacio antes de «%»; en inglés, pt, fr y de, punto decimal y las mismas cifras.
- Un `%` literal en un texto con argumentos se escribe `%%`. No cambies el número de `%s` entre idiomas.
- Los textos de recetas no se copian: el grimorio lee las recetas del juego.

## Errores comunes

- Editar a mano una descripción de nodo o de senda en el JSON: la sobrescribe el generador.
- Olvidar una variante `es_*` o reordenar claves en un solo idioma.
- «Cobertura de fase 1: faltan …»: la clave está en en_us y falta su fila en `ui_catalog.py` (o sobra la fila).
- Cambiar un texto inglés de nodo base sin actualizar la clave de `node_catalog.py`, que es el propio texto inglés.
- Guardar el JSON con otra sangría: convierte unas claves en miles de líneas de diferencia.

## Lista de cierre

- [ ] Dueño de cada clave identificado; ningún texto generado editado a mano.
- [ ] en_us, es_es y las seis variantes iguales donde toca; pt, fr y de en su catálogo.
- [ ] Todos los `--check` y las pruebas de Python en verde, con la salida real.
- [ ] `git diff --stat` proporcional al cambio.
- [ ] Si cambió una cifra, coincide con el código que la usa.
