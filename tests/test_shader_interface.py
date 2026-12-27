"""Catch shader interface errors before the native OpenGL link check."""

import json
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'src/com/jeremykenedy/helioslightfield/HeliosLightfieldSceneView.java'


def declarations(source, qualifier):
    precision = re.search(r'precision\s+(\w+)\s+float\s*;', source)
    default = precision.group(1) if precision else 'highp'
    pattern = rf'{qualifier}\s+(?:(lowp|mediump|highp)\s+)?(\w+)\s+([^;]+);'
    return {
        name.strip(): (kind, explicit or default)
        for explicit, kind, names in re.findall(pattern, source)
        for name in names.split(',')
    }


class ShaderInterfaceTest(unittest.TestCase):
    def test_geometry_and_background_share_matching_stage_interfaces(self):
        pattern = r'private static final String (\w+)\s*=\s*((?:"(?:[^"\\]|\\.)*"\s*(?:\+\s*)?)+);'
        shaders = {
            name: ''.join(json.loads(part) for part in re.findall(r'"(?:[^"\\]|\\.)*"', body))
            for name, body in re.findall(pattern, SOURCE.read_text())
        }
        for vertex, fragment in [('VERTEX', 'FRAGMENT'), ('BACK_VERTEX', 'BACK_FRAGMENT')]:
            self.assertIn(vertex, shaders)
            self.assertIn(fragment, shaders)
            for qualifier in ['uniform', 'varying']:
                left = declarations(shaders[vertex], qualifier)
                right = declarations(shaders[fragment], qualifier)
                for name in left.keys() & right.keys():
                    self.assertEqual(left[name], right[name], f'{vertex}/{fragment} {name}')
                if qualifier == 'varying':
                    self.assertEqual(left, right)

    def test_precision_mismatch_is_detectable(self):
        vertex = declarations('precision highp float; uniform float pass;', 'uniform')
        fragment = declarations('precision mediump float; uniform float pass;', 'uniform')
        self.assertNotEqual(vertex['pass'], fragment['pass'])
