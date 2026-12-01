"""Release title formatting tests for BadFella Patches."""
import unittest

from tools import release_title as release


class ReleaseTitleTests(unittest.TestCase):
    def test_release_title_caps_app_list(self):
        self.assertEqual(release.release_text('v1.7.0', [], 'Notes.')[0], 'v1.7.0 - BadFella Patches')
        self.assertEqual(release.release_text('v1.7.0', ['A', 'B', 'C'], 'Notes.')[0], 'v1.7.0 - A, B, C')
        self.assertEqual(release.release_text('v1.7.0', ['A', 'B', 'C', 'D'], 'Notes.')[0],
                         'v1.7.0 - BadFella Patches')
        self.assertEqual(release.release_text('v1.7.1-dev.1', ['A', 'B', 'C', 'D'], 'Notes.')[0],
                         'v1.7.1-dev.1 - BadFella Patches preview')
