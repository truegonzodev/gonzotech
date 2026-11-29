#!/usr/bin/env python3
"""The 341 counterexample is now a regression; original probe is retained in Git 4eed6e3d."""
import runpy
from pathlib import Path
runpy.run_path(str(Path(__file__).with_name('server_world_isolation_test.py')),run_name='__main__')
