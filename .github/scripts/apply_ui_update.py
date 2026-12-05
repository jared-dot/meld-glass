#!/usr/bin/env python3
"""Validate a repository-relative UI archive before overlaying it on the checkout."""
import argparse
import shutil
import stat
import tempfile
from pathlib import Path, PurePosixPath
from zipfile import ZipFile

UI = 'app/src/main/kotlin/com/metrolist/music/ui/'
RESOURCE_PREFIXES = ('drawable', 'font', 'values', 'mipmap', 'color', 'anim', 'animator')
MAX_BYTES = 100 * 1024 * 1024
MAX_ENTRIES = 5000


def permitted(name):
    if name.startswith(UI):
        return name.endswith('.kt')
    if name == 'app/src/main/kotlin/com/metrolist/music/MainActivity.kt':
        return True
    if name.startswith('app/src/main/res/'):
        parts = name.split('/')
        return len(parts) == 6 and parts[4].split('-')[0] in RESOURCE_PREFIXES and Path(name).suffix.lower() in {'.xml', '.png', '.webp', '.jpg', '.jpeg', '.ttf', '.otf'}
    return False


def apply_archive(root, archive):
    root = root.resolve()
    if not archive.is_file():
        print('No ui-update.zip; building committed source.')
        return 0
    with ZipFile(archive) as z:
        entries = z.infolist()
        if len(entries) > MAX_ENTRIES or sum(i.file_size for i in entries) > MAX_BYTES:
            raise ValueError('Update exceeds archive size or entry limit')
        seen = set()
        files = []
        for i in entries:
            name = i.filename
            clean = name.rstrip('/')
            parts = clean.split('/')
            if not clean or '\\' in name or ':' in name or any(p in ('', '.', '..') or p.startswith('.') for p in parts) or PurePosixPath(name).is_absolute():
                raise ValueError(f'Unsafe archive path: {name!r}')
            kind = stat.S_IFMT(i.external_attr >> 16)
            if kind not in (0, stat.S_IFREG, stat.S_IFDIR) or i.flag_bits & 1:
                raise ValueError(f'Unsupported archive member: {name!r}')
            key = clean.casefold()
            if key in seen:
                raise ValueError(f'Duplicate archive member: {name!r}')
            seen.add(key)
            if i.is_dir():
                continue
            if not permitted(name):
                raise ValueError(f'Not an allowed UI update path: {name!r}')
            target = root / name
            for parent in (target, *target.parents):
                if parent == root:
                    break
                if parent.is_symlink():
                    raise ValueError(f'Symlink destination: {parent}')
            if target.exists() and not target.is_file():
                raise ValueError(f'Not a regular destination file: {target}')
            files.append((i, target))
        if not files:
            raise ValueError('Update contains no UI files')
        # Read and CRC-check everything before touching the checkout.
        with tempfile.TemporaryDirectory() as temp:
            staging = Path(temp)
            for i, _ in files:
                staged = staging / i.filename
                staged.parent.mkdir(parents=True, exist_ok=True)
                with z.open(i) as src, staged.open('wb') as dst:
                    shutil.copyfileobj(src, dst)
            for i, target in files:
                target.parent.mkdir(parents=True, exist_ok=True)
                shutil.copyfile(staging / i.filename, target)
                print(f'Applied {i.filename}')
    return len(files)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--root', type=Path, default=Path.cwd())
    parser.add_argument('--archive', type=Path, default=Path('ui-update.zip'))
    args = parser.parse_args()
    count = apply_archive(args.root, args.archive)
    print(f'UI overlay: {count} files')


if __name__ == '__main__':
    main()
