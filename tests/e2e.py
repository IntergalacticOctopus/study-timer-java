import json
import sys
import time
import unittest
from urllib.error import HTTPError, URLError
from urllib.request import ProxyHandler, build_opener

base = sys.argv.pop(1) if len(sys.argv) > 1 else "http://127.0.0.1:8080"
urlopen = build_opener(ProxyHandler({})).open


class StudyPlan(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        for attempt in range(30):
            try:
                with urlopen(base + "/health", timeout=2) as response:
                    if json.load(response) == {"status": "ok"}:
                        return
            except (URLError, OSError):
                pass
            time.sleep(0.5)
        raise RuntimeError("Study Timer did not start")

    def test_schedule_with_breaks(self):
        with urlopen(base + "/plan?sessions=4&focus=25&pause=5", timeout=5) as response:
            self.assertEqual(json.load(response), {"totalMinutes": 115})

    def test_no_final_break(self):
        with urlopen(base + "/plan?sessions=1&focus=30&pause=5", timeout=5) as response:
            self.assertEqual(json.load(response), {"totalMinutes": 30})

    def test_invalid_plan(self):
        with self.assertRaises(HTTPError) as caught:
            urlopen(base + "/plan?sessions=0&focus=25&pause=5", timeout=5)
        with caught.exception as response:
            self.assertEqual(response.code, 400)
            self.assertEqual(json.load(response), {"error": "Invalid study plan"})


if __name__ == "__main__":
    unittest.main(verbosity=2)
