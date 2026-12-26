#!/usr/bin/env python3
"""
Textura del muñeco de entrenamiento (ENT-1): saco de heno cosido con una diana en el pecho.

Usa la disposición de 64×64 del modelo bípedo de vanilla (el zombi): cabeza, torso, brazo y pierna derechos;
el modelo refleja el brazo y la pierna izquierdos, y la capa del sombrero queda transparente.
El icono de inventario sale de gen_items.py.

Uso:  python3 tools/textures/gen_training_dummy.py src/main/resources/assets/aptitudes/textures [--check]
"""
import sys

from PIL import Image

SACK = ((150, 112, 58, 255), (178, 138, 74, 255), (198, 158, 88, 255))
STRAW = (232, 200, 104, 255)
STITCH = (84, 58, 32, 255)
RED = (176, 58, 48, 255)
CREAM = (236, 224, 196, 255)

# (u, v, ancho, alto, fondo) de cada pieza en la disposición de cajas de Minecraft.
BOXES = ((0, 0, 8, 8, 8), (16, 16, 8, 12, 4), (40, 16, 4, 12, 4), (0, 16, 4, 12, 4))


def faces(u, v, w, h, d):
    """Rectángulos (x, y, ancho, alto) de las seis caras de una caja."""
    return ((u + d, v, w, d), (u + d + w, v, w, d), (u, v + d, d, h), (u + d, v + d, w, h),
            (u + d + w, v + d, d, h), (u + d + w + d, v + d, w, h))


def build():
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    px = img.load()
    for box in BOXES:
        for x0, y0, fw, fh in faces(*box):
            for y in range(y0, y0 + fh):
                for x in range(x0, x0 + fw):
                    px[x, y] = SACK[(x * 7 + y * 13) % 5 % 3]
            # Costura en el borde inferior de cada cara y paja que asoma.
            for x in range(x0, x0 + fw):
                px[x, y0 + fh - 1] = STITCH if x % 2 == 0 else STRAW
    # Cara: ojos y boca cosida (frente de la cabeza en 8,8).
    for ex in (9, 13):
        for x, y in ((0, 0), (1, 0), (0, 1), (1, 1)):
            px[ex + x, 11 + y] = STITCH
    for x in range(10, 14):
        px[x, 14] = STITCH
    # Diana en el pecho (frente del torso en 20,20, 8×12).
    for y in range(8):
        for x in range(8):
            ring = max(abs(2 * x - 7), abs(2 * y - 7))
            px[20 + x, 21 + y] = CREAM if ring == 5 else RED
    return img


def _read(path):
    try:
        return Image.open(path).convert('RGBA').tobytes()
    except OSError:
        return None


def main():
    if len(sys.argv) < 2:
        print(__doc__)
        sys.exit(1)
    path = sys.argv[1].rstrip('/') + '/entity/training_dummy.png'
    img = build()
    if '--check' in sys.argv:
        if _read(path) != img.tobytes():
            print('Desactualizado: entity/training_dummy.png')
            sys.exit(1)
        print('Muñeco de entrenamiento al día')
        return
    img.save(path)
    print(f'Textura generada en {path}')


if __name__ == '__main__':
    main()
