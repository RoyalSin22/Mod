import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import agent_docs  # noqa: E402

SKILL = '---\nname: demo\ndescription: Usa cuando pruebas\n---\n\nVer `tools/real.py`.\n'


class AgentDocsTest(unittest.TestCase):
    def repo(self, tmp, agents='corto\n', skill=SKILL):
        root = Path(tmp)
        (root / 'tools').mkdir()
        (root / 'tools/real.py').write_text('', encoding='utf-8')
        (root / 'AGENTS.md').write_text(agents, encoding='utf-8')
        (root / '.agents/skills/demo').mkdir(parents=True)
        (root / '.agents/skills/demo/SKILL.md').write_text(skill, encoding='utf-8')
        return root

    def test_sync_copies_and_check_passes(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = self.repo(tmp)
            agent_docs.sync(root)
            self.assertEqual((root / '.claude/skills/demo/SKILL.md').read_text(encoding='utf-8'), SKILL)
            self.assertEqual(agent_docs.check(root), [])

    def test_stale_or_extra_copy_is_reported_and_sync_removes_it(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = self.repo(tmp)
            agent_docs.sync(root)
            (root / '.claude/skills/demo/SKILL.md').write_text('viejo', encoding='utf-8')
            (root / '.claude/skills/demo/sobra.md').write_text('x', encoding='utf-8')
            self.assertEqual(len(agent_docs.check(root)), 2)
            agent_docs.sync(root)
            self.assertEqual(agent_docs.check(root), [])

    def test_oversized_instructions_bad_name_and_missing_path_are_reported(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = self.repo(tmp, agents='x' * (32 * 1024 + 1),
                             skill='---\nname: otro\ndescription: Hace cosas\n---\n`docs/no_existe.md` `logic/Abreviada` `tools/<x>.py`\n')
            agent_docs.sync(root)
            errors = '\n'.join(agent_docs.check(root))
            for text in ('32768', 'name', 'Usa cuando', 'docs/no_existe.md'):
                self.assertIn(text, errors)
            self.assertNotIn('Abreviada', errors)
            self.assertNotIn('<x>', errors)


if __name__ == '__main__':
    unittest.main()
