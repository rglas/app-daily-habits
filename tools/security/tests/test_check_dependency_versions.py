from __future__ import annotations

import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from check_dependency_versions import find_dependency_version_issues  # noqa: E402


class DependencyVersionScanTest(unittest.TestCase):
    def test_accepts_stable_versions(self) -> None:
        data = {
            "versions": {"agp": "8.13.0", "kotlin": "2.2.20"},
            "libraries": {"junit": {"module": "junit:junit", "version": "4.13.2"}},
            "plugins": {"android": {"id": "com.android.application", "version": "8.13.0"}},
        }
        self.assertEqual(find_dependency_version_issues(data), [])

    def test_rejects_dynamic_and_snapshot_versions(self) -> None:
        data = {
            "versions": {"bad_snapshot": "1.0.0-SNAPSHOT", "bad_plus": "2.0.+"},
            "libraries": {"bad_latest": {"module": "x:y", "version": "latest.release"}},
            "plugins": {"bad_plugin": {"id": "z", "version": "3.+"}},
        }
        issues = find_dependency_version_issues(data)
        self.assertEqual(len(issues), 4)


if __name__ == "__main__":
    unittest.main()
