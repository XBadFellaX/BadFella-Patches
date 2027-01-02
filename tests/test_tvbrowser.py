"""Check Browser TV catalog contracts and the output verifier's manifest parsing."""
import json
from pathlib import Path
import unittest

from verify_tvbrowser_output import browser_identity, manifest_nodes


class TvBrowserTests(unittest.TestCase):
    def test_catalog_lists_tv_and_all_three_default_patches(self):
        root = Path(__file__).resolve().parents[1]
        catalog = json.loads((root / 'patches-list.json').read_text())
        patches = [p for p in catalog['patches'] if any(
            c['packageName'] == 'com.internet.tvbrowser' for c in p['compatiblePackages'])]
        self.assertEqual(len(patches), 3)
        for patch in patches:
            self.assertTrue(patch['default'])
            self.assertEqual(patch['compatiblePackages'][0]['formFactor'], 'MOBILE')

    def test_browser_identity_reads_version_and_build_from_badging(self):
        badging = (
            "package: name='com.internet.tvbrowser' versionCode='702' versionName='3.0.8'\n"
            "uses-feature: name='android.software.leanback'\n"
        )
        self.assertEqual(browser_identity(badging), ('702', '3.0.8'))
        with self.assertRaisesRegex(AssertionError, 'Expected Browser package'):
            browser_identity(badging.replace('com.internet.tvbrowser', 'com.example.app'))

    def test_manifest_parser_keeps_sibling_values_separate(self):
        tree = '''  E: application (line=1)
    E: service (line=2)
      A: http://schemas.android.com/apk/res/android:name(0x01010003)="core" (Raw: "core")
    E: service (line=3)
      A: http://schemas.android.com/apk/res/android:name(0x01010003)="tracking" (Raw: "tracking")
      A: http://schemas.android.com/apk/res/android:enabled(0x0101000e)=false
    E: meta-data (line=4)
      A: http://schemas.android.com/apk/res/android:name(0x01010003)="flag" (Raw: "flag")
      A: http://schemas.android.com/apk/res/android:value(0x01010024)=true'''
        nodes = manifest_nodes(tree)
        self.assertNotIn('enabled', nodes[1])
        self.assertEqual(nodes[2]['enabled'], 'false')
        self.assertEqual(nodes[3]['value'], 'true')


if __name__ == '__main__':
    unittest.main()
