package com.jeremykenedy.helioslightfield;

import java.util.Random;

final class LightControls {
  static final String[][] SCHEMA = {
    {"shape", "Light sculpture", "orbital", "orbital", "ribbons", "helix", "flower"},
    {"thickness", "Ribbon thickness", "medium", "hairline", "thin", "medium", "broad"},
    {"spread", "Sculpture scale", "balanced", "intimate", "balanced", "wide"},
    {"twist", "Ribbon twist", "flowing", "gentle", "flowing", "intricate"},
    {"camera", "Camera movement", "orbit", "still", "orbit", "wandering"},
    {"background", "Background", "midnight", "black", "midnight", "nebula"},
    {"quality", "Render resolution", "hd", "balanced", "hd", "native"},
    {"frame_rate", "Frame rate", "60", "15", "24", "30", "60"},
    {"direction", "Motion direction", "forward", "forward", "reverse"}
  };
  final int shape, camera, background, resolution, frameRate;
  final float thickness, scale, twist, direction;

  LightControls(String[] values, boolean randomize, Random random) {
    int[] selected = new int[SCHEMA.length];
    for (int i = 0; i < selected.length; i++) {
      String[] spec = SCHEMA[i];
      String value = i < values.length ? values[i] : spec[2];
      if (!supports(spec[0], value)) value = spec[2];
      String resolved =
          LightOptions.choose(
              value, randomize, random, java.util.Arrays.copyOfRange(spec, 3, spec.length));
      selected[i] = java.util.Arrays.asList(spec).subList(3, spec.length).indexOf(resolved);
    }
    shape = selected[0];
    thickness = new float[] {.003f, .008f, .016f, .035f}[selected[1]];
    scale = new float[] {.72f, 1f, 1.25f}[selected[2]];
    twist = new float[] {.5f, 1f, 1.8f}[selected[3]];
    camera = selected[4];
    background = selected[5];
    resolution = new int[] {1280, 1920, 3840}[selected[6]];
    frameRate = new int[] {15, 24, 30, 60}[selected[7]];
    direction = selected[8] == 0 ? 1 : -1;
  }

  static boolean supports(String key, String value) {
    for (String[] spec : SCHEMA) {
      if (!spec[0].equals(key)) continue;
      if ("random".equals(value)) return true;
      for (int i = 3; i < spec.length; i++) if (spec[i].equals(value)) return true;
    }
    return false;
  }
}
