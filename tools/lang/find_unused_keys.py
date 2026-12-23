#!/usr/bin/env python3
"""MEM-1 (paso 2.6): busca claves de idioma que el mod no usa.

Solo informa; no borra nada. Clasifica cada clave de en_us.json en:

- literal: el texto exacto de la clave aparece en el código o en los recursos;
- registro: la pone el juego por convención (item/block/entity/effect/... con un id registrado);
- dinámica: un prefijo del código más un id que existe en el código forman la clave
  (por ejemplo ``"node.aptitudes." + id + ".name"``);
- prefijo: solo coincide un prefijo armado en el código; hay que revisarla a mano;
- sin rastro: ninguna de las anteriores. Candidata a borrar tras revisarla.

Uso: python3 tools/lang/find_unused_keys.py [--out informe.md]
"""
import argparse
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LANG = ROOT / "src/main/resources/assets/aptitudes/lang/en_us.json"
SOURCES = [ROOT / "src/main/java", ROOT / "src/client/java", ROOT / "src/main/resources"]
IDENT = re.compile(r"\b[A-Za-z_][A-Za-z0-9_]{2,}\b")
STRING = re.compile(r'"((?:[^"\\\n]|\\.)*)"')
# Claves que el juego construye a partir del id de registro.
REGISTRY_PREFIXES = ("item.aptitudes.", "block.aptitudes.", "entity.aptitudes.", "effect.aptitudes.",
                     "enchantment.aptitudes.", "biome.aptitudes.", "item.minecraft.", "trim_pattern.aptitudes.",
                     "itemGroup.aptitudes", "death.attack.", "container.aptitudes.", "stat.aptitudes.")


def source_files():
    for base in SOURCES:
        for path in base.rglob("*"):
            if path.is_file() and path.suffix in (".java", ".json", ".mcmeta") and "/lang/" not in path.as_posix():
                yield path


def scan():
    text_parts, literals = [], set()
    for path in source_files():
        text = path.read_text(encoding="utf-8", errors="replace")
        text_parts.append(text)
        literals.update(STRING.findall(text))
    return "\n".join(text_parts), literals


def registry_ids():
    """Ids registrados según los recursos: modelos de objeto/bloque, entidades y efectos."""
    ids = set()
    res = ROOT / "src/main/resources/assets/aptitudes"
    for sub in ("models/item", "models/block", "blockstates", "textures/mob_effect", "textures/entity"):
        folder = res / sub
        if folder.exists():
            ids.update(p.stem for p in folder.rglob("*") if p.is_file())
    return ids


# Ids armados en código: rol + senda + escalón (`PathRules`: «assassin_a1», «assassin_a5x», «assassin_b») y
# rol + nivel de evolución (`EvolvedTree`: «assassin_m1», «assassin_u5»).
COMPOSED = re.compile(r"^([a-z_]+?)_(?:[a-c](?:[1-7][xy]?)?|[mu][1-5])$")


# Prefijos de id con guion bajo que el código antepone a un nombre (`BestiaryRules`: "boss_" + tipo de jefe).
ID_PREFIXES = ("boss_",)


def composed_id(head, tokens):
    match = COMPOSED.match(head)
    if match and match.group(1) in tokens:
        return True
    return any(head.startswith(p) and head[len(p):] in tokens for p in ID_PREFIXES)


def classify(keys, blob, literals):
    ids = registry_ids()
    tokens = {t for lit in literals for t in re.split(r"[^a-z0-9_]+", lit.lower()) if t}
    # Identificadores Java (campos de configuración, constantes de enum): «fogCooldownDays», «BULWARK».
    for ident in set(IDENT.findall(blob)):
        tokens.add(ident.lower())
        tokens.add(re.sub(r"(?<!^)(?=[A-Z])", "_", ident).lower())
    prefixes = sorted({lit for lit in literals if lit and lit[-1] in "._" and "." in lit}, key=len, reverse=True)
    out = {"literal": [], "registro": [], "dinámica": [], "prefijo": [], "sin rastro": []}
    for key in keys:
        if key in literals or f'"{key}"' in blob or key in blob:
            out["literal"].append(key)
            continue
        if key.startswith(REGISTRY_PREFIXES):
            rest = key.split(".", 2)[-1] if key.count(".") >= 2 else key
            base = rest.split(".")[0]
            if base in ids or base in tokens or key.startswith(("death.attack.", "itemGroup.")):
                out["registro"].append(key)
                continue
        prefix = next((p for p in prefixes if key.startswith(p)), None)
        if prefix is not None:
            remainder = key[len(prefix):]
            head = remainder.split(".")[0].lower()
            if head in tokens or composed_id(head, tokens):
                out["dinámica"].append(key)
            else:
                out["prefijo"].append(key)
            continue
        out["sin rastro"].append(key)
    return out


def report(result, total):
    lines = ["# Claves de idioma sin usar (MEM-1, paso 2.6)", "",
             "Generado con `python3 tools/lang/find_unused_keys.py`. **Solo informa**: no se borra nada sin revisión del autor.", "",
             f"Total de claves en `en_us.json`: {total}.", "", "| Grupo | Claves |", "|---|---|"]
    for name, keys in result.items():
        lines.append(f"| {name} | {len(keys)} |")
    for name in ("sin rastro", "prefijo"):
        keys = result[name]
        lines += ["", f"## {name.capitalize()} ({len(keys)})", ""]
        groups = {}
        for key in keys:
            groups.setdefault(".".join(key.split(".")[:2]), []).append(key)
        for group in sorted(groups):
            lines.append(f"- **{group}** ({len(groups[group])}): " + ", ".join(f"`{k}`" for k in sorted(groups[group])))
    return "\n".join(lines).rstrip("\n") + "\n"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--out", type=Path)
    args = parser.parse_args()
    keys = list(json.loads(LANG.read_text(encoding="utf-8")))
    blob, literals = scan()
    result = classify(keys, blob, literals)
    text = report(result, len(keys))
    if args.out:
        args.out.write_text(text, encoding="utf-8")
    for name, group in result.items():
        print(f"{name}: {len(group)}")


if __name__ == "__main__":
    main()
