package com.jeremykenedy.helioslightfield;

final class LightGeometry {
  private LightGeometry() {}

  static float[] quadVertices() {
    return new float[] {-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f};
  }

  static float[] ribbonVertices() {
    int segments = 256;
    float[] mesh = new float[(segments + 1) * 4];
    for (int i = 0; i <= segments; i++) {
      mesh[i * 4] = mesh[i * 4 + 2] = (float) i / segments;
      mesh[i * 4 + 1] = -1;
      mesh[i * 4 + 3] = 1;
    }
    return mesh;
  }
}
