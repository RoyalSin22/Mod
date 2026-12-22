#!/usr/bin/env python3
"""
INT-2 (fase D): valida el clip de tambaleo («stagger») que entrega ChatGPT para un mob de IA-1, antes de integrarlo.
Solo lee: no copia ni modifica nada.

Uso:
    python3 tools/models/check_stagger_clip.py escorificador ENTREGA/escorificador_hierro.animation.json
    python3 tools/models/check_stagger_clip.py custodio ENTREGA/custodio_cuatro_llaves.animation.json

Comprueba que el clip existe con su clave exacta, que no es un bucle, que dura 40 ticks (2,0 s, el aturdimiento por
defecto de la parada), que solo mueve huesos del geo que ya está en el mod, que termina en la pose de reposo y, para el
Escorificador, que los demás clips no han cambiado (el resto del archivo es trabajo hecho a mano en Blockbench).
Errores: código de salida 1. Avisos: revisar con Claude.
"""
import argparse
import json
import sys
from pathlib import Path

ASSETS = Path(__file__).resolve().parents[2] / 'src/main/resources/assets/aptitudes'
MOBS = {
    # mob -> (archivo, clave del clip, ¿los demás clips deben quedar idénticos?)
    'escorificador': ('escorificador_hierro', 'stagger', True),
    'custodio': ('custodio_cuatro_llaves', 'animation.custodio_cuatro_llaves.stagger', False),
}
STAGGER_TICKS = 40
MAX_ROOT_SHIFT_PX = 4.0


def bones_of(geo_path):
    geo = json.loads(geo_path.read_text(encoding='utf-8'))['minecraft:geometry'][0]
    return {b['name'] for b in geo['bones']}


def last_value(channel):
    """Valor del último fotograma de un canal (lista de 3 o diccionario de tiempos)."""
    if isinstance(channel, list):
        return channel
    if isinstance(channel, dict):
        if 'vector' in channel:
            return channel['vector']
        times = sorted(channel, key=lambda t: float(t))
        value = channel[times[-1]]
        if isinstance(value, dict):
            value = value.get('post') or value.get('pre') or value.get('vector')
        return value
    return None


def numbers(vector):
    try:
        return [float(v) for v in vector]
    except (TypeError, ValueError):
        return None  # expresiones Molang: no se pueden comprobar aquí


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument('mob', choices=sorted(MOBS))
    parser.add_argument('animation')
    parser.add_argument('--geo', help='geo.json con el que comparar (por defecto, el del mod)')
    args = parser.parse_args()
    name, key, frozen = MOBS[args.mob]
    errors, warnings = [], []

    delivered = json.loads(Path(args.animation).read_text(encoding='utf-8'))
    geo = Path(args.geo) if args.geo else ASSETS / f'geo/entity/{name}.geo.json'
    bones = bones_of(geo)
    if delivered.get('format_version') != '1.8.0':
        errors.append('format_version debe ser "1.8.0"')
    clips = delivered.get('animations') or {}
    clip = clips.get(key)
    if clip is None:
        errors.append(f'falta el clip {key}')
    else:
        if clip.get('loop') is True or clip.get('loop') == 'loop':
            errors.append(f'{key} no debe ser un bucle')
        ticks = float(clip.get('animation_length', 0)) * 20
        if abs(ticks - STAGGER_TICKS) > 1:
            errors.append(f'{key} dura {ticks:.1f} ticks y debe durar {STAGGER_TICKS} (2,0 s)')
        for bone, channels in (clip.get('bones') or {}).items():
            if bone not in bones:
                errors.append(f'{key} mueve el hueso {bone}, que no existe en el geo')
                continue
            for kind, channel in channels.items():
                if kind not in ('rotation', 'position', 'scale'):
                    errors.append(f'{key}: canal {kind} en {bone} (solo rotation, position y scale)')
                    continue
                end = numbers(last_value(channel))
                if end is None:
                    warnings.append(f'{key}: {bone}.{kind} usa Molang o un formato raro; revisa a mano que acabe en reposo')
                    continue
                rest = [1.0, 1.0, 1.0] if kind == 'scale' else [0.0, 0.0, 0.0]
                if any(abs(a - b) > 0.01 for a, b in zip(end, rest)):
                    warnings.append(f'{key}: {bone}.{kind} no vuelve a la pose de reposo al final ({end})')
                if bone == 'root' and kind == 'position' and isinstance(channel, dict):
                    for value in channel.values():
                        v = numbers(value if isinstance(value, list) else (value or {}).get('post') if isinstance(value, dict) else None)
                        if v and max(abs(x) for x in v) > MAX_ROOT_SHIFT_PX:
                            errors.append(f'{key}: root se desplaza más de {MAX_ROOT_SHIFT_PX} px')
                            break
    if frozen:
        current = json.loads((ASSETS / f'animations/entity/{name}.animation.json').read_text(encoding='utf-8'))['animations']
        for other, data in current.items():
            if other == key:
                continue
            if clips.get(other) != data:
                errors.append(f'el clip {other} ha cambiado; solo se debe añadir {key}')

    for w in warnings:
        print('AVISO ', w)
    for e in errors:
        print('ERROR ', e)
    print(f'{len(errors)} errores, {len(warnings)} avisos')
    return 1 if errors else 0


if __name__ == '__main__':
    sys.exit(main())
