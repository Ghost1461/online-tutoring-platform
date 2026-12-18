"""CLI integration test against a compiled class directory."""
import csv
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
CLASSES = Path(sys.argv.pop(1) if len(sys.argv) > 1 else ROOT / "out").resolve()


class CLITest(unittest.TestCase):
    def test_demo_workflows(self):
        with tempfile.TemporaryDirectory() as tmp:
            work = Path(tmp)
            shutil.copytree(ROOT / "data", work / "data")

            def run(*lines):
                p = subprocess.run(["java", "-cp", str(CLASSES), "CLI.Main"],
                                   cwd=work, input="\n".join(lines)+"\n",
                                   text=True, capture_output=True, timeout=20)
                self.assertEqual(p.returncode, 0, p.stdout+p.stderr)
                self.assertFalse(p.stderr, p.stderr)
                return p.stdout

            self.assertIn("No courses found", run("1", "", "0"))
            teacher = run("2","1","2","Demo","Teacher","000","X","tutor.demo@gmail.com","Demo123",
                          "1","Java Basics","Intro","10","1","Introduction","1","Demo video","https://example.com/video",
                          "1","Algorithms","Intro","12","0","2","0","0")
            self.assertIn("Course and videos created successfully: C00001", teacher)
            self.assertIn("Course and videos created successfully: C00002", teacher)
            student = run("2","1","1","Demo","Student","000","X","learner.demo@gmail.com","Demo123",
                          "1","","C00001","2","C00001","y",
                          "1","","C00002","2","C00002","y","3","0","0")
            self.assertEqual(student.count("Course purchased successfully!"), 2)
            persisted = run("2","2","1","learner.demo@gmail.com","Demo123","3","0","0")
            self.assertIn("Welcome back, student", persisted)
            self.assertIn("C00001) Java Basics", persisted)
            self.assertIn("C00002) Algorithms", persisted)
            invalid = run("2","2","1","learner.demo@gmail.com","Wrong123","0","0")
            self.assertIn("Invalid credentials", invalid)
            with (work/"runtime-data/StudentInfo.csv").open() as f:
                row = next(csv.DictReader(f))
            self.assertTrue(row["passwordHash"].startswith("pbkdf2$"))
            self.assertNotIn("Demo123", row["passwordHash"])
            self.assertEqual(row["bankInfo"], "")
            self.assertEqual(set(row["purchased"].split("/")), {"C00001","C00002"})
            with (work/"runtime-data/Videos.csv").open() as f:
                self.assertEqual(len(list(csv.DictReader(f))),1)
            teacher_login = run("2","2","2","tutor.demo@gmail.com","Demo123","2","0","0")
            self.assertIn("Welcome back, teacher", teacher_login)
            self.assertIn("C00001) Java Basics", teacher_login)
            self.assertIn("C00002) Algorithms", teacher_login)
            manager = run("2","1","3","Demo","Manager","000","X","manager.demo@gmail.com","Demo123","0","0")
            self.assertIn("Manager account created", manager)
            manager_login = run("2","2","3","manager.demo@gmail.com","Demo123","0","0")
            self.assertIn("Welcome back, manager", manager_login)

if __name__ == "__main__":
    unittest.main()
