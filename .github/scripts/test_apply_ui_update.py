import stat
import tempfile
import unittest
from pathlib import Path
from zipfile import ZipFile, ZipInfo
from apply_ui_update import apply_archive, UI


class OverlayTest(unittest.TestCase):
    def setUp(self):
        self.temp = tempfile.TemporaryDirectory()
        self.root = Path(self.temp.name)
        self.archive = self.root / 'ui-update.zip'
        self.target = self.root / (UI + 'Example.kt')
        self.target.parent.mkdir(parents=True)
        self.target.write_text('old')

    def tearDown(self):
        self.temp.cleanup()

    def make(self, items):
        with ZipFile(self.archive, 'w') as z:
            for name, content in items:
                z.writestr(name, content)

    def test_missing(self):
        self.assertEqual(apply_archive(self.root, self.archive), 0)

    def test_overlay(self):
        self.make([(UI + 'Example.kt', 'new'), ('app/src/main/res/drawable/test.xml', '<vector/>')])
        self.assertEqual(apply_archive(self.root, self.archive), 2)
        self.assertEqual(self.target.read_text(), 'new')

    def test_invalid_paths_no_partial_write(self):
        for bad in ('../escape.kt', '/absolute.kt', '.github/workflows/build-apk.yml', 'app/build.gradle.kts', 'app/src/main/kotlin/com/metrolist/music/playback/Service.kt', UI + '../x.kt', UI + 'x\\y.kt'):
            with self.subTest(bad=bad):
                self.make([(UI + 'Example.kt', 'new'), (bad, 'bad')])
                with self.assertRaises(ValueError):
                    apply_archive(self.root, self.archive)
                self.assertEqual(self.target.read_text(), 'old')

    def test_duplicate(self):
        self.make([(UI + 'Example.kt', 'new'), (UI + 'example.kt', 'bad')])
        with self.assertRaises(ValueError):
            apply_archive(self.root, self.archive)

    def test_symlink(self):
        link = ZipInfo(UI + 'link.kt')
        link.create_system = 3
        link.external_attr = (stat.S_IFLNK | 0o777) << 16
        self.make([(link, '/tmp/file')])
        with self.assertRaises(ValueError):
            apply_archive(self.root, self.archive)


if __name__ == '__main__':
    unittest.main()
