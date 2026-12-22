#!/usr/bin/env python3
"""
Valida una entrega del rediseño del Custodio de las Cuatro Llaves (MOB-1) contra el contrato del código, antes de
integrarla en src/main/resources. Solo lee: no copia ni modifica nada.

Uso:
    python3 tools/models/check_custodio_delivery.py tools/models/blockbench/ref/custodio_v2/entrega
    python3 tools/models/check_custodio_delivery.py --assets src/main/resources/assets/aptitudes   # lo que hay hoy

La carpeta de entrega debe contener:
    custodio_cuatro_llaves.geo.json
    custodio_cuatro_llaves.animation.json
    custodio_cuatro_llaves.png
    custodio_cuatro_llaves_glowmask.png   (opcional)

Errores (código de salida 1): rompen el juego o las pruebas. Avisos: revisar con el autor, no bloquean.
El contrato sale de mob/CustodioRules.java, NewMobs (caja 1,15 × 2,35) y docs/PROMPT_CHATGPT_REDISENO_CUSTODIO.md.
"""
import argparse
import json
import sys
from pathlib import Path

NAME = 'custodio_cuatro_llaves'
PREFIX = f'animation.{NAME}.'
# Clip -> (duración en ticks, bucle, tick de contacto o None, tick desde el que la pose de aviso debe leerse o None).
CLIPS = {
    'idle': (None, True, None, None),
    'walk': (None, True, None, None),
    'keys_turn': (30, False, 20, 8),
    'core_pulse': (30, False, 22, 6),
    'ground_seal': (35, False, 24, 4),
}
OPTIONAL_CLIPS = {'hurt', 'death', 'alert', 'stagger'}
# INT-2 (fase D): tambaleo al ser parado. Se pide en el encargo; si falta, el Custodio solo se queda quieto (aviso).
STAGGER_TICKS = 40
REQUIRED_BONES = {'root', 'body', 'head'}
# Caja de colisión 1,15 × 2,35 bloques = 18,4 × 37,6 px. Margen visual permitido: los brazos y las placas pueden salirse.
MAX_HEIGHT_PX = 40
MAX_HALF_WIDTH_PX = 16
MAX_CUBES = 160
MAX_COLORS = 40


def pixels(img):
    """Píxeles RGBA sin el método obsoleto de Pillow 12+."""
    rgba = img.convert('RGBA')
    flat = getattr(rgba, 'get_flattened_data', None)
    return list(flat()) if flat else list(rgba.getdata())


def load_json(path, errors):
    try:
        return json.loads(path.read_text(encoding='utf-8'))
    except (OSError, ValueError) as error:
        errors.append(f'{path.name}: no se puede leer ({error})')
        return None


def check_geo(geo, errors, warnings):
    geos = geo.get('minecraft:geometry') or []
    if len(geos) != 1:
        errors.append('geo: debe haber exactamente una geometría')
        return set(), None
    g = geos[0]
    desc = g.get('description', {})
    if desc.get('identifier') != f'geometry.{NAME}':
        errors.append(f'geo: el identificador debe ser geometry.{NAME} (es {desc.get("identifier")})')
    tex = (desc.get('texture_width'), desc.get('texture_height'))
    bones = g.get('bones') or []
    names = [b.get('name') for b in bones]
    if len(names) != len(set(names)):
        errors.append('geo: hay huesos con el mismo nombre')
    missing = REQUIRED_BONES - set(names)
    if missing:
        errors.append(f'geo: faltan huesos obligatorios {sorted(missing)}')
    known = set(names)
    cubes = 0
    top, half = 0.0, 0.0
    for b in bones:
        parent = b.get('parent')
        if parent and parent not in known:
            errors.append(f'geo: el hueso {b.get("name")} tiene un padre inexistente ({parent})')
        for c in b.get('cubes') or []:
            cubes += 1
            (x, y, z), (w, h, d) = c.get('origin', [0, 0, 0]), c.get('size', [0, 0, 0])
            top = max(top, y + h)
            half = max(half, abs(x), abs(x + w), abs(z), abs(z + d))
    if cubes == 0:
        errors.append('geo: no hay cubos')
    if cubes > MAX_CUBES:
        warnings.append(f'geo: {cubes} cubos (más de {MAX_CUBES}; revisar rendimiento)')
    if top > MAX_HEIGHT_PX:
        warnings.append(f'geo: alto {top:.1f} px; la caja de colisión mide 37,6 px (2,35 bloques)')
    if half > MAX_HALF_WIDTH_PX:
        warnings.append(f'geo: sobresale {half:.1f} px del centro; la caja mide ±9,2 px (1,15 bloques)')
    return known, tex


def check_animations(anim, bones, errors, warnings):
    clips = anim.get('animations') or {}
    for key in clips:
        if not key.startswith(PREFIX):
            errors.append(f'anim: la clave {key} no lleva el prefijo {PREFIX}')
    for clip, (ticks, loop, contact, warn) in CLIPS.items():
        data = clips.get(PREFIX + clip)
        if data is None:
            errors.append(f'anim: falta el clip {PREFIX + clip}')
            continue
        is_loop = data.get('loop') is True or data.get('loop') == 'loop'
        if is_loop != loop:
            errors.append(f'anim: {clip} debe {"ser" if loop else "no ser"} un bucle')
        length = float(data.get('animation_length', 0))
        if ticks is not None and abs(length * 20 - ticks) > 1:
            errors.append(f'anim: {clip} dura {length * 20:.1f} ticks y el código espera {ticks}')
        times = set()
        for bone, channels in (data.get('bones') or {}).items():
            if bone not in bones:
                errors.append(f'anim: {clip} mueve el hueso {bone}, que no existe en el geo')
            for keys in channels.values():
                if isinstance(keys, dict):
                    for t in keys:
                        try:
                            times.add(round(float(t) * 20))
                        except ValueError:
                            pass
        if contact is not None and not any(abs(t - contact) <= 1 for t in times):
            warnings.append(f'anim: {clip} no tiene ningún fotograma clave en el tick de contacto {contact} (±1)')
        if warn is not None and not any(warn <= t < contact for t in times):
            warnings.append(f'anim: {clip} no marca la pose de aviso entre los ticks {warn} y {contact}')
    stagger = clips.get(PREFIX + 'stagger')
    if stagger is None:
        warnings.append('anim: falta el clip stagger (tambaleo al ser parado, INT-2); sin él el Custodio solo se queda quieto')
    else:
        if stagger.get('loop') is True or stagger.get('loop') == 'loop':
            errors.append('anim: stagger no debe ser un bucle')
        if abs(float(stagger.get('animation_length', 0)) * 20 - STAGGER_TICKS) > 1:
            errors.append(f'anim: stagger debe durar {STAGGER_TICKS} ticks (2,0 s)')
        for bone in (stagger.get('bones') or {}):
            if bone not in bones:
                errors.append(f'anim: stagger mueve el hueso {bone}, que no existe en el geo')
    extra = {k[len(PREFIX):] for k in clips if k.startswith(PREFIX)} - set(CLIPS) - OPTIONAL_CLIPS
    if extra:
        warnings.append(f'anim: clips que el código no usa todavía: {sorted(extra)}')


def check_textures(folder, tex, errors, warnings):
    try:
        from PIL import Image
    except ImportError:
        warnings.append('texturas: Pillow no está instalado; no se comprueban')
        return
    base = folder / f'{NAME}.png'
    if not base.exists():
        errors.append(f'falta {base.name}')
        return
    with Image.open(base) as img:
        size = img.size
        colors = {p for p in pixels(img) if p[3] > 0}
    if tex[0] and tex[1] and (size[0] % tex[0] or size[1] % tex[1] or size[0] // tex[0] != size[1] // tex[1]):
        errors.append(f'textura {size} no es múltiplo exacto de texture_width/height {tex}')
    if len(colors) > MAX_COLORS:
        warnings.append(f'textura: {len(colors)} colores (más de {MAX_COLORS}; la dirección de arte pide una paleta corta)')
    glow = folder / f'{NAME}_glowmask.png'
    if glow.exists():
        with Image.open(glow) as g:
            if g.size != size:
                errors.append(f'glowmask {g.size} no mide lo mismo que la textura {size}')
            lit = sum(1 for p in pixels(g) if p[3] > 0)
        share = lit / (size[0] * size[1])
        if share > .15:
            warnings.append(f'glowmask: {share:.0%} de la textura brilla; el acento debe ser pequeño (núcleo y ojos)')


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('folder', nargs='?', help='carpeta de la entrega')
    parser.add_argument('--assets', help='carpeta assets/aptitudes del mod (comprueba lo integrado)')
    args = parser.parse_args()
    errors, warnings = [], []
    if args.assets:
        root = Path(args.assets)
        geo_path = root / 'geo/entity' / f'{NAME}.geo.json'
        anim_path = root / 'animations/entity' / f'{NAME}.animation.json'
        tex_folder = root / 'textures/entity'
    elif args.folder:
        root = Path(args.folder)
        geo_path, anim_path, tex_folder = root / f'{NAME}.geo.json', root / f'{NAME}.animation.json', root
    else:
        parser.error('indica la carpeta de la entrega o --assets')
    geo = load_json(geo_path, errors)
    anim = load_json(anim_path, errors)
    bones, tex = (check_geo(geo, errors, warnings) if geo else (set(), (None, None)))
    if anim:
        check_animations(anim, bones, errors, warnings)
    check_textures(tex_folder, tex or (None, None), errors, warnings)
    for w in warnings:
        print(f'AVISO  {w}')
    for e in errors:
        print(f'ERROR  {e}')
    print(f'{len(errors)} errores, {len(warnings)} avisos')
    return 1 if errors else 0


if __name__ == '__main__':
    sys.exit(main())
