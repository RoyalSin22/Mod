"""Los --check de texturas comparan píxeles, no bytes: la compresión del PNG depende de quien lo escribe."""
import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

from PIL import Image

TOOLS = Path(__file__).resolve().parent
TEXTURES = TOOLS.parents[1] / 'src/main/resources/assets/aptitudes/textures'
CASES = {  # generador: (carpeta de texturas, PNG que se altera)
    'gen_tree_atlas.py': ('gui/tree', 'atlas.png'),
    'gen_arena_fog.py': ('block', 'arena_fog.png'),
    'gen_status_effects.py': ('mob_effect', 'mana.png'),
}


def check(script, folder):
    return subprocess.run([sys.executable, str(TOOLS / script), str(folder), '--check'], capture_output=True).returncode


class GeneratorCheckTest(unittest.TestCase):
    def test_committed_art_passes(self):
        for script, (folder, _) in CASES.items():
            with self.subTest(script):
                self.assertEqual(check(script, TEXTURES / folder), 0)

    def test_compression_is_ignored_but_a_changed_pixel_is_not(self):
        for script, (folder, png) in CASES.items():
            with self.subTest(script), tempfile.TemporaryDirectory() as tmp:
                copy = Path(tmp) / 'textures'
                shutil.copytree(TEXTURES / folder, copy)
                image = Image.open(copy / png).convert('RGBA')
                image.save(copy / png, compress_level=0)
                self.assertEqual(check(script, copy), 0, 'mismos píxeles, otra compresión')
                r, g, b, a = image.getpixel((0, 0))
                image.putpixel((0, 0), (255 - r, g, b, 255))
                image.save(copy / png)
                self.assertNotEqual(check(script, copy), 0, 'un píxel cambiado')


if __name__ == '__main__':
    unittest.main()
