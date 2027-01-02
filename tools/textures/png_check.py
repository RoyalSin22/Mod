"""Comparación de PNG por píxeles para los --check: la compresión cambia según la biblioteca que lo escriba."""
from PIL import Image


def same_pixels(path, image):
    if not path.is_file():
        return False
    with Image.open(path) as saved:
        return saved.size == image.size and saved.convert('RGBA').tobytes() == image.convert('RGBA').tobytes()
