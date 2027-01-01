#!/usr/bin/env python3
"""Mantiene las guías para agentes: copia ``.agents/skills`` (Codex) en ``.claude/skills`` (Claude Code) y las comprueba.

    python3 tools/agents/agent_docs.py --sync    # tras editar una skill
    python3 tools/agents/agent_docs.py --check   # CI

Se copia en lugar de usar enlaces simbólicos porque en Windows git no los crea sin permisos especiales.
"""
import re
import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
LIMIT = 32 * 1024  # project_doc_max_bytes por defecto de Codex
PATH = re.compile(r'`((?:src|tools|docs|\.agents)/[^`\s]+)`')


def files(folder):
    return {p.relative_to(folder).as_posix(): p.read_bytes() for p in folder.rglob('*') if p.is_file()} if folder.is_dir() else {}


def sync(root=ROOT):
    target = root / '.claude/skills'
    for name, data in files(root / '.agents/skills').items():
        (target / name).parent.mkdir(parents=True, exist_ok=True)
        (target / name).write_bytes(data)
    for name in files(target).keys() - files(root / '.agents/skills').keys():
        (target / name).unlink()
    for folder in sorted((p for p in target.rglob('*') if p.is_dir()), reverse=True):
        if not any(folder.iterdir()):
            shutil.rmtree(folder)


def check(root=ROOT):
    errors = []
    size = (root / 'AGENTS.md').stat().st_size
    if size > LIMIT:
        errors.append(f'AGENTS.md pesa {size} bytes; Codex solo lee {LIMIT}')
    source, copy = files(root / '.agents/skills'), files(root / '.claude/skills')
    for name in sorted(source.keys() | copy.keys()):
        if source.get(name) != copy.get(name):
            errors.append(f'.claude/skills/{name} no coincide con .agents/skills (ejecuta --sync)')
    for skill in sorted((root / '.agents/skills').iterdir()):
        text = (skill / 'SKILL.md').read_text(encoding='utf-8')
        head = text.split('---')[1] if text.startswith('---') else ''
        if not re.search(rf'(?m)^name: {re.escape(skill.name)}$', head):
            errors.append(f'{skill.name}: el campo name debe coincidir con la carpeta')
        if not re.search(r'(?m)^description: "?Usa cuando', head):
            errors.append(f'{skill.name}: la description debe empezar por «Usa cuando»')
    for doc in [root / 'AGENTS.md', *sorted((root / '.agents').rglob('*.md'))]:
        for ref in PATH.findall(doc.read_text(encoding='utf-8')):
            if not any(c in ref for c in '<>*{}…') and not (root / ref.split(':')[0]).exists():
                errors.append(f'{doc.relative_to(root)}: no existe {ref}')
    return errors


def main():
    if '--sync' in sys.argv:
        sync()
    errors = check()
    print('\n'.join(errors) if errors else 'guías para agentes: correctas')
    sys.exit(1 if errors else 0)


if __name__ == '__main__':
    main()
